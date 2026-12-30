package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class Grade(val labelAr: String) {
    FIRST("الأول الثانوي"),
    SECOND("الثاني الثانوي"),
    THIRD("الثالث الثانوي"),
    ;
    companion object {
        fun safeParse(raw: String?): Grade = entries.firstOrNull { it.name == raw } ?: THIRD
    }
}

enum class GradeScope(val labelAr: String) {
    ALL("كل الصفوف"),
    FIRST("الأول الثانوي"),
    SECOND("الثاني الثانوي"),
    THIRD("الثالث الثانوي"),
    ;
    companion object {
        fun safeParse(raw: String?): GradeScope = entries.firstOrNull { it.name == raw } ?: ALL
    }
}

enum class Track(val labelAr: String) {
    GENERAL("عام"),
    SCIENCE("علمي علوم"),
    MATH("علمي رياضة"),
    LITERARY("أدبي"),
    ;
    companion object {
        fun safeParse(raw: String?): Track = entries.firstOrNull { it.name == raw } ?: SCIENCE
    }
}

enum class UserRole(val labelAr: String) {
    STUDENT("طالب"),
    TEACHER("معلم"),
    ADMIN("مالك / أدمن"),
    ;
    companion object {
        fun safeParse(raw: String?): UserRole = entries.firstOrNull { it.name == raw } ?: STUDENT
    }
}

enum class PlanTier(val labelAr: String, val defaultDays: Int) {
    FREE("مجاني", 0),
    MONTHLY("شهري", 30),
    TERM("ترم كامل", 120),
    YEARLY("سنوي VIP", 365),
    SUBJECT("مادة واحدة", 60),
    ;
    companion object {
        fun safeParse(raw: String?): PlanTier = entries.firstOrNull { it.name == raw } ?: FREE
        val paidTiers: List<PlanTier> = listOf(MONTHLY, TERM, YEARLY, SUBJECT)
    }
}

enum class CodeStatus(val labelAr: String) {
    ACTIVE("متاح"),
    USED("مستخدم"),
    REVOKED("ملغي"),
    ;
    companion object {
        fun safeParse(raw: String?): CodeStatus = entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class CommunityType(val labelAr: String) {
    GROUP("مجموعة"),
    CHANNEL("قناة"),
    ;
    companion object {
        fun safeParse(raw: String?): CommunityType = entries.firstOrNull { it.name == raw } ?: GROUP
    }
}

enum class AccessLevel(val labelAr: String) {
    FREE("مجاني"),
    PRO("مشتركين"),
    ;
    companion object {
        fun safeParse(raw: String?): AccessLevel = entries.firstOrNull { it.name == raw } ?: FREE
    }
}

enum class AnnouncementCategory(val labelAr: String) {
    ANNOUNCEMENT("إعلان"),
    LIVE("بث مباشر"),
    OFFER("عرض"),
    ;
    companion object {
        fun safeParse(raw: String?): AnnouncementCategory = entries.firstOrNull { it.name == raw } ?: ANNOUNCEMENT
    }
}

enum class TaskPriority(val labelAr: String) {
    LOW("عادية"),
    MEDIUM("متوسطة"),
    HIGH("عالية"),
    ;
    companion object {
        fun safeParse(raw: String?): TaskPriority = entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class CompetitionStatus(val labelAr: String) {
    ACTIVE("جارية الآن"),
    UPCOMING("قريباً"),
    ENDED("منتهية"),
    ;
    companion object {
        fun safeParse(raw: String?): CompetitionStatus = entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class QuestionStatus(val labelAr: String) {
    PENDING("بانتظار الرد"),
    ANSWERED("تمت الإجابة"),
    ;
    companion object {
        fun safeParse(raw: String?): QuestionStatus = entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class TicketCategory(val labelAr: String) {
    TECHNICAL("عطل فني"),
    PAYMENT("أكواد واشتراكات"),
    CONTENT("محتوى تعليمي"),
    SUGGESTION("اقتراح تطوير"),
    ;
    companion object {
        fun safeParse(raw: String?): TicketCategory = entries.firstOrNull { it.name == raw } ?: TECHNICAL
    }
}

enum class TicketStatus(val labelAr: String) {
    OPEN("مفتوحة"),
    RESOLVED("تم الحل"),
    ;
    companion object {
        fun safeParse(raw: String?): TicketStatus = entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

val EGYPTIAN_SUBJECTS = listOf(
    "الفيزياء",
    "الكيمياء",
    "الأحياء",
    "الرياضيات البحتة",
    "الرياضيات التطبيقية",
    "اللغة العربية",
    "اللغة الإنجليزية",
    "التاريخ",
    "الجغرافيا",
    "الفلسفة والمنطق",
    "علم النفس",
    "الجيولوجيا",
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val grade: String = Grade.THIRD.name,
    val track: String = Track.SCIENCE.name,
    val school: String = "",
    val role: String = UserRole.STUDENT.name,
    val planTier: String = PlanTier.FREE.name,
    val accountStatus: String = "ACTIVE",
    val lastRedeemedCode: String = "",
    val subscriptionExpiresAt: Timestamp? = null,
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val lessonsCompleted: Long = 0L,
    val examsTaken: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val gradeEnum: Grade get() = Grade.safeParse(grade)
    val trackEnum: Track get() = Track.safeParse(track)
    val roleEnum: UserRole get() = UserRole.safeParse(role)
    val planEnum: PlanTier get() = PlanTier.safeParse(planTier)
    val hasProAccess: Boolean
        get() = roleEnum == UserRole.ADMIN || roleEnum == UserRole.TEACHER || planEnum != PlanTier.FREE
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val grade: String = Grade.THIRD.name,
    val track: String = Track.SCIENCE.name,
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SubscriptionCode(
    @DocumentId val id: String = "",
    val code: String = "",
    val planTier: String = PlanTier.MONTHLY.name,
    val durationDays: Long = 30L,
    val subjectScope: String = "ALL",
    val gradeScope: String = GradeScope.ALL.name,
    val status: String = CodeStatus.ACTIVE.name,
    val batchName: String = "",
    val note: String = "",
    val createdByUid: String = "",
    val usedByUid: String = "",
    val usedByName: String = "",
    val usedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val planEnum: PlanTier get() = PlanTier.safeParse(planTier)
    val statusEnum: CodeStatus get() = CodeStatus.safeParse(status)
    val gradeScopeEnum: GradeScope get() = GradeScope.safeParse(gradeScope)
}

@Keep
@IgnoreExtraProperties
data class Lesson(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val unitName: String = "",
    val teacherName: String = "",
    val grade: String = Grade.THIRD.name,
    val track: String = Track.SCIENCE.name,
    val durationMinutes: Long = 30L,
    val videoUrl: String = "",
    val pdfUrl: String = "",
    val summary: String = "",
    val accessLevel: String = AccessLevel.FREE.name,
    val visibility: String = "PUBLISHED",
    val orderIndex: Long = 0L,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val gradeEnum: Grade get() = Grade.safeParse(grade)
    val accessEnum: AccessLevel get() = AccessLevel.safeParse(accessLevel)
}

@Keep
@IgnoreExtraProperties
data class ExamQuestion(
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
)

@Keep
@IgnoreExtraProperties
data class Exam(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val grade: String = Grade.THIRD.name,
    val track: String = Track.SCIENCE.name,
    val durationMinutes: Long = 20L,
    val passPercent: Long = 60L,
    val accessLevel: String = AccessLevel.FREE.name,
    val visibility: String = "PUBLISHED",
    val questionCount: Long = 0L,
    val questions: List<ExamQuestion> = emptyList(),
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val gradeEnum: Grade get() = Grade.safeParse(grade)
    val accessEnum: AccessLevel get() = AccessLevel.safeParse(accessLevel)
}

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val subject: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val percent: Long = 0L,
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Community(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val communityType: String = CommunityType.GROUP.name,
    val grade: String = GradeScope.ALL.name,
    val subject: String = "عام",
    val pinnedNotice: String = "",
    val accessLevel: String = AccessLevel.FREE.name,
    val visibility: String = "PUBLIC",
    val memberCount: Long = 1L,
    val allowLinks: Boolean = false,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val typeEnum: CommunityType get() = CommunityType.safeParse(communityType)
    val gradeScopeEnum: GradeScope get() = GradeScope.safeParse(grade)
}

@Keep
@IgnoreExtraProperties
data class CommunityMessage(
    @DocumentId val id: String = "",
    val communityId: String = "",
    val communityType: String = CommunityType.GROUP.name,
    val communityVisibility: String = "PUBLIC",
    val authorUid: String = "",
    val authorName: String = "",
    val authorRole: String = UserRole.STUDENT.name,
    val body: String = "",
    val attachmentLabel: String = "",
    val replyToMessageId: String = "",
    val replyToAuthorName: String = "",
    val replyToBody: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

/**
 * Shared link detector used by both client UI and repository to enforce
 * Telegram-style anti-link moderation unless the Owner explicitly enables links.
 */
object CommunityLinkGuard {
    private val LINK_REGEX = Regex(
        pattern = """(?i)(?:https?://\S+|www\.\S+|(?:t\.me|telegram\.me|wa\.me|chat\.whatsapp\.com|bit\.ly|tinyurl\.com|youtu\.be|youtube\.com|tiktok\.com|vm\.tiktok\.com|vt\.tiktok\.com|instagram\.com|facebook\.com|fb\.com|discord\.gg)/\S*|\b[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.(?:com|net|org|eg|io|ly|me|xyz|app|gg|info|co|tv|link|site|online)\b(?:/\S*)?)"""
    )

    fun containsExternalLink(text: String): Boolean {
        if (text.isBlank()) return false
        return LINK_REGEX.containsMatchIn(text)
    }
}

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = AnnouncementCategory.ANNOUNCEMENT.name,
    val grade: String = GradeScope.ALL.name,
    val linkUrl: String = "",
    val status: String = "ACTIVE",
    val visibility: String = "PUBLIC",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: AnnouncementCategory get() = AnnouncementCategory.safeParse(category)
}

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val dueLabel: String = "",
    val priority: String = TaskPriority.MEDIUM.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val priorityEnum: TaskPriority get() = TaskPriority.safeParse(priority)
}

@Keep
@IgnoreExtraProperties
data class LibraryItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val grade: String = GradeScope.ALL.name,
    val teacherName: String = "",
    val description: String = "",
    val pagesCount: Long = 1L,
    val pdfUrl: String = "",
    val accessLevel: String = AccessLevel.FREE.name,
    val visibility: String = "PUBLISHED",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val gradeScopeEnum: GradeScope get() = GradeScope.safeParse(grade)
    val accessEnum: AccessLevel get() = AccessLevel.safeParse(accessLevel)
}

@Keep
@IgnoreExtraProperties
data class StudyShort(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val grade: String = GradeScope.ALL.name,
    val teacherName: String = "",
    val durationSec: Long = 60L,
    val keyTakeaway: String = "",
    val youtubeUrl: String = "",
    val likesCount: Long = 0L,
    val visibility: String = "PUBLISHED",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val gradeScopeEnum: GradeScope get() = GradeScope.safeParse(grade)
}

@Keep
@IgnoreExtraProperties
data class Competition(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val grade: String = GradeScope.ALL.name,
    val track: String = Track.GENERAL.name,
    val durationMinutes: Long = 5L,
    val prizeBadge: String = "",
    val status: String = CompetitionStatus.ACTIVE.name,
    val participantCount: Long = 0L,
    val questionCount: Long = 0L,
    val questions: List<ExamQuestion> = emptyList(),
    val visibility: String = "PUBLISHED",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: CompetitionStatus get() = CompetitionStatus.safeParse(status)
    val gradeScopeEnum: GradeScope get() = GradeScope.safeParse(grade)
}

@Keep
@IgnoreExtraProperties
data class CompetitionRanking(
    @DocumentId val id: String = "",
    val competitionId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val grade: String = Grade.THIRD.name,
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val percent: Long = 0L,
    val timeTakenSec: Long = 1L,
    val pointsEarned: Long = 0L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TeacherQuestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val subject: String = "",
    val grade: String = Grade.THIRD.name,
    val questionText: String = "",
    val answerText: String = "",
    val answeredByName: String = "",
    val status: String = QuestionStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: QuestionStatus get() = QuestionStatus.safeParse(status)
}

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val category: String = TicketCategory.TECHNICAL.name,
    val subject: String = "",
    val message: String = "",
    val adminReply: String = "",
    val status: String = TicketStatus.OPEN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: TicketCategory get() = TicketCategory.safeParse(category)
    val statusEnum: TicketStatus get() = TicketStatus.safeParse(status)
}

data class FlashcardItem(
    val front: String,
    val back: String,
)

data class StudyPlanSuggestion(
    val title: String,
    val subject: String,
    val dueLabel: String,
    val priority: TaskPriority,
)

@Keep
@IgnoreExtraProperties
data class ShortReportDoc(
    @DocumentId val id: String = "",
    val shortId: String = "",
    val shortTitle: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    val resolvedByUid: String = "",
    val resolutionAction: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val isOpen: Boolean get() = status == "OPEN"
}

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val action: String = "",
    val entityType: String = "",
    val entityId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

const val OWNER_EMAIL = "01152574820h@gmail.com"
