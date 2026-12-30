package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.UiState
import com.example.core.friendlyArabicMessage
import com.example.data.AccessLevel
import com.example.data.AlQimmaRepository
import com.example.data.Announcement
import com.example.data.AnnouncementCategory
import com.example.data.AuditLogEntry
import com.example.data.CodeStatus
import com.example.data.Community
import com.example.data.CommunityMessage
import com.example.data.CommunityType
import com.example.data.Competition
import com.example.data.CompetitionRanking
import com.example.data.CompetitionStatus
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.ExamQuestion
import com.example.data.Grade
import com.example.data.GradeScope
import com.example.data.LeaderboardEntry
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.OWNER_EMAIL
import com.example.data.PlanTier
import com.example.data.ShortReportDoc
import com.example.data.StudyPlanSuggestion
import com.example.data.StudyShort
import com.example.data.StudyTask
import com.example.data.SubscriptionCode
import com.example.data.SupportTicket
import com.example.data.TaskPriority
import com.example.data.TeacherQuestion
import com.example.data.TicketCategory
import com.example.data.Track
import com.example.data.UserProfile
import com.example.data.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val uid: String,
    private val defaultDisplayName: String,
    private val repository: AlQimmaRepository,
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _previewAsStudent = MutableStateFlow(false)
    val previewAsStudent: StateFlow<Boolean> = _previewAsStudent.asStateFlow()

    private val _lastGeneratedCodes = MutableStateFlow<List<String>>(emptyList())
    val lastGeneratedCodes: StateFlow<List<String>> = _lastGeneratedCodes.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _selectedCommunityId = MutableStateFlow<String?>(null)
    private val _selectedCompetitionId = MutableStateFlow<String?>(null)

    private fun <T> Flow<T>.toUiState(defaultError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error((fsErr ?: error).friendlyArabicMessage().ifBlank { defaultError }))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(uid).toUiState("تعذر تحميل الملف الشخصي")

    val lessonsState: StateFlow<UiState<List<Lesson>>> =
        repository.observePublishedLessons(uid).toUiState("تعذر تحميل الدروس")

    val examsState: StateFlow<UiState<List<Exam>>> =
        repository.observePublishedExams(uid).toUiState("تعذر تحميل الامتحانات")

    val attemptsState: StateFlow<UiState<List<ExamAttempt>>> =
        repository.observeAttempts(uid).toUiState("تعذر تحميل نتائج الامتحانات")

    val studyTasksState: StateFlow<UiState<List<StudyTask>>> =
        repository.observeStudyTasks(uid).toUiState("تعذر تحميل خطة المذاكرة")

    val communitiesState: StateFlow<UiState<List<Community>>> =
        repository.observePublicCommunities(uid).toUiState("تعذر تحميل المجموعات والقنوات")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observePublicAnnouncements(uid).toUiState("تعذر تحميل الإعلانات")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(uid).toUiState("تعذر تحميل لوحة المتصدرين")

    val libraryState: StateFlow<UiState<List<LibraryItem>>> =
        repository.observeLibraryItems(uid).toUiState("تعذر تحميل المكتبة")

    val shortsState: StateFlow<UiState<List<StudyShort>>> =
        repository.observeShorts(uid).toUiState("تعذر تحميل المقاطع السريعة")

    val competitionsState: StateFlow<UiState<List<Competition>>> =
        repository.observeCompetitions(uid).toUiState("تعذر تحميل المسابقات")

    val myTeacherQuestionsState: StateFlow<UiState<List<TeacherQuestion>>> =
        repository.observeMyTeacherQuestions(uid).toUiState("تعذر تحميل أسئلتك")

    val mySupportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeMySupportTickets(uid).toUiState("تعذر تحميل تذاكر الدعم")

    val isOwnerVerified: Boolean
        get() {
            val u = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            return u != null && u.email.equals(OWNER_EMAIL, ignoreCase = true) && u.isEmailVerified
        }

    val isAdminState: StateFlow<Boolean> = profileState.map { state ->
        isOwnerVerified || (state is UiState.Success && state.data?.roleEnum == UserRole.ADMIN)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isOwnerVerified)

    val allCodesState: StateFlow<UiState<List<SubscriptionCode>>> =
        isAdminState.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAllCodes(uid)
        }.toUiState("تعذر تحميل أكواد الاشتراكات")

    val allUsersState: StateFlow<UiState<List<UserProfile>>> =
        isAdminState.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAllUsers(uid)
        }.toUiState("تعذر تحميل قائمة الطلاب")

    val allTeacherQuestionsState: StateFlow<UiState<List<TeacherQuestion>>> =
        isAdminState.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAllTeacherQuestions(uid)
        }.toUiState("تعذر تحميل أسئلة الطلاب")

    val allSupportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        isAdminState.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAllSupportTickets(uid)
        }.toUiState("تعذر تحميل تذاكر الدعم")

    val allShortsForAdminState: StateFlow<UiState<List<StudyShort>>> =
        isAdminState.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeShorts(uid, includeHidden = true)
        }.toUiState("تعذر تحميل قائمة المقاطع للإدارة")

    val shortReportsState: StateFlow<UiState<List<ShortReportDoc>>> =
        isAdminState.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeShortReports(uid)
        }.toUiState("تعذر تحميل بلاغات المقاطع")

    val auditLogsState: StateFlow<UiState<List<AuditLogEntry>>> =
        isAdminState.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAuditLogs(uid)
        }.toUiState("تعذر تحميل سجل التدقيق")

    val activeMessagesState: StateFlow<UiState<List<CommunityMessage>>> =
        _selectedCommunityId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeCommunityMessages(uid, id)
        }.toUiState("تعذر تحميل الرسائل")

    val activeRankingsState: StateFlow<UiState<List<CompetitionRanking>>> =
        _selectedCompetitionId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeCompetitionRankings(uid, id)
        }.toUiState("تعذر تحميل ترتيب المسابقة")

    init {
        viewModelScope.launch {
            val res = repository.ensureUserProfile(uid, defaultDisplayName)
            res.onFailure { _toastMessage.value = it.friendlyArabicMessage() }
        }
    }

    fun selectCommunity(communityId: String?) {
        _selectedCommunityId.value = communityId
    }

    fun selectCompetition(competitionId: String?) {
        _selectedCompetitionId.value = competitionId
    }

    fun togglePreviewAsStudent(enabled: Boolean) {
        _previewAsStudent.value = enabled
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearLastGeneratedCodes() {
        _lastGeneratedCodes.value = emptyList()
    }

    private fun runMutation(successMessage: String? = null, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = block()
                res.onSuccess {
                    if (successMessage != null) _toastMessage.value = successMessage
                }.onFailure {
                    _toastMessage.value = it.friendlyArabicMessage()
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateOwnProfile(displayName: String, grade: Grade, track: Track, school: String) {
        runMutation("تم تحديث بياناتك بنجاح") {
            repository.updateOwnProfile(displayName, grade, track, school)
        }
    }

    fun markLessonDone(lesson: Lesson) {
        runMutation("أحسنت! تم إتمام الدرس وإضافة +25 نقطة XP") {
            repository.markLessonCompleted(lesson)
        }
    }

    fun submitExam(exam: Exam, score: Int, totalQuestions: Int, onDone: (ExamAttempt?) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.submitExamAttempt(exam, score, totalQuestions)
                res.onSuccess { attempt ->
                    _toastMessage.value = if (attempt.passed) {
                        "مبروك! نجحت بنسبة ${attempt.percent}%"
                    } else {
                        "انتهى الاختبار بنسبة ${attempt.percent}%. راجع الشرح وحاول مجدداً!"
                    }
                    onDone(attempt)
                }.onFailure {
                    _toastMessage.value = it.friendlyArabicMessage()
                    onDone(null)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun redeemCode(code: String, studentName: String, onSuccess: (SubscriptionCode) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.redeemSubscriptionCode(code, studentName)
                res.onSuccess { redeemed ->
                    _toastMessage.value = "تم تفعيل اشتراك ${redeemed.planEnum.labelAr} بنجاح!"
                    onSuccess(redeemed)
                }.onFailure {
                    _toastMessage.value = it.friendlyArabicMessage()
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun addStudyTask(title: String, subject: String, dueLabel: String, priority: TaskPriority) {
        runMutation("تمت إضافة المهمة إلى خطتك") {
            repository.addStudyTask(title, subject, dueLabel, priority)
        }
    }

    fun toggleStudyTask(taskId: String, completed: Boolean) {
        runMutation(null) { repository.toggleStudyTask(taskId, completed) }
    }

    fun deleteStudyTask(taskId: String) {
        runMutation("تم حذف المهمة") { repository.deleteStudyTask(taskId) }
    }

    fun joinCommunity(communityId: String) {
        runMutation("تم الانضمام بنجاح!") { repository.joinCommunity(communityId) }
    }

    fun sendCommunityMessage(
        community: Community,
        authorName: String,
        authorRole: UserRole,
        body: String,
        attachmentLabel: String = "",
        replyToMessageId: String = "",
        replyToAuthorName: String = "",
        replyToBody: String = "",
    ) {
        runMutation(null) {
            repository.sendCommunityMessage(
                community = community,
                authorName = authorName,
                authorRole = authorRole,
                body = body,
                attachmentLabel = attachmentLabel,
                replyToMessageId = replyToMessageId,
                replyToAuthorName = replyToAuthorName,
                replyToBody = replyToBody,
            )
        }
    }

    fun deleteCommunityMessage(communityId: String, messageId: String) {
        runMutation("تم حذف الرسالة") {
            repository.deleteCommunityMessage(communityId, messageId)
        }
    }

    fun updateCommunityAllowLinks(communityId: String, allowLinks: Boolean) {
        runMutation(if (allowLinks) "تم السماح بإرسال الروابط في المجموعة" else "تم منع الروابط للطلاب (بإذن المالك فقط)") {
            repository.updateCommunityAllowLinks(communityId, allowLinks)
        }
    }

    fun updateCommunityPinnedNotice(communityId: String, pinnedNotice: String) {
        runMutation("تم تحديث الرسالة المثبتة ✓") {
            repository.updateCommunityPinnedNotice(communityId, pinnedNotice)
        }
    }

    // --- OWNER / ADMIN ACTIONS ---
    fun generateCodes(
        prefix: String,
        count: Int,
        planTier: PlanTier,
        durationDays: Int,
        gradeScope: GradeScope,
        subjectScope: String,
        batchName: String,
        note: String,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.generateSubscriptionCodes(
                    prefix, count, planTier, durationDays, gradeScope, subjectScope, batchName, note
                )
                res.onSuccess { list ->
                    _lastGeneratedCodes.value = list
                    _toastMessage.value = "تم توليد ${list.size} كود بنجاح!"
                }.onFailure {
                    _toastMessage.value = it.friendlyArabicMessage()
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun setCodeStatus(code: String, status: CodeStatus) {
        runMutation("تم تحديث حالة الكود") { repository.updateCodeStatus(code, status) }
    }

    fun deleteCode(code: String) {
        runMutation("تم حذف الكود") { repository.deleteCode(code) }
    }

    fun createLesson(
        title: String,
        subject: String,
        unitName: String,
        teacherName: String,
        grade: Grade,
        track: Track,
        durationMinutes: Int,
        videoUrl: String,
        summary: String,
        accessLevel: AccessLevel,
    ) {
        runMutation("تم نشر الدرس بنجاح") {
            repository.createLesson(
                title, subject, unitName, teacherName, grade, track,
                durationMinutes, videoUrl, summary, accessLevel
            )
        }
    }

    fun deleteLesson(lessonId: String) {
        runMutation("تم حذف الدرس") { repository.deleteLesson(lessonId) }
    }

    fun createExam(
        title: String,
        subject: String,
        grade: Grade,
        track: Track,
        durationMinutes: Int,
        accessLevel: AccessLevel,
        questions: List<ExamQuestion>,
    ) {
        runMutation("تم نشر الاختبار بنجاح") {
            repository.createExam(title, subject, grade, track, durationMinutes, accessLevel, questions)
        }
    }

    fun deleteExam(examId: String) {
        runMutation("تم حذف الاختبار") { repository.deleteExam(examId) }
    }

    fun createCommunity(
        name: String,
        description: String,
        type: CommunityType,
        grade: GradeScope,
        subject: String,
        pinnedNotice: String,
        accessLevel: AccessLevel,
        allowLinks: Boolean = false,
    ) {
        runMutation("تم إنشاء ${type.labelAr} بنجاح") {
            repository.createCommunity(name, description, type, grade, subject, pinnedNotice, accessLevel, allowLinks)
        }
    }

    fun deleteCommunity(id: String) {
        runMutation("تم الحذف") { repository.deleteCommunity(id) }
    }

    fun createAnnouncement(
        title: String,
        body: String,
        category: AnnouncementCategory,
        grade: GradeScope,
        linkUrl: String,
    ) {
        runMutation("تم نشر الإعلان") {
            repository.createAnnouncement(title, body, category, grade, linkUrl)
        }
    }

    fun deleteAnnouncement(id: String) {
        runMutation("تم حذف الإعلان") { repository.deleteAnnouncement(id) }
    }

    fun adminUpdateUser(targetUid: String, planTier: PlanTier, role: UserRole, status: String) {
        runMutation("تم تحديث صلاحيات الطالب") {
            repository.adminUpdateUserAccess(targetUid, planTier, role, status)
        }
    }

    fun seedCurriculum() {
        runMutation("تم تجهيز المنهج المصري الكامل مع المسابقات والمكتبة!") {
            repository.seedInitialCurriculum()
        }
    }

    fun updateExam(
        examId: String,
        title: String,
        subject: String,
        grade: Grade,
        track: Track,
        durationMinutes: Int,
        accessLevel: AccessLevel,
        questions: List<ExamQuestion>,
    ) {
        runMutation("تم تحديث الاختبار بنجاح") {
            repository.updateExam(examId, title, subject, grade, track, durationMinutes, accessLevel, questions)
        }
    }

    fun applyAiStudyPlan(tasks: List<StudyPlanSuggestion>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.applyAiStudyPlan(tasks)
                res.onSuccess {
                    _toastMessage.value = "تمت إضافة ${tasks.size} مهام إلى خطتك الذكية!"
                    onDone()
                }.onFailure { _toastMessage.value = it.friendlyArabicMessage() }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun likeShort(shortId: String) {
        runMutation(null) { repository.likeShort(shortId) }
    }

    fun createShort(
        title: String,
        subject: String,
        grade: GradeScope,
        teacherName: String,
        durationSec: Int,
        keyTakeaway: String,
        youtubeUrl: String,
    ) {
        runMutation("تم نشر المقطع السريع") {
            repository.createShort(title, subject, grade, teacherName, durationSec, keyTakeaway, youtubeUrl)
        }
    }

    fun deleteShort(id: String) {
        runMutation("تم حذف المقطع") { repository.deleteShort(id) }
    }

    fun setShortVisibility(id: String, visibility: String) {
        val msg = when (visibility.uppercase()) {
            "HIDDEN" -> "تم إخفاء المقطع عن الطلاب"
            "DRAFT" -> "تم تحويل المقطع إلى مسودة"
            else -> "تم نشر المقطع للطلاب ✓"
        }
        runMutation(msg) { repository.updateShortVisibility(id, visibility) }
    }

    fun submitShortReport(shortId: String, shortTitle: String, reporterName: String, reason: String) {
        runMutation("تم إرسال البلاغ للإدارة للمراجعة ✓") {
            repository.submitShortReport(shortId, shortTitle, reporterName, reason)
        }
    }

    fun resolveShortReport(reportId: String, shortId: String, hideShortToo: Boolean) {
        val msg = if (hideShortToo) "تم إخفاء المقطع وحل البلاغ ✓" else "تم إغلاق البلاغ والإبقاء على المقطع ✓"
        runMutation(msg) { repository.resolveShortReport(reportId, shortId, hideShortToo) }
    }

    fun createLibraryItem(
        title: String,
        subject: String,
        grade: GradeScope,
        teacherName: String,
        description: String,
        pagesCount: Int,
        pdfUrl: String,
        accessLevel: AccessLevel,
    ) {
        runMutation("تمت إضافة المذكرة إلى المكتبة") {
            repository.createLibraryItem(title, subject, grade, teacherName, description, pagesCount, pdfUrl, accessLevel)
        }
    }

    fun deleteLibraryItem(id: String) {
        runMutation("تم حذف المذكرة") { repository.deleteLibraryItem(id) }
    }

    fun submitCompetition(
        competition: Competition,
        displayName: String,
        grade: Grade,
        score: Int,
        totalQuestions: Int,
        timeTakenSec: Int,
        onDone: (CompetitionRanking?) -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.submitCompetitionResult(competition, displayName, grade, score, totalQuestions, timeTakenSec)
                res.onSuccess { ranking ->
                    _toastMessage.value = "أحسنت! حققت ${ranking.pointsEarned} نقطة في المسابقة!"
                    onDone(ranking)
                }.onFailure {
                    _toastMessage.value = it.friendlyArabicMessage()
                    onDone(null)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun createCompetition(
        title: String,
        subject: String,
        grade: GradeScope,
        track: Track,
        durationMinutes: Int,
        prizeBadge: String,
        status: CompetitionStatus,
        questions: List<ExamQuestion>,
    ) {
        runMutation("تم إطلاق المسابقة بنجاح!") {
            repository.createCompetition(title, subject, grade, track, durationMinutes, prizeBadge, status, questions)
        }
    }

    fun deleteCompetition(id: String) {
        runMutation("تم حذف المسابقة") { repository.deleteCompetition(id) }
    }

    fun askTeacher(studentName: String, subject: String, grade: Grade, questionText: String) {
        runMutation("تم إرسال سؤالك للمعلم!") {
            repository.askTeacher(studentName, subject, grade, questionText)
        }
    }

    fun answerTeacherQuestion(questionId: String, answerText: String, teacherName: String) {
        runMutation("تم إرسال الرد للطالب") {
            repository.answerTeacherQuestion(questionId, answerText, teacherName)
        }
    }

    fun deleteTeacherQuestion(id: String) {
        runMutation("تم حذف السؤال") { repository.deleteTeacherQuestion(id) }
    }

    fun submitSupportTicket(studentName: String, category: TicketCategory, subject: String, message: String) {
        runMutation("تم فتح تذكرة الدعم بنجاح") {
            repository.submitSupportTicket(studentName, category, subject, message)
        }
    }

    fun replySupportTicket(ticketId: String, reply: String, resolve: Boolean) {
        runMutation("تم تحديث التذكرة والرد على الطالب") {
            repository.replySupportTicket(ticketId, reply, resolve)
        }
    }

    fun deleteSupportTicket(id: String) {
        runMutation("تم حذف التذكرة") { repository.deleteSupportTicket(id) }
    }
}
