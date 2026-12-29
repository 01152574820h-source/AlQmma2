package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.MistakeEntry
import com.example.data.StudyShort
import com.example.data.StudyTask
import com.example.data.engine.AcademicProfile
import com.example.data.engine.DigitalLibraryAndMediaEngine
import com.example.data.engine.EducationalIdentityEngine
import com.example.data.engine.NetworkStatusKind
import com.example.data.engine.OfflineSyncEngine
import com.example.data.engine.RecommendationEngine
import com.example.data.engine.RecommendationType
import com.example.data.engine.StudentIntelligenceEngine
import com.example.data.engine.VideoQualityPref
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaStatTile
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentRose
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary

@Composable
fun IntelligenceDashboardScreen(
    accountKey: String,
    profile: AcademicProfile,
    lessons: List<Lesson>,
    watchedLessonIds: Set<String>,
    exams: List<Exam>,
    attempts: List<ExamAttempt>,
    libraryItems: List<LibraryItem>,
    shorts: List<StudyShort>,
    mistakes: List<MistakeEntry>,
    tasks: List<StudyTask>,
    onUpdateProfile: (AcademicProfile) -> Unit,
    onOpenLesson: (Lesson) -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenShorts: () -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onOpenAcademicSetup: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val normalizedProfile = remember(profile) { EducationalIdentityEngine.normalizeProfile(profile) }
    val officialSpecs = remember(normalizedProfile) { EducationalIdentityEngine.officialSubjectsFor(normalizedProfile) }
    val totalScore = remember(normalizedProfile) { EducationalIdentityEngine.maxTotalScore(normalizedProfile) }

    val intelligence = remember(normalizedProfile, lessons, watchedLessonIds, attempts, mistakes, tasks) {
        StudentIntelligenceEngine.analyze(
            rawProfile = normalizedProfile,
            lessons = lessons,
            watchedLessonIds = watchedLessonIds,
            attempts = attempts,
            mistakes = mistakes,
            tasks = tasks,
        )
    }

    val recommendations = remember(normalizedProfile, intelligence, lessons, watchedLessonIds, exams, libraryItems, shorts, mistakes) {
        RecommendationEngine.generate(
            rawProfile = normalizedProfile,
            intelligence = intelligence,
            lessons = lessons,
            watchedLessonIds = watchedLessonIds,
            exams = exams,
            libraryItems = libraryItems,
            shorts = shorts,
            mistakes = mistakes,
            limit = 6,
        )
    }

    val networkStatus = remember { OfflineSyncEngine.detectNetworkStatus(context) }
    val pendingSync = remember(accountKey) { OfflineSyncEngine.loadPendingOperations(context, accountKey) }
    val telemetry = remember { DigitalLibraryAndMediaEngine.loadTelemetry(context) }
    val videoHealth = remember(telemetry, networkStatus) {
        DigitalLibraryAndMediaEngine.summarizeVideoHealth(telemetry, networkStatus)
    }

    var preferredQuality by remember(accountKey) {
        mutableStateOf(DigitalLibraryAndMediaEngine.loadPreferredQuality(context, accountKey))
    }
    var dataSaver by remember(accountKey) {
        mutableStateOf(DigitalLibraryAndMediaEngine.isDataSaverEnabled(context, accountKey))
    }
    var playbackSpeed by remember(accountKey) {
        mutableFloatStateOf(DigitalLibraryAndMediaEngine.loadPlaybackSpeed(context, accountKey))
    }
    var showOfflineMatrix by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("intel_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "لوحة التعلم الذكية",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "تحليل مبني على بياناتك الفعلية فقط",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onOpenGlobalSearch,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("بحث ذكي")
                }
            }
        }

        // Academic Identity Card + Official Score
        item {
            AlQimmaCard(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = QimmaPrimary, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = normalizedProfile.identityBadge,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = buildString {
                                    append("العام الدراسي ${normalizedProfile.academicYear}")
                                    if (totalScore > 0) append(" • المجموع الكلي: $totalScore درجة")
                                    else append(" • مرحلة تمهيدية خارج المجموع")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onOpenAcademicSetup,
                            modifier = Modifier.testTag("edit_academic_identity"),
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "تعديل الهوية التعليمية")
                        }
                    }

                    // Official Subjects preview strip
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(officialSpecs) { spec ->
                            val badgeColor = when {
                                spec.isAdvancedLevel -> QimmaGold
                                spec.countsInTotal -> QimmaPrimary
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = badgeColor.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.30f)),
                            ) {
                                Text(
                                    text = buildString {
                                        append(spec.name)
                                        if (spec.isAdvancedLevel) append(" ★")
                                        else if (!spec.countsInTotal) append(" (خارج المجموع)")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Connectivity & Offline Sync Status Banner
        item {
            val isOnline = networkStatus.isOnline
            val accent = if (isOnline) AccentEmerald else QimmaGold
            AlQimmaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showOfflineMatrix = !showOfflineMatrix },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            if (isOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = accent,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = networkStatus.labelAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (pendingSync.isEmpty()) {
                                    "جميع بياناتك المحلية متزامنة ✓ • اضغط لعرض مصفوفة العمل دون إنترنت"
                                } else {
                                    "لديك ${pendingSync.size} تغييرات بانتظار المزامنة عند توفر اتصال مستقر"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            if (showOfflineMatrix) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "تفاصيل الاتصال",
                        )
                    }
                    AnimatedVisibility(visible = showOfflineMatrix) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OfflineSyncEngine.CAPABILITY_MATRIX.forEach { row ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        if (row.worksOffline) Icons.Rounded.CheckCircle else Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = if (row.worksOffline) AccentEmerald else AccentRose,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "${row.featureAr} — ${if (row.worksOffline) "يعمل دون إنترنت" else "يحتاج اتصال"}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = row.detailAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Core KPI Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AlQimmaStatTile(
                    label = "دروس مكتملة",
                    value = "${intelligence.completedLessonsCount}/${intelligence.totalAvailableLessons}",
                    icon = Icons.Rounded.PlayCircle,
                    accent = AccentEmerald,
                    modifier = Modifier.weight(1f),
                )
                AlQimmaStatTile(
                    label = "متوسط الامتحانات",
                    value = intelligence.overallAverageExamPercent?.let { "$it%" } ?: "—",
                    icon = Icons.Rounded.Quiz,
                    accent = QimmaPrimary,
                    modifier = Modifier.weight(1f),
                )
                AlQimmaStatTile(
                    label = "أخطاء للمراجعة",
                    value = "${intelligence.unmasteredMistakesCount}",
                    icon = Icons.Rounded.WarningAmber,
                    accent = if (intelligence.unmasteredMistakesCount > 0) AccentRose else AccentEmerald,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Next Best Step Card
        item {
            AlQimmaCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Psychology, contentDescription = null, tint = QimmaGold)
                        Text(
                            text = "خطوتك التعليمية التالية (${intelligence.nextStep.kind.labelAr})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = QimmaGold,
                        )
                    }
                    Text(
                        text = intelligence.nextStep.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = intelligence.nextStep.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AlQimmaGradientButton(
                        text = "ابدأ الخطوة الآن",
                        onClick = {
                            val targetLesson = intelligence.nextStep.targetLessonId?.let { id ->
                                lessons.firstOrNull { it.id == id }
                            }
                            when {
                                targetLesson != null -> onOpenLesson(targetLesson)
                                intelligence.unmasteredMistakesCount > 0 -> onOpenMistakes()
                                else -> onOpenExams()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("intel_next_step_btn"),
                    )
                }
            }
        }

        // Subject Mastery Breakdown
        item {
            Text(
                text = "تحليل مستواك حسب المواد",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        items(intelligence.subjects, key = { it.subject }) { report ->
            AlQimmaCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(report.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (report.needsReview) {
                                AlQimmaBadge(
                                    text = "تحتاج مراجعة",
                                    containerColor = AccentRose.copy(alpha = 0.16f),
                                    contentColor = AccentRose,
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            report.trendDeltaPercent?.let { delta ->
                                Icon(
                                    if (delta >= 0) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                                    contentDescription = null,
                                    tint = if (delta >= 0) AccentEmerald else AccentRose,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${if (delta >= 0) "+" else ""}$delta%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (delta >= 0) AccentEmerald else AccentRose,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = "${report.masteryScore}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = QimmaPrimary,
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { report.masteryScore / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (report.needsReview) AccentRose else QimmaPrimary,
                    )
                    Text(
                        text = "${report.reasonAr} • الدروس: ${report.completedLessons}/${report.totalLessons}" +
                            (report.averageExamPercent?.let { " • متوسط الامتحانات: $it%" } ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Personalized Recommendations with Opt-Out Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = QimmaGold)
                    Text("التوصيات المخصصة لك", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
                Switch(
                    checked = normalizedProfile.personalRecommendationsEnabled,
                    onCheckedChange = { enabled ->
                        val updated = EducationalIdentityEngine.saveProfile(
                            context,
                            normalizedProfile.copy(personalRecommendationsEnabled = enabled),
                        )
                        onUpdateProfile(updated)
                    },
                    modifier = Modifier.testTag("toggle_personal_recommendations"),
                )
            }
        }
        if (normalizedProfile.personalRecommendationsEnabled) {
            items(recommendations, key = { it.id }) { rec ->
                val tint = when (rec.type) {
                    RecommendationType.ERROR_REVIEW -> AccentRose
                    RecommendationType.NEXT_LESSON -> QimmaPrimary
                    RecommendationType.PRACTICE_EXAM -> QimmaGold
                    RecommendationType.SUPPORT_FILE -> AccentCyan
                    RecommendationType.QUICK_SHORT -> AccentViolet
                }
                AlQimmaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            when (rec.type) {
                                RecommendationType.ERROR_REVIEW -> onOpenMistakes()
                                RecommendationType.NEXT_LESSON -> lessons.firstOrNull { it.id == rec.targetId }?.let(onOpenLesson)
                                RecommendationType.PRACTICE_EXAM -> onOpenExams()
                                RecommendationType.SUPPORT_FILE -> onOpenLibrary()
                                RecommendationType.QUICK_SHORT -> onOpenShorts()
                            }
                        },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            when (rec.type) {
                                RecommendationType.ERROR_REVIEW -> Icons.Rounded.WarningAmber
                                RecommendationType.NEXT_LESSON -> Icons.Rounded.PlayCircle
                                RecommendationType.PRACTICE_EXAM -> Icons.Rounded.Quiz
                                else -> Icons.Rounded.AutoAwesome
                            },
                            contentDescription = null,
                            tint = tint,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(rec.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(rec.reasonAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AlQimmaBadge(
                            text = rec.type.labelAr,
                            containerColor = tint.copy(alpha = 0.16f),
                            contentColor = tint,
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "تم إيقاف التوصيات الشخصية — يمكنك تفعيلها في أي وقت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Video Player Quality, Speed & Telemetry Preferences
        item {
            AlQimmaCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = AccentCyan)
                        Text("إعدادات وأداء مشغل الفيديو", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        text = "${videoHealth.diagnosisAr} • الجودة المقترحة لشبكتك: ${videoHealth.recommendedQuality.labelAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoQualityPref.entries) { q ->
                            FilterChip(
                                selected = preferredQuality == q,
                                onClick = {
                                    preferredQuality = q
                                    DigitalLibraryAndMediaEngine.savePreferredQuality(context, accountKey, q)
                                },
                                label = { Text(q.labelAr, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("توفير استهلاك البيانات تلقائياً", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = dataSaver,
                            onCheckedChange = {
                                dataSaver = it
                                DigitalLibraryAndMediaEngine.saveDataSaverEnabled(context, accountKey, it)
                            },
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { spd ->
                            FilterChip(
                                selected = playbackSpeed == spd,
                                onClick = {
                                    playbackSpeed = spd
                                    DigitalLibraryAndMediaEngine.savePlaybackSpeed(context, accountKey, spd)
                                },
                                label = { Text("${spd}x") },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }
        }

        // Historical Grade Archive (if student was promoted across academic years)
        if (normalizedProfile.archiveHistory.isNotEmpty()) {
            item {
                AlQimmaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = QimmaGold)
                            Text("أرشيف إنجازات الأعوام السابقة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        }
                        normalizedProfile.archiveHistory.forEach { snap ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${snap.academicYear} • ${snap.grade.labelAr} (${snap.system.labelAr}) — ${snap.completedLessons} درس • متوسط ${snap.averageExamPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
