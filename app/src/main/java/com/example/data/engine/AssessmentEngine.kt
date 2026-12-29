package com.example.data.engine

import android.content.Context
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.ExamQuestion
import org.json.JSONArray
import org.json.JSONObject

enum class QuestionDifficulty(val labelAr: String) {
    EASY("سهل"),
    MEDIUM("متوسط"),
    HARD("متقدم"),
}

/**
 * Answer-key separation models:
 * PublicExamPayload intentionally excludes `correctIndex` and `explanation`
 * so answers are never exposed to the UI layer prior to submission.
 */
data class PublicExamQuestionPayload(
    val index: Int,
    val text: String,
    val options: List<String>,
    val difficulty: QuestionDifficulty = QuestionDifficulty.MEDIUM,
    val topicTag: String = "",
)

data class PublicExamPayload(
    val examId: String,
    val title: String,
    val subject: String,
    val durationMinutes: Int,
    val passPercent: Int,
    val questions: List<PublicExamQuestionPayload>,
)

data class ExamAnswerKeyEntry(
    val index: Int,
    val correctIndex: Int,
    val explanation: String,
    val topicTag: String = "",
)

data class ExamAnswerKey(
    val examId: String,
    val entries: List<ExamAnswerKeyEntry>,
)

data class ExamDraftState(
    val examId: String,
    val answers: Map<Int, Int>,
    val currentQuestionIndex: Int,
    val remainingSeconds: Int,
    val savedAtMs: Long = System.currentTimeMillis(),
)

data class QuestionReviewItem(
    val index: Int,
    val questionText: String,
    val chosenIndex: Int,
    val correctIndex: Int,
    val isCorrect: Boolean,
    val explanation: String,
    val topicTag: String,
)

data class ExamAnalysisReport(
    val examId: String,
    val examTitle: String,
    val subject: String,
    val score: Int,
    val totalQuestions: Int,
    val percent: Int,
    val passed: Boolean,
    val previousBestPercent: Int?,
    val deltaFromPrevious: Int?,
    val weakTopics: List<String>,
    val reviews: List<QuestionReviewItem>,
)

/**
 * Assessment Engine supporting:
 * - Answer key separation before submission
 * - In-progress draft persistence & recovery after disconnect
 * - Question bank filtering by subject/difficulty
 * - Automatic grading & performance analysis with historical comparison
 */
object AssessmentEngine {
    private const val PREFS_NAME = "alqimma_assessment_drafts_v1"

    /** Splits an [Exam] into public question payload and protected answer key. */
    fun splitExam(exam: Exam): Pair<PublicExamPayload, ExamAnswerKey> {
        val publicQuestions = exam.questions.mapIndexed { idx, q ->
            PublicExamQuestionPayload(
                index = idx,
                text = q.text,
                options = q.options,
                difficulty = inferDifficulty(q),
                topicTag = inferTopic(exam.subject, q.text),
            )
        }
        val keyEntries = exam.questions.mapIndexed { idx, q ->
            ExamAnswerKeyEntry(
                index = idx,
                correctIndex = q.correctIndex.toInt(),
                explanation = q.explanation,
                topicTag = inferTopic(exam.subject, q.text),
            )
        }
        return PublicExamPayload(
            examId = exam.id,
            title = exam.title,
            subject = exam.subject,
            durationMinutes = exam.durationMinutes.toInt().coerceAtLeast(1),
            passPercent = exam.passPercent.toInt().coerceIn(1, 100),
            questions = publicQuestions,
        ) to ExamAnswerKey(examId = exam.id, entries = keyEntries)
    }

    /** Grades student selections strictly using the separated [ExamAnswerKey]. */
    fun evaluateSubmission(
        payload: PublicExamPayload,
        answerKey: ExamAnswerKey,
        selectedAnswers: Map<Int, Int>,
        previousAttempts: List<ExamAttempt>,
    ): ExamAnalysisReport {
        val keyByIndex = answerKey.entries.associateBy { it.index }
        val reviews = payload.questions.map { q ->
            val key = keyByIndex[q.index]
            val chosen = selectedAnswers[q.index] ?: -1
            val correct = key?.correctIndex ?: 0
            QuestionReviewItem(
                index = q.index,
                questionText = q.text,
                chosenIndex = chosen,
                correctIndex = correct,
                isCorrect = chosen == correct,
                explanation = key?.explanation.orEmpty(),
                topicTag = key?.topicTag.orEmpty().ifBlank { q.topicTag },
            )
        }
        val total = payload.questions.size.coerceAtLeast(1)
        val score = reviews.count { it.isCorrect }
        val percent = (score * 100) / total
        val passed = percent >= payload.passPercent

        val matchingPrev = previousAttempts.filter {
            it.examId == payload.examId || StudentIntelligenceEngine.sameSubject(it.subject, payload.subject)
        }
        val prevBest = matchingPrev.maxOfOrNull { it.percent.toInt() }
        val delta = prevBest?.let { percent - it }

        val weakTopics = reviews
            .filterNot { it.isCorrect }
            .map { it.topicTag.ifBlank { payload.subject } }
            .distinct()

        return ExamAnalysisReport(
            examId = payload.examId,
            examTitle = payload.title,
            subject = payload.subject,
            score = score,
            totalQuestions = total,
            percent = percent,
            passed = passed,
            previousBestPercent = prevBest,
            deltaFromPrevious = delta,
            weakTopics = weakTopics,
            reviews = reviews,
        )
    }

    /** Builds a custom practice exam from a question pool matching criteria. */
    fun generatePracticeExam(
        title: String,
        subject: String,
        sourceExams: List<Exam>,
        difficulty: QuestionDifficulty? = null,
        maxQuestions: Int = 10,
    ): Exam {
        val pool = sourceExams
            .filter { StudentIntelligenceEngine.sameSubject(it.subject, subject) }
            .flatMap { it.questions }
            .distinctBy { GlobalSearchEngine.normalizeArabic(it.text) }
            .filter { difficulty == null || inferDifficulty(it) == difficulty }
            .take(maxQuestions.coerceIn(1, 50))
        return Exam(
            id = "practice_${subject.hashCode()}_${pool.size}",
            title = title,
            subject = subject,
            durationMinutes = (pool.size * 2L).coerceAtLeast(5L),
            passPercent = 60L,
            questionCount = pool.size.toLong(),
            questions = pool,
        )
    }

    fun inferDifficulty(q: ExamQuestion): QuestionDifficulty {
        val textLen = q.text.length
        return when {
            textLen >= 130 || q.text.contains("احسب") || q.text.contains("استنتج") || q.text.contains("قارن") ->
                QuestionDifficulty.HARD
            textLen <= 55 -> QuestionDifficulty.EASY
            else -> QuestionDifficulty.MEDIUM
        }
    }

    fun inferTopic(subject: String, questionText: String): String {
        val norm = GlobalSearchEngine.normalizeArabic(questionText)
        return when {
            norm.contains("مقاوم") || norm.contains("تيار") || norm.contains("اوم") -> "التيار والمقاومة"
            norm.contains("مغناطيس") || norm.contains("فيض") || norm.contains("ملف") -> "المغناطيسية"
            norm.contains("تفاعل") || norm.contains("اكسد") || norm.contains("حفاز") -> "التفاعلات الكيميائية"
            norm.contains("نحو") || norm.contains("اعراب") || norm.contains("مبتدا") -> "النحو"
            norm.contains("بلاغ") || norm.contains("تشبيه") || norm.contains("استعار") -> "البلاغة"
            norm.contains("grammar") || norm.contains("tense") -> "Grammar"
            else -> subject.ifBlank { "مفاهيم أساسية" }
        }
    }

    // ---- Draft Persistence (Resume Exam Without Losing Progress) ----

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun draftKey(accountKey: String, examId: String) =
        "draft_${safe(accountKey)}_${safe(examId)}"

    private fun safe(raw: String) = raw.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")

    fun saveDraft(context: Context, accountKey: String, draft: ExamDraftState) {
        val answersArr = JSONArray()
        draft.answers.forEach { (k, v) ->
            answersArr.put(JSONObject().apply { put("q", k); put("a", v) })
        }
        val obj = JSONObject().apply {
            put("examId", draft.examId)
            put("answers", answersArr)
            put("currentQuestionIndex", draft.currentQuestionIndex)
            put("remainingSeconds", draft.remainingSeconds)
            put("savedAtMs", draft.savedAtMs)
        }
        prefs(context).edit().putString(draftKey(accountKey, draft.examId), obj.toString()).apply()
    }

    fun loadDraft(context: Context, accountKey: String, examId: String): ExamDraftState? {
        val raw = prefs(context).getString(draftKey(accountKey, examId), null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("answers") ?: JSONArray()
            val map = buildMap {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    put(item.optInt("q"), item.optInt("a"))
                }
            }
            ExamDraftState(
                examId = o.optString("examId"),
                answers = map,
                currentQuestionIndex = o.optInt("currentQuestionIndex", 0),
                remainingSeconds = o.optInt("remainingSeconds", 0),
                savedAtMs = o.optLong("savedAtMs", 0L),
            )
        }.getOrNull()
    }

    fun clearDraft(context: Context, accountKey: String, examId: String) {
        prefs(context).edit().remove(draftKey(accountKey, examId)).apply()
    }
}
