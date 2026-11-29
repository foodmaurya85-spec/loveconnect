package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AgeAndGeoUtils
import com.example.data.model.AgeVerificationResult
import com.example.data.model.AppNotification
import com.example.data.model.CallSession
import com.example.data.model.CallStatus
import com.example.data.model.CallType
import com.example.data.model.ChatMessage
import com.example.data.model.DatingProfile
import com.example.data.model.GenderFilter
import com.example.data.model.IncomingLike
import com.example.data.model.LikeStatus
import com.example.data.model.MatchRoom
import com.example.data.model.MatchStatus
import com.example.data.model.MessageType
import com.example.data.model.NotificationCategory
import com.example.data.model.PlanTier
import com.example.data.model.ReportReason
import com.example.data.model.SwipeAction
import com.example.data.model.SwipeDecision
import com.example.data.model.UserAccount
import com.example.data.model.VerificationStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class SwipeResult(
    val matchedRoom: MatchRoom? = null
)

class LoveConnectRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun handleStreamError(error: Throwable, operation: OperationType, path: String, expectedUid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    fun observeUserAccount(userId: String): Flow<UserAccount?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user account observation" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { handleStreamError(it, OperationType.GET, path, uid) }
        )
    }

    fun observeMyProfile(userId: String): Flow<DatingProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile observation" }
        val path = "profiles/$uid"
        emitAll(
            db.collection("profiles").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(DatingProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { handleStreamError(it, OperationType.GET, path, uid) }
        )
    }

    fun observeDiscoverProfiles(userId: String): Flow<List<DatingProfile>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "profiles"
        emitAll(
            db.collection(path)
                .whereEqualTo("discoverable", true)
                .whereGreaterThanOrEqualTo("age", 18L)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DatingProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeSwipes(userId: String): Flow<List<SwipeDecision>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/swipes"
        emitAll(
            db.collection("users").document(uid).collection("swipes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SwipeDecision::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeIncomingLikes(userId: String): Flow<List<IncomingLike>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "incomingLikes"
        emitAll(
            db.collection(path)
                .whereEqualTo("toUserId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(IncomingLike::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == LikeStatus.PENDING.name }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { handleStreamError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeMatches(userId: String): Flow<List<MatchRoom>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "matches"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == MatchStatus.ACTIVE.name }
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { handleStreamError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeMessages(matchId: String, userId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "matches/$matchId/messages"
        emitAll(
            db.collection("matches").document(matchId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { handleStreamError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeCalls(userId: String): Flow<List<CallSession>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "calls"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CallSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { handleStreamError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { handleStreamError(it, OperationType.LIST, path, uid) }
        )
    }

    suspend fun saveInitialOrUpdatedProfile(
        displayName: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        profession: String,
        education: String,
        relationshipGoal: String,
        bio: String,
        interests: List<String>,
        languages: List<String>,
        photoKeys: List<String>,
        phoneNumber: String?,
        existingAccount: UserAccount?,
        existingProfile: DatingProfile?
    ): Result<Unit> {
        var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(40)
            require(cleanName.length >= 2) { "Name must be at least 2 characters." }
            val computedAge = when (val ageCheck = AgeAndGeoUtils.verifyAdultAge(dateOfBirth)) {
                is AgeVerificationResult.Verified -> ageCheck.age
                is AgeVerificationResult.Underage ->
                    throw IllegalArgumentException("You must be at least 18 years old to register on LoveConnect.")
                is AgeVerificationResult.Invalid ->
                    throw IllegalArgumentException(ageCheck.message)
                AgeVerificationResult.Empty ->
                    throw IllegalArgumentException("Please enter your birth date to verify you are 18 or older.")
            }
            val cleanCity = city.trim().take(60)
            require(cleanCity.length >= 2) { "Please enter your city." }
            val safePhotos = photoKeys.filter { it.isNotBlank() }.take(6).ifEmpty { listOf("sample_1") }
            val safeInterests = interests.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
            val safeLanguages = languages.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(8)
            val safeGender = if (gender in listOf("Woman", "Man", "Non-binary")) gender else "Woman"
            val safeGoal = if (relationshipGoal in listOf("Serious Relationship", "Friendship", "Marriage")) relationshipGoal else "Serious Relationship"
            val coords = AgeAndGeoUtils.CITY_COORDINATES[cleanCity] ?: (37.75 to -122.45)

            val userRef = db.collection("users").document(uid)
            currentPath = userRef.path
            if (existingAccount == null) {
                val accountMap = mapOf(
                    "userId" to uid,
                    "email" to auth.currentUser?.email?.take(120),
                    "phoneNumber" to phoneNumber?.trim()?.takeIf { it.isNotEmpty() }?.take(30),
                    "dateOfBirth" to dateOfBirth.trim(),
                    "ageVerified18Plus" to true,
                    "verificationStatus" to VerificationStatus.UNVERIFIED.name,
                    "planTier" to PlanTier.FREE.name,
                    "dailyLikesRemaining" to 20L,
                    "superLikesRemaining" to 1L,
                    "boostActiveUntilMs" to 0L,
                    "preferredDistanceKm" to 25L,
                    "minAgeFilter" to 18L,
                    "maxAgeFilter" to 45L,
                    "genderFilter" to GenderFilter.ALL.name,
                    "hideDistance" to false,
                    "hideOnlineStatus" to false,
                    "readReceiptsEnabled" to true,
                    "pushMatchesEnabled" to true,
                    "pushMessagesEnabled" to true,
                    "pushCallsEnabled" to true,
                    "blockedUserIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(accountMap).await()
            } else if (!phoneNumber.isNullOrBlank() && phoneNumber != existingAccount.phoneNumber) {
                userRef.update(
                    mapOf(
                        "phoneNumber" to phoneNumber.trim().take(30),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val profileRef = db.collection("profiles").document(uid)
            currentPath = profileRef.path
            if (existingProfile == null) {
                val profileMap = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "age" to computedAge.toLong(),
                    "gender" to safeGender,
                    "city" to cleanCity,
                    "approxLatBucket" to AgeAndGeoUtils.roundToCoarseBucket(coords.first),
                    "approxLngBucket" to AgeAndGeoUtils.roundToCoarseBucket(coords.second),
                    "profession" to profession.trim().take(60),
                    "education" to education.trim().take(80),
                    "bio" to bio.trim().take(300),
                    "relationshipGoal" to safeGoal,
                    "interests" to safeInterests,
                    "languages" to safeLanguages,
                    "photoKeys" to safePhotos,
                    "verifiedBadge" to false,
                    "onlineStatus" to "ONLINE",
                    "boostedUntilMs" to 0L,
                    "discoverable" to true,
                    "reportCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profileRef.set(profileMap).await()
                createNotificationInternal(
                    uid = uid,
                    title = "Welcome to LoveConnect",
                    body = "Your 18+ verified profile is live. Swipe thoughtfully and stay safe.",
                    category = NotificationCategory.SAFETY,
                    relatedId = uid
                )
            } else {
                profileRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "age" to computedAge.toLong(),
                        "gender" to safeGender,
                        "city" to cleanCity,
                        "approxLatBucket" to AgeAndGeoUtils.roundToCoarseBucket(coords.first),
                        "approxLngBucket" to AgeAndGeoUtils.roundToCoarseBucket(coords.second),
                        "profession" to profession.trim().take(60),
                        "education" to education.trim().take(80),
                        "bio" to bio.trim().take(300),
                        "relationshipGoal" to safeGoal,
                        "interests" to safeInterests,
                        "languages" to safeLanguages,
                        "photoKeys" to safePhotos,
                        "discoverable" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun recordSwipe(
        myProfile: DatingProfile,
        myAccount: UserAccount,
        target: DatingProfile,
        action: SwipeAction
    ): Result<SwipeResult> {
        var currentPath = "users/${myProfile.userId}/swipes/${target.userId}"
        return try {
            val uid = requireUserId()
            require(target.userId.isNotBlank() && target.userId != uid) { "Invalid target profile" }
            if (action == SwipeAction.LIKE && myAccount.plan == PlanTier.FREE && myAccount.dailyLikesRemaining <= 0L) {
                return Result.failure(IllegalStateException("Daily like limit reached. Upgrade to Premium for unlimited likes."))
            }
            if (action == SwipeAction.SUPER_LIKE && myAccount.superLikesRemaining <= 0L) {
                return Result.failure(IllegalStateException("No Super Likes remaining today. Upgrade to Premium for 5 daily Super Likes."))
            }

            // 1. Write swipe record
            val swipeRef = db.collection("users").document(uid).collection("swipes").document(target.userId)
            currentPath = swipeRef.path
            swipeRef.set(
                mapOf(
                    "userId" to uid,
                    "targetUserId" to target.userId,
                    "targetName" to target.displayName.take(40),
                    "targetPhotoKey" to target.primaryPhotoKey.take(500),
                    "targetAge" to target.age.coerceIn(18L, 100L),
                    "action" to action.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // 2. Update swipe quotas if needed
            if (action == SwipeAction.LIKE && myAccount.plan == PlanTier.FREE) {
                val userRef = db.collection("users").document(uid)
                currentPath = userRef.path
                userRef.update(
                    mapOf(
                        "dailyLikesRemaining" to (myAccount.dailyLikesRemaining - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (action == SwipeAction.SUPER_LIKE) {
                val userRef = db.collection("users").document(uid)
                currentPath = userRef.path
                userRef.update(
                    mapOf(
                        "superLikesRemaining" to (myAccount.superLikesRemaining - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            var matchedRoom: MatchRoom? = null
            if (action == SwipeAction.LIKE || action == SwipeAction.SUPER_LIKE) {
                val isCommunitySample = target.userId.startsWith("community_")
                var mutualDetected = isCommunitySample && (
                    action == SwipeAction.SUPER_LIKE ||
                        target.userId == "community_claire_26" ||
                        target.userId == "community_liam_28"
                )

                if (!isCommunitySample) {
                    // Record incomingLike for target user
                    val likeId = "${uid}_${target.userId}"
                    val likeRef = db.collection("incomingLikes").document(likeId)
                    currentPath = likeRef.path
                    likeRef.set(
                        mapOf(
                            "fromUserId" to uid,
                            "toUserId" to target.userId,
                            "fromName" to myProfile.displayName.take(40),
                            "fromAge" to myProfile.age.coerceIn(18L, 100L),
                            "fromCity" to myProfile.city.take(60),
                            "fromPhotoKey" to myProfile.primaryPhotoKey.take(500),
                            "superLike" to (action == SwipeAction.SUPER_LIKE),
                            "status" to LikeStatus.PENDING.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()

                    // Check if target already liked us
                    val reverseLikeRef = db.collection("incomingLikes").document("${target.userId}_$uid")
                    val reverseSnap = reverseLikeRef.get().await()
                    if (reverseSnap.exists() && reverseSnap.getString("status") == LikeStatus.PENDING.name) {
                        mutualDetected = true
                        reverseLikeRef.update(
                            mapOf(
                                "status" to LikeStatus.MATCHED.name,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }

                if (mutualDetected) {
                    matchedRoom = createMatchRoomInternal(myProfile, target)
                }
            }

            Result.success(SwipeResult(matchedRoom = matchedRoom))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    private suspend fun createMatchRoomInternal(myProfile: DatingProfile, target: DatingProfile): MatchRoom {
        val sorted = listOf(myProfile, target).sortedBy { it.userId }
        val userA = sorted[0]
        val userB = sorted[1]
        val matchId = "${userA.userId}_${userB.userId}"
        val matchRef = db.collection("matches").document(matchId)
        val initialText = "Matched! Say hello to ${target.displayName}"
        val payload = mapOf(
            "participantUids" to listOf(userA.userId, userB.userId),
            "userAId" to userA.userId,
            "userBId" to userB.userId,
            "userAName" to userA.displayName.take(40),
            "userBName" to userB.displayName.take(40),
            "userAPhotoKey" to userA.primaryPhotoKey.take(500),
            "userBPhotoKey" to userB.primaryPhotoKey.take(500),
            "userAAge" to userA.age.coerceIn(18L, 100L),
            "userBAge" to userB.age.coerceIn(18L, 100L),
            "lastMessage" to initialText.take(300),
            "lastMessageSenderId" to myProfile.userId,
            "typingUserId" to "",
            "status" to MatchStatus.ACTIVE.name,
            "unreadCountA" to 0L,
            "unreadCountB" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        matchRef.set(payload).await()
        createNotificationInternal(
            uid = myProfile.userId,
            title = "It's a Match with ${target.displayName}!",
            body = "You and ${target.displayName} liked each other. Start a conversation.",
            category = NotificationCategory.MATCH,
            relatedId = matchId
        )
        return MatchRoom(
            id = matchId,
            participantUids = listOf(userA.userId, userB.userId),
            userAId = userA.userId,
            userBId = userB.userId,
            userAName = userA.displayName,
            userBName = userB.displayName,
            userAPhotoKey = userA.primaryPhotoKey,
            userBPhotoKey = userB.primaryPhotoKey,
            userAAge = userA.age,
            userBAge = userB.age,
            lastMessage = initialText,
            lastMessageSenderId = myProfile.userId,
            status = MatchStatus.ACTIVE.name
        )
    }

    suspend fun undoLastSwipe(lastSwipe: SwipeDecision): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/swipes/${lastSwipe.targetUserId}"
        return try {
            val verifiedUid = requireUserId()
            db.collection("users").document(verifiedUid)
                .collection("swipes").document(lastSwipe.targetUserId)
                .delete()
                .await()
            if (!lastSwipe.targetUserId.startsWith("community_") && lastSwipe.action != SwipeAction.PASS.name) {
                db.collection("incomingLikes").document("${verifiedUid}_${lastSwipe.targetUserId}")
                    .delete()
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToIncomingLike(
        myProfile: DatingProfile,
        like: IncomingLike,
        accept: Boolean
    ): Result<MatchRoom?> {
        val likePath = "incomingLikes/${like.id}"
        return try {
            val uid = requireUserId()
            require(like.toUserId == uid)
            val newStatus = if (accept) LikeStatus.MATCHED.name else LikeStatus.DISMISSED.name
            db.collection("incomingLikes").document(like.id).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val room = if (accept) {
                val peer = DatingProfile(
                    userId = like.fromUserId,
                    displayName = like.fromName,
                    age = like.fromAge,
                    city = like.fromCity,
                    photoKeys = listOf(like.fromPhotoKey)
                )
                createMatchRoomInternal(myProfile, peer)
            } else null
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, likePath)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        match: MatchRoom,
        text: String,
        messageType: MessageType = MessageType.TEXT,
        mediaLabel: String = "",
        voiceDurationSec: Long = 0L
    ): Result<Unit> {
        var currentPath = "matches/${match.id}/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotEmpty() || mediaLabel.isNotBlank()) { "Message cannot be empty" }
            val msgRef = db.collection("matches").document(match.id).collection("messages").document()
            currentPath = msgRef.path
            msgRef.set(
                mapOf(
                    "matchId" to match.id,
                    "senderId" to uid,
                    "participantUids" to match.participantUids,
                    "text" to cleanText,
                    "messageType" to messageType.name,
                    "mediaLabel" to mediaLabel.take(500),
                    "voiceDurationSec" to voiceDurationSec.coerceIn(0L, 300L),
                    "readByRecipient" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val summary = when (messageType) {
                MessageType.TEXT -> cleanText.take(300)
                MessageType.IMAGE -> "Sent a photo"
                MessageType.VOICE -> "Voice message (${voiceDurationSec}s)"
            }
            val matchRef = db.collection("matches").document(match.id)
            currentPath = matchRef.path
            val isUserA = match.userAId == uid
            matchRef.update(
                mapOf(
                    "lastMessage" to summary,
                    "lastMessageSenderId" to uid,
                    "typingUserId" to "",
                    "unreadCountA" to if (isUserA) 0L else match.unreadCountA + 1L,
                    "unreadCountB" to if (isUserA) match.unreadCountB + 1L else 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updateTypingStatus(matchId: String, isTyping: Boolean): Result<Unit> {
        val path = "matches/$matchId"
        return try {
            val uid = requireUserId()
            db.collection("matches").document(matchId).update(
                mapOf(
                    "typingUserId" to if (isTyping) uid else "",
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun markMessagesRead(match: MatchRoom, unreadMessages: List<ChatMessage>): Result<Unit> {
        val path = "matches/${match.id}"
        return try {
            val uid = requireUserId()
            val toMark = unreadMessages.filter { it.senderId != uid && !it.readByRecipient }
            for (msg in toMark) {
                db.collection("matches").document(match.id)
                    .collection("messages").document(msg.id)
                    .update(mapOf("readByRecipient" to true))
                    .await()
            }
            val isUserA = match.userAId == uid
            if ((isUserA && match.unreadCountA > 0L) || (!isUserA && match.unreadCountB > 0L)) {
                db.collection("matches").document(match.id).update(
                    mapOf(
                        if (isUserA) "unreadCountA" to 0L else "unreadCountB" to 0L,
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

    suspend fun startCall(
        match: MatchRoom,
        myName: String,
        callType: CallType
    ): Result<CallSession> {
        var path = "calls"
        return try {
            val uid = requireUserId()
            val calleeId = match.peerId(uid)
            val calleeName = match.peerName(uid)
            val callRef = db.collection("calls").document()
            path = callRef.path
            callRef.set(
                mapOf(
                    "matchId" to match.id,
                    "callerId" to uid,
                    "callerName" to myName.take(40).ifBlank { "You" },
                    "calleeId" to calleeId,
                    "calleeName" to calleeName.take(40),
                    "participantUids" to match.participantUids,
                    "callType" to callType.name,
                    "status" to CallStatus.RINGING.name,
                    "durationSec" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val session = CallSession(
                id = callRef.id,
                matchId = match.id,
                callerId = uid,
                callerName = myName,
                calleeId = calleeId,
                calleeName = calleeName,
                participantUids = match.participantUids,
                callType = callType.name,
                status = CallStatus.RINGING.name,
                durationSec = 0L
            )
            Result.success(session)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(callId: String, status: CallStatus, durationSec: Long): Result<Unit> {
        val path = "calls/$callId"
        return try {
            requireUserId()
            db.collection("calls").document(callId).update(
                mapOf(
                    "status" to status.name,
                    "durationSec" to durationSec.coerceIn(0L, 86400L),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun updateDiscoveryAndPrivacy(
        preferredDistanceKm: Long,
        minAgeFilter: Long,
        maxAgeFilter: Long,
        genderFilter: GenderFilter,
        hideDistance: Boolean,
        hideOnlineStatus: Boolean,
        readReceiptsEnabled: Boolean,
        pushMatchesEnabled: Boolean,
        pushMessagesEnabled: Boolean,
        pushCallsEnabled: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid"
        return try {
            val verifiedUid = requireUserId()
            val safeMin = minAgeFilter.coerceIn(18L, 99L)
            val safeMax = maxAgeFilter.coerceIn(safeMin, 100L)
            val safeDist = preferredDistanceKm.coerceIn(5L, 100L)
            db.collection("users").document(verifiedUid).update(
                mapOf(
                    "preferredDistanceKm" to safeDist,
                    "minAgeFilter" to safeMin,
                    "maxAgeFilter" to safeMax,
                    "genderFilter" to genderFilter.name,
                    "hideDistance" to hideDistance,
                    "hideOnlineStatus" to hideOnlineStatus,
                    "readReceiptsEnabled" to readReceiptsEnabled,
                    "pushMatchesEnabled" to pushMatchesEnabled,
                    "pushMessagesEnabled" to pushMessagesEnabled,
                    "pushCallsEnabled" to pushCallsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            path = "profiles/$verifiedUid"
            db.collection("profiles").document(verifiedUid).update(
                mapOf(
                    "onlineStatus" to if (hideOnlineStatus) "HIDDEN" else "ONLINE",
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun updateSubscriptionPlan(planTier: PlanTier): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid"
        return try {
            val verifiedUid = requireUserId()
            val isPremium = planTier == PlanTier.PREMIUM
            db.collection("users").document(verifiedUid).update(
                mapOf(
                    "planTier" to planTier.name,
                    "dailyLikesRemaining" to if (isPremium) 999L else 20L,
                    "superLikesRemaining" to if (isPremium) 5L else 1L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            createNotificationInternal(
                uid = verifiedUid,
                title = if (isPremium) "LoveConnect Premium Active" else "Plan Updated to Free",
                body = if (isPremium) "Unlimited likes, 5 daily Super Likes, Undo, and Who Liked You are unlocked." else "You are now on the Free plan.",
                category = NotificationCategory.SAFETY,
                relatedId = verifiedUid
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun activateBoost(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid"
        return try {
            val verifiedUid = requireUserId()
            val untilMs = System.currentTimeMillis() + 30L * 60L * 1000L
            db.collection("users").document(verifiedUid).update(
                mapOf(
                    "boostActiveUntilMs" to untilMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            path = "profiles/$verifiedUid"
            db.collection("profiles").document(verifiedUid).update(
                mapOf(
                    "boostedUntilMs" to untilMs,
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun completePhotoVerification(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid"
        return try {
            val verifiedUid = requireUserId()
            db.collection("users").document(verifiedUid).update(
                mapOf(
                    "verificationStatus" to VerificationStatus.VERIFIED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            path = "profiles/$verifiedUid"
            db.collection("profiles").document(verifiedUid).update(
                mapOf(
                    "verifiedBadge" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            createNotificationInternal(
                uid = verifiedUid,
                title = "Profile Verified",
                body = "Your Blue/Emerald Verification Badge is now visible on your dating profile.",
                category = NotificationCategory.SAFETY,
                relatedId = verifiedUid
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reportAndBlockUser(
        reportedUserId: String,
        reason: ReportReason,
        details: String,
        currentBlockedIds: List<String>,
        activeMatchId: String?
    ): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            require(reportedUserId.isNotBlank() && reportedUserId != uid)
            val reportRef = db.collection("reports").document()
            path = reportRef.path
            reportRef.set(
                mapOf(
                    "reporterId" to uid,
                    "reportedUserId" to reportedUserId,
                    "reason" to reason.name,
                    "details" to details.trim().take(500),
                    "status" to "SUBMITTED",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val updatedBlocked = (currentBlockedIds + reportedUserId).distinct().take(100)
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "blockedUserIds" to updatedBlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (!activeMatchId.isNullOrBlank()) {
                path = "matches/$activeMatchId"
                db.collection("matches").document(activeMatchId).update(
                    mapOf(
                        "status" to MatchStatus.BLOCKED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUserId: String, currentBlockedIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid"
        return try {
            val verifiedUid = requireUserId()
            val updated = currentBlockedIds.filter { it != targetUserId }
            db.collection("users").document(verifiedUid).update(
                mapOf(
                    "blockedUserIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun unmatch(matchId: String): Result<Unit> {
        val path = "matches/$matchId"
        return try {
            requireUserId()
            db.collection("matches").document(matchId).update(
                mapOf(
                    "status" to MatchStatus.UNMATCHED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid/notifications/$notificationId"
        return try {
            val verifiedUid = requireUserId()
            db.collection("users").document(verifiedUid)
                .collection("notifications").document(notificationId)
                .update(mapOf("readFlag" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid"
        return try {
            val verifiedUid = requireUserId()
            val swipes = db.collection("users").document(verifiedUid).collection("swipes").get().await()
            for (doc in swipes.documents) {
                doc.reference.delete().await()
            }
            val notifs = db.collection("users").document(verifiedUid).collection("notifications").get().await()
            for (doc in notifs.documents) {
                doc.reference.delete().await()
            }
            path = "profiles/$verifiedUid"
            db.collection("profiles").document(verifiedUid).delete().await()
            path = "users/$verifiedUid"
            db.collection("users").document(verifiedUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun createNotificationInternal(
        uid: String,
        title: String,
        body: String,
        category: NotificationCategory,
        relatedId: String
    ) {
        val notifRef = db.collection("users").document(uid).collection("notifications").document()
        notifRef.set(
            mapOf(
                "userId" to uid,
                "title" to title.take(80),
                "body" to body.take(240),
                "category" to category.name,
                "relatedId" to relatedId.take(128),
                "readFlag" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }
}
