package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Grade
import com.example.data.Lesson
import com.example.data.OfflineMediaManager
import com.example.data.Track
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary

/**
 * In-app Offline Lessons & Data-Saver Hub.
 * Lists all lessons/summaries/videos saved privately inside the app (`filesDir`)
 * so students can study offline without cluttering their phone's Files app.
 */
@Composable
fun OfflineDownloadsScreen(
    onOpenLesson: (Lesson) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var savedLessons by remember { mutableStateOf(OfflineMediaManager.listOfflineLessons(context)) }
    var dataSaver by remember { mutableStateOf(OfflineMediaManager.isDataSaverEnabled(context)) }
    val storageLabel = remember(savedLessons) { OfflineMediaManager.totalOfflineStorageLabel(context) }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("offline_hub_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Column {
                        Text("المحفوظات أوفلاين", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("المساحة داخل التطبيق: $storageLabel", style = MaterialTheme.typography.labelSmall, color = QimmaGold)
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                AlQimmaCard(borderColor = AccentEmerald.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.DataSaverOn, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(28.dp))
                            Column {
                                Text("وضع توفير الباقة (شورتس وفيديو)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "يحمّل صوراً مصغرة خفيفة جداً ولا يشغّل الفيديو إلا عند الضغط.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = dataSaver,
                            onCheckedChange = {
                                dataSaver = it
                                OfflineMediaManager.setDataSaverEnabled(context, it)
                            },
                            modifier = Modifier.testTag("offline_data_saver_switch"),
                        )
                    }
                }
            }

            if (savedLessons.isEmpty()) {
                item {
                    AlQimmaEmptyState(
                        title = "لا توجد دروس محفوظة داخل التطبيق بعد",
                        message = "افتح أي درس واضغط أيقونة التنزيل لحفظ الملخص (أو الفيديو المباشر) والمذاكرة أوفلاين داخل التطبيق.",
                        icon = Icons.Rounded.CloudOff,
                    )
                }
            } else {
                items(savedLessons, key = { it.lessonId }) { entry ->
                    AlQimmaCard(
                        borderColor = (if (entry.hasLocalVideoFile) AccentEmerald else QimmaPrimary).copy(alpha = 0.4f),
                        onClick = {
                            onOpenLesson(
                                Lesson(
                                    id = entry.lessonId,
                                    title = entry.title,
                                    subject = entry.subject,
                                    unitName = entry.unitName,
                                    teacherName = entry.teacherName,
                                    grade = Grade.THIRD.name,
                                    track = Track.GENERAL.name,
                                    durationMinutes = entry.durationMinutes,
                                    videoUrl = entry.videoUrl,
                                    summary = entry.summary,
                                )
                            )
                        },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = (if (entry.hasLocalVideoFile) AccentEmerald else QimmaGold).copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, (if (entry.hasLocalVideoFile) AccentEmerald else QimmaGold).copy(alpha = 0.4f)),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (entry.hasLocalVideoFile) Icons.Rounded.PlayArrow else Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = if (entry.hasLocalVideoFile) AccentEmerald else QimmaGold,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AlQimmaBadge(text = entry.subject)
                                    AlQimmaBadge(
                                        text = if (entry.hasLocalVideoFile) "فيديو أوفلاين" else "ملخص أوفلاين",
                                        containerColor = (if (entry.hasLocalVideoFile) AccentEmerald else QimmaGold).copy(alpha = 0.16f),
                                        contentColor = if (entry.hasLocalVideoFile) AccentEmerald else QimmaGold,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(entry.teacherName.ifBlank { "منصة القمة" }, style = MaterialTheme.typography.labelSmall, color = accentTextColor())
                            }
                            IconButton(
                                onClick = {
                                    OfflineMediaManager.removeOfflineLesson(context, entry.lessonId)
                                    savedLessons = OfflineMediaManager.listOfflineLessons(context)
                                },
                                modifier = Modifier.testTag("delete_offline_${entry.lessonId}"),
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف من المحفوظات", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
