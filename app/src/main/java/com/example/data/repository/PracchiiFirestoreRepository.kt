package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AvatarMode
import com.example.data.model.ChatMessage
import com.example.data.model.CompanionMood
import com.example.data.model.Conversation
import com.example.data.model.InteractionMode
import com.example.data.model.LanguageMode
import com.example.data.model.MessageSender
import com.example.data.model.UserSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

private val SAFE_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

class PracchiiFirestoreRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun sanitizeId(raw: String): String {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= 128 && SAFE_ID_REGEX.matches(trimmed)) {
            "Invalid document identifier."
        }
        return trimmed
    }

    private fun userDocRef(uid: String) = db.collection("users").document(sanitizeId(uid))

    private fun conversationsRef(uid: String) = userDocRef(uid).collection("conversations")

    private fun messagesRef(uid: String, conversationId: String) =
        conversationsRef(uid).document(sanitizeId(conversationId)).collection("messages")

    fun observeSettings(): Flow<UserSettings?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDocRef(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            UserSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDefaultSettings(): Result<UserSettings> {
        var path = "users/unauthenticated"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google.")
            val uid = sanitizeId(user.uid)
            val docRef = userDocRef(uid)
            path = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val existing = snapshot.toObject(
                    UserSettings::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) return Result.success(existing)
            }
            val safeName = (user.displayName ?: "दोस्त").trim().take(80).ifEmpty { "दोस्त" }
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "preferredName" to safeName.substringBefore(" ").take(50),
                "voiceSpeed" to 1.0,
                "voicePitch" to 1.04,
                "autoSpeakEnabled" to true,
                "onboardingCompleted" to true,
                "languageMode" to LanguageMode.MIXED.name,
                "avatarMode" to AvatarMode.STYLIZED_3D.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                UserSettings(
                    id = uid,
                    userId = uid,
                    displayName = safeName,
                    preferredName = safeName.substringBefore(" ").take(50),
                    voiceSpeed = 1.0,
                    voicePitch = 1.04,
                    autoSpeakEnabled = true,
                    onboardingCompleted = true,
                    languageMode = LanguageMode.MIXED.name,
                    avatarMode = AvatarMode.STYLIZED_3D.name
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSettings(
        preferredName: String,
        voiceSpeed: Double,
        voicePitch: Double,
        autoSpeakEnabled: Boolean,
        languageMode: LanguageMode,
        avatarMode: AvatarMode
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = sanitizeId(requireUserId())
            val docRef = userDocRef(uid)
            path = docRef.path
            val snapshot = docRef.get().await()
            val clampedSpeed = voiceSpeed.coerceIn(0.5, 2.0)
            val clampedPitch = voicePitch.coerceIn(0.6, 1.5)
            val safePreferred = preferredName.trim().take(50)
            if (!snapshot.exists()) {
                val safeDisplay = (auth.currentUser?.displayName ?: "दोस्त").trim().take(80).ifEmpty { "दोस्त" }
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeDisplay,
                        "preferredName" to safePreferred,
                        "voiceSpeed" to clampedSpeed,
                        "voicePitch" to clampedPitch,
                        "autoSpeakEnabled" to autoSpeakEnabled,
                        "onboardingCompleted" to true,
                        "languageMode" to languageMode.name,
                        "avatarMode" to avatarMode.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "preferredName" to safePreferred,
                        "voiceSpeed" to clampedSpeed,
                        "voicePitch" to clampedPitch,
                        "autoSpeakEnabled" to autoSpeakEnabled,
                        "languageMode" to languageMode.name,
                        "avatarMode" to avatarMode.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeConversations(): Flow<List<Conversation>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/conversations"
        emitAll(
            conversationsRef(uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Conversation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMessages(conversationId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val safeConvId = sanitizeId(conversationId)
        val path = "users/$uid/conversations/$safeConvId/messages"
        emitAll(
            messagesRef(uid, safeConvId)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createConversationWithMessage(
        initialText: String,
        mode: InteractionMode,
        mood: CompanionMood = CompanionMood.FRIENDLY
    ): Result<Pair<String, ChatMessage>> {
        var path = "users/unauthenticated/conversations"
        return try {
            val uid = sanitizeId(requireUserId())
            val safeText = initialText.trim().take(6000)
            require(safeText.isNotEmpty()) { "Message text cannot be empty." }
            val convId = "conv_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val convRef = conversationsRef(uid).document(convId)
            val msgRef = convRef.collection("messages").document(msgId)
            path = convRef.path

            val title = safeText.replace("\n", " ").take(48).ifEmpty { "नई बातचीत" }
            val preview = safeText.replace("\n", " ").take(180)
            val batch = db.batch()
            batch.set(
                convRef,
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "lastMessagePreview" to preview,
                    "messageCount" to 1L,
                    "mood" to mood.name,
                    "mode" to mode.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                msgRef,
                mapOf(
                    "userId" to uid,
                    "conversationId" to convId,
                    "sender" to MessageSender.USER.name,
                    "text" to safeText,
                    "emotion" to mood.name,
                    "inputMode" to mode.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(
                convId to ChatMessage(
                    id = msgId,
                    userId = uid,
                    conversationId = convId,
                    sender = MessageSender.USER.name,
                    text = safeText,
                    emotion = mood.name,
                    inputMode = mode.name
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun appendMessage(
        conversationId: String,
        sender: MessageSender,
        text: String,
        emotion: CompanionMood,
        inputMode: InteractionMode
    ): Result<ChatMessage> {
        var path = "users/unauthenticated/conversations/$conversationId/messages"
        return try {
            val uid = sanitizeId(requireUserId())
            val safeConvId = sanitizeId(conversationId)
            val safeText = text.trim().take(6000)
            require(safeText.isNotEmpty()) { "Message text cannot be empty." }
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val convRef = conversationsRef(uid).document(safeConvId)
            val msgRef = convRef.collection("messages").document(msgId)
            path = msgRef.path

            val preview = safeText.replace("\n", " ").take(180)
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "userId" to uid,
                    "conversationId" to safeConvId,
                    "sender" to sender.name,
                    "text" to safeText,
                    "emotion" to emotion.name,
                    "inputMode" to inputMode.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                convRef,
                mapOf(
                    "lastMessagePreview" to preview,
                    "messageCount" to FieldValue.increment(1L),
                    "mood" to emotion.name,
                    "mode" to inputMode.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(
                ChatMessage(
                    id = msgId,
                    userId = uid,
                    conversationId = safeConvId,
                    sender = sender.name,
                    text = safeText,
                    emotion = emotion.name,
                    inputMode = inputMode.name
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(conversationId: String): Result<Unit> {
        var path = "users/unauthenticated/conversations/$conversationId"
        return try {
            val uid = sanitizeId(requireUserId())
            val safeConvId = sanitizeId(conversationId)
            val convRef = conversationsRef(uid).document(safeConvId)
            path = convRef.path
            val messages = convRef.collection("messages").get().await()
            val chunks = messages.documents.chunked(400)
            for (chunk in chunks) {
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllConversations(): Result<Unit> {
        var path = "users/unauthenticated/conversations"
        return try {
            val uid = sanitizeId(requireUserId())
            path = "users/$uid/conversations"
            val conversations = conversationsRef(uid).get().await()
            for (conv in conversations.documents) {
                val delResult = deleteConversation(conv.id)
                if (delResult.isFailure) return delResult
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
