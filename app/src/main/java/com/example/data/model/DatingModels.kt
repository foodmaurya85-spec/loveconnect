package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class PlanTier { FREE, PREMIUM }
enum class VerificationStatus { UNVERIFIED, PENDING, VERIFIED }
enum class GenderFilter { ALL, WOMEN, MEN, NON_BINARY }
enum class SwipeAction { LIKE, PASS, SUPER_LIKE }
enum class LikeStatus { PENDING, MATCHED, DISMISSED }
enum class MatchStatus { ACTIVE, UNMATCHED, BLOCKED }
enum class MessageType { TEXT, IMAGE, VOICE }
enum class CallType { VOICE, VIDEO }
enum class CallStatus { RINGING, CONNECTED, ENDED, REJECTED }
enum class NotificationCategory { MATCH, LIKE, MESSAGE, CALL, SAFETY }
enum class ReportReason(val label: String) {
    FAKE_PROFILE("Fake profile or impersonation"),
    INAPPROPRIATE_PHOTOS("Inappropriate or explicit photos"),
    HARASSMENT("Harassment or abusive messages"),
    UNDERAGE_SUSPECTED("Suspected user under 18"),
    SPAM("Spam or scam solicitation")
}

inline fun <reified T : Enum<T>> safeEnumValueOf(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String? = null,
    val phoneNumber: String? = null,
    val dateOfBirth: String = "",
    val ageVerified18Plus: Boolean = false,
    val verificationStatus: String = VerificationStatus.UNVERIFIED.name,
    val planTier: String = PlanTier.FREE.name,
    val dailyLikesRemaining: Long = 20L,
    val superLikesRemaining: Long = 1L,
    val boostActiveUntilMs: Long = 0L,
    val preferredDistanceKm: Long = 25L,
    val minAgeFilter: Long = 18L,
    val maxAgeFilter: Long = 45L,
    val genderFilter: String = GenderFilter.ALL.name,
    val hideDistance: Boolean = false,
    val hideOnlineStatus: Boolean = false,
    val readReceiptsEnabled: Boolean = true,
    val pushMatchesEnabled: Boolean = true,
    val pushMessagesEnabled: Boolean = true,
    val pushCallsEnabled: Boolean = true,
    val blockedUserIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val plan: PlanTier get() = safeEnumValueOf(planTier, PlanTier.FREE)
    val verification: VerificationStatus get() = safeEnumValueOf(verificationStatus, VerificationStatus.UNVERIFIED)
    val filterGender: GenderFilter get() = safeEnumValueOf(genderFilter, GenderFilter.ALL)
}

@Keep
@IgnoreExtraProperties
data class DatingProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val age: Long = 18L,
    val gender: String = "Woman",
    val city: String = "",
    val approxLatBucket: Double = 37.75,
    val approxLngBucket: Double = -122.45,
    val profession: String = "",
    val education: String = "",
    val bio: String = "",
    val relationshipGoal: String = "Serious Relationship",
    val interests: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val photoKeys: List<String> = emptyList(),
    val verifiedBadge: Boolean = false,
    val onlineStatus: String = "ONLINE",
    val boostedUntilMs: Long = 0L,
    val discoverable: Boolean = true,
    val reportCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val primaryPhotoKey: String get() = photoKeys.firstOrNull().orEmpty()
}

@Keep
@IgnoreExtraProperties
data class SwipeDecision(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val targetName: String = "",
    val targetPhotoKey: String = "",
    val targetAge: Long = 18L,
    val action: String = SwipeAction.LIKE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IncomingLike(
    @DocumentId val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val fromName: String = "",
    val fromAge: Long = 18L,
    val fromCity: String = "",
    val fromPhotoKey: String = "",
    val superLike: Boolean = false,
    val status: String = LikeStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRoom(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val userAId: String = "",
    val userBId: String = "",
    val userAName: String = "",
    val userBName: String = "",
    val userAPhotoKey: String = "",
    val userBPhotoKey: String = "",
    val userAAge: Long = 18L,
    val userBAge: Long = 18L,
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    val typingUserId: String = "",
    val status: String = MatchStatus.ACTIVE.name,
    val unreadCountA: Long = 0L,
    val unreadCountB: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun peerId(myUid: String): String = if (userAId == myUid) userBId else userAId
    fun peerName(myUid: String): String = if (userAId == myUid) userBName else userAName
    fun peerPhotoKey(myUid: String): String = if (userAId == myUid) userBPhotoKey else userAPhotoKey
    fun peerAge(myUid: String): Long = if (userAId == myUid) userBAge else userAAge
    fun myUnreadCount(myUid: String): Long = if (userAId == myUid) unreadCountA else unreadCountB
    fun isPeerTyping(myUid: String): Boolean = typingUserId.isNotBlank() && typingUserId != myUid
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val senderId: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    val messageType: String = MessageType.TEXT.name,
    val mediaLabel: String = "",
    val voiceDurationSec: Long = 0L,
    val readByRecipient: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val type: MessageType get() = safeEnumValueOf(messageType, MessageType.TEXT)
}

@Keep
@IgnoreExtraProperties
data class CallSession(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val calleeId: String = "",
    val calleeName: String = "",
    val participantUids: List<String> = emptyList(),
    val callType: String = CallType.VIDEO.name,
    val status: String = CallStatus.RINGING.name,
    val durationSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val type: CallType get() = safeEnumValueOf(callType, CallType.VIDEO)
    val callStatus: CallStatus get() = safeEnumValueOf(status, CallStatus.RINGING)
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NotificationCategory.MATCH.name,
    val relatedId: String = "",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val categoryEnum: NotificationCategory
        get() = safeEnumValueOf(category, NotificationCategory.MATCH)
}

@Keep
@IgnoreExtraProperties
data class SafetyReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reportedUserId: String = "",
    val reason: String = ReportReason.FAKE_PROFILE.name,
    val details: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface AgeVerificationResult {
    data object Empty : AgeVerificationResult
    data class Invalid(val message: String) : AgeVerificationResult
    data class Underage(val age: Int) : AgeVerificationResult
    data class Verified(val age: Int) : AgeVerificationResult
}

object AgeAndGeoUtils {
    private val DOB_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    /**
     * Validates a YYYY-MM-DD birth date against [referenceDate] (default: current local date),
     * rejecting malformed strings, non-existent calendar dates (e.g. Feb 30), and future dates,
     * and checks whether the user is at least 18 years old.
     */
    fun verifyAdultAge(
        dobString: String,
        referenceDate: java.util.Calendar = java.util.Calendar.getInstance()
    ): AgeVerificationResult {
        val trimmed = dobString.trim()
        if (trimmed.isEmpty()) return AgeVerificationResult.Empty
        if (!DOB_REGEX.matches(trimmed)) {
            return AgeVerificationResult.Invalid("Use format YYYY-MM-DD (e.g., 1998-06-15).")
        }

        val parts = trimmed.split("-")
        val year = parts[0].toIntOrNull()
            ?: return AgeVerificationResult.Invalid("Invalid birth year.")
        val month = parts[1].toIntOrNull()
            ?: return AgeVerificationResult.Invalid("Invalid birth month.")
        val day = parts[2].toIntOrNull()
            ?: return AgeVerificationResult.Invalid("Invalid birth day.")

        val curYear = referenceDate.get(java.util.Calendar.YEAR)
        val curMonth = referenceDate.get(java.util.Calendar.MONTH) + 1
        val curDay = referenceDate.get(java.util.Calendar.DAY_OF_MONTH)

        if (year < 1900 || year > curYear) {
            return AgeVerificationResult.Invalid("Enter a valid birth year between 1900 and $curYear.")
        }
        if (month !in 1..12 || day !in 1..31) {
            return AgeVerificationResult.Invalid("Enter a valid calendar month and day.")
        }

        // Reject impossible calendar dates such as 1999-02-30, 2001-04-31, or non-leap Feb 29
        try {
            java.util.Calendar.getInstance().apply {
                isLenient = false
                clear()
                set(year, month - 1, day)
                timeInMillis
            }
        } catch (_: IllegalArgumentException) {
            return AgeVerificationResult.Invalid("That calendar date does not exist.")
        }

        val isFutureDate = (year > curYear) ||
            (year == curYear && month > curMonth) ||
            (year == curYear && month == curMonth && day > curDay)
        if (isFutureDate) {
            return AgeVerificationResult.Invalid("Birth date cannot be in the future.")
        }

        var age = curYear - year
        if (curMonth < month || (curMonth == month && curDay < day)) {
            age--
        }

        return when {
            age < 18 -> AgeVerificationResult.Underage(age)
            age > 100 -> AgeVerificationResult.Invalid("Age must be between 18 and 100.")
            else -> AgeVerificationResult.Verified(age)
        }
    }

    /**
     * Parses YYYY-MM-DD and computes exact age in years as of [referenceDate].
     * Returns null if blank, invalid format, impossible calendar date, or future date.
     */
    fun calculateAge(
        dobString: String,
        referenceDate: java.util.Calendar = java.util.Calendar.getInstance()
    ): Int? = when (val result = verifyAdultAge(dobString, referenceDate)) {
        is AgeVerificationResult.Verified -> result.age
        is AgeVerificationResult.Underage -> result.age
        is AgeVerificationResult.Empty, is AgeVerificationResult.Invalid -> null
    }

    fun formatUtcMillisAsDob(utcMillis: Long): String {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val year = cal.get(java.util.Calendar.YEAR)
        val month = cal.get(java.util.Calendar.MONTH) + 1
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun dobToUtcMillis(dobString: String): Long? {
        if (!DOB_REGEX.matches(dobString.trim())) return null
        val parts = dobString.trim().split("-")
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        return try {
            java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                isLenient = false
                clear()
                set(year, month - 1, day, 12, 0, 0)
                timeInMillis
            }.timeInMillis
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /**
     * Rounds coordinates to ~5 km grid buckets so exact home addresses are never stored or shared.
     */
    fun roundToCoarseBucket(value: Double): Double =
        (value * 20.0).roundToInt() / 20.0

    fun approxDistanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt().coerceAtLeast(1)
    }

    val CITY_COORDINATES = mapOf(
        "San Francisco" to (37.75 to -122.45),
        "Oakland" to (37.80 to -122.25),
        "San Jose" to (37.35 to -121.90),
        "New York" to (40.70 to -74.00),
        "Brooklyn" to (40.65 to -73.95),
        "Los Angeles" to (34.05 to -118.25),
        "Seattle" to (47.60 to -122.35),
        "Austin" to (30.25 to -97.75),
        "Chicago" to (41.90 to -87.65),
        "London" to (51.50 to -0.10)
    )
}

object CuratedCommunityProfiles {
    val samples: List<DatingProfile> = listOf(
        DatingProfile(
            id = "community_claire_26",
            userId = "community_claire_26",
            displayName = "Claire",
            age = 26L,
            gender = "Woman",
            city = "San Francisco",
            approxLatBucket = 37.75,
            approxLngBucket = -122.45,
            profession = "Product Designer",
            education = "RISD",
            bio = "Pour-over coffee enthusiast, ceramics beginner, and golden hour trail runner. Looking for someone kind who loves spontaneous weekend road trips.",
            relationshipGoal = "Serious Relationship",
            interests = listOf("Coffee", "Design", "Hiking", "Ceramics", "Travel"),
            languages = listOf("English", "French"),
            photoKeys = listOf("sample_1", "sample_3"),
            verifiedBadge = true,
            onlineStatus = "ONLINE",
            discoverable = true
        ),
        DatingProfile(
            id = "community_liam_28",
            userId = "community_liam_28",
            displayName = "Liam",
            age = 28L,
            gender = "Man",
            city = "Oakland",
            approxLatBucket = 37.80,
            approxLngBucket = -122.25,
            profession = "Architectural Photographer",
            education = "UC Berkeley",
            bio = "Chasing twilight skylines, jazz vinyls, and neighborhood ramen spots. Bonus points if you can beat me at trivia.",
            relationshipGoal = "Serious Relationship",
            interests = listOf("Photography", "Jazz", "Cooking", "Architecture", "Cinema"),
            languages = listOf("English", "Spanish"),
            photoKeys = listOf("sample_2", "sample_4"),
            verifiedBadge = true,
            onlineStatus = "ONLINE",
            discoverable = true
        ),
        DatingProfile(
            id = "community_maya_25",
            userId = "community_maya_25",
            displayName = "Maya",
            age = 25L,
            gender = "Woman",
            city = "San Francisco",
            approxLatBucket = 37.75,
            approxLngBucket = -122.40,
            profession = "Botanical Researcher",
            education = "Stanford University",
            bio = "Conservatory afternoons, farmers market Sundays, and acoustic guitar. Seeking genuine laughs and deep conversations.",
            relationshipGoal = "Marriage",
            interests = listOf("Botany", "Music", "Yoga", "Reading", "Cooking"),
            languages = listOf("English", "Hindi"),
            photoKeys = listOf("sample_3", "sample_1"),
            verifiedBadge = true,
            onlineStatus = "RECENT",
            discoverable = true
        ),
        DatingProfile(
            id = "community_noah_29",
            userId = "community_noah_29",
            displayName = "Noah",
            age = 29L,
            gender = "Man",
            city = "San Jose",
            approxLatBucket = 37.35,
            approxLngBucket = -121.90,
            profession = "Robotics Engineer",
            education = "Carnegie Mellon",
            bio = "Coastal cliff hikes, ocean kayaking, and sourdough experiments. Let's explore hidden coves or try a new pastry shop.",
            relationshipGoal = "Friendship",
            interests = listOf("Hiking", "Kayaking", "Baking", "Tech", "Travel"),
            languages = listOf("English", "German"),
            photoKeys = listOf("sample_4", "sample_2"),
            verifiedBadge = true,
            onlineStatus = "ONLINE",
            discoverable = true
        )
    )
}
