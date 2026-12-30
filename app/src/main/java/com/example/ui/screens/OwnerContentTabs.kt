package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.Community
import com.example.data.CommunityType
import com.example.data.EGYPTIAN_SUBJECTS
import com.example.data.Exam
import com.example.data.ExamQuestion
import com.example.data.Grade
import com.example.data.GradeScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.Lesson
import com.example.data.MediaUrlHelper
import com.example.data.PlanTier
import com.example.data.ReelSourceType
import com.example.data.Track
import com.example.data.UserProfile
import com.example.data.UserRole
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
fun OwnerContentTab(
    lessonsState: UiState<List<Lesson>>,
    examsState: UiState<List<Exam>>,
    onCreateLesson: (String, String, String, String, Grade, Track, Int, String, String, AccessLevel) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onCreateExam: (String, String, Grade, Track, Int, AccessLevel, List<ExamQuestion>) -> Unit,
    onUpdateExam: (String, String, String, Grade, Track, Int, AccessLevel, List<ExamQuestion>) -> Unit,
    onDeleteExam: (String) -> Unit,
) {
    var showAddLesson by remember { mutableStateOf(false) }
    var showAddExam by remember { mutableStateOf(false) }
    var editingExam by remember { mutableStateOf<Exam?>(null) }
    val lessons = (lessonsState as? UiState.Success)?.data.orEmpty()
    val exams = (examsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AlQimmaGradientButton(
                    text = "إضافة درس",
                    icon = Icons.Rounded.Add,
                    onClick = { showAddLesson = true },
                    modifier = Modifier.weight(1f),
                )
                AlQimmaGradientButton(
                    text = "امتحان متعدد الأسئلة",
                    icon = Icons.Rounded.Add,
                    goldAccent = true,
                    onClick = { showAddExam = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item { Text("الدروس المنشورة (${lessons.size})", style = MaterialTheme.typography.titleMedium) }
        items(lessons, key = { it.id }) { lesson ->
            AlQimmaCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lesson.title, style = MaterialTheme.typography.titleSmall)
                        Text("${lesson.subject} • ${lesson.gradeEnum.labelAr} • ${lesson.accessEnum.labelAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteLesson(lesson.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = StatusDangerDark)
                    }
                }
            }
        }
        item { Text("الامتحانات المنشورة (${exams.size})", style = MaterialTheme.typography.titleMedium) }
        items(exams, key = { it.id }) { exam ->
            AlQimmaCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exam.title, style = MaterialTheme.typography.titleSmall)
                        Text("${exam.subject} • ${exam.questionCount} سؤال • ${exam.durationMinutes} د", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row {
                        IconButton(onClick = { editingExam = exam }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "تعديل الامتحان", tint = QimmaElectric)
                        }
                        IconButton(onClick = { onDeleteExam(exam.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = StatusDangerDark)
                        }
                    }
                }
            }
        }
    }

    if (showAddLesson) {
        AddLessonDialog(
            onDismiss = { showAddLesson = false },
            onSave = { title, subj, unit, teacher, grade, track, mins, url, summary, access ->
                onCreateLesson(title, subj, unit, teacher, grade, track, mins, url, summary, access)
                showAddLesson = false
            },
        )
    }

    if (showAddExam) {
        MultiQuestionExamDialog(
            dialogTitle = "إنشاء امتحان",
            showTargetingFields = true,
            onDismiss = { showAddExam = false },
            onSave = { title, subj, mins, _, questions ->
                onCreateExam(title, subj, Grade.THIRD, Track.SCIENCE, mins, AccessLevel.FREE, questions)
                showAddExam = false
            },
            onSaveWithTargeting = { title, subj, mins, _, grade, track, access, questions ->
                onCreateExam(title, subj, grade, track, mins, access, questions)
                showAddExam = false
            },
        )
    }

    editingExam?.let { ex ->
        MultiQuestionExamDialog(
            dialogTitle = "تعديل الامتحان",
            initialTitle = ex.title,
            initialSubject = ex.subject,
            initialDuration = ex.durationMinutes.toInt(),
            initialGrade = ex.gradeEnum,
            initialTrack = Track.safeParse(ex.track),
            initialAccess = ex.accessEnum,
            initialQuestions = ex.questions,
            showTargetingFields = true,
            onDismiss = { editingExam = null },
            onSave = { title, subj, mins, _, questions ->
                onUpdateExam(ex.id, title, subj, ex.gradeEnum, Track.safeParse(ex.track), mins, ex.accessEnum, questions)
                editingExam = null
            },
            onSaveWithTargeting = { title, subj, mins, _, grade, track, access, questions ->
                onUpdateExam(ex.id, title, subj, grade, track, mins, access, questions)
                editingExam = null
            },
        )
    }
}

@Composable
fun OwnerCommunitiesTab(
    communitiesState: UiState<List<Community>>,
    onCreateCommunity: (String, String, CommunityType, GradeScope, String, String, AccessLevel, Boolean) -> Unit,
    onDeleteCommunity: (String) -> Unit,
) {
    var showCreate by remember { mutableStateOf(false) }
    val list = (communitiesState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AlQimmaGradientButton(
                text = "إنشاء مجموعة أو قناة جديدة",
                icon = Icons.Rounded.Add,
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(list, key = { it.id }) { comm ->
            val isChannel = comm.typeEnum == CommunityType.CHANNEL
            AlQimmaCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        if (isChannel) Icons.Rounded.Campaign else Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = if (isChannel) QimmaGold else QimmaElectric,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(comm.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            buildString {
                                append("${comm.typeEnum.labelAr} • ${comm.subject} • ${comm.memberCount} عضو")
                                if (!isChannel) {
                                    append(if (comm.allowLinks) " • الروابط مسموحة" else " • بدون روابط")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onDeleteCommunity(comm.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = StatusDangerDark)
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(CommunityType.GROUP) }
        var grade by remember { mutableStateOf(GradeScope.THIRD) }
        var subject by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
        var pinned by remember { mutableStateOf("") }
        var access by remember { mutableStateOf(AccessLevel.FREE) }
        var allowLinks by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("إنشاء مجموعة / قناة") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CommunityType.entries.forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.labelAr) })
                        }
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("الوصف") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pinned, onValueChange = { pinned = it }, label = { Text("رسالة مثبتة (اختياري)") }, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GradeScope.entries) { g -> FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g.labelAr) }) }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("عام") + EGYPTIAN_SUBJECTS.take(6)) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccessLevel.entries.forEach { a -> FilterChip(selected = access == a, onClick = { access = a }, label = { Text(a.labelAr) }) }
                    }
                    if (type == CommunityType.GROUP) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilterChip(
                                selected = !allowLinks,
                                onClick = { allowLinks = false },
                                label = { Text("منع الروابط (موصى به)") },
                            )
                            FilterChip(
                                selected = allowLinks,
                                onClick = { allowLinks = true },
                                label = { Text("السماح بالروابط") },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank() && desc.isNotBlank(),
                    onClick = {
                        onCreateCommunity(name, desc, type, grade, subject, pinned, access, allowLinks)
                        showCreate = false
                    },
                ) { Text("إنشاء") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
fun OwnerUsersTab(
    usersState: UiState<List<UserProfile>>,
    onUpdateUser: (String, PlanTier, UserRole, String) -> Unit,
) {
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    var editingUser by remember { mutableStateOf<UserProfile?>(null) }
    var search by remember { mutableStateOf("") }

    val filtered = users.filter {
        val q = search.trim().lowercase()
        q.isEmpty() || it.displayName.lowercase().contains(q) || it.gradeEnum.labelAr.contains(q)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("ابحث عن طالب بالاسم أو الصف...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(filtered, key = { it.userId }) { u ->
            AlQimmaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.displayName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${u.gradeEnum.labelAr} • ${u.trackEnum.labelAr} • ${u.xp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AlQimmaBadge(text = u.planEnum.labelAr, containerColor = QimmaGold.copy(0.2f), contentColor = QimmaGold)
                            AlQimmaBadge(text = u.roleEnum.labelAr)
                            AlQimmaBadge(
                                text = if (u.accountStatus == "ACTIVE") "نشط" else "موقوف",
                                containerColor = if (u.accountStatus == "ACTIVE") StatusSuccessDark.copy(0.2f) else StatusDangerDark.copy(0.2f),
                                contentColor = if (u.accountStatus == "ACTIVE") StatusSuccessDark else StatusDangerDark,
                            )
                        }
                    }
                    IconButton(onClick = { editingUser = u }) {
                        Icon(Icons.Rounded.ManageAccounts, contentDescription = "إدارة الحساب", tint = QimmaElectric)
                    }
                }
            }
        }
    }

    editingUser?.let { u ->
        var tier by remember(u.userId) { mutableStateOf(u.planEnum) }
        var role by remember(u.userId) { mutableStateOf(u.roleEnum) }
        var status by remember(u.userId) { mutableStateOf(u.accountStatus) }

        AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("إدارة: ${u.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الباقة", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PlanTier.entries) { p -> FilterChip(selected = tier == p, onClick = { tier = p }, label = { Text(p.labelAr) }) }
                    }
                    Text("الصلاحية", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(UserRole.entries) { r -> FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.labelAr) }) }
                    }
                    Text("الحالة", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = status == "ACTIVE", onClick = { status = "ACTIVE" }, label = { Text("نشط") })
                        FilterChip(selected = status == "SUSPENDED", onClick = { status = "SUSPENDED" }, label = { Text("موقوف") })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateUser(u.userId, tier, role, status)
                    editingUser = null
                }) { Text("حفظ التغييرات") }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun AddLessonDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Grade, Track, Int, String, String, AccessLevel) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
    var unit by remember { mutableStateOf("الوحدة الأولى") }
    var teacher by remember { mutableStateOf("أ. فريق القمة") }
    var grade by remember { mutableStateOf(Grade.THIRD) }
    var track by remember { mutableStateOf(Track.SCIENCE) }
    var mins by remember { mutableStateOf("35") }
    var url by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var access by remember { mutableStateOf(AccessLevel.FREE) }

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
        onDismissRequest = onDismiss,
        title = { Text("نشر درس جديد") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان الدرس") }, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EGYPTIAN_SUBJECTS.take(8)) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                }
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("اسم الوحدة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("المدرس") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit).take(3) }, label = { Text("دقائق") }, modifier = Modifier.weight(0.6f), singleLine = true)
                }
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("رابط فيديو YouTube / TikTok / MP4") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                if (urlTrimmed.isNotEmpty()) {
                    AlQimmaBadge(
                        text = sourceBadgeText,
                        containerColor = sourceColor.copy(alpha = 0.16f),
                        contentColor = sourceColor,
                    )
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("ملخص الدرس") }, modifier = Modifier.fillMaxWidth())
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
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onSave(title.trim(), subject, unit.trim(), teacher.trim(), grade, track, mins.toIntOrNull() ?: 30, urlTrimmed, summary.trim(), access) },
            ) { Text("نشر") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}

@Composable
private fun AddExamDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Grade, Track, Int, AccessLevel, List<ExamQuestion>) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
    var qText by remember { mutableStateOf("") }
    var opt0 by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إنشاء امتحان سريع") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان الامتحان") }, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EGYPTIAN_SUBJECTS.take(6)) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                }
                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("نص السؤال") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = opt0, onValueChange = { opt0 = it }, label = { Text("اختيار 1") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("اختيار 2") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("اختيار 3") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("اختيار 4") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (0..3).forEach { i ->
                        FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text("صح: ${i + 1}") })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("الشرح (اختياري)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && qText.isNotBlank() && opt0.isNotBlank() && opt1.isNotBlank(),
                onClick = {
                    val opts = listOf(opt0, opt1, opt2, opt3).filter { it.isNotBlank() }
                    val q = ExamQuestion(
                        text = qText,
                        options = opts,
                        correctIndex = correctIdx.coerceIn(0, opts.lastIndex).toLong(),
                        explanation = explanation,
                    )
                    onSave(title, subject, Grade.THIRD, Track.SCIENCE, 10, AccessLevel.FREE, listOf(q))
                },
            ) { Text("نشر الامتحان") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}
