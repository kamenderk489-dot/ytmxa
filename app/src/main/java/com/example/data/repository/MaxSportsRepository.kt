package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.ADMIN_BOOTSTRAP_EMAIL
import com.example.data.model.ALL_SPORTS
import com.example.data.model.AdminLog
import com.example.data.model.AppBanner
import com.example.data.model.AppNotification
import com.example.data.model.AppSettingsConfig
import com.example.data.model.NewsItem
import com.example.data.model.Prediction
import com.example.data.model.PredictionStatus
import com.example.data.model.SportMatch
import com.example.data.model.UserProfile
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

class MaxSportsRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to continue.")
        }
        return uid
    }

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    private fun <T> Flow<T>.logAndRethrow(
        operationType: OperationType,
        path: String,
        uidForGuard: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uidForGuard) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    suspend fun ensureUserProfile(): Result<UserProfile> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val profile = existing.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(id = uid, userId = uid)
                Result.success(profile)
            } else {
                val user = auth.currentUser
                val name = user?.displayName?.takeIf { it.isNotBlank() }?.take(80)
                    ?: user?.email?.substringBefore("@")?.take(80)
                    ?: "Sports Fan"
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", name)
                    user?.email?.takeIf { it.isNotBlank() }?.let { put("email", it.take(160)) }
                    user?.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.let { put("photoUrl", it.take(500)) }
                    put("virtualPoints", 1250L)
                    put("favouriteTeams", listOf("IND", "MCI", "LAL"))
                    put("favouriteSports", listOf("Cricket", "Football", "Basketball"))
                    put("blocked", false)
                    put("role", "user")
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
                val welcomeNotif = mapOf(
                    "title" to "Welcome to MAX SPORTS",
                    "body" to "You received 1,250 free virtual points for match predictions. Tap Refresh Live Scores for real-time updates!",
                    "type" to "welcome",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                docRef.collection("notifications").document("welcome_1").set(welcomeNotif).await()
                val created = docRef.get().await().toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = name,
                    email = user?.email.orEmpty(),
                    photoUrl = user?.photoUrl?.toString().orEmpty(),
                )
                Result.success(created)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.GET, path, uid)
        )
    }

    fun observeMatches(): Flow<List<SportMatch>> = flow {
        val uid = requireUserId()
        val path = "matches"
        emitAll(
            db.collection(path)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SportMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeNews(): Flow<List<NewsItem>> = flow {
        val uid = requireUserId()
        val path = "news"
        emitAll(
            db.collection(path)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(NewsItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeBanners(): Flow<List<AppBanner>> = flow {
        val uid = requireUserId()
        val path = "banners"
        emitAll(
            db.collection(path)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeSettings(): Flow<AppSettingsConfig> = flow {
        val uid = requireUserId()
        val path = "app_settings/global"
        emitAll(
            db.collection("app_settings").document("global")
                .snapshots()
                .map { snap ->
                    snap.toObject(AppSettingsConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppSettingsConfig()
                }
                .logAndRethrow(OperationType.GET, path, uid)
        )
    }

    fun observePredictions(): Flow<List<Prediction>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/predictions"
        emitAll(
            db.collection("users").document(uid).collection("predictions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Prediction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeNotifications(): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        val path = "users"
        emitAll(
            db.collection(path)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeAdminLogs(): Flow<List<AdminLog>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        val path = "admin_logs"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun updateProfilePreferences(
        displayName: String,
        favouriteTeams: List<String>,
        favouriteSports: List<String>,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "favouriteTeams" to favouriteTeams.distinct().take(20),
                    "favouriteSports" to favouriteSports.distinct().take(12),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun placeFreePrediction(
        matchId: String,
        matchLabel: String,
        pickedTeam: String,
        points: Long,
        currentBalance: Long,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        require(points in 10L..500L) { "Prediction points must be between 10 and 500." }
        if (currentBalance < points) {
            return Result.failure(IllegalArgumentException("Not enough free virtual points."))
        }
        val userRef = db.collection("users").document(uid)
        val predRef = userRef.collection("predictions").document()
        val notifRef = userRef.collection("notifications").document()
        val sanitizedMatchId = matchId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "match" }.take(100)
        return try {
            val batch = db.batch()
            batch.set(
                predRef,
                mapOf(
                    "userId" to uid,
                    "matchId" to sanitizedMatchId,
                    "matchLabel" to matchLabel.take(80),
                    "pickedTeam" to pickedTeam.take(60),
                    "pointsWagered" to points,
                    "status" to PredictionStatus.PENDING.wire,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "virtualPoints" to (currentBalance - points).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                notifRef,
                mapOf(
                    "title" to "Prediction Locked: $pickedTeam",
                    "body" to "You predicted $pickedTeam in $matchLabel using $points free virtual points.",
                    "type" to "prediction",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, predRef.path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid/notifications/$notificationId"
        return try {
            db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
                .update(mapOf("read" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN ACTIONS ---

    private suspend fun logAdminAction(action: String, target: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            db.collection("admin_logs").document().set(
                mapOf(
                    "adminUid" to uid,
                    "action" to action.take(80),
                    "target" to target.take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "admin_logs")
        }
    }

    suspend fun saveMatch(match: SportMatch): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val isNew = match.id.isBlank()
        val docRef = if (isNew) {
            db.collection("matches").document()
        } else {
            db.collection("matches").document(match.id)
        }
        return try {
            val baseMap = buildMap<String, Any> {
                put("tournament", match.tournament.trim().ifBlank { "Championship" }.take(100))
                put("sport", if (match.sport in ALL_SPORTS) match.sport else "Cricket")
                put("teamAName", match.teamAName.trim().take(60))
                put("teamAShort", match.teamAShort.trim().uppercase().take(10))
                put("teamAColor", match.teamAColor)
                put("teamAScore", match.teamAScore.trim().take(40))
                put("teamAInfo", match.teamAInfo.trim().take(60))
                put("teamBName", match.teamBName.trim().take(60))
                put("teamBShort", match.teamBShort.trim().uppercase().take(10))
                put("teamBColor", match.teamBColor)
                put("teamBScore", match.teamBScore.trim().take(40))
                put("teamBInfo", match.teamBInfo.trim().take(60))
                put("status", match.status)
                put("statusNote", match.statusNote.trim().take(140))
                put("dateLabel", match.dateLabel.trim().take(40))
                put("timeLabel", match.timeLabel.trim().take(40))
                put("countdown", match.countdown.trim().take(40))
                put("venue", match.venue.trim().take(120))
                put("timer", match.timer.trim().take(30))
                put("recentBalls", match.recentBalls.take(12))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            if (isNew) {
                docRef.set(
                    baseMap + mapOf(
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                logAdminAction("CREATE_MATCH", "${match.teamAShort} vs ${match.teamBShort}")
            } else {
                docRef.update(baseMap).await()
                logAdminAction("UPDATE_MATCH", "${match.teamAShort} vs ${match.teamBShort}")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteMatch(matchId: String, label: String): Result<Unit> {
        val path = "matches/$matchId"
        return try {
            requireUserId()
            db.collection("matches").document(matchId).delete().await()
            logAdminAction("DELETE_MATCH", label)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveNews(item: NewsItem): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = db.collection("news").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to item.title.trim().take(160),
                    "summary" to item.summary.trim().take(800),
                    "sport" to item.sport.trim().ifBlank { "Cricket" }.take(30),
                    "source" to item.source.trim().ifBlank { "MAX SPORTS" }.take(80),
                    "publishedLabel" to item.publishedLabel.ifBlank { "Just now" }.take(40),
                    "highlightTag" to item.highlightTag.ifBlank { "Breaking" }.take(40),
                    "videoHighlight" to item.videoHighlight,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            logAdminAction("PUBLISH_NEWS", item.title.take(80))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteNews(newsId: String, title: String): Result<Unit> {
        val path = "news/$newsId"
        return try {
            requireUserId()
            db.collection("news").document(newsId).delete().await()
            logAdminAction("DELETE_NEWS", title.take(80))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBanner(banner: AppBanner): Result<Unit> {
        val docRef = db.collection("banners").document()
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    "title" to banner.title.trim().take(100),
                    "subtitle" to banner.subtitle.trim().take(140),
                    "badge" to banner.badge.trim().ifBlank { "FEATURED" }.take(30),
                    "ctaLabel" to banner.ctaLabel.trim().ifBlank { "View Details" }.take(30),
                    "sport" to banner.sport.trim().ifBlank { "Cricket" }.take(30),
                    "active" to banner.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            logAdminAction("CREATE_BANNER", banner.title.take(80))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleUserBlocked(targetUserId: String, blocked: Boolean): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            logAdminAction(if (blocked) "BLOCK_USER" else "UNBLOCK_USER", targetUserId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(config: AppSettingsConfig): Result<Unit> {
        val docRef = db.collection("app_settings").document("global")
        return try {
            requireUserId()
            val exists = docRef.get().await().exists()
            val payload = mapOf(
                "appTagline" to config.appTagline.trim().ifBlank { "WATCH. PLAY. FOLLOW." }.take(80),
                "predictionsEnabled" to config.predictionsEnabled,
                "sportsEnabled" to config.sportsEnabled.ifEmpty { ALL_SPORTS },
                "apiProviderNote" to config.apiProviderNote.trim().take(200),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (exists) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            logAdminAction("UPDATE_SETTINGS", config.appTagline)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }
}
