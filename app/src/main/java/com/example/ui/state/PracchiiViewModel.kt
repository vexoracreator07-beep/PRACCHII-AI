package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AvatarMode
import com.example.data.model.ChatMessage
import com.example.data.model.CompanionMood
import com.example.data.model.Conversation
import com.example.data.model.DataUiState
import com.example.data.model.InteractionMode
import com.example.data.model.LanguageMode
import com.example.data.model.MessageSender
import com.example.data.model.UserSettings
import com.example.data.repository.PracchiiAiRepository
import com.example.data.repository.PracchiiFirestoreRepository
import com.example.voice.HindiVoiceManager
import com.example.voice.VoiceUiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "PracchiiViewModel"

data class AiReplyState(
    val isGenerating: Boolean = false,
    val streamingText: String = "",
    val currentMood: CompanionMood = CompanionMood.FRIENDLY,
    val failedPrompt: String? = null,
    val failedMode: InteractionMode = InteractionMode.TEXT,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class PracchiiViewModel(
    private val firestoreRepo: PracchiiFirestoreRepository,
    private val aiRepo: PracchiiAiRepository,
    val voiceManager: HindiVoiceManager
) : ViewModel() {

    val voiceState: StateFlow<VoiceUiState> = voiceManager.state

    val settingsState: StateFlow<DataUiState<UserSettings>> = firestoreRepo.observeSettings()
        .map<UserSettings?, DataUiState<UserSettings>> { loaded ->
            DataUiState.Success(loaded ?: UserSettings())
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(DataUiState.Error(rootError.message ?: "सेटिंग्स लोड नहीं हो सकीं।"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataUiState.Loading
        )

    val conversationsState: StateFlow<DataUiState<List<Conversation>>> = firestoreRepo.observeConversations()
        .map<List<Conversation>, DataUiState<List<Conversation>>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(DataUiState.Error(rootError.message ?: "बातचीत इतिहास लोड नहीं हो सका।"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataUiState.Loading
        )

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    val messagesState: StateFlow<DataUiState<List<ChatMessage>>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId.isNullOrBlank()) {
                flowOf<DataUiState<List<ChatMessage>>>(DataUiState.Success(emptyList()))
            } else {
                firestoreRepo.observeMessages(convId)
                    .map<List<ChatMessage>, DataUiState<List<ChatMessage>>> { DataUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        emit(DataUiState.Error(rootError.message ?: "संदेश लोड नहीं हो सके।"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataUiState.Success(emptyList())
        )

    private val _aiState = MutableStateFlow(AiReplyState())
    val aiState: StateFlow<AiReplyState> = _aiState.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private var activeAiJob: Job? = null

    init {
        viewModelScope.launch {
            firestoreRepo.ensureDefaultSettings()
        }
        viewModelScope.launch {
            settingsState.collect { state ->
                if (state is DataUiState.Success) {
                    voiceManager.updateVoiceParams(
                        speed = state.data.voiceSpeed.toFloat(),
                        pitch = state.data.voicePitch.toFloat()
                    )
                }
            }
        }
    }

    private fun currentSettings(): UserSettings =
        (settingsState.value as? DataUiState.Success)?.data ?: UserSettings()

    private fun currentMessages(): List<ChatMessage> =
        (messagesState.value as? DataUiState.Success)?.data ?: emptyList()

    fun startNewConversation() {
        activeAiJob?.cancel()
        _activeConversationId.value = null
        _aiState.value = AiReplyState()
        voiceManager.stopSpeaking()
    }

    fun selectConversation(conversationId: String) {
        activeAiJob?.cancel()
        _activeConversationId.value = conversationId
        _aiState.value = AiReplyState()
    }

    fun setMoodPreview(mood: CompanionMood) {
        _aiState.value = _aiState.value.copy(currentMood = mood)
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun dismissAiError() {
        _aiState.value = _aiState.value.copy(errorMessage = null, failedPrompt = null)
    }

    fun sendMessage(
        rawText: String,
        mode: InteractionMode = InteractionMode.TEXT,
        autoSpeakOverride: Boolean? = null
    ) {
        val text = rawText.trim()
        if (text.isEmpty() || _aiState.value.isGenerating) return

        activeAiJob?.cancel()
        voiceManager.stopSpeaking()

        activeAiJob = viewModelScope.launch {
            val settings = currentSettings()
            val historySnapshot = currentMessages()

            _aiState.value = AiReplyState(
                isGenerating = true,
                streamingText = "",
                currentMood = CompanionMood.THINKING,
                failedPrompt = null,
                failedMode = mode,
                errorMessage = null
            )

            // 1. Persist user message atomically in Firestore
            val convId: String
            val existingConvId = _activeConversationId.value
            if (existingConvId.isNullOrBlank()) {
                val created = firestoreRepo.createConversationWithMessage(
                    initialText = text,
                    mode = mode,
                    mood = CompanionMood.FRIENDLY
                )
                if (created.isFailure) {
                    val err = created.exceptionOrNull()?.localizedMessage ?: "संदेश सेव नहीं हो सका।"
                    _aiState.value = AiReplyState(
                        isGenerating = false,
                        currentMood = CompanionMood.CARING,
                        failedPrompt = text,
                        failedMode = mode,
                        errorMessage = err
                    )
                    return@launch
                }
                convId = created.getOrThrow().first
                _activeConversationId.value = convId
            } else {
                val appended = firestoreRepo.appendMessage(
                    conversationId = existingConvId,
                    sender = MessageSender.USER,
                    text = text,
                    emotion = CompanionMood.FRIENDLY,
                    inputMode = mode
                )
                if (appended.isFailure) {
                    val err = appended.exceptionOrNull()?.localizedMessage ?: "संदेश भेजा नहीं जा सका।"
                    _aiState.value = AiReplyState(
                        isGenerating = false,
                        currentMood = CompanionMood.CARING,
                        failedPrompt = text,
                        failedMode = mode,
                        errorMessage = err
                    )
                    return@launch
                }
                convId = existingConvId
            }

            // 2. Stream response from Gemini via Firebase AI Logic with failover
            try {
                var finalText = ""
                var finalMood = CompanionMood.FRIENDLY

                aiRepo.streamReply(
                    history = historySnapshot,
                    userPrompt = text,
                    languageMode = settings.parsedLanguageMode,
                    userName = settings.greetingName
                ).collect { update ->
                    finalText = update.visibleText
                    finalMood = update.mood
                    _aiState.value = _aiState.value.copy(
                        isGenerating = !update.isComplete,
                        streamingText = if (update.isComplete) "" else update.visibleText,
                        currentMood = update.mood,
                        errorMessage = null
                    )
                }

                // 3. Persist completed AI reply
                if (finalText.isNotBlank()) {
                    val aiSaved = firestoreRepo.appendMessage(
                        conversationId = convId,
                        sender = MessageSender.AI,
                        text = finalText,
                        emotion = finalMood,
                        inputMode = mode
                    )
                    if (aiSaved.isFailure) {
                        _bannerMessage.value = "जवाब सेव करने में दिक्कत आई, पर बातचीत जारी है।"
                    }
                    _aiState.value = AiReplyState(
                        isGenerating = false,
                        streamingText = "",
                        currentMood = finalMood
                    )
                    val shouldSpeak = autoSpeakOverride ?: (mode == InteractionMode.VOICE || settings.autoSpeakEnabled)
                    if (shouldSpeak && !voiceState.value.isMuted) {
                        voiceManager.speak(finalText)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI reply timed out", e)
                _aiState.value = AiReplyState(
                    isGenerating = false,
                    currentMood = CompanionMood.CARING,
                    failedPrompt = text,
                    failedMode = mode,
                    errorMessage = "नेटवर्क धीमा होने के कारण जवाब में समय लगा। कृपया दोबारा प्रयास करें।"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _aiState.value = AiReplyState(
                    isGenerating = false,
                    currentMood = CompanionMood.CARING,
                    failedPrompt = text,
                    failedMode = mode,
                    errorMessage = e.localizedMessage ?: "AI से जवाब प्राप्त नहीं हो सका। कृपया पुनः प्रयास करें।"
                )
            }
        }
    }

    fun retryFailedMessage() {
        val prompt = _aiState.value.failedPrompt ?: return
        val mode = _aiState.value.failedMode
        _aiState.value = _aiState.value.copy(failedPrompt = null, errorMessage = null)
        sendMessage(prompt, mode = mode)
    }

    fun clearCurrentChat() {
        val convId = _activeConversationId.value
        activeAiJob?.cancel()
        voiceManager.stopSpeaking()
        if (convId.isNullOrBlank()) {
            _aiState.value = AiReplyState()
            return
        }
        viewModelScope.launch {
            val result = firestoreRepo.deleteConversation(convId)
            if (result.isSuccess) {
                _activeConversationId.value = null
                _aiState.value = AiReplyState()
                _bannerMessage.value = "चैट साफ़ हो गई है।"
            } else {
                _bannerMessage.value = "चैट साफ़ नहीं हो सकी। कृपया पुनः प्रयास करें।"
            }
        }
    }

    fun deleteConversation(conversationId: String) {
        if (_activeConversationId.value == conversationId) {
            _activeConversationId.value = null
        }
        viewModelScope.launch {
            val result = firestoreRepo.deleteConversation(conversationId)
            if (result.isSuccess) {
                _bannerMessage.value = "बातचीत हटा दी गई।"
            } else {
                _bannerMessage.value = "बातचीत हटाने में त्रुटि आई।"
            }
        }
    }

    fun clearAllHistory() {
        activeAiJob?.cancel()
        voiceManager.stopSpeaking()
        viewModelScope.launch {
            val result = firestoreRepo.clearAllConversations()
            if (result.isSuccess) {
                _activeConversationId.value = null
                _aiState.value = AiReplyState()
                _bannerMessage.value = "सारा चैट इतिहास सुरक्षित रूप से हटा दिया गया।"
            } else {
                _bannerMessage.value = "इतिहास हटाने में समस्या आई।"
            }
        }
    }

    fun saveSettings(
        preferredName: String,
        voiceSpeed: Double,
        voicePitch: Double,
        autoSpeakEnabled: Boolean,
        languageMode: LanguageMode,
        avatarMode: AvatarMode
    ) {
        viewModelScope.launch {
            voiceManager.updateVoiceParams(voiceSpeed.toFloat(), voicePitch.toFloat())
            val res = firestoreRepo.updateSettings(
                preferredName = preferredName,
                voiceSpeed = voiceSpeed,
                voicePitch = voicePitch,
                autoSpeakEnabled = autoSpeakEnabled,
                languageMode = languageMode,
                avatarMode = avatarMode
            )
            if (res.isSuccess) {
                _bannerMessage.value = "सेटिंग्स सहेजी गईं!"
            } else {
                _bannerMessage.value = "सेटिंग्स सेव नहीं हो सकीं।"
            }
        }
    }

    fun startVoiceListeningForChat(onResult: (String) -> Unit) {
        voiceManager.startListening { transcript ->
            onResult(transcript)
        }
    }

    fun startVoiceConversationTurn() {
        voiceManager.startListening { transcript ->
            sendMessage(transcript, mode = InteractionMode.VOICE, autoSpeakOverride = true)
        }
    }

    fun speakText(text: String) {
        voiceManager.speak(text, force = true)
    }

    fun testVoice() {
        val name = currentSettings().greetingName
        voiceManager.speak(
            "नमस्ते $name! मैं प्राची हूँ, आपकी हिंदी AI साथी। आज मैं आपकी क्या मदद कर सकती हूँ?",
            force = true
        )
    }

    fun stopVoice() {
        voiceManager.stopSpeaking()
        voiceManager.stopListening()
    }

    fun toggleMute() {
        voiceManager.toggleMute()
    }

    override fun onCleared() {
        super.onCleared()
        activeAiJob?.cancel()
        voiceManager.release()
    }
}
