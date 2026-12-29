package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.MistakeEntry
import com.example.data.SmartLearningStores
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaStatTile
import com.example.ui.components.accentTextColor
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark

/**
 * Personal Mistakes Bank (بنك الأخطاء الشخصي).
 * Collects every wrong answer from exams automatically so students can review
 * and mark each question as mastered before their final exams.
 */
@Composable
fun MistakesBankScreen(
    accountKey: String,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var mistakes by remember(accountKey) {
        mutableStateOf(SmartLearningStores.loadMistakes(context, accountKey))
    }
    var selectedSubject by remember { mutableStateOf("الكل") }
    var showMastered by remember { mutableStateOf(true) }

    val subjects = remember(mistakes) {
        listOf("الكل") + mistakes.map { it.subject }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val filtered = remember(mistakes, selectedSubject, showMastered) {
        mistakes.filter { m ->
            (selectedSubject == "الكل" || m.subject == selectedSubject) &&
                (showMastered || !m.mastered)
        }
    }
    val masteredCount = mistakes.count { it.mastered }
    val pendingCount = mistakes.size - masteredCount

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("mistakes_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "بنك الأخطاء الشخصي",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "راجع كل سؤال غلطت فيه لحد ما تتقنه تماماً",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AlQimmaStatTile(
                label = "تحتاج مراجعة",
                value = "$pendingCount",
                icon = Icons.Rounded.ErrorOutline,
                accent = if (pendingCount > 0) StatusDangerDark else QimmaElectric,
                modifier = Modifier.weight(1f),
            )
            AlQimmaStatTile(
                label = "تم إتقانها",
                value = "$masteredCount",
                icon = Icons.Rounded.CheckCircle,
                accent = StatusSuccessDark,
                modifier = Modifier.weight(1f),
            )
        }

        if (mistakes.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = !showMastered,
                        onClick = { showMastered = !showMastered },
                        label = { Text(if (showMastered) "إظهار الكل" else "غير المتقنة فقط ✓") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                items(subjects) { s ->
                    FilterChip(
                        selected = selectedSubject == s,
                        onClick = { selectedSubject = s },
                        label = { Text(s) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                AlQimmaEmptyState(
                    title = if (mistakes.isEmpty()) "سجلك نظيف — مفيش أخطاء لسه!" else "أحسنت! مفيش أخطاء في الفلتر ده",
                    message = "أي سؤال تغلط فيه في الامتحانات بيتجمع هنا تلقائياً مع إجابته الصحيحة وشرحه علشان تراجعه قبل اللجنة.",
                    icon = Icons.Rounded.Psychology,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { m ->
                    MistakeCard(
                        entry = m,
                        onToggleMastered = {
                            mistakes = SmartLearningStores.toggleMistakeMastered(context, accountKey, m.id)
                        },
                        onDelete = {
                            mistakes = SmartLearningStores.deleteMistake(context, accountKey, m.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MistakeCard(
    entry: MistakeEntry,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit,
) {
    val borderAccent = if (entry.mastered) StatusSuccessDark else StatusDangerDark
    val chosenText = entry.options.getOrNull(entry.chosenIndex) ?: "لم تُجب"
    val correctText = entry.options.getOrNull(entry.correctIndex) ?: ""

    AlQimmaCard(borderColor = borderAccent.copy(alpha = 0.42f)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (entry.subject.isNotBlank()) AlQimmaBadge(text = entry.subject)
                    AlQimmaBadge(
                        text = if (entry.mastered) "متقن ✓" else "راجعني",
                        containerColor = borderAccent.copy(alpha = 0.16f),
                        contentColor = borderAccent,
                        icon = if (entry.mastered) Icons.Rounded.BookmarkAdded else Icons.Rounded.ErrorOutline,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "حذف السؤال", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (entry.examTitle.isNotBlank()) {
                Text(
                    text = "من امتحان: ${entry.examTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = entry.questionText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusDangerDark.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, StatusDangerDark.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "إجابتك السابقة: $chosenText",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusDangerDark,
                    modifier = Modifier.padding(10.dp),
                )
            }

            if (correctText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusSuccessDark.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, StatusSuccessDark.copy(alpha = 0.38f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "الإجابة الصحيحة: $correctText",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusSuccessDark,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            if (entry.explanation.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(QimmaGold.copy(alpha = 0.1f))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = entry.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Surface(
                onClick = onToggleMastered,
                shape = RoundedCornerShape(12.dp),
                color = (if (entry.mastered) MaterialTheme.colorScheme.surfaceContainerHigh else StatusSuccessDark.copy(0.18f)),
                border = BorderStroke(1.dp, if (entry.mastered) MaterialTheme.colorScheme.outlineVariant else StatusSuccessDark.copy(0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (entry.mastered) accentTextColor() else StatusSuccessDark,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (entry.mastered) "إرجاع لقائمة المراجعة" else "أتقنت هذا السؤال ✓",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (entry.mastered) MaterialTheme.colorScheme.onSurface else StatusSuccessDark,
                    )
                }
            }
        }
    }
}
