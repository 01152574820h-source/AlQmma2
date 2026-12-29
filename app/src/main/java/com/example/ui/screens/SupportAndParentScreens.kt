package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.EGYPTIAN_SUBJECTS
import com.example.data.ExamAttempt
import com.example.data.Grade
import com.example.data.QuestionStatus
import com.example.data.StudyTask
import com.example.data.SupportTicket
import com.example.data.TeacherQuestion
import com.example.data.TicketCategory
import com.example.data.TicketStatus
import com.example.data.UserProfile
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaErrorState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaLoadingBox
import com.example.ui.components.AlQimmaStatTile
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark
import com.example.ui.theme.StatusWarningDark

@Composable
fun SupportHubScreen(
    initialTab: Int = 0,
    profile: UserProfile?,
    questionsState: UiState<List<TeacherQuestion>>,
    ticketsState: UiState<List<SupportTicket>>,
    onAskTeacher: (String, String, Grade, String) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onSubmitTicket: (String, TicketCategory, String, String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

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
                Text("المعلم والدعم الفني", style = MaterialTheme.typography.titleLarge)
            }
        }
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            listOf("اسأل المعلم", "الدعم الفني").forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        when (selectedTab) {
            0 -> AskTeacherTab(profile, questionsState, onAskTeacher, onDeleteQuestion)
            1 -> SupportTicketsTab(profile, ticketsState, onSubmitTicket)
        }
    }
}

@Composable
private fun AskTeacherTab(
    profile: UserProfile?,
    state: UiState<List<TeacherQuestion>>,
    onAsk: (String, String, Grade, String) -> Unit,
    onDelete: (String) -> Unit,
) {
    var subject by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
    var text by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AlQimmaCard(borderColor = QimmaPrimary.copy(0.45f)) {
                Text("أرسل سؤالك لمعلمي القمة", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EGYPTIAN_SUBJECTS.take(10)) { s ->
                        FilterChip(
                            selected = subject == s,
                            onClick = { subject = s },
                            label = { Text(s) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("اكتب سؤالك أو الجزء غير المفهوم...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 3,
                )
                Spacer(Modifier.height(10.dp))
                AlQimmaGradientButton(
                    text = "إرسال السؤال",
                    icon = Icons.Rounded.QuestionAnswer,
                    enabled = text.trim().length >= 3,
                    onClick = {
                        onAsk(
                            profile?.displayName ?: "طالب القمة",
                            subject,
                            profile?.gradeEnum ?: Grade.THIRD,
                            text,
                        )
                        text = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ask_teacher_submit_button"),
                )
            }
        }
        when (state) {
            is UiState.Loading -> item { AlQimmaLoadingBox("جاري تحميل أسئلتك...") }
            is UiState.Error -> item { AlQimmaErrorState(state.message) }
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        AlQimmaEmptyState(
                            title = "لم ترسل أي سؤال بعد",
                            message = "أي سؤال واقف معاك ابعته هنا والمعلم هيرد عليك بالتفصيل.",
                            icon = Icons.Rounded.QuestionAnswer,
                        )
                    }
                } else {
                    items(state.data, key = { it.id }) { q ->
                        val answered = q.statusEnum == QuestionStatus.ANSWERED
                        AlQimmaCard(borderColor = (if (answered) StatusSuccessDark else StatusWarningDark).copy(0.4f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AlQimmaBadge(text = q.subject)
                                    AlQimmaBadge(
                                        text = q.statusEnum.labelAr,
                                        containerColor = (if (answered) StatusSuccessDark else StatusWarningDark).copy(0.18f),
                                        contentColor = if (answered) StatusSuccessDark else StatusWarningDark,
                                    )
                                }
                                IconButton(onClick = { onDelete(q.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف السؤال", tint = StatusDangerDark)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(q.questionText, style = MaterialTheme.typography.bodyMedium)
                            if (answered && q.answerText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = StatusSuccessDark.copy(0.12f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(
                                            "رد ${q.answeredByName.ifBlank { "المعلم" }}:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StatusSuccessDark,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(q.answerText, style = MaterialTheme.typography.bodyMedium)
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

@Composable
private fun SupportTicketsTab(
    profile: UserProfile?,
    state: UiState<List<SupportTicket>>,
    onSubmit: (String, TicketCategory, String, String) -> Unit,
) {
    var category by remember { mutableStateOf(TicketCategory.TECHNICAL) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AlQimmaCard(borderColor = QimmaElectric.copy(0.45f)) {
                Text("افتح تذكرة دعم فني", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TicketCategory.entries) { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c.labelAr) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("عنوان المشكلة أو الطلب") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("تفاصيل الرسالة...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 3,
                )
                Spacer(Modifier.height(10.dp))
                AlQimmaGradientButton(
                    text = "إرسال التذكرة",
                    icon = Icons.Rounded.SupportAgent,
                    enabled = subject.trim().length >= 2 && message.trim().length >= 4,
                    onClick = {
                        onSubmit(profile?.displayName ?: "طالب القمة", category, subject, message)
                        subject = ""
                        message = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_ticket_submit_button"),
                )
            }
        }
        when (state) {
            is UiState.Loading -> item { AlQimmaLoadingBox("جاري تحميل التذاكر...") }
            is UiState.Error -> item { AlQimmaErrorState(state.message) }
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        AlQimmaEmptyState(
                            title = "لا توجد تذاكر دعم حالياً",
                            message = "عندك مشكلة في كود اشتراك أو اقتراح؟ ابعت لنا وهنتابع معاك فوراً.",
                            icon = Icons.Rounded.SupportAgent,
                        )
                    }
                } else {
                    items(state.data, key = { it.id }) { t ->
                        val resolved = t.statusEnum == TicketStatus.RESOLVED
                        AlQimmaCard {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AlQimmaBadge(text = t.categoryEnum.labelAr)
                                AlQimmaBadge(
                                    text = t.statusEnum.labelAr,
                                    containerColor = (if (resolved) StatusSuccessDark else QimmaGold).copy(0.18f),
                                    contentColor = if (resolved) StatusSuccessDark else QimmaGold,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(t.subject, style = MaterialTheme.typography.titleMedium)
                            Text(t.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (t.adminReply.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    color = QimmaPrimary.copy(0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        "رد الإدارة: ${t.adminReply}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp),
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

@Composable
fun ParentModeScreen(
    profile: UserProfile?,
    attempts: List<ExamAttempt>,
    tasks: List<StudyTask>,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val avgPercent = remember(attempts) {
        if (attempts.isEmpty()) 0 else attempts.map { it.percent }.average().toInt()
    }
    val completedTasks = remember(tasks) { tasks.count { it.completed } }
    val subjectStats = remember(attempts) {
        attempts.groupBy { it.subject }
            .mapValues { (_, list) -> list.map { it.percent }.average().toInt() }
            .entries.sortedByDescending { it.value }
    }

    val shareText = remember(profile, attempts, tasks, avgPercent, completedTasks) {
        buildString {
            appendLine("📊 تقرير مستوى الطالب من منصة القمة")
            appendLine("الاسم: ${profile?.displayName ?: "طالب القمة"}")
            appendLine("الصف: ${profile?.gradeEnum?.labelAr ?: "-"} | الشعبة: ${profile?.trackEnum?.labelAr ?: "-"}")
            appendLine("نقاط الخبرة (XP): ${profile?.xp ?: 0}")
            appendLine("أيام الالتزام المتتالية: ${profile?.streakDays ?: 1} يوم")
            appendLine("الدروس المكتملة: ${profile?.lessonsCompleted ?: 0}")
            appendLine("الامتحانات المحلولة: ${attempts.size} (المتوسط: $avgPercent%)")
            appendLine("مهام المذاكرة المنجزة: $completedTasks من ${tasks.size}")
            if (subjectStats.isNotEmpty()) {
                appendLine("أداء المواد:")
                subjectStats.forEach { (subj, pct) -> appendLine("• $subj: $pct%") }
            }
        }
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
                Text("تقرير ولي الأمر", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching { context.startActivity(Intent.createChooser(send, "مشاركة تقرير الطالب")) }
                    },
                    modifier = Modifier.testTag("parent_share_button"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة التقرير", tint = QimmaGold)
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(QimmaPrimary, QimmaPrimaryDeep)))
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(QimmaGold.copy(0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(30.dp))
                        }
                        Column {
                            Text(profile?.displayName ?: "طالب القمة", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Text(
                                "${profile?.gradeEnum?.labelAr ?: ""} • ${profile?.trackEnum?.labelAr ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(0.85f),
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AlQimmaStatTile("متوسط الدرجات", "$avgPercent%", Icons.Rounded.EmojiEvents, QimmaGold, Modifier.weight(1f))
                    AlQimmaStatTile("سلسلة الالتزام", "${profile?.streakDays ?: 1} يوم", Icons.Rounded.LocalFireDepartment, StatusWarningDark, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AlQimmaStatTile("دروس مكتملة", "${profile?.lessonsCompleted ?: 0}", Icons.Rounded.School, QimmaElectric, Modifier.weight(1f))
                    AlQimmaStatTile("المهام المنجزة", "$completedTasks/${tasks.size}", Icons.Rounded.CheckCircle, StatusSuccessDark, Modifier.weight(1f))
                }
            }

            if (subjectStats.isNotEmpty()) {
                item {
                    AlQimmaCard {
                        Text("تحليل الأداء حسب المادة", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        subjectStats.forEach { (subj, pct) ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(subj, style = MaterialTheme.typography.bodyMedium)
                                    Text("$pct%", style = MaterialTheme.typography.labelLarge, color = if (pct >= 75) StatusSuccessDark else if (pct >= 60) QimmaGold else StatusDangerDark)
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(100.dp)),
                                    color = if (pct >= 75) StatusSuccessDark else if (pct >= 60) QimmaGold else StatusDangerDark,
                                )
                            }
                        }
                    }
                }
            }

            item {
                AlQimmaGradientButton(
                    text = "مشاركة التقرير مع ولي الأمر",
                    icon = Icons.Rounded.Share,
                    goldAccent = true,
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching { context.startActivity(Intent.createChooser(send, "مشاركة تقرير الطالب")) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
