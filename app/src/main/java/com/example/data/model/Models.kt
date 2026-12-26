package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CompanionMood(val labelHi: String, val taglineHi: String) {
    FRIENDLY("दोस्ताना", "मुस्कुराते हुए आपकी बात सुन रही हूँ"),
    HAPPY("खुश", "वाह! यह सुनकर बहुत अच्छा लगा"),
    CARING("संवेदनशील", "मैं समझती हूँ, आराम से बात करें"),
    CURIOUS("जिज्ञासु", "और बताइए, यह तो दिलचस्प है!"),
    PLAYFUL("मज़ाकिया", "चलो थोड़ा मुस्कुराते भी हैं!"),
    THINKING("सोच रही हूँ", "आपकी बात पर अच्छे से विचार कर रही हूँ");

    companion object {
        fun fromRaw(raw: String?): CompanionMood =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: FRIENDLY
    }
}

enum class InteractionMode {
    TEXT,
    VOICE;

    companion object {
        fun fromRaw(raw: String?): InteractionMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: TEXT
    }
}

enum class MessageSender {
    USER,
    AI;

    companion object {
        fun fromRaw(raw: String?): MessageSender =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: USER
    }
}

enum class LanguageMode(val labelHi: String, val descriptionHi: String) {
    HINDI("शुद्ध हिंदी", "सरल और प्राकृतिक देवनागरी हिंदी"),
    HINGLISH("हिंग्लिश", "रोज़मर्रा की दोस्ताना हिंदी-इंग्लिश"),
    MIXED("स्मार्ट मिक्स", "आपके सवाल के हिसाब से भाषा");

    companion object {
        fun fromRaw(raw: String?): LanguageMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: MIXED
    }
}

enum class AvatarMode(val labelHi: String) {
    STYLIZED_3D("3D कैरेक्टर अवतार"),
    COSMIC_VECTOR("एनिमेटेड कॉस्मिक अवतार");

    companion object {
        fun fromRaw(raw: String?): AvatarMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: STYLIZED_3D
    }
}

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "दोस्त",
    val preferredName: String = "",
    val voiceSpeed: Double = 1.0,
    val voicePitch: Double = 1.04,
    val autoSpeakEnabled: Boolean = true,
    val onboardingCompleted: Boolean = true,
    val languageMode: String = LanguageMode.MIXED.name,
    val avatarMode: String = AvatarMode.STYLIZED_3D.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedLanguageMode: LanguageMode get() = LanguageMode.fromRaw(languageMode)
    val parsedAvatarMode: AvatarMode get() = AvatarMode.fromRaw(avatarMode)
    val greetingName: String
        get() = preferredName.trim().ifEmpty {
            displayName.trim().substringBefore(" ").ifEmpty { "दोस्त" }
        }
}

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "नई बातचीत",
    val lastMessagePreview: String = "",
    val messageCount: Long = 0L,
    val mood: String = CompanionMood.FRIENDLY.name,
    val mode: String = InteractionMode.TEXT.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedMood: CompanionMood get() = CompanionMood.fromRaw(mood)
    val parsedMode: InteractionMode get() = InteractionMode.fromRaw(mode)
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val conversationId: String = "",
    val sender: String = MessageSender.USER.name,
    val text: String = "",
    val emotion: String = CompanionMood.FRIENDLY.name,
    val inputMode: String = InteractionMode.TEXT.name,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val parsedSender: MessageSender get() = MessageSender.fromRaw(sender)
    val parsedEmotion: CompanionMood get() = CompanionMood.fromRaw(emotion)
    val parsedInputMode: InteractionMode get() = InteractionMode.fromRaw(inputMode)
}

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}
