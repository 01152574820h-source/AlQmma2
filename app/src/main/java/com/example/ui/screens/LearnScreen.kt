package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.BaccalaureateTrack
import com.example.data.CurriculumFilter
import com.example.data.EducationSystem
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.Grade
import com.example.data.Lesson
import com.example.data.MistakeEntry
import com.example.data.SmartLearningStores
import com.example.data.Track
import com.example.data.UserProfile
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaDrawableImage
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaErrorState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaLoadingBox
import com.example.ui.components.AlQimmaPerformanceRing
import com.example.ui.components.AlQimmaQuestionJumpStrip
import com.example.ui.components.AlQimmaSearchBar
import com.example.ui.components.AlQimmaStatTile
import com.example.ui.components.InAppVideoPlayerScreen
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    profile: UserProfile?,
    lessonsState: UiState<List<Lesson>>,
    examsState: UiState<List<Exam>>,
    attemptsState: UiState<List<ExamAttempt>>,
    activeExam: Exam?,
    activeLesson: Lesson?,
    onSelectExam: (Exam?) -> Unit,
    onSelectLesson: (Lesson?) -> Unit,
    onMarkLessonDone: (Lesson) -> Unit,
    onSubmitExam: (Exam, Int, Int, (ExamAttempt?) -> Unit) -> Unit,
    onOpenRedeemCode: () -> Unit,
    forceFreePreview: Boolean = false,
    authorName: String = "طالب القمة",
    authorUsername: String = "student",
    authorVerified: Boolean = false,
    system: EducationSystem = EducationSystem.THANAWEya,
    bacTrack: BaccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
    onOpenPlans: () -> Unit = onOpenRedeemCode,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSubject by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var filterMyGrade by remember { mutableStateOf(true) }
    var embeddedVideoUrl by remember { mutableStateOf<String?>(null) }
    val hasPro = (profile?.hasProAccess == true) && !forceFreePreview
    val userGrade = profile?.gradeEnum
    val userTrack = profile?.trackEnum
    val gradeTrackLabel = remember(profile, system, bacTrack) {
        if (profile != null) {
            CurriculumFilter.gradeTrackTitle(system, profile.gradeEnum, profile.trackEnum, bacTrack)
        } else "صفي فقط"
    }

    val lessons = (lessonsState as? UiState.Success)?.data.orEmpty()
    val accountKey = profile?.userId?.ifBlank { authorUsername } ?: authorUsername

    if (activeExam != null) {
        ExamRunnerScreen(
            exam = activeExam,
            accountKey = accountKey,
            onBack = { onSelectExam(null) },
            onSubmit = { score, total, cb -> onSubmitExam(activeExam, score, total, cb) },
        )
        return
    }

    if (activeLesson != null) {
        val queueLessons = remember(lessons, activeLesson.subject, activeLesson.grade) {
            val sameSubject = lessons.filter { it.subject == activeLesson.subject && it.grade == activeLesson.grade }
            if (sameSubject.size > 1) sameSubject else lessons.filter { it.grade == activeLesson.grade }
        }
        InAppVideoPlayerScreen(
            lesson = activeLesson,
            queueLessons = queueLessons,
            accountKey = accountKey,
            authorName = authorName,
            authorUsername = authorUsername,
            authorVerified = authorVerified,
            hasPro = hasPro,
            onOpenPlans = onOpenPlans,
            onSelectNextLesson = { onSelectLesson(it) },
            onMarkLessonDone = onMarkLessonDone,
            onBack = { onSelectLesson(null) },
        )
        return
    }

    val exams = (examsState as? UiState.Success)?.data.orEmpty()
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val subjects = remember(exams, filterMyGrade, userGrade, userTrack, system, bacTrack) {
        val baseExams = if (filterMyGrade && userGrade != null && userTrack != null) {
            val strict = exams.filter { CurriculumFilter.matchesExam(it, system, userGrade, userTrack, bacTrack) }
            if (strict.isNotEmpty()) strict else exams.filter { it.grade == userGrade.name }
        } else exams
        listOf("الكل") + baseExams.map { it.subject }.distinct().sorted()
    }
    val q = searchQuery.trim()

    Column(modifier = Modifier.fillMaxSize()) {
        androidx.compose.material3.PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 12.dp,
        ) {
            listOf("الفيديوهات", "الأكثر رواجاً", "الامتحانات", "نتائجي").forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        if (selectedTab == 2) {
            Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                AlQimmaSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "ابحث عن امتحان أو مادة...",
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
                            label = { Text(if (filterMyGrade) "$gradeTrackLabel ✓" else "كل الصفوف") },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                items(subjects) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                VideosHubContent(
                    profile = profile,
                    lessonsState = lessonsState,
                    onSelectLesson = { onSelectLesson(it) },
                    onPlayVideoUrl = { embeddedVideoUrl = it },
                    onMarkLessonDone = onMarkLessonDone,
                    onOpenRedeemCode = onOpenRedeemCode,
                    forceFreePreview = forceFreePreview,
                    authorName = authorName,
                    authorUsername = authorUsername,
                    authorVerified = authorVerified,
                    system = system,
                    bacTrack = bacTrack,
                    onOpenPlans = onOpenPlans,
                )
            }

            1 -> LiveYouTubeFeedScreen(
                system = system,
                grade = userGrade ?: Grade.THIRD,
                track = userTrack ?: Track.SCIENCE,
                bacTrack = bacTrack,
                onPlayLessonInApp = { onSelectLesson(it) },
                onOpenCuratedLessons = { selectedTab = 0 },
            )

            2 -> {
                when (examsState) {
                    is UiState.Loading -> AlQimmaLoadingBox("جاري تحميل الامتحانات...")
                    is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(examsState.message) }
                    is UiState.Success -> {
                        val gradeScoped = if (filterMyGrade && userGrade != null && userTrack != null) {
                            val strict = exams.filter { CurriculumFilter.matchesExam(it, system, userGrade, userTrack, bacTrack) }
                            if (strict.isNotEmpty()) strict else exams.filter { it.grade == userGrade.name }
                        } else exams
                        val filtered = gradeScoped.filter {
                            (selectedSubject == "الكل" || it.subject == selectedSubject) &&
                                (q.isEmpty() || it.title.contains(q, true) || it.subject.contains(q, true))
                        }
                        if (filtered.isEmpty()) {
                            Box(Modifier.padding(16.dp)) {
                                AlQimmaEmptyState(
                                    title = "لا توجد امتحانات متاحة لصفك",
                                    message = "ستظهر هنا اختبارات كل مادة فور نشرها أو اضغط «كل الصفوف» للتصفح.",
                                    icon = Icons.Rounded.Quiz,
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                // Featured Royal Navy & Golden Trophy Exam Hero Banner
                                val featuredExam = filtered.first()
                                val featuredLocked = featuredExam.accessEnum == AccessLevel.PRO && !hasPro
                                item {
                                    Surface(
                                        onClick = { if (featuredLocked) onOpenRedeemCode() else onSelectExam(featuredExam) },
                                        shape = RoundedCornerShape(24.dp),
                                        color = NavyDeep,
                                        border = BorderStroke(1.2.dp, QimmaElectric.copy(alpha = 0.5f)),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(174.dp),
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            AlQimmaDrawableImage(
                                                resId = R.drawable.img_exam_trophy_hero_1798535362228,
                                                contentDescription = featuredExam.title,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                            colorStops = arrayOf(
                                                                0.0f to NavyDeep.copy(alpha = 0.94f),
                                                                0.56f to NavyDeep.copy(alpha = 0.72f),
                                                                1.0f to Color.Transparent,
                                                            )
                                                        )
                                                    ),
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.CenterStart)
                                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                                                    .fillMaxWidth(0.68f),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = featuredExam.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = "${featuredExam.questionCount} سؤال • ${featuredExam.durationMinutes} دقيقة",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White.copy(alpha = 0.85f),
                                                )
                                                AlQimmaGradientButton(
                                                    text = if (featuredLocked) "افتح الاختبار" else "ابدأ الاختبار",
                                                    icon = if (featuredLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                                                    goldAccent = false,
                                                    onClick = { if (featuredLocked) onOpenRedeemCode() else onSelectExam(featuredExam) },
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                // Performance Ring Statistics Card (from real attempts!)
                                val avgPerf = if (attempts.isNotEmpty()) attempts.map { it.percent }.average().toInt() else 0
                                val perfStatus = when {
                                    attempts.isEmpty() -> "ابدأ أول اختبار"
                                    avgPerf >= 85 -> "ممتاز"
                                    avgPerf >= 70 -> "جيد جداً"
                                    avgPerf >= 55 -> "جيد"
                                    else -> "يحتاج مراجعة"
                                }
                                item {
                                    AlQimmaCard(borderColor = QimmaPrimary.copy(alpha = 0.28f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "إحصائياتي",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                                Text(
                                                    text = "معدل الأداء",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = perfStatus,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (attempts.isEmpty()) QimmaPrimary else if (avgPerf >= 70) StatusSuccess else QimmaGold,
                                                )
                                            }
                                            AlQimmaPerformanceRing(
                                                percent = avgPerf,
                                                activeColor = if (avgPerf >= 70 || attempts.isEmpty()) StatusSuccessDark else QimmaGold,
                                            )
                                        }
                                    }
                                }

                                items(filtered, key = { it.id }) { exam ->
                                    val locked = exam.accessEnum == AccessLevel.PRO && !hasPro
                                    AlQimmaCard(
                                        onClick = { if (locked) onOpenRedeemCode() else onSelectExam(exam) },
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                AlQimmaBadge(text = exam.subject)
                                                AlQimmaBadge(text = exam.gradeEnum.labelAr)
                                            }
                                            AlQimmaBadge(
                                                text = if (locked) "مدفوع" else "مجاني",
                                                containerColor = if (locked) AccentCoral else StatusSuccess,
                                                contentColor = Color.White,
                                                icon = if (locked) Icons.Rounded.Lock else Icons.Rounded.WorkspacePremium,
                                            )
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "${exam.questionCount} سؤال • ${exam.durationMinutes} دقيقة • درجة النجاح ${exam.passPercent}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        AlQimmaGradientButton(
                                            text = if (locked) "افتح بكود اشتراك" else "ابدأ الامتحان الآن",
                                            icon = if (locked) Icons.Rounded.WorkspacePremium else Icons.Rounded.PlayArrow,
                                            goldAccent = locked,
                                            onClick = { if (locked) onOpenRedeemCode() else onSelectExam(exam) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                when (attemptsState) {
                    is UiState.Loading -> AlQimmaLoadingBox("جاري تحميل نتائجك...")
                    is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(attemptsState.message) }
                    is UiState.Success -> {
                        if (attempts.isEmpty()) {
                            Box(Modifier.padding(16.dp)) {
                                AlQimmaEmptyState(
                                    title = "لسه ما حلتش أي امتحان",
                                    message = "ابدأ أول اختبار من تبويب «الامتحانات» وهنا هتشوف درجاتك وتطورك.",
                                    icon = Icons.Rounded.Quiz,
                                    actionLabel = "استعراض الامتحانات",
                                    onAction = { selectedTab = 2 },
                                )
                            }
                        } else {
                            val avgPercent = attempts.map { it.percent }.average().toInt()
                            val passedCount = attempts.count { it.passed }
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        AlQimmaStatTile(
                                            label = "المتوسط",
                                            value = "$avgPercent%",
                                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                            accent = if (avgPercent >= 60) StatusSuccessDark else QimmaGold,
                                            modifier = Modifier.weight(1f),
                                        )
                                        AlQimmaStatTile(
                                            label = "ناجح",
                                            value = "$passedCount/${attempts.size}",
                                            icon = Icons.Rounded.EmojiEvents,
                                            accent = QimmaElectric,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                items(attempts, key = { it.id }) { att ->
                                    val accent = if (att.passed) StatusSuccessDark else StatusDangerDark
                                    AlQimmaCard(borderColor = accent.copy(0.35f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                AlQimmaBadge(text = att.subject)
                                                Spacer(Modifier.height(6.dp))
                                                Text(att.examTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "الدرجة: ${att.score} من ${att.totalQuestions}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .clip(CircleShape)
                                                    .background(accent.copy(0.16f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "${att.percent}%",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accent,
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
    }

    embeddedVideoUrl?.let { url ->
        EmbeddedVideoSheet(
            rawUrl = url,
            onDismiss = { embeddedVideoUrl = null },
        )
    }
}

@Composable
private fun ExamRunnerScreen(
    exam: Exam,
    accountKey: String,
    onBack: () -> Unit,
    onSubmit: (Int, Int, (ExamAttempt?) -> Unit) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = androidx.compose.ui.platform.LocalContext.current
    val questions = exam.questions
    val selectedAnswers = remember(exam.id) { mutableStateMapOf<Int, Int>() }
    var submitted by remember(exam.id) { mutableStateOf(false) }
    var resultScore by remember(exam.id) { mutableIntStateOf(0) }
    val totalDurationSec = (exam.durationMinutes.toInt() * 60).coerceAtLeast(60)
    var remainingSec by remember(exam.id) { mutableIntStateOf(totalDurationSec) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun submitNow() {
        if (submitted) return
        val score = questions.indices.count { i ->
            selectedAnswers[i] == questions[i].correctIndex.toInt()
        }
        val wrongEntries = questions.mapIndexedNotNull { idx, q ->
            val chosen = selectedAnswers[idx] ?: -1
            if (chosen != q.correctIndex.toInt()) {
                MistakeEntry(
                    subject = exam.subject,
                    examTitle = exam.title,
                    questionText = q.text,
                    options = q.options,
                    correctIndex = q.correctIndex.toInt(),
                    chosenIndex = chosen,
                    explanation = q.explanation,
                )
            } else null
        }
        if (wrongEntries.isNotEmpty()) {
            SmartLearningStores.recordMistakes(context, accountKey, wrongEntries)
        }
        resultScore = score
        submitted = true
        onSubmit(score, questions.size) {}
        scope.launch { listState.animateScrollToItem(0) }
    }

    LaunchedEffect(exam.id, submitted) {
        while (!submitted && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
        }
        if (!submitted && remainingSec <= 0) {
            submitNow()
        }
    }

    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val timerColor = when {
        remainingSec <= 60 -> StatusDangerDark
        remainingSec <= 180 -> QimmaGold
        else -> accentTextColor()
    }
    val correctSet = remember(submitted, selectedAnswers.size) {
        if (!submitted) emptySet()
        else questions.indices.filter { selectedAnswers[it] == questions[it].correctIndex.toInt() }.toSet()
    }
    val wrongSet = remember(submitted, selectedAnswers.size) {
        if (!submitted) emptySet()
        else questions.indices.filter { selectedAnswers[it] != null && selectedAnswers[it] != questions[it].correctIndex.toInt() }.toSet()
    }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(exam.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${selectedAnswers.size} من ${questions.size} تمت الإجابة عنها",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = timerColor.copy(0.18f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = "الوقت المتبقي", tint = timerColor, modifier = Modifier.size(16.dp))
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.labelLarge,
                            color = timerColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
        LinearProgressIndicator(
            progress = {
                if (questions.isEmpty()) 0f else selectedAnswers.size.toFloat() / questions.size.toFloat()
            },
            modifier = Modifier.fillMaxWidth(),
            color = QimmaPrimary,
        )

        AlQimmaQuestionJumpStrip(
            totalCount = questions.size,
            answeredIndices = selectedAnswers.keys.toSet(),
            correctIndices = correctSet,
            wrongIndices = wrongSet,
            submitted = submitted,
            onJumpToQuestion = { qIdx ->
                scope.launch {
                    val target = if (submitted) qIdx + 1 else qIdx
                    listState.animateScrollToItem(target)
                }
            },
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (submitted) {
                item {
                    val percent = if (questions.isEmpty()) 0 else (resultScore * 100) / questions.size
                    val passed = percent >= exam.passPercent
                    AlQimmaCard(
                        borderColor = (if (passed) StatusSuccessDark else StatusDangerDark).copy(0.6f),
                    ) {
                        Text(
                            text = if (passed) "ممتاز! لقد اجتزت الامتحان" else "حاول مرة أخرى للوصول لدرجة النجاح",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (passed) StatusSuccessDark else StatusDangerDark,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "نتيجتك: $resultScore من ${questions.size} ($percent%)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }

            items(questions.indices.toList()) { qIdx ->
                val q = questions[qIdx]
                val chosen = selectedAnswers[qIdx]
                AlQimmaCard {
                    Text(
                        text = "سؤال ${qIdx + 1}: ${q.text}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    q.options.forEachIndexed { oIdx, option ->
                        val isChosen = chosen == oIdx
                        val isCorrect = oIdx == q.correctIndex.toInt()
                        val borderCol = when {
                            submitted && isCorrect -> StatusSuccessDark
                            submitted && isChosen && !isCorrect -> StatusDangerDark
                            isChosen -> QimmaPrimary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        val bgCol = when {
                            submitted && isCorrect -> StatusSuccessDark.copy(0.14f)
                            submitted && isChosen && !isCorrect -> StatusDangerDark.copy(0.14f)
                            isChosen -> QimmaPrimary.copy(0.16f)
                            else -> Color.Transparent
                        }
                        Surface(
                            onClick = { if (!submitted) selectedAnswers[qIdx] = oIdx },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, borderCol),
                            color = bgCol,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .heightIn(min = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    if (submitted && q.explanation.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = QimmaPrimary.copy(0.1f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "التفسير: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
            Box(modifier = Modifier.padding(16.dp)) {
                if (!submitted) {
                    AlQimmaGradientButton(
                        text = "تسليم الامتحان وعرض التصحيح",
                        onClick = { submitNow() },
                        enabled = selectedAnswers.isNotEmpty() && questions.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_exam_button"),
                    )
                } else {
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                    ) {
                        Text("العودة إلى قائمة الامتحانات")
                    }
                }
            }
        }
    }
}
