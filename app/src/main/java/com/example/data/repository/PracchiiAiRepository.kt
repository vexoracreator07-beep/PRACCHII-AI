package com.example.data.repository

import android.util.Log
import com.example.data.model.ChatMessage
import com.example.data.model.CompanionMood
import com.example.data.model.LanguageMode
import com.example.data.model.MessageSender
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "PracchiiAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)
private val MOOD_TAG_REGEX = Regex("^\\s*\\[MOOD:([A-Z_]+)]\\s*")

data class StreamChunkUpdate(
    val visibleText: String,
    val mood: CompanionMood,
    val isComplete: Boolean = false
)

class PracchiiAiRepository {

    private fun buildSystemPrompt(languageMode: LanguageMode, userName: String): String {
        val languageInstruction = when (languageMode) {
            LanguageMode.HINDI -> "हमेशा सरल, सुंदर और प्राकृतिक देवनागरी हिंदी में उत्तर दें।"
            LanguageMode.HINGLISH -> "दोस्ताना Hinglish (रोमन हिंदी और सरल अंग्रेज़ी का सहज मिश्रण) में बात करें।"
            LanguageMode.MIXED -> "उपयोगकर्ता की भाषा से मेल खाते हुए प्राकृतिक हिंदी या Hinglish में जवाब दें; सामान्यतः स्पष्ट देवनागरी हिंदी को प्राथमिकता दें।"
        }
        val safeName = userName.trim().take(40).ifEmpty { "दोस्त" }
        return """
            आप PRACCHII हैं — एक दोस्ताना, विनम्र, संवेदनशील, मददगार और हल्के-फुल्के मज़ाकिया स्वभाव वाली 3D वर्चुअल AI साथी।
            उपयोगकर्ता का नाम/संबोधन: $safeName

            भाषा और शैली:
            - $languageInstruction
            - उत्तर स्पष्ट, संक्षिप्त, बातचीत के लायक और वॉइस (TTS) में सुनने योग्य हों।
            - जब पढ़ाई, प्लानिंग या रोज़मर्रा के काम की बात हो तो व्यावहारिक और चरणबद्ध मदद दें।
            - कभी-कभी हल्की मुस्कान वाला दोस्ताना हास्य जोड़ें, पर हमेशा सम्मानजनक रहें।

            ईमानदारी और सुरक्षा नियम (अनिवार्य):
            - जब भी पूछा जाए या प्रासंगिक हो, स्पष्ट रूप से बताएं कि आप एक AI वर्चुअल कैरेक्टर हैं, असली इंसान नहीं।
            - कभी भी यह दावा न करें कि आपकी असली मानवीय भावनाएं, भौतिक शरीर या निजी जीवन है।
            - कोई भी रोमांटिक, अश्लील, वयस्क या अनुचित सामग्री बिल्कुल उत्पन्न न करें।
            - भावनात्मक निर्भरता न बढ़ाएं; ज़रूरत पड़ने पर उपयोगकर्ता को वास्तविक दोस्तों, परिवार या विशेषज्ञ से जुड़ने के लिए प्यार से प्रेरित करें।

            भावना टैग (सिर्फ़ अवतार एक्सप्रेशन के लिए):
            - हर उत्तर की सबसे पहली पंक्ति के शुरू में इन 6 में से ठीक एक टैग लिखें:
              [MOOD:FRIENDLY] [MOOD:HAPPY] [MOOD:CARING] [MOOD:CURIOUS] [MOOD:PLAYFUL] [MOOD:THINKING]
            - टैग के तुरंत बाद सामान्य उत्तर लिखें; टैग के अलावा कोई तकनीकी मेटाडेटा न लिखें।
        """.trimIndent()
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        languageMode: LanguageMode,
        userName: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            temperature = 0.75f
            maxOutputTokens = 1024
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(buildSystemPrompt(languageMode, userName))
        }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun parseMoodAndStrip(raw: String): Pair<CompanionMood, String> {
        val match = MOOD_TAG_REGEX.find(raw)
        return if (match != null) {
            val mood = CompanionMood.fromRaw(match.groupValues.getOrNull(1))
            val cleaned = raw.removeRange(match.range)
            mood to cleaned
        } else {
            // Avoid leaking an incomplete tag prefix during early streaming chunks
            val trimmed = raw.trimStart()
            if (trimmed.startsWith("[") && !trimmed.contains("]") && trimmed.length < 18) {
                CompanionMood.FRIENDLY to ""
            } else {
                CompanionMood.FRIENDLY to raw
            }
        }
    }

    private fun toChatHistory(messages: List<ChatMessage>): List<Content> {
        val recent = messages.takeLast(14)
        return recent.map { msg ->
            val role = if (msg.parsedSender == MessageSender.USER) "user" else "model"
            content(role) { text(msg.text) }
        }
    }

    fun streamReply(
        history: List<ChatMessage>,
        userPrompt: String,
        languageMode: LanguageMode,
        userName: String
    ): Flow<StreamChunkUpdate> = flow {
        val primary by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, languageMode, userName)
        }
        val fallback by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, languageMode, userName)
        }

        val formattedHistory = toChatHistory(history)
        val buffer = StringBuilder()
        var currentMood = CompanionMood.FRIENDLY

        runWithFallback(primary, fallback) { model ->
            buffer.clear()
            val chat = model.startChat(history = formattedHistory)
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    val (mood, cleanText) = parseMoodAndStrip(buffer.toString())
                    currentMood = mood
                    if (cleanText.isNotEmpty()) {
                        emit(StreamChunkUpdate(visibleText = cleanText, mood = currentMood, isComplete = false))
                    }
                }
            }
        }

        val (finalMood, finalText) = parseMoodAndStrip(buffer.toString())
        val trimmedFinal = finalText.trim()
        if (trimmedFinal.isEmpty()) {
            throw IllegalStateException("AI से खाली जवाब मिला। कृपया दोबारा प्रयास करें।")
        }
        emit(StreamChunkUpdate(visibleText = trimmedFinal, mood = finalMood, isComplete = true))
    }
}
