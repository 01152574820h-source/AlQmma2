package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.AuditLogEntry
import com.example.data.Competition
import com.example.data.CompetitionStatus
import com.example.data.EGYPTIAN_SUBJECTS
import com.example.data.ExamQuestion
import com.example.data.Grade
import com.example.data.GradeScope
import com.example.data.LibraryItem
import com.example.data.MediaUrlHelper
import com.example.data.QuestionStatus
import com.example.data.ReelSourceType
import com.example.data.ShortReportDoc
import com.example.data.StudyShort
import com.example.data.SupportTicket
import com.example.data.TeacherQuestion
import com.example.data.TicketStatus
import com.example.data.Track
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark
import com.example.ui.theme.StatusWarningDark

@Composable
fun MultiQuestionExamDialog(
    dialogTitle: String,
    initialTitle: String = "",
    initialSubject: String = EGYPTIAN_SUBJECTS.first(),
    initialDuration: Int = 15,
    initialGrade: Grade = Grade.THIRD,
    initialTrack: Track = Track.SCIENCE,
    initialAccess: AccessLevel = AccessLevel.FREE,
    initialQuestions: List<ExamQuestion> = emptyList(),
    showPrizeField: Boolean = false,
    showTargetingFields: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (title: String, subject: String, durationMins: Int, prizeBadge: String, questions: List<ExamQuestion>) -> Unit,
    onSaveWithTargeting: ((title: String, subject: String, durationMins: Int, prizeBadge: String, grade: Grade, track: Track, access: AccessLevel, questions: List<ExamQuestion>) -> Unit)? = null,
) {
    var title by remember { mutableStateOf(initialTitle) }
    var subject by remember { mutableStateOf(initialSubject) }
    var mins by remember { mutableStateOf(initialDuration.toString()) }
    var grade by remember { mutableStateOf(initialGrade) }
    var track by remember { mutableStateOf(initialTrack) }
    var access by remember { mutableStateOf(initialAccess) }
    var prize by remember { mutableStateOf("وسام التفوق 🏆 +200 XP") }
    val questions = remember {
        mutableStateListOf<ExamQuestion>().apply { addAll(initialQuestions) }
    }

    var qText by remember { mutableStateOf("") }
    var opt0 by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$dialogTitle (${questions.size} سؤال)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EGYPTIAN_SUBJECTS.take(8)) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                }
                if (showTargetingFields) {
                    Text("الصف والمسار ومستوى الوصول:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(Grade.entries) { g -> FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g.labelAr) }) }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(Track.entries) { t -> FilterChip(selected = track == t, onClick = { track = t }, label = { Text(t.labelAr) }) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccessLevel.entries.forEach { a -> FilterChip(selected = access == a, onClick = { access = a }, label = { Text(a.labelAr) }) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit).take(3) }, label = { Text("الدقائق") }, modifier = Modifier.weight(0.5f), singleLine = true)
                    if (showPrizeField) {
                        OutlinedTextField(value = prize, onValueChange = { prize = it }, label = { Text("الجائزة") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }

                if (questions.isNotEmpty()) {
                    Text("الأسئلة المضافة:", style = MaterialTheme.typography.labelLarge, color = QimmaElectric)
                    questions.forEachIndexed { idx, q ->
                        AlQimmaCard(contentPadding = PaddingValues(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${idx + 1}. ${q.text}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = { questions.removeAt(idx) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف السؤال", tint = StatusDangerDark)
                                }
                            }
                        }
                    }
                }

                Text("إضافة سؤال جديد إلى القائمة:", style = MaterialTheme.typography.labelLarge, color = QimmaElectric)
                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("نص السؤال") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = opt0, onValueChange = { opt0 = it }, label = { Text("خيار 1") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("خيار 2") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("خيار 3") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("خيار 4") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (0..3).forEach { i ->
                        FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text("صح ${i + 1}") })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("الشرح (اختياري)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedButton(
                    enabled = qText.isNotBlank() && opt0.isNotBlank() && opt1.isNotBlank() && questions.size < 30,
                    onClick = {
                        val opts = listOf(opt0, opt1, opt2, opt3).filter { it.isNotBlank() }
                        questions.add(
                            ExamQuestion(
                                text = qText.trim(),
                                options = opts,
                                correctIndex = correctIdx.coerceIn(0, opts.lastIndex).toLong(),
                                explanation = explanation.trim(),
                            )
                        )
                        qText = ""; opt0 = ""; opt1 = ""; opt2 = ""; opt3 = ""; explanation = ""; correctIdx = 0
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text("إضافة السؤال للقائمة")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && questions.isNotEmpty(),
                onClick = {
                    val dMins = mins.toIntOrNull() ?: 15
                    if (onSaveWithTargeting != null) {
                        onSaveWithTargeting(title, subject, dMins, prize, grade, track, access, questions.toList())
                    } else {
                        onSave(title, subject, dMins, prize, questions.toList())
                    }
                },
            ) { Text("حفظ ونشر") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}

@Composable
fun OwnerCompetitionsTab(
    competitionsState: UiState<List<Competition>>,
    onCreateCompetition: (String, String, GradeScope, Track, Int, String, CompetitionStatus, List<ExamQuestion>) -> Unit,
    onDeleteCompetition: (String) -> Unit,
) {
    var showCreate by remember { mutableStateOf(false) }
    val list = (competitionsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            AlQimmaGradientButton(
                text = "إطلاق مسابقة جديدة متعددة الأسئلة",
                icon = Icons.Rounded.EmojiEvents,
                goldAccent = true,
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(list, key = { it.id }) { c ->
            AlQimmaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        AlQimmaBadge(text = c.subject)
                        Spacer(Modifier.height(4.dp))
                        Text(c.title, style = MaterialTheme.typography.titleSmall)
                        Text("${c.questionCount} سؤال • ${c.durationMinutes} د • ${c.participantCount} مشارك", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteCompetition(c.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = StatusDangerDark)
                    }
                }
            }
        }
    }

    if (showCreate) {
        MultiQuestionExamDialog(
            dialogTitle = "مسابقة جديدة",
            initialDuration = 5,
            showPrizeField = true,
            onDismiss = { showCreate = false },
            onSave = { title, subj, mins, prize, qs ->
                onCreateCompetition(title, subj, GradeScope.ALL, Track.GENERAL, mins, prize, CompetitionStatus.ACTIVE, qs)
                showCreate = false
            },
        )
    }
}

@Composable
fun OwnerLibraryAndShortsTab(
    libraryState: UiState<List<LibraryItem>>,
    shortsState: UiState<List<StudyShort>>,
    onCreateLibrary: (String, String, GradeScope, String, String, Int, String, AccessLevel) -> Unit,
    onDeleteLibrary: (String) -> Unit,
    onCreateShort: (String, String, GradeScope, String, Int, String, String) -> Unit,
    onDeleteShort: (String) -> Unit,
    shortReportsState: UiState<List<ShortReportDoc>> = UiState.Success(emptyList()),
    auditLogsState: UiState<List<AuditLogEntry>> = UiState.Success(emptyList()),
    onSetShortVisibility: ((String, String) -> Unit)? = null,
    onResolveShortReport: ((reportId: String, shortId: String, hideShortToo: Boolean) -> Unit)? = null,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showAddLib by remember { mutableStateOf(false) }
    var showAddShort by remember { mutableStateOf(false) }
    var submissionRefresh by remember { mutableIntStateOf(0) }
    var rejectingId by remember { mutableStateOf<String?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val libList = (libraryState as? UiState.Success)?.data.orEmpty()
    val shortsList = (shortsState as? UiState.Success)?.data.orEmpty()
    val cloudReports = (shortReportsState as? UiState.Success)?.data.orEmpty()
    val auditLogs = (auditLogsState as? UiState.Success)?.data.orEmpty()
    val submissions = remember(submissionRefresh) {
        com.example.data.CreatorShortsStore.listAllSubmissions(context)
    }
    val pendingSubs = remember(submissions) {
        submissions.filter { it.status == com.example.data.ShortSubmissionStatus.PENDING }
    }
    val localReports = remember(submissionRefresh) {
        com.example.data.CreatorShortsStore.listReports(context)
    }
    val pendingCloudReports = remember(cloudReports) { cloudReports.filter { it.isOpen } }
    val pendingLocalReports = remember(localReports) { localReports.filter { !it.resolved } }
    val totalPendingReports = pendingCloudReports.size + pendingLocalReports.size
    val hiddenIds = remember(submissionRefresh) {
        com.example.data.CreatorShortsStore.getHiddenShortIds(context)
    }
    val vipIds = remember(submissionRefresh) {
        com.example.data.CreatorShortsStore.getVipReelIds(context)
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AlQimmaGradientButton(text = "إضافة مذكرة PDF", icon = Icons.Rounded.PictureAsPdf, onClick = { showAddLib = true }, modifier = Modifier.weight(1f))
                AlQimmaGradientButton(text = "إضافة ريل جديد", icon = Icons.Rounded.VideoLibrary, goldAccent = true, onClick = { showAddShort = true }, modifier = Modifier.weight(1f))
            }
        }
        statusNotice?.let { msg ->
            item {
                AlQimmaCard(borderColor = QimmaGold.copy(0.55f)) {
                    Text(msg, style = MaterialTheme.typography.labelMedium, color = QimmaGold, fontWeight = FontWeight.Bold)
                }
            }
        }
        // Creator Approval Queue
        item {
            Text(
                text = "طلبات صُنّاع المحتوى (${pendingSubs.size} قيد المراجعة)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (pendingSubs.isNotEmpty()) QimmaGold else MaterialTheme.colorScheme.onSurface,
            )
        }
        if (submissions.isEmpty()) {
            item {
                AlQimmaCard {
                    Text(
                        text = "لا توجد طلبات رفع ريلز جديدة حالياً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(submissions, key = { it.id }) { sub ->
                val isPending = sub.status == com.example.data.ShortSubmissionStatus.PENDING
                val isApproved = sub.status == com.example.data.ShortSubmissionStatus.APPROVED
                val badgeColor = when {
                    isApproved -> StatusSuccessDark
                    isPending -> StatusWarningDark
                    else -> StatusDangerDark
                }
                var markVip by remember(sub.id) { mutableStateOf(sub.isVipOnly) }

                AlQimmaCard(borderColor = badgeColor.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AlQimmaBadge(text = sub.subject)
                                AlQimmaBadge(
                                    text = sub.status.labelAr,
                                    containerColor = badgeColor.copy(alpha = 0.18f),
                                    contentColor = badgeColor,
                                )
                            }
                            Text(
                                text = "@${sub.creatorUsername}",
                                style = MaterialTheme.typography.labelSmall,
                                color = QimmaGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(sub.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(sub.keyTakeaway, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (sub.videoUrl.isNotBlank()) {
                            Text(sub.videoUrl, style = MaterialTheme.typography.labelSmall, color = QimmaElectric, maxLines = 1)
                        }
                        if (isPending) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilterChip(
                                    selected = markVip,
                                    onClick = { markVip = !markVip },
                                    label = { Text(if (markVip) "حصري VIP" else "مجاني للكل") },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                                Spacer(Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = { rejectingId = sub.id },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("رفض", color = StatusDangerDark)
                                }
                                AlQimmaGradientButton(
                                    text = "قبول ونشر",
                                    goldAccent = markVip,
                                    onClick = {
                                        val published = com.example.data.CreatorShortsStore.approveSubmission(
                                            context = context,
                                            submissionId = sub.id,
                                            isVipOnly = markVip,
                                        )
                                        if (published != null) {
                                            onCreateShort(
                                                published.title,
                                                published.subject,
                                                sub.grade,
                                                published.teacherName,
                                                published.durationSec.toInt(),
                                                published.keyTakeaway,
                                                published.youtubeUrl,
                                            )
                                            statusNotice = "تم قبول ونشر «${published.title}» وتوثيق @${sub.creatorUsername} ✓"
                                        }
                                        submissionRefresh += 1
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Text("مكتبة المذكرات (${libList.size})", style = MaterialTheme.typography.titleMedium) }
        items(libList, key = { it.id }) { item ->
            AlQimmaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                        Text("${item.subject} • ${item.pagesCount} صفحة • ${item.accessEnum.labelAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteLibrary(item.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = StatusDangerDark) }
                }
            }
        }
        // Reports Moderation Queue (Cloud Firestore + Local fallback)
        item {
            Text(
                text = "بلاغات المقاطع القصيرة ($totalPendingReports مفتوحة)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (totalPendingReports > 0) StatusDangerDark else MaterialTheme.colorScheme.onSurface,
            )
        }
        if (cloudReports.isEmpty() && localReports.isEmpty()) {
            item {
                AlQimmaCard {
                    Text(
                        text = "لا توجد بلاغات على المقاطع القصيرة حالياً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(cloudReports, key = { "cloud_${it.id}" }) { rep ->
                val resolved = !rep.isOpen
                AlQimmaCard(
                    borderColor = if (resolved) StatusSuccessDark.copy(0.3f) else StatusDangerDark.copy(0.45f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AlQimmaBadge(
                                    text = when (rep.status) {
                                        "RESOLVED" -> "تم الإخفاء ✓"
                                        "DISMISSED" -> "تم التجاهل ✓"
                                        else -> "بلاغ سحابي"
                                    },
                                    containerColor = (if (resolved) StatusSuccessDark else StatusDangerDark).copy(alpha = 0.16f),
                                    contentColor = if (resolved) StatusSuccessDark else StatusDangerDark,
                                    icon = Icons.Rounded.Flag,
                                )
                            }
                            Text(rep.reporterName.ifBlank { "طالب" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(rep.shortTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("السبب: ${rep.reason}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!resolved) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (onResolveShortReport != null) {
                                            onResolveShortReport(rep.id, rep.shortId, false)
                                        }
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) { Text("تجاهل وحل") }
                                AlQimmaGradientButton(
                                    text = "إخفاء المقطع",
                                    onClick = {
                                        if (onResolveShortReport != null) {
                                            onResolveShortReport(rep.id, rep.shortId, true)
                                            com.example.data.CreatorShortsStore.setShortHidden(context, rep.shortId, true)
                                            submissionRefresh += 1
                                        }
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
            }
            items(localReports, key = { "local_${it.id}" }) { rep ->
                AlQimmaCard(
                    borderColor = if (rep.resolved) StatusSuccessDark.copy(0.3f) else StatusDangerDark.copy(0.45f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AlQimmaBadge(
                                text = if (rep.resolved) "تم الحل ✓" else "بلاغ محلي",
                                containerColor = (if (rep.resolved) StatusSuccessDark else StatusDangerDark).copy(alpha = 0.16f),
                                contentColor = if (rep.resolved) StatusSuccessDark else StatusDangerDark,
                                icon = Icons.Rounded.Flag,
                            )
                            Text("@${rep.reporterAccount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(rep.shortTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("السبب: ${rep.reason}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!rep.resolved) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        com.example.data.CreatorShortsStore.resolveReport(context, rep.id, hideShortToo = false)
                                        statusNotice = "تم إغلاق البلاغ والإبقاء على المقطع ✓"
                                        submissionRefresh += 1
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) { Text("تجاهل وحل") }
                                AlQimmaGradientButton(
                                    text = "إخفاء المقطع",
                                    onClick = {
                                        com.example.data.CreatorShortsStore.resolveReport(context, rep.id, hideShortToo = true)
                                        onSetShortVisibility?.invoke(rep.shortId, "HIDDEN")
                                        statusNotice = "تم إخفاء المقطع وحل البلاغ ✓"
                                        submissionRefresh += 1
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Text("مقاطع ALQIMMA SHORTS (${shortsList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold) }
        items(shortsList, key = { it.id }) { s ->
            val src = MediaUrlHelper.detectReelSource(s.youtubeUrl)
            val srcColor = when (src) {
                ReelSourceType.YOUTUBE -> QimmaElectric
                ReelSourceType.TIKTOK -> AccentViolet
                ReelSourceType.DIRECT_VIDEO -> AccentEmerald
                ReelSourceType.UNSUPPORTED -> StatusWarningDark
            }
            val isHidden = s.visibility == "HIDDEN" || s.id in hiddenIds
            val isDraft = s.visibility == "DRAFT"
            val isVip = s.id in vipIds
            AlQimmaCard(borderColor = if (isHidden) StatusDangerDark.copy(0.4f) else srcColor.copy(0.32f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AlQimmaBadge(
                                    text = when (src) {
                                        ReelSourceType.YOUTUBE -> "YouTube"
                                        ReelSourceType.TIKTOK -> "TikTok"
                                        ReelSourceType.DIRECT_VIDEO -> "MP4"
                                        ReelSourceType.UNSUPPORTED -> "بطاقة"
                                    },
                                    containerColor = srcColor.copy(alpha = 0.16f),
                                    contentColor = srcColor,
                                )
                                if (isVip) {
                                    AlQimmaBadge(text = "VIP", containerColor = QimmaGold.copy(0.2f), contentColor = QimmaGold)
                                }
                                if (isHidden) {
                                    AlQimmaBadge(text = "مخفي", containerColor = StatusDangerDark.copy(0.18f), contentColor = StatusDangerDark)
                                } else if (isDraft) {
                                    AlQimmaBadge(text = "مسودة", containerColor = StatusWarningDark.copy(0.18f), contentColor = StatusWarningDark)
                                }
                            }
                            Text(s.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${s.subject} • ${s.teacherName} • ${s.durationSec} ث • ${s.likesCount} إعجاب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    com.example.data.CreatorShortsStore.setVipReel(context, s.id, !isVip)
                                    statusNotice = if (!isVip) "تم تمييز «${s.title}» كمقطع VIP ✓" else "تم تحويل «${s.title}» لمجاني"
                                    submissionRefresh += 1
                                },
                            ) {
                                Icon(
                                    Icons.Rounded.WorkspacePremium,
                                    contentDescription = if (isVip) "إلغاء VIP" else "جعله VIP",
                                    tint = if (isVip) QimmaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val nextHidden = !isHidden
                                    com.example.data.CreatorShortsStore.setShortHidden(context, s.id, nextHidden)
                                    onSetShortVisibility?.invoke(s.id, if (nextHidden) "HIDDEN" else "PUBLISHED")
                                    statusNotice = if (nextHidden) "تم إخفاء «${s.title}» من الطلاب" else "تم إعادة إظهار «${s.title}» للطلاب ✓"
                                    submissionRefresh += 1
                                },
                            ) {
                                Icon(
                                    if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = if (isHidden) "إظهار" else "إخفاء",
                                    tint = if (isHidden) AccentEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onDeleteShort(s.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = StatusDangerDark)
                            }
                        }
                    }
                }
            }
        }

        if (auditLogs.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "سجل التدقيق الإداري (${auditLogs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            items(auditLogs.take(15), key = { "audit_${it.id}" }) { log ->
                AlQimmaCard(contentPadding = PaddingValues(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            AlQimmaBadge(text = log.action, containerColor = QimmaElectric.copy(0.14f), contentColor = QimmaElectric)
                            Text(log.entityType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (log.summary.isNotBlank()) {
                            Text(log.summary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    rejectingId?.let { id ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rejectingId = null },
            title = { Text("سبب رفض المقطع") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("ملاحظة قصيرة لصانع المحتوى") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    com.example.data.CreatorShortsStore.rejectSubmission(context, id, reason)
                    statusNotice = "تم رفض الطلب وحفظ الملاحظة للمرسل."
                    rejectingId = null
                    submissionRefresh += 1
                }) { Text("تأكيد الرفض", color = StatusDangerDark) }
            },
            dismissButton = { TextButton(onClick = { rejectingId = null }) { Text("إلغاء") } },
        )
    }

    if (showAddLib) {
        var title by remember { mutableStateOf("") }
        var subj by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
        var gradeScope by remember { mutableStateOf(GradeScope.ALL) }
        var teacher by remember { mutableStateOf("فريق القمة") }
        var desc by remember { mutableStateOf("") }
        var pages by remember { mutableStateOf("24") }
        var url by remember { mutableStateOf("") }
        var access by remember { mutableStateOf(AccessLevel.FREE) }
        val urlTrimmed = url.trim()
        val pdfOk = urlTrimmed.isEmpty() || MediaUrlHelper.isSafeHttpsUrl(urlTrimmed)

        AlertDialog(
            onDismissRequest = { showAddLib = false },
            title = { Text("إضافة مذكرة PDF") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان المذكرة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EGYPTIAN_SUBJECTS.take(8)) { s -> FilterChip(selected = subj == s, onClick = { subj = s }, label = { Text(s) }) }
                    }
                    Text("الصف المستهدف:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GradeScope.entries) { g -> FilterChip(selected = gradeScope == g, onClick = { gradeScope = g }, label = { Text(g.labelAr) }) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("المدرس") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = pages, onValueChange = { pages = it.filter(Char::isDigit).take(4) }, label = { Text("الصفحات") }, modifier = Modifier.weight(0.6f), singleLine = true)
                    }
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("رابط PDF آمن HTTPS (اختياري)") },
                        singleLine = true,
                        isError = !pdfOk,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (urlTrimmed.isNotEmpty()) {
                        AlQimmaBadge(
                            text = if (MediaUrlHelper.isDirectPdfUrl(urlTrimmed)) "رابط PDF مباشر صالح ✓"
                            else if (pdfOk) "رابط HTTPS صالح للمعاينة ✓"
                            else "استخدم رابط يبدأ بـ https:// فقط",
                            containerColor = (if (pdfOk) AccentEmerald else StatusDangerDark).copy(alpha = 0.16f),
                            contentColor = if (pdfOk) AccentEmerald else StatusDangerDark,
                        )
                    }
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("ملخص المذكرة") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccessLevel.entries.forEach { a -> FilterChip(selected = access == a, onClick = { access = a }, label = { Text(a.labelAr) }) }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank() && pdfOk, onClick = {
                    onCreateLibrary(title.trim(), subj, gradeScope, teacher.trim(), desc.trim(), pages.toIntOrNull() ?: 20, urlTrimmed, access)
                    showAddLib = false
                }) { Text("نشر") }
            },
            dismissButton = { TextButton(onClick = { showAddLib = false }) { Text("إلغاء") } },
        )
    }

    if (showAddShort) {
        var title by remember { mutableStateOf("") }
        var subj by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
        var gradeScope by remember { mutableStateOf(GradeScope.ALL) }
        var teacher by remember { mutableStateOf("فريق القمة") }
        var durationSec by remember { mutableStateOf("60") }
        var takeaway by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        val urlTrimmed = url.trim()
        val detectedSource = remember(urlTrimmed) { MediaUrlHelper.detectReelSource(urlTrimmed) }
        val sourceBadgeText = remember(urlTrimmed) { MediaUrlHelper.sourceLabelAr(urlTrimmed) }
        val sourceColor = when (detectedSource) {
            ReelSourceType.YOUTUBE -> QimmaElectric
            ReelSourceType.TIKTOK -> AccentViolet
            ReelSourceType.DIRECT_VIDEO -> AccentEmerald
            ReelSourceType.UNSUPPORTED -> StatusWarningDark
        }

        AlertDialog(
            onDismissRequest = { showAddShort = false },
            title = { Text("إضافة مقطع ريلز القمة") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان الفكرة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EGYPTIAN_SUBJECTS.take(8)) { s -> FilterChip(selected = subj == s, onClick = { subj = s }, label = { Text(s) }) }
                    }
                    Text("الصف المستهدف:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GradeScope.entries) { g -> FilterChip(selected = gradeScope == g, onClick = { gradeScope = g }, label = { Text(g.labelAr) }) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("صانع المحتوى") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = durationSec, onValueChange = { durationSec = it.filter(Char::isDigit).take(3) }, label = { Text("ثوانٍ") }, singleLine = true, modifier = Modifier.weight(0.55f))
                    }
                    OutlinedTextField(value = takeaway, onValueChange = { takeaway = it }, label = { Text("الخلاصة في 60 ثانية") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("رابط YouTube / TikTok / MP4") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (urlTrimmed.isNotEmpty()) {
                        AlQimmaBadge(
                            text = sourceBadgeText,
                            containerColor = sourceColor.copy(alpha = 0.16f),
                            contentColor = sourceColor,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank() && takeaway.isNotBlank(), onClick = {
                    val secs = (durationSec.toIntOrNull() ?: 60).coerceIn(10, 300)
                    onCreateShort(title.trim(), subj, gradeScope, teacher.trim(), secs, takeaway.trim(), urlTrimmed)
                    showAddShort = false
                }) { Text("نشر") }
            },
            dismissButton = { TextButton(onClick = { showAddShort = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
fun OwnerSupportTab(
    questionsState: UiState<List<TeacherQuestion>>,
    ticketsState: UiState<List<SupportTicket>>,
    onAnswerQuestion: (String, String, String) -> Unit,
    onReplyTicket: (String, String, Boolean) -> Unit,
) {
    val questions = (questionsState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    var replyingQuestion by remember { mutableStateOf<TeacherQuestion?>(null) }
    var replyingTicket by remember { mutableStateOf<SupportTicket?>(null) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("أسئلة الطلاب للمعلمين (${questions.size})", style = MaterialTheme.typography.titleMedium) }
        items(questions, key = { it.id }) { q ->
            val answered = q.statusEnum == QuestionStatus.ANSWERED
            AlQimmaCard(borderColor = (if (answered) StatusSuccessDark else StatusWarningDark).copy(0.4f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AlQimmaBadge(text = q.subject)
                            AlQimmaBadge(text = q.statusEnum.labelAr, containerColor = (if (answered) StatusSuccessDark else StatusWarningDark).copy(0.18f), contentColor = if (answered) StatusSuccessDark else StatusWarningDark)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${q.studentName}: ${q.questionText}", style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { replyingQuestion = q }) { Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = "الرد", tint = QimmaGold) }
                }
            }
        }

        item { Text("تذاكر الدعم الفني (${tickets.size})", style = MaterialTheme.typography.titleMedium) }
        items(tickets, key = { it.id }) { t ->
            val resolved = t.statusEnum == TicketStatus.RESOLVED
            AlQimmaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AlQimmaBadge(text = t.categoryEnum.labelAr)
                            AlQimmaBadge(text = t.statusEnum.labelAr)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${t.studentName} — ${t.subject}", style = MaterialTheme.typography.titleSmall)
                        Text(t.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { replyingTicket = t }) { Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = "رد وإغلاق", tint = if (resolved) StatusSuccessDark else QimmaElectric) }
                }
            }
        }
    }

    replyingQuestion?.let { q ->
        var answer by remember(q.id) { mutableStateOf(q.answerText) }
        AlertDialog(
            onDismissRequest = { replyingQuestion = null },
            title = { Text("الرد على ${q.studentName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.questionText, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("الإجابة الشارحة") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                }
            },
            confirmButton = {
                TextButton(enabled = answer.isNotBlank(), onClick = {
                    onAnswerQuestion(q.id, answer, "معلم القمة")
                    replyingQuestion = null
                }) { Text("إرسال الرد") }
            },
            dismissButton = { TextButton(onClick = { replyingQuestion = null }) { Text("إلغاء") } },
        )
    }

    replyingTicket?.let { t ->
        var reply by remember(t.id) { mutableStateOf(t.adminReply) }
        AlertDialog(
            onDismissRequest = { replyingTicket = null },
            title = { Text("رد على تذكرة: ${t.subject}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t.message, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("رد الإدارة") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                }
            },
            confirmButton = {
                TextButton(enabled = reply.isNotBlank(), onClick = {
                    onReplyTicket(t.id, reply, true)
                    replyingTicket = null
                }) { Text("رد وحل التذكرة") }
            },
            dismissButton = { TextButton(onClick = { replyingTicket = null }) { Text("إلغاء") } },
        )
    }
}
