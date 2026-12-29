package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorShortsStore
import com.example.data.EGYPTIAN_SUBJECTS
import com.example.data.GradeScope
import com.example.data.ShortSubmissionStatus
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark
import com.example.ui.theme.StatusWarningDark

/**
 * Polished Creator Program bottom sheet allowing students & teachers to apply
 * and submit educational Reels for review inside "ريلز القمة", plus track status.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorSubmissionSheet(
    creatorId: String,
    creatorName: String,
    creatorUsername: String,
    onDismiss: () -> Unit,
    onSubmitted: (String) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableIntStateOf(0) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    val isVerifiedCreator = remember(creatorId, creatorUsername, refreshNonce) {
        CreatorShortsStore.isVerifiedCreator(context, creatorId) ||
            CreatorShortsStore.isVerifiedCreator(context, creatorUsername)
    }
    val mySubmissions = remember(creatorId, creatorUsername, refreshNonce) {
        CreatorShortsStore.listMySubmissions(context, creatorId.ifBlank { creatorUsername })
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Luxury Creator Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(QimmaPrimaryDeep, NavyDeep))),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = QimmaGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.65f)),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isVerifiedCreator) Icons.Rounded.Verified else Icons.Rounded.MovieCreation,
                                contentDescription = null,
                                tint = QimmaGold,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "كن صانع محتوى في القمة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(
                            text = if (isVerifiedCreator) {
                                "حسابك معتمد كصانع محتوى موثّق ✓ أرسل مقاطعك الجديدة"
                            } else {
                                "ارفع فكرة تعليمية سريعة لزملائك واحصل على شارة التوثيق عند القبول"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                }
            }

            PrimaryTabRow(
                selectedTabIndex = tab,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Tab(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    text = { Text("إرسال ريل جديد", fontWeight = if (tab == 0) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    text = { Text("طلباتي (${mySubmissions.size})", fontWeight = if (tab == 1) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }

            if (tab == 0) {
                var title by remember { mutableStateOf("") }
                var subject by remember { mutableStateOf(EGYPTIAN_SUBJECTS.first()) }
                var grade by remember { mutableStateOf(GradeScope.THIRD) }
                var duration by remember { mutableStateOf("60") }
                var takeaway by remember { mutableStateOf("") }
                var videoUrl by remember { mutableStateOf("") }
                var bioNote by remember { mutableStateOf("") }
                var errorText by remember { mutableStateOf<String?>(null) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorText = null },
                        label = { Text("عنوان المقطع التعليمي") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creator_reel_title_input"),
                    )

                    Text("اختر المادة:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EGYPTIAN_SUBJECTS.take(10)) { s ->
                            FilterChip(
                                selected = subject == s,
                                onClick = { subject = s },
                                label = { Text(s) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    Text("الصف المستهدف:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GradeScope.entries) { g ->
                            FilterChip(
                                selected = grade == g,
                                onClick = { grade = g },
                                label = { Text(g.labelAr) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = videoUrl,
                            onValueChange = { videoUrl = it; errorText = null },
                            label = { Text("رابط الفيديو (HTTPS)") },
                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                            placeholder = { Text("https://...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("creator_reel_url_input"),
                        )
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it.filter(Char::isDigit).take(3) },
                            label = { Text("ثانية") },
                            singleLine = true,
                            modifier = Modifier.width(92.dp),
                        )
                    }

                    OutlinedTextField(
                        value = takeaway,
                        onValueChange = { takeaway = it; errorText = null },
                        label = { Text("الخلاصة السريعة للطالب (تظهر أسفل الريل)") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creator_reel_takeaway_input"),
                    )

                    OutlinedTextField(
                        value = bioNote,
                        onValueChange = { bioNote = it },
                        label = { Text("نبذة قصيرة عنك كصانع محتوى (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = "يدعم أي رابط فيديو تعليمي آمن (HTTPS) — يُراجع المقطع من إدارة القمة قبل النشر للجميع.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (errorText != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusDangerDark.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, StatusDangerDark.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = errorText.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusDangerDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    AlQimmaGradientButton(
                        text = "إرسال للمراجعة والنشر",
                        icon = Icons.Rounded.AutoAwesome,
                        goldAccent = true,
                        onClick = {
                            CreatorShortsStore.submitShort(
                                context = context,
                                creatorId = creatorId,
                                creatorName = creatorName,
                                creatorUsername = creatorUsername,
                                title = title,
                                subject = subject,
                                grade = grade,
                                durationSec = duration.toIntOrNull() ?: 60,
                                keyTakeaway = takeaway,
                                videoUrl = videoUrl,
                                bioNote = bioNote,
                            ).onSuccess {
                                refreshNonce += 1
                                title = ""
                                takeaway = ""
                                videoUrl = ""
                                bioNote = ""
                                tab = 1
                                onSubmitted("تم إرسال طلبك بنجاح! سيُراجع المقطع وتصلك النتيجة هنا ✓")
                            }.onFailure { err ->
                                errorText = err.message ?: "تأكد من إكمال البيانات بشكل صحيح"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creator_reel_submit_button"),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (mySubmissions.isEmpty()) {
                        AlQimmaEmptyState(
                            title = "لم ترسل أي مقاطع بعد",
                            message = "اضغط على «إرسال ريل جديد» وشارك أول فكرة تعليمية باسمك!",
                            icon = Icons.Rounded.MovieCreation,
                        )
                    } else {
                        mySubmissions.forEach { sub ->
                            val (statusColor, statusIcon) = when (sub.status) {
                                ShortSubmissionStatus.APPROVED -> StatusSuccessDark to Icons.Rounded.CheckCircle
                                ShortSubmissionStatus.REJECTED -> StatusDangerDark to Icons.Rounded.Warning
                                ShortSubmissionStatus.PENDING -> StatusWarningDark to Icons.Rounded.HourglassTop
                            }
                            AlQimmaCard(borderColor = statusColor.copy(alpha = 0.45f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            AlQimmaBadge(text = sub.subject)
                                            if (sub.isVipOnly) {
                                                AlQimmaBadge(
                                                    text = "VIP",
                                                    containerColor = QimmaGold.copy(alpha = 0.24f),
                                                    contentColor = QimmaGold,
                                                )
                                            }
                                        }
                                        AlQimmaBadge(
                                            text = sub.status.labelAr,
                                            containerColor = statusColor.copy(alpha = 0.18f),
                                            contentColor = statusColor,
                                            icon = statusIcon,
                                        )
                                    }
                                    Text(
                                        text = sub.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = sub.keyTakeaway,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (sub.ownerNote.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = AccentEmerald.copy(alpha = 0.1f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = "ملاحظة الإدارة: ${sub.ownerNote}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(8.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}
