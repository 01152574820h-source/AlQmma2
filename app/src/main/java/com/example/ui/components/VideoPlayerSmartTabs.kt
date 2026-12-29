package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Lesson
import com.example.data.MistakeEntry
import com.example.data.SmartLearningStores
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark

@Composable
fun VideoNotesTabContent(
    lessonId: String,
    accountKey: String,
    currentTimestampSec: Long,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var notes by remember(lessonId, accountKey) {
        mutableStateOf(SmartLearningStores.loadNotesForLesson(context, accountKey, lessonId))
    }
    var draftText by remember(lessonId) { mutableStateOf("") }
    val stampLabel = "%02d:%02d".format(currentTimestampSec / 60L, currentTimestampSec % 60L)

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            AlQimmaCard(borderColor = QimmaGold.copy(alpha = 0.38f)) {
                Text(
                    text = "دوّن ملاحظتك عند الدقيقة $stampLabel",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = QimmaGold,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    placeholder = { Text("اكتب قانوناً، فكرة سؤال، أو تنبيهاً مهماً...") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_note_input"),
                )
                Spacer(Modifier.height(8.dp))
                AlQimmaGradientButton(
                    text = "حفظ الملاحظة عند $stampLabel",
                    icon = Icons.Rounded.BookmarkAdd,
                    goldAccent = true,
                    enabled = draftText.isNotBlank(),
                    onClick = {
                        notes = SmartLearningStores.addNoteForLesson(
                            context = context,
                            accountKey = accountKey,
                            lessonId = lessonId,
                            timestampSec = currentTimestampSec,
                            text = draftText,
                        )
                        draftText = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_note_save_button"),
                )
            }
        }

        if (notes.isEmpty()) {
            item {
                AlQimmaEmptyState(
                    title = "لا توجد ملاحظات على هذا الدرس بعد",
                    message = "كل ملاحظة تكتبها هنا بتتحفظ بالوقت وتفضل موجودة لما ترجع تراجع الدرس.",
                    icon = Icons.Rounded.NoteAlt,
                )
            }
        } else {
            items(notes, key = { it.id }) { note ->
                AlQimmaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(QimmaPrimary.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = note.formattedTimestamp,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentTextColor(),
                            )
                        }
                        Text(
                            text = note.text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                notes = SmartLearningStores.deleteNoteForLesson(
                                    context = context,
                                    accountKey = accountKey,
                                    lessonId = lessonId,
                                    noteId = note.id,
                                )
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف الملاحظة", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoQuickQuizTabContent(
    lesson: Lesson,
    accountKey: String,
    onQuizCompleted: (passed: Boolean, score: Int, total: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val questions = remember(lesson.id) { SmartLearningStores.quickQuestionsForLesson(lesson) }
    val selected = remember(lesson.id) { mutableStateMapOf<Int, Int>() }
    var submitted by remember(lesson.id) { mutableStateOf(false) }
    var alreadyRewarded by remember(lesson.id, accountKey) {
        mutableStateOf(SmartLearningStores.isQuickQuizDone(context, accountKey, lesson.id))
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = QimmaPrimary.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, accentTextColor().copy(0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, tint = accentTextColor())
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (alreadyRewarded) "أتممت الاختبار السريع لهذا الدرس ✓" else "اختبار فهم سريع (+15 XP)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "أي خطأ يُحفظ تلقائياً في «بنك الأخطاء» لمراجعته لاحقاً.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        items(questions.indices.toList(), key = { it }) { qIdx ->
            val q = questions[qIdx]
            val chosen = selected[qIdx]
            val correctIdx = q.correctIndex.toInt()
            AlQimmaCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${qIdx + 1}. ${q.text}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    q.options.forEachIndexed { optIdx, optText ->
                        val isChosen = chosen == optIdx
                        val isCorrect = optIdx == correctIdx
                        val bgColor = when {
                            submitted && isCorrect -> StatusSuccessDark.copy(alpha = 0.16f)
                            submitted && isChosen && !isCorrect -> StatusDangerDark.copy(alpha = 0.16f)
                            isChosen -> QimmaPrimary.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        val borderColor = when {
                            submitted && isCorrect -> StatusSuccessDark
                            submitted && isChosen && !isCorrect -> StatusDangerDark
                            isChosen -> QimmaElectric
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        }
                        Surface(
                            onClick = { if (!submitted) selected[qIdx] = optIdx },
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (submitted && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusSuccessDark, modifier = Modifier.size(18.dp))
                                } else if (submitted && isChosen && !isCorrect) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = StatusDangerDark, modifier = Modifier.size(18.dp))
                                }
                                Text(optText, style = MaterialTheme.typography.bodySmall, fontWeight = if (isChosen || (submitted && isCorrect)) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                    if (submitted && q.explanation.isNotBlank()) {
                        Text(
                            text = "التوضيح: ${q.explanation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = QimmaGold,
                        )
                    }
                }
            }
        }

        item {
            if (!submitted) {
                AlQimmaGradientButton(
                    text = "تصحيح الإجابات الآن",
                    icon = Icons.Rounded.CheckCircle,
                    goldAccent = true,
                    enabled = selected.size == questions.size,
                    onClick = {
                        submitted = true
                        var score = 0
                        val mistakes = mutableListOf<MistakeEntry>()
                        questions.forEachIndexed { idx, q ->
                            val chosen = selected[idx] ?: -1
                            if (chosen == q.correctIndex.toInt()) {
                                score += 1
                            } else {
                                mistakes.add(
                                    MistakeEntry(
                                        subject = lesson.subject,
                                        examTitle = lesson.title,
                                        questionText = q.text,
                                        options = q.options,
                                        correctIndex = q.correctIndex.toInt(),
                                        chosenIndex = chosen,
                                        explanation = q.explanation,
                                    )
                                )
                            }
                        }
                        if (mistakes.isNotEmpty()) {
                            SmartLearningStores.recordMistakes(context, accountKey, mistakes)
                        }
                        val passed = score >= 2
                        if (passed && SmartLearningStores.markQuickQuizDone(context, accountKey, lesson.id)) {
                            alreadyRewarded = true
                            onQuizCompleted(true, score, questions.size)
                        } else {
                            onQuizCompleted(passed, score, questions.size)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_quick_quiz_submit"),
                )
            } else {
                val score = questions.indices.count { selected[it] == questions[it].correctIndex.toInt() }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = (if (score >= 2) StatusSuccessDark else QimmaGold).copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, if (score >= 2) StatusSuccessDark else QimmaGold),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (score >= 2) {
                            "نتيجتك: $score / ${questions.size} — ممتاز! استمر بنفس المستوى 🏆"
                        } else {
                            "نتيجتك: $score / ${questions.size} — تم حفظ الأخطاء في «بنك الأخطاء» لتراجعها"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (score >= 2) StatusSuccessDark else QimmaGold,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
