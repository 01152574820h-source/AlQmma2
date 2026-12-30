package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.UiState
import com.example.data.Announcement
import com.example.data.CodeStatus
import com.example.data.Community
import com.example.data.CommunityLinkGuard
import com.example.data.CommunityMessage
import com.example.data.Competition
import com.example.data.CompetitionRanking
import com.example.data.CurriculumSeed
import com.example.data.EgyptLocations
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.GuestProfile
import com.example.data.LeaderboardEntry
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.LocalAccountMeta
import com.example.data.LocalSocialStore
import com.example.data.NibrasAiViewModel
import com.example.data.PlanTier
import com.example.data.SmartLearningStores
import com.example.data.StudentLocation
import com.example.data.StudyShort
import com.example.data.StudyTask
import com.example.data.SubscriptionCode
import com.example.data.SupportTicket
import com.example.data.TaskPriority
import com.example.data.TeacherQuestion
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.VerificationStatus
import com.example.data.WatchAndDownloadStore
import com.example.data.engine.AcademicProfile
import com.example.data.engine.EducationalIdentityEngine
import com.example.data.openTelegramSupport
import com.example.ui.components.SubscriptionPlansSheet
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.QimmaGold
import java.security.SecureRandom
import java.util.UUID

/**
 * Full-featured Email/Username + Password student & local Owner Studio experience.
 * Unlocks REAL Nibras AI (via Firebase AI Logic + App Check), auto-joined Egypt
 * School/District/Governorate groups, Offline Hub, endless Shorts, and the Owner
 * Studio dashboard when signed in as the verified local owner (`@Hamo` + `OWNER_ACCESS_CODE`).
 */
@Composable
fun GuestModeContent(
    selectedTab: Int,
    toolsInitialTab: Int?,
    showParentMode: Boolean,
    guestProfile: GuestProfile,
    darkTheme: Boolean,
    onUpdateGuest: (GuestProfile) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onSelectTab: (Int) -> Unit,
    onSetToolsTab: (Int?) -> Unit,
    onSetParentMode: (Boolean) -> Unit,
    onExitToLogin: () -> Unit,
    onNotify: (String) -> Unit,
    showPlansSheet: Boolean,
    onSetPlansSheet: (Boolean) -> Unit,
    showCompetitions: Boolean = false,
    onSetCompetitions: (Boolean) -> Unit = {},
    showOwnerDashboard: Boolean = false,
    onSetOwnerDashboard: (Boolean) -> Unit = {},
    showOfflineHub: Boolean = false,
    onSetOfflineHub: (Boolean) -> Unit = {},
    onDeleteAccount: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val accountId = guestProfile.accountId
    val isLocalOwner = guestProfile.isLocalOwner
    val aiVm: NibrasAiViewModel = viewModel(key = "nibras_$accountId")

    val localLessons = remember { mutableStateListOf<Lesson>().apply { addAll(CurriculumSeed.localBundledLessons()) } }
    val localExams = remember { mutableStateListOf<Exam>().apply { addAll(CurriculumSeed.localBundledExams()) } }
    val localCompetitions = remember { mutableStateListOf<Competition>().apply { addAll(CurriculumSeed.localBundledCompetitions()) } }
    val localShorts = remember { mutableStateListOf<StudyShort>().apply { addAll(CurriculumSeed.localBundledShorts()) } }
    val localLibrary = remember { mutableStateListOf<LibraryItem>().apply { addAll(CurriculumSeed.localBundledLibrary()) } }
    val localAnnouncements = remember { mutableStateListOf<Announcement>().apply { addAll(CurriculumSeed.localBundledAnnouncements()) } }
    val localCommunities = remember { mutableStateListOf<Community>().apply { addAll(CurriculumSeed.localBundledCommunities()) } }
    val localCodes = remember { mutableStateListOf<SubscriptionCode>() }
    val localUsers = remember(guestProfile) { mutableStateListOf(guestProfile.toUserProfile()) }
    val localTeacherQuestions = remember { mutableStateListOf<TeacherQuestion>() }
    val localSupportTickets = remember { mutableStateListOf<SupportTicket>() }
    var lastGeneratedCodes by remember { mutableStateOf<List<String>>(emptyList()) }

    val localTasks = remember(accountId) {
        mutableStateListOf<StudyTask>().apply {
            addAll(LocalSocialStore.loadLocalTasks(context, accountId))
        }
    }
    val localAttempts = remember(accountId) {
        mutableStateListOf<ExamAttempt>().apply {
            addAll(LocalSocialStore.loadLocalAttempts(context, accountId))
        }
    }
    val localRankings = remember(accountId) { mutableStateListOf<CompetitionRanking>() }
    var studentLocation by remember(accountId) {
        val saved = EgyptLocations.loadLocation(context, accountId)
        mutableStateOf(
            if (saved.governorate.isNotBlank() || saved.schoolName.isNotBlank()) saved
            else StudentLocation(
                governorate = guestProfile.governorate,
                district = guestProfile.district,
                schoolName = if (guestProfile.governorate.isBlank()) guestProfile.school else "",
            )
        )
    }

    var activeExam by remember { mutableStateOf<Exam?>(null) }
    var activeLesson by remember { mutableStateOf<Lesson?>(null) }
    var activeCommunity by remember { mutableStateOf<Community?>(null) }
    var chatMessages by remember { mutableStateOf<List<CommunityMessage>>(emptyList()) }
    var showMistakesBank by remember { mutableStateOf(false) }
    var showTrendingFeed by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var showIntelligence by remember { mutableStateOf(false) }
    var showQuranAzkar by remember { mutableStateOf(false) }
    var academicProfile by remember(accountId, guestProfile.system, guestProfile.grade, guestProfile.track, guestProfile.baccalaureateTrack, guestProfile.selectedBacElective) {
        mutableStateOf(
            EducationalIdentityEngine.loadProfile(
                context = context,
                accountKey = accountId,
                fallback = AcademicProfile(
                    accountKey = accountId,
                    system = guestProfile.system,
                    grade = guestProfile.grade,
                    track = guestProfile.track,
                    bacTrack = guestProfile.baccalaureateTrack,
                    bacElective = guestProfile.selectedBacElective,
                ),
            )
        )
    }

    val asUserProfile = remember(guestProfile) { guestProfile.toUserProfile() }
    val localMeta = remember(guestProfile) {
        LocalAccountMeta(
            username = guestProfile.username,
            system = guestProfile.system,
            baccalaureateTrack = guestProfile.baccalaureateTrack,
            selectedBacElective = guestProfile.selectedBacElective,
            verificationStatus = if (isLocalOwner) VerificationStatus.VERIFIED else VerificationStatus.NONE,
        )
    }
    val mergedCommunities = remember(studentLocation, guestProfile.grade, localCommunities.size) {
        val locGroups = EgyptLocations.buildLocalGroups(studentLocation, guestProfile.grade)
        val locIds = locGroups.map { it.id }.toSet()
        locGroups + localCommunities.filterNot { it.id in locIds }
    }

    val localLeaderboard = remember(guestProfile, localAttempts.size) {
        listOf(
            LeaderboardEntry(
                id = accountId,
                userId = accountId,
                displayName = "${guestProfile.displayName} (أنت)",
                grade = guestProfile.grade.name,
                track = guestProfile.track.name,
                xp = guestProfile.xp,
                streakDays = 1L,
            )
        )
    }

    val hasOverlay = toolsInitialTab != null ||
        showParentMode ||
        showCompetitions ||
        showMistakesBank ||
        showTrendingFeed ||
        showOfflineHub ||
        showGlobalSearch ||
        showIntelligence ||
        showQuranAzkar ||
        (showOwnerDashboard && isLocalOwner)

    BackHandler(enabled = !hasOverlay && selectedTab != 0) {
        onSelectTab(0)
    }

    if (showOwnerDashboard && isLocalOwner) {
        OwnerDashboardScreen(
            codesState = UiState.Success(localCodes.toList()),
            usersState = UiState.Success(localUsers.toList()),
            lessonsState = UiState.Success(localLessons.toList()),
            examsState = UiState.Success(localExams.toList()),
            communitiesState = UiState.Success(mergedCommunities),
            announcementsState = UiState.Success(localAnnouncements.toList()),
            competitionsState = UiState.Success(localCompetitions.toList()),
            libraryState = UiState.Success(localLibrary.toList()),
            shortsState = UiState.Success(localShorts.toList()),
            teacherQuestionsState = UiState.Success(localTeacherQuestions.toList()),
            supportTicketsState = UiState.Success(localSupportTickets.toList()),
            lastGeneratedCodes = lastGeneratedCodes,
            isBusy = false,
            onBack = { onSetOwnerDashboard(false) },
            onSeedCurriculum = {
                if (localLessons.isEmpty()) localLessons.addAll(CurriculumSeed.localBundledLessons())
                if (localExams.isEmpty()) localExams.addAll(CurriculumSeed.localBundledExams())
                onNotify("تم تجهيز المنهج المحلي الكامل داخل استوديو المالك!")
            },
            onGenerateCodes = { prefix, count, tier, days, scope, subj, batch, note ->
                val rnd = SecureRandom()
                val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
                val safePrefix = prefix.trim().uppercase().ifBlank { "QM" }.take(6)
                val created = (1..count.coerceIn(1, 50)).map {
                    val codeStr = "$safePrefix-" + (1..4).map { alphabet[rnd.nextInt(alphabet.length)] }.joinToString("") +
                        "-" + (1..4).map { alphabet[rnd.nextInt(alphabet.length)] }.joinToString("")
                    val subCode = SubscriptionCode(
                        id = codeStr,
                        code = codeStr,
                        planTier = tier.name,
                        durationDays = days.toLong(),
                        subjectScope = subj,
                        gradeScope = scope.name,
                        status = CodeStatus.ACTIVE.name,
                        batchName = batch,
                        note = note,
                    )
                    localCodes.add(0, subCode)
                    codeStr
                }
                lastGeneratedCodes = created
                onNotify("تم توليد ${created.size} كود محلياً (لتفعيلها سحابياً ادخل بـ Google).")
            },
            onClearLastGeneratedCodes = { lastGeneratedCodes = emptyList() },
            onSetCodeStatus = { id, status ->
                val i = localCodes.indexOfFirst { it.id == id }
                if (i >= 0) localCodes[i] = localCodes[i].copy(status = status.name)
            },
            onDeleteCode = { id -> localCodes.removeAll { it.id == id } },
            onCreateLesson = { title, subj, unit, teacher, grade, track, mins, url, summary, access ->
                localLessons.add(
                    0,
                    Lesson(
                        id = "owner_l_${UUID.randomUUID()}",
                        title = title,
                        subject = subj,
                        unitName = unit,
                        teacherName = teacher,
                        grade = grade.name,
                        track = track.name,
                        durationMinutes = mins.toLong(),
                        videoUrl = url,
                        summary = summary,
                        accessLevel = access.name,
                    ),
                )
                onNotify("تمت إضافة الدرس «$title» إلى المنصة!")
            },
            onDeleteLesson = { id -> localLessons.removeAll { it.id == id } },
            onCreateExam = { title, subj, grade, track, mins, access, qs ->
                localExams.add(
                    0,
                    Exam(
                        id = "owner_e_${UUID.randomUUID()}",
                        title = title,
                        subject = subj,
                        grade = grade.name,
                        track = track.name,
                        durationMinutes = mins.toLong(),
                        accessLevel = access.name,
                        questions = qs,
                    ),
                )
                onNotify("تم إنشاء الامتحان «$title» بنجاح!")
            },
            onUpdateExam = { id, title, subj, grade, track, mins, access, qs ->
                val i = localExams.indexOfFirst { it.id == id }
                if (i >= 0) {
                    localExams[i] = localExams[i].copy(
                        title = title,
                        subject = subj,
                        grade = grade.name,
                        track = track.name,
                        durationMinutes = mins.toLong(),
                        accessLevel = access.name,
                        questions = qs,
                    )
                }
            },
            onDeleteExam = { id -> localExams.removeAll { it.id == id } },
            onCreateCommunity = { name, desc, type, scope, subj, notice, access, allowLinks ->
                localCommunities.add(
                    0,
                    Community(
                        id = "owner_c_${UUID.randomUUID()}",
                        name = name,
                        description = desc,
                        communityType = type.name,
                        grade = scope.name,
                        subject = subj,
                        pinnedNotice = notice,
                        accessLevel = access.name,
                        allowLinks = allowLinks,
                    ),
                )
            },
            onDeleteCommunity = { id -> localCommunities.removeAll { it.id == id } },
            onCreateAnnouncement = { title, body, cat, scope, linkUrl ->
                localAnnouncements.add(
                    0,
                    Announcement(
                        id = "owner_a_${UUID.randomUUID()}",
                        title = title,
                        body = body,
                        category = cat.name,
                        grade = scope.name,
                        linkUrl = linkUrl,
                    ),
                )
            },
            onDeleteAnnouncement = { id -> localAnnouncements.removeAll { it.id == id } },
            onCreateCompetition = { title, subj, scope, track, mins, prize, status, qs ->
                localCompetitions.add(
                    0,
                    Competition(
                        id = "owner_comp_${UUID.randomUUID()}",
                        title = title,
                        subject = subj,
                        grade = scope.name,
                        track = track.name,
                        durationMinutes = mins.toLong(),
                        prizeBadge = prize,
                        status = status.name,
                        questionCount = qs.size.toLong(),
                        questions = qs,
                    ),
                )
            },
            onDeleteCompetition = { id -> localCompetitions.removeAll { it.id == id } },
            onCreateLibrary = { title, subj, scope, teacher, desc, pages, url, access ->
                localLibrary.add(
                    0,
                    LibraryItem(
                        id = "owner_lib_${UUID.randomUUID()}",
                        title = title,
                        subject = subj,
                        grade = scope.name,
                        teacherName = teacher,
                        description = desc,
                        pagesCount = pages.toLong(),
                        pdfUrl = url,
                        accessLevel = access.name,
                    ),
                )
            },
            onDeleteLibrary = { id -> localLibrary.removeAll { it.id == id } },
            onCreateShort = { title, subj, scope, teacher, secs, takeaway, url ->
                localShorts.add(
                    0,
                    StudyShort(
                        id = "owner_s_${UUID.randomUUID()}",
                        title = title,
                        subject = subj,
                        grade = scope.name,
                        teacherName = teacher,
                        durationSec = secs.toLong(),
                        keyTakeaway = takeaway,
                        youtubeUrl = url,
                    ),
                )
            },
            onDeleteShort = { id -> localShorts.removeAll { it.id == id } },
            onAnswerQuestion = { id, reply, by ->
                val i = localTeacherQuestions.indexOfFirst { it.id == id }
                if (i >= 0) localTeacherQuestions[i] = localTeacherQuestions[i].copy(answerText = reply, answeredByName = by, status = "ANSWERED")
            },
            onReplyTicket = { id, reply, resolved ->
                val i = localSupportTickets.indexOfFirst { it.id == id }
                if (i >= 0) localSupportTickets[i] = localSupportTickets[i].copy(adminReply = reply, status = if (resolved) "RESOLVED" else "OPEN")
            },
            onUpdateUser = { id, tier, role, note ->
                val i = localUsers.indexOfFirst { it.id == id }
                if (i >= 0) localUsers[i] = localUsers[i].copy(planTier = tier.name, role = role.name)
                if (note.isNotBlank()) onNotify(note)
            },
            onNotify = onNotify,
        )
    } else if (showOfflineHub) {
        OfflineDownloadsScreen(
            onOpenLesson = { lesson ->
                onSetOfflineHub(false)
                activeLesson = lesson
                onSelectTab(1)
            },
            onBack = { onSetOfflineHub(false) },
        )
    } else if (showMistakesBank) {
        MistakesBankScreen(
            accountKey = accountId,
            onBack = { showMistakesBank = false },
        )
    } else if (showTrendingFeed) {
        LiveYouTubeFeedScreen(
            system = guestProfile.system,
            grade = guestProfile.grade,
            track = guestProfile.track,
            bacTrack = guestProfile.baccalaureateTrack,
            onPlayLessonInApp = { lesson ->
                showTrendingFeed = false
                activeLesson = lesson
                onSelectTab(1)
            },
            onBack = { showTrendingFeed = false },
            onOpenCuratedLessons = {
                showTrendingFeed = false
                onSelectTab(1)
            },
        )
    } else if (showCompetitions) {
        CompetitionsScreen(
            profile = asUserProfile,
            competitionsState = UiState.Success(localCompetitions.toList()),
            rankingsState = UiState.Success(localRankings.sortedByDescending { it.pointsEarned }),
            onSelectCompetitionForRankings = {},
            onSubmitCompetition = { comp, name, grade, correct, total, timeSec, cb ->
                val pct = if (total <= 0) 0L else (correct * 100L) / total
                val points = (correct * 100L + (comp.durationMinutes * 60 - timeSec).coerceAtLeast(0)).coerceAtLeast(correct * 100L)
                val rank = CompetitionRanking(
                    id = UUID.randomUUID().toString(),
                    competitionId = comp.id,
                    userId = accountId,
                    displayName = "$name (@${guestProfile.username})",
                    grade = grade.name,
                    score = correct.toLong(),
                    totalQuestions = total.toLong(),
                    percent = pct,
                    timeTakenSec = timeSec.toLong(),
                    pointsEarned = points,
                )
                localRankings.add(0, rank)
                val updated = guestProfile.copy(xp = guestProfile.xp + 60L)
                LocalSocialStore.saveGuestProfile(context, updated)
                onUpdateGuest(updated)
                onNotify("تم تسجيل نتيجتك في التحدي (+60 XP)!")
                cb(rank)
            },
            onBack = { onSetCompetitions(false) },
        )
    } else if (toolsInitialTab != null) {
        StudyToolsScreen(
            initialTab = toolsInitialTab,
            profile = asUserProfile,
            libraryState = UiState.Success(localLibrary.toList()),
            shortsState = UiState.Success(localShorts.toList()),
            onLikeShort = { shortId ->
                val i = localShorts.indexOfFirst { it.id == shortId }
                if (i >= 0) localShorts[i] = localShorts[i].copy(likesCount = localShorts[i].likesCount + 1)
            },
            onOpenRedeemCode = { onSetPlansSheet(true) },
            onBack = { onSetToolsTab(null) },
            authorName = guestProfile.displayName,
            authorUsername = guestProfile.username,
            authorVerified = isLocalOwner,
            system = guestProfile.system,
            bacTrack = guestProfile.baccalaureateTrack,
            onOpenPlans = { onSetPlansSheet(true) },
            accountKey = accountId,
            onShortWatchedReward = { short ->
                val updated = guestProfile.copy(xp = guestProfile.xp + 10L)
                LocalSocialStore.saveGuestProfile(context, updated)
                onUpdateGuest(updated)
                onNotify("تمت مشاهدة «${short.title}» (+10 XP) ✓")
            },
            onNotify = onNotify,
        )
    } else if (showGlobalSearch) {
        GlobalSearchScreen(
            accountKey = accountId,
            profile = academicProfile,
            lessons = localLessons.toList(),
            exams = localExams.toList(),
            libraryItems = localLibrary.toList(),
            shorts = localShorts.toList(),
            communities = mergedCommunities,
            mistakes = remember(accountId) { SmartLearningStores.loadMistakes(context, accountId) },
            onBack = { showGlobalSearch = false },
            onOpenLesson = { lesson ->
                showGlobalSearch = false
                activeLesson = lesson
                onSelectTab(1)
            },
            onOpenExams = { showGlobalSearch = false; onSelectTab(1) },
            onOpenLibrary = { showGlobalSearch = false; onSetToolsTab(0) },
            onOpenShorts = { showGlobalSearch = false; onSelectTab(5) },
            onOpenCommunities = { showGlobalSearch = false; onSelectTab(3) },
            onOpenMistakes = { showGlobalSearch = false; showMistakesBank = true },
        )
    } else if (showIntelligence) {
        IntelligenceDashboardScreen(
            accountKey = accountId,
            profile = academicProfile,
            lessons = localLessons.toList(),
            watchedLessonIds = remember(accountId) { WatchAndDownloadStore.getWatchedLessonIds(context, accountId) },
            exams = localExams.toList(),
            attempts = localAttempts.toList(),
            libraryItems = localLibrary.toList(),
            shorts = localShorts.toList(),
            mistakes = remember(accountId) { SmartLearningStores.loadMistakes(context, accountId) },
            tasks = localTasks.toList(),
            onUpdateProfile = { academicProfile = it },
            onOpenLesson = { lesson ->
                showIntelligence = false
                activeLesson = lesson
                onSelectTab(1)
            },
            onOpenMistakes = { showIntelligence = false; showMistakesBank = true },
            onOpenExams = { showIntelligence = false; onSelectTab(1) },
            onOpenLibrary = { showIntelligence = false; onSetToolsTab(0) },
            onOpenShorts = { showIntelligence = false; onSelectTab(5) },
            onOpenGlobalSearch = { showIntelligence = false; showGlobalSearch = true },
            onOpenAcademicSetup = { showIntelligence = false; onSelectTab(4) },
            onBack = { showIntelligence = false },
        )
    } else if (showQuranAzkar) {
        QuranAzkarScreen(
            accountKey = accountId,
            onBack = { showQuranAzkar = false },
            onNotify = onNotify,
        )
    } else if (showParentMode) {
        ParentModeScreen(
            profile = asUserProfile,
            attempts = localAttempts.toList(),
            tasks = localTasks.toList(),
            onBack = { onSetParentMode(false) },
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = (if (isLocalOwner) QimmaGold else AccentEmerald).copy(alpha = 0.12f),
                border = BorderStroke(1.dp, (if (isLocalOwner) QimmaGold else AccentEmerald).copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (isLocalOwner) Icons.Rounded.WorkspacePremium else Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = if (isLocalOwner) QimmaGold else AccentEmerald,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "@${guestProfile.username} • ${if (isLocalOwner) "استوديو المالك المحلي" else guestProfile.gradeTitleAr}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    TextButton(
                        onClick = if (isLocalOwner) { { onSetOwnerDashboard(true) } } else onExitToLogin,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("guest_banner_action_button"),
                    ) {
                        Text(
                            text = if (isLocalOwner) "لوحة المالك" else "تبديل / Google",
                            color = QimmaGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(durationMillis = 200),
                    label = "guest_tab_transition",
                ) { tab ->
                    when (tab) {
                        0 -> HomeScreen(
                            profile = asUserProfile,
                            isAdmin = isLocalOwner,
                            previewAsStudent = false,
                            lessonsState = UiState.Success(localLessons.toList()),
                            examsState = UiState.Success(localExams.toList()),
                            announcementsState = UiState.Success(localAnnouncements.toList()),
                            tasksState = UiState.Success(localTasks.toList()),
                            attemptsState = UiState.Success(localAttempts.toList()),
                            shorts = localShorts.toList(),
                            username = guestProfile.username,
                            isVerified = isLocalOwner,
                            system = guestProfile.system,
                            bacTrack = guestProfile.baccalaureateTrack,
                            onOpenLearn = { onSelectTab(1) },
                            onOpenNibras = { onSelectTab(2) },
                            onOpenCommunities = { onSelectTab(3) },
                            onOpenRedeemCode = { onSetPlansSheet(true) },
                            onOpenOwnerDashboard = { if (isLocalOwner) onSetOwnerDashboard(true) },
                            onOpenCompetitions = { onSetCompetitions(true) },
                            onOpenTools = { onSetToolsTab(it) },
                            onOpenSupport = {
                                openTelegramSupport(
                                    context,
                                    "السلام عليكم، أحتاج مساعدة في منصة القمة.\nالاسم: ${guestProfile.displayName}\nاليوزر: @${guestProfile.username}",
                                )
                            },
                            onOpenParentMode = { onSetParentMode(true) },
                            onOpenAchievements = { onSelectTab(4) },
                            onOpenPlans = { onSetPlansSheet(true) },
                            onStartExam = { exam ->
                                activeExam = exam
                                onSelectTab(1)
                            },
                            onOpenLesson = { lesson ->
                                activeLesson = lesson
                                onSelectTab(1)
                            },
                            onOpenShorts = { onSelectTab(5) },
                            onOpenMistakesBank = { showMistakesBank = true },
                            onOpenTrending = { showTrendingFeed = true },
                            onOpenGlobalSearch = { showGlobalSearch = true },
                            onOpenIntelligence = { showIntelligence = true },
                            onOpenQuranAzkar = { showQuranAzkar = true },
                        )

                        1 -> LearnScreen(
                            profile = asUserProfile,
                            lessonsState = UiState.Success(localLessons.toList()),
                            examsState = UiState.Success(localExams.toList()),
                            attemptsState = UiState.Success(localAttempts.toList()),
                            activeExam = activeExam,
                            activeLesson = activeLesson,
                            onSelectExam = { activeExam = it },
                            onSelectLesson = { activeLesson = it },
                            onMarkLessonDone = { lesson ->
                                val updated = guestProfile.copy(
                                    xp = guestProfile.xp + 25L,
                                    lessonsCompleted = guestProfile.lessonsCompleted + 1L,
                                )
                                LocalSocialStore.saveGuestProfile(context, updated)
                                onUpdateGuest(updated)
                                onNotify("تم إنهاء «${lesson.title}» وحُفظت نقطك (+25 XP)!")
                            },
                            onSubmitExam = { exam, score, total, cb ->
                                val pct = if (total == 0) 0 else (score * 100) / total
                                val attempt = ExamAttempt(
                                    id = UUID.randomUUID().toString(),
                                    examId = exam.id,
                                    examTitle = exam.title,
                                    subject = exam.subject,
                                    score = score.toLong(),
                                    totalQuestions = total.toLong(),
                                    percent = pct.toLong(),
                                    passed = pct >= exam.passPercent,
                                )
                                localAttempts.add(0, attempt)
                                LocalSocialStore.saveLocalAttempts(context, accountId, localAttempts.toList())
                                val updated = guestProfile.copy(
                                    xp = guestProfile.xp + 40L,
                                    examsTaken = guestProfile.examsTaken + 1L,
                                )
                                LocalSocialStore.saveGuestProfile(context, updated)
                                onUpdateGuest(updated)
                                cb(attempt)
                            },
                            onOpenRedeemCode = { onSetPlansSheet(true) },
                            authorName = guestProfile.displayName,
                            authorUsername = guestProfile.username,
                            authorVerified = isLocalOwner,
                            system = guestProfile.system,
                            bacTrack = guestProfile.baccalaureateTrack,
                            onOpenPlans = { onSetPlansSheet(true) },
                        )

                        // REAL Nibras AI for ALL Email/Password accounts (App Check, no Google Sign-In needed!)
                        2 -> NibrasScreen(
                            profile = asUserProfile,
                            aiViewModel = aiVm,
                            academicProfile = academicProfile,
                            lessons = localLessons.toList(),
                            libraryItems = localLibrary.toList(),
                            mistakes = remember(accountId) { SmartLearningStores.loadMistakes(context, accountId) },
                            onApplyAiStudyPlan = { suggestions, done ->
                                val mapped = suggestions.map { s ->
                                    StudyTask(
                                        id = "ai_${UUID.randomUUID()}",
                                        title = s.title,
                                        subject = s.subject,
                                        dueLabel = s.dueLabel,
                                        priority = s.priority.name,
                                        completed = false,
                                    )
                                }
                                localTasks.addAll(0, mapped)
                                LocalSocialStore.saveLocalTasks(context, accountId, localTasks.toList())
                                onNotify("تم إضافة ${mapped.size} مهام من نِبراس إلى خطتك اليومية!")
                                done()
                            },
                        )

                        3 -> {
                            val welcomeMessages = if (activeCommunity?.id == "ch_alqimma_official" && chatMessages.isEmpty()) {
                                listOf(
                                    CommunityMessage(
                                        id = "official_welcome_1",
                                        authorUid = "owner_hamo",
                                        authorName = "إدارة القمة (@Hamo)",
                                        authorRole = UserRole.ADMIN.name,
                                        body = "أهلاً بك في قناة القمة الرسمية الموثّقة! هنا تصلك أحدث المراجعات النهائية، جداول المذاكرة، وتحديثات الباقات مباشرة. النشر في القناة للمالك فقط.",
                                    )
                                )
                            } else {
                                chatMessages
                            }
                            CommunitiesScreen(
                                profile = asUserProfile,
                                isAdmin = isLocalOwner,
                                communitiesState = UiState.Success(mergedCommunities),
                                activeCommunity = activeCommunity,
                                messagesState = UiState.Success(welcomeMessages),
                                onOpenCommunity = { comm ->
                                    activeCommunity = comm
                                    chatMessages = if (comm != null) {
                                        LocalSocialStore.loadLocalCommunityMessages(context, comm.id)
                                    } else emptyList()
                                },
                                onJoinCommunity = { commId ->
                                    val commName = mergedCommunities.firstOrNull { it.id == commId }?.name ?: "المجموعة"
                                    onNotify("تم الانضمام إلى «$commName» بنجاح!")
                                },
                                onSendMessage = { comm, body, replyTo ->
                                    when {
                                        comm.id == "ch_alqimma_official" && !isLocalOwner -> {
                                            onNotify("قناة القمة الرسمية للقراءة فقط — النشر للمالك @Hamo.")
                                        }
                                        !isLocalOwner && !comm.allowLinks && CommunityLinkGuard.containsExternalLink(body) -> {
                                            onNotify("إرسال الروابط موقوف في هذه المجموعة إلا بإذن المالك.")
                                        }
                                        else -> {
                                            val msg = CommunityMessage(
                                                id = UUID.randomUUID().toString(),
                                                authorUid = accountId,
                                                authorName = "${guestProfile.displayName} (@${guestProfile.username})",
                                                authorRole = if (isLocalOwner) UserRole.ADMIN.name else UserRole.STUDENT.name,
                                                body = body.trim(),
                                                replyToMessageId = replyTo?.id.orEmpty(),
                                                replyToAuthorName = replyTo?.authorName.orEmpty(),
                                                replyToBody = replyTo?.body?.take(180).orEmpty(),
                                            )
                                            chatMessages = LocalSocialStore.appendLocalCommunityMessage(context, comm.id, msg)
                                            onNotify("تم إرسال رسالتك ✓")
                                        }
                                    }
                                },
                                onDeleteMessage = { _, msg ->
                                    chatMessages = chatMessages.filterNot { it.id == msg.id }
                                    onNotify("تم حذف الرسالة")
                                },
                                onToggleAllowLinks = { comm, allow ->
                                    val idx = localCommunities.indexOfFirst { it.id == comm.id }
                                    if (idx >= 0) localCommunities[idx] = localCommunities[idx].copy(allowLinks = allow)
                                    activeCommunity = comm.copy(allowLinks = allow)
                                    onNotify(if (allow) "تم السماح بالروابط" else "تم إيقاف الروابط للطلاب")
                                },
                                onUpdatePinnedNotice = { comm, notice ->
                                    val idx = localCommunities.indexOfFirst { it.id == comm.id }
                                    if (idx >= 0) localCommunities[idx] = localCommunities[idx].copy(pinnedNotice = notice)
                                    activeCommunity = comm.copy(pinnedNotice = notice)
                                    onNotify("تم تحديث الرسالة المثبتة ✓")
                                },
                                onOpenRedeemCode = { onSetPlansSheet(true) },
                                isGuestMode = false,
                                onRequireSignIn = onExitToLogin,
                                onOpenCompetitions = { onSetCompetitions(true) },
                            )
                        }

                        4 -> AccountScreen(
                            profile = asUserProfile,
                            isAdmin = isLocalOwner,
                            previewAsStudent = false,
                            darkTheme = darkTheme,
                            tasksState = UiState.Success(localTasks.toList()),
                            attemptsState = UiState.Success(localAttempts.toList()),
                            leaderboardState = UiState.Success(localLeaderboard),
                            onToggleTheme = onToggleTheme,
                            onTogglePreviewAsStudent = {},
                            onUpdateProfile = { name, grade, track, school ->
                                val updated = guestProfile.copy(
                                    displayName = name.ifBlank { guestProfile.displayName },
                                    grade = grade,
                                    track = track,
                                    school = school,
                                )
                                LocalSocialStore.saveGuestProfile(context, updated)
                                onUpdateGuest(updated)
                                onNotify("تم حفظ تحديثات ملفك الشخصي!")
                            },
                            onOpenRedeemCode = { onSetPlansSheet(true) },
                            onOpenOwnerDashboard = { if (isLocalOwner) onSetOwnerDashboard(true) },
                            onOpenParentMode = { onSetParentMode(true) },
                            onOpenSupport = {
                                openTelegramSupport(
                                    context,
                                    "السلام عليكم، أحتاج مساعدة.\nالاسم: ${guestProfile.displayName}\nاليوزر: @${guestProfile.username}",
                                )
                            },
                            onAddTask = { title, subj, due, priority ->
                                localTasks.add(
                                    0,
                                    StudyTask(
                                        id = UUID.randomUUID().toString(),
                                        title = title,
                                        subject = subj,
                                        dueLabel = due,
                                        priority = priority.name,
                                    ),
                                )
                                LocalSocialStore.saveLocalTasks(context, accountId, localTasks.toList())
                            },
                            onToggleTask = { id, done ->
                                val idx = localTasks.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    localTasks[idx] = localTasks[idx].copy(completed = done)
                                    LocalSocialStore.saveLocalTasks(context, accountId, localTasks.toList())
                                }
                            },
                            onDeleteTask = { id ->
                                localTasks.removeAll { it.id == id }
                                LocalSocialStore.saveLocalTasks(context, accountId, localTasks.toList())
                            },
                            onSignOut = onExitToLogin,
                            onDeleteAccount = onDeleteAccount,
                            localMeta = localMeta,
                            onSaveMeta = { newMeta ->
                                val updated = guestProfile.copy(
                                    username = if (isLocalOwner) guestProfile.username else LocalSocialStore.sanitizeUsername(newMeta.username).ifBlank { guestProfile.username },
                                    system = newMeta.system,
                                    baccalaureateTrack = newMeta.baccalaureateTrack,
                                    selectedBacElective = newMeta.selectedBacElective,
                                )
                                LocalSocialStore.saveGuestProfile(context, updated)
                                onUpdateGuest(updated)
                            },
                            academicProfile = academicProfile,
                            onUpdateAcademicProfile = { updatedAcademic ->
                                academicProfile = updatedAcademic
                                val updated = guestProfile.copy(
                                    system = updatedAcademic.system,
                                    grade = updatedAcademic.grade,
                                    track = updatedAcademic.track,
                                    baccalaureateTrack = updatedAcademic.bacTrack,
                                    selectedBacElective = updatedAcademic.bacElective,
                                )
                                LocalSocialStore.saveGuestProfile(context, updated)
                                onUpdateGuest(updated)
                            },
                            onOpenPlans = { onSetPlansSheet(true) },
                            onOpenOfflineHub = { onSetOfflineHub(true) },
                            onLocationSaved = { loc ->
                                studentLocation = loc
                                val updated = guestProfile.copy(
                                    governorate = loc.governorate,
                                    district = loc.district,
                                    school = loc.toSchoolStorageString().ifBlank { guestProfile.school },
                                )
                                LocalSocialStore.saveGuestProfile(context, updated)
                                onUpdateGuest(updated)
                                onNotify("تم تحديث جروبات مدرستك ومركزك تلقائياً ✓")
                            },
                        )

                        5 -> ShortsFeedContent(
                            shortsState = UiState.Success(localShorts.toList()),
                            userGrade = guestProfile.grade,
                            accountKey = accountId,
                            onLike = { shortId ->
                                val i = localShorts.indexOfFirst { it.id == shortId }
                                if (i >= 0) localShorts[i] = localShorts[i].copy(likesCount = localShorts[i].likesCount + 1)
                            },
                            authorName = guestProfile.displayName,
                            authorUsername = guestProfile.username,
                            authorVerified = isLocalOwner,
                            hasPro = isLocalOwner,
                            lessons = localLessons.toList(),
                            onOpenLesson = { lesson ->
                                activeLesson = lesson
                                onSelectTab(1)
                            },
                            onOpenPlans = { onSetPlansSheet(true) },
                            onShortWatchedReward = { short ->
                                val updated = guestProfile.copy(xp = guestProfile.xp + 10L)
                                LocalSocialStore.saveGuestProfile(context, updated)
                                onUpdateGuest(updated)
                                onNotify("تمت مشاهدة «${short.title}» (+10 XP) ✓")
                            },
                            onNotify = onNotify,
                            bottomInsetPadding = 90,
                        )
                    }
                }
            }
        }
    }

    if (showPlansSheet) {
        SubscriptionPlansSheet(
            currentPlan = if (isLocalOwner) PlanTier.YEARLY else PlanTier.FREE,
            studentName = guestProfile.displayName,
            username = guestProfile.username,
            gradeLabel = EducationalIdentityEngine.formatAcademicBadgeAr(academicProfile),
            onOpenRedeemCode = {
                onSetPlansSheet(false)
                onNotify("لتفعيل كود اشتراك سحابي على حسابك، اربط حسابك بـ Google أو تواصل عبر تليجرام.")
            },
            onDismiss = { onSetPlansSheet(false) },
        )
    }
}
