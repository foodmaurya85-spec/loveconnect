package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AgeAndGeoUtils
import com.example.data.model.AppNotification
import com.example.data.model.CallSession
import com.example.data.model.CallStatus
import com.example.data.model.CallType
import com.example.data.model.ChatMessage
import com.example.data.model.CuratedCommunityProfiles
import com.example.data.model.DatingProfile
import com.example.data.model.GenderFilter
import com.example.data.model.IncomingLike
import com.example.data.model.MatchRoom
import com.example.data.model.MessageType
import com.example.data.model.PlanTier
import com.example.data.model.ReportReason
import com.example.data.model.SwipeAction
import com.example.data.model.SwipeDecision
import com.example.data.model.UserAccount
import com.example.data.repository.LoveConnectRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DiscoverCandidate(
    val profile: DatingProfile,
    val approxDistanceKm: Int
)

@OptIn(ExperimentalCoroutinesApi::class)
class LoveConnectViewModel(
    private val repository: LoveConnectRepository,
    val currentUserId: String
) : ViewModel() {

    private val _selectedInterestFilter = MutableStateFlow<String?>(null)
    val selectedInterestFilter: StateFlow<String?> = _selectedInterestFilter.asStateFlow()

    private val _activeMatchId = MutableStateFlow<String?>(null)
    val activeMatchId: StateFlow<String?> = _activeMatchId.asStateFlow()

    private val _activeCallSession = MutableStateFlow<CallSession?>(null)
    val activeCallSession: StateFlow<CallSession?> = _activeCallSession.asStateFlow()

    private val _celebrationMatch = MutableStateFlow<MatchRoom?>(null)
    val celebrationMatch: StateFlow<MatchRoom?> = _celebrationMatch.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userAccountState: StateFlow<UiState<UserAccount?>> =
        repository.observeUserAccount(currentUserId).toUiState("account")

    val myProfileState: StateFlow<UiState<DatingProfile?>> =
        repository.observeMyProfile(currentUserId).toUiState("profile")

    val swipesState: StateFlow<UiState<List<SwipeDecision>>> =
        repository.observeSwipes(currentUserId).toUiState("swipes")

    val incomingLikesState: StateFlow<UiState<List<IncomingLike>>> =
        repository.observeIncomingLikes(currentUserId).toUiState("likes")

    val matchesState: StateFlow<UiState<List<MatchRoom>>> =
        repository.observeMatches(currentUserId).toUiState("matches")

    val callsState: StateFlow<UiState<List<CallSession>>> =
        repository.observeCalls(currentUserId).toUiState("calls")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId).toUiState("notifications")

    val discoverDeckState: StateFlow<UiState<List<DiscoverCandidate>>> =
        combine(
            repository.observeUserAccount(currentUserId),
            repository.observeMyProfile(currentUserId),
            repository.observeDiscoverProfiles(currentUserId),
            repository.observeSwipes(currentUserId),
            _selectedInterestFilter
        ) { account, myProfile, remoteProfiles, swipes, interestFilter ->
            val swipedIds = swipes.map { it.targetUserId }.toSet()
            val blockedIds = account?.blockedUserIds?.toSet().orEmpty()
            val combinedPool = (remoteProfiles + CuratedCommunityProfiles.samples)
                .distinctBy { it.userId }
                .filter { candidate ->
                    candidate.userId != currentUserId &&
                        candidate.age >= 18L &&
                        candidate.discoverable &&
                        candidate.userId !in swipedIds &&
                        candidate.userId !in blockedIds
                }

            val myLat = myProfile?.approxLatBucket ?: 37.75
            val myLng = myProfile?.approxLngBucket ?: -122.45
            val minAge = account?.minAgeFilter ?: 18L
            val maxAge = account?.maxAgeFilter ?: 99L
            val maxDist = (account?.preferredDistanceKm ?: 100L).toInt()
            val genderFilter = account?.filterGender ?: GenderFilter.ALL

            combinedPool
                .map { profile ->
                    val dist = AgeAndGeoUtils.approxDistanceKm(
                        myLat, myLng, profile.approxLatBucket, profile.approxLngBucket
                    )
                    DiscoverCandidate(profile = profile, approxDistanceKm = dist)
                }
                .filter { candidate ->
                    val p = candidate.profile
                    val ageOk = p.age in minAge..maxAge
                    val genderOk = when (genderFilter) {
                        GenderFilter.ALL -> true
                        GenderFilter.WOMEN -> p.gender == "Woman"
                        GenderFilter.MEN -> p.gender == "Man"
                        GenderFilter.NON_BINARY -> p.gender == "Non-binary"
                    }
                    val distOk = candidate.approxDistanceKm <= maxDist || maxDist >= 100
                    val interestOk = interestFilter.isNullOrBlank() ||
                        p.interests.any { it.equals(interestFilter, ignoreCase = true) }
                    ageOk && genderOk && distOk && interestOk
                }
                .sortedByDescending { it.profile.boostedUntilMs }
        }.toUiState("discover profiles")

    val activeChatMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeMatchId.flatMapLatest { matchId ->
            if (matchId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeMessages(matchId, currentUserId)
        }.toUiState("messages")

    fun selectInterestFilter(interest: String?) {
        _selectedInterestFilter.value = interest
    }

    fun selectActiveMatch(matchId: String?) {
        _activeMatchId.value = matchId
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun dismissMatchCelebration() {
        _celebrationMatch.value = null
    }

    fun setActiveCall(call: CallSession?) {
        _activeCallSession.value = call
    }

    fun saveProfile(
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
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSavingProfile.value = true
            val existingAcc = (userAccountState.value as? UiState.Success)?.data
            val existingProf = (myProfileState.value as? UiState.Success)?.data
            val res = repository.saveInitialOrUpdatedProfile(
                displayName = displayName,
                dateOfBirth = dateOfBirth,
                gender = gender,
                city = city,
                profession = profession,
                education = education,
                relationshipGoal = relationshipGoal,
                bio = bio,
                interests = interests,
                languages = languages,
                photoKeys = photoKeys,
                phoneNumber = phoneNumber,
                existingAccount = existingAcc,
                existingProfile = existingProf
            )
            _isSavingProfile.value = false
            res.onSuccess {
                _feedbackMessage.value = "Profile saved securely"
                onSaved()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not save profile"
            }
        }
    }

    fun swipeProfile(target: DatingProfile, action: SwipeAction) {
        val myProfile = (myProfileState.value as? UiState.Success)?.data ?: return
        val myAccount = (userAccountState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.recordSwipe(myProfile, myAccount, target, action)
            res.onSuccess { swipeRes ->
                if (swipeRes.matchedRoom != null) {
                    _celebrationMatch.value = swipeRes.matchedRoom
                } else if (action == SwipeAction.SUPER_LIKE) {
                    _feedbackMessage.value = "Super Like sent to ${target.displayName}!"
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Swipe failed"
            }
        }
    }

    fun undoLastSwipe() {
        val account = (userAccountState.value as? UiState.Success)?.data ?: return
        if (account.plan != PlanTier.PREMIUM) {
            _feedbackMessage.value = "Undo previous swipe is a LoveConnect Premium feature."
            return
        }
        val swipes = (swipesState.value as? UiState.Success)?.data.orEmpty()
        val last = swipes.maxByOrNull { it.createdAt ?: Timestamp(0, 0) }
        if (last == null) {
            _feedbackMessage.value = "No recent swipe to undo."
            return
        }
        viewModelScope.launch {
            repository.undoLastSwipe(last)
                .onSuccess { _feedbackMessage.value = "Restored ${last.targetName} to your deck." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Undo failed" }
        }
    }

    fun respondToLike(like: IncomingLike, accept: Boolean) {
        val myProfile = (myProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.respondToIncomingLike(myProfile, like, accept)
                .onSuccess { room ->
                    if (room != null) _celebrationMatch.value = room
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Action failed" }
        }
    }

    fun sendMessage(
        match: MatchRoom,
        text: String,
        messageType: MessageType = MessageType.TEXT,
        mediaLabel: String = "",
        voiceDurationSec: Long = 0L
    ) {
        viewModelScope.launch {
            repository.sendMessage(match, text, messageType, mediaLabel, voiceDurationSec)
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to send message" }
        }
    }

    fun setTyping(matchId: String, isTyping: Boolean) {
        viewModelScope.launch {
            repository.updateTypingStatus(matchId, isTyping)
        }
    }

    fun markMatchMessagesRead(match: MatchRoom, messages: List<ChatMessage>) {
        val account = (userAccountState.value as? UiState.Success)?.data
        if (account?.readReceiptsEnabled == false) return
        viewModelScope.launch {
            repository.markMessagesRead(match, messages)
        }
    }

    fun initiateCall(match: MatchRoom, callType: CallType, onStarted: (CallSession) -> Unit) {
        val myProfile = (myProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.startCall(match, myProfile?.displayName ?: "You", callType)
                .onSuccess { session ->
                    _activeCallSession.value = session
                    onStarted(session)
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not start call" }
        }
    }

    fun updateCallState(callId: String, status: CallStatus, durationSec: Long) {
        viewModelScope.launch {
            repository.updateCallStatus(callId, status, durationSec)
            if (status == CallStatus.ENDED || status == CallStatus.REJECTED) {
                _activeCallSession.value = null
            }
        }
    }

    fun updateFiltersAndPrivacy(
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
    ) {
        viewModelScope.launch {
            repository.updateDiscoveryAndPrivacy(
                preferredDistanceKm = preferredDistanceKm,
                minAgeFilter = minAgeFilter,
                maxAgeFilter = maxAgeFilter,
                genderFilter = genderFilter,
                hideDistance = hideDistance,
                hideOnlineStatus = hideOnlineStatus,
                readReceiptsEnabled = readReceiptsEnabled,
                pushMatchesEnabled = pushMatchesEnabled,
                pushMessagesEnabled = pushMessagesEnabled,
                pushCallsEnabled = pushCallsEnabled
            ).onSuccess {
                _feedbackMessage.value = "Preferences & privacy updated"
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to update settings"
            }
        }
    }

    fun upgradeOrChangePlan(tier: PlanTier) {
        viewModelScope.launch {
            repository.updateSubscriptionPlan(tier)
                .onSuccess {
                    _feedbackMessage.value = if (tier == PlanTier.PREMIUM) {
                        "Welcome to LoveConnect Premium!"
                    } else {
                        "Switched to Free plan."
                    }
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Subscription update failed" }
        }
    }

    fun boostProfile() {
        val account = (userAccountState.value as? UiState.Success)?.data ?: return
        if (account.plan != PlanTier.PREMIUM) {
            _feedbackMessage.value = "Profile Boost is included with LoveConnect Premium."
            return
        }
        viewModelScope.launch {
            repository.activateBoost()
                .onSuccess { _feedbackMessage.value = "Profile Boost active for 30 minutes!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Boost failed" }
        }
    }

    fun verifyProfile() {
        viewModelScope.launch {
            repository.completePhotoVerification()
                .onSuccess { _feedbackMessage.value = "Profile verification badge granted!" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Verification failed" }
        }
    }

    fun reportAndBlock(
        reportedUserId: String,
        reason: ReportReason,
        details: String,
        activeMatchId: String? = null,
        onDone: () -> Unit = {}
    ) {
        val account = (userAccountState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.reportAndBlockUser(
                reportedUserId = reportedUserId,
                reason = reason,
                details = details,
                currentBlockedIds = account.blockedUserIds,
                activeMatchId = activeMatchId
            ).onSuccess {
                _feedbackMessage.value = "User reported & blocked. Safety team notified."
                onDone()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to submit report"
            }
        }
    }

    fun unblockUser(targetUserId: String) {
        val account = (userAccountState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.unblockUser(targetUserId, account.blockedUserIds)
                .onSuccess { _feedbackMessage.value = "User unblocked" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to unblock" }
        }
    }

    fun unmatch(matchId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.unmatch(matchId)
                .onSuccess {
                    _feedbackMessage.value = "Unmatched safely"
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Unmatch failed" }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAccountData()
                .onSuccess { onComplete() }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Account deletion failed" }
        }
    }

    private companion object {
        const val TAG = "LoveConnectVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
