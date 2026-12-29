package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

const val TELEGRAM_SUPPORT_URL = "https://t.me/Students_support_team"
const val OWNER_USERNAME = "Hamo"
private const val OWNER_RESERVED_EMAIL = "01152574820h@gmail.com"

enum class EducationSystem(val labelAr: String) {
    THANAWEya("الثانوية العامة"),
    BACCALAUREATE("البكالوريا المصرية"),
    ;

    companion object {
        fun safeParse(raw: String?): EducationSystem =
            entries.firstOrNull { it.name == raw } ?: THANAWEya
    }
}

/**
 * Official Egyptian Baccalaureate (البكالوريا المصرية) 4 specialized tracks
 * for 2nd and 3rd secondary grades. Grade 1 is the common foundation year.
 */
enum class BaccalaureateTrack(
    val labelAr: String,
    val grade2Core: String,
    val electiveChoices: List<String>,
    val grade2Activities: String,
    val grade3Subjects: String,
    val examRuleNote: String = "فرصتان امتحانيتان في السنة (مايو مجاني إلزامي • يوليو اختياري للتحسين وتُحتسب الدرجة الأعلى).",
) {
    MEDICINE_LIFE(
        labelAr = "الطب وعلوم الحياة",
        grade2Core = "اللغة العربية + اللغة الإنجليزية + التاريخ المصري",
        electiveChoices = listOf("الرياضيات", "الفيزياء"),
        grade2Activities = "الثقافة المالية + التربية الرياضية",
        grade3Subjects = "أحياء (مستوى متقدم) + كيمياء (مستوى متقدم) + تربية دينية (نجاح 70%)",
    ),
    ENGINEERING_CS(
        labelAr = "الهندسة وعلوم الحاسب",
        grade2Core = "اللغة العربية + اللغة الإنجليزية + التاريخ المصري",
        electiveChoices = listOf("الكيمياء", "البرمجة والذكاء الاصطناعي"),
        grade2Activities = "الثقافة المالية + التربية الرياضية",
        grade3Subjects = "رياضيات (مستوى متقدم) + فيزياء (مستوى متقدم) + تربية دينية (نجاح 70%)",
    ),
    BUSINESS(
        labelAr = "الأعمال",
        grade2Core = "اللغة العربية + اللغة الإنجليزية + التاريخ المصري",
        electiveChoices = listOf("المحاسبة", "إدارة الأعمال"),
        grade2Activities = "الثقافة المالية + التربية الرياضية",
        grade3Subjects = "اقتصاد (مستوى متقدم) + رياضيات + تربية دينية (نجاح 70%)",
    ),
    ARTS_HUMANITIES(
        labelAr = "الآداب والفنون",
        grade2Core = "اللغة العربية + اللغة الإنجليزية + التاريخ المصري",
        electiveChoices = listOf("علم النفس", "اللغة الأجنبية الثانية"),
        grade2Activities = "الثقافة المالية + التربية الرياضية",
        grade3Subjects = "جغرافيا (مستوى متقدم) + إحصاء + تربية دينية (نجاح 70%)",
    ),
    ;

    val grade2Choices: String
        get() = "$grade2Core + اختياري (${electiveChoices.joinToString(" / ")})"

    companion object {
        fun safeParse(raw: String?): BaccalaureateTrack =
            entries.firstOrNull { it.name == raw } ?: MEDICINE_LIFE
    }
}

enum class VerificationStatus(val labelAr: String) {
    NONE("غير موثّق"),
    PENDING("قيد المراجعة"),
    VERIFIED("حساب موثّق"),
    ;

    companion object {
        fun safeParse(raw: String?): VerificationStatus =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

data class SubscriptionPlanOffer(
    val tier: PlanTier,
    val title: String,
    val priceLabel: String,
    val durationLabel: String,
    val badge: String? = null,
    val highlighted: Boolean = false,
    val perks: List<String>,
)

val SUBSCRIPTION_PLAN_OFFERS: List<SubscriptionPlanOffer> = listOf(
    SubscriptionPlanOffer(
        tier = PlanTier.FREE,
        title = "الباقة المجانية",
        priceLabel = "0 ج.م",
        durationLabel = "مدى الحياة",
        perks = listOf(
            "دروس YouTube المنظمة حسب صفك وتخصصك",
            "امتحانات تدريبية بالتصحيح الفوري",
            "مؤقت بومودورو وعدّاد الثانوية ومخطط اليوم",
            "التعليقات وحفظ المهام محلياً وسحابياً",
        ),
    ),
    SubscriptionPlanOffer(
        tier = PlanTier.SUBJECT,
        title = "باقة مادة واحدة",
        priceLabel = "59 ج.م",
        durationLabel = "لمدة شهرين",
        perks = listOf(
            "كل محاضرات المادة مرتبة بالفصول والوحدات",
            "مذكرات PDF وملخصات شاملة للمراجعة",
            "بنك أسئلة المادة مع التفسير التفصيلي",
            "دعم مباشر عبر تليجرام الطلاب",
        ),
    ),
    SubscriptionPlanOffer(
        tier = PlanTier.MONTHLY,
        title = "الباقة الشهرية VIP",
        priceLabel = "99 ج.م",
        durationLabel = "30 يوم كاملة",
        badge = "الأكثر مرونة",
        perks = listOf(
            "فتح جميع المواد والمدرسين (VIP)",
            "مسابقات أسبوعية ولوحة متصدرين",
            "وصول كامل للمعلم الذكي نِبراس بالصور",
            "إخفاء إعلانات الترقية داخل التطبيق",
        ),
    ),
    SubscriptionPlanOffer(
        tier = PlanTier.TERM,
        title = "باقة الترم الكامل VIP",
        priceLabel = "299 ج.م",
        durationLabel = "4 شهور",
        badge = "وفّر 25%",
        highlighted = true,
        perks = listOf(
            "كل مميزات VIP لجميع المواد طوال الترم",
            "مراجعات نهائية وورش حل مكثفة",
            "تقارير متابعة جاهزة لولي الأمر",
            "أولوية الرد والدعم عبر تليجرام",
        ),
    ),
    SubscriptionPlanOffer(
        tier = PlanTier.YEARLY,
        title = "باقة العام الكامل VIP",
        priceLabel = "549 ج.م",
        durationLabel = "سنة دراسية كاملة",
        badge = "الأفضل قيمة",
        perks = listOf(
            "كل مواد الثانوية العامة والبكالوريا المصرية",
            "مراجعات ليلة الامتحان طوال العام",
            "شارة VIP ومراجعة أسرع لطلب التوثيق",
            "دعم فني وأكاديمي مخصص 24/7",
        ),
    ),
)

data class GuestProfile(
    val accountId: String = "guest_local",
    val displayName: String,
    val username: String,
    val email: String = "",
    val system: EducationSystem,
    val grade: Grade,
    val track: Track,
    val baccalaureateTrack: BaccalaureateTrack,
    val selectedBacElective: String = "",
    val school: String = "",
    val governorate: String = "",
    val district: String = "",
    val xp: Long = 0L,
    val lessonsCompleted: Long = 0L,
    val examsTaken: Long = 0L,
    val hasPassword: Boolean = false,
    val isLocalOwner: Boolean = false,
) {
    val gradeTitleAr: String
        get() = when (system) {
            EducationSystem.THANAWEya -> "${grade.labelAr} • ${track.labelAr}"
            EducationSystem.BACCALAUREATE -> when (grade) {
                Grade.FIRST -> "أولى بكالوريا (السنة التأسيسية)"
                Grade.SECOND -> buildString {
                    append("ثانية بكالوريا • ")
                    append(baccalaureateTrack.labelAr)
                    if (selectedBacElective.isNotBlank()) {
                        append(" ($selectedBacElective)")
                    }
                }
                Grade.THIRD -> "ثالثة بكالوريا • ${baccalaureateTrack.labelAr}"
            }
        }

    fun toUserProfile(): UserProfile = UserProfile(
        id = accountId,
        userId = accountId,
        displayName = displayName,
        grade = grade.name,
        track = track.name,
        school = school,
        role = if (isLocalOwner) UserRole.ADMIN.name else UserRole.STUDENT.name,
        planTier = if (isLocalOwner) PlanTier.YEARLY.name else PlanTier.FREE.name,
        xp = xp,
        streakDays = 1L,
        lessonsCompleted = lessonsCompleted,
        examsTaken = examsTaken,
    )
}

data class VideoComment(
    val id: String,
    val targetId: String,
    val authorName: String,
    val authorUsername: String,
    val authorVerified: Boolean,
    val body: String,
    val likes: Int = 0,
    val likedByMe: Boolean = false,
    val createdLabel: String = "",
)

data class LocalAccountMeta(
    val username: String = "",
    val system: EducationSystem = EducationSystem.THANAWEya,
    val baccalaureateTrack: BaccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
    val selectedBacElective: String = "",
    val verificationStatus: VerificationStatus = VerificationStatus.NONE,
    val verificationNote: String = "",
    val onboardingCompleted: Boolean = false,
)

/** Salted SHA-256 hashing utility so passwords are NEVER stored in plaintext. */
object PasswordHasher {
    private val random = SecureRandom()

    fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPassword(password: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$password".toByteArray(Charsets.UTF_8)
        return digest.digest(input).toHex()
    }

    fun verify(password: String, saltHex: String, expectedHashHex: String): Boolean {
        val actual = hashPassword(password, saltHex)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expectedHashHex.toByteArray(Charsets.UTF_8),
        )
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}

object CurriculumFilter {
    fun allowedSubjects(
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
    ): Set<String> = when (system) {
        EducationSystem.THANAWEya -> when (grade) {
            Grade.FIRST -> setOf(
                "اللغة العربية", "اللغة الإنجليزية", "الفيزياء", "الكيمياء",
                "الأحياء", "الرياضيات", "التاريخ", "الجغرافيا", "الفلسفة", "علوم متكاملة",
            )
            Grade.SECOND, Grade.THIRD -> when (track) {
                Track.SCIENCE -> setOf("اللغة العربية", "اللغة الإنجليزية", "الفيزياء", "الكيمياء", "الأحياء", "الجيولوجيا", "الرياضيات")
                Track.MATH -> setOf("اللغة العربية", "اللغة الإنجليزية", "الفيزياء", "الكيمياء", "الرياضيات")
                Track.LITERARY -> setOf("اللغة العربية", "اللغة الإنجليزية", "التاريخ", "الجغرافيا", "علم النفس", "الفلسفة", "الإحصاء")
                Track.GENERAL -> setOf("اللغة العربية", "اللغة الإنجليزية", "الفيزياء", "الكيمياء", "الأحياء", "الرياضيات", "التاريخ")
            }
        }
        EducationSystem.BACCALAUREATE -> when (grade) {
            Grade.FIRST -> setOf(
                "اللغة العربية", "اللغة الإنجليزية", "التاريخ",
                "الرياضيات", "علوم متكاملة", "الفلسفة", "البرمجة والذكاء الاصطناعي",
            )
            Grade.SECOND -> when (bacTrack) {
                BaccalaureateTrack.MEDICINE_LIFE -> setOf("اللغة العربية", "اللغة الإنجليزية", "التاريخ", "الفيزياء", "الرياضيات", "الكيمياء", "الأحياء")
                BaccalaureateTrack.ENGINEERING_CS -> setOf("اللغة العربية", "اللغة الإنجليزية", "التاريخ", "الكيمياء", "البرمجة والذكاء الاصطناعي", "الفيزياء", "الرياضيات")
                BaccalaureateTrack.BUSINESS -> setOf("اللغة العربية", "اللغة الإنجليزية", "التاريخ", "المحاسبة", "إدارة الأعمال", "الاقتصاد", "الرياضيات")
                BaccalaureateTrack.ARTS_HUMANITIES -> setOf("اللغة العربية", "اللغة الإنجليزية", "التاريخ", "علم النفس", "اللغة الفرنسية", "الجغرافيا", "الإحصاء")
            }
            Grade.THIRD -> when (bacTrack) {
                BaccalaureateTrack.MEDICINE_LIFE -> setOf("اللغة العربية", "اللغة الإنجليزية", "الأحياء", "الكيمياء")
                BaccalaureateTrack.ENGINEERING_CS -> setOf("اللغة العربية", "اللغة الإنجليزية", "الرياضيات", "الفيزياء", "البرمجة والذكاء الاصطناعي")
                BaccalaureateTrack.BUSINESS -> setOf("اللغة العربية", "اللغة الإنجليزية", "الاقتصاد", "الرياضيات", "المحاسبة")
                BaccalaureateTrack.ARTS_HUMANITIES -> setOf("اللغة العربية", "اللغة الإنجليزية", "الجغرافيا", "الإحصاء", "علم النفس")
            }
        }
    }

    fun matchesLesson(
        lesson: Lesson,
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
    ): Boolean {
        if (lesson.grade != grade.name) return false
        val subjectMatch = allowedSubjects(system, grade, track, bacTrack).any {
            lesson.subject.contains(it, ignoreCase = true) || it.contains(lesson.subject, ignoreCase = true)
        }
        if (lesson.subject.contains("بكالوريا", ignoreCase = true) || lesson.unitName.contains("بكالوريا", ignoreCase = true)) {
            if (system == EducationSystem.THANAWEya) return false
            val hay = "${lesson.title} ${lesson.subject} ${lesson.unitName} ${lesson.summary}"
            val trackKeyword = when (bacTrack) {
                BaccalaureateTrack.MEDICINE_LIFE -> listOf("طب", "أحياء", "علوم الحياة", "كيمياء", "فيزياء")
                BaccalaureateTrack.ENGINEERING_CS -> listOf("هندسة", "برمجة", "ذكاء اصطناعي", "حاسب", "فيزياء", "رياضيات")
                BaccalaureateTrack.BUSINESS -> listOf("أعمال", "اقتصاد", "محاسبة", "إدارة")
                BaccalaureateTrack.ARTS_HUMANITIES -> listOf("آداب", "فنون", "جغرافيا", "علم نفس", "تاريخ", "إحصاء")
            }
            return trackKeyword.any { hay.contains(it, ignoreCase = true) } || subjectMatch
        }
        if (grade == Grade.FIRST || lesson.track == Track.GENERAL.name) return subjectMatch
        if (system == EducationSystem.THANAWEya) {
            return lesson.track == track.name || subjectMatch
        }
        return subjectMatch
    }

    fun matchesExam(
        exam: Exam,
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
    ): Boolean {
        if (exam.grade != grade.name) return false
        val subjectMatch = allowedSubjects(system, grade, track, bacTrack).any {
            exam.subject.contains(it, ignoreCase = true) || it.contains(exam.subject, ignoreCase = true)
        }
        if (grade == Grade.FIRST || exam.track == Track.GENERAL.name) return subjectMatch
        return if (system == EducationSystem.THANAWEya) {
            exam.track == track.name && subjectMatch
        } else {
            subjectMatch
        }
    }

    fun matchesGradeScope(scopeRaw: String?, grade: Grade): Boolean {
        val scope = GradeScope.safeParse(scopeRaw)
        return scope == GradeScope.ALL || scope.name == grade.name
    }

    fun gradeTrackTitle(
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
    ): String = when (system) {
        EducationSystem.THANAWEya -> "${grade.labelAr} • ${track.labelAr}"
        EducationSystem.BACCALAUREATE -> when (grade) {
            Grade.FIRST -> "أولى بكالوريا (السنة التأسيسية)"
            Grade.SECOND -> "ثانية بكالوريا • ${bacTrack.labelAr}"
            Grade.THIRD -> "ثالثة بكالوريا • ${bacTrack.labelAr}"
        }
    }

    /** Generates a concrete daily study plan tailored to the student's exact grade & track. */
    fun generateLocalStudyPlan(
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
        hoursPerDay: Int = 4,
    ): List<StudyTask> {
        val subjects = allowedSubjects(system, grade, track, bacTrack).toList()
        val slots = listOf("4:00 م", "5:30 م", "7:30 م", "9:00 م", "10:15 م")
        val count = hoursPerDay.coerceIn(2, 5)
        return (0 until count).map { idx ->
            val subj = subjects.getOrElse(idx % subjects.size) { "مراجعة عامة" }
            val focus = when (idx % 3) {
                0 -> "مذاكرة الدرس الأساسي + تلخيص القوانين والأفكار"
                1 -> "حل 15 سؤال نظام حديث + مراجعة الأخطاء"
                else -> "مراجعة سريعة + بطاقات تثبيت المفاهيم"
            }
            val prio = when (idx) {
                0 -> TaskPriority.HIGH
                1 -> TaskPriority.HIGH
                else -> TaskPriority.MEDIUM
            }
            StudyTask(
                id = "plan_${UUID.randomUUID()}",
                title = "$subj: $focus",
                subject = subj,
                dueLabel = "اليوم ${slots.getOrElse(idx) { "8:00 م" }}",
                priority = prio.name,
                completed = false,
            )
        }
    }
}

object LocalSocialStore {
    private const val PREFS_GUEST = "alqimma_guest_profile"
    private const val PREFS_ACCOUNTS = "alqimma_local_accounts_v2"
    private const val PREFS_META = "alqimma_account_meta"
    private const val PREFS_COMMENTS = "alqimma_comments_store"
    private const val PREFS_USERNAMES = "alqimma_usernames_registry"
    private const val PREFS_COMMUNITY_CHAT = "alqimma_local_community_chat"

    private const val KEY_ACTIVE_ID = "active_account_id"
    private const val KEY_ACCOUNTS_JSON = "accounts_registry_json"

    fun sanitizeUsername(raw: String): String {
        val cleaned = raw.trim().removePrefix("@").replace(Regex("[^a-zA-Z0-9_.]"), "")
        return cleaned.take(24)
    }

    fun isValidEmail(raw: String): Boolean {
        val clean = raw.trim().lowercase(Locale.ROOT)
        return clean.length >= 5 &&
            clean.contains("@") &&
            clean.substringAfter("@").contains(".") &&
            !clean.contains(" ")
    }

    fun isUsernameAvailable(
        context: Context,
        rawHandle: String,
        ownerKey: String,
        isVerifiedOwner: Boolean = false,
    ): Boolean {
        val clean = sanitizeUsername(rawHandle).lowercase(Locale.ROOT)
        if (clean.length < 3) return false
        if (clean == OWNER_USERNAME.lowercase(Locale.ROOT)) return isVerifiedOwner
        val prefs = context.getSharedPreferences(PREFS_USERNAMES, Context.MODE_PRIVATE)
        val existingOwner = prefs.getString("u_$clean", null)
        return existingOwner == null || existingOwner == ownerKey
    }

    fun claimUsername(
        context: Context,
        rawHandle: String,
        ownerKey: String,
        isVerifiedOwner: Boolean = false,
    ): Boolean {
        val clean = sanitizeUsername(rawHandle).lowercase(Locale.ROOT)
        if (!isUsernameAvailable(context, clean, ownerKey, isVerifiedOwner)) return false
        val prefs = context.getSharedPreferences(PREFS_USERNAMES, Context.MODE_PRIVATE)
        val prev = prefs.getString("owner_$ownerKey", null)
        val editor = prefs.edit()
        if (!prev.isNullOrBlank() && prev != clean) {
            editor.remove("u_$prev")
        }
        editor.putString("u_$clean", ownerKey)
        editor.putString("owner_$ownerKey", clean)
        editor.apply()
        return true
    }

    private fun releaseUsername(context: Context, ownerKey: String) {
        val prefs = context.getSharedPreferences(PREFS_USERNAMES, Context.MODE_PRIVATE)
        val prev = prefs.getString("owner_$ownerKey", null)
        val editor = prefs.edit()
        if (!prev.isNullOrBlank()) {
            editor.remove("u_$prev")
        }
        editor.remove("owner_$ownerKey")
        editor.apply()
    }

    // --- Persistent Multi-Account Vault (Email/Username + Salted SHA-256 Password) ---

    private fun readAccountsArray(context: Context): JSONArray {
        val raw = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .getString(KEY_ACCOUNTS_JSON, null) ?: return JSONArray()
        return runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
    }

    private fun writeAccountsArray(context: Context, arr: JSONArray) {
        context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ACCOUNTS_JSON, arr.toString())
            .apply()
    }

    private fun jsonToProfile(o: JSONObject): GuestProfile = GuestProfile(
        accountId = o.optString("accountId", "guest_local"),
        displayName = o.optString("displayName", "طالب القمة"),
        username = o.optString("username", "student"),
        email = o.optString("email", ""),
        system = EducationSystem.safeParse(o.optString("system", "")),
        grade = Grade.safeParse(o.optString("grade", "")),
        track = Track.safeParse(o.optString("track", "")),
        baccalaureateTrack = BaccalaureateTrack.safeParse(o.optString("bac_track", "")),
        selectedBacElective = o.optString("bac_elective", ""),
        school = o.optString("school", ""),
        governorate = o.optString("governorate", ""),
        district = o.optString("district", ""),
        xp = o.optLong("xp", 0L),
        lessonsCompleted = o.optLong("lessons_done", 0L),
        examsTaken = o.optLong("exams_taken", 0L),
        hasPassword = o.optString("password_hash", "").isNotBlank(),
        isLocalOwner = o.optBoolean("is_local_owner", false),
    )

    private fun profileToJson(profile: GuestProfile, existing: JSONObject? = null): JSONObject {
        val o = existing ?: JSONObject()
        o.put("accountId", profile.accountId)
        o.put("displayName", profile.displayName.trim())
        o.put("username", sanitizeUsername(profile.username).ifBlank { "student" })
        o.put("email", profile.email.trim().lowercase(Locale.ROOT))
        o.put("system", profile.system.name)
        o.put("grade", profile.grade.name)
        o.put("track", profile.track.name)
        o.put("bac_track", profile.baccalaureateTrack.name)
        o.put("bac_elective", profile.selectedBacElective.trim())
        o.put("school", profile.school.trim())
        o.put("governorate", profile.governorate.trim())
        o.put("district", profile.district.trim())
        o.put("xp", profile.xp)
        o.put("lessons_done", profile.lessonsCompleted)
        o.put("exams_taken", profile.examsTaken)
        o.put("is_local_owner", profile.isLocalOwner)
        return o
    }

    private fun isOwnerAccessCodeConfigured(): Boolean {
        val secret = com.example.BuildConfig.OWNER_ACCESS_CODE.trim()
        return secret.length >= 6 && secret != "YOUR_OWNER_ACCESS_CODE"
    }

    /**
     * Verifies the platform owner's local studio code (`OWNER_ACCESS_CODE` from BuildConfig/.env/Secrets)
     * using constant-time SHA-256 comparison — never hardcodes a plaintext password in source control.
     */
    fun verifyOwnerAccessCode(identifier: String, password: String): Boolean {
        val cleanId = identifier.trim().removePrefix("@")
        if (!cleanId.equals(OWNER_USERNAME, ignoreCase = true)) return false
        if (!isOwnerAccessCodeConfigured() || password.isEmpty()) return false
        val expected = MessageDigest.getInstance("SHA-256")
            .digest(com.example.BuildConfig.OWNER_ACCESS_CODE.trim().toByteArray(Charsets.UTF_8))
        val actual = MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(actual, expected)
    }

    fun listSavedAccountsCount(context: Context): Int = readAccountsArray(context).length()

    fun registerLocalAccount(
        context: Context,
        displayName: String,
        username: String,
        email: String,
        password: String,
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
        bacElective: String,
        governorate: String = "",
        district: String = "",
        school: String = "",
    ): Result<GuestProfile> {
        val cleanName = displayName.trim()
        val cleanHandle = sanitizeUsername(username)
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("اكتب اسمك الكامل (حرفين على الأقل)."))
        }
        if (cleanHandle.length < 3) {
            return Result.failure(IllegalArgumentException("اسم المستخدم يجب أن يكون 3 أحرف إنجليزية على الأقل."))
        }
        if (cleanHandle.equals(OWNER_USERNAME, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("اسم المستخدم @$OWNER_USERNAME محجوز رسمياً لمالك المنصة (يتطلب دخول Google أو كود المالك)."))
        }
        if (!isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("أدخل بريداً إلكترونياً صحيحاً (مثال: name@example.com)."))
        }
        if (cleanEmail == OWNER_RESERVED_EMAIL) {
            return Result.failure(IllegalArgumentException("هذا البريد مخصص لحساب المالك عبر تسجيل الدخول بـ Google."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("كلمة السر يجب أن تكون 6 أحرف أو أرقام على الأقل."))
        }

        val arr = readAccountsArray(context)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optString("email").equals(cleanEmail, ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("هذا البريد مسجّل بالفعل — افتح تبويب «تسجيل الدخول»."))
            }
            if (o.optString("username").equals(cleanHandle, ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("اليوزر @$cleanHandle محجوز لطالب آخر — اختر اسماً مختلفاً."))
            }
        }

        val accountId = "local_${UUID.randomUUID()}"
        if (!claimUsername(context, cleanHandle, accountId, isVerifiedOwner = false)) {
            return Result.failure(IllegalArgumentException("اليوزر @$cleanHandle مستخدم بالفعل — اختر اسماً آخر."))
        }

        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword(password, salt)
        val profile = GuestProfile(
            accountId = accountId,
            displayName = cleanName,
            username = cleanHandle,
            email = cleanEmail,
            system = system,
            grade = grade,
            track = track,
            baccalaureateTrack = bacTrack,
            selectedBacElective = bacElective.ifBlank {
                if (system == EducationSystem.BACCALAUREATE && grade == Grade.SECOND) {
                    bacTrack.electiveChoices.firstOrNull().orEmpty()
                } else ""
            },
            school = school.trim(),
            governorate = governorate.trim(),
            district = district.trim(),
            hasPassword = true,
            isLocalOwner = false,
        )
        val record = profileToJson(profile).apply {
            put("password_salt", salt)
            put("password_hash", hash)
            put("created_at", System.currentTimeMillis())
        }
        arr.put(record)
        writeAccountsArray(context, arr)
        setActiveLocalAccountId(context, accountId)
        return Result.success(profile)
    }

    fun loginLocalAccount(
        context: Context,
        emailOrUsername: String,
        password: String,
    ): Result<GuestProfile> {
        val identifier = emailOrUsername.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (identifier.isBlank() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("أدخل البريد الإلكتروني (أو اليوزر) وكلمة السر."))
        }

        // Local Owner Studio authentication backed strictly by BuildConfig.OWNER_ACCESS_CODE
        if (identifier == OWNER_USERNAME.lowercase(Locale.ROOT)) {
            if (!isOwnerAccessCodeConfigured()) {
                return Result.failure(
                    IllegalArgumentException(
                        "دخول المالك (@$OWNER_USERNAME) يحتاج ضبط المتغير OWNER_ACCESS_CODE في الأسرار (Secrets) أولاً، أو الدخول بـ Google بحساب المالك."
                    )
                )
            }
            if (!verifyOwnerAccessCode(identifier, password)) {
                return Result.failure(IllegalArgumentException("كلمة مرور المالك غير صحيحة."))
            }
            val arr = readAccountsArray(context)
            var existingOwner: GuestProfile? = null
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                if (o.optString("accountId") == "owner_hamo_local") {
                    existingOwner = jsonToProfile(o).copy(isLocalOwner = true, username = OWNER_USERNAME)
                }
            }
            val ownerProfile = existingOwner ?: GuestProfile(
                accountId = "owner_hamo_local",
                displayName = "مالك القمة (@$OWNER_USERNAME)",
                username = OWNER_USERNAME,
                email = OWNER_RESERVED_EMAIL,
                system = EducationSystem.THANAWEya,
                grade = Grade.THIRD,
                track = Track.SCIENCE,
                baccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
                hasPassword = true,
                isLocalOwner = true,
            )
            saveGuestProfile(context, ownerProfile)
            return Result.success(ownerProfile)
        }

        val arr = readAccountsArray(context)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val savedEmail = o.optString("email").lowercase(Locale.ROOT)
            val savedUser = o.optString("username").lowercase(Locale.ROOT)
            if (savedEmail == identifier || savedUser == identifier) {
                val salt = o.optString("password_salt")
                val hash = o.optString("password_hash")
                if (salt.isBlank() || hash.isBlank()) {
                    return Result.failure(IllegalArgumentException("هذا الحساب القديم بدون كلمة سر — أنشئ حساباً جديداً بكلمة سر."))
                }
                if (!PasswordHasher.verify(password, salt, hash)) {
                    return Result.failure(IllegalArgumentException("كلمة السر غير صحيحة. حاول مرة أخرى."))
                }
                val profile = jsonToProfile(o)
                setActiveLocalAccountId(context, profile.accountId)
                return Result.success(profile)
            }
        }
        return Result.failure(IllegalArgumentException("لا يوجد حساب بهذا البريد أو اليوزر على هذا الجهاز."))
    }

    private fun setActiveLocalAccountId(context: Context, accountId: String?) {
        val editor = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE).edit()
        if (accountId.isNullOrBlank()) {
            editor.remove(KEY_ACTIVE_ID)
        } else {
            editor.putString(KEY_ACTIVE_ID, accountId)
        }
        editor.apply()
    }

    /** Sign Out ONLY clears the active session pointer. ALL student data remains safely stored. */
    fun signOutLocalAccount(context: Context) {
        setActiveLocalAccountId(context, null)
    }

    /** Permanently deletes a local account and all its tasks/attempts ONLY on explicit user confirmation. */
    fun deleteLocalAccount(context: Context, accountId: String) {
        val arr = readAccountsArray(context)
        val remaining = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optString("accountId") != accountId) {
                remaining.put(o)
            }
        }
        writeAccountsArray(context, remaining)
        val prefs = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
        val active = prefs.getString(KEY_ACTIVE_ID, null)
        prefs.edit()
            .remove("tasks_$accountId")
            .remove("attempts_$accountId")
            .apply {
                if (active == accountId) remove(KEY_ACTIVE_ID)
            }
            .apply()
        releaseUsername(context, accountId)
        if (accountId == "guest_local") {
            context.getSharedPreferences(PREFS_GUEST, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }

    /** Migrates legacy single GuestProfile into the persistent vault transparently if present. */
    private fun migrateLegacyGuestIfNeeded(context: Context) {
        val legacyPrefs = context.getSharedPreferences(PREFS_GUEST, Context.MODE_PRIVATE)
        val name = legacyPrefs.getString("display_name", null)?.takeIf { it.isNotBlank() } ?: return
        val accPrefs = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
        if (accPrefs.getString(KEY_ACTIVE_ID, null) != null) return

        val profile = GuestProfile(
            accountId = "guest_local",
            displayName = name,
            username = legacyPrefs.getString("username", "student") ?: "student",
            system = EducationSystem.safeParse(legacyPrefs.getString("system", null)),
            grade = Grade.safeParse(legacyPrefs.getString("grade", null)),
            track = Track.safeParse(legacyPrefs.getString("track", null)),
            baccalaureateTrack = BaccalaureateTrack.safeParse(legacyPrefs.getString("bac_track", null)),
            school = legacyPrefs.getString("school", "") ?: "",
            xp = legacyPrefs.getLong("xp", 0L),
            lessonsCompleted = legacyPrefs.getLong("lessons_done", 0L),
            examsTaken = legacyPrefs.getLong("exams_taken", 0L),
        )
        val arr = readAccountsArray(context)
        var exists = false
        for (i in 0 until arr.length()) {
            if (arr.getJSONObject(i).optString("accountId") == "guest_local") exists = true
        }
        if (!exists) {
            arr.put(profileToJson(profile))
            writeAccountsArray(context, arr)
        }
        // Migrate legacy tasks/attempts into scoped keys
        legacyPrefs.getString("tasks_json", null)?.let { tasksJson ->
            accPrefs.edit().putString("tasks_guest_local", tasksJson).apply()
        }
        legacyPrefs.getString("attempts_json", null)?.let { attemptsJson ->
            accPrefs.edit().putString("attempts_guest_local", attemptsJson).apply()
        }
        setActiveLocalAccountId(context, "guest_local")
        legacyPrefs.edit().clear().apply()
    }

    // --- Active Profile Load/Save (Backwards compatible with existing callers) ---
    fun loadGuestProfile(context: Context): GuestProfile? {
        migrateLegacyGuestIfNeeded(context)
        val accPrefs = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
        val activeId = accPrefs.getString(KEY_ACTIVE_ID, null) ?: return null
        val arr = readAccountsArray(context)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optString("accountId") == activeId) {
                return jsonToProfile(o)
            }
        }
        return null
    }

    fun saveGuestProfile(context: Context, profile: GuestProfile) {
        val safeHandle = sanitizeUsername(profile.username).ifBlank { "student" }
        val arr = readAccountsArray(context)
        var updated = false
        val newArr = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optString("accountId") == profile.accountId) {
                newArr.put(profileToJson(profile.copy(username = safeHandle), existing = o))
                updated = true
            } else {
                newArr.put(o)
            }
        }
        if (!updated) {
            newArr.put(profileToJson(profile.copy(username = safeHandle)))
        }
        writeAccountsArray(context, newArr)
        setActiveLocalAccountId(context, profile.accountId)
        claimUsername(context, safeHandle, profile.accountId, isVerifiedOwner = profile.isLocalOwner)
    }

    /** Clears active session pointer ONLY — preserves all accounts and data. */
    fun clearGuestProfile(context: Context) {
        signOutLocalAccount(context)
    }

    fun loadLocalTasks(context: Context, accountId: String): List<StudyTask> {
        val raw = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .getString("tasks_$accountId", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        StudyTask(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            subject = o.optString("subject"),
                            dueLabel = o.optString("dueLabel"),
                            priority = o.optString("priority", TaskPriority.MEDIUM.name),
                            completed = o.optBoolean("completed", false),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveLocalTasks(context: Context, accountId: String, tasks: List<StudyTask>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("subject", t.subject)
                    put("dueLabel", t.dueLabel)
                    put("priority", t.priority)
                    put("completed", t.completed)
                }
            )
        }
        context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .edit().putString("tasks_$accountId", arr.toString()).apply()
    }

    fun loadGuestTasks(context: Context): List<StudyTask> {
        val activeId = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_ID, null) ?: "guest_local"
        return loadLocalTasks(context, activeId)
    }

    fun saveGuestTasks(context: Context, tasks: List<StudyTask>) {
        val activeId = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_ID, null) ?: "guest_local"
        saveLocalTasks(context, activeId, tasks)
    }

    fun loadLocalAttempts(context: Context, accountId: String): List<ExamAttempt> {
        val raw = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .getString("attempts_$accountId", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ExamAttempt(
                            id = o.optString("id"),
                            examId = o.optString("examId"),
                            examTitle = o.optString("examTitle"),
                            subject = o.optString("subject"),
                            score = o.optLong("score", 0L),
                            totalQuestions = o.optLong("totalQuestions", 1L),
                            percent = o.optLong("percent", 0L),
                            passed = o.optBoolean("passed", false),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveLocalAttempts(context: Context, accountId: String, attempts: List<ExamAttempt>) {
        val arr = JSONArray()
        attempts.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("examId", a.examId)
                    put("examTitle", a.examTitle)
                    put("subject", a.subject)
                    put("score", a.score)
                    put("totalQuestions", a.totalQuestions)
                    put("percent", a.percent)
                    put("passed", a.passed)
                }
            )
        }
        context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .edit().putString("attempts_$accountId", arr.toString()).apply()
    }

    fun loadGuestAttempts(context: Context): List<ExamAttempt> {
        val activeId = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_ID, null) ?: "guest_local"
        return loadLocalAttempts(context, activeId)
    }

    fun saveGuestAttempts(context: Context, attempts: List<ExamAttempt>) {
        val activeId = context.getSharedPreferences(PREFS_ACCOUNTS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_ID, null) ?: "guest_local"
        saveLocalAttempts(context, activeId, attempts)
    }

    // --- Local Persistent Study-Group Messages (Full Local Community Experience) ---
    fun loadLocalCommunityMessages(context: Context, communityId: String): List<CommunityMessage> {
        val raw = context.getSharedPreferences(PREFS_COMMUNITY_CHAT, Context.MODE_PRIVATE)
            .getString("chat_$communityId", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CommunityMessage(
                            id = o.optString("id"),
                            authorUid = o.optString("authorUid"),
                            authorName = o.optString("authorName"),
                            authorRole = o.optString("authorRole", UserRole.STUDENT.name),
                            body = o.optString("body"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun appendLocalCommunityMessage(
        context: Context,
        communityId: String,
        message: CommunityMessage,
    ): List<CommunityMessage> {
        val updated = loadLocalCommunityMessages(context, communityId) + message
        val arr = JSONArray()
        updated.takeLast(120).forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("authorUid", m.authorUid)
                    put("authorName", m.authorName)
                    put("authorRole", m.authorRole)
                    put("body", m.body)
                }
            )
        }
        context.getSharedPreferences(PREFS_COMMUNITY_CHAT, Context.MODE_PRIVATE)
            .edit().putString("chat_$communityId", arr.toString()).apply()
        return updated
    }

    // --- Account Metadata (@username, Baccalaureate, Verification) ---
    fun loadAccountMeta(context: Context, uid: String, isOwner: Boolean): LocalAccountMeta {
        val prefs = context.getSharedPreferences(PREFS_META, Context.MODE_PRIVATE)
        val prefix = "${uid}_"
        val defaultUsername = if (isOwner) OWNER_USERNAME else ""
        val defaultVer = if (isOwner) VerificationStatus.VERIFIED else VerificationStatus.NONE
        val savedUser = prefs.getString("${prefix}username", null).orEmpty()
        val savedVer = prefs.getString("${prefix}verification", null)
        return LocalAccountMeta(
            username = if (isOwner) OWNER_USERNAME else savedUser.ifBlank { defaultUsername },
            system = EducationSystem.safeParse(prefs.getString("${prefix}system", null)),
            baccalaureateTrack = BaccalaureateTrack.safeParse(prefs.getString("${prefix}bac_track", null)),
            selectedBacElective = prefs.getString("${prefix}bac_elective", "").orEmpty(),
            verificationStatus = if (isOwner) VerificationStatus.VERIFIED else {
                if (savedVer == null) defaultVer else VerificationStatus.safeParse(savedVer)
            },
            verificationNote = prefs.getString("${prefix}ver_note", "").orEmpty(),
            onboardingCompleted = prefs.getBoolean("${prefix}onboarded", false),
        )
    }

    fun saveAccountMeta(context: Context, uid: String, meta: LocalAccountMeta, isOwner: Boolean = false) {
        val prefix = "${uid}_"
        val handle = if (isOwner) OWNER_USERNAME else sanitizeUsername(meta.username)
        context.getSharedPreferences(PREFS_META, Context.MODE_PRIVATE).edit()
            .putString("${prefix}username", handle)
            .putString("${prefix}system", meta.system.name)
            .putString("${prefix}bac_track", meta.baccalaureateTrack.name)
            .putString("${prefix}bac_elective", meta.selectedBacElective.trim())
            .putString("${prefix}verification", if (isOwner) VerificationStatus.VERIFIED.name else meta.verificationStatus.name)
            .putString("${prefix}ver_note", meta.verificationNote.trim())
            .putBoolean("${prefix}onboarded", meta.onboardingCompleted)
            .apply()
        if (handle.isNotBlank()) {
            claimUsername(context, handle, uid, isVerifiedOwner = isOwner)
        }
    }

    // --- Video & Shorts Comments ---
    fun loadComments(context: Context, targetId: String): List<VideoComment> {
        val prefs = context.getSharedPreferences(PREFS_COMMENTS, Context.MODE_PRIVATE)
        val raw = prefs.getString("c_$targetId", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        VideoComment(
                            id = o.optString("id"),
                            targetId = targetId,
                            authorName = o.optString("authorName"),
                            authorUsername = o.optString("authorUsername"),
                            authorVerified = o.optBoolean("authorVerified", false),
                            body = o.optString("body"),
                            likes = o.optInt("likes", 0),
                            likedByMe = o.optBoolean("likedByMe", false),
                            createdLabel = o.optString("createdLabel"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun commentCount(context: Context, targetId: String): Int =
        loadComments(context, targetId).size

    private fun persistComments(context: Context, targetId: String, list: List<VideoComment>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("authorName", c.authorName)
                    put("authorUsername", c.authorUsername)
                    put("authorVerified", c.authorVerified)
                    put("body", c.body)
                    put("likes", c.likes)
                    put("likedByMe", c.likedByMe)
                    put("createdLabel", c.createdLabel)
                }
            )
        }
        context.getSharedPreferences(PREFS_COMMENTS, Context.MODE_PRIVATE)
            .edit()
            .putString("c_$targetId", arr.toString())
            .apply()
    }

    fun addComment(
        context: Context,
        targetId: String,
        authorName: String,
        authorUsername: String,
        authorVerified: Boolean,
        body: String,
    ): List<VideoComment> {
        val clean = body.trim()
        if (clean.isEmpty()) return loadComments(context, targetId)
        val nowLabel = runCatching {
            SimpleDateFormat("d MMM • HH:mm", Locale.forLanguageTag("ar")).format(Date())
        }.getOrDefault("الآن")
        val updated = listOf(
            VideoComment(
                id = UUID.randomUUID().toString(),
                targetId = targetId,
                authorName = authorName.ifBlank { "طالب القمة" },
                authorUsername = sanitizeUsername(authorUsername).ifBlank { "student" },
                authorVerified = authorVerified,
                body = clean,
                likes = 0,
                likedByMe = false,
                createdLabel = nowLabel,
            )
        ) + loadComments(context, targetId)
        persistComments(context, targetId, updated)
        return updated
    }

    fun toggleCommentLike(context: Context, targetId: String, commentId: String): List<VideoComment> {
        val updated = loadComments(context, targetId).map { c ->
            if (c.id == commentId) {
                val nowLiked = !c.likedByMe
                c.copy(
                    likedByMe = nowLiked,
                    likes = (c.likes + if (nowLiked) 1 else -1).coerceAtLeast(0),
                )
            } else c
        }
        persistComments(context, targetId, updated)
        return updated
    }
}

fun openTelegramSupport(context: Context, prefillMessage: String? = null) {
    if (!prefillMessage.isNullOrBlank()) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("AlQimmaSupport", prefillMessage))
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_SUPPORT_URL)))
    }
}
