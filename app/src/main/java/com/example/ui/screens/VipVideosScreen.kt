package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.BaccalaureateTrack
import com.example.data.CurriculumFilter
import com.example.data.EducationSystem
import com.example.data.Lesson
import com.example.data.LocalSocialStore
import com.example.data.UserProfile
import com.example.data.WatchAndDownloadStore
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaDrawableImage
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaErrorState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaLoadingBox
import com.example.ui.components.AlQimmaSearchBar
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.YouTubeThumbnailImage
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentRose
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusSuccessDark

private const val CURRENT_BATCH_YEAR = "2027"

fun subjectBannerRes(subject: String): Int = when {
    subject.contains("عرب") -> R.drawable.img_subj_arabic_1798360641396
    subject.contains("إنجليز") || subject.contains("انجليز") -> R.drawable.img_subj_english_1798360642033
    subject.contains("فيزياء") -> R.drawable.img_subj_physics_1798360641662
    subject.contains("رياض") -> R.drawable.img_subj_math_1798360641864
    else -> R.drawable.img_hero_alqimma_1798324064479
}

private fun subjectAccentColor(subject: String): Color = when {
    subject.contains("عرب") -> AccentCoral
    subject.contains("إنجليز") || subject.contains("انجليز") -> AccentViolet
    subject.contains("فيزياء") -> QimmaElectric
    subject.contains("كيمياء") -> AccentEmerald
    subject.contains("أحياء") || subject.contains("احياء") -> AccentCyan
    subject.contains("رياض") -> QimmaGold
    subject.contains("تاريخ") -> AccentCoral
    subject.contains("جغرافيا") -> AccentCyan
    else -> AccentRose
}

private fun subjectIcon(subject: String): ImageVector = when {
    subject.contains("فيزياء") || subject.contains("كيمياء") || subject.contains("أحياء") -> Icons.Rounded.Science
    subject.contains("تاريخ") || subject.contains("فلسفة") -> Icons.Rounded.HistoryEdu
    else -> Icons.AutoMirrored.Rounded.MenuBook
}

private data class SubjectSummary(
    val subject: String,
    val teachersCount: Int,
    val chaptersCount: Int,
    val lessonsCount: Int,
    val lessons: List<Lesson>,
)

private data class TeacherSummary(
    val teacherName: String,
    val subject: String,
    val chaptersCount: Int,
    val lessonsCount: Int,
    val lessons: List<Lesson>,
)

/**
 * Dual-mode Videos Experience:
 * - VIP / Subscribed users (hasProAccess): 4-level structured browser
 *   (Batch Year 2027 -> Subject Art Cards Grid -> Subject Teachers -> Ordered Chapters & Lessons)
 * - Free users: Clean YouTube-style video lessons list + VIP upgrade prompt
 */
private const val VIDEO_PREFS = "alqimma_video_prefs"
private const val KEY_BOOKMARKS = "bookmarked_lessons"
private const val KEY_WATCHED = "watched_lessons"

private fun readStringSet(context: android.content.Context, key: String): Set<String> =
    runCatching {
        context.getSharedPreferences(VIDEO_PREFS, android.content.Context.MODE_PRIVATE)
            .getStringSet(key, emptySet())
            ?.toSet()
            .orEmpty()
    }.getOrDefault(emptySet())

private fun writeStringSet(context: android.content.Context, key: String, values: Set<String>) {
    runCatching {
        context.getSharedPreferences(VIDEO_PREFS, android.content.Context.MODE_PRIVATE)
            .edit()
            .putStringSet(key, values.toSet())
            .apply()
    }
}

@Composable
fun VideosHubContent(
    profile: UserProfile?,
    lessonsState: UiState<List<Lesson>>,
    onSelectLesson: (Lesson) -> Unit,
    onPlayVideoUrl: (String) -> Unit,
    onMarkLessonDone: (Lesson) -> Unit,
    onOpenRedeemCode: () -> Unit,
    forceFreePreview: Boolean = false,
    authorName: String = "طالب القمة",
    authorUsername: String = "student",
    authorVerified: Boolean = false,
    system: EducationSystem = EducationSystem.THANAWEya,
    bacTrack: BaccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
    onOpenPlans: () -> Unit = onOpenRedeemCode,
) {
    val context = LocalContext.current
    val hasPro = (profile?.hasProAccess == true) && !forceFreePreview
    var bookmarkedIds by remember { mutableStateOf(readStringSet(context, KEY_BOOKMARKS)) }
    val accountKey = profile?.userId?.ifBlank { authorUsername } ?: authorUsername
    var watchedIds by remember(accountKey) {
        mutableStateOf(readStringSet(context, KEY_WATCHED) + WatchAndDownloadStore.getWatchedLessonIds(context, accountKey))
    }
    var commentLesson by remember { mutableStateOf<Lesson?>(null) }
    val commentCounts = remember { mutableStateMapOf<String, Int>() }

    val toggleBookmark: (String) -> Unit = { id ->
        val updated = if (id in bookmarkedIds) bookmarkedIds - id else bookmarkedIds + id
        bookmarkedIds = updated
        writeStringSet(context, KEY_BOOKMARKS, updated)
    }
    val markWatched: (Lesson) -> Unit = { lesson ->
        val updated = watchedIds + lesson.id
        watchedIds = updated
        writeStringSet(context, KEY_WATCHED, updated)
        WatchAndDownloadStore.markLessonCompleted(context, lesson.id, accountKey)
        onMarkLessonDone(lesson)
    }

    when (lessonsState) {
        is UiState.Loading -> AlQimmaLoadingBox("جاري تحميل الفيديوهات...")
        is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(lessonsState.message) }
        is UiState.Success -> {
            val allLessons = lessonsState.data
            if (hasPro) {
                VipHierarchicalVideosScreen(
                    profile = profile,
                    lessons = allLessons,
                    bookmarkedIds = bookmarkedIds,
                    watchedIds = watchedIds,
                    commentCounts = commentCounts,
                    system = system,
                    bacTrack = bacTrack,
                    onToggleBookmark = toggleBookmark,
                    onSelectLesson = onSelectLesson,
                    onPlayVideoUrl = onPlayVideoUrl,
                    onMarkLessonDone = markWatched,
                    onOpenComments = { commentLesson = it },
                )
            } else {
                FreeYouTubeVideosScreen(
                    profile = profile,
                    lessons = allLessons,
                    bookmarkedIds = bookmarkedIds,
                    commentCounts = commentCounts,
                    system = system,
                    bacTrack = bacTrack,
                    onToggleBookmark = toggleBookmark,
                    onSelectLesson = onSelectLesson,
                    onPlayVideoUrl = onPlayVideoUrl,
                    onOpenRedeemCode = onOpenPlans,
                    onOpenComments = { commentLesson = it },
                )
            }
        }
    }

    commentLesson?.let { lesson ->
        val tid = "lesson_${lesson.id}"
        CommentsBottomSheet(
            targetId = tid,
            title = lesson.title,
            authorName = authorName,
            authorUsername = authorUsername,
            authorVerified = authorVerified,
            onDismiss = { commentLesson = null },
            onCountChanged = { newCount -> commentCounts[tid] = newCount },
        )
    }
}

@Composable
private fun VipHierarchicalVideosScreen(
    profile: UserProfile?,
    lessons: List<Lesson>,
    bookmarkedIds: Set<String>,
    watchedIds: Set<String>,
    commentCounts: Map<String, Int>,
    system: EducationSystem = EducationSystem.THANAWEya,
    bacTrack: BaccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
    onToggleBookmark: (String) -> Unit,
    onSelectLesson: (Lesson) -> Unit,
    onPlayVideoUrl: (String) -> Unit,
    onMarkLessonDone: (Lesson) -> Unit,
    onOpenComments: (Lesson) -> Unit,
) {
    // 0 = Year Hero (2027), 1 = Subjects Grid, 2 = Subject Teachers, 3 = Teacher Chapters & Lessons
    var level by rememberSaveable { mutableIntStateOf(0) }
    var selectedSubject by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTeacher by rememberSaveable { mutableStateOf<String?>(null) }
    var filterMyGrade by rememberSaveable { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = level > 0) {
        when (level) {
            3 -> {
                selectedTeacher = null
                level = 2
            }
            2 -> {
                selectedSubject = null
                level = 1
            }
            else -> level = 0
        }
    }

    val userGrade = profile?.gradeEnum
    val userTrack = profile?.trackEnum
    val gradeTrackLabel = remember(profile, system, bacTrack) {
        if (profile != null) {
            CurriculumFilter.gradeTrackTitle(system, profile.gradeEnum, profile.trackEnum, bacTrack)
        } else "الثانوية العامة"
    }
    val scopedLessons = remember(lessons, filterMyGrade, userGrade, userTrack, system, bacTrack) {
        if (filterMyGrade && userGrade != null && userTrack != null) {
            val strict = lessons.filter { CurriculumFilter.matchesLesson(it, system, userGrade, userTrack, bacTrack) }
            if (strict.isNotEmpty()) strict else lessons.filter { it.grade == userGrade.name }
        } else lessons
    }

    val subjects = remember(scopedLessons, searchQuery) {
        val q = searchQuery.trim()
        scopedLessons
            .groupBy { it.subject.ifBlank { "مواد أخرى" } }
            .map { (subj, list) ->
                SubjectSummary(
                    subject = subj,
                    teachersCount = list.map { it.teacherName.ifBlank { "معلم القمة" } }.distinct().size,
                    chaptersCount = list.map { it.unitName.ifBlank { "الفصل الأول" } }.distinct().size,
                    lessonsCount = list.size,
                    lessons = list,
                )
            }
            .filter { q.isEmpty() || it.subject.contains(q, true) }
            .sortedByDescending { it.lessonsCount }
    }

    val teachers = remember(scopedLessons, selectedSubject) {
        val subj = selectedSubject ?: return@remember emptyList()
        scopedLessons
            .filter { it.subject == subj }
            .groupBy { it.teacherName.ifBlank { "معلم القمة" } }
            .map { (tName, list) ->
                TeacherSummary(
                    teacherName = tName,
                    subject = subj,
                    chaptersCount = list.map { it.unitName.ifBlank { "الفصل الأول" } }.distinct().size,
                    lessonsCount = list.size,
                    lessons = list.sortedBy { it.orderIndex },
                )
            }
            .sortedByDescending { it.chaptersCount }
    }

    val activeTeacherChapters = remember(scopedLessons, selectedSubject, selectedTeacher) {
        val subj = selectedSubject ?: return@remember emptyList()
        val tName = selectedTeacher ?: return@remember emptyList()
        scopedLessons
            .filter { it.subject == subj && it.teacherName.ifBlank { "معلم القمة" } == tName }
            .groupBy { it.unitName.ifBlank { "الفصل الأول" } }
            .map { (unit, list) -> unit to list.sortedBy { it.orderIndex } }
    }

    AnimatedContent(
        targetState = level,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "vip_videos_level",
    ) { step ->
        when (step) {
            0 -> VipYearHeroStep(
                trackLabel = gradeTrackLabel,
                totalSubjects = scopedLessons.map { it.subject }.distinct().size,
                totalTeachers = scopedLessons.map { it.teacherName.ifBlank { "معلم القمة" } }.distinct().size,
                totalLessons = scopedLessons.size,
                onBrowseSubjects = { level = 1 },
            )

            1 -> VipSubjectsGridStep(
                subjects = subjects,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                filterMyGrade = filterMyGrade,
                gradeTrackLabel = gradeTrackLabel,
                onToggleMyGrade = { filterMyGrade = !filterMyGrade },
                hasGrade = userGrade != null,
                onBackToYear = { level = 0 },
                onSelectSubject = { subj ->
                    selectedSubject = subj
                    level = 2
                },
            )

            2 -> VipTeachersStep(
                subject = selectedSubject.orEmpty(),
                teachers = teachers,
                onBackToSubjects = {
                    selectedSubject = null
                    level = 1
                },
                onSelectTeacher = { tName ->
                    selectedTeacher = tName
                    level = 3
                },
            )

            else -> VipChaptersStep(
                subject = selectedSubject.orEmpty(),
                teacherName = selectedTeacher.orEmpty(),
                chapters = activeTeacherChapters,
                bookmarkedIds = bookmarkedIds,
                watchedIds = watchedIds,
                onToggleBookmark = onToggleBookmark,
                onBackToTeachers = {
                    selectedTeacher = null
                    level = 2
                },
                onSelectLesson = onSelectLesson,
                onPlayVideoUrl = onPlayVideoUrl,
                onMarkLessonDone = onMarkLessonDone,
                commentCounts = commentCounts,
                onOpenComments = onOpenComments,
            )
        }
    }
}

@Composable
private fun VipYearHeroStep(
    trackLabel: String,
    totalSubjects: Int,
    totalTeachers: Int,
    totalLessons: Int,
    onBrowseSubjects: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AlQimmaBadge(
                    text = "محتوى دفعتك • VIP",
                    containerColor = QimmaPrimary.copy(alpha = 0.16f),
                    contentColor = accentTextColor(),
                    icon = Icons.Rounded.Layers,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "السنة المتاحة لمسار $trackLabel",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "اختار السنة وابدأ تصفح موادك، مدرسينك، وفصولك المرتبة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        item {
            Surface(
                onClick = onBrowseSubjects,
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.2.dp, accentTextColor().copy(alpha = 0.4f)),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vip_year_2027_card"),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.White)
                            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
                    ) {
                        AlQimmaDrawableImage(
                            resId = R.drawable.img_year_2027_1798360640586,
                            contentDescription = "دفعة $CURRENT_BATCH_YEAR",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = QimmaGold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(14.dp))
                                Text("VIP مفعّل", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NavyDeep)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(QimmaPrimary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = accentTextColor(),
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = CURRENT_BATCH_YEAR,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = "$totalSubjects مادة • $totalTeachers مدرس • $totalLessons محاضرة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            AlQimmaBadge(
                                text = "محدّث الآن",
                                containerColor = StatusSuccessDark.copy(alpha = 0.15f),
                                contentColor = StatusSuccessDark,
                                icon = Icons.Rounded.Schedule,
                            )
                        }

                        AlQimmaGradientButton(
                            text = "تصفح المواد",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = onBrowseSubjects,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vip_browse_subjects_button"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VipSubjectsGridStep(
    subjects: List<SubjectSummary>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    filterMyGrade: Boolean,
    gradeTrackLabel: String,
    onToggleMyGrade: () -> Unit,
    hasGrade: Boolean,
    onBackToYear: () -> Unit,
    onSelectSubject: (String) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 840.dp) 3 else 2

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "المواد الدراسية • $CURRENT_BATCH_YEAR",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "اختر المادة لعرض مدرسين القمة والفصول المرتبة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        onClick = onBackToYear,
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", modifier = Modifier.size(18.dp))
                            Text("الدفعة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                AlQimmaSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchChange,
                    placeholder = "ابحث باسم المادة...",
                )
            }

            if (hasGrade) {
                item {
                    FilterChip(
                        selected = filterMyGrade,
                        onClick = onToggleMyGrade,
                        label = { Text(if (filterMyGrade) "$gradeTrackLabel ✓" else "عرض كل الصفوف") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            if (subjects.isEmpty()) {
                item {
                    AlQimmaEmptyState(
                        title = "لا توجد مواد متاحة حالياً",
                        message = "سيتم إضافة المواد والمدرسين قريباً من لوحة المالك.",
                        icon = Icons.Rounded.School,
                    )
                }
            } else {
                items(subjects.chunked(cols)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { summary ->
                            VipSubjectCard(
                                summary = summary,
                                onClick = { onSelectSubject(summary.subject) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VipSubjectCard(
    summary: SubjectSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = subjectAccentColor(summary.subject)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
            ) {
                AlQimmaDrawableImage(
                    resId = subjectBannerRes(summary.subject),
                    contentDescription = summary.subject,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.1f),
                                    NavyDeep.copy(alpha = 0.78f),
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = accent.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = CURRENT_BATCH_YEAR,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyDeep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = summary.subject,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                )
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${summary.teachersCount} مدرس • ${summary.chaptersCount} فصل",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    onClick = onClick,
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "عرض المدرسين",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VipTeachersStep(
    subject: String,
    teachers: List<TeacherSummary>,
    onBackToSubjects: () -> Unit,
    onSelectTeacher: (String) -> Unit,
) {
    val accent = subjectAccentColor(subject)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 680.dp) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlQimmaBadge(
                            text = "السنة $CURRENT_BATCH_YEAR",
                            containerColor = QimmaPrimary.copy(alpha = 0.18f),
                            contentColor = accentTextColor(),
                            icon = Icons.Rounded.Groups,
                        )
                        AlQimmaBadge(
                            text = subject,
                            containerColor = accent.copy(alpha = 0.18f),
                            contentColor = accent,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "مدرسين المادة",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "اختار المدرس وشوف الفصول والمحاضرات مرتبة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Surface(
                    onClick = onBackToSubjects,
                    shape = RoundedCornerShape(16.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للمواد", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("رجوع للمواد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (teachers.isEmpty()) {
                item {
                    AlQimmaEmptyState(
                        title = "لا يوجد مدرسون لهذه المادة بعد",
                        message = "يمكن لإدارة القمة إضافة محاضرات جديدة لهذه المادة من لوحة المالك.",
                        icon = Icons.Rounded.Person,
                    )
                }
            } else {
                items(teachers.chunked(cols)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { teacher ->
                            VipTeacherCard(
                                teacher = teacher,
                                accent = accent,
                                onClick = { onSelectTeacher(teacher.teacherName) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VipTeacherCard(
    teacher: TeacherSummary,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(accent.copy(alpha = 0.85f), QimmaPrimaryDeep)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = teacher.teacherName
                            .replace("أ.", "")
                            .replace("د.", "")
                            .replace("م.", "")
                            .replace("Ms.", "")
                            .trim()
                            .take(1)
                            .ifBlank { "م" },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مدرس المادة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = teacher.teacherName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${teacher.subject} • $CURRENT_BATCH_YEAR",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(subjectIcon(teacher.subject), contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Text("الفصول المتاحة", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${teacher.chaptersCount}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                        )
                    }
                }
            }

            Surface(
                onClick = onClick,
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "اكتشف الفصول",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun VipChaptersStep(
    subject: String,
    teacherName: String,
    chapters: List<Pair<String, List<Lesson>>>,
    bookmarkedIds: Set<String>,
    watchedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onBackToTeachers: () -> Unit,
    onSelectLesson: (Lesson) -> Unit,
    onPlayVideoUrl: (String) -> Unit,
    onMarkLessonDone: (Lesson) -> Unit,
    commentCounts: Map<String, Int>,
    onOpenComments: (Lesson) -> Unit,
) {
    val context = LocalContext.current
    val accent = subjectAccentColor(subject)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(accent, QimmaPrimaryDeep))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(teacherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "$subject • ${chapters.size} فصل • $CURRENT_BATCH_YEAR",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        onClick = onBackToTeachers,
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", modifier = Modifier.size(16.dp))
                            Text("المدرسين", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(chapters, key = { it.first }) { (chapterTitle, chapterLessons) ->
            var expanded by remember(chapterTitle) { mutableStateOf(true) }
            val watchedCount = chapterLessons.count { it.id in watchedIds }
            val chapterProgress = if (chapterLessons.isEmpty()) 0f else watchedCount.toFloat() / chapterLessons.size.toFloat()
            AlQimmaCard(borderColor = accent.copy(alpha = 0.35f)) {
                Surface(
                    onClick = { expanded = !expanded },
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Layers, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(chapterTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    "${chapterLessons.size} محاضرة • تم إنجاز $watchedCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "طي الفصل" else "فتح الفصل",
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { chapterProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(100.dp)),
                    color = if (watchedCount == chapterLessons.size && chapterLessons.isNotEmpty()) StatusSuccessDark else accent,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )

                if (expanded) {
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        chapterLessons.forEachIndexed { idx, lesson ->
                            Surface(
                                onClick = { onSelectLesson(lesson) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(QimmaPrimary.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                "${idx + 1}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = accentTextColor(),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = lesson.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${lesson.durationMinutes} دقيقة • ${lesson.gradeEnum.labelAr}" +
                                                    if (lesson.id in watchedIds) " • ✓ تمت المشاهدة" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (lesson.id in watchedIds) StatusSuccessDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        val isSaved = lesson.id in bookmarkedIds
                                        IconButton(onClick = { onToggleBookmark(lesson.id) }) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = if (isSaved) "إزالة من المحفوظات" else "حفظ الدرس",
                                                tint = if (isSaved) QimmaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (lesson.videoUrl.isNotBlank()) {
                                            Surface(
                                                onClick = { onPlayVideoUrl(lesson.videoUrl) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = QimmaPrimary,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp),
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("تشغيل", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        if (lesson.pdfUrl.isNotBlank()) {
                                            Surface(
                                                onClick = {
                                                    runCatching {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lesson.pdfUrl)))
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = AccentCoral.copy(alpha = 0.16f),
                                                modifier = Modifier.heightIn(min = 48.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = "مذكرة PDF", tint = AccentCoral, modifier = Modifier.size(18.dp))
                                                    Text("PDF", color = AccentCoral, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        val targetId = "lesson_${lesson.id}"
                                        val cCount = commentCounts[targetId] ?: remember(targetId) { LocalSocialStore.commentCount(context, targetId) }
                                        Surface(
                                            onClick = { onOpenComments(lesson) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "التعليقات", tint = accentTextColor(), modifier = Modifier.size(18.dp))
                                                Text("$cCount", color = accentTextColor(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Surface(
                                            onClick = { onMarkLessonDone(lesson) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = StatusSuccessDark.copy(alpha = 0.15f),
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = "إتمام", tint = StatusSuccessDark, modifier = Modifier.size(18.dp))
                                                Text("+25", color = StatusSuccessDark, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
    }
}

/**
 * Standard YouTube-style Videos screen for FREE (non-subscribed) users,
 * with a clean VIP upgrade banner explaining the organized Teachers & Chapters experience.
 */
@Composable
private fun FreeYouTubeVideosScreen(
    profile: UserProfile?,
    lessons: List<Lesson>,
    bookmarkedIds: Set<String>,
    commentCounts: Map<String, Int>,
    system: EducationSystem = EducationSystem.THANAWEya,
    bacTrack: BaccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
    onToggleBookmark: (String) -> Unit,
    onSelectLesson: (Lesson) -> Unit,
    onPlayVideoUrl: (String) -> Unit,
    onOpenRedeemCode: () -> Unit,
    onOpenComments: (Lesson) -> Unit,
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("الكل") }
    var onlySaved by remember { mutableStateOf(false) }
    var filterMyGrade by rememberSaveable { mutableStateOf(true) }
    val userGrade = profile?.gradeEnum
    val userTrack = profile?.trackEnum
    val gradeTrackLabel = remember(profile, system, bacTrack) {
        if (profile != null) {
            CurriculumFilter.gradeTrackTitle(system, profile.gradeEnum, profile.trackEnum, bacTrack)
        } else "صفي فقط"
    }
    val gradeScoped = remember(lessons, filterMyGrade, userGrade, userTrack, system, bacTrack) {
        if (filterMyGrade && userGrade != null && userTrack != null) {
            val strict = lessons.filter { CurriculumFilter.matchesLesson(it, system, userGrade, userTrack, bacTrack) }
            if (strict.isNotEmpty()) strict else lessons.filter { it.grade == userGrade.name }
        } else lessons
    }
    val subjects = remember(gradeScoped) {
        listOf("الكل") + gradeScoped.map { it.subject }.distinct().sorted()
    }
    val q = searchQuery.trim()
    val filtered = remember(gradeScoped, selectedSubject, onlySaved, bookmarkedIds, q) {
        gradeScoped.filter {
            (!onlySaved || it.id in bookmarkedIds) &&
                (selectedSubject == "الكل" || it.subject == selectedSubject) &&
                (q.isEmpty() || it.title.contains(q, true) || it.subject.contains(q, true) || it.teacherName.contains(q, true))
        }.sortedBy { if (it.accessEnum == AccessLevel.FREE) 0 else 1 }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // VIP Upgrade Teaser Banner
        item {
            Surface(
                onClick = onOpenRedeemCode,
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, QimmaGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.horizontalGradient(listOf(NavyDeep, QimmaPrimaryDeep)))
                    .testTag("vip_upgrade_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(QimmaGold.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = QimmaGold,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "فعّل واجهة المشتركين VIP ($CURRENT_BATCH_YEAR)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(
                            text = "تصفح المواد، مدرسينك المفضلين، والفصول المرتبة بدون تشتيت!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    AlQimmaBadge(
                        text = "الخطط",
                        containerColor = QimmaGold,
                        contentColor = NavyDeep,
                    )
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = AccentRose, modifier = Modifier.size(22.dp))
                Column {
                    Text(
                        text = "فيديوهات يوتيوب مجانية",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "اختر أي شرح مجاني لمشاهدته مباشرة — باقي المحاضرات المرتبة للمشتركين",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            AlQimmaSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "ابحث عن فيديو أو مدرس...",
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (userGrade != null) {
                    item {
                        FilterChip(
                            selected = filterMyGrade,
                            onClick = {
                                filterMyGrade = !filterMyGrade
                                selectedSubject = "الكل"
                            },
                            label = { Text(if (filterMyGrade) "$gradeTrackLabel ✓" else "كل الصفوف") },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                item {
                    FilterChip(
                        selected = onlySaved,
                        onClick = { onlySaved = !onlySaved },
                        label = { Text("المحفوظة (${bookmarkedIds.size})") },
                        leadingIcon = {
                            Icon(
                                if (onlySaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                items(subjects) { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { selectedSubject = subj },
                        label = { Text(subj, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                AlQimmaEmptyState(
                    title = "لا توجد فيديوهات مطابقة",
                    message = "جرّب تغيير البحث أو اختيار مادة أخرى.",
                    icon = Icons.Rounded.PlayCircle,
                )
            }
        } else {
            items(filtered, key = { it.id }) { lesson ->
                val locked = lesson.accessEnum == AccessLevel.PRO
                Surface(
                    onClick = {
                        if (locked) onOpenRedeemCode()
                        else onSelectLesson(lesson)
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (locked) QimmaGold.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        // YouTube-style thumbnail banner (live YouTube thumbnail + subject fallback)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                        ) {
                            YouTubeThumbnailImage(
                                videoUrl = lesson.videoUrl,
                                subject = lesson.subject,
                                contentDescription = lesson.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = if (locked) 0.58f else 0.35f)),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(if (locked) QimmaGold.copy(0.92f) else AccentRose.copy(0.92f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                                    contentDescription = if (locked) "للمشتركين" else "تشغيل الفيديو",
                                    tint = if (locked) NavyDeep else Color.White,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp),
                            ) {
                                Text(
                                    text = "${lesson.durationMinutes} د",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = if (locked) QimmaGold else StatusSuccessDark,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                            ) {
                                Text(
                                    text = if (locked) "VIP" else "YouTube مجاني",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (locked) NavyDeep else Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(QimmaPrimary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accentTextColor(), modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${lesson.subject} • ${lesson.teacherName} • ${lesson.gradeEnum.labelAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            val targetId = "lesson_${lesson.id}"
                            val cCount = commentCounts[targetId] ?: remember(targetId) { LocalSocialStore.commentCount(context, targetId) }
                            Surface(
                                onClick = { onOpenComments(lesson) },
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "التعليقات", tint = accentTextColor(), modifier = Modifier.size(16.dp))
                                    Text("$cCount", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accentTextColor())
                                }
                            }
                            val isSaved = lesson.id in bookmarkedIds
                            IconButton(onClick = { onToggleBookmark(lesson.id) }) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isSaved) "إزالة من المحفوظات" else "حفظ الفيديو",
                                    tint = if (isSaved) QimmaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
