package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.fragment.app.FragmentActivity
import com.example.data.AppGraph
import com.example.data.security.AppLockManager
import com.example.data.security.BiometricAuth
import com.example.ui.AuthStep
import com.example.ui.KolabViewModel
import com.example.ui.NavigationTab
import com.example.ui.auth.AccountCreatedScreen
import com.example.ui.auth.LoginOtpScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.PinLockOverlay
import com.example.ui.auth.PinSetupOverlay
import com.example.ui.auth.SignUpScreen
import com.example.ui.auth.SocialAuthScreen
import com.example.ui.components.CreateCollabSheet
import com.example.ui.components.KolabBottomBar
import com.example.ui.components.kolabClickable
import com.example.ui.discover.DiscoverScreen
import com.example.ui.editing.VideoEditorScreen
import com.example.ui.editing.VideoEditorViewModel
import com.example.ui.home.HomeScreen
import com.example.ui.places.PlacesScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.frames.FrameCameraScreen
import com.example.ui.frames.FrameCommentsSheet
import com.example.ui.frames.FrameComposerScreen
import com.example.ui.frames.FramesScreen
import com.example.ui.theme.Accent
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DividerBorder
import com.example.ui.theme.GlassBackground
import com.example.ui.theme.KolabTheme
import com.example.ui.theme.OnAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.kolab.ui.chat.ChatScreen
import com.kolab.ui.chat.ChatViewModel
import com.kolab.ui.chat.ChatViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SocialCallback(
    val provider: String,
    val code: String,
    val state: String
)

class MainActivity : FragmentActivity() {

    private val socialCallbackFlow = MutableStateFlow<SocialCallback?>(null)
    val socialCallback: kotlinx.coroutines.flow.StateFlow<SocialCallback?> = socialCallbackFlow.asStateFlow()

    private val appLockFlow = MutableStateFlow(false)
    val appLock: kotlinx.coroutines.flow.StateFlow<Boolean> = appLockFlow.asStateFlow()

    private var appLockManager: AppLockManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appLockManager = AppLockManager(this)
        if (appLockManager?.isLockEnabled() == true) {
            appLockFlow.value = true
        }
        parseSocialIntent(intent)?.let { socialCallbackFlow.value = it }
        val initialDealId = intent.getStringExtra("dealId")
        setContent {
            val themeMode by AppGraph.repository.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }
            KolabTheme(darkTheme = darkTheme) {
                KolabApp(
                    initialDealId = initialDealId,
                    socialCallback = socialCallback.collectAsState().value,
                    appLocked = appLock.collectAsState().value,
                    onRequestUnlock = { promptForUnlock() },
                    hasPin = { appLockManager?.hasPin() ?: false },
                    onPinCreated = { pin ->
                        appLockManager?.setPin(pin)
                        appLockFlow.value = false
                    },
                    onVerifyPin = { pin -> appLockManager?.verifyPin(pin) ?: false },
                    onPinUnlocked = { appLockFlow.value = false }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // When a PIN is set, the PIN gate is already visible — don't stack the
        // OS biometric prompt on top of it. Biometric-only users get the prompt.
        if (appLockFlow.value && appLockManager?.hasPin() != true) {
            Handler(Looper.getMainLooper()).postDelayed({ promptForUnlock() }, 250)
        }
    }

    override fun onStop() {
        super.onStop()
        if (appLockManager?.isLockEnabled() == true) {
            appLockFlow.value = true
        }
    }

    private fun promptForUnlock() {
        if (!appLockFlow.value) return
        BiometricAuth.authenticate(
            this,
            title = "Kolab",
            subtitle = "Authenticate to unlock Kolab",
            onSuccess = { appLockFlow.value = false },
            onError = { _, _ -> }
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseSocialIntent(intent)?.let { socialCallbackFlow.value = it }
    }

    private fun parseSocialIntent(intent: Intent): SocialCallback? {
        val uri = intent.data ?: return null
        if (uri.scheme != "kolab" || uri.host != "auth") return null
        val provider = uri.getQueryParameter("provider") ?: return null
        val code = uri.getQueryParameter("code") ?: return null
        val state = uri.getQueryParameter("state") ?: return null
        if (provider.isBlank() || code.isBlank() || state.isBlank()) return null
        return SocialCallback(provider, code, state)
    }

    companion object {
        fun openAuthUrl(context: android.content.Context, url: String) {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )
        }
    }
}

@Composable
fun KolabApp(
    viewModel: KolabViewModel = viewModel(),
    initialDealId: String? = null,
    socialCallback: SocialCallback? = null,
    appLocked: Boolean = false,
    onRequestUnlock: () -> Unit = {},
    hasPin: () -> Boolean = { false },
    onPinCreated: (String) -> Unit = {},
    onVerifyPin: (String) -> Boolean = { false },
    onPinUnlocked: () -> Unit = {}
) {
    val authStep by viewModel.authStep.collectAsState()
    var showPinSetup by remember { mutableStateOf(false) }
    LaunchedEffect(authStep) {
        if (authStep == AuthStep.AUTHENTICATED &&
            AppGraph.repository.isLoggedIn() &&
            !hasPin()
        ) {
            showPinSetup = true
        }
    }
    val currentTab by viewModel.currentTab.collectAsState()
    val showCreateSheet by viewModel.showCreateCollabSheet.collectAsState()

    // Video editor state
    var showVideoEditor by remember { mutableStateOf(false) }
    var editingUri by remember { mutableStateOf<Uri?>(null) }
    var editingIsVideo by remember { mutableStateOf(true) }
    var editingDurationMs by remember { mutableStateOf(60000L) }
    var exportedUri by remember { mutableStateOf<Uri?>(null) }
    val videoEditorViewModel: VideoEditorViewModel = viewModel()
    val notification by viewModel.notification.collectAsState()
    val showFrameCamera by viewModel.showFrameCamera.collectAsState()
    val draftMedia by viewModel.draftMedia.collectAsState()
    val isPublishing by viewModel.isPublishing.collectAsState()
    val framesViewerPostId by viewModel.framesViewerPostId.collectAsState()
    val commentsPost by viewModel.commentsPost.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val commentsLoading by viewModel.commentsLoading.collectAsState()
    val commentBusy by viewModel.commentBusy.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()

    val chatViewModel: ChatViewModel = viewModel(
        factory = ChatViewModelFactory(AppGraph.repository, AppGraph.socketManager)
    )
    var activeChatDeal by remember { mutableStateOf<String?>(initialDealId) }
    BackHandler(enabled = activeChatDeal != null) { activeChatDeal = null }

    // Notification toast timer
    LaunchedEffect(notification) {
        if (notification != null) {
            delay(3500)
            viewModel.dismissNotification()
        }
    }

    // Live community pulse while browsing the bundled demo
    LaunchedEffect(Unit) {
        while (viewModel.isDemoMode()) {
            delay(38_000)
            if (viewModel.isDemoMode() && notification == null) {
                viewModel.showNotification(viewModel.demoLiveToast(System.currentTimeMillis() / 38_000))
            }
        }
    }

    // Social login deep link (kolab://auth/callback?provider=...&code=...&state=...)
    androidx.compose.runtime.LaunchedEffect(socialCallback) {
        socialCallback?.let { cb ->
            viewModel.setAuthStep(AuthStep.SOCIAL_CALLBACK)
            viewModel.completeSocial(cb.provider, cb.code, cb.state)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackground(modifier = Modifier.fillMaxSize())

        AnimatedContent(
            targetState = authStep,
            transitionSpec = {
                when {
                    targetState == AuthStep.SIGN_UP && initialState == AuthStep.LOGIN -> {
                        (slideInHorizontally(tween(350)) { it } + fadeIn(tween(350)))
                            .togetherWith(slideOutHorizontally(tween(350)) { -it } + fadeOut(tween(350)))
                    }
                    targetState == AuthStep.LOGIN && initialState == AuthStep.SIGN_UP -> {
                        (slideInHorizontally(tween(350)) { -it } + fadeIn(tween(350)))
                            .togetherWith(slideOutHorizontally(tween(350)) { it } + fadeOut(tween(350)))
                    }
                    targetState == AuthStep.ACCOUNT_CREATED_SUCCESS -> {
                        (slideInVertically(tween(400)) { it } + fadeIn(tween(400)))
                            .togetherWith(fadeOut(tween(250)))
                    }
                    targetState == AuthStep.AUTHENTICATED -> {
                        (fadeIn(tween(450)) + slideInVertically(tween(450)) { 50 })
                            .togetherWith(fadeOut(tween(300)))
                    }
                    else -> {
                        fadeIn(tween(300)).togetherWith(fadeOut(tween(200)))
                    }
                }
            },
            label = "AuthAndAppAnimation"
        ) { step ->
            when (step) {
                AuthStep.LOGIN -> {
                    LoginScreen(viewModel = viewModel)
                }
                AuthStep.LOGIN_OTP -> {
                    LoginOtpScreen(viewModel = viewModel)
                }
                AuthStep.SIGN_UP -> {
                    BackHandler { viewModel.setAuthStep(AuthStep.LOGIN) }
                    SignUpScreen(viewModel = viewModel)
                }
                AuthStep.GOOGLE_AUTH_SHEET -> {
                    BackHandler { viewModel.setAuthStep(AuthStep.LOGIN) }
                    SocialAuthScreen(provider = "Google", viewModel = viewModel)
                }
                AuthStep.APPLE_AUTH_SHEET -> {
                    BackHandler { viewModel.setAuthStep(AuthStep.LOGIN) }
                    SocialAuthScreen(provider = "Apple", viewModel = viewModel)
                }
                AuthStep.INSTAGRAM_AUTH_SHEET -> {
                    BackHandler { viewModel.setAuthStep(AuthStep.LOGIN) }
                    SocialAuthScreen(provider = "Instagram", viewModel = viewModel)
                }
                AuthStep.X_AUTH_SHEET -> {
                    BackHandler { viewModel.setAuthStep(AuthStep.LOGIN) }
                    SocialAuthScreen(provider = "Twitter-X", viewModel = viewModel)
                }
                AuthStep.SOCIAL_CALLBACK -> {
                    SocialAuthScreen(
                        provider = "Connect",
                        viewModel = viewModel,
                        inProgressText = "Completing secure sign-in..."
                    )
                }
                AuthStep.ACCOUNT_CREATED_SUCCESS -> {
                    AccountCreatedScreen(viewModel = viewModel)
                }
                AuthStep.AUTHENTICATED -> {
                    MainAppScaffold(
                        viewModel = viewModel,
                        currentTab = currentTab,
                        onTabSelected = { viewModel.selectTab(it) },
                        onOpenChat = { dealId -> activeChatDeal = dealId },
                        videoEditorViewModel = videoEditorViewModel,
                        editingUri = editingUri,
                        editingIsVideo = editingIsVideo,
                        editingDurationMs = editingDurationMs,
                        onEditorExportCompleted = { uri ->
                            exportedUri = uri
                            showVideoEditor = false
                            viewModel.selectTab(NavigationTab.HOME)
                        },
                        onEditorCancel = {
                            showVideoEditor = false
                            editingUri = null
                        }
                    )
                }
            }
        }

        // Create Collab / Post Bottom Sheet
        if (showCreateSheet) {
            CreateCollabSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.closeCreateSheet() },
                onOpenFrameCamera = { viewModel.openFrameCamera() }
            )
        }

        // Frames: full-screen photo/video feed
        if (framesViewerPostId != null) {
            FramesScreen(
                viewModel = viewModel,
                startPostId = framesViewerPostId,
                onClose = { viewModel.closeFramesViewer() }
            )
        }

        // Frame camera (capture or gallery pick)
        if (showFrameCamera) {
            FrameCameraScreen(
                onClose = { viewModel.closeFrameCamera() },
                onMediaReady = { uri, mimeType, lookKey ->
                    viewModel.onFrameMediaReady(uri, mimeType, lookKey)
                }
            )
        }

        // Frame composer (caption + location + publish)
        draftMedia?.let { draft ->
            FrameComposerScreen(
                draft = draft,
                currentLocation = currentLocation,
                isPublishing = isPublishing,
                onDismiss = { viewModel.discardFrameDraft() },
                onPublish = { description, location ->
                    viewModel.publishFrame(description, location)
                }
            )
        }

        // Comments on a Frame
        commentsPost?.let { post ->
            FrameCommentsSheet(
                post = post,
                comments = comments,
                isLoading = commentsLoading,
                isBusy = commentBusy,
                onDismiss = { viewModel.closeComments() },
                onSubmit = { viewModel.submitComment(it) },
                onDelete = { viewModel.removeComment(it) }
            )
        }

        // Video Editor (full-screen overlay)
        if (showVideoEditor) {
            VideoEditorScreen(
                viewModel = videoEditorViewModel,
                initialUri = editingUri,
                initialIsVideo = editingIsVideo,
                initialDurationMs = editingDurationMs,
                onExportCompleted = { uri ->
                    exportedUri = uri
                    showVideoEditor = false
                    viewModel.selectTab(NavigationTab.HOME)
                },
                onCancel = {
                    showVideoEditor = false
                    editingUri = null
                }
            )
        }

        // In-App Notification Floating Glass Bubble
        AnimatedVisibility(
            visible = notification != null,
            enter = fadeIn(tween(250)) +
                    scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) +
                    slideInVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { -it / 2 },
            exit = fadeOut(tween(200)) +
                   scaleOut(tween(200)) +
                   slideOutVertically(tween(200)) { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp, start = 16.dp, end = 16.dp)
        ) {
            notification?.let { notif ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 20.dp,
                            shape = RoundedCornerShape(28.dp),
                            spotColor = Color(0x70FFFFFF),
                            ambientColor = Color(0x60000000)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x55353535),
                                    Color(0x801A1A1A),
                                    Color(0xE6080808)
                                )
                            )
                        )
                        .border(
                            width = 1.2.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x99FFFFFF),
                                    Color(0x35FFFFFF),
                                    Color(0x18FFFFFF)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("in_app_notification_bubble")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Glass icon bubble
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Accent, Accent)
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color.White, Color(0x80FFFFFF))
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Notification",
                                tint = OnAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = notif.message,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite,
                            lineHeight = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Glass dismiss button
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0x25FFFFFF), Color(0x10FFFFFF))
                                    )
                                )
                                .border(0.8.dp, Color(0x30FFFFFF), CircleShape)
                                .clickable { viewModel.dismissNotification() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = PureWhite.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Chat overlay (full screen, sits on top of the whole app)
        if (authStep == AuthStep.AUTHENTICATED) {
            activeChatDeal?.let { dealId ->
                ChatScreen(
                    dealId = dealId,
                    chatViewModel = chatViewModel,
                    onNavigateBack = { activeChatDeal = null },
                    currentUserId = AppGraph.repository.getCurrentUserId()
                )
            }
        }

        // PIN gate shown whenever the locked app is resumed.
        if (appLocked) {
            PinLockOverlay(
                onVerify = onVerifyPin,
                onUnlocked = onPinUnlocked,
                onBiometric = onRequestUnlock
            )
        }

        // First successful sign-in: create the device login PIN.
        if (showPinSetup) {
            PinSetupOverlay(
                onComplete = { pin ->
                    onPinCreated(pin)
                    showPinSetup = false
                },
                onSkip = { showPinSetup = false }
            )
        }
    }
}

@Composable
private fun MainAppScaffold(
    viewModel: KolabViewModel,
    currentTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    onOpenChat: (String) -> Unit,
    videoEditorViewModel: VideoEditorViewModel,
    editingUri: Uri?,
    editingIsVideo: Boolean,
    editingDurationMs: Long,
    onEditorExportCompleted: (Uri?) -> Unit,
    onEditorCancel: () -> Unit
) {
    val dataError by viewModel.dataError.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            KolabBottomBar(
                currentTab = currentTab,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn(tween(250)).togetherWith(fadeOut(tween(150)))
                },
                label = "TabContentAnimation"
            ) { tab ->
                when (tab) {
                    NavigationTab.HOME -> HomeScreen(viewModel = viewModel)
                    NavigationTab.DISCOVER -> DiscoverScreen(viewModel = viewModel)
                    NavigationTab.PLACES -> PlacesScreen(viewModel = viewModel)
                    NavigationTab.CREATE -> HomeScreen(viewModel = viewModel)
                    NavigationTab.EDIT -> VideoEditorScreen(
                        viewModel = videoEditorViewModel,
                        initialUri = editingUri,
                        initialIsVideo = editingIsVideo,
                        initialDurationMs = editingDurationMs,
                        onExportCompleted = { uri ->
                            onEditorExportCompleted(uri)
                        },
                        onCancel = onEditorCancel
                    )
                    NavigationTab.PROFILE -> ProfileScreen(viewModel = viewModel, onOpenChat = onOpenChat)
                }
            }

            // Auto-hide the connection banner so it never sits permanently on
            // the home screen. A failed refresh can show it again if needed.
            LaunchedEffect(dataError) {
                if (dataError != null) {
                    delay(5000)
                    viewModel.dismissDataError()
                }
            }

            dataError?.let { message ->
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(2f)
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, DividerBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("connection_error_banner"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Retry",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        modifier = Modifier
                            .kolabClickable { viewModel.retryLoad() }
                            .testTag("connection_retry_button")
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = TextPrimary,
                        modifier = Modifier
                            .size(16.dp)
                            .kolabClickable { viewModel.dismissDataError() }
                            .testTag("connection_dismiss_button")
                    )
                }
            }
        }
    }
}

