package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.core.attemptAutoSignIn
import com.example.core.configureAppCheck
import com.example.core.signOut
import com.example.data.model.DataUiState
import com.example.data.model.UserSettings
import com.example.data.repository.OnboardingPrefs
import com.example.data.repository.PracchiiAiRepository
import com.example.data.repository.PracchiiFirestoreRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CharacterProfileScreen
import com.example.ui.screens.ChatHistoryScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivacyAboutScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VoiceChatScreen
import com.example.ui.state.PracchiiViewModel
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.PracchiiAiTheme
import com.example.ui.theme.VelvetSurfaceHigh
import com.example.voice.HindiVoiceManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val VOICE = "voice"
    const val PROFILE = "profile"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure Firebase App Check with launch intent before any UI or ViewModel
        configureAppCheck(this, intent)

        // Step 2: Edge-to-edge futuristic dark canvas
        enableEdgeToEdge()

        setContent {
            PracchiiAiTheme {
                PracchiiRootApp()
            }
        }
    }
}

private enum class AppGate {
    SPLASH,
    ONBOARDING,
    AUTH,
    PRIVACY_PUBLIC,
    AUTHENTICATED
}

@Composable
private fun PracchiiRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingPrefs = remember(context) { OnboardingPrefs(context) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var splashDone by remember { mutableStateOf(false) }
    var onboardingSeen by remember { mutableStateOf<Boolean?>(null) }
    var showPublicPrivacy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onboardingSeen = onboardingPrefs.hasSeenOnboarding.first()
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val gate = when {
        !splashDone || onboardingSeen == null -> AppGate.SPLASH
        showPublicPrivacy && currentUser == null -> AppGate.PRIVACY_PUBLIC
        onboardingSeen == false -> AppGate.ONBOARDING
        currentUser == null -> AppGate.AUTH
        else -> AppGate.AUTHENTICATED
    }

    when (gate) {
        AppGate.SPLASH -> {
            SplashScreen(onFinished = { splashDone = true })
        }

        AppGate.ONBOARDING -> {
            OnboardingScreen(
                onComplete = {
                    scope.launch {
                        onboardingPrefs.markOnboardingSeen()
                        onboardingSeen = true
                    }
                }
            )
        }

        AppGate.PRIVACY_PUBLIC -> {
            PrivacyAboutScreen(onBack = { showPublicPrivacy = false })
        }

        AppGate.AUTH -> {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onOpenPrivacy = { showPublicPrivacy = true }
            )
        }

        AppGate.AUTHENTICATED -> {
            val uid = currentUser!!.uid
            val email = currentUser?.email
            key(uid) {
                AuthenticatedPracchiiApp(
                    uid = uid,
                    userEmail = email,
                    onSignOut = {
                        signOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { currentUser = null }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedPracchiiApp(
    uid: String,
    userEmail: String?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: PracchiiViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                PracchiiViewModel(
                    firestoreRepo = PracchiiFirestoreRepository(context),
                    aiRepo = PracchiiAiRepository(),
                    voiceManager = HindiVoiceManager(context)
                )
            }
        }
    )

    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val settings = (settingsState as? DataUiState.Success)?.data ?: UserSettings()

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.HOME
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    settings = settings,
                    conversationsState = conversationsState,
                    aiState = aiState,
                    onStartChat = {
                        viewModel.startNewConversation()
                        navController.navigate(Routes.CHAT)
                    },
                    onStartChatWithPrompt = { prompt ->
                        viewModel.startNewConversation()
                        viewModel.sendMessage(prompt)
                        navController.navigate(Routes.CHAT)
                    },
                    onStartVoice = {
                        navController.navigate(Routes.VOICE)
                    },
                    onOpenConversation = { convId ->
                        viewModel.selectConversation(convId)
                        navController.navigate(Routes.CHAT)
                    },
                    onOpenHistory = {
                        navController.navigate(Routes.HISTORY)
                    },
                    onOpenProfile = {
                        navController.navigate(Routes.PROFILE)
                    },
                    onOpenSettings = {
                        navController.navigate(Routes.SETTINGS)
                    },
                    onOpenPrivacy = {
                        navController.navigate(Routes.PRIVACY)
                    }
                )
            }

            composable(Routes.CHAT) {
                ChatScreen(
                    settings = settings,
                    messagesState = messagesState,
                    aiState = aiState,
                    voiceState = voiceState,
                    onBack = { navController.popBackStack() },
                    onSendMessage = { viewModel.sendMessage(it) },
                    onRetryFailed = { viewModel.retryFailedMessage() },
                    onClearChat = { viewModel.clearCurrentChat() },
                    onOpenVoiceScreen = { navController.navigate(Routes.VOICE) },
                    onSpeakMessage = { viewModel.speakText(it) },
                    onStopVoice = { viewModel.stopVoice() },
                    onStartDictation = { onResult -> viewModel.startVoiceListeningForChat(onResult) }
                )
            }

            composable(Routes.VOICE) {
                VoiceChatScreen(
                    settings = settings,
                    messagesState = messagesState,
                    aiState = aiState,
                    voiceState = voiceState,
                    onBack = { navController.popBackStack() },
                    onStartVoiceTurn = { viewModel.startVoiceConversationTurn() },
                    onStopVoice = { viewModel.stopVoice() },
                    onToggleMute = { viewModel.toggleMute() },
                    onCycleSpeed = {
                        val nextSpeed = when {
                            settings.voiceSpeed < 0.95 -> 1.0
                            settings.voiceSpeed < 1.2 -> 1.25
                            settings.voiceSpeed < 1.45 -> 1.5
                            else -> 0.85
                        }
                        viewModel.saveSettings(
                            preferredName = settings.preferredName,
                            voiceSpeed = nextSpeed,
                            voicePitch = settings.voicePitch,
                            autoSpeakEnabled = settings.autoSpeakEnabled,
                            languageMode = settings.parsedLanguageMode,
                            avatarMode = settings.parsedAvatarMode
                        )
                    }
                )
            }

            composable(Routes.PROFILE) {
                CharacterProfileScreen(
                    settings = settings,
                    previewMood = aiState.currentMood,
                    isSpeakingPreview = voiceState.isSpeaking,
                    onSelectMood = { viewModel.setMoodPreview(it) },
                    onToggleAvatarMode = { newMode ->
                        viewModel.saveSettings(
                            preferredName = settings.preferredName,
                            voiceSpeed = settings.voiceSpeed,
                            voicePitch = settings.voicePitch,
                            autoSpeakEnabled = settings.autoSpeakEnabled,
                            languageMode = settings.parsedLanguageMode,
                            avatarMode = newMode
                        )
                    },
                    onTestVoice = { viewModel.testVoice() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.HISTORY) {
                ChatHistoryScreen(
                    conversationsState = conversationsState,
                    onBack = { navController.popBackStack() },
                    onOpenConversation = { convId ->
                        viewModel.selectConversation(convId)
                        navController.navigate(Routes.CHAT)
                    },
                    onDeleteConversation = { viewModel.deleteConversation(it) },
                    onClearAll = { viewModel.clearAllHistory() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    userEmail = userEmail,
                    onSave = { name, speed, pitch, autoSpeak, lang, avatar ->
                        viewModel.saveSettings(name, speed, pitch, autoSpeak, lang, avatar)
                    },
                    onTestVoice = { viewModel.testVoice() },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) },
                    onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                    onSignOut = {
                        viewModel.stopVoice()
                        onSignOut()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PRIVACY) {
                PrivacyAboutScreen(onBack = { navController.popBackStack() })
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = VelvetSurfaceHigh,
                contentColor = FrostWhite,
                actionColor = OrchidPink
            )
        }
    }
}
