package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

/**
 * Timestamped note saved by a student while watching a lesson inside the in-app player.
 */
data class VideoTimestampNote(
    val id: String = UUID.randomUUID().toString(),
    val lessonId: String = "",
    val timestampSec: Long = 0L,
    val text: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
) {
    val formattedTimestamp: String
        get() = "%02d:%02d".format(timestampSec / 60L, timestampSec % 60L)
}

/**
 * Personal Mistakes Bank entry captured automatically whenever a student answers
 * an exam or competition question incorrectly.
 */
data class MistakeEntry(
    val id: String = UUID.randomUUID().toString(),
    val subject: String = "",
    val examTitle: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val chosenIndex: Int = -1,
    val explanation: String = "",
    val mastered: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

enum class LeagueTier(
    val labelAr: String,
    val minXp: Long,
    val nextXp: Long,
) {
    BRONZE("دوري البرونز", 0L, 250L),
    SILVER("دوري الفضة", 250L, 700L),
    GOLD("دوري الذهب", 700L, 1500L),
    QIMMA("دوري القمّة", 1500L, 3000L);

    fun progressFor(xp: Long): Float {
        if (this == QIMMA) return 1f
        val span = (nextXp - minXp).coerceAtLeast(1L)
        return ((xp - minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    companion object {
        fun forXp(xp: Long): LeagueTier = when {
            xp >= QIMMA.minXp -> QIMMA
            xp >= GOLD.minXp -> GOLD
            xp >= SILVER.minXp -> SILVER
            else -> BRONZE
        }
    }
}

object SmartLearningStores {
    private const val PREFS_NAME = "alqimma_smart_learning_v1"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safeKey(raw: String): String =
        raw.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")

    // ---- Timestamped Video Notes ----

    private fun notesKey(accountKey: String, lessonId: String) =
        "vnotes_${safeKey(accountKey)}_${safeKey(lessonId)}"

    fun loadNotesForLesson(
        context: Context,
        accountKey: String,
        lessonId: String,
    ): List<VideoTimestampNote> {
        val raw = prefs(context).getString(notesKey(accountKey, lessonId), null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        VideoTimestampNote(
                            id = o.optString("id"),
                            lessonId = o.optString("lessonId"),
                            timestampSec = o.optLong("timestampSec"),
                            text = o.optString("text"),
                            createdAtMs = o.optLong("createdAtMs"),
                        )
                    )
                }
            }.sortedBy { it.timestampSec }
        }.getOrDefault(emptyList())
    }

    fun addNoteForLesson(
        context: Context,
        accountKey: String,
        lessonId: String,
        timestampSec: Long,
        text: String,
    ): List<VideoTimestampNote> {
        val clean = text.trim()
        if (clean.isEmpty()) return loadNotesForLesson(context, accountKey, lessonId)
        val updated = (loadNotesForLesson(context, accountKey, lessonId) + VideoTimestampNote(
            lessonId = lessonId,
            timestampSec = timestampSec.coerceAtLeast(0L),
            text = clean,
        )).sortedBy { it.timestampSec }
        saveNotes(context, accountKey, lessonId, updated)
        return updated
    }

    fun deleteNoteForLesson(
        context: Context,
        accountKey: String,
        lessonId: String,
        noteId: String,
    ): List<VideoTimestampNote> {
        val updated = loadNotesForLesson(context, accountKey, lessonId).filterNot { it.id == noteId }
        saveNotes(context, accountKey, lessonId, updated)
        return updated
    }

    private fun saveNotes(
        context: Context,
        accountKey: String,
        lessonId: String,
        notes: List<VideoTimestampNote>,
    ) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("lessonId", n.lessonId)
                    put("timestampSec", n.timestampSec)
                    put("text", n.text)
                    put("createdAtMs", n.createdAtMs)
                }
            )
        }
        prefs(context).edit().putString(notesKey(accountKey, lessonId), arr.toString()).apply()
    }

    // ---- Personal Mistakes Bank ----

    private fun mistakesKey(accountKey: String) = "mistakes_${safeKey(accountKey)}"

    fun loadMistakes(context: Context, accountKey: String): List<MistakeEntry> {
        val raw = prefs(context).getString(mistakesKey(accountKey), null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val optsArr = o.optJSONArray("options") ?: JSONArray()
                    val opts = buildList {
                        for (j in 0 until optsArr.length()) add(optsArr.optString(j))
                    }
                    add(
                        MistakeEntry(
                            id = o.optString("id"),
                            subject = o.optString("subject"),
                            examTitle = o.optString("examTitle"),
                            questionText = o.optString("questionText"),
                            options = opts,
                            correctIndex = o.optInt("correctIndex"),
                            chosenIndex = o.optInt("chosenIndex", -1),
                            explanation = o.optString("explanation"),
                            mastered = o.optBoolean("mastered", false),
                            createdAtMs = o.optLong("createdAtMs"),
                        )
                    )
                }
            }.sortedWith(compareBy<MistakeEntry> { it.mastered }.thenByDescending { it.createdAtMs })
        }.getOrDefault(emptyList())
    }

    fun recordMistakes(
        context: Context,
        accountKey: String,
        newMistakes: List<MistakeEntry>,
    ) {
        if (newMistakes.isEmpty()) return
        val current = loadMistakes(context, accountKey).toMutableList()
        newMistakes.forEach { entry ->
            val existsIdx = current.indexOfFirst { it.questionText == entry.questionText }
            if (existsIdx >= 0) {
                current[existsIdx] = entry.copy(id = current[existsIdx].id, mastered = false)
            } else {
                current.add(0, entry)
            }
        }
        saveMistakes(context, accountKey, current.take(150))
    }

    fun toggleMistakeMastered(
        context: Context,
        accountKey: String,
        mistakeId: String,
    ): List<MistakeEntry> {
        val updated = loadMistakes(context, accountKey).map { m ->
            if (m.id == mistakeId) m.copy(mastered = !m.mastered) else m
        }.sortedWith(compareBy<MistakeEntry> { it.mastered }.thenByDescending { it.createdAtMs })
        saveMistakes(context, accountKey, updated)
        return updated
    }

    fun deleteMistake(
        context: Context,
        accountKey: String,
        mistakeId: String,
    ): List<MistakeEntry> {
        val updated = loadMistakes(context, accountKey).filterNot { it.id == mistakeId }
        saveMistakes(context, accountKey, updated)
        return updated
    }

    fun unmasteredMistakesCount(context: Context, accountKey: String): Int =
        loadMistakes(context, accountKey).count { !it.mastered }

    private fun saveMistakes(
        context: Context,
        accountKey: String,
        list: List<MistakeEntry>,
    ) {
        val arr = JSONArray()
        list.forEach { m ->
            val opts = JSONArray()
            m.options.forEach { opts.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("subject", m.subject)
                    put("examTitle", m.examTitle)
                    put("questionText", m.questionText)
                    put("options", opts)
                    put("correctIndex", m.correctIndex)
                    put("chosenIndex", m.chosenIndex)
                    put("explanation", m.explanation)
                    put("mastered", m.mastered)
                    put("createdAtMs", m.createdAtMs)
                }
            )
        }
        prefs(context).edit().putString(mistakesKey(accountKey), arr.toString()).apply()
    }

    // ---- Quick Comprehension Quiz Flag per Lesson ----

    private fun quizDoneKey(accountKey: String) = "quick_quiz_done_${safeKey(accountKey)}"

    fun isQuickQuizDone(context: Context, accountKey: String, lessonId: String): Boolean {
        val raw = prefs(context).getString(quizDoneKey(accountKey), null) ?: return false
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).any { arr.optString(it) == lessonId }
        }.getOrDefault(false)
    }

    fun markQuickQuizDone(context: Context, accountKey: String, lessonId: String): Boolean {
        val p = prefs(context)
        val raw = p.getString(quizDoneKey(accountKey), null)
        val set = runCatching {
            val arr = if (raw.isNullOrBlank()) JSONArray() else JSONArray(raw)
            buildSet { for (i in 0 until arr.length()) add(arr.optString(i)) }.toMutableSet()
        }.getOrDefault(mutableSetOf())
        val added = set.add(lessonId)
        if (added) {
            p.edit().putString(quizDoneKey(accountKey), JSONArray(set.toList()).toString()).apply()
        }
        return added
    }

    // ---- Egyptian Secondary Exam Countdown ----

    fun daysUntilFinalExams(nowCalendar: Calendar = Calendar.getInstance()): Int {
        val target = Calendar.getInstance().apply {
            set(Calendar.YEAR, nowCalendar.get(Calendar.YEAR))
            set(Calendar.MONTH, Calendar.JUNE)
            set(Calendar.DAY_OF_MONTH, 15)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowCalendar.timeInMillis) {
                add(Calendar.YEAR, 1)
            }
        }
        val diffMs = target.timeInMillis - nowCalendar.timeInMillis
        return (diffMs / (1000L * 60L * 60L * 24L)).toInt().coerceAtLeast(1)
    }

    // ---- Smart Quick Check Questions per Lesson Subject ----

    fun quickQuestionsForLesson(lesson: Lesson): List<ExamQuestion> {
        val s = lesson.subject
        return when {
            s.contains("فيزياء") -> listOf(
                ExamQuestion(
                    text = "أي كمية فيزيائية تُقاس بوحدة الأمبير؟",
                    options = listOf("شدة التيار الكهربي", "فرق الجهد", "المقاومة النوعية", "القدرة الكهربية"),
                    correctIndex = 0L,
                    explanation = "شدة التيار الكهربي تُقاس بوحدة الأمبير (A).",
                ),
                ExamQuestion(
                    text = "عند زيادة طول الموصل للضعف مع ثبوت المساحة ودرجة الحرارة، فإن المقاومة:",
                    options = listOf("تقل للنصف", "تظل ثابتة", "تزداد للضعف", "تنعدم"),
                    correctIndex = 2L,
                    explanation = "المقاومة تتناسب طردياً مع طول الموصل (R ∝ L).",
                ),
                ExamQuestion(
                    text = "أهم خطوة بعد فهم شرح «${lesson.title.take(28)}» هي:",
                    options = listOf("حفظ العنوان فقط", "حل مسائل متدرجة وتدوين الملاحظات", "تأجيل الحل للأسبوع القادم", "الانتقال لمادة أخرى فوراً"),
                    correctIndex = 1L,
                    explanation = "التطبيق المباشر بحل المسائل يثبت القانون في الذاكرة طويلة المدى.",
                ),
            )
            s.contains("كيمياء") -> listOf(
                ExamQuestion(
                    text = "في التفاعل الكيميائي، العامل الحفاز يعمل على:",
                    options = listOf("تغيير حرارة التفاعل", "تقليل طاقة التنشيط", "زيادة كمية النواتج فقط", "إيقاف التفاعل"),
                    correctIndex = 1L,
                    explanation = "العامل الحفاز يوفر مساراً بديلاً بطاقة تنشيط أقل دون أن يتغير تركيبه.",
                ),
                ExamQuestion(
                    text = "العنصر الذي يفقد إلكترونات أثناء التفاعل الكيميائي يُعد:",
                    options = listOf("عامل مختزل (تأكسد)", "عامل مؤكسد (اختزال)", "غاز خامل", "راسب متعادل"),
                    correctIndex = 0L,
                    explanation = "الأكسدة هي فقد إلكترونات، لذا المادة التي تتأكسد هي عامل مختزل.",
                ),
                ExamQuestion(
                    text = "أفضل طريقة لمراجعة «${lesson.subject}» بتركيز:",
                    options = listOf("كتابة المعادلات وتطبيق شروط التفاعل", "القراءة السريعة بدون قلم", "تجاهل المعادلات", "مشاهدة مقطع عشوائي"),
                    correctIndex = 0L,
                    explanation = "تثبيت المعادلات مع شروط التفاعل يضمن الدرجة النهائية.",
                ),
            )
            s.contains("عرب") -> listOf(
                ExamQuestion(
                    text = "الفكرة الأساسية في الإجابة عن أسئلة القراءة المتحررة هي:",
                    options = listOf("التخمين العشوائي", "الاستدلال من سياق الفقرة والدليل النصي", "اختيار أطول إجابة", "تجاهل علامات الترقيم"),
                    correctIndex = 1L,
                    explanation = "كل إجابة صحيحة في القراءة المتحررة تستند إلى دليل واضح داخل النص.",
                ),
                ExamQuestion(
                    text = "في النحو، إعراب الكلمة يعتمد أولاً على:",
                    options = listOf("عدد حروفها", "موقعها ووظيفتها داخل الجملة", "تشكيل الحرف الأول فقط", "نوع الخط"),
                    correctIndex = 1L,
                    explanation = "المعنى والوظيفة النحوية هما المفتاح الأول لإعراب أي كلمة بدقة.",
                ),
                ExamQuestion(
                    text = "بعد مشاهدة درس «${lesson.title.take(26)}» يُنصح بـ:",
                    options = listOf("حل تطبيقات نحوية وبلاغية متنوعة", "إغلاق المذكرة فوراً", "حفظ مثال واحد فقط", "ترك التدريبات"),
                    correctIndex = 0L,
                    explanation = "كثرة التطبيق هي سر التفوق في اللغة العربية.",
                ),
            )
            s.contains("إنجليز") || s.contains("انجليز") -> listOf(
                ExamQuestion(
                    text = "Choose the best strategy to master new English vocabulary:",
                    options = listOf("Read once and forget", "Use each word inside a real sentence", "Ignore pronunciation", "Skip grammar rules"),
                    correctIndex = 1L,
                    explanation = "Using vocabulary inside context locks meaning and collocation together.",
                ),
                ExamQuestion(
                    text = "Before answering a reading passage question, you should:",
                    options = listOf("Guess immediately", "Scan for keywords and context clues", "Only read the last word", "Pick option A always"),
                    correctIndex = 1L,
                    explanation = "Keywords and context clues lead directly to the verified answer.",
                ),
                ExamQuestion(
                    text = "What locks in grammar rules after «${lesson.title.take(22)}»?",
                    options = listOf("Solving focused MCQs and noting mistakes", "Listening without practice", "Memorizing random numbers", "Skipping revision"),
                    correctIndex = 0L,
                    explanation = "Active MCQ practice + reviewing mistakes ensures exam readiness.",
                ),
            )
            else -> listOf(
                ExamQuestion(
                    text = "ما الهدف الأول من تدوين الملاحظات أثناء مشاهدة الدرس داخل التطبيق؟",
                    options = listOf("مراجعة أهم النقاط بسرعة قبل الامتحان", "إضاعة وقت الحصة", "عدم حل الأسئلة", "حذف الفيديو"),
                    correctIndex = 0L,
                    explanation = "الملاحظات المرتبطة بالدقيقة تختصر ساعات من المراجعة قبل الامتحان.",
                ),
                ExamQuestion(
                    text = "إذا أخطأت في سؤال أثناء الامتحان، أين تجده لمراجعته وإتقانه؟",
                    options = listOf("يضيع للأبد", "في بنك الأخطاء الشخصي", "خارج التطبيق", "في الإعدادات"),
                    correctIndex = 1L,
                    explanation = "بنك الأخطاء الشخصي يجمع كل سؤال أخطأت فيه حتى تتقنه تماماً.",
                ),
                ExamQuestion(
                    text = "أفضل خطوة تالية بعد إنهاء «${lesson.title.take(28)}»:",
                    options = listOf("التطبيق بأسئلة وتلخيص الفكرة الرئيسية", "إغلاق التطبيق فوراً", "إهمال المادة", "القفز بدون فهم"),
                    correctIndex = 0L,
                    explanation = "التطبيق الفوري بعد الفهم يرفع نسبة التذكر بشكل كبير.",
                ),
            )
        }
    }
}
