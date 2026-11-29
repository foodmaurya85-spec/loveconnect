package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOut
import com.example.data.model.CallStatus
import com.example.data.prefs.UserPreferencesDataStore
import com.example.data.repository.LoveConnectRepository
import com.example.ui.components.LoveConnectBottomBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.MatchCelebrationOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HelpAndSupportScreen
import com.example.ui.screens.LikesScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PremiumMembershipScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.SettingsAndPrivacyScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VideoVoiceCallingScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.LoveConnectTheme
import com.example.ui.theme.RoseBright
import com.example.viewmodel.LoveConnectViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object Routes {
    const val DISCOVER = "discover"
    const val LIKES = "likes"
    const val MATCHES = "matches"
    const val MY_PROFILE = "my_profile"
    const val PROFILE_EDIT = "profile_edit"
    const val CHAT = "chat/{matchId}"
    const val CALL = "call"
    const val NOTIFICATIONS = "notifications"
    const val PREMIUM = "premium"
    const val SETTINGS = "settings"
    const val HELP = "help"

    fun chatRoute(matchId: String): String = "chat/$matchId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefs = remember { UserPreferencesDataStore(context.applicationContext) }
            val darkMode by prefs.darkModeFlow.collectAsStateWithLifecycle(initialValue = true)
            val welcomeSeen by prefs.welcomeSeenFlow.collectAsStateWithLifecycle(initialValue = false)

            LoveConnectTheme(darkTheme = darkMode) {
                LoveConnectRoot(
                    prefs = prefs,
                    darkModeEnabled = darkMode,
                    welcomeSeen = welcomeSeen
                )
            }
        }
    }
}

private enum class UnauthStep { SPLASH, WELCOME, AUTH }

@Composable
fun LoveConnectRoot(
    prefs: UserPreferencesDataStore,
    darkModeEnabled: Boolean,
    welcomeSeen: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var unauthStep by remember { mutableStateOf(UnauthStep.SPLASH) }
    var autoSignInAttempted by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        if (currentUser == null && !autoSignInAttempted) {
            autoSignInAttempted = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        when (unauthStep) {
            UnauthStep.SPLASH -> SplashScreen(
                onFinished = {
                    unauthStep = if (welcomeSeen) UnauthStep.AUTH else UnauthStep.WELCOME
                }
            )
            UnauthStep.WELCOME -> WelcomeScreen(
                onGetStarted = {
                    scope.launch { prefs.setWelcomeSeen(true) }
                    unauthStep = UnauthStep.AUTH
                }
            )
            UnauthStep.AUTH -> AuthScreen(
                onBack = { unauthStep = UnauthStep.WELCOME },
                onAuthSuccess = {}
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedLoveConnectApp(
                currentUserId = user.uid,
                darkModeEnabled = darkModeEnabled,
                onToggleDarkMode = { enabled ->
                    scope.launch { prefs.setDarkMode(enabled) }
                },
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedLoveConnectApp(
    currentUserId: String,
    darkModeEnabled: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val viewModel: LoveConnectViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LoveConnectViewModel(
                    repository = LoveConnectRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val accountState by viewModel.userAccountState.collectAsStateWithLifecycle()
    val profileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val deckState by viewModel.discoverDeckState.collectAsStateWithLifecycle()
    val likesState by viewModel.incomingLikesState.collectAsStateWithLifecycle()
    val matchesState by viewModel.matchesState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeChatMessagesState.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCallSession.collectAsStateWithLifecycle()
    val celebrationMatch by viewModel.celebrationMatch.collectAsStateWithLifecycle()
    val selectedInterest by viewModel.selectedInterestFilter.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSavingProfile.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val account = (accountState as? UiState.Success)?.data
    val myProfile = (profileState as? UiState.Success)?.data

    when (profileState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoseBright)
            }
        }
        is UiState.Error -> {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = (profileState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        is UiState.Success -> {
            if (myProfile == null) {
                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        ProfileSetupScreen(
                            existingAccount = account,
                            existingProfile = null,
                            isSaving = isSaving,
                            isEditingExisting = false,
                            onBack = null,
                            onSaveProfile = { name, dob, gender, city, prof, edu, goal, bio, interests, langs, photos, phone ->
                                viewModel.saveProfile(
                                    name, dob, gender, city, prof, edu, goal, bio, interests, langs, photos, phone
                                )
                            }
                        )
                    }
                }
            } else {
                val navController = rememberNavController()
                val navBackStack by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStack?.destination?.route
                val bottomRoutes = setOf(
                    Routes.DISCOVER,
                    Routes.LIKES,
                    Routes.MATCHES,
                    Routes.MY_PROFILE
                )

                val likesCount = (likesState as? UiState.Success)?.data?.size ?: 0
                val unreadMatches = (matchesState as? UiState.Success)?.data?.sumOf {
                    it.myUnreadCount(currentUserId).toInt()
                } ?: 0
                val unreadNotifs = (notificationsState as? UiState.Success)?.data?.count { !it.readFlag } ?: 0

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (currentRoute in bottomRoutes) {
                                LoveConnectBottomBar(
                                    currentRoute = currentRoute,
                                    likesCount = likesCount,
                                    unreadMatchesCount = unreadMatches,
                                    onNavigate = { targetRoute ->
                                        navController.navigate(targetRoute) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Routes.DISCOVER,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                        ) {
                            composable(Routes.DISCOVER) {
                                DiscoverScreen(
                                    account = account,
                                    deckState = deckState,
                                    unreadNotificationCount = unreadNotifs,
                                    selectedInterestFilter = selectedInterest,
                                    onSwipe = { target, action -> viewModel.swipeProfile(target, action) },
                                    onUndoSwipe = { viewModel.undoLastSwipe() },
                                    onBoost = { viewModel.boostProfile() },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onOpenPremium = { navController.navigate(Routes.PREMIUM) },
                                    onSelectInterestFilter = { viewModel.selectInterestFilter(it) },
                                    onUpdateFilters = { dist, minA, maxA, gen ->
                                        if (account != null) {
                                            viewModel.updateFiltersAndPrivacy(
                                                dist, minA, maxA, gen,
                                                account.hideDistance, account.hideOnlineStatus,
                                                account.readReceiptsEnabled, account.pushMatchesEnabled,
                                                account.pushMessagesEnabled, account.pushCallsEnabled
                                            )
                                        }
                                    },
                                    onReportAndBlock = { targetId, reason, details ->
                                        viewModel.reportAndBlock(targetId, reason, details)
                                    }
                                )
                            }

                            composable(Routes.LIKES) {
                                LikesScreen(
                                    account = account,
                                    likesState = likesState,
                                    onAcceptLike = { like -> viewModel.respondToLike(like, accept = true) },
                                    onDismissLike = { like -> viewModel.respondToLike(like, accept = false) },
                                    onOpenPremium = { navController.navigate(Routes.PREMIUM) }
                                )
                            }

                            composable(Routes.MATCHES) {
                                MatchesScreen(
                                    currentUserId = currentUserId,
                                    matchesState = matchesState,
                                    onOpenChat = { match ->
                                        viewModel.selectActiveMatch(match.id)
                                        navController.navigate(Routes.chatRoute(match.id))
                                    }
                                )
                            }

                            composable(Routes.MY_PROFILE) {
                                MyProfileScreen(
                                    account = account,
                                    profile = myProfile,
                                    onEditProfile = { navController.navigate(Routes.PROFILE_EDIT) },
                                    onVerifyProfile = { viewModel.verifyProfile() },
                                    onBoostProfile = { viewModel.boostProfile() },
                                    onOpenPremium = { navController.navigate(Routes.PREMIUM) },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                    onOpenHelp = { navController.navigate(Routes.HELP) }
                                )
                            }

                            composable(Routes.PROFILE_EDIT) {
                                ProfileSetupScreen(
                                    existingAccount = account,
                                    existingProfile = myProfile,
                                    isSaving = isSaving,
                                    isEditingExisting = true,
                                    onBack = { navController.popBackStack() },
                                    onSaveProfile = { name, dob, gender, city, prof, edu, goal, bio, interests, langs, photos, phone ->
                                        viewModel.saveProfile(
                                            name, dob, gender, city, prof, edu, goal, bio, interests, langs, photos, phone,
                                            onSaved = { navController.popBackStack() }
                                        )
                                    }
                                )
                            }

                            composable(Routes.CHAT) { backStackEntry ->
                                val matchId = backStackEntry.arguments?.getString("matchId").orEmpty()
                                LaunchedEffect(matchId) {
                                    viewModel.selectActiveMatch(matchId)
                                }
                                val match = (matchesState as? UiState.Success)?.data?.firstOrNull { it.id == matchId }
                                if (match != null) {
                                    ChatScreen(
                                        match = match,
                                        currentUserId = currentUserId,
                                        messagesState = messagesState,
                                        readReceiptsEnabled = account?.readReceiptsEnabled != false,
                                        onBack = { navController.popBackStack() },
                                        onSendMessage = { text, type, mediaLabel, dur ->
                                            viewModel.sendMessage(match, text, type, mediaLabel, dur)
                                        },
                                        onSetTyping = { typing -> viewModel.setTyping(match.id, typing) },
                                        onMarkRead = { msgs -> viewModel.markMatchMessagesRead(match, msgs) },
                                        onStartCall = { callType ->
                                            viewModel.initiateCall(match, callType) {
                                                navController.navigate(Routes.CALL)
                                            }
                                        },
                                        onUnmatch = {
                                            viewModel.unmatch(match.id) { navController.popBackStack() }
                                        },
                                        onReportAndBlock = { reason, details ->
                                            viewModel.reportAndBlock(
                                                reportedUserId = match.peerId(currentUserId),
                                                reason = reason,
                                                details = details,
                                                activeMatchId = match.id,
                                                onDone = { navController.popBackStack() }
                                            )
                                        }
                                    )
                                } else {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("Conversation unavailable")
                                    }
                                }
                            }

                            composable(Routes.CALL) {
                                val session = activeCall
                                if (session != null) {
                                    val match = (matchesState as? UiState.Success)?.data
                                        ?.firstOrNull { it.id == session.matchId }
                                    VideoVoiceCallingScreen(
                                        callSession = session,
                                        peerPhotoKey = match?.peerPhotoKey(currentUserId) ?: "sample_1",
                                        currentUserId = currentUserId,
                                        onUpdateCallStatus = { id, status, dur ->
                                            viewModel.updateCallState(id, status, dur)
                                        },
                                        onReportAndBlock = { peerId, reason, details ->
                                            viewModel.reportAndBlock(peerId, reason, details, session.matchId)
                                        },
                                        onClose = {
                                            viewModel.setActiveCall(null)
                                            navController.popBackStack()
                                        }
                                    )
                                } else {
                                    LaunchedEffect(Unit) { navController.popBackStack() }
                                }
                            }

                            composable(Routes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    notificationsState = notificationsState,
                                    onBack = { navController.popBackStack() },
                                    onMarkRead = { id -> viewModel.markNotificationRead(id) }
                                )
                            }

                            composable(Routes.PREMIUM) {
                                PremiumMembershipScreen(
                                    currentPlan = account?.plan ?: com.example.data.model.PlanTier.FREE,
                                    onSelectPlan = { tier -> viewModel.upgradeOrChangePlan(tier) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsAndPrivacyScreen(
                                    account = account,
                                    darkModeEnabled = darkModeEnabled,
                                    onToggleDarkMode = onToggleDarkMode,
                                    onSaveSettings = { dist, minA, maxA, gen, hideD, hideO, rr, pMatch, pMsg, pCall ->
                                        viewModel.updateFiltersAndPrivacy(
                                            dist, minA, maxA, gen, hideD, hideO, rr, pMatch, pMsg, pCall
                                        )
                                    },
                                    onUnblockUser = { uid -> viewModel.unblockUser(uid) },
                                    onOpenHelp = { navController.navigate(Routes.HELP) },
                                    onSignOut = onSignOut,
                                    onDeleteAccount = {
                                        viewModel.deleteAccount { onSignOut() }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.HELP) {
                                HelpAndSupportScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }

                    MatchCelebrationOverlay(
                        match = celebrationMatch,
                        currentUserId = currentUserId,
                        onSendMessage = { match ->
                            viewModel.dismissMatchCelebration()
                            viewModel.selectActiveMatch(match.id)
                            navController.navigate(Routes.chatRoute(match.id))
                        },
                        onKeepSwiping = { viewModel.dismissMatchCelebration() }
                    )
                }
            }
        }
    }
}
