package com.example.data.engine

import android.content.Context
import com.example.data.BaccalaureateTrack
import com.example.data.EducationSystem
import com.example.data.Grade
import com.example.data.GradeScope
import com.example.data.Track
import org.json.JSONArray
import org.json.JSONObject

/**
 * Official Egyptian subject specification with point weight and grading classification
 * aligned with 2025/2026 Ministry of Education frameworks for both:
 * - الثانوية العامة (Thanaweya Amma — 320 total in Grade 3, 5 core subjects per track)
 * - البكالوريا المصرية (Egyptian Baccalaureate — Grade 1 foundation + 4 tracks in Grades 2 & 3)
 */
data class OfficialSubjectSpec(
    val name: String,
    val countsInTotal: Boolean,
    val maxScore: Int = 0,
    val passPercent: Int = 50,
    val isAdvancedLevel: Boolean = false,
    val isElective: Boolean = false,
    val note: String = "",
)

/**
 * Snapshot archived when a student moves from one grade/system/track to the next
 * so historical progress is never lost.
 */
data class ProgressArchiveSnapshot(
    val academicYear: String,
    val system: EducationSystem,
    val grade: Grade,
    val track: Track,
    val bacTrack: BaccalaureateTrack,
    val completedLessons: Int,
    val examsTaken: Int,
    val averageExamPercent: Int,
    val xpEarned: Long,
    val archivedAtMs: Long = System.currentTimeMillis(),
)

/**
 * Central Smart Educational Profile that drives filtering, recommendations,
 * search isolation, library access, and curriculum-grounded AI.
 */
data class AcademicProfile(
    val accountKey: String = "default",
    val system: EducationSystem = EducationSystem.THANAWEya,
    val grade: Grade = Grade.THIRD,
    val track: Track = Track.SCIENCE,
    val bacTrack: BaccalaureateTrack = BaccalaureateTrack.MEDICINE_LIFE,
    val bacElective: String = "",
    val curriculumVersion: String = EducationalIdentityEngine.CURRENT_CURRICULUM_VERSION,
    val academicYear: String = EducationalIdentityEngine.CURRENT_ACADEMIC_YEAR,
    val personalRecommendationsEnabled: Boolean = true,
    val archiveHistory: List<ProgressArchiveSnapshot> = emptyList(),
) {
    /** Canonical track label strictly reflecting the selected system and grade. */
    val effectiveTrackLabel: String
        get() = when {
            grade == Grade.FIRST -> if (system == EducationSystem.BACCALAUREATE) {
                "المرحلة التمهيدية (عام)"
            } else {
                "الصف الأول (عام)"
            }
            system == EducationSystem.BACCALAUREATE -> bacTrack.labelAr
            grade == Grade.SECOND && (track == Track.SCIENCE || track == Track.MATH) -> "الشعبة العلمية"
            else -> track.labelAr
        }

    /** Short badge describing the exact educational identity of the student. */
    val identityBadge: String
        get() = "${system.labelAr} • ${grade.labelAr} • $effectiveTrackLabel"

    /** Normalized key representing the student's isolated curriculum partition. */
    val partitionKey: String
        get() = buildString {
            append(system.name)
            append("|")
            append(grade.name)
            append("|")
            if (grade == Grade.FIRST) {
                append("GENERAL")
            } else if (system == EducationSystem.BACCALAUREATE) {
                append(bacTrack.name)
            } else if (grade == Grade.SECOND && (track == Track.SCIENCE || track == Track.MATH)) {
                append("SCIENCE")
            } else {
                append(track.name)
            }
        }
}

/**
 * Central Personalization & Egyptian Curriculum Matrix Engine.
 * Prevents invalid track selection and guarantees zero cross-system/grade/track leakage.
 */
object EducationalIdentityEngine {
    const val CURRENT_ACADEMIC_YEAR = "2026-2027"
    const val CURRENT_CURRICULUM_VERSION = "eg-moe-2026.1"
    private const val PREFS_NAME = "alqimma_academic_identity_v2"

    /**
     * Produces the exact, unambiguous Arabic academic badge reflecting the student's
     * real selected EducationSystem, Grade, Track/BaccalaureateTrack, and elective.
     * Never falls back to "علمي علوم" when the student picked Baccalaureate or Grade 1.
     */
    fun formatAcademicBadgeAr(rawProfile: AcademicProfile): String {
        val p = normalizeProfile(rawProfile)
        return when (p.system) {
            EducationSystem.THANAWEya -> when (p.grade) {
                Grade.FIRST -> "أولى ثانوي (عام)"
                Grade.SECOND -> "${p.grade.labelAr} • ${p.effectiveTrackLabel}"
                Grade.THIRD -> "${p.grade.labelAr} • ${p.track.labelAr}"
            }
            EducationSystem.BACCALAUREATE -> when (p.grade) {
                Grade.FIRST -> "أولى بكالوريا (السنة التأسيسية)"
                Grade.SECOND -> buildString {
                    append("ثانية بكالوريا • ")
                    append(p.bacTrack.labelAr)
                    if (p.bacElective.isNotBlank()) append(" (${p.bacElective})")
                }
                Grade.THIRD -> "ثالثة بكالوريا • ${p.bacTrack.labelAr}"
            }
        }
    }

    /**
     * Returns ONLY the genuinely valid traditional Thanaweya Amma tracks for a given grade.
     * In Baccalaureate mode, tracks are represented by [availableBaccalaureateTracks].
     */
    fun availableThanaweyaTracks(grade: Grade): List<Track> = when (grade) {
        Grade.FIRST -> listOf(Track.GENERAL)
        Grade.SECOND -> listOf(Track.SCIENCE, Track.LITERARY)
        Grade.THIRD -> listOf(Track.SCIENCE, Track.MATH, Track.LITERARY)
    }

    /**
     * Returns ONLY valid Egyptian Baccalaureate specialized tracks for a given grade.
     * Grade 1 is a mandatory common foundation year (no specialized track yet).
     */
    fun availableBaccalaureateTracks(grade: Grade): List<BaccalaureateTrack> = when (grade) {
        Grade.FIRST -> emptyList()
        Grade.SECOND, Grade.THIRD -> BaccalaureateTrack.entries
    }

    /**
     * Normalizes a possibly stale/invalid profile so grade, system, track, and elective
     * always form a valid Egyptian Ministry of Education combination.
     */
    fun normalizeProfile(profile: AcademicProfile): AcademicProfile {
        val validTrack = if (profile.system == EducationSystem.THANAWEya) {
            val allowed = availableThanaweyaTracks(profile.grade)
            when {
                profile.track in allowed -> profile.track
                profile.grade == Grade.SECOND && profile.track == Track.MATH -> Track.SCIENCE
                else -> allowed.first()
            }
        } else {
            when {
                profile.grade == Grade.FIRST -> Track.GENERAL
                profile.bacTrack == BaccalaureateTrack.MEDICINE_LIFE -> Track.SCIENCE
                profile.bacTrack == BaccalaureateTrack.ENGINEERING_CS -> Track.MATH
                else -> Track.LITERARY
            }
        }

        val validElective = if (
            profile.system == EducationSystem.BACCALAUREATE &&
            profile.grade == Grade.SECOND
        ) {
            val choices = profile.bacTrack.electiveChoices
            if (profile.bacElective in choices) profile.bacElective else choices.first()
        } else {
            ""
        }

        return profile.copy(
            track = validTrack,
            bacElective = validElective,
            curriculumVersion = profile.curriculumVersion.ifBlank { CURRENT_CURRICULUM_VERSION },
            academicYear = profile.academicYear.ifBlank { CURRENT_ACADEMIC_YEAR },
        )
    }

    /**
     * Official curriculum subject list with scores, pass rules, and elective resolution.
     */
    fun officialSubjectsFor(rawProfile: AcademicProfile): List<OfficialSubjectSpec> {
        val profile = normalizeProfile(rawProfile)
        return when (profile.system) {
            EducationSystem.THANAWEya -> thanaweyaSubjects(profile.grade, profile.track)
            EducationSystem.BACCALAUREATE -> baccalaureateSubjects(profile.grade, profile.bacTrack, profile.bacElective)
        }
    }

    fun allowedSubjectNames(rawProfile: AcademicProfile): Set<String> {
        val specs = officialSubjectsFor(rawProfile)
        return buildSet {
            specs.forEach { spec ->
                add(spec.name)
                addAll(subjectAliases(spec.name))
            }
        }
    }

    fun maxTotalScore(rawProfile: AcademicProfile): Int =
        officialSubjectsFor(rawProfile).filter { it.countsInTotal }.sumOf { it.maxScore }

    private fun thanaweyaSubjects(grade: Grade, track: Track): List<OfficialSubjectSpec> = when (grade) {
        Grade.FIRST -> listOf(
            OfficialSubjectSpec("اللغة العربية", countsInTotal = true, maxScore = 80),
            OfficialSubjectSpec("اللغة الإنجليزية", countsInTotal = true, maxScore = 60, note = "اللغة الأجنبية الأولى"),
            OfficialSubjectSpec("الرياضيات", countsInTotal = true, maxScore = 60),
            OfficialSubjectSpec("العلوم المتكاملة", countsInTotal = true, maxScore = 60, note = "دمج الفيزياء والكيمياء والأحياء"),
            OfficialSubjectSpec("التاريخ", countsInTotal = true, maxScore = 60),
            OfficialSubjectSpec("الفلسفة والمنطق", countsInTotal = true, maxScore = 60),
            OfficialSubjectSpec("التربية الدينية", countsInTotal = false, passPercent = 70, note = "نجاح ورسوب خارج المجموع"),
            OfficialSubjectSpec("اللغة الأجنبية الثانية", countsInTotal = false, note = "خارج المجموع"),
            OfficialSubjectSpec("البرمجة وعلوم الحاسب", countsInTotal = false, note = "مهارات رقمية وذكاء اصطناعي"),
            OfficialSubjectSpec("التربية الرياضية", countsInTotal = false, note = "نشاط إجباري"),
        )
        Grade.SECOND -> {
            val common = listOf(
                OfficialSubjectSpec("اللغة العربية", countsInTotal = true, maxScore = 80),
                OfficialSubjectSpec("اللغة الإنجليزية", countsInTotal = true, maxScore = 60, note = "اللغة الأجنبية الأولى"),
            )
            val branch = if (track == Track.LITERARY) {
                listOf(
                    OfficialSubjectSpec("التاريخ", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الجغرافيا", countsInTotal = true, maxScore = 60, note = "جغرافيا التنمية"),
                    OfficialSubjectSpec("علم النفس", countsInTotal = true, maxScore = 60, note = "علم النفس والاجتماع"),
                    OfficialSubjectSpec("الرياضيات", countsInTotal = true, maxScore = 60),
                )
            } else {
                listOf(
                    OfficialSubjectSpec("الرياضيات", countsInTotal = true, maxScore = 60, note = "محتوى مطوّر موحد"),
                    OfficialSubjectSpec("الفيزياء", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الكيمياء", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الأحياء", countsInTotal = true, maxScore = 60),
                )
            }
            val outside = listOf(
                OfficialSubjectSpec("التربية الدينية", countsInTotal = false, passPercent = 70, note = "نجاح ورسوب"),
                OfficialSubjectSpec("اللغة الأجنبية الثانية", countsInTotal = false, note = "خارج المجموع"),
            )
            common + branch + outside
        }
        Grade.THIRD -> {
            val common = listOf(
                OfficialSubjectSpec("اللغة العربية", countsInTotal = true, maxScore = 80),
                OfficialSubjectSpec("اللغة الإنجليزية", countsInTotal = true, maxScore = 60, note = "اللغة الأجنبية الأولى"),
            )
            val branch = when (track) {
                Track.MATH -> listOf(
                    OfficialSubjectSpec("الرياضيات", countsInTotal = true, maxScore = 60, note = "البحتة والتطبيقية معاً"),
                    OfficialSubjectSpec("الفيزياء", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الكيمياء", countsInTotal = true, maxScore = 60),
                )
                Track.LITERARY -> listOf(
                    OfficialSubjectSpec("التاريخ", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الجغرافيا", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الإحصاء", countsInTotal = true, maxScore = 60),
                )
                else -> listOf(
                    OfficialSubjectSpec("الأحياء", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الكيمياء", countsInTotal = true, maxScore = 60),
                    OfficialSubjectSpec("الفيزياء", countsInTotal = true, maxScore = 60),
                )
            }
            val outside = listOf(
                OfficialSubjectSpec("التربية الدينية", countsInTotal = false, passPercent = 70, note = "نسبة النجاح 70%"),
                OfficialSubjectSpec("اللغة الأجنبية الثانية", countsInTotal = false, note = "نجاح ورسوب خارج المجموع"),
                OfficialSubjectSpec("التربية الوطنية", countsInTotal = false, note = "نجاح ورسوب خارج المجموع"),
            )
            common + branch + outside
        }
    }

    private fun baccalaureateSubjects(
        grade: Grade,
        bacTrack: BaccalaureateTrack,
        chosenElective: String,
    ): List<OfficialSubjectSpec> = when (grade) {
        Grade.FIRST -> listOf(
            OfficialSubjectSpec("اللغة العربية", countsInTotal = false, note = "مرحلة تمهيدية - لا تُضاف للمجموع النهائي"),
            OfficialSubjectSpec("اللغة الإنجليزية", countsInTotal = false, note = "اللغة الأجنبية الأولى"),
            OfficialSubjectSpec("الرياضيات", countsInTotal = false, note = "تأسيسي"),
            OfficialSubjectSpec("العلوم المتكاملة", countsInTotal = false, note = "تأسيسي"),
            OfficialSubjectSpec("التاريخ", countsInTotal = false, note = "التاريخ المصري"),
            OfficialSubjectSpec("الفلسفة والمنطق", countsInTotal = false, note = "تأسيسي"),
            OfficialSubjectSpec("التربية الدينية", countsInTotal = false, passPercent = 70),
            OfficialSubjectSpec("اللغة الأجنبية الثانية", countsInTotal = false, note = "مهارات لغوية"),
            OfficialSubjectSpec("البرمجة وعلوم الحاسب", countsInTotal = false, note = "والذكاء الاصطناعي"),
        )
        Grade.SECOND -> {
            val elective = chosenElective.ifBlank { bacTrack.electiveChoices.first() }
            listOf(
                OfficialSubjectSpec("اللغة العربية", countsInTotal = true, maxScore = 100),
                OfficialSubjectSpec("اللغة الإنجليزية", countsInTotal = true, maxScore = 100, note = "اللغة الأجنبية الأولى"),
                OfficialSubjectSpec("التاريخ", countsInTotal = true, maxScore = 100, note = "التاريخ المصري"),
                OfficialSubjectSpec(elective, countsInTotal = true, maxScore = 100, isElective = true, note = "مادة اختيارية ضمن مسار ${bacTrack.labelAr}"),
                OfficialSubjectSpec("الثقافة المالية", countsInTotal = false, note = "شهادة اجتياز لجميع المسارات"),
                OfficialSubjectSpec("التربية الرياضية", countsInTotal = false, note = "عملي إجباري"),
            )
        }
        Grade.THIRD -> {
            val advanced = when (bacTrack) {
                BaccalaureateTrack.MEDICINE_LIFE -> listOf(
                    OfficialSubjectSpec("الأحياء", countsInTotal = true, maxScore = 100, isAdvancedLevel = true, note = "مستوى متقدم"),
                    OfficialSubjectSpec("الكيمياء", countsInTotal = true, maxScore = 100, isAdvancedLevel = true, note = "مستوى متقدم"),
                )
                BaccalaureateTrack.ENGINEERING_CS -> listOf(
                    OfficialSubjectSpec("الرياضيات", countsInTotal = true, maxScore = 100, isAdvancedLevel = true, note = "مستوى متقدم"),
                    OfficialSubjectSpec("الفيزياء", countsInTotal = true, maxScore = 100, isAdvancedLevel = true, note = "مستوى متقدم"),
                )
                BaccalaureateTrack.BUSINESS -> listOf(
                    OfficialSubjectSpec("الاقتصاد", countsInTotal = true, maxScore = 100, isAdvancedLevel = true, note = "مستوى متقدم"),
                    OfficialSubjectSpec("الرياضيات", countsInTotal = true, maxScore = 100, isAdvancedLevel = false),
                )
                BaccalaureateTrack.ARTS_HUMANITIES -> listOf(
                    OfficialSubjectSpec("الجغرافيا", countsInTotal = true, maxScore = 100, isAdvancedLevel = true, note = "مستوى متقدم"),
                    OfficialSubjectSpec("الإحصاء", countsInTotal = true, maxScore = 100, isAdvancedLevel = false),
                )
            }
            advanced + OfficialSubjectSpec("التربية الدينية", countsInTotal = false, passPercent = 70, note = "نجاح ورسوب 70%")
        }
    }

    /**
     * Maps official subject titles to equivalent labels used in legacy seeded lessons/exams
     * (e.g., "الرياضيات البحتة" & "الرياضيات التطبيقية" both belong to "الرياضيات").
     */
    fun subjectAliases(subject: String): Set<String> {
        val clean = normalizeArabicBasic(subject)
        return when {
            clean.contains("رياض") -> setOf("الرياضيات", "الرياضيات البحتة", "الرياضيات التطبيقية", "رياضيات")
            clean.contains("انجليز") -> setOf("اللغة الإنجليزية", "اللغة الانجليزية", "اللغة الأجنبية الأولى", "إنجليزي")
            clean.contains("عرب") -> setOf("اللغة العربية", "عربي")
            clean.contains("تاريخ") -> setOf("التاريخ", "التاريخ المصري")
            clean.contains("نفس") -> setOf("علم النفس", "علم النفس والاجتماع")
            clean.contains("برمج") || clean.contains("حاسب") -> setOf("البرمجة وعلوم الحاسب", "البرمجة والذكاء الاصطناعي")
            clean.contains("جغراف") -> setOf("الجغرافيا", "جغرافيا التنمية")
            clean.contains("علوم متكامل") -> setOf("العلوم المتكاملة", "الفيزياء", "الكيمياء", "الأحياء")
            else -> setOf(subject.trim())
        }
    }

    fun isSubjectMatch(profile: AcademicProfile, contentSubject: String): Boolean {
        val cleanContent = normalizeArabicBasic(contentSubject)
        if (cleanContent.isBlank() || cleanContent == "عام") return true
        val allowed = allowedSubjectNames(profile).map(::normalizeArabicBasic)
        return allowed.any { target ->
            cleanContent == target || cleanContent.contains(target) || target.contains(cleanContent)
        }
    }

    /**
     * Central strict isolation predicate ensuring ZERO content leakage across
     * education systems, grades, or tracks.
     */
    fun isContentAllowed(
        rawProfile: AcademicProfile,
        contentGrade: String,
        contentTrack: String = Track.GENERAL.name,
        contentSubject: String = "",
        contentSystemTag: String = "ALL",
    ): Boolean {
        val profile = normalizeProfile(rawProfile)

        // 1. Education system check (ALL allows shared Ministry subjects like Arabic/English/Physics)
        val sysTag = contentSystemTag.uppercase()
        if (sysTag != "ALL" && sysTag != profile.system.name) {
            return false
        }

        // 2. Grade isolation (ALL/GradeScope.ALL matches every grade)
        val gradeScope = GradeScope.safeParse(contentGrade)
        if (gradeScope != GradeScope.ALL && gradeScope.name != profile.grade.name) {
            return false
        }

        // 3. Track isolation
        val parsedTrack = Track.entries.firstOrNull { it.name == contentTrack } ?: Track.GENERAL
        val trackOk = when {
            parsedTrack == Track.GENERAL -> true
            profile.grade == Grade.FIRST -> parsedTrack == Track.GENERAL
            profile.system == EducationSystem.BACCALAUREATE -> when (profile.bacTrack) {
                BaccalaureateTrack.MEDICINE_LIFE -> parsedTrack == Track.SCIENCE ||
                    (profile.grade == Grade.SECOND && profile.bacElective == "الرياضيات" && parsedTrack == Track.MATH)
                BaccalaureateTrack.ENGINEERING_CS -> parsedTrack == Track.MATH || parsedTrack == Track.SCIENCE
                BaccalaureateTrack.BUSINESS -> parsedTrack == Track.MATH || parsedTrack == Track.LITERARY
                BaccalaureateTrack.ARTS_HUMANITIES -> parsedTrack == Track.LITERARY
            }
            profile.grade == Grade.SECOND && (profile.track == Track.SCIENCE || profile.track == Track.MATH) ->
                parsedTrack == Track.SCIENCE || parsedTrack == Track.MATH
            else -> parsedTrack == profile.track
        }
        if (!trackOk) return false

        // 4. Subject allowlist check (if subject is explicitly provided)
        if (contentSubject.isNotBlank() && contentSubject != "عام") {
            return isSubjectMatch(profile, contentSubject)
        }
        return true
    }

    /**
     * Promotes a student to the next grade/track while archiving their historical
     * achievement snapshot so progress across years is preserved.
     */
    fun promoteStudent(
        current: AcademicProfile,
        targetSystem: EducationSystem = current.system,
        targetGrade: Grade,
        targetTrack: Track = current.track,
        targetBacTrack: BaccalaureateTrack = current.bacTrack,
        targetBacElective: String = current.bacElective,
        completedLessons: Int,
        examsTaken: Int,
        averageExamPercent: Int,
        xpEarned: Long,
        newAcademicYear: String = nextAcademicYear(current.academicYear),
    ): AcademicProfile {
        val snapshot = ProgressArchiveSnapshot(
            academicYear = current.academicYear,
            system = current.system,
            grade = current.grade,
            track = current.track,
            bacTrack = current.bacTrack,
            completedLessons = completedLessons,
            examsTaken = examsTaken,
            averageExamPercent = averageExamPercent,
            xpEarned = xpEarned,
        )
        return normalizeProfile(
            current.copy(
                system = targetSystem,
                grade = targetGrade,
                track = targetTrack,
                bacTrack = targetBacTrack,
                bacElective = targetBacElective,
                academicYear = newAcademicYear,
                archiveHistory = (listOf(snapshot) + current.archiveHistory).take(10),
            )
        )
    }

    fun nextAcademicYear(currentYear: String): String {
        val parts = currentYear.split("-")
        val start = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val end = parts.getOrNull(1)?.toIntOrNull() ?: (start + 1)
        return "${start + 1}-${end + 1}"
    }

    /** Lightweight Arabic normalizer used by identity & matching checks. */
    fun normalizeArabicBasic(raw: String): String = raw
        .trim()
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "") // tashkeel + tatweel
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace('ؤ', 'و')
        .replace('ئ', 'ي')
        .lowercase()
        .replace(Regex("\\s+"), " ")

    // ---- Persistence per account ----

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun key(accountKey: String) =
        "profile_${accountKey.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")}"

    fun loadProfile(context: Context, accountKey: String, fallback: AcademicProfile? = null): AcademicProfile {
        val raw = prefs(context).getString(key(accountKey), null)
            ?: return normalizeProfile(fallback ?: AcademicProfile(accountKey = accountKey))
        return runCatching {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("archiveHistory") ?: JSONArray()
            val history = buildList {
                for (i in 0 until arr.length()) {
                    val h = arr.optJSONObject(i) ?: continue
                    add(
                        ProgressArchiveSnapshot(
                            academicYear = h.optString("academicYear"),
                            system = EducationSystem.safeParse(h.optString("system")),
                            grade = Grade.safeParse(h.optString("grade")),
                            track = Track.safeParse(h.optString("track")),
                            bacTrack = BaccalaureateTrack.safeParse(h.optString("bacTrack")),
                            completedLessons = h.optInt("completedLessons"),
                            examsTaken = h.optInt("examsTaken"),
                            averageExamPercent = h.optInt("averageExamPercent"),
                            xpEarned = h.optLong("xpEarned"),
                            archivedAtMs = h.optLong("archivedAtMs"),
                        )
                    )
                }
            }
            normalizeProfile(
                AcademicProfile(
                    accountKey = accountKey,
                    system = EducationSystem.safeParse(o.optString("system")),
                    grade = Grade.safeParse(o.optString("grade")),
                    track = Track.safeParse(o.optString("track")),
                    bacTrack = BaccalaureateTrack.safeParse(o.optString("bacTrack")),
                    bacElective = o.optString("bacElective"),
                    curriculumVersion = o.optString("curriculumVersion", CURRENT_CURRICULUM_VERSION),
                    academicYear = o.optString("academicYear", CURRENT_ACADEMIC_YEAR),
                    personalRecommendationsEnabled = o.optBoolean("personalRecommendationsEnabled", true),
                    archiveHistory = history,
                )
            )
        }.getOrDefault(normalizeProfile(fallback ?: AcademicProfile(accountKey = accountKey)))
    }

    fun saveProfile(context: Context, rawProfile: AcademicProfile): AcademicProfile {
        val clean = normalizeProfile(rawProfile)
        val arr = JSONArray()
        clean.archiveHistory.forEach { h ->
            arr.put(
                JSONObject().apply {
                    put("academicYear", h.academicYear)
                    put("system", h.system.name)
                    put("grade", h.grade.name)
                    put("track", h.track.name)
                    put("bacTrack", h.bacTrack.name)
                    put("completedLessons", h.completedLessons)
                    put("examsTaken", h.examsTaken)
                    put("averageExamPercent", h.averageExamPercent)
                    put("xpEarned", h.xpEarned)
                    put("archivedAtMs", h.archivedAtMs)
                }
            )
        }
        val o = JSONObject().apply {
            put("system", clean.system.name)
            put("grade", clean.grade.name)
            put("track", clean.track.name)
            put("bacTrack", clean.bacTrack.name)
            put("bacElective", clean.bacElective)
            put("curriculumVersion", clean.curriculumVersion)
            put("academicYear", clean.academicYear)
            put("personalRecommendationsEnabled", clean.personalRecommendationsEnabled)
            put("archiveHistory", arr)
        }
        prefs(context).edit().putString(key(clean.accountKey), o.toString()).apply()
        return clean
    }
}
