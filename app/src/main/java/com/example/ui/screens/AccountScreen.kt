package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.EGYPTIAN_SUBJECTS
import com.example.data.EgyptLocations
import com.example.data.ExamAttempt
import com.example.data.Grade
import com.example.data.LeaderboardEntry
import com.example.data.LocalAccountMeta
import com.example.data.OWNER_USERNAME
import com.example.data.OfflineMediaManager
import com.example.data.StudentLocation
import com.example.data.StudyTask
import com.example.data.TaskPriority
import com.example.data.Track
import com.example.data.UserProfile
import com.example.data.VerificationStatus
import com.example.data.engine.AcademicProfile
import com.example.data.engine.EducationalIdentityEngine
import com.example.ui.components.AcademicSelectorsBlock
import com.example.ui.components.AccountVerificationDialog
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaSectionHeader
import com.example.ui.components.AlQimmaXpRing
import com.example.ui.components.CreatorSubmissionSheet
import com.example.ui.components.EgyptLocationPicker
import com.example.ui.components.StudentAchievement
import com.example.ui.components.VerifiedHandleBadge
import com.example.ui.components.accentTextColor
import com.example.ui.components.computeAchievements
import com.example.ui.components.computeStudentLevel
import com.example.ui.theme.AccentBronze
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusSuccessDark

@Composable
fun AccountScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    previewAsStudent: Boolean,
    darkTheme: Boolean,
    tasksState: UiState<List<StudyTask>>,
    attemptsState: UiState<List<ExamAttempt>> = UiState.Success(emptyList()),
    leaderboardState: UiState<List<LeaderboardEntry>>,
    onToggleTheme: (Boolean) -> Unit,
    onTogglePreviewAsStudent: (Boolean) -> Unit,
    onUpdateProfile: (String, Grade, Track, String) -> Unit,
    onOpenRedeemCode: () -> Unit,
    onOpenOwnerDashboard: () -> Unit,
    onOpenParentMode: () -> Unit,
    onOpenSupport: () -> Unit,
    onAddTask: (String, String, String, TaskPriority) -> Unit,
    onToggleTask: (String, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: (() -> Unit)? = null,
    localMeta: LocalAccountMeta = LocalAccountMeta(),
    onSaveMeta: (LocalAccountMeta) -> Unit = {},
    academicProfile: AcademicProfile? = null,
    onUpdateAcademicProfile: ((AcademicProfile) -> Unit)? = null,
    onOpenPlans: () -> Unit = onOpenRedeemCode,
    onOpenOfflineHub: () -> Unit = {},
    onLocationSaved: (StudentLocation) -> Unit = {},
) {
    val context = LocalContext.current
    val resolvedAcademicProfile = remember(academicProfile, profile?.grade, profile?.track, localMeta.system, localMeta.baccalaureateTrack, localMeta.selectedBacElective) {
        val base = academicProfile ?: AcademicProfile(
            accountKey = profile?.userId?.ifBlank { localMeta.username } ?: "default",
            system = localMeta.system,
            grade = profile?.gradeEnum ?: Grade.THIRD,
            track = profile?.trackEnum ?: Track.SCIENCE,
            bacTrack = localMeta.baccalaureateTrack,
            bacElective = localMeta.selectedBacElective,
        )
        EducationalIdentityEngine.normalizeProfile(base)
    }
    val realAcademicBadge = remember(resolvedAcademicProfile) {
        EducationalIdentityEngine.formatAcademicBadgeAr(resolvedAcademicProfile)
    }
    var tab by remember { mutableIntStateOf(0) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showAddTask by remember { mutableStateOf(false) }
    var showVerificationDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCreatorSheet by remember { mutableStateOf(false) }
    val hasPro = profile?.hasProAccess == true
    val accountIdForCreator = profile?.userId?.ifBlank { localMeta.username } ?: localMeta.username

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val levelInfo = remember(profile?.xp) { computeStudentLevel(profile?.xp ?: 0L) }
    val achievements = remember(profile, attempts, tasks) {
        computeAchievements(profile, attempts, tasks)
    }
    val unlockedCount = achievements.count { it.unlocked }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
            listOf("حسابي", "خطة المذاكرة", "المتصدرون").forEachIndexed { idx, label ->
                Tab(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    text = { Text(label, maxLines = 1, fontWeight = if (tab == idx) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        when (tab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Executive Owner Command Profile OR Student Royal Profile Banner
                    item {
                        val showOwnerHero = isAdmin && !previewAsStudent
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                width = if (showOwnerHero || hasPro) 1.5.dp else 1.dp,
                                color = when {
                                    showOwnerHero -> QimmaElectric.copy(alpha = 0.72f)
                                    hasPro -> QimmaGold.copy(alpha = 0.8f)
                                    else -> QimmaElectric.copy(alpha = 0.35f)
                                },
                            ),
                            shadowElevation = if (showOwnerHero || hasPro) 10.dp else 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.linearGradient(
                                        when {
                                            showOwnerHero -> listOf(NavyDeep, QimmaPrimaryDeep, Color(0xFF062C30))
                                            hasPro -> listOf(NavyDeep, QimmaPrimaryDeep, Color(0xFF1F2B56))
                                            else -> listOf(QimmaPrimaryDeep, QimmaPrimary.copy(alpha = 0.92f))
                                        }
                                    )
                                ),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                if (showOwnerHero) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        AlQimmaBadge(
                                            text = "مركز قيادة المالك",
                                            containerColor = QimmaGold,
                                            contentColor = NavyDeep,
                                            icon = Icons.Rounded.AdminPanelSettings,
                                        )
                                        AlQimmaBadge(
                                            text = "صلاحيات كاملة",
                                            containerColor = AccentEmerald.copy(alpha = 0.22f),
                                            contentColor = QimmaElectric,
                                            icon = Icons.Rounded.Verified,
                                        )
                                    }
                                } else if (hasPro) {
                                    Row(
                                        modifier = Modifier.padding(bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        AlQimmaBadge(
                                            text = "مشترك مميز",
                                            containerColor = QimmaGold,
                                            contentColor = NavyDeep,
                                            icon = Icons.Rounded.WorkspacePremium,
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    showOwnerHero -> QimmaElectric.copy(alpha = 0.16f)
                                                    hasPro -> QimmaGold.copy(alpha = 0.18f)
                                                    else -> Color.White.copy(alpha = 0.12f)
                                                }
                                            )
                                            .padding(if (showOwnerHero || hasPro) 3.dp else 0.dp),
                                    ) {
                                        AlQimmaXpRing(
                                            level = levelInfo.level,
                                            progress = levelInfo.progress,
                                            ringSize = 72.dp,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            profile?.displayName?.ifBlank { if (showOwnerHero) "مالك منصة القمة" else "طالب القمة" }
                                                ?: if (showOwnerHero) "مالك منصة القمة" else "طالب القمة",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        VerifiedHandleBadge(
                                            username = localMeta.username.ifBlank { if (isAdmin) OWNER_USERNAME else "student" },
                                            verified = isAdmin || localMeta.verificationStatus == VerificationStatus.VERIFIED,
                                        )
                                        Text(
                                            if (showOwnerHero) "إدارة المحتوى • الاشتراكات • القنوات والمجموعات"
                                            else realAcademicBadge,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(0.88f),
                                            fontWeight = FontWeight.Medium,
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (showOwnerHero) {
                                                AlQimmaBadge(
                                                    text = "المؤسس والمالك",
                                                    containerColor = Color.White.copy(0.14f),
                                                    contentColor = QimmaElectric,
                                                )
                                                AlQimmaBadge(
                                                    text = "مباشر",
                                                    containerColor = AccentEmerald.copy(0.22f),
                                                    contentColor = StatusSuccessDark,
                                                )
                                            } else {
                                                AlQimmaBadge(
                                                    text = levelInfo.titleAr,
                                                    containerColor = Color.White.copy(0.18f),
                                                    contentColor = Color.White,
                                                )
                                                AlQimmaBadge(
                                                    text = profile?.planEnum?.labelAr ?: "مجاني",
                                                    containerColor = if (hasPro) QimmaGold.copy(0.24f) else Color.White.copy(0.14f),
                                                    contentColor = if (hasPro) QimmaGold else Color.White,
                                                    icon = Icons.Rounded.WorkspacePremium,
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                if (showOwnerHero) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        AlQimmaGradientButton(
                                            text = "استوديو المالك",
                                            icon = Icons.Rounded.AdminPanelSettings,
                                            goldAccent = true,
                                            onClick = onOpenOwnerDashboard,
                                            modifier = Modifier
                                                .weight(1.2f)
                                                .testTag("owner_hero_open_studio"),
                                        )
                                        OutlinedButton(
                                            onClick = { onTogglePreviewAsStudent(true) },
                                            border = BorderStroke(1.dp, QimmaElectric.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .weight(0.95f)
                                                .heightIn(min = 48.dp)
                                                .testTag("owner_hero_preview_student"),
                                        ) {
                                            Text("معاينة كطالب", color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = { showEditProfile = true },
                                            border = BorderStroke(1.dp, Color.White.copy(0.32f)),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        ) {
                                            Text("تعديل الحساب", color = Color.White, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = onOpenRedeemCode,
                                            border = BorderStroke(1.dp, Color.White.copy(0.32f)),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        ) {
                                            Text("تجربة كود", color = Color.White, maxLines = 1)
                                        }
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = { showEditProfile = true },
                                            border = BorderStroke(1.dp, Color.White.copy(0.42f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp),
                                        ) {
                                            Text("تعديل البيانات", color = Color.White)
                                        }
                                        AlQimmaGradientButton(
                                            text = "تفعيل كود",
                                            icon = Icons.Rounded.Key,
                                            onClick = onOpenRedeemCode,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("account_redeem_button"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Dynamic Achievements Showcase
                    item {
                        AlQimmaSectionHeader(
                            title = "أوسمة القمة ($unlockedCount/${achievements.size})",
                            subtitle = "تُفتح تلقائياً مع تقدمك في الدروس والامتحانات",
                        )
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            achievements.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowItems.forEach { badge ->
                                        AchievementTile(badge = badge, modifier = Modifier.weight(1f))
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Subject Mastery Breakdown (real exam attempts grouped by subject)
                    if (attempts.isNotEmpty()) {
                        item {
                            val masteryBySubject = remember(attempts) {
                                attempts.groupBy { it.subject.ifBlank { "مادة أخرى" } }
                                    .map { (subj, list) ->
                                        Triple(subj, list.map { it.percent }.average().toInt(), list.size)
                                    }
                                    .sortedByDescending { it.second }
                            }
                            AlQimmaCard(borderColor = QimmaElectric.copy(alpha = 0.35f)) {
                                AlQimmaSectionHeader(
                                    title = "تحليل مستواك في المواد",
                                    subtitle = "مبني على نتائجك الحقيقية في ${attempts.size} اختبار",
                                )
                                Spacer(Modifier.height(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    masteryBySubject.forEach { (subj, avg, count) ->
                                        val barColor = when {
                                            avg >= 80 -> AccentEmerald
                                            avg >= 60 -> QimmaGold
                                            else -> QimmaPrimary
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    "$subj ($count)",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Text(
                                                    "$avg%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = barColor,
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { (avg / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                                    .clip(RoundedCornerShape(100.dp)),
                                                color = barColor,
                                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isAdmin) {
                        item {
                            AlQimmaCard(
                                borderColor = QimmaElectric.copy(0.45f),
                                onClick = onOpenOwnerDashboard,
                                modifier = Modifier.testTag("account_owner_dashboard_card"),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(QimmaPrimaryDeep),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(24.dp))
                                        }
                                        Column {
                                            Text("لوحة تحكم المالك", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("مولد أكواد الاشتراكات، الدروس، الامتحانات، المجموعات والطلاب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    AlQimmaBadge(text = "فتح", containerColor = QimmaPrimary, contentColor = Color.White)
                                }
                            }
                        }
                        item {
                            AlQimmaCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("معاينة التطبيق كطالب", style = MaterialTheme.typography.titleSmall)
                                        Text("إخفاء أزرار المالك مؤقتاً لتجربة واجهة الطالب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(checked = previewAsStudent, onCheckedChange = onTogglePreviewAsStudent)
                                }
                            }
                        }
                    }

                    item {
                        AlQimmaCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(
                                        if (darkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                        contentDescription = null,
                                        tint = accentTextColor(),
                                    )
                                    Text(if (darkTheme) "الوضع الداكن (زمردي داكن)" else "الوضع الفاتح", style = MaterialTheme.typography.titleSmall)
                                }
                                Switch(checked = darkTheme, onCheckedChange = onToggleTheme)
                            }
                        }
                    }

                    item {
                        AlQimmaCard(
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            onClick = { showCreatorSheet = true },
                            modifier = Modifier.testTag("account_creator_program_card"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Rounded.MovieCreation, contentDescription = null, tint = AccentViolet)
                                Column(Modifier.weight(1f)) {
                                    Text("كن صانع محتوى في القمة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "ارفع ريلز تعليمية باسمك واحصل على شارة التوثيق",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AlQimmaBadge(
                                    text = "ارفع ريل",
                                    containerColor = AccentViolet.copy(0.16f),
                                    contentColor = AccentViolet,
                                )
                            }
                        }
                    }

                    item {
                        val offlineSize = remember { OfflineMediaManager.totalOfflineStorageLabel(context) }
                        val dataSaverOn = remember { OfflineMediaManager.isDataSaverEnabled(context) }
                        AlQimmaCard(
                            borderColor = AccentEmerald.copy(alpha = 0.45f),
                            onClick = onOpenOfflineHub,
                            modifier = Modifier.testTag("account_offline_hub_card"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = AccentEmerald)
                                Column(Modifier.weight(1f)) {
                                    Text("المحفوظات أوفلاين وتوفير الباقة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "المساحة داخل التطبيق: $offlineSize • وضع توفير الباقة: ${if (dataSaverOn) "مفعّل" else "إيقاف"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AlQimmaBadge(
                                    text = "إدارة",
                                    containerColor = AccentEmerald.copy(0.2f),
                                    contentColor = AccentEmerald,
                                )
                            }
                        }
                    }

                    item {
                        AlQimmaCard(
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            onClick = onOpenPlans,
                            modifier = Modifier.testTag("account_plans_card"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = QimmaPrimary)
                                Column(Modifier.weight(1f)) {
                                    Text("خطط الاشتراك والتواصل عبر تليجرام", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("استعرض باقات القمة VIP وتواصل للتفعيل الفوري", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                AlQimmaBadge(text = "الخطط", containerColor = QimmaPrimary.copy(0.16f), contentColor = QimmaPrimary)
                            }
                        }
                    }

                    item {
                        val isVerified = isAdmin || localMeta.verificationStatus == VerificationStatus.VERIFIED
                        AlQimmaCard(
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            onClick = { showVerificationDialog = true },
                            modifier = Modifier.testTag("account_verification_card"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = if (isVerified) QimmaGold else accentTextColor(),
                                )
                                Column(Modifier.weight(1f)) {
                                    Text("توثيق الحساب (@username)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (isVerified) "حسابك موثّق بالشارة الذهبية" else "اطلب توثيق اسم المستخدم الخاص بك",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AlQimmaBadge(
                                    text = if (isVerified) "موثّق" else localMeta.verificationStatus.labelAr,
                                    containerColor = if (isVerified) QimmaGold.copy(0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (isVerified) QimmaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    item {
                        AlQimmaCard(onClick = onOpenParentMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = AccentCyan)
                                Column(Modifier.weight(1f)) {
                                    Text("وضع ولي الأمر ومشاركة التقرير", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("ملخص مستوى الطالب ودرجات الامتحانات والمهام", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    item {
                        AlQimmaCard(onClick = onOpenSupport) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = accentTextColor())
                                Column(Modifier.weight(1f)) {
                                    Text("اسأل المعلم والدعم الفني", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("أرسل سؤالك أو افتح تذكرة دعم وتابع الرد فوراً", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("sign_out_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تسجيل الخروج (تبقى بياناتك محفوظة)")
                        }
                    }

                    if (onDeleteAccount != null) {
                        item {
                            TextButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("delete_account_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "حذف الحساب وبياناته نهائياً",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                val doneCount = tasks.count { it.completed }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (tasks.isNotEmpty()) {
                        item {
                            AlQimmaCard(borderColor = AccentEmerald.copy(0.4f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("نسبة إنجاز خطتك", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    AlQimmaBadge(
                                        text = "$doneCount / ${tasks.size}",
                                        containerColor = AccentEmerald.copy(0.18f),
                                        contentColor = AccentEmerald,
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { doneCount.toFloat() / tasks.size.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(100.dp)),
                                    color = AccentEmerald,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                )
                            }
                        }
                    }
                    item {
                        AlQimmaGradientButton(
                            text = "إضافة مهمة مذاكرة جديدة",
                            icon = Icons.Rounded.Add,
                            onClick = { showAddTask = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (tasks.isEmpty()) {
                        item {
                            AlQimmaEmptyState(
                                title = "خطتك فاضية حالياً",
                                message = "نظّم يومك وأضف الدروس والمراجعات اللي ناوي تخلصها.",
                            )
                        }
                    } else {
                        items(tasks, key = { it.id }) { task ->
                            AlQimmaCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    IconButton(onClick = { onToggleTask(task.id, !task.completed) }) {
                                        Icon(
                                            imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "تبديل الحالة",
                                            tint = if (task.completed) StatusSuccessDark else accentTextColor(),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${task.subject} • ${task.dueLabel} • أولوية ${task.priorityEnum.labelAr}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteTask(task.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف المهمة", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                val leaders = (leaderboardState as? UiState.Success)?.data.orEmpty()
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (leaders.isEmpty()) {
                        item {
                            AlQimmaEmptyState(
                                title = "دوري المتفوقين",
                                message = "أكمل دروسك وحل الامتحانات لتتصدر قائمة أبطال القمة!",
                                icon = Icons.Rounded.EmojiEvents,
                            )
                        }
                    } else {
                        if (leaders.size >= 2) {
                            item {
                                PodiumCard(
                                    entries = leaders.take(3).map { Triple(it.displayName, "${it.xp} XP", "${it.streakDays} يوم") },
                                )
                            }
                        }
                        itemsIndexed(leaders, key = { _, item -> item.id }) { idx, entry ->
                            val medalColor = when (idx) {
                                0 -> QimmaGold
                                1 -> AccentSilver
                                2 -> AccentBronze
                                else -> QimmaElectric
                            }
                            AlQimmaCard(borderColor = if (idx < 3) medalColor.copy(0.45f) else MaterialTheme.colorScheme.outlineVariant) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(medalColor.copy(0.18f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("${idx + 1}", style = MaterialTheme.typography.titleMedium, color = medalColor, fontWeight = FontWeight.Bold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${Grade.safeParse(entry.grade).labelAr} • ${Track.safeParse(entry.track).labelAr}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    AlQimmaBadge(
                                        text = "${entry.xp} XP",
                                        containerColor = QimmaGold.copy(0.18f),
                                        contentColor = QimmaGold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditProfile && profile != null) {
        EditProfileDialog(
            profile = profile,
            initialAcademicProfile = resolvedAcademicProfile,
            onDismiss = { showEditProfile = false },
            onSave = { name, updatedAcademic, school, loc ->
                val cleanAcademic = EducationalIdentityEngine.saveProfile(context, updatedAcademic)
                onUpdateProfile(name, cleanAcademic.grade, cleanAcademic.track, school)
                onSaveMeta(
                    localMeta.copy(
                        system = cleanAcademic.system,
                        baccalaureateTrack = cleanAcademic.bacTrack,
                        selectedBacElective = cleanAcademic.bacElective,
                        onboardingCompleted = true,
                    )
                )
                onUpdateAcademicProfile?.invoke(cleanAcademic)
                onLocationSaved(loc)
                showEditProfile = false
            },
        )
    }

    if (showAddTask) {
        AddStudyTaskDialog(
            onDismiss = { showAddTask = false },
            onAdd = { title, subj, due, priority ->
                onAddTask(title, subj, due, priority)
                showAddTask = false
            },
        )
    }

    if (showVerificationDialog) {
        val currentStatus = if (isAdmin) VerificationStatus.VERIFIED else localMeta.verificationStatus
        val currentHandle = localMeta.username.ifBlank { if (isAdmin) OWNER_USERNAME else "student" }
        AccountVerificationDialog(
            currentStatus = currentStatus,
            username = currentHandle,
            displayName = profile?.displayName?.ifBlank { "طالب القمة" } ?: "طالب القمة",
            gradeLabel = realAcademicBadge,
            onSubmit = { handle, note ->
                onSaveMeta(
                    localMeta.copy(
                        username = handle,
                        verificationStatus = if (isAdmin) VerificationStatus.VERIFIED else VerificationStatus.PENDING,
                        verificationNote = note,
                    )
                )
            },
            onDismiss = { showVerificationDialog = false },
        )
    }

    if (showDeleteConfirm && onDeleteAccount != null) {
        DeleteAccountConfirmDialog(
            onConfirm = {
                showDeleteConfirm = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }

    if (showCreatorSheet) {
        CreatorSubmissionSheet(
            creatorId = accountIdForCreator,
            creatorName = profile?.displayName?.ifBlank { "طالب القمة" } ?: "طالب القمة",
            creatorUsername = localMeta.username.ifBlank { if (isAdmin) OWNER_USERNAME else "student" },
            onDismiss = { showCreatorSheet = false },
            onSubmitted = { },
        )
    }
}

@Composable
private fun AchievementTile(badge: StudentAchievement, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.alpha(if (badge.unlocked) 1f else 0.6f),
        shape = RoundedCornerShape(16.dp),
        color = if (badge.unlocked) badge.accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (badge.unlocked) badge.accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badge.accent.copy(alpha = if (badge.unlocked) 0.24f else 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (badge.unlocked) badge.icon else Icons.Rounded.Lock,
                    contentDescription = badge.title,
                    tint = if (badge.unlocked) badge.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = badge.progressText,
                style = MaterialTheme.typography.labelSmall,
                color = if (badge.unlocked) badge.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DeleteAccountConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تأكيد حذف الحساب", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.ExtraBold) },
        text = {
            Text(
                "سيتم حذف حسابك وكل مهامك وسجل امتحاناتك نهائياً من هذا الجهاز ولا يمكن التراجع. أما تسجيل الخروج العادي فيحفظ كل بياناتك لتعود لها بكلمة سرك لاحقاً.",
                style = MaterialTheme.typography.bodySmall,
            )
        },
        confirmButton = {
            OutlinedButton(
                onClick = onConfirm,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_delete_account_button"),
            ) {
                Text("حذف نهائي", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}

@Composable
fun RedeemCodeDialog(
    onDismiss: () -> Unit,
    onRedeem: (String) -> Unit,
) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تفعيل كود الاشتراك") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "أدخل كود الاشتراك الذي حصلت عليه من إدارة منصة القمة أو الأدمن:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    placeholder = { Text("QM-XXXX-XXXX") },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("redeem_code_input"),
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
        confirmButton = {
            AlQimmaGradientButton(
                text = "تفعيل الآن",
                goldAccent = true,
                enabled = code.trim().length >= 4,
                onClick = {
                    onRedeem(code.trim())
                    onDismiss()
                },
                modifier = Modifier.testTag("confirm_redeem_button"),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    initialAcademicProfile: AcademicProfile,
    onDismiss: () -> Unit,
    onSave: (String, AcademicProfile, String, StudentLocation) -> Unit,
) {
    val context = LocalContext.current
    val ownerKey = profile.userId.ifBlank { profile.id }.ifBlank { "default" }
    var name by remember { mutableStateOf(profile.displayName) }
    var location by remember(ownerKey) { mutableStateOf(EgyptLocations.loadLocation(context, ownerKey)) }
    var system by remember(initialAcademicProfile) { mutableStateOf(initialAcademicProfile.system) }
    var grade by remember(initialAcademicProfile) { mutableStateOf(initialAcademicProfile.grade) }
    var track by remember(initialAcademicProfile) { mutableStateOf(initialAcademicProfile.track) }
    var bacTrack by remember(initialAcademicProfile) { mutableStateOf(initialAcademicProfile.bacTrack) }
    var bacElective by remember(initialAcademicProfile) {
        mutableStateOf(
            initialAcademicProfile.bacElective.ifBlank {
                initialAcademicProfile.bacTrack.electiveChoices.firstOrNull().orEmpty()
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل بيانات الطالب والمسار", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                AcademicSelectorsBlock(
                    system = system,
                    grade = grade,
                    track = track,
                    bacTrack = bacTrack,
                    bacElective = bacElective,
                    onSystemChange = { system = it },
                    onGradeChange = { grade = it },
                    onTrackChange = { track = it },
                    onBacTrackChange = { newTrack ->
                        bacTrack = newTrack
                        bacElective = newTrack.electiveChoices.firstOrNull().orEmpty()
                    },
                    onBacElectiveChange = { bacElective = it },
                )
                EgyptLocationPicker(
                    location = location,
                    onLocationChange = { location = it },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val savedSchool = location.toSchoolStorageString().ifBlank { profile.school }
                    if (location.governorate.isNotBlank() || location.schoolName.isNotBlank()) {
                        EgyptLocations.saveLocation(context, ownerKey, location)
                    }
                    val updatedAcademic = EducationalIdentityEngine.normalizeProfile(
                        initialAcademicProfile.copy(
                            accountKey = ownerKey,
                            system = system,
                            grade = grade,
                            track = track,
                            bacTrack = bacTrack,
                            bacElective = bacElective,
                        )
                    )
                    onSave(name.trim().ifBlank { profile.displayName }, updatedAcademic, savedSchool, location)
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("حفظ", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إلغاء") }
        },
    )
}

@Composable
private fun AddStudyTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, TaskPriority) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
    var due by remember { mutableStateOf("اليوم 8:00 م") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("مهمة مذاكرة جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان المهمة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("الموعد") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EGYPTIAN_SUBJECTS.take(6)) { s ->
                        FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.labelAr) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onAdd(title, subject, due, priority) },
            ) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}
