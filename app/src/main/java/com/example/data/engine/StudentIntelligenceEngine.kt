package com.example.data.engine

import com.example.data.ExamAttempt
import com.example.data.Lesson
import com.example.data.MistakeEntry
import com.example.data.StudyTask

/**
 * Per-subject mastery metrics computed strictly from real student activity data.
 */
data class SubjectMasteryReport(
    val subject: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val remainingLessons: Int,
    val averageExamPercent: Int?,
    val attemptsCount: Int,
    val unmasteredMistakesCount: Int,
    val trendDeltaPercent: Int?,
    val masteryScore: Int,
    val needsReview: Boolean,
    val reasonAr: String,
) {
    val completionFraction: Float
        get() = if (totalLessons <= 0) 0f else (completedLessons.toFloat() / totalLessons.toFloat()).coerceIn(0f, 1f)
}

enum class NextStepKind(val labelAr: String) {
    REVIEW_MISTAKES("مراجعة أخطاء"),
    CONTINUE_LESSON("استكمال درس"),
    TAKE_EXAM("اختبار قياس مستوى"),
    COMPLETE_TASK("مهمة في جدولك"),
    START_FRESH("ابدأ التعلم"),
}

data class NextStepAction(
    val kind: NextStepKind,
    val title: String,
    val subtitle: String,
    val subject: String,
    val targetLessonId: String? = null,
)

data class StudentIntelligenceSnapshot(
    val profileIdentity: String,
    val completedLessonsCount: Int,
    val totalAvailableLessons: Int,
    val pendingLessonsCount: Int,
    val overallCompletionPercent: Int,
    val examsTakenCount: Int,
    val overallAverageExamPercent: Int?,
    val unmasteredMistakesCount: Int,
    val pendingTasksCount: Int,
    val activeDaysLastWeek: Int,
    val subjects: List<SubjectMasteryReport>,
    val subjectsNeedingReview: List<SubjectMasteryReport>,
    val nextStep: NextStepAction,
    val hasEnoughData: Boolean,
)

/**
 * Data-driven Student Intelligence Engine.
 * NEVER fabricates random evaluations or ungrounded conclusions — every score
 * derives mathematically from real completed lessons, exam attempts, mistakes, and tasks.
 */
object StudentIntelligenceEngine {

    fun analyze(
        rawProfile: AcademicProfile,
        lessons: List<Lesson>,
        watchedLessonIds: Set<String>,
        attempts: List<ExamAttempt>,
        mistakes: List<MistakeEntry>,
        tasks: List<StudyTask>,
        nowMs: Long = System.currentTimeMillis(),
    ): StudentIntelligenceSnapshot {
        val profile = EducationalIdentityEngine.normalizeProfile(rawProfile)

        // Filter strictly to authorized profile content
        val profileLessons = lessons.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent(nowMs = nowMs) &&
                EducationalIdentityEngine.isContentAllowed(
                    rawProfile = profile,
                    contentGrade = it.grade,
                    contentTrack = it.track,
                    contentSubject = it.subject,
                )
        }

        val officialSpecs = EducationalIdentityEngine.officialSubjectsFor(profile)
        val trackedSubjectNames = buildList {
            officialSpecs.filter { it.countsInTotal }.forEach { add(it.name) }
            profileLessons.map { it.subject }.forEach { s ->
                if (s.isNotBlank() && none { sameSubject(it, s) }) add(s)
            }
        }.distinct()

        val subjectReports = trackedSubjectNames.map { subject ->
            val subjLessons = profileLessons.filter { sameSubject(it.subject, subject) }
            val completed = subjLessons.count { it.id in watchedLessonIds }
            val total = subjLessons.size
            val subjAttempts = attempts
                .filter { sameSubject(it.subject, subject) }
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            val avgScore = if (subjAttempts.isNotEmpty()) {
                subjAttempts.map { it.percent.toInt().coerceIn(0, 100) }.average().toInt()
            } else {
                null
            }
            val trendDelta = if (subjAttempts.size >= 2) {
                (subjAttempts[0].percent - subjAttempts[1].percent).toInt()
            } else {
                null
            }
            val openMistakes = mistakes.count { !it.mastered && sameSubject(it.subject, subject) }

            val completionPct = if (total > 0) (completed * 100) / total else 0
            val masteryScore = when {
                avgScore != null && total > 0 ->
                    ((avgScore * 0.65f) + (completionPct * 0.35f) - (openMistakes * 5)).toInt().coerceIn(0, 100)
                avgScore != null ->
                    (avgScore - (openMistakes * 5)).coerceIn(0, 100)
                total > 0 ->
                    (completionPct - (openMistakes * 5)).coerceIn(0, 100)
                else -> 0
            }

            val needsReview = (avgScore != null && avgScore < 65) ||
                openMistakes >= 2 ||
                (trendDelta != null && trendDelta <= -10)

            val reasonAr = when {
                openMistakes >= 2 -> "لديك $openMistakes أخطاء غير متقنة في هذه المادة"
                avgScore != null && avgScore < 65 -> "متوسط امتحاناتك $avgScore% ويحتاج مراجعة"
                trendDelta != null && trendDelta <= -10 -> "انخفاض ${-trendDelta}% عن آخر محاولة"
                total > 0 && completed < total -> "متبقي ${total - completed} درس لإتمام المادة"
                total > 0 && completed == total -> "أتممت جميع الدروس المتاحة في المادة"
                else -> "لا توجد محاولات أو دروس مسجلة بعد"
            }

            SubjectMasteryReport(
                subject = subject,
                completedLessons = completed,
                totalLessons = total,
                remainingLessons = (total - completed).coerceAtLeast(0),
                averageExamPercent = avgScore,
                attemptsCount = subjAttempts.size,
                unmasteredMistakesCount = openMistakes,
                trendDeltaPercent = trendDelta,
                masteryScore = masteryScore,
                needsReview = needsReview,
                reasonAr = reasonAr,
            )
        }.sortedWith(
            compareByDescending<SubjectMasteryReport> { it.needsReview }
                .thenByDescending { it.unmasteredMistakesCount }
                .thenByDescending { it.totalLessons > 0 }
                .thenBy { it.masteryScore }
        )

        val completedCount = profileLessons.count { it.id in watchedLessonIds }
        val overallCompletion = if (profileLessons.isNotEmpty()) {
            (completedCount * 100) / profileLessons.size
        } else 0
        val overallAvg = if (attempts.isNotEmpty()) {
            attempts.map { it.percent.toInt().coerceIn(0, 100) }.average().toInt()
        } else null
        val openMistakesTotal = mistakes.count { !it.mastered }
        val pendingTasks = tasks.filter { !it.completed }

        val sevenDaysAgo = nowMs - (7L * 24L * 60L * 60L * 1000L)
        val activeDayBuckets = buildSet {
            attempts.forEach { a ->
                val t = a.createdAt?.toDate()?.time ?: 0L
                if (t >= sevenDaysAgo) add(t / (24L * 60L * 60L * 1000L))
            }
            mistakes.forEach { m ->
                if (m.createdAtMs >= sevenDaysAgo) add(m.createdAtMs / (24L * 60L * 60L * 1000L))
            }
        }

        val needsReviewList = subjectReports.filter { it.needsReview }
        val nextStep = computeNextStep(
            subjectReports = subjectReports,
            needsReview = needsReviewList,
            profileLessons = profileLessons,
            watchedLessonIds = watchedLessonIds,
            pendingTasks = pendingTasks,
            openMistakesTotal = openMistakesTotal,
        )

        return StudentIntelligenceSnapshot(
            profileIdentity = profile.identityBadge,
            completedLessonsCount = completedCount,
            totalAvailableLessons = profileLessons.size,
            pendingLessonsCount = (profileLessons.size - completedCount).coerceAtLeast(0),
            overallCompletionPercent = overallCompletion,
            examsTakenCount = attempts.size,
            overallAverageExamPercent = overallAvg,
            unmasteredMistakesCount = openMistakesTotal,
            pendingTasksCount = pendingTasks.size,
            activeDaysLastWeek = activeDayBuckets.size,
            subjects = subjectReports,
            subjectsNeedingReview = needsReviewList,
            nextStep = nextStep,
            hasEnoughData = completedCount > 0 || attempts.isNotEmpty() || openMistakesTotal > 0,
        )
    }

    private fun computeNextStep(
        subjectReports: List<SubjectMasteryReport>,
        needsReview: List<SubjectMasteryReport>,
        profileLessons: List<Lesson>,
        watchedLessonIds: Set<String>,
        pendingTasks: List<StudyTask>,
        openMistakesTotal: Int,
    ): NextStepAction {
        val topWeak = needsReview.firstOrNull()
        if (topWeak != null && topWeak.unmasteredMistakesCount >= 2) {
            return NextStepAction(
                kind = NextStepKind.REVIEW_MISTAKES,
                title = "راجع أخطاءك في ${topWeak.subject}",
                subtitle = "لديك ${topWeak.unmasteredMistakesCount} أسئلة غير متقنة مسجلة من محاولاتك السابقة.",
                subject = topWeak.subject,
            )
        }

        val nextUnwatched = profileLessons
            .sortedWith(compareBy<Lesson> { it.orderIndex }.thenBy { it.subject })
            .firstOrNull { it.id !in watchedLessonIds }
        if (nextUnwatched != null) {
            return NextStepAction(
                kind = NextStepKind.CONTINUE_LESSON,
                title = "استكمل درس: ${nextUnwatched.title}",
                subtitle = "${nextUnwatched.subject} • ${nextUnwatched.unitName.ifBlank { "الدرس التالي في خطتك" }}",
                subject = nextUnwatched.subject,
                targetLessonId = nextUnwatched.id,
            )
        }

        if (pendingTasks.isNotEmpty()) {
            val task = pendingTasks.first()
            return NextStepAction(
                kind = NextStepKind.COMPLETE_TASK,
                title = task.title,
                subtitle = "${task.subject} • ${task.dueLabel.ifBlank { "مهمة مجدولة" }}",
                subject = task.subject,
            )
        }

        if (openMistakesTotal > 0) {
            return NextStepAction(
                kind = NextStepKind.REVIEW_MISTAKES,
                title = "تصفية بنك الأخطاء ($openMistakesTotal)",
                subtitle = "أتقن الأسئلة التي أخطأت فيها سابقاً لرفع مستواك.",
                subject = subjectReports.firstOrNull()?.subject ?: "عام",
            )
        }

        return NextStepAction(
            kind = NextStepKind.START_FRESH,
            title = "اختبر مستواك اليوم",
            subtitle = "اختر امتحاناً قصيراً لتفعيل لوحة التحليل الشخصي ببياناتك.",
            subject = subjectReports.firstOrNull()?.subject ?: "عام",
        )
    }

    internal fun sameSubject(a: String, b: String): Boolean {
        val na = EducationalIdentityEngine.normalizeArabicBasic(a)
        val nb = EducationalIdentityEngine.normalizeArabicBasic(b)
        if (na.isBlank() || nb.isBlank()) return false
        if (na == nb) return true
        val aliasesA = EducationalIdentityEngine.subjectAliases(a).map(EducationalIdentityEngine::normalizeArabicBasic)
        return nb in aliasesA || na.contains(nb) || nb.contains(na)
    }
}
