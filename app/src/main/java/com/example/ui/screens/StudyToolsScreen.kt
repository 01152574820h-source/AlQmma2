package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.BaccalaureateTrack
import com.example.data.CreatorShortsStore
import com.example.data.CurriculumFilter
import com.example.data.EducationSystem
import com.example.data.Grade
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.LocalSocialStore
import com.example.data.MediaUrlHelper
import com.example.data.OfflineMediaManager
import com.example.data.ReelSourceType
import com.example.data.StudyShort
import com.example.data.UserProfile
import com.example.data.WatchAndDownloadStore
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaErrorState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaLoadingBox
import com.example.ui.components.AlQimmaSearchBar
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreatorSubmissionSheet
import com.example.ui.components.InAppPdfViewerScreen
import com.example.ui.components.InAppYouTubeWebView
import com.example.ui.components.UnifiedShortPlayer
import com.example.ui.components.YouTubeThumbnailImage
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyToolsScreen(
    initialTab: Int = 0,
    profile: UserProfile?,
    libraryState: UiState<List<LibraryItem>>,
    shortsState: UiState<List<StudyShort>>,
    onLikeShort: (String) -> Unit,
    onOpenRedeemCode: () -> Unit,
    onBack: () -> Unit,
    authorName: String = "طالب القمة",
    authorUsername: String = "student",
    authorVerified: Boolean = false,
    system: EducationSystem = EducationSystem.THANAWEya,
    bacTrack: BaccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
    onOpenPlans: () -> Unit = onOpenRedeemCode,
    accountKey: String = profile?.userId?.ifBlank { authorUsername } ?: authorUsername,
    onShortWatchedReward: (StudyShort) -> Unit = {},
    onSubmitShortReport: ((shortId: String, shortTitle: String, reason: String) -> Unit)? = null,
    onNotify: (String) -> Unit = {},
) {
    var activeNote by remember { mutableStateOf<LibraryItem?>(null) }
    var videoPlayerUrl by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val hasPro = profile?.hasProAccess == true

    // Full-screen in-app PDF & Digital Booklet Viewer replaces the old external browser jump!
    activeNote?.let { note ->
        InAppPdfViewerScreen(
            item = note,
            onBack = { activeNote = null },
            onNotify = onNotify,
            onOpenCompanionVideo = { url -> videoPlayerUrl = url },
            hasPro = hasPro,
            onOpenPlans = onOpenPlans,
        )
        videoPlayerUrl?.let { url ->
            EmbeddedVideoSheet(
                rawUrl = url,
                onDismiss = { videoPlayerUrl = null },
            )
        }
        return
    }

    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Text("أدوات التفوق", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            listOf("مكتبة PDF", "ريلز القمة", "مؤقت التركيز").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            label,
                            maxLines = 1,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        when (selectedTab) {
            0 -> LibraryTab(
                libraryState = libraryState,
                hasPro = hasPro,
                userGrade = profile?.gradeEnum,
                gradeLabel = if (profile != null) {
                    CurriculumFilter.gradeTrackTitle(system, profile.gradeEnum, profile.trackEnum, bacTrack)
                } else "صفي فقط",
                onOpenNote = { activeNote = it },
                onOpenRedeemCode = onOpenPlans,
                onNotify = onNotify,
            )
            1 -> ShortsFeedContent(
                shortsState = shortsState,
                userGrade = profile?.gradeEnum,
                accountKey = accountKey,
                onLike = onLikeShort,
                authorName = authorName,
                authorUsername = authorUsername,
                authorVerified = authorVerified,
                hasPro = hasPro,
                onOpenPlans = onOpenPlans,
                onShortWatchedReward = onShortWatchedReward,
                onSubmitShortReport = onSubmitShortReport,
                onNotify = onNotify,
            )
            2 -> PomodoroTimerTab()
        }
    }

    videoPlayerUrl?.let { url ->
        EmbeddedVideoSheet(
            rawUrl = url,
            onDismiss = { videoPlayerUrl = null },
        )
    }
}

@Composable
private fun LibraryTab(
    libraryState: UiState<List<LibraryItem>>,
    hasPro: Boolean,
    userGrade: Grade?,
    gradeLabel: String,
    onOpenNote: (LibraryItem) -> Unit,
    onOpenRedeemCode: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedSubject by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var filterMyGrade by remember { mutableStateOf(true) }
    var showOfflineOnly by remember { mutableStateOf(false) }
    var showDownloadGateDialog by remember { mutableStateOf(false) }
    val savedFlags = remember { mutableStateMapOf<String, Boolean>() }

    when (libraryState) {
        is UiState.Loading -> AlQimmaLoadingBox("جاري تحميل المذكرات...")
        is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(libraryState.message) }
        is UiState.Success -> {
            val gradeScoped = if (filterMyGrade && userGrade != null) {
                libraryState.data.filter { CurriculumFilter.matchesGradeScope(it.grade, userGrade) }
            } else libraryState.data
            val subjects = remember(gradeScoped) { listOf("الكل") + gradeScoped.map { it.subject }.distinct().sorted() }
            val q = searchQuery.trim()
            val filtered = gradeScoped.filter { item ->
                val isSaved = savedFlags[item.id] ?: WatchAndDownloadStore.isLibrarySavedOffline(context, item.id)
                (selectedSubject == "الكل" || item.subject == selectedSubject) &&
                    (!showOfflineOnly || isSaved) &&
                    (q.isEmpty() || item.title.contains(q, true) || item.subject.contains(q, true) || item.teacherName.contains(q, true))
            }
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                    AlQimmaSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "ابحث عن مذكرة أو ملخص PDF...",
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (userGrade != null) {
                        item {
                            FilterChip(
                                selected = filterMyGrade,
                                onClick = {
                                    filterMyGrade = !filterMyGrade
                                    selectedSubject = "الكل"
                                },
                                label = { Text(if (filterMyGrade) "$gradeLabel ✓" else "كل الصفوف") },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                    item {
                        FilterChip(
                            selected = showOfflineOnly,
                            onClick = { showOfflineOnly = !showOfflineOnly },
                            label = { Text(if (showOfflineOnly) "المحفوظة ✓" else "المحفوظة") },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                    items(subjects) { s ->
                        FilterChip(
                            selected = selectedSubject == s,
                            onClick = { selectedSubject = s },
                            label = { Text(s) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        AlQimmaEmptyState(
                            title = if (showOfflineOnly) "لا توجد مذكرات محفوظة بعد" else "لا توجد مذكرات متاحة لصفك",
                            message = if (showOfflineOnly) {
                                "اضغط أيقونة التنزيل بجانب أي مذكرة لقراءتها في أي وقت."
                            } else {
                                "ستظهر هنا مذكرات PDF والملخصات فور إضافتها أو اضغط «كل الصفوف»."
                            },
                            icon = Icons.Rounded.PictureAsPdf,
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            val locked = item.accessEnum == AccessLevel.PRO && !hasPro
                            val isSaved = savedFlags[item.id]
                                ?: remember(item.id) { WatchAndDownloadStore.isLibrarySavedOffline(context, item.id) }
                            AlQimmaCard(
                                onClick = { if (locked) onOpenRedeemCode() else onOpenNote(item) },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (locked) QimmaGold.copy(0.2f) else QimmaPrimary.copy(0.18f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.PictureAsPdf,
                                            contentDescription = null,
                                            tint = if (locked) QimmaGold else accentTextColor(),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            AlQimmaBadge(text = item.subject)
                                            AlQimmaBadge(
                                                text = if (locked) "مشتركين" else "مجاني",
                                                containerColor = if (locked) QimmaGold.copy(0.2f) else StatusSuccessDark.copy(0.18f),
                                                contentColor = if (locked) QimmaGold else StatusSuccessDark,
                                            )
                                            if (isSaved) {
                                                AlQimmaBadge(
                                                    text = "محفوظ ✓",
                                                    containerColor = StatusSuccessDark.copy(0.16f),
                                                    contentColor = StatusSuccessDark,
                                                    icon = Icons.Rounded.BookmarkAdded,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            "${item.teacherName} • ${item.pagesCount} صفحة • ${if (hasPro) "معاينة وتنزيل أوفلاين" else "معاينة مجانية • التنزيل للمشتركين"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (!locked) {
                                        IconButton(
                                            onClick = {
                                                if (!hasPro) {
                                                    showDownloadGateDialog = true
                                                    return@IconButton
                                                }
                                                WatchAndDownloadStore.downloadLibraryItem(context, item)
                                                    .onSuccess { msg ->
                                                        savedFlags[item.id] = true
                                                        onNotify(msg)
                                                    }
                                                    .onFailure {
                                                        onNotify("تعذّر التنزيل حالياً")
                                                    }
                                            },
                                            modifier = Modifier.testTag("library_download_${item.id}"),
                                        ) {
                                            Icon(
                                                imageVector = when {
                                                    !hasPro -> Icons.Rounded.Lock
                                                    isSaved -> Icons.Rounded.DownloadDone
                                                    else -> Icons.Rounded.Download
                                                },
                                                contentDescription = when {
                                                    !hasPro -> "التنزيل متاح للمشتركين"
                                                    isSaved -> "محفوظة"
                                                    else -> "تنزيل المذكرة"
                                                },
                                                tint = when {
                                                    !hasPro -> QimmaPrimary
                                                    isSaved -> StatusSuccessDark
                                                    else -> QimmaElectric
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDownloadGateDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadGateDialog = false },
            icon = { Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = QimmaPrimary) },
            title = { Text("تنزيل الملفات للمشتركين فقط", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "يمكنك فتح ومعاينة المذكرات المجانية داخل التطبيق بحرية، بينما يقتصر تنزيل الملفات وحفظها للعمل بدون إنترنت على المشتركين النشطين."
                )
            },
            confirmButton = {
                AlQimmaGradientButton(
                    text = "الانتقال للباقات",
                    onClick = {
                        showDownloadGateDialog = false
                        onOpenRedeemCode()
                    },
                    modifier = Modifier.testTag("library_download_gate_plans"),
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showDownloadGateDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("إغلاق")
                }
            },
        )
    }
}

/**
 * World-class full-bleed vertical cinema player: "ريلز القمة".
 * Supports mixed video sources seamlessly under one neutral Al-Qimma identity with
 * Likes, Comments, Bookmarks, Share, Creator Submissions, Data-Saver, and VIP-exclusive access.
 */
@Composable
fun ShortsFeedContent(
    shortsState: UiState<List<StudyShort>>,
    userGrade: Grade?,
    accountKey: String,
    onLike: (String) -> Unit,
    authorName: String = "طالب القمة",
    authorUsername: String = "student",
    authorVerified: Boolean = false,
    hasPro: Boolean = false,
    lessons: List<Lesson> = emptyList(),
    onOpenLesson: ((Lesson) -> Unit)? = null,
    onOpenPlans: () -> Unit = {},
    onShortWatchedReward: (StudyShort) -> Unit = {},
    onSubmitShortReport: ((shortId: String, shortTitle: String, reason: String) -> Unit)? = null,
    onNotify: (String) -> Unit = {},
    bottomInsetPadding: Int = 0,
) {
    val context = LocalContext.current
    var activeCommentShort by remember { mutableStateOf<StudyShort?>(null) }
    var reportingShort by remember { mutableStateOf<StudyShort?>(null) }
    var showCreatorSheet by remember { mutableStateOf(false) }
    // 0=لك, 1=الكل, 2=المواد, 3=المدرسون, 4=YouTube, 5=TikTok, 6=المحفوظات, 7=VIP
    var activeFilter by remember { mutableIntStateOf(0) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var selectedTeacher by remember { mutableStateOf<String?>(null) }
    var isMuted by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var activeWebView by remember { mutableStateOf<android.webkit.WebView?>(null) }
    var creatorRefresh by remember { mutableIntStateOf(0) }
    val commentCounts = remember { mutableStateMapOf<String, Int>() }
    val likedState = remember { mutableStateMapOf<String, Boolean>() }
    val bookmarkedState = remember { mutableStateMapOf<String, Boolean>() }
    val watchedState = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(isMuted, activeWebView) {
        runCatching {
            activeWebView?.evaluateJavascript(
                "if (typeof qimmaSetMute === 'function') qimmaSetMute($isMuted);",
                null,
            )
        }
    }

    when (shortsState) {
        is UiState.Loading -> AlQimmaLoadingBox("جاري تجهيز ريلز القمة...")
        is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(shortsState.message) }
        is UiState.Success -> {
            val creatorApproved = remember(creatorRefresh) {
                CreatorShortsStore.listPublishedCreatorShorts(context)
            }
            val vipIds = remember(creatorRefresh) { CreatorShortsStore.getVipReelIds(context) }
            val hiddenIds = remember(creatorRefresh) { CreatorShortsStore.getHiddenShortIds(context) }
            val mergedAll = remember(shortsState.data, creatorApproved, hiddenIds) {
                val existingIds = shortsState.data.map { it.id }.toSet()
                (creatorApproved.filterNot { it.id in existingIds } + shortsState.data)
                    .filter { it.visibility == "PUBLISHED" && it.id !in hiddenIds }
            }

            fun isReelVip(short: StudyShort, globalIdx: Int): Boolean =
                short.id in vipIds || (globalIdx >= 3 && globalIdx % 4 == 3)

            val savedIds = remember(accountKey, bookmarkedState.size) {
                WatchAndDownloadStore.getBookmarkedShortIds(context, accountKey)
            }
            val availableSubjects = remember(mergedAll) {
                mergedAll.map { it.subject.ifBlank { "عام" } }.distinct().sorted()
            }
            val availableTeachers = remember(mergedAll) {
                mergedAll.map { it.teacherName.ifBlank { "معلم القمة" } }.distinct().sorted()
            }

            val shorts = remember(mergedAll, userGrade, activeFilter, selectedSubject, selectedTeacher, savedIds, vipIds, bookmarkedState.size) {
                val base = when (activeFilter) {
                    0 -> { // لك: personalized to student grade + interleaved YT/TikTok
                        val scoped = if (userGrade == null) mergedAll
                        else mergedAll.filter { CurriculumFilter.matchesGradeScope(it.grade, userGrade) }.ifEmpty { mergedAll }
                        CreatorShortsStore.interleaveBySource(scoped)
                    }
                    1 -> CreatorShortsStore.interleaveBySource(mergedAll) // الكل (interleaved YT/TikTok)
                    2 -> { // المواد
                        val chosen = selectedSubject
                        val filtered = if (chosen.isNullOrBlank()) mergedAll else mergedAll.filter { it.subject.ifBlank { "عام" } == chosen }
                        CreatorShortsStore.interleaveBySource(filtered)
                    }
                    3 -> { // المدرسون
                        val chosen = selectedTeacher
                        val filtered = if (chosen.isNullOrBlank()) mergedAll else mergedAll.filter { it.teacherName.ifBlank { "معلم القمة" } == chosen }
                        CreatorShortsStore.interleaveBySource(filtered)
                    }
                    4 -> mergedAll.filter { MediaUrlHelper.detectReelSource(it.youtubeUrl) == ReelSourceType.YOUTUBE }
                    5 -> mergedAll.filter { MediaUrlHelper.detectReelSource(it.youtubeUrl) == ReelSourceType.TIKTOK }
                    6 -> mergedAll.filter { it.id in savedIds || bookmarkedState[it.id] == true }
                    7 -> mergedAll.filterIndexed { idx, s -> isReelVip(s, idx) }
                    else -> CreatorShortsStore.interleaveBySource(mergedAll)
                }
                base
            }

            val filterBar: @Composable () -> Unit = {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(
                        listOf(
                            0 to "لك",
                            1 to "الكل",
                            2 to "المواد",
                            3 to "المدرسون",
                            4 to "YouTube",
                            5 to "TikTok",
                            6 to "المحفوظات",
                            7 to "VIP",
                        )
                    ) { (idx, label) ->
                        val selected = activeFilter == idx
                        val isVipChip = idx == 7
                        val isTikTokChip = idx == 5
                        Surface(
                            onClick = { activeFilter = idx },
                            shape = RoundedCornerShape(100.dp),
                            color = when {
                                selected && isVipChip -> QimmaGold
                                selected && isTikTokChip -> com.example.ui.theme.AccentViolet
                                selected -> QimmaPrimary
                                else -> NavyDeep.copy(alpha = 0.72f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isVipChip -> QimmaGold.copy(alpha = 0.7f)
                                    isTikTokChip && selected -> com.example.ui.theme.AccentViolet
                                    selected -> QimmaElectric
                                    else -> Color.White.copy(alpha = 0.24f)
                                },
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reels_filter_$idx"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (isVipChip) {
                                    Icon(
                                        Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = if (selected) NavyDeep else QimmaGold,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        selected && isVipChip -> NavyDeep
                                        isVipChip -> QimmaGold
                                        else -> Color.White
                                    },
                                )
                            }
                        }
                    }
                }
            }

            val subFilterStrip: (@Composable () -> Unit)? = when {
                activeFilter == 2 && availableSubjects.isNotEmpty() -> {
                    {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedSubject == null,
                                    onClick = { selectedSubject = null },
                                    label = { Text("كل المواد") },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                            items(availableSubjects) { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = if (selectedSubject == subj) null else subj },
                                    label = { Text(subj) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
                activeFilter == 3 && availableTeachers.isNotEmpty() -> {
                    {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedTeacher == null,
                                    onClick = { selectedTeacher = null },
                                    label = { Text("الكل") },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                            items(availableTeachers) { teacher ->
                                FilterChip(
                                    selected = selectedTeacher == teacher,
                                    onClick = { selectedTeacher = if (selectedTeacher == teacher) null else teacher },
                                    label = { Text(teacher) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
                else -> null
            }

            if (shorts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep),
                ) {
                    Column(modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)) {
                        filterBar()
                        subFilterStrip?.invoke()
                    }
                    Box(modifier = Modifier.align(Alignment.Center).padding(24.dp)) {
                        AlQimmaEmptyState(
                            title = when (activeFilter) {
                                6 -> "لا توجد مقاطع محفوظة بعد"
                                5 -> "لا توجد مقاطع TikTok مضافة بعد"
                                4 -> "لا توجد مقاطع YouTube Shorts مضافة بعد"
                                else -> "لا توجد مقاطع في هذا القسم"
                            },
                            message = when (activeFilter) {
                                6 -> "اضغط على أيقونة الحفظ بجانب أي مقطع لتجده هنا للمراجعة السريعة."
                                5 -> "يمكن لإدارة المنصة إضافة روابط TikTok معتمدة من لوحة التحكم لتظهر هنا مدمجة مع YouTube."
                                else -> "جرّب التبديل إلى «الكل» أو أرسل أول مقطع تعليمي لك من زر +!"
                            },
                            icon = Icons.Rounded.VideoLibrary,
                        )
                    }
                }
                return
            }

            var dataSaverEnabled by remember { mutableStateOf(OfflineMediaManager.isDataSaverEnabled(context)) }
            val endlessCount = remember(shorts.size) { if (shorts.size <= 1) shorts.size else Int.MAX_VALUE }
            val startIndex = remember(shorts.size, activeFilter, selectedSubject, selectedTeacher) {
                if (shorts.size <= 1) 0 else (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % shorts.size)
            }
            val pagerState = rememberPagerState(initialPage = startIndex, pageCount = { endlessCount })
            val currentShortIndex = pagerState.settledPage % shorts.size
            val currentShort = shorts[currentShortIndex]

            LaunchedEffect(currentShort.id, accountKey) {
                isPaused = false
                delay(4000L)
                val newlyWatched = WatchAndDownloadStore.markShortWatched(context, currentShort.id, accountKey)
                watchedState[currentShort.id] = true
                if (newlyWatched) {
                    onShortWatchedReward(currentShort)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
            ) {
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 0,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val realIndex = page % shorts.size
                    val short = shorts[realIndex]
                    val globalIndex = mergedAll.indexOfFirst { it.id == short.id }.coerceAtLeast(realIndex)
                    val isSettled = page == pagerState.settledPage
                    val vipReel = isReelVip(short, globalIndex)
                    val isLocked = vipReel && !hasPro
                    val sourceType = remember(short.youtubeUrl) { MediaUrlHelper.detectReelSource(short.youtubeUrl) }
                    val isWatched = watchedState[short.id]
                        ?: remember(short.id, accountKey) {
                            WatchAndDownloadStore.getWatchedShortIds(context, accountKey).contains(short.id)
                        }
                    val isLiked = likedState[short.id]
                        ?: remember(short.id, accountKey) {
                            WatchAndDownloadStore.isShortLiked(context, short.id, accountKey)
                        }
                    val isSaved = bookmarkedState[short.id]
                        ?: remember(short.id, accountKey) {
                            WatchAndDownloadStore.isShortBookmarked(context, short.id, accountKey)
                        }
                    val isCreatorVerified = remember(short.teacherName) {
                        CreatorShortsStore.isVerifiedCreator(context, short.teacherName) ||
                            short.teacherName.contains("القمة")
                    }
                    val linkedLesson = remember(short.id, short.subject, short.title, lessons) {
                        if (lessons.isEmpty()) null
                        else lessons.firstOrNull { l ->
                            l.subject == short.subject &&
                                (userGrade == null || CurriculumFilter.matchesGradeScope(l.grade, userGrade))
                        } ?: lessons.firstOrNull { it.subject == short.subject }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 8.dp,
                                end = 8.dp,
                                top = 6.dp,
                                bottom = (bottomInsetPadding + 8).dp,
                            )
                            .clip(RoundedCornerShape(28.dp))
                            .background(NavyDeep),
                    ) {
                        // Full-bleed vertical cinema stage — ONLY mounted when settled so only 1 video plays at a time
                        if (isLocked) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(NavyDeep, QimmaPrimaryDeep.copy(alpha = 0.45f), NavyDeep))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = QimmaGold.copy(alpha = 0.18f),
                                        border = BorderStroke(2.dp, QimmaGold.copy(alpha = 0.72f)),
                                        modifier = Modifier.size(76.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Lock, contentDescription = "محتوى حصري VIP", tint = QimmaGold, modifier = Modifier.size(38.dp))
                                        }
                                    }
                                    AlQimmaBadge(
                                        text = "مقطع حصري لأعضاء VIP",
                                        containerColor = QimmaGold.copy(alpha = 0.22f),
                                        contentColor = QimmaGold,
                                        icon = Icons.Rounded.WorkspacePremium,
                                    )
                                    Text(
                                        text = short.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = "هذا المقطع من خلاصات القمة الذهبية عالية التركيز. فعّل اشتراك VIP لفتح كل المقاطع الحصرية بلا حدود!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    AlQimmaGradientButton(
                                        text = "افتح الآن بالـ VIP",
                                        icon = Icons.Rounded.WorkspacePremium,
                                        goldAccent = true,
                                        onClick = onOpenPlans,
                                        modifier = Modifier
                                            .fillMaxWidth(0.85f)
                                            .testTag("reel_vip_unlock_button"),
                                    )
                                }
                            }
                        } else if (isSettled && sourceType != ReelSourceType.UNSUPPORTED) {
                            UnifiedShortPlayer(
                                rawUrl = short.youtubeUrl,
                                subject = short.subject,
                                autoplay = false,
                                loop = true,
                                mute = isMuted,
                                lowData = dataSaverEnabled,
                                requireTapToStream = dataSaverEnabled,
                                onWebViewReady = { wv ->
                                    if (isSettled) activeWebView = wv
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("short_player_${short.id}"),
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                YouTubeThumbnailImage(
                                    videoUrl = short.youtubeUrl,
                                    subject = short.subject,
                                    contentDescription = short.title,
                                    lowData = true,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(NavyDeep.copy(alpha = 0.42f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = QimmaPrimary.copy(alpha = 0.92f),
                                        border = BorderStroke(1.5.dp, QimmaElectric.copy(alpha = 0.85f)),
                                        modifier = Modifier.size(64.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل المقطع", tint = Color.White, modifier = Modifier.size(34.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // Subtle dark cinema bottom vignette so text is always crisp
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(250.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, NavyDeep.copy(alpha = 0.8f), NavyDeep.copy(alpha = 0.96f))
                                    )
                                ),
                        )

                        // Floating Side Action Rail (48.dp touch targets, luxury glass pills)
                        val targetId = "short_${short.id}"
                        val count = commentCounts[targetId]
                            ?: remember(targetId) { LocalSocialStore.commentCount(context, targetId) }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 10.dp, bottom = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // Creator Avatar
                            Box(contentAlignment = Alignment.BottomCenter) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (vipReel) QimmaGold.copy(alpha = 0.24f) else QimmaPrimary.copy(alpha = 0.28f),
                                    border = BorderStroke(
                                        2.dp,
                                        if (vipReel) QimmaGold else QimmaElectric,
                                    ),
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = short.teacherName.firstOrNull()?.toString() ?: "ق",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                                if (isCreatorVerified) {
                                    Icon(
                                        Icons.Rounded.Verified,
                                        contentDescription = "صانع محتوى موثّق",
                                        tint = QimmaGold,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }

                            // Like button
                            ReelRailAction(
                                icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                label = "${short.likesCount + if (isLiked) 1 else 0}",
                                tint = if (isLiked) com.example.ui.theme.AccentRose else Color.White,
                                contentDescription = "إعجاب بالمقطع",
                                tag = "short_like_${short.id}",
                                onClick = {
                                    val nowLiked = WatchAndDownloadStore.toggleShortLike(context, short.id, accountKey)
                                    likedState[short.id] = nowLiked
                                    if (nowLiked) onLike(short.id)
                                },
                            )

                            // Comments button
                            ReelRailAction(
                                icon = Icons.Rounded.ChatBubbleOutline,
                                label = "$count",
                                tint = Color.White,
                                contentDescription = "التعليقات",
                                tag = "short_comments_${short.id}",
                                onClick = { activeCommentShort = short },
                            )

                            // Save / Bookmark button
                            ReelRailAction(
                                icon = if (isSaved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkBorder,
                                label = if (isSaved) "محفوظ" else "حفظ",
                                tint = if (isSaved) QimmaElectric else Color.White,
                                contentDescription = "حفظ المقطع للمراجعة",
                                tag = "short_bookmark_${short.id}",
                                onClick = {
                                    val nowSaved = WatchAndDownloadStore.toggleShortBookmark(context, short.id, accountKey)
                                    bookmarkedState[short.id] = nowSaved
                                    onNotify(if (nowSaved) "تم حفظ المقطع في المحفوظات ✓" else "تمت الإزالة من المحفوظات")
                                },
                            )

                            // Mute / Unmute Audio Toggle
                            if (!isLocked && (sourceType == ReelSourceType.YOUTUBE || sourceType == ReelSourceType.DIRECT_VIDEO)) {
                                ReelRailAction(
                                    icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                    label = if (isMuted) "صامت" else "صوت",
                                    tint = if (isMuted) QimmaGold else Color.White,
                                    contentDescription = if (isMuted) "تشغيل الصوت" else "كتم الصوت",
                                    tag = "short_mute_${short.id}",
                                    onClick = { isMuted = !isMuted },
                                )
                            }

                            // Share button
                            ReelRailAction(
                                icon = Icons.Rounded.Share,
                                label = "مشاركة",
                                tint = Color.White,
                                contentDescription = "مشاركة المقطع",
                                tag = "short_share_${short.id}",
                                onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "شاهد فكرة «${short.title}» (${short.subject}) على منصة القمة:\n${short.keyTakeaway}",
                                        )
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(send, "مشاركة من ALQIMMA SHORTS")) }
                                        .onFailure { onNotify("تعذّر فتح قائمة المشاركة") }
                                },
                            )

                            // Open Original Video (safe https only)
                            if (MediaUrlHelper.isSafeHttpsUrl(short.youtubeUrl)) {
                                ReelRailAction(
                                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                    label = "الأصلي",
                                    tint = Color.White,
                                    contentDescription = "فتح الفيديو الأصلي",
                                    tag = "short_open_original_${short.id}",
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(short.youtubeUrl.trim())))
                                        }.onFailure { onNotify("تعذّر فتح الرابط الأصلي") }
                                    },
                                )
                            }

                            // Report Short
                            ReelRailAction(
                                icon = Icons.Rounded.Flag,
                                label = "إبلاغ",
                                tint = Color.White.copy(alpha = 0.85f),
                                contentDescription = "الإبلاغ عن المقطع",
                                tag = "short_report_${short.id}",
                                onClick = { reportingShort = short },
                            )

                            // Submit Creator Reel button
                            ReelRailAction(
                                icon = Icons.Rounded.Add,
                                label = "ارفع",
                                tint = Color.White,
                                containerColor = QimmaPrimary,
                                contentDescription = "قدّم مقطعاً تعليمياً جديداً",
                                tag = "reels_creator_submit_button",
                                onClick = { showCreatorSheet = true },
                            )
                        }

                        // Bottom Caption Overlay (leaves room for side rail)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 78.dp, bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AlQimmaBadge(
                                    text = short.subject,
                                    containerColor = QimmaPrimary.copy(0.28f),
                                    contentColor = QimmaElectric,
                                )
                                val sourceColor = when (sourceType) {
                                    ReelSourceType.TIKTOK -> com.example.ui.theme.AccentViolet
                                    ReelSourceType.YOUTUBE -> QimmaElectric
                                    ReelSourceType.DIRECT_VIDEO -> com.example.ui.theme.AccentEmerald
                                    ReelSourceType.UNSUPPORTED -> Color.White
                                }
                                AlQimmaBadge(
                                    text = when (sourceType) {
                                        ReelSourceType.TIKTOK -> "TikTok"
                                        ReelSourceType.YOUTUBE -> "YouTube"
                                        ReelSourceType.DIRECT_VIDEO -> "مباشر"
                                        ReelSourceType.UNSUPPORTED -> "${short.durationSec} ث"
                                    },
                                    containerColor = sourceColor.copy(alpha = 0.24f),
                                    contentColor = if (sourceType == ReelSourceType.UNSUPPORTED) Color.White else sourceColor,
                                )
                                if (sourceType != ReelSourceType.UNSUPPORTED) {
                                    AlQimmaBadge(
                                        text = "${short.durationSec} ث",
                                        containerColor = Color.White.copy(0.14f),
                                        contentColor = Color.White,
                                    )
                                }
                                if (vipReel) {
                                    AlQimmaBadge(
                                        text = "VIP",
                                        containerColor = QimmaGold.copy(0.26f),
                                        contentColor = QimmaGold,
                                        icon = Icons.Rounded.WorkspacePremium,
                                    )
                                }
                                if (isWatched) {
                                    AlQimmaBadge(
                                        text = "تمت ✓",
                                        containerColor = StatusSuccessDark.copy(0.28f),
                                        contentColor = StatusSuccessDark,
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        activeFilter = 3
                                        selectedTeacher = short.teacherName.ifBlank { "معلم القمة" }
                                        onNotify("تم عرض مقاطع: ${short.teacherName}")
                                    }
                                    .padding(horizontal = 4.dp)
                                    .testTag("short_teacher_${short.id}"),
                            ) {
                                Text(
                                    text = short.teacherName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isCreatorVerified) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(15.dp))
                                }
                            }
                            Text(
                                text = short.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(0.09f),
                                border = BorderStroke(1.dp, Color.White.copy(0.16f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = short.keyTakeaway,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                )
                            }
                            // Linked "Understand full lesson" button when a real lesson matches!
                            if (linkedLesson != null && onOpenLesson != null) {
                                Surface(
                                    onClick = { onOpenLesson(linkedLesson) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = QimmaGold.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.72f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("short_full_lesson_${short.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(17.dp))
                                        Text(
                                            text = "افهم الدرس بالكامل",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = QimmaGold,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "ALQIMMA SHORTS • اسحب للأعلى للتالي ↑ (${realIndex + 1}/${shorts.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.56f),
                            )
                        }
                    }
                }

                // Floating Top Filter Strip + Sub-filters + Play/Pause + Data Saver Toggle
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(NavyDeep.copy(alpha = 0.88f), Color.Transparent))
                        )
                        .padding(top = 10.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            filterBar()
                        }
                        if (MediaUrlHelper.detectReelSource(currentShort.youtubeUrl) == ReelSourceType.YOUTUBE && activeWebView != null) {
                            IconButton(
                                onClick = {
                                    val nextPaused = !isPaused
                                    isPaused = nextPaused
                                    val fn = if (nextPaused) "qimmaPause()" else "qimmaPlay()"
                                    runCatching {
                                        activeWebView?.evaluateJavascript(
                                            "if (typeof qimmaPause === 'function') $fn;",
                                            null,
                                        )
                                    }
                                },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = if (isPaused) "تشغيل" else "إيقاف مؤقت",
                                    tint = Color.White,
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                val next = !dataSaverEnabled
                                dataSaverEnabled = next
                                OfflineMediaManager.setDataSaverEnabled(context, next)
                                onNotify(if (next) "توفير الباقة مفعّل في ALQIMMA SHORTS ✓" else "تشغيل مباشر في ALQIMMA SHORTS")
                            },
                            shape = RoundedCornerShape(100.dp),
                            color = if (dataSaverEnabled) com.example.ui.theme.AccentEmerald.copy(alpha = 0.25f) else NavyDeep.copy(alpha = 0.72f),
                            border = BorderStroke(
                                1.dp,
                                if (dataSaverEnabled) com.example.ui.theme.AccentEmerald else Color.White.copy(alpha = 0.28f),
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.DataSaverOn,
                                    contentDescription = "توفير الباقة",
                                    tint = if (dataSaverEnabled) com.example.ui.theme.AccentEmerald else Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (dataSaverEnabled) "موفر" else "عادي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    subFilterStrip?.invoke()
                }
            }
        }
    }

    activeCommentShort?.let { s ->
        val tid = "short_${s.id}"
        CommentsBottomSheet(
            targetId = tid,
            title = s.title,
            authorName = authorName,
            authorUsername = authorUsername,
            authorVerified = authorVerified,
            onDismiss = { activeCommentShort = null },
            onCountChanged = { newCount -> commentCounts[tid] = newCount },
        )
    }

    reportingShort?.let { s ->
        var reason by remember(s.id) { mutableStateOf("") }
        val presets = listOf("محتوى غير مناسب", "الرابط لا يعمل", "مادة أو صف غير صحيح", "تكرار")
        AlertDialog(
            onDismissRequest = { reportingShort = null },
            title = { Text("الإبلاغ عن مقطع: ${s.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اختر سبب البلاغ أو اكتب تفاصيله لمراجعته في لوحة الإدارة:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(presets) { p ->
                            FilterChip(
                                selected = reason == p,
                                onClick = { reason = p },
                                label = { Text(p) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("سبب البلاغ") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = reason.trim().length >= 4,
                    onClick = {
                        val cleanReason = reason.trim()
                        if (onSubmitShortReport != null && cleanReason.length >= 4) {
                            onSubmitShortReport(s.id, s.title, cleanReason)
                        } else {
                            val res = CreatorShortsStore.submitReport(
                                context = context,
                                shortId = s.id,
                                shortTitle = s.title,
                                reporterAccount = authorUsername,
                                reason = cleanReason,
                            )
                            res.onSuccess {
                                onNotify("تم إرسال البلاغ للإدارة للمراجعة ✓")
                            }.onFailure { err ->
                                onNotify(err.message ?: "تعذر إرسال البلاغ")
                            }
                        }
                        reportingShort = null
                    },
                ) { Text("إرسال البلاغ") }
            },
            dismissButton = {
                TextButton(onClick = { reportingShort = null }) { Text("إلغاء") }
            },
        )
    }

    if (showCreatorSheet) {
        CreatorSubmissionSheet(
            creatorId = accountKey,
            creatorName = authorName,
            creatorUsername = authorUsername,
            onDismiss = { showCreatorSheet = false },
            onSubmitted = { msg ->
                creatorRefresh += 1
                onNotify(msg)
            },
        )
    }
}

@Composable
private fun ReelRailAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit,
    containerColor: Color = NavyDeep.copy(alpha = 0.68f),
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier
                .size(48.dp)
                .testTag(tag),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
private fun PomodoroTimerTab() {
    val presets = listOf(
        Triple(15, 3, "15/3 د"),
        Triple(25, 5, "25/5 د"),
        Triple(45, 10, "45/10 د"),
        Triple(50, 10, "50/10 د"),
    )
    var focusMinutes by remember { mutableIntStateOf(25) }
    var breakMinutes by remember { mutableIntStateOf(5) }
    var isBreak by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var remainingSec by remember { mutableIntStateOf(25 * 60) }
    var completedSessions by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
        }
        if (running && remainingSec == 0) {
            running = false
            if (!isBreak) {
                completedSessions += 1
                isBreak = true
                remainingSec = breakMinutes * 60
            } else {
                isBreak = false
                remainingSec = focusMinutes * 60
            }
        }
    }

    val totalSec = (if (isBreak) breakMinutes else focusMinutes) * 60
    val progress = if (totalSec == 0) 0f else remainingSec.toFloat() / totalSec.toFloat()
    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val activeAccent = if (isBreak) StatusSuccessDark else QimmaPrimary

    val pulseTransition = rememberInfiniteTransition(label = "pomodoro_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (running) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AlQimmaBadge(
            text = if (isBreak) "وقت الراحة ☕" else if (running) "تركيز نشط الآن 🔥" else "جلسة تركيز عميق",
            containerColor = if (isBreak) StatusSuccessDark.copy(0.2f) else QimmaGold.copy(0.2f),
            contentColor = if (isBreak) StatusSuccessDark else QimmaGold,
            icon = Icons.Rounded.Timer,
        )
        Spacer(Modifier.height(26.dp))
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(248.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(pulseScale),
            ) {
                drawCircle(
                    color = activeAccent.copy(alpha = if (running) 0.14f else 0.06f),
                    radius = size.minDimension / 2f,
                )
            }
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(216.dp),
                strokeWidth = 12.dp,
                color = activeAccent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    "جلسات اليوم: $completedSessions",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets) { (fMin, bMin, label) ->
                FilterChip(
                    selected = focusMinutes == fMin,
                    onClick = {
                        focusMinutes = fMin
                        breakMinutes = bMin
                        isBreak = false
                        running = false
                        remainingSec = fMin * 60
                    },
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            AlQimmaGradientButton(
                text = if (running) "إيقاف مؤقت" else "ابدأ التركيز",
                icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                goldAccent = !running,
                onClick = { running = !running },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pomodoro_toggle_button"),
            )
            OutlinedButton(
                onClick = {
                    running = false
                    isBreak = false
                    remainingSec = focusMinutes * 60
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.heightIn(min = 50.dp),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "إعادة تعيين")
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "اقفل الإشعارات وركّز على مادة واحدة فقط حتى ينتهي المؤقت.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmbeddedVideoSheet(rawUrl: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("مشغّل الشرح داخل القمة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            UnifiedShortPlayer(
                rawUrl = rawUrl,
                subject = "عام",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Button(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, rawUrl)
                    }
                    runCatching { context.startActivity(Intent.createChooser(send, "مشاركة رابط الشرح")) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("مشاركة رابط الشرح")
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
