package com.example.data.engine

import com.example.data.Exam
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.MistakeEntry
import com.example.data.StudyShort

enum class RecommendationType(val labelAr: String) {
    NEXT_LESSON("المحاضرة التالية"),
    ERROR_REVIEW("مراجعة أخطائك"),
    PRACTICE_EXAM("اختبار مناسب لمستواك"),
    SUPPORT_FILE("ملف ومذكرة مساعدة"),
    QUICK_SHORT("معلومة سريعة"),
}

data class LearningRecommendation(
    val id: String,
    val type: RecommendationType,
    val title: String,
    val subject: String,
    val reasonAr: String,
    val targetId: String,
    val priorityScore: Int,
)

/**
 * Personalized Recommendation Engine strictly honoring:
 * - Student's AcademicProfile (system, grade, track, subjects)
 * - Actual learning intelligence data (watched lessons, mistakes, exam gaps)
 * - User opt-out toggle (`personalRecommendationsEnabled`)
 */
object RecommendationEngine {

    fun generate(
        rawProfile: AcademicProfile,
        intelligence: StudentIntelligenceSnapshot,
        lessons: List<Lesson>,
        watchedLessonIds: Set<String>,
        exams: List<Exam>,
        libraryItems: List<LibraryItem>,
        shorts: List<StudyShort>,
        mistakes: List<MistakeEntry>,
        limit: Int = 8,
    ): List<LearningRecommendation> {
        val profile = EducationalIdentityEngine.normalizeProfile(rawProfile)
        if (!profile.personalRecommendationsEnabled) return emptyList()

        val recs = mutableListOf<LearningRecommendation>()

        // 1. Error-based reviews (highest priority — backed by real mistakes)
        val mistakesBySubject = mistakes.filter { !it.mastered }.groupBy { it.subject }
        mistakesBySubject.entries
            .sortedByDescending { it.value.size }
            .take(2)
            .forEach { (subject, list) ->
                if (EducationalIdentityEngine.isSubjectMatch(profile, subject)) {
                    recs += LearningRecommendation(
                        id = "rec_err_$subject",
                        type = RecommendationType.ERROR_REVIEW,
                        title = "راجع ${list.size} أخطاء في $subject",
                        subject = subject,
                        reasonAr = "مبنية على إجابات غير صحيحة مسجلة في بنك الأخطاء الخاص بك.",
                        targetId = subject,
                        priorityScore = 100 + list.size.coerceAtMost(20),
                    )
                }
            }

        // 2. Next uncompleted lesson in weak subjects first, then ordered curriculum
        val weakSubjects = intelligence.subjectsNeedingReview.map { it.subject }
        val allowedLessons = lessons.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, it.track, it.subject) &&
                it.id !in watchedLessonIds
        }
        allowedLessons
            .sortedWith(
                compareByDescending<Lesson> { l -> weakSubjects.any { StudentIntelligenceEngine.sameSubject(it, l.subject) } }
                    .thenBy { it.orderIndex }
            )
            .take(3)
            .forEachIndexed { idx, lesson ->
                val isWeak = weakSubjects.any { StudentIntelligenceEngine.sameSubject(it, lesson.subject) }
                recs += LearningRecommendation(
                    id = "rec_lesson_${lesson.id}",
                    type = RecommendationType.NEXT_LESSON,
                    title = lesson.title,
                    subject = lesson.subject,
                    reasonAr = if (isWeak) {
                        "مادة تحتاج مراجعة وفقاً لنتائجك وملاحظاتك الأخيرة."
                    } else {
                        "المحاضرة التالية المتوافقة مع ${profile.effectiveTrackLabel}."
                    },
                    targetId = lesson.id,
                    priorityScore = (if (isWeak) 95 else 82) - idx,
                )
            }

        // 3. Practice exams for subjects needing review or matching profile
        val allowedExams = exams.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, it.track, it.subject)
        }
        allowedExams
            .sortedByDescending { e -> weakSubjects.any { StudentIntelligenceEngine.sameSubject(it, e.subject) } }
            .take(2)
            .forEachIndexed { idx, exam ->
                recs += LearningRecommendation(
                    id = "rec_exam_${exam.id}",
                    type = RecommendationType.PRACTICE_EXAM,
                    title = exam.title,
                    subject = exam.subject,
                    reasonAr = "اختبار تدريبي لتقييم فهمك في ${exam.subject} (${exam.questions.size} سؤال).",
                    targetId = exam.id,
                    priorityScore = 76 - idx,
                )
            }

        // 4. Support library files
        libraryItems.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, contentSubject = it.subject)
        }.take(2).forEachIndexed { idx, item ->
            recs += LearningRecommendation(
                id = "rec_lib_${item.id}",
                type = RecommendationType.SUPPORT_FILE,
                title = item.title,
                subject = item.subject,
                reasonAr = "مذكرة/مرجع مساعد متوافق مع صفك ومسارك.",
                targetId = item.id,
                priorityScore = 64 - idx,
            )
        }

        // 5. Quick shorts matching profile
        shorts.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, contentSubject = it.subject)
        }.take(1).forEach { short ->
            recs += LearningRecommendation(
                id = "rec_short_${short.id}",
                type = RecommendationType.QUICK_SHORT,
                title = short.title,
                subject = short.subject,
                reasonAr = "مراجعة بصرية سريعة في ${short.durationSec} ثانية.",
                targetId = short.id,
                priorityScore = 52,
            )
        }

        return recs.sortedByDescending { it.priorityScore }.take(limit)
    }
}
