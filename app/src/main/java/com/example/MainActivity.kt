package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.UiState
import com.example.core.attemptAutoSignIn
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.core.suppressAutoSignInThisSession
import com.example.data.AlQimmaRepository
import com.example.data.Community
import com.example.data.CurriculumFilter
import com.example.data.EgyptLocations
import com.example.data.Exam
import com.example.data.Grade
import com.example.data.GuestProfile
import com.example.data.Lesson
import com.example.data.LocalSocialStore
import com.example.data.NibrasAiViewModel
import com.example.data.OWNER_USERNAME
import com.example.data.PlanTier
import com.example.data.StudentLocation
import com.example.data.Track
import com.example.data.UserRole
import com.example.data.VerificationStatus
import com.example.data.openTelegramSupport
import com.example.ui.components.AcademicSetupDialog
import com.example.ui.components.AlQimmaDrawableImage
import com.example.ui.components.GuestEntryDialog
import com.example.ui.components.SubscriptionPlansSheet
import com.example.ui.components.accentTextColor
import com.example.data.WatchAndDownloadStore
import com.example.data.SmartLearningStores
import com.example.data.engine.AcademicProfile
import com.example.data.engine.EducationalIdentityEngine
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunitiesScreen
import com.example.ui.screens.CompetitionsScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.GuestModeContent
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IntelligenceDashboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LiveYouTubeFeedScreen
import com.example.ui.screens.MistakesBankScreen
import com.example.ui.screens.NibrasScreen
import com.example.ui.screens.OfflineDownloadsScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.ParentModeScreen
import com.example.ui.screens.QuranAzkarScreen
import com.example.ui.screens.RedeemCodeDialog
import com.example.ui.screens.ShortsFeedContent
import com.example.ui.screens.StudyToolsScreen
import com.example.ui.screens.SupportHubScreen
import com.example.ui.theme.AlQimmaTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

// Floating bottom bar order (RTL):
// Start (Right) -> Lessons | Shorts | [HOME center elevated] | Communities | Nibras -> End (Left)
private const val TAB_HOME = 0
private const val TAB_VIDEOS = 1
private const val TAB_NIBRAS = 2
private const val TAB_COMMUNITIES = 3
private const val TAB_ACCOUNT = 4
private const val TAB_SHORTS = 5

private data class FloatingNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
    val isCompetitions: Boolean = false,
    val tabIndex: Int = TAB_HOME,
)

private val SIDE_NAV_ITEMS = listOf(
    FloatingNavItem("الدروس", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle, "nav_learn", tabIndex = TAB_VIDEOS),
    FloatingNavItem("ريلز", Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_shorts", tabIndex = TAB_SHORTS),
    FloatingNavItem("المجتمع", Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_communities", tabIndex = TAB_COMMUNITIES),
    FloatingNavItem("نِبراس", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_nibras", tabIndex = TAB_NIBRAS),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Safely configure Firebase App Check with launch intent BEFORE setContent
        runCatching { configureAppCheck(this, intent) }

        enableEdgeToEdge()

        setContent {
            var darkTheme by rememberSaveable { mutableStateOf(true) }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlQimmaTheme(darkTheme = darkTheme) {
                    AlQimmaAppRoot(
                        darkTheme = darkTheme,
                        onToggleTheme = { darkTheme = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun AlQimmaAppRoot(
    darkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var lastCrashReport by remember { mutableStateOf(runCatching { AlQimmaApplication.consumeLastCrash(context) }.getOrNull()) }
    var initAttempt by remember { mutableIntStateOf(0) }
    var guestProfile by remember { mutableStateOf(runCatching { LocalSocialStore.loadGuestProfile(context) }.getOrNull()) }
    var showGuestDialogOnRecovery by remember { mutableStateOf(false) }

    val firebaseAuth = remember(initAttempt) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            Firebase.auth
        }.getOrNull()
    }

    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    if (firebaseAuth == null) {
        val g = guestProfile
        if (g != null) {
            GuestShell(
                guestProfile = g,
                darkTheme = darkTheme,
                onUpdateGuest = { guestProfile = it },
                onToggleTheme = onToggleTheme,
                onExitToLogin = {
                    suppressAutoSignInThisSession = true
                    LocalSocialStore.signOutLocalAccount(context)
                    guestProfile = null
                    initAttempt += 1
                },
                onDeleteAccount = {
                    LocalSocialStore.deleteLocalAccount(context, g.accountId)
                    guestProfile = null
                    initAttempt += 1
                },
            )
            return
        }
        val missingFirebaseConfig = remember(context) {
            runCatching { context.getString(R.string.google_app_id).isBlank() }.getOrDefault(true)
        }
        StartupRecoveryScreen(
            errorMessage = AlQimmaApplication.getStartupError(context)
                ?: if (missingFirebaseConfig) {
                    "نسخة الـ APK الحالية بُنيت من GitHub بدون ملف إعدادات Firebase (app/google-services.json)."
                } else {
                    "تعذّر تهيئة خدمات المنصة (Firebase). تأكد من الاتصال بالإنترنت وتحديث خدمات Google Play."
                },
            missingFirebaseConfig = missingFirebaseConfig,
            onRetry = { initAttempt += 1 },
            onEnterGuestClick = { showGuestDialogOnRecovery = true },
        )
        if (showGuestDialogOnRecovery) {
            GuestEntryDialog(
                onEnter = { profile ->
                    LocalSocialStore.saveGuestProfile(context, profile)
                    guestProfile = profile
                    showGuestDialogOnRecovery = false
                },
                onDismiss = { showGuestDialogOnRecovery = false },
            )
        }
        return
    }

    var currentUser by remember(firebaseAuth) {
        mutableStateOf(runCatching { firebaseAuth.currentUser }.getOrNull())
    }

    DisposableEffect(firebaseAuth) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        firebaseAuth.addAuthStateListener(listener)
        onDispose { runCatching { firebaseAuth.removeAuthStateListener(listener) } }
    }

    LaunchedEffect(firebaseAuth) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = runCatching { firebaseAuth.currentUser }.getOrNull() },
            onUnauthenticated = {},
            scope = scope,
        )
    }

    val user = currentUser
    val activeGuest = guestProfile
    if (user != null) {
        key(user.uid) {
            AuthenticatedShell(
                uid = user.uid,
                displayName = user.displayName ?: "طالب القمة",
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                },
            )
        }
    } else if (activeGuest != null) {
        GuestShell(
            guestProfile = activeGuest,
            darkTheme = darkTheme,
            onUpdateGuest = { guestProfile = it },
            onToggleTheme = onToggleTheme,
            onExitToLogin = {
                suppressAutoSignInThisSession = true
                LocalSocialStore.signOutLocalAccount(context)
                guestProfile = null
            },
            onDeleteAccount = {
                LocalSocialStore.deleteLocalAccount(context, activeGuest.accountId)
                guestProfile = null
            },
        )
    } else {
        AuthScreen(
            onAuthSuccess = {
                LocalSocialStore.signOutLocalAccount(context)
                guestProfile = null
                currentUser = runCatching { firebaseAuth.currentUser }.getOrNull()
            },
            onEnterGuest = { profile ->
                LocalSocialStore.saveGuestProfile(context, profile)
                guestProfile = profile
            },
        )
    }

    lastCrashReport?.let { report ->
        AlertDialog(
            onDismissRequest = { lastCrashReport = null },
            title = { Text("تقرير تعثّر سابق للتطبيق") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "تم حفظ سبب التوقف الأخير لمساعدتك في إصلاحه:",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = report.take(600),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("AlQimmaCrash", report))
                        lastCrashReport = null
                    }
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("نسخ وإغلاق")
                }
            },
            dismissButton = {
                TextButton(onClick = { lastCrashReport = null }) { Text("إغلاق") }
            },
        )
    }
}

@Composable
private fun StartupRecoveryScreen(
    errorMessage: String,
    missingFirebaseConfig: Boolean = false,
    onRetry: () -> Unit,
    onEnterGuestClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var copiedLabel by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, (if (missingFirebaseConfig) QimmaGold else MaterialTheme.colorScheme.error).copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = if (missingFirebaseConfig) QimmaGold else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = if (missingFirebaseConfig) "باقي خطوة واحدة لتفعيل المنصة" else "تعذّر تشغيل خدمات القمة",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (missingFirebaseConfig) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "خطوات التفعيل على GitHub:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accentTextColor(),
                            )
                            Text(
                                text = "1. افتح مستودع AlQmma2 ← Settings ← Secrets and variables ← Actions",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "2. أنشئ سرًا باسم GOOGLE_SERVICES_JSON (أو GOOGLE_SERVICES_JSON_BASE64) وضع فيه محتوى ملف app/google-services.json",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "3. شغّل بناء الـ APK من Actions من جديد وثبّت النسخة الجديدة",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إعادة المحاولة")
                    }
                    TextButton(
                        onClick = {
                            val textToCopy = if (missingFirebaseConfig) "GOOGLE_SERVICES_JSON" else errorMessage
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("AlQimmaConfig", textToCopy))
                            copiedLabel = true
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            if (missingFirebaseConfig) {
                                if (copiedLabel) "تم النسخ" else "نسخ اسم السر"
                            } else {
                                "نسخ التفاصيل"
                            }
                        )
                    }
                }
                if (onEnterGuestClick != null) {
                    OutlinedButton(
                        onClick = onEnterGuestClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("recovery_enter_guest_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("دخول أو إنشاء حساب بالبريد وكلمة السر")
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestShell(
    guestProfile: GuestProfile,
    darkTheme: Boolean,
    onUpdateGuest: (GuestProfile) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onExitToLogin: () -> Unit,
    onDeleteAccount: () -> Unit = {},
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(TAB_HOME) }
    var showCompetitions by rememberSaveable { mutableStateOf(false) }
    var toolsInitialTab by rememberSaveable { mutableStateOf<Int?>(null) }
    var showParentMode by rememberSaveable { mutableStateOf(false) }
    var showOwnerDashboard by rememberSaveable { mutableStateOf(false) }
    var showOfflineHub by rememberSaveable { mutableStateOf(false) }
    var showPlansSheet by remember { mutableStateOf(false) }
    val isLocalOwner = guestProfile.isLocalOwner

    val hasOverlay = toolsInitialTab != null || showParentMode || showCompetitions || showOfflineHub || (showOwnerDashboard && isLocalOwner)
    val handleNavSelect: (FloatingNavItem) -> Unit = { item ->
        if (item.isCompetitions) {
            toolsInitialTab = null
            showParentMode = false
            showOfflineHub = false
            showCompetitions = true
        } else {
            showCompetitions = false
            toolsInitialTab = null
            showParentMode = false
            showOfflineHub = false
            selectedTab = item.tabIndex
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail && !hasOverlay) {
                        FloatingTabletRail(
                            selectedTab = selectedTab,
                            showCompetitions = showCompetitions,
                            isAdmin = isLocalOwner,
                            onHomeClick = { showCompetitions = false; selectedTab = TAB_HOME },
                            onSelectItem = handleNavSelect,
                            onOpenOwner = { if (isLocalOwner) showOwnerDashboard = true },
                            modifier = Modifier
                                .statusBarsPadding()
                                .padding(vertical = 14.dp, horizontal = 10.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (!hasOverlay) {
                            FloatingTopPillBar(
                                isAccountSelected = selectedTab == TAB_ACCOUNT,
                                isAdmin = isLocalOwner,
                                hasPro = isLocalOwner,
                                onOpenSupport = {
                                    openTelegramSupport(
                                        context,
                                        "السلام عليكم، أحتاج مساعدة في تطبيق القمة.\nالاسم: ${guestProfile.displayName}\nاليوزر: @${guestProfile.username}",
                                    )
                                },
                                onOpenPlans = { showPlansSheet = true },
                                onOpenLibrary = { toolsInitialTab = 0 },
                                onOpenTimer = { toolsInitialTab = 2 },
                                onOpenAccount = { selectedTab = TAB_ACCOUNT },
                                onOpenOwner = { if (isLocalOwner) showOwnerDashboard = true },
                                onLogoClick = { selectedTab = TAB_HOME },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(
                                    bottom = if (!useRail && !hasOverlay && (selectedTab == TAB_NIBRAS || selectedTab == TAB_COMMUNITIES || selectedTab == TAB_ACCOUNT)) {
                                        96.dp
                                    } else 0.dp
                                ),
                        ) {
                            GuestModeContent(
                                selectedTab = selectedTab,
                                toolsInitialTab = toolsInitialTab,
                                showParentMode = showParentMode,
                                guestProfile = guestProfile,
                                darkTheme = darkTheme,
                                onUpdateGuest = onUpdateGuest,
                                onToggleTheme = onToggleTheme,
                                onSelectTab = { showCompetitions = false; selectedTab = it },
                                onSetToolsTab = { toolsInitialTab = it },
                                onSetParentMode = { showParentMode = it },
                                onExitToLogin = onExitToLogin,
                                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                showPlansSheet = showPlansSheet,
                                onSetPlansSheet = { showPlansSheet = it },
                                showCompetitions = showCompetitions,
                                onSetCompetitions = { showCompetitions = it },
                                showOwnerDashboard = showOwnerDashboard,
                                onSetOwnerDashboard = { showOwnerDashboard = it },
                                showOfflineHub = showOfflineHub,
                                onSetOfflineHub = { showOfflineHub = it },
                                onDeleteAccount = onDeleteAccount,
                            )
                        }
                    }
                }

                if (!useRail && !hasOverlay) {
                    FloatingBottomPillBar(
                        selectedTab = selectedTab,
                        showCompetitions = showCompetitions,
                        onHomeClick = { showCompetitions = false; selectedTab = TAB_HOME },
                        onSelectItem = handleNavSelect,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedShell(
    uid: String,
    displayName: String,
    darkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember(uid) {
        runCatching { AlQimmaRepository(context.applicationContext) }.getOrNull()
    }
    if (repository == null) {
        StartupRecoveryScreen(
            errorMessage = "تعذر الاتصال بقاعدة البيانات المحلية/السحابية.",
            onRetry = onSignOut,
        )
        return
    }

    val vm: MainViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer { MainViewModel(uid, displayName, repository) }
        }
    )
    val aiVm: NibrasAiViewModel = viewModel(key = "nibras_$uid")

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val isAdmin by vm.isAdminState.collectAsStateWithLifecycle()
    val previewAsStudent by vm.previewAsStudent.collectAsStateWithLifecycle()
    val lessonsState by vm.lessonsState.collectAsStateWithLifecycle()
    val examsState by vm.examsState.collectAsStateWithLifecycle()
    val attemptsState by vm.attemptsState.collectAsStateWithLifecycle()
    val tasksState by vm.studyTasksState.collectAsStateWithLifecycle()
    val communitiesState by vm.communitiesState.collectAsStateWithLifecycle()
    val announcementsState by vm.announcementsState.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val messagesState by vm.activeMessagesState.collectAsStateWithLifecycle()
    val allCodesState by vm.allCodesState.collectAsStateWithLifecycle()
    val allUsersState by vm.allUsersState.collectAsStateWithLifecycle()
    val libraryState by vm.libraryState.collectAsStateWithLifecycle()
    val shortsState by vm.shortsState.collectAsStateWithLifecycle()
    val allShortsForAdminState by vm.allShortsForAdminState.collectAsStateWithLifecycle()
    val shortReportsState by vm.shortReportsState.collectAsStateWithLifecycle()
    val auditLogsState by vm.auditLogsState.collectAsStateWithLifecycle()
    val competitionsState by vm.competitionsState.collectAsStateWithLifecycle()
    val rankingsState by vm.activeRankingsState.collectAsStateWithLifecycle()
    val myQuestionsState by vm.myTeacherQuestionsState.collectAsStateWithLifecycle()
    val myTicketsState by vm.mySupportTicketsState.collectAsStateWithLifecycle()
    val allQuestionsState by vm.allTeacherQuestionsState.collectAsStateWithLifecycle()
    val allTicketsState by vm.allSupportTicketsState.collectAsStateWithLifecycle()
    val lastGeneratedCodes by vm.lastGeneratedCodes.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(TAB_HOME) }
    var showOwnerDashboard by rememberSaveable { mutableStateOf(false) }
    var showCompetitions by rememberSaveable { mutableStateOf(false) }
    var toolsInitialTab by rememberSaveable { mutableStateOf<Int?>(null) }
    var supportInitialTab by rememberSaveable { mutableStateOf<Int?>(null) }
    var showParentMode by rememberSaveable { mutableStateOf(false) }
    var showMistakesBank by rememberSaveable { mutableStateOf(false) }
    var showTrendingFeed by rememberSaveable { mutableStateOf(false) }
    var showOfflineHub by rememberSaveable { mutableStateOf(false) }
    var showGlobalSearch by rememberSaveable { mutableStateOf(false) }
    var showIntelligence by rememberSaveable { mutableStateOf(false) }
    var showQuranAzkar by rememberSaveable { mutableStateOf(false) }
    var showRedeemDialog by remember { mutableStateOf(false) }
    var showPlansSheet by remember { mutableStateOf(false) }
    var localMeta by remember(uid, isAdmin) {
        mutableStateOf(LocalSocialStore.loadAccountMeta(context, uid, isAdmin))
    }
    var academicProfile by remember(uid, profile?.grade, profile?.track, localMeta.system, localMeta.baccalaureateTrack) {
        mutableStateOf(
            EducationalIdentityEngine.loadProfile(
                context = context,
                accountKey = uid,
                fallback = AcademicProfile(
                    accountKey = uid,
                    system = localMeta.system,
                    grade = profile?.gradeEnum ?: Grade.THIRD,
                    track = profile?.trackEnum ?: Track.SCIENCE,
                    bacTrack = localMeta.baccalaureateTrack,
                ),
            )
        )
    }
    var studentLocation by remember(uid) {
        mutableStateOf(EgyptLocations.loadLocation(context, uid))
    }
    var dismissedSetupThisSession by remember(uid) { mutableStateOf(false) }
    val effectiveUsername = localMeta.username.ifBlank { if (isAdmin) OWNER_USERNAME else "student" }
    val effectiveVerified = isAdmin || localMeta.verificationStatus == VerificationStatus.VERIFIED
    val effectiveAuthorName = profile?.displayName?.ifBlank { displayName } ?: displayName
    var activeExam by remember { mutableStateOf<Exam?>(null) }
    var activeLesson by remember { mutableStateOf<Lesson?>(null) }
    var activeCommunity by remember { mutableStateOf<Community?>(null) }

    val openCommunity: (Community?) -> Unit = { comm ->
        activeCommunity = comm
        vm.selectCommunity(comm?.id)
    }

    val showOwnerOverlay = showOwnerDashboard && isAdmin
    val hasOverlay = showOwnerOverlay || showCompetitions || toolsInitialTab != null || supportInitialTab != null || showParentMode || showMistakesBank || showTrendingFeed || showOfflineHub || showGlobalSearch || showIntelligence || showQuranAzkar
    val hideChromeForFullScreenMedia = activeLesson != null && selectedTab == TAB_VIDEOS

    // Return to Home on back press when viewing secondary tabs (Videos handles its own internal stack)
    BackHandler(enabled = !hasOverlay && selectedTab in setOf(TAB_NIBRAS, TAB_COMMUNITIES, TAB_ACCOUNT, TAB_SHORTS)) {
        selectedTab = TAB_HOME
    }

    val handleNavSelect: (FloatingNavItem) -> Unit = { item ->
        if (item.isCompetitions) {
            showCompetitions = true
        } else {
            showCompetitions = false
            toolsInitialTab = null
            supportInitialTab = null
            showParentMode = false
            showQuranAzkar = false
            selectedTab = item.tabIndex
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            if (showOwnerOverlay) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    OwnerDashboardScreen(
                        codesState = allCodesState,
                        usersState = allUsersState,
                        lessonsState = lessonsState,
                        examsState = examsState,
                        communitiesState = communitiesState,
                        announcementsState = announcementsState,
                        competitionsState = competitionsState,
                        libraryState = libraryState,
                        shortsState = allShortsForAdminState,
                        teacherQuestionsState = allQuestionsState,
                        supportTicketsState = allTicketsState,
                        lastGeneratedCodes = lastGeneratedCodes,
                        isBusy = isBusy,
                        onBack = { showOwnerDashboard = false },
                        onSeedCurriculum = { vm.seedCurriculum() },
                        onGenerateCodes = vm::generateCodes,
                        onClearLastGeneratedCodes = vm::clearLastGeneratedCodes,
                        onSetCodeStatus = vm::setCodeStatus,
                        onDeleteCode = vm::deleteCode,
                        onCreateLesson = vm::createLesson,
                        onDeleteLesson = vm::deleteLesson,
                        onCreateExam = vm::createExam,
                        onUpdateExam = vm::updateExam,
                        onDeleteExam = vm::deleteExam,
                        onCreateCommunity = vm::createCommunity,
                        onDeleteCommunity = vm::deleteCommunity,
                        onCreateAnnouncement = vm::createAnnouncement,
                        onDeleteAnnouncement = vm::deleteAnnouncement,
                        onCreateCompetition = vm::createCompetition,
                        onDeleteCompetition = vm::deleteCompetition,
                        onCreateLibrary = vm::createLibraryItem,
                        onDeleteLibrary = vm::deleteLibraryItem,
                        onCreateShort = vm::createShort,
                        onDeleteShort = vm::deleteShort,
                        onAnswerQuestion = vm::answerTeacherQuestion,
                        onReplyTicket = vm::replySupportTicket,
                        onUpdateUser = vm::adminUpdateUser,
                        onNotify = { m -> scope.launch { snackbarHostState.showSnackbar(m) } },
                        shortReportsState = shortReportsState,
                        auditLogsState = auditLogsState,
                        onSetShortVisibility = vm::setShortVisibility,
                        onResolveShortReport = vm::resolveShortReport,
                    )
                }
            } else if (showCompetitions) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    CompetitionsScreen(
                        profile = profile,
                        competitionsState = competitionsState,
                        rankingsState = rankingsState,
                        onSelectCompetitionForRankings = vm::selectCompetition,
                        onSubmitCompetition = vm::submitCompetition,
                        onBack = { showCompetitions = false; vm.selectCompetition(null) },
                    )
                }
            } else if (toolsInitialTab != null) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    StudyToolsScreen(
                        initialTab = toolsInitialTab ?: 0,
                        profile = profile,
                        libraryState = libraryState,
                        shortsState = shortsState,
                        onLikeShort = vm::likeShort,
                        onOpenRedeemCode = { showRedeemDialog = true },
                        onBack = { toolsInitialTab = null },
                        authorName = effectiveAuthorName,
                        authorUsername = effectiveUsername,
                        authorVerified = effectiveVerified,
                        system = localMeta.system,
                        bacTrack = localMeta.baccalaureateTrack,
                        onOpenPlans = { showPlansSheet = true },
                        accountKey = uid,
                        onShortWatchedReward = { short ->
                            scope.launch {
                                snackbarHostState.showSnackbar("تمت مشاهدة «${short.title}» داخل التطبيق ✓")
                            }
                        },
                        onSubmitShortReport = { shortId, shortTitle, reason ->
                            vm.submitShortReport(shortId, shortTitle, effectiveAuthorName, reason)
                        },
                        onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    )
                }
            } else if (supportInitialTab != null) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    SupportHubScreen(
                        initialTab = supportInitialTab ?: 0,
                        profile = profile,
                        questionsState = myQuestionsState,
                        ticketsState = myTicketsState,
                        onAskTeacher = vm::askTeacher,
                        onDeleteQuestion = vm::deleteTeacherQuestion,
                        onSubmitTicket = vm::submitSupportTicket,
                        onBack = { supportInitialTab = null },
                    )
                }
            } else if (showOfflineHub) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    OfflineDownloadsScreen(
                        onOpenLesson = { lesson ->
                            showOfflineHub = false
                            activeLesson = lesson
                            selectedTab = TAB_VIDEOS
                        },
                        onBack = { showOfflineHub = false },
                    )
                }
            } else if (showGlobalSearch) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    GlobalSearchScreen(
                        accountKey = uid,
                        profile = academicProfile,
                        lessons = (lessonsState as? UiState.Success)?.data.orEmpty(),
                        exams = (examsState as? UiState.Success)?.data.orEmpty(),
                        libraryItems = (libraryState as? UiState.Success)?.data.orEmpty(),
                        shorts = (shortsState as? UiState.Success)?.data.orEmpty(),
                        communities = (communitiesState as? UiState.Success)?.data.orEmpty(),
                        mistakes = remember(uid) { SmartLearningStores.loadMistakes(context, uid) },
                        onBack = { showGlobalSearch = false },
                        onOpenLesson = { lesson ->
                            showGlobalSearch = false
                            activeLesson = lesson
                            selectedTab = TAB_VIDEOS
                        },
                        onOpenExams = { showGlobalSearch = false; selectedTab = TAB_VIDEOS },
                        onOpenLibrary = { showGlobalSearch = false; toolsInitialTab = 0 },
                        onOpenShorts = { showGlobalSearch = false; selectedTab = TAB_SHORTS },
                        onOpenCommunities = { showGlobalSearch = false; selectedTab = TAB_COMMUNITIES },
                        onOpenMistakes = { showGlobalSearch = false; showMistakesBank = true },
                    )
                }
            } else if (showIntelligence) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    IntelligenceDashboardScreen(
                        accountKey = uid,
                        profile = academicProfile,
                        lessons = (lessonsState as? UiState.Success)?.data.orEmpty(),
                        watchedLessonIds = remember(uid) { WatchAndDownloadStore.getWatchedLessonIds(context, uid) },
                        exams = (examsState as? UiState.Success)?.data.orEmpty(),
                        attempts = (attemptsState as? UiState.Success)?.data.orEmpty(),
                        libraryItems = (libraryState as? UiState.Success)?.data.orEmpty(),
                        shorts = (shortsState as? UiState.Success)?.data.orEmpty(),
                        mistakes = remember(uid) { SmartLearningStores.loadMistakes(context, uid) },
                        tasks = (tasksState as? UiState.Success)?.data.orEmpty(),
                        onUpdateProfile = { academicProfile = it },
                        onOpenLesson = { lesson ->
                            showIntelligence = false
                            activeLesson = lesson
                            selectedTab = TAB_VIDEOS
                        },
                        onOpenMistakes = { showIntelligence = false; showMistakesBank = true },
                        onOpenExams = { showIntelligence = false; selectedTab = TAB_VIDEOS },
                        onOpenLibrary = { showIntelligence = false; toolsInitialTab = 0 },
                        onOpenShorts = { showIntelligence = false; selectedTab = TAB_SHORTS },
                        onOpenGlobalSearch = { showIntelligence = false; showGlobalSearch = true },
                        onOpenAcademicSetup = { showIntelligence = false; selectedTab = TAB_ACCOUNT },
                        onBack = { showIntelligence = false },
                    )
                }
            } else if (showQuranAzkar) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    QuranAzkarScreen(
                        accountKey = uid,
                        onBack = { showQuranAzkar = false },
                        onNotify = { m -> scope.launch { snackbarHostState.showSnackbar(m) } },
                    )
                }
            } else if (showMistakesBank) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    MistakesBankScreen(
                        accountKey = uid,
                        onBack = { showMistakesBank = false },
                    )
                }
            } else if (showTrendingFeed) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    LiveYouTubeFeedScreen(
                        system = localMeta.system,
                        grade = profile?.gradeEnum ?: Grade.THIRD,
                        track = profile?.trackEnum ?: Track.SCIENCE,
                        bacTrack = localMeta.baccalaureateTrack,
                        onPlayLessonInApp = { lesson ->
                            showTrendingFeed = false
                            activeLesson = lesson
                            selectedTab = TAB_VIDEOS
                        },
                        onBack = { showTrendingFeed = false },
                        onOpenCuratedLessons = {
                            showTrendingFeed = false
                            selectedTab = TAB_VIDEOS
                        },
                    )
                }
            } else if (showParentMode) {
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = MaterialTheme.colorScheme.background) {
                    ParentModeScreen(
                        profile = profile,
                        attempts = (attemptsState as? UiState.Success)?.data.orEmpty(),
                        tasks = (tasksState as? UiState.Success)?.data.orEmpty(),
                        onBack = { showParentMode = false },
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail && !hideChromeForFullScreenMedia) {
                            FloatingTabletRail(
                                selectedTab = selectedTab,
                                showCompetitions = showCompetitions,
                                isAdmin = isAdmin && !previewAsStudent,
                                onHomeClick = { selectedTab = TAB_HOME },
                                onSelectItem = handleNavSelect,
                                onOpenOwner = { showOwnerDashboard = true },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(vertical = 14.dp, horizontal = 10.dp),
                            )
                        }

                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            // Top Floating Pill Bar
                            if (!hideChromeForFullScreenMedia) {
                                FloatingTopPillBar(
                                    isAccountSelected = selectedTab == TAB_ACCOUNT,
                                    isAdmin = isAdmin && !previewAsStudent,
                                    hasPro = profile?.hasProAccess == true && !(isAdmin && previewAsStudent),
                                    onOpenSupport = { supportInitialTab = 1 },
                                    onOpenPlans = { showPlansSheet = true },
                                    onOpenLibrary = { toolsInitialTab = 0 },
                                    onOpenTimer = { toolsInitialTab = 2 },
                                    onOpenAccount = { selectedTab = TAB_ACCOUNT },
                                    onOpenOwner = { showOwnerDashboard = true },
                                    onLogoClick = { selectedTab = TAB_HOME },
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(
                                        bottom = if (!useRail && (selectedTab == TAB_NIBRAS || selectedTab == TAB_COMMUNITIES || selectedTab == TAB_ACCOUNT)) {
                                            96.dp
                                        } else 0.dp
                                    ),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                Crossfade(
                                    targetState = selectedTab,
                                    animationSpec = tween(durationMillis = 200),
                                    label = "main_tab_transition",
                                ) { tab ->
                                    when (tab) {
                                        TAB_HOME -> HomeScreen(
                                            profile = profile,
                                            isAdmin = isAdmin,
                                            previewAsStudent = previewAsStudent,
                                            lessonsState = lessonsState,
                                            examsState = examsState,
                                            announcementsState = announcementsState,
                                            tasksState = tasksState,
                                            attemptsState = attemptsState,
                                            shorts = (shortsState as? UiState.Success)?.data.orEmpty(),
                                            username = effectiveUsername,
                                            isVerified = effectiveVerified,
                                            system = localMeta.system,
                                            bacTrack = localMeta.baccalaureateTrack,
                                            onOpenLearn = { selectedTab = TAB_VIDEOS },
                                            onOpenNibras = { selectedTab = TAB_NIBRAS },
                                            onOpenCommunities = { selectedTab = TAB_COMMUNITIES },
                                            onOpenRedeemCode = { showRedeemDialog = true },
                                            onOpenOwnerDashboard = { showOwnerDashboard = true },
                                            onOpenCompetitions = { showCompetitions = true },
                                            onOpenTools = { t -> toolsInitialTab = t },
                                            onOpenSupport = { t -> supportInitialTab = t },
                                            onOpenParentMode = { showParentMode = true },
                                            onOpenAchievements = { selectedTab = TAB_ACCOUNT },
                                            onOpenPlans = { showPlansSheet = true },
                                            onStartExam = { exam ->
                                                activeExam = exam
                                                selectedTab = TAB_VIDEOS
                                            },
                                            onOpenLesson = { lesson ->
                                                activeLesson = lesson
                                                selectedTab = TAB_VIDEOS
                                            },
                                            onOpenShorts = { selectedTab = TAB_SHORTS },
                                            onOpenMistakesBank = { showMistakesBank = true },
                                            onOpenTrending = { showTrendingFeed = true },
                                            onOpenGlobalSearch = { showGlobalSearch = true },
                                            onOpenIntelligence = { showIntelligence = true },
                                            onOpenQuranAzkar = { showQuranAzkar = true },
                                        )

                                        TAB_VIDEOS -> LearnScreen(
                                            profile = profile,
                                            lessonsState = lessonsState,
                                            examsState = examsState,
                                            attemptsState = attemptsState,
                                            activeExam = activeExam,
                                            activeLesson = activeLesson,
                                            onSelectExam = { activeExam = it },
                                            onSelectLesson = { activeLesson = it },
                                            onMarkLessonDone = { vm.markLessonDone(it) },
                                            onSubmitExam = { exam, score, total, cb -> vm.submitExam(exam, score, total, cb) },
                                            onOpenRedeemCode = { showRedeemDialog = true },
                                            forceFreePreview = isAdmin && previewAsStudent,
                                            authorName = effectiveAuthorName,
                                            authorUsername = effectiveUsername,
                                            authorVerified = effectiveVerified,
                                            system = localMeta.system,
                                            bacTrack = localMeta.baccalaureateTrack,
                                            onOpenPlans = { showPlansSheet = true },
                                        )

                                        TAB_NIBRAS -> NibrasScreen(
                                            profile = profile,
                                            aiViewModel = aiVm,
                                            academicProfile = academicProfile,
                                            lessons = (lessonsState as? UiState.Success)?.data.orEmpty(),
                                            libraryItems = (libraryState as? UiState.Success)?.data.orEmpty(),
                                            mistakes = remember(uid) { SmartLearningStores.loadMistakes(context, uid) },
                                            onApplyAiStudyPlan = { tasks, done -> vm.applyAiStudyPlan(tasks, done) },
                                        )

                                        TAB_COMMUNITIES -> {
                                            val mergedCommunitiesState = when (val st = communitiesState) {
                                                is UiState.Success -> {
                                                    val locGroups = EgyptLocations.buildLocalGroups(
                                                        location = studentLocation,
                                                        userGrade = profile?.gradeEnum ?: Grade.THIRD,
                                                    )
                                                    val locIds = locGroups.map { it.id }.toSet()
                                                    UiState.Success(locGroups + st.data.filterNot { it.id in locIds })
                                                }
                                                else -> st
                                            }
                                            CommunitiesScreen(
                                                profile = profile,
                                                isAdmin = isAdmin && !previewAsStudent,
                                                communitiesState = mergedCommunitiesState,
                                                activeCommunity = activeCommunity,
                                                messagesState = messagesState,
                                                onOpenCommunity = openCommunity,
                                                onJoinCommunity = { vm.joinCommunity(it) },
                                                onSendMessage = { comm, body, replyTo ->
                                                    vm.sendCommunityMessage(
                                                        community = comm,
                                                        authorName = profile?.displayName ?: displayName,
                                                        authorRole = if (isAdmin && !previewAsStudent) UserRole.ADMIN else UserRole.STUDENT,
                                                        body = body,
                                                        replyToMessageId = replyTo?.id.orEmpty(),
                                                        replyToAuthorName = replyTo?.authorName.orEmpty(),
                                                        replyToBody = replyTo?.body?.take(180).orEmpty(),
                                                    )
                                                },
                                                onDeleteMessage = { comm, msg ->
                                                    vm.deleteCommunityMessage(comm.id, msg.id)
                                                },
                                                onToggleAllowLinks = { comm, allow ->
                                                    vm.updateCommunityAllowLinks(comm.id, allow)
                                                    activeCommunity = comm.copy(allowLinks = allow)
                                                },
                                                onUpdatePinnedNotice = { comm, notice ->
                                                    vm.updateCommunityPinnedNotice(comm.id, notice)
                                                    activeCommunity = comm.copy(pinnedNotice = notice)
                                                },
                                                onOpenRedeemCode = { showRedeemDialog = true },
                                                onOpenCompetitions = { showCompetitions = true },
                                            )
                                        }

                                        TAB_ACCOUNT -> AccountScreen(
                                            profile = profile,
                                            isAdmin = isAdmin,
                                            previewAsStudent = previewAsStudent,
                                            darkTheme = darkTheme,
                                            tasksState = tasksState,
                                            attemptsState = attemptsState,
                                            leaderboardState = leaderboardState,
                                            onToggleTheme = onToggleTheme,
                                            onTogglePreviewAsStudent = vm::togglePreviewAsStudent,
                                            onUpdateProfile = vm::updateOwnProfile,
                                            onOpenRedeemCode = { showRedeemDialog = true },
                                            onOpenOwnerDashboard = { showOwnerDashboard = true },
                                            onOpenParentMode = { showParentMode = true },
                                            onOpenSupport = { supportInitialTab = 0 },
                                            onAddTask = vm::addStudyTask,
                                            onToggleTask = vm::toggleStudyTask,
                                            onDeleteTask = vm::deleteStudyTask,
                                            onSignOut = onSignOut,
                                            localMeta = localMeta,
                                            onSaveMeta = { newMeta ->
                                                val saved = newMeta.copy(onboardingCompleted = true)
                                                LocalSocialStore.saveAccountMeta(context, uid, saved, isOwner = isAdmin)
                                                localMeta = saved
                                            },
                                            academicProfile = academicProfile,
                                            onUpdateAcademicProfile = { updated ->
                                                academicProfile = updated
                                            },
                                            onOpenPlans = { showPlansSheet = true },
                                            onOpenOfflineHub = { showOfflineHub = true },
                                            onLocationSaved = { loc -> studentLocation = loc },
                                        )

                                        TAB_SHORTS -> ShortsFeedContent(
                                            shortsState = shortsState,
                                            userGrade = profile?.gradeEnum,
                                            accountKey = uid,
                                            onLike = vm::likeShort,
                                            authorName = effectiveAuthorName,
                                            authorUsername = effectiveUsername,
                                            authorVerified = effectiveVerified,
                                            hasPro = profile?.hasProAccess == true && !(isAdmin && previewAsStudent),
                                            lessons = (lessonsState as? UiState.Success)?.data.orEmpty(),
                                            onOpenLesson = { lesson ->
                                                activeLesson = lesson
                                                selectedTab = TAB_VIDEOS
                                            },
                                            onOpenPlans = { showPlansSheet = true },
                                            onShortWatchedReward = { short ->
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("تمت مشاهدة «${short.title}» داخل التطبيق ✓")
                                                }
                                            },
                                            onSubmitShortReport = { shortId, shortTitle, reason ->
                                                vm.submitShortReport(shortId, shortTitle, effectiveAuthorName, reason)
                                            },
                                            onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                            bottomInsetPadding = if (!useRail) 90 else 12,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Phone Floating Pill Bottom Bar with elevated glowing Home button
                    if (!useRail && !hasOverlay && !hideChromeForFullScreenMedia) {
                        FloatingBottomPillBar(
                            selectedTab = selectedTab,
                            showCompetitions = showCompetitions,
                            onHomeClick = { selectedTab = TAB_HOME },
                            onSelectItem = handleNavSelect,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }

    if (showRedeemDialog) {
        RedeemCodeDialog(
            onDismiss = { showRedeemDialog = false },
            onRedeem = { code ->
                vm.redeemCode(code, profile?.displayName ?: displayName)
            },
        )
    }

    if (showPlansSheet) {
        val gradeLabel = EducationalIdentityEngine.formatAcademicBadgeAr(academicProfile)
        SubscriptionPlansSheet(
            currentPlan = profile?.planEnum ?: PlanTier.FREE,
            studentName = effectiveAuthorName,
            username = effectiveUsername,
            gradeLabel = gradeLabel,
            onOpenRedeemCode = {
                showPlansSheet = false
                showRedeemDialog = true
            },
            onDismiss = { showPlansSheet = false },
        )
    }

    if (profile != null && !localMeta.onboardingCompleted && !dismissedSetupThisSession) {
        AcademicSetupDialog(
            initialName = effectiveAuthorName,
            initialUsername = if (isAdmin) OWNER_USERNAME else localMeta.username,
            initialSystem = localMeta.system,
            initialGrade = profile.gradeEnum,
            initialTrack = profile.trackEnum,
            initialBacTrack = localMeta.baccalaureateTrack,
            ownerKey = uid,
            isOwner = isAdmin,
            onSave = { name, handle, sys, grade, track, bacTrack ->
                val schoolLabel = studentLocation.toSchoolStorageString().ifBlank { profile.school }
                val savedAcademic = EducationalIdentityEngine.saveProfile(
                    context = context,
                    rawProfile = academicProfile.copy(
                        accountKey = uid,
                        system = sys,
                        grade = grade,
                        track = track,
                        bacTrack = bacTrack,
                    ),
                )
                academicProfile = savedAcademic
                vm.updateOwnProfile(name, savedAcademic.grade, savedAcademic.track, schoolLabel)
                val updatedMeta = localMeta.copy(
                    username = handle,
                    system = savedAcademic.system,
                    baccalaureateTrack = savedAcademic.bacTrack,
                    selectedBacElective = savedAcademic.bacElective,
                    verificationStatus = if (isAdmin) VerificationStatus.VERIFIED else localMeta.verificationStatus,
                    onboardingCompleted = true,
                )
                LocalSocialStore.saveAccountMeta(context, uid, updatedMeta, isOwner = isAdmin)
                localMeta = updatedMeta
                dismissedSetupThisSession = true
                scope.launch {
                    snackbarHostState.showSnackbar("تم حفظ صفك ومسارك ومجموعات مدرستك بنجاح!")
                }
            },
            onDismiss = { dismissedSetupThisSession = true },
            onLocationSaved = { loc -> studentLocation = loc },
        )
    }
}

@Composable
private fun FloatingTopPillBar(
    isAccountSelected: Boolean,
    isAdmin: Boolean,
    hasPro: Boolean = false,
    onOpenSupport: () -> Unit,
    onOpenPlans: () -> Unit = {},
    onOpenLibrary: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenOwner: () -> Unit,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
        border = BorderStroke(
            width = if (hasPro) 1.5.dp else 1.dp,
            color = if (hasPro) QimmaGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
        ),
        shadowElevation = if (hasPro) 8.dp else 3.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // VIP Status Pill (gold crown for subscribers, sleek upgrade button for free students)
            Surface(
                onClick = onOpenPlans,
                shape = RoundedCornerShape(100.dp),
                color = if (hasPro) QimmaGold else QimmaGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, QimmaGold.copy(alpha = if (hasPro) 1f else 0.6f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("top_vip_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = if (hasPro) "اشتراك VIP مفعل" else "ترقية إلى VIP",
                        tint = if (hasPro) NavyDeep else QimmaGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (hasPro) "VIP" else "ترقية",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (hasPro) NavyDeep else QimmaGold,
                    )
                }
            }

            // Center Brand Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.55f)),
                ) {
                    AlQimmaDrawableImage(
                        resId = R.drawable.ic_alqimma_logo,
                        contentDescription = "شعار القمة",
                        modifier = Modifier
                            .size(32.dp)
                            .padding(2.dp),
                    )
                }
                Text(
                    text = "القمة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Library PDF + Timer + Optional Owner + Account
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenLibrary,
                    modifier = Modifier.testTag("top_library_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "مكتبة PDF",
                        tint = QimmaGold,
                    )
                }
                IconButton(
                    onClick = onOpenTimer,
                    modifier = Modifier.testTag("top_timer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "مؤقت التركيز",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (isAdmin) {
                    IconButton(
                        onClick = onOpenOwner,
                        modifier = Modifier.testTag("top_owner_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "لوحة المالك",
                            tint = QimmaGold,
                        )
                    }
                }
                IconButton(
                    onClick = onOpenAccount,
                    modifier = Modifier.testTag("nav_account"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "حسابي",
                        tint = if (isAccountSelected) QimmaPrimary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomPillBar(
    selectedTab: Int,
    showCompetitions: Boolean,
    onHomeClick: () -> Unit,
    onSelectItem: (FloatingNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.97f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                // Start 2 items: Competitions, Videos
                SIDE_NAV_ITEMS.take(2).forEach { item ->
                    val active = if (item.isCompetitions) showCompetitions else (!showCompetitions && selectedTab == item.tabIndex)
                    FloatingNavTabButton(
                        item = item,
                        selected = active,
                        onClick = { onSelectItem(item) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Space for center elevated Home button
                Spacer(modifier = Modifier.width(64.dp))

                // End 2 items: Communities, Nibras
                SIDE_NAV_ITEMS.drop(2).forEach { item ->
                    val active = !showCompetitions && selectedTab == item.tabIndex
                    FloatingNavTabButton(
                        item = item,
                        selected = active,
                        onClick = { onSelectItem(item) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Elevated Circular Glowing Home Button
        val homeActive = !showCompetitions && selectedTab == TAB_HOME
        Box(
            modifier = Modifier
                .offset(y = (-16).dp)
                .size(60.dp)
                .shadow(elevation = if (homeActive) 12.dp else 6.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        if (homeActive) listOf(QimmaElectric, QimmaPrimary, QimmaPrimaryDeep)
                        else listOf(QimmaPrimary, QimmaPrimaryDeep)
                    )
                )
                .clickable(onClick = onHomeClick)
                .testTag("nav_home"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (homeActive) Icons.Rounded.Home else Icons.Outlined.Home,
                contentDescription = "الرئيسية",
                tint = Color.White,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun FloatingNavTabButton(
    item: FloatingNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (selected) accentTextColor() else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) QimmaPrimary.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(item.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = color,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FloatingTabletRail(
    selectedTab: Int,
    showCompetitions: Boolean,
    isAdmin: Boolean,
    onHomeClick: () -> Unit,
    onSelectItem: (FloatingNavItem) -> Unit,
    onOpenOwner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .width(82.dp)
            .fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val homeActive = !showCompetitions && selectedTab == TAB_HOME
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            if (homeActive) listOf(QimmaElectric, QimmaPrimary)
                            else listOf(QimmaPrimary, QimmaPrimaryDeep)
                        )
                    )
                    .clickable(onClick = onHomeClick)
                    .testTag("nav_home"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "الرئيسية",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(Modifier.height(6.dp))

            SIDE_NAV_ITEMS.forEach { item ->
                val active = if (item.isCompetitions) showCompetitions else (!showCompetitions && selectedTab == item.tabIndex)
                FloatingNavTabButton(
                    item = item,
                    selected = active,
                    onClick = { onSelectItem(item) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.weight(1f))

            if (isAdmin) {
                IconButton(onClick = onOpenOwner) {
                    Icon(
                        Icons.Rounded.AdminPanelSettings,
                        contentDescription = "لوحة المالك",
                        tint = QimmaGold,
                    )
                }
            }
        }
    }
}
