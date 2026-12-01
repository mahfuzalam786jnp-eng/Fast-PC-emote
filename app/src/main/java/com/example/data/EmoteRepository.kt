package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppLinksConfig
import com.example.model.Emote
import com.example.model.EmoteCategory
import com.example.model.EmoteRarity
import com.example.model.FavoriteEmote
import com.example.model.PreviewMediaType
import com.example.model.RecentEmote
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EmoteRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "mahfuzalam786jnp@gmail.com"
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

        fun sanitizeDocId(raw: String, fallbackPrefix: String = "item"): String {
            val cleaned = raw.lowercase()
                .replace(Regex("[^a-z0-9_\\-]+"), "_")
                .trim('_')
                .take(80)
            return if (cleaned.isNotBlank() && VALID_ID_REGEX.matches(cleaned)) {
                cleaned
            } else {
                "${fallbackPrefix}_${System.currentTimeMillis()}"
            }
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observePublicEmotes(): Flow<List<Emote>> = flow {
        val uid = requireUserId()
        val path = "emotes"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Emote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCategories(): Flow<List<EmoteCategory>> = flow {
        val uid = requireUserId()
        val path = "categories"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EmoteCategory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAppLinks(): Flow<AppLinksConfig> = flow {
        val uid = requireUserId()
        val path = "app_config/links"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            AppLinksConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: AppLinksConfig()
                    } else {
                        AppLinksConfig()
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteEmote>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FavoriteEmote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRecentlyViewed(userId: String): Flow<List<RecentEmote>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId/recently_viewed"
        emitAll(
            db.collection("users").document(userId).collection("recently_viewed")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RecentEmote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeIsAdmin(
        userId: String,
        email: String?,
        emailVerified: Boolean
    ): Flow<Boolean> {
        val isBootstrapAdmin = email != null &&
            email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) &&
            emailVerified
        if (isBootstrapAdmin) {
            return flowOf(true)
        }
        val path = "admins/$userId"
        val docFlow = db.document(path)
            .snapshots()
            .map { snapshot ->
                snapshot.exists() && (snapshot.getBoolean("active") == true)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.GET, path)
                }
                emit(false)
            }
        return combine(flowOf(false), docFlow) { bootstrap, docAdmin ->
            bootstrap || docAdmin
        }
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String,
        photoUrl: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.document(docPath)
            val existing = docRef.get().await()
            val safeName = displayName.trim().take(80)
            val safeEmail = email.trim().take(120)
            val safePhoto = photoUrl.trim().take(1000)
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "photoUrl" to safePhoto,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "photoUrl" to safePhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(
        userId: String,
        emote: Emote,
        currentlyFavorite: Boolean
    ): Result<Unit> {
        val safeEmoteId = sanitizeDocId(emote.id, "emote")
        val docPath = "users/$userId/favorites/$safeEmoteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.document(docPath)
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                val safeName = emote.name.trim().ifBlank { "Emote" }.take(60)
                val safeRarity = EmoteRarity.fromRaw(emote.rarity).name
                val safeCategory = emote.category.trim().ifBlank { "Dance" }.take(40)
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    docRef.set(
                        mapOf(
                            "emoteId" to safeEmoteId,
                            "emoteName" to safeName,
                            "rarity" to safeRarity,
                            "category" to safeCategory,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.update(
                        mapOf(
                            "emoteName" to safeName,
                            "rarity" to safeRarity,
                            "category" to safeCategory,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordRecentlyViewed(
        userId: String,
        emote: Emote
    ): Result<Unit> {
        val safeEmoteId = sanitizeDocId(emote.id, "emote")
        val docPath = "users/$userId/recently_viewed/$safeEmoteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.document(docPath)
            val safeName = emote.name.trim().ifBlank { "Emote" }.take(60)
            val safeRarity = EmoteRarity.fromRaw(emote.rarity).name
            val safeCategory = emote.category.trim().ifBlank { "Dance" }.take(40)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "emoteId" to safeEmoteId,
                        "emoteName" to safeName,
                        "rarity" to safeRarity,
                        "category" to safeCategory,
                        "viewCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "emoteName" to safeName,
                        "rarity" to safeRarity,
                        "category" to safeCategory,
                        "viewCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveEmote(emote: Emote, isEdit: Boolean): Result<Unit> {
        val docId = if (emote.id.isNotBlank() && VALID_ID_REGEX.matches(emote.id)) {
            emote.id
        } else {
            sanitizeDocId(emote.name, "emote")
        }
        val docPath = "emotes/$docId"
        return try {
            val uid = requireUserId()
            val safeName = emote.name.trim()
            require(safeName.isNotEmpty() && safeName.length <= 60) {
                "Emote name must be 1 to 60 characters."
            }
            val safeDesc = emote.description.trim().take(300)
            val safeCategory = emote.category.trim().ifBlank { "Dance" }.take(40)
            val safeRarity = EmoteRarity.fromRaw(emote.rarity).name
            val safePreviewUrl = emote.previewUrl.trim().take(1000)
            val safeThumbUrl = emote.thumbnailUrl.trim().take(1000)
            val safeMediaType = PreviewMediaType.fromRaw(emote.previewMediaType).raw
            val safePreset = emote.stagePreset.trim().ifBlank { "victory_pro" }.take(40)
            val safeDuration = emote.durationSec.coerceIn(1L, 120L)

            val docRef = db.document(docPath)
            val existing = if (isEdit) docRef.get().await() else null
            if (existing != null && existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to safeName,
                        "description" to safeDesc,
                        "category" to safeCategory,
                        "rarity" to safeRarity,
                        "previewUrl" to safePreviewUrl,
                        "thumbnailUrl" to safeThumbUrl,
                        "previewMediaType" to safeMediaType,
                        "stagePreset" to safePreset,
                        "durationSec" to safeDuration,
                        "popularFlag" to emote.popularFlag,
                        "trendingFlag" to emote.trendingFlag,
                        "newFlag" to emote.newFlag,
                        "featuredFlag" to emote.featuredFlag,
                        "archived" to emote.archived,
                        "visibility" to "public",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "name" to safeName,
                        "description" to safeDesc,
                        "category" to safeCategory,
                        "rarity" to safeRarity,
                        "previewUrl" to safePreviewUrl,
                        "thumbnailUrl" to safeThumbUrl,
                        "previewMediaType" to safeMediaType,
                        "stagePreset" to safePreset,
                        "durationSec" to safeDuration,
                        "popularFlag" to emote.popularFlag,
                        "trendingFlag" to emote.trendingFlag,
                        "newFlag" to emote.newFlag,
                        "featuredFlag" to emote.featuredFlag,
                        "archived" to false,
                        "visibility" to "public",
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEmote(emote: Emote): Result<Unit> {
        val docId = sanitizeDocId(emote.id, "emote")
        val docPath = "emotes/$docId"
        return try {
            requireUserId()
            val isStarterItem = DefaultEmoteCatalog.starterEmotes.any { it.id == docId }
            if (isStarterItem) {
                // Keep tombstone so starter catalog stays hidden across all devices
                saveEmote(emote.copy(id = docId, archived = true), isEdit = true)
            } else {
                db.document(docPath).delete().await()
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncStarterCatalogToCloud(): Result<Unit> {
        return try {
            requireUserId()
            for (starter in DefaultEmoteCatalog.starterEmotes) {
                val existing = db.collection("emotes").document(starter.id).get().await()
                if (!existing.exists()) {
                    saveEmote(starter, isEdit = false).getOrThrow()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "emotes")
            Result.failure(e)
        }
    }

    suspend fun addCategory(name: String, sortOrder: Long = 50L): Result<Unit> {
        val cleanName = name.trim()
        val slug = sanitizeDocId(cleanName, "cat").take(40)
        val docPath = "categories/$slug"
        return try {
            val uid = requireUserId()
            require(cleanName.isNotEmpty() && cleanName.length <= 40) {
                "Category name must be 1 to 40 characters."
            }
            val docRef = db.document(docPath)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "name" to cleanName,
                        "slug" to slug,
                        "active" to true,
                        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "slug" to slug,
                        "active" to true,
                        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val safeId = sanitizeDocId(categoryId, "cat")
        val docPath = "categories/$safeId"
        return try {
            requireUserId()
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateAppLinks(telegramUrl: String, youtubeUrl: String): Result<Unit> {
        val docPath = "app_config/links"
        return try {
            val uid = requireUserId()
            val cleanTelegram = telegramUrl.trim().ifBlank { AppLinksConfig.DEFAULT_TELEGRAM_PLACEHOLDER }.take(500)
            val cleanYoutube = youtubeUrl.trim().ifBlank { AppLinksConfig.DEFAULT_YOUTUBE_PLACEHOLDER }.take(500)
            val docRef = db.document(docPath)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "telegramUrl" to cleanTelegram,
                        "youtubeUrl" to cleanYoutube,
                        "updatedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "telegramUrl" to cleanTelegram,
                        "youtubeUrl" to cleanYoutube,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
