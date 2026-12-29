package com.example.data

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import com.example.data.engine.RagCitation
import com.example.data.engine.RagContextBundle
import org.json.JSONObject
import kotlin.math.max

private const val TAG = "NibrasAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class NibrasMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val imageAttached: Boolean = false,
    val citations: List<RagCitation> = emptyList(),
)

sealed interface NibrasQuizState {
    data object Idle : NibrasQuizState
    data object Loading : NibrasQuizState
    data class Ready(val title: String, val questions: List<ExamQuestion>) : NibrasQuizState
    data class Error(val message: String) : NibrasQuizState
}

sealed interface NibrasFlashcardsState {
    data object Idle : NibrasFlashcardsState
    data object Loading : NibrasFlashcardsState
    data class Ready(val title: String, val cards: List<FlashcardItem>) : NibrasFlashcardsState
    data class Error(val message: String) : NibrasFlashcardsState
}

sealed interface NibrasStudyPlanState {
    data object Idle : NibrasStudyPlanState
    data object Loading : NibrasStudyPlanState
    data class Ready(val summary: String, val tasks: List<StudyPlanSuggestion>) : NibrasStudyPlanState
    data class Error(val message: String) : NibrasStudyPlanState
}

class NibrasAiViewModel : ViewModel() {
    private val systemPrompt = content {
        text(
            "أنت «نِبراس»، المساعد التعليمي الذكي لمنصة «القمة» لطلاب المرحلة الثانوية في مصر " +
                "(الأول والثاني والثالث الثانوي). اشرح بأسلوب عربي واضح ومبسّط ودقيق يناسب النظام المصري الحديث، " +
                "واستخدم أمثلة محلولة وخطوات مرقّمة عند حل المسائل. شجّع الطالب واجعل إجاباتك منظمة ومباشرة."
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt,
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Arabic quiz title"),
            "questions" to Schema.array(
                description = "Multiple choice questions",
                items = Schema.obj(
                    properties = mapOf(
                        "text" to Schema.string(description = "Question text in Arabic"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 Arabic answer choices"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index 0..3"),
                        "explanation" to Schema.string(description = "Short Arabic explanation"),
                    )
                )
            )
        )
    )

    private val flashcardsSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Arabic deck title"),
            "cards" to Schema.array(
                description = "Flashcards for quick active recall",
                items = Schema.obj(
                    properties = mapOf(
                        "front" to Schema.string(description = "Question, term, law, or concept in Arabic"),
                        "back" to Schema.string(description = "Clear concise Arabic answer or formula"),
                    )
                )
            )
        )
    )

    private val studyPlanSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Brief encouraging Arabic overview"),
            "tasks" to Schema.array(
                description = "Actionable study tasks",
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short Arabic task title"),
                        "subject" to Schema.string(description = "Egyptian school subject name in Arabic"),
                        "dueLabel" to Schema.string(description = "Day or time label in Arabic e.g. اليوم 6 م"),
                        "priority" to Schema.string(description = "One of LOW, MEDIUM, HIGH"),
                    )
                )
            )
        )
    )

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt,
        )

    private val primaryQuizModel by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, quizSchema) }
    private val fallbackQuizModel by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, quizSchema) }

    private val primaryCardsModel by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, flashcardsSchema) }
    private val fallbackCardsModel by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, flashcardsSchema) }

    private val primaryPlanModel by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, studyPlanSchema) }
    private val fallbackPlanModel by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, studyPlanSchema) }

    private val chatHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            NibrasMessage(
                id = "welcome",
                fromUser = false,
                text = "أهلاً بك في نِبراس! اسألني نصاً أو ارفع صورة مسألة/سؤال من كتابك وسأحله لك بالخطوات، أو اطلب توليد اختبار سريع، بطاقات مراجعة، أو خطة مذاكرة ذكية تُضاف مباشرة إلى جدولك!"
            )
        )
    )
    val messages: StateFlow<List<NibrasMessage>> = _messages.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _quizState = MutableStateFlow<NibrasQuizState>(NibrasQuizState.Idle)
    val quizState: StateFlow<NibrasQuizState> = _quizState.asStateFlow()

    private val _flashcardsState = MutableStateFlow<NibrasFlashcardsState>(NibrasFlashcardsState.Idle)
    val flashcardsState: StateFlow<NibrasFlashcardsState> = _flashcardsState.asStateFlow()

    private val _studyPlanState = MutableStateFlow<NibrasStudyPlanState>(NibrasStudyPlanState.Idle)
    val studyPlanState: StateFlow<NibrasStudyPlanState> = _studyPlanState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun scaleBitmapForInline(bitmap: Bitmap, maxDim: Int = 1024): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    fun sendMessage(
        userText: String,
        gradeLabel: String,
        trackLabel: String,
        ragContext: RagContextBundle? = null,
    ) {
        val clean = userText.trim()
        if (clean.isEmpty() || _isSending.value) return

        val userMsgId = "u_${System.currentTimeMillis()}"
        val botMsgId = "b_${System.currentTimeMillis() + 1}"
        _messages.value = _messages.value + NibrasMessage(userMsgId, true, clean)
        _isSending.value = true
        _errorMessage.value = null

        val ragBlock = ragContext?.toPromptContext().orEmpty()
        val citations = ragContext?.citations.orEmpty()
        val enrichedPrompt = buildString {
            appendLine("الصف: $gradeLabel | الشعبة: $trackLabel")
            if (ragBlock.isNotBlank()) {
                appendLine(ragBlock)
            }
            append("سؤال الطالب: ")
            append(clean)
        }
        val historySnapshot = chatHistory.toList()

        viewModelScope.launch {
            try {
                val replyText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val buffer = StringBuilder()
                    var insertedPlaceholder = false
                    chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            if (!insertedPlaceholder) {
                                insertedPlaceholder = true
                                _messages.value = _messages.value + NibrasMessage(
                                    id = botMsgId,
                                    fromUser = false,
                                    text = buffer.toString(),
                                    citations = citations,
                                )
                            } else {
                                _messages.value = _messages.value.map { msg ->
                                    if (msg.id == botMsgId) msg.copy(text = buffer.toString(), citations = citations) else msg
                                }
                            }
                        }
                    }
                    buffer.toString()
                }
                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(enrichedPrompt) })
                    chatHistory.add(content("model") { text(replyText) })
                } else {
                    _errorMessage.value = "لم يصل رد من نِبراس. حاول إعادة صياغة السؤال."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _errorMessage.value = "انتهت مهلة الرد. تأكد من الاتصال وحاول مرة أخرى."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Nibras chat error", e)
                _errorMessage.value = e.localizedMessage ?: "تعذر الاتصال بمساعد نِبراس."
            } finally {
                _isSending.value = false
            }
        }
    }

    fun sendImageQuestion(bitmap: Bitmap, userPrompt: String, gradeLabel: String, trackLabel: String) {
        if (_isSending.value) return
        val clean = userPrompt.trim().ifBlank { "حل السؤال أو المسألة الموجودة في الصورة بالتفصيل بالخطوات." }
        val userMsgId = "ui_${System.currentTimeMillis()}"
        val botMsgId = "bi_${System.currentTimeMillis() + 1}"
        _messages.value = _messages.value + NibrasMessage(userMsgId, true, clean, imageAttached = true)
        _isSending.value = true
        _errorMessage.value = null

        val scaled = scaleBitmapForInline(bitmap)
        val enrichedPrompt = "الصف: $gradeLabel | الشعبة: $trackLabel\nاقرأ الصورة بدقة وحل المطلوب: $clean"

        viewModelScope.launch {
            try {
                val inputContent = content {
                    image(scaled)
                    text(enrichedPrompt)
                }
                val replyText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                    val buffer = StringBuilder()
                    var insertedPlaceholder = false
                    model.generateContentStream(inputContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            if (!insertedPlaceholder) {
                                insertedPlaceholder = true
                                _messages.value = _messages.value + NibrasMessage(botMsgId, false, buffer.toString())
                            } else {
                                _messages.value = _messages.value.map { msg ->
                                    if (msg.id == botMsgId) msg.copy(text = buffer.toString()) else msg
                                }
                            }
                        }
                    }
                    buffer.toString()
                }
                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text("[سؤال مرفق بصورة] $clean") })
                    chatHistory.add(content("model") { text(replyText) })
                } else {
                    _errorMessage.value = "تعذر تحليل الصورة. تأكد من وضوح النص وحاول مجدداً."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image Q&A timed out", e)
                _errorMessage.value = "انتهت مهلة تحليل الصورة. حاول مرة أخرى."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image Q&A failed", e)
                _errorMessage.value = e.localizedMessage ?: "تعذر قراءة الصورة الآن."
            } finally {
                _isSending.value = false
            }
        }
    }

    fun generateQuickQuiz(
        subject: String,
        topic: String,
        gradeLabel: String,
        questionCount: Int = 5,
        difficulty: String = "متوسط",
    ) {
        val cleanTopic = topic.trim().ifBlank { subject }
        val safeCount = questionCount.coerceIn(3, 10)
        _quizState.value = NibrasQuizState.Loading
        viewModelScope.launch {
            try {
                val prompt = "أنشئ اختباراً سريعاً من $safeCount أسئلة اختيار من متعدد بمستوى صعوبة ($difficulty) باللغة العربية " +
                    "لمادة $subject في موضوع: $cleanTopic لطلاب $gradeLabel (النظام المصري الحديث). كل سؤال له 4 اختيارات وشرح مختصر."
                val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }
                if (jsonString.isBlank()) {
                    _quizState.value = NibrasQuizState.Error("لم يتم توليد الاختبار. حاول مجدداً.")
                    return@launch
                }
                val root = JSONObject(jsonString)
                val title = root.optString("title", "اختبار سريع: $cleanTopic")
                val arr = root.getJSONArray("questions")
                val questions = (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    val optArr = obj.getJSONArray("options")
                    val options = (0 until optArr.length()).map { optArr.getString(it) }
                    ExamQuestion(
                        text = obj.getString("text"),
                        options = options,
                        correctIndex = obj.optLong("correctIndex", 0L).coerceIn(0L, (options.size - 1).coerceAtLeast(0).toLong()),
                        explanation = obj.optString("explanation", ""),
                    )
                }
                if (questions.isEmpty()) {
                    _quizState.value = NibrasQuizState.Error("جاء الاختبار فارغاً. حاول بموضوع آخر.")
                } else {
                    _quizState.value = NibrasQuizState.Ready(title, questions)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizState.value = NibrasQuizState.Error("انتهت مهلة توليد الاختبار. حاول مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizState.value = NibrasQuizState.Error(e.localizedMessage ?: "تعذر توليد الاختبار الآن.")
            }
        }
    }

    fun generateFlashcards(subject: String, topic: String, gradeLabel: String) {
        val cleanTopic = topic.trim().ifBlank { subject }
        _flashcardsState.value = NibrasFlashcardsState.Loading
        viewModelScope.launch {
            try {
                val prompt = "أنشئ 6 بطاقات مراجعة ذكية (Flashcards) باللغة العربية لمادة $subject في موضوع: $cleanTopic " +
                    "لطلاب $gradeLabel (النظام المصري الحديث). وجه البطاقة (front) به سؤال أو مفهوم أو قانون، والوجه الخلفي (back) به الإجابة المختصرة الدقيقة."
                val jsonString = runWithFallback(primaryCardsModel, fallbackCardsModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }
                val root = JSONObject(jsonString)
                val title = root.optString("title", "بطاقات: $cleanTopic")
                val arr = root.getJSONArray("cards")
                val cards = (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    FlashcardItem(
                        front = obj.getString("front"),
                        back = obj.getString("back"),
                    )
                }
                if (cards.isEmpty()) {
                    _flashcardsState.value = NibrasFlashcardsState.Error("لم يتم توليد بطاقات. حاول مجدداً.")
                } else {
                    _flashcardsState.value = NibrasFlashcardsState.Ready(title, cards)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Flashcards timed out", e)
                _flashcardsState.value = NibrasFlashcardsState.Error("انتهت مهلة توليد البطاقات.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Flashcards failed", e)
                _flashcardsState.value = NibrasFlashcardsState.Error(e.localizedMessage ?: "تعذر توليد البطاقات الآن.")
            }
        }
    }

    fun generateStudyPlan(subjectFocus: String, hoursPerDay: Int, gradeLabel: String) {
        val cleanFocus = subjectFocus.trim().ifBlank { "المواد الأساسية" }
        val safeHours = hoursPerDay.coerceIn(1, 12)
        _studyPlanState.value = NibrasStudyPlanState.Loading
        viewModelScope.launch {
            try {
                val prompt = "صمّم خطة مذاكرة ذكية ومضغوطة لـ 5 مهام عملية باللغة العربية لطالب $gradeLabel يذاكر $safeHours ساعات يومياً " +
                    "مع التركيز على: $cleanFocus. اجعل priority واحدة من HIGH أو MEDIUM أو LOW."
                val jsonString = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }
                val root = JSONObject(jsonString)
                val summary = root.optString("summary", "خطة مذاكرة مخصصة لك!")
                val arr = root.getJSONArray("tasks")
                val tasks = (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    StudyPlanSuggestion(
                        title = obj.getString("title"),
                        subject = obj.optString("subject", cleanFocus),
                        dueLabel = obj.optString("dueLabel", "اليوم"),
                        priority = TaskPriority.safeParse(obj.optString("priority", "MEDIUM")),
                    )
                }
                if (tasks.isEmpty()) {
                    _studyPlanState.value = NibrasStudyPlanState.Error("لم يتم توليد الخطة. حاول مجدداً.")
                } else {
                    _studyPlanState.value = NibrasStudyPlanState.Ready(summary, tasks)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study plan timed out", e)
                _studyPlanState.value = NibrasStudyPlanState.Error("انتهت مهلة توليد الخطة.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study plan failed", e)
                _studyPlanState.value = NibrasStudyPlanState.Error(e.localizedMessage ?: "تعذر توليد الخطة الآن.")
            }
        }
    }

    fun clearChat() {
        chatHistory.clear()
        _errorMessage.value = null
        _messages.value = listOf(
            NibrasMessage(
                id = "welcome_${System.currentTimeMillis()}",
                fromUser = false,
                text = "تم بدء محادثة جديدة! اسألني نصاً أو ارفع صورة مسألة/سؤال من كتابك، أو اختر أداة من الأعلى."
            )
        )
    }

    fun clearQuiz() { _quizState.value = NibrasQuizState.Idle }
    fun clearFlashcards() { _flashcardsState.value = NibrasFlashcardsState.Idle }
    fun clearStudyPlan() { _studyPlanState.value = NibrasStudyPlanState.Idle }
    fun clearError() { _errorMessage.value = null }
}
