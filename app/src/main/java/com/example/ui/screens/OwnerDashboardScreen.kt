package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.Announcement
import com.example.data.AnnouncementCategory
import com.example.data.CodeStatus
import com.example.data.Community
import com.example.data.CommunityType
import com.example.data.Competition
import com.example.data.CompetitionStatus
import com.example.data.Exam
import com.example.data.ExamQuestion
import com.example.data.Grade
import com.example.data.GradeScope
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.PlanTier
import com.example.data.StudyShort
import com.example.data.SubscriptionCode
import com.example.data.SupportTicket
import com.example.data.TeacherQuestion
import com.example.data.Track
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaDrawableImage
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaStatTile
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark

@Composable
fun OwnerDashboardScreen(
    codesState: UiState<List<SubscriptionCode>>,
    usersState: UiState<List<UserProfile>>,
    lessonsState: UiState<List<Lesson>>,
    examsState: UiState<List<Exam>>,
    communitiesState: UiState<List<Community>>,
    announcementsState: UiState<List<Announcement>>,
    competitionsState: UiState<List<Competition>>,
    libraryState: UiState<List<LibraryItem>>,
    shortsState: UiState<List<StudyShort>>,
    teacherQuestionsState: UiState<List<TeacherQuestion>>,
    supportTicketsState: UiState<List<SupportTicket>>,
    lastGeneratedCodes: List<String>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSeedCurriculum: () -> Unit,
    onGenerateCodes: (String, Int, PlanTier, Int, GradeScope, String, String, String) -> Unit,
    onClearLastGeneratedCodes: () -> Unit,
    onSetCodeStatus: (String, CodeStatus) -> Unit,
    onDeleteCode: (String) -> Unit,
    onCreateLesson: (String, String, String, String, Grade, Track, Int, String, String, AccessLevel) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onCreateExam: (String, String, Grade, Track, Int, AccessLevel, List<ExamQuestion>) -> Unit,
    onUpdateExam: (String, String, String, Grade, Track, Int, AccessLevel, List<ExamQuestion>) -> Unit,
    onDeleteExam: (String) -> Unit,
    onCreateCommunity: (String, String, CommunityType, GradeScope, String, String, AccessLevel, Boolean) -> Unit,
    onDeleteCommunity: (String) -> Unit,
    onCreateAnnouncement: (String, String, AnnouncementCategory, GradeScope, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onCreateCompetition: (String, String, GradeScope, Track, Int, String, CompetitionStatus, List<ExamQuestion>) -> Unit,
    onDeleteCompetition: (String) -> Unit,
    onCreateLibrary: (String, String, GradeScope, String, String, Int, String, AccessLevel) -> Unit,
    onDeleteLibrary: (String) -> Unit,
    onCreateShort: (String, String, GradeScope, String, Int, String, String) -> Unit,
    onDeleteShort: (String) -> Unit,
    onAnswerQuestion: (String, String, String) -> Unit,
    onReplyTicket: (String, String, Boolean) -> Unit,
    onUpdateUser: (String, PlanTier, UserRole, String) -> Unit,
    onNotify: (String) -> Unit,
    shortReportsState: UiState<List<com.example.data.ShortReportDoc>> = UiState.Success(emptyList()),
    auditLogsState: UiState<List<com.example.data.AuditLogEntry>> = UiState.Success(emptyList()),
    onSetShortVisibility: ((String, String) -> Unit)? = null,
    onResolveShortReport: ((reportId: String, shortId: String, hideShortToo: Boolean) -> Unit)? = null,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("نظرة عامة", "التحليلات والترند", "مولد الأكواد", "المحتوى", "المسابقات", "المكتبة/Shorts", "الأسئلة والدعم", "المجموعات", "الطلاب")

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = Color.Transparent,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(NavyDeep, QimmaPrimaryDeep))),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("owner_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "استوديو المالك",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        "مركز القيادة الكامل لمنصة القمة",
                        style = MaterialTheme.typography.labelSmall,
                        color = QimmaElectric,
                    )
                }
                AlQimmaBadge(text = "OWNER", containerColor = QimmaGold, contentColor = NavyDeep)
            }
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 12.dp,
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("owner_tab_$idx"),
                )
            }
        }

        when (selectedTab) {
            0 -> OwnerOverviewTab(
                codes = (codesState as? UiState.Success)?.data.orEmpty(),
                users = (usersState as? UiState.Success)?.data.orEmpty(),
                lessons = (lessonsState as? UiState.Success)?.data.orEmpty(),
                exams = (examsState as? UiState.Success)?.data.orEmpty(),
                communities = (communitiesState as? UiState.Success)?.data.orEmpty(),
                announcements = (announcementsState as? UiState.Success)?.data.orEmpty(),
                isBusy = isBusy,
                onSeedCurriculum = onSeedCurriculum,
                onOpenCodeGenerator = { selectedTab = 2 },
                onOpenContent = { selectedTab = 3 },
                onOpenLibraryShorts = { selectedTab = 5 },
                onOpenCommunities = { selectedTab = 7 },
                onCreateAnnouncement = onCreateAnnouncement,
                onDeleteAnnouncement = onDeleteAnnouncement,
            )

            1 -> OwnerAnalyticsTab(
                users = (usersState as? UiState.Success)?.data.orEmpty(),
                codes = (codesState as? UiState.Success)?.data.orEmpty(),
                lessons = (lessonsState as? UiState.Success)?.data.orEmpty(),
                onPublishTrendingLesson = onCreateLesson,
                onNotify = onNotify,
            )

            2 -> OwnerCodeGeneratorTab(
                codesState = codesState,
                lastGeneratedCodes = lastGeneratedCodes,
                isBusy = isBusy,
                onGenerate = onGenerateCodes,
                onClearLastGenerated = onClearLastGeneratedCodes,
                onSetStatus = onSetCodeStatus,
                onDeleteCode = onDeleteCode,
                onNotify = onNotify,
            )

            3 -> OwnerContentTab(
                lessonsState = lessonsState,
                examsState = examsState,
                onCreateLesson = onCreateLesson,
                onDeleteLesson = onDeleteLesson,
                onCreateExam = onCreateExam,
                onUpdateExam = onUpdateExam,
                onDeleteExam = onDeleteExam,
            )

            4 -> OwnerCompetitionsTab(
                competitionsState = competitionsState,
                onCreateCompetition = onCreateCompetition,
                onDeleteCompetition = onDeleteCompetition,
            )

            5 -> OwnerLibraryAndShortsTab(
                libraryState = libraryState,
                shortsState = shortsState,
                onCreateLibrary = onCreateLibrary,
                onDeleteLibrary = onDeleteLibrary,
                onCreateShort = onCreateShort,
                onDeleteShort = onDeleteShort,
                shortReportsState = shortReportsState,
                auditLogsState = auditLogsState,
                onSetShortVisibility = onSetShortVisibility,
                onResolveShortReport = onResolveShortReport,
            )

            6 -> OwnerSupportTab(
                questionsState = teacherQuestionsState,
                ticketsState = supportTicketsState,
                onAnswerQuestion = onAnswerQuestion,
                onReplyTicket = onReplyTicket,
            )

            7 -> OwnerCommunitiesTab(
                communitiesState = communitiesState,
                onCreateCommunity = onCreateCommunity,
                onDeleteCommunity = onDeleteCommunity,
            )

            8 -> OwnerUsersTab(
                usersState = usersState,
                onUpdateUser = onUpdateUser,
            )
        }
    }
}

@Composable
private fun OwnerOverviewTab(
    codes: List<SubscriptionCode>,
    users: List<UserProfile>,
    lessons: List<Lesson>,
    exams: List<Exam>,
    communities: List<Community>,
    announcements: List<Announcement>,
    isBusy: Boolean,
    onSeedCurriculum: () -> Unit,
    onOpenCodeGenerator: () -> Unit,
    onOpenContent: () -> Unit,
    onOpenLibraryShorts: () -> Unit,
    onOpenCommunities: () -> Unit,
    onCreateAnnouncement: (String, String, AnnouncementCategory, GradeScope, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
) {
    var showAddAnn by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                AlQimmaDrawableImage(
                    resId = R.drawable.img_library_banner_1798324065537,
                    contentDescription = "إدارة محتوى القمة",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(NavyDeep.copy(0.32f), NavyDeep.copy(0.90f)))),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        "إحصائيات المنصة الحية",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        "إدارة مركزية متصلة لحظياً بـ Cloud Firestore",
                        style = MaterialTheme.typography.bodySmall,
                        color = QimmaElectric,
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AlQimmaStatTile("الطلاب المسجلون", "${users.size}", Icons.Rounded.People, QimmaElectric, Modifier.weight(1f))
                AlQimmaStatTile("أكواد متاحة", "${codes.count { it.statusEnum == CodeStatus.ACTIVE }}", Icons.Rounded.Key, AccentEmerald, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AlQimmaStatTile("أكواد مستخدمة", "${codes.count { it.statusEnum == CodeStatus.USED }}", Icons.Rounded.Key, AccentViolet, Modifier.weight(1f))
                AlQimmaStatTile("الدروس", "${lessons.size}", Icons.AutoMirrored.Rounded.MenuBook, AccentCyan, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AlQimmaStatTile("الامتحانات", "${exams.size}", Icons.Rounded.Quiz, QimmaPrimary, Modifier.weight(1f))
                AlQimmaStatTile("المجموعات والقنوات", "${communities.size}", Icons.Rounded.Groups, QimmaGold, Modifier.weight(1f))
            }
        }

        item {
            AlQimmaCard(borderColor = QimmaElectric.copy(0.35f)) {
                Text("إجراءات المالك السريعة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                AlQimmaGradientButton(
                    text = "فتح مولد أكواد الاشتراكات",
                    icon = Icons.Rounded.Key,
                    goldAccent = true,
                    onClick = onOpenCodeGenerator,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AlQimmaGradientButton(
                        text = "الدروس والامتحانات",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        onClick = onOpenContent,
                        modifier = Modifier.weight(1f),
                    )
                    AlQimmaGradientButton(
                        text = "الريلز والمكتبة",
                        icon = Icons.Rounded.VideoLibrary,
                        onClick = onOpenLibraryShorts,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AlQimmaGradientButton(
                        text = "القنوات والمجموعات",
                        icon = Icons.Rounded.Groups,
                        onClick = onOpenCommunities,
                        modifier = Modifier.weight(1f),
                    )
                    AlQimmaGradientButton(
                        text = "نشر إعلان",
                        icon = Icons.Rounded.Campaign,
                        onClick = { showAddAnn = true },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                AlQimmaGradientButton(
                    text = if (isBusy) "جاري تجهيز المحتوى..." else "تجهيز المنهج المصري الأساسي (بنقرة واحدة)",
                    icon = Icons.Rounded.AutoAwesome,
                    enabled = !isBusy,
                    onClick = onSeedCurriculum,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seed_curriculum_button"),
                )
            }
        }

        item { Text("الإعلانات والبث المباشر (${announcements.size})", style = MaterialTheme.typography.titleMedium) }
        items(announcements, key = { it.id }) { ann ->
            AlQimmaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AlQimmaBadge(text = ann.categoryEnum.labelAr)
                        Spacer(Modifier.height(4.dp))
                        Text(ann.title, style = MaterialTheme.typography.titleSmall)
                        Text(ann.body, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "حذف الإعلان", tint = StatusDangerDark)
                    }
                }
            }
        }
    }

    if (showAddAnn) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var link by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(AnnouncementCategory.ANNOUNCEMENT) }
        var grade by remember { mutableStateOf(GradeScope.ALL) }

        AlertDialog(
            onDismissRequest = { showAddAnn = false },
            title = { Text("نشر إعلان / بث مباشر") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AnnouncementCategory.entries) { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c.labelAr) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("التفاصيل") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("رابط البث/الصفحة (اختياري)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GradeScope.entries) { g -> FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g.labelAr) }) }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank() && body.isNotBlank(),
                    onClick = {
                        onCreateAnnouncement(title, body, cat, grade, link)
                        showAddAnn = false
                    },
                ) { Text("نشر") }
            },
            dismissButton = { TextButton(onClick = { showAddAnn = false }) { Text("إلغاء") } },
        )
    }
}
