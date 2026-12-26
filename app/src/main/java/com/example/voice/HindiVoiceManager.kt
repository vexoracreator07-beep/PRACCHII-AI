package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "HindiVoiceManager"

data class VoiceUiState(
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val isMuted: Boolean = false,
    val isTtsReady: Boolean = false,
    val hasHindiVoice: Boolean = false,
    val speechRecognizerAvailable: Boolean = true,
    val partialTranscript: String = "",
    val micRmsLevel: Float = 0f,
    val statusError: String? = null
)

class HindiVoiceManager(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(
        VoiceUiState(speechRecognizerAvailable = SpeechRecognizer.isRecognitionAvailable(appContext))
    )
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var speechRate: Float = 1.0f
    private var speechPitch: Float = 1.04f
    private var onFinalTranscriptCallback: ((String) -> Unit)? = null

    init {
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        try {
            tts = TextToSpeech(appContext) { status ->
                mainHandler.post {
                    if (status == TextToSpeech.SUCCESS) {
                        val engine = tts ?: return@post
                        val hindiLocale = Locale.Builder().setLanguage("hi").setRegion("IN").build()
                        val langResult = engine.setLanguage(hindiLocale)
                        val available = langResult != TextToSpeech.LANG_MISSING_DATA &&
                            langResult != TextToSpeech.LANG_NOT_SUPPORTED
                        if (available) {
                            pickFemaleHindiVoice(engine, hindiLocale)
                        } else {
                            // Fallback to Indian English or default locale so voice never crashes
                            val enIn = Locale.Builder().setLanguage("en").setRegion("IN").build()
                            engine.setLanguage(enIn)
                        }
                        engine.setSpeechRate(speechRate)
                        engine.setPitch(speechPitch)
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                mainHandler.post {
                                    _state.value = _state.value.copy(isSpeaking = true, statusError = null)
                                }
                            }

                            override fun onDone(utteranceId: String?) {
                                mainHandler.post {
                                    _state.value = _state.value.copy(isSpeaking = false)
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                mainHandler.post {
                                    _state.value = _state.value.copy(isSpeaking = false)
                                }
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                mainHandler.post {
                                    _state.value = _state.value.copy(
                                        isSpeaking = false,
                                        statusError = "आवाज़ प्लेबैक में समस्या आई।"
                                    )
                                }
                            }
                        })
                        _state.value = _state.value.copy(isTtsReady = true, hasHindiVoice = available)
                    } else {
                        _state.value = _state.value.copy(
                            isTtsReady = false,
                            statusError = "टेक्स्ट-टू-स्पीच इंजन शुरू नहीं हो सका।"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to init TTS", e)
            _state.value = _state.value.copy(
                isTtsReady = false,
                statusError = "TTS उपलब्ध नहीं है।"
            )
        }
    }

    private fun pickFemaleHindiVoice(engine: TextToSpeech, hindiLocale: Locale) {
        try {
            val voices = engine.voices.orEmpty()
            val hindiVoices = voices.filter {
                it.locale.language.equals(hindiLocale.language, ignoreCase = true)
            }
            val preferred = hindiVoices.firstOrNull { voice ->
                val name = voice.name.lowercase(Locale.ROOT)
                name.contains("female") || name.contains("hia") || name.contains("hic") || name.contains("hid")
            } ?: hindiVoices.firstOrNull()
            if (preferred != null) {
                engine.voice = preferred
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not select specific Hindi voice: ${e.message}")
        }
    }

    fun updateVoiceParams(speed: Float, pitch: Float) {
        speechRate = speed.coerceIn(0.5f, 2.0f)
        speechPitch = pitch.coerceIn(0.6f, 1.5f)
        tts?.setSpeechRate(speechRate)
        tts?.setPitch(speechPitch)
    }

    fun toggleMute() {
        val nextMuted = !_state.value.isMuted
        if (nextMuted) {
            stopSpeaking()
        }
        _state.value = _state.value.copy(isMuted = nextMuted)
    }

    fun speak(rawText: String, force: Boolean = false) {
        if (!force && _state.value.isMuted) return
        val cleaned = rawText
            .replace(Regex("[*_`#>]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) return
        val engine = tts
        if (engine == null || !_state.value.isTtsReady) {
            _state.value = _state.value.copy(statusError = "वॉइस अभी तैयार हो रही है, कृपया एक क्षण रुकें।")
            return
        }
        mainHandler.post {
            stopListening()
            engine.setSpeechRate(speechRate)
            engine.setPitch(speechPitch)
            val utteranceId = "pracchii_${UUID.randomUUID()}"
            engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun stopSpeaking() {
        mainHandler.post {
            try {
                tts?.stop()
            } catch (e: Exception) {
                Log.w(TAG, "stopSpeaking error: ${e.message}")
            }
            _state.value = _state.value.copy(isSpeaking = false)
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(statusError = null)
    }

    fun startListening(onFinalResult: (String) -> Unit) {
        mainHandler.post {
            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                _state.value = _state.value.copy(
                    speechRecognizerAvailable = false,
                    statusError = "इस डिवाइस पर स्पीच रिकग्निशन सेवा उपलब्ध नहीं है।"
                )
                return@post
            }
            stopSpeaking()
            onFinalTranscriptCallback = onFinalResult
            _state.value = _state.value.copy(
                partialTranscript = "",
                statusError = null,
                micRmsLevel = 0f
            )

            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                        setRecognitionListener(createRecognitionListener())
                    }
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                speechRecognizer?.startListening(intent)
                _state.value = _state.value.copy(isListening = true)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start listening", e)
                _state.value = _state.value.copy(
                    isListening = false,
                    micRmsLevel = 0f,
                    statusError = "माइक्रोफ़ोन शुरू नहीं हो सका। कृपया अनुमति जाँचें।"
                )
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
            } catch (e: Exception) {
                Log.w(TAG, "stopListening error: ${e.message}")
            }
            _state.value = _state.value.copy(isListening = false, micRmsLevel = 0f)
        }
    }

    private fun createRecognitionListener() = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.value = _state.value.copy(isListening = true, statusError = null)
        }

        override fun onBeginningOfSpeech() {
            _state.value = _state.value.copy(isListening = true)
        }

        override fun onRmsChanged(rmsdB: Float) {
            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            _state.value = _state.value.copy(micRmsLevel = normalized)
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            _state.value = _state.value.copy(isListening = false, micRmsLevel = 0f)
        }

        override fun onError(error: Int) {
            val message = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "ऑडियो रिकॉर्ड करने में समस्या आई।"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "माइक्रोफ़ोन अनुमति आवश्यक है।"
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    "इंटरनेट कनेक्शन धीमा है। कृपया पुनः प्रयास करें।"
                SpeechRecognizer.ERROR_NO_MATCH -> "आपकी आवाज़ साफ़ सुनाई नहीं दी। कृपया फिर से बोलें।"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "कुछ सुनाई नहीं दिया। माइक दबाकर फिर से बोलें।"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "वॉइस सेवा अभी व्यस्त है। एक क्षण में प्रयास करें।"
                else -> "आवाज़ पहचानने में त्रुटि आई।"
            }
            _state.value = _state.value.copy(
                isListening = false,
                micRmsLevel = 0f,
                statusError = message
            )
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val best = matches?.firstOrNull()?.trim().orEmpty()
            _state.value = _state.value.copy(
                isListening = false,
                micRmsLevel = 0f,
                partialTranscript = best
            )
            if (best.isNotEmpty()) {
                onFinalTranscriptCallback?.invoke(best)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (partial.isNotEmpty()) {
                _state.value = _state.value.copy(partialTranscript = partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
                tts?.stop()
                tts?.shutdown()
                tts = null
            } catch (e: Exception) {
                Log.w(TAG, "Error releasing voice resources: ${e.message}")
            }
        }
    }
}
