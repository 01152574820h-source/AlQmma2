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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BaccalaureateTrack
import com.example.data.EducationSystem
import com.example.data.EgyptLocations
import com.example.data.Grade
import com.example.data.GuestProfile
import com.example.data.LocalSocialStore
import com.example.data.PlanTier
import com.example.data.SUBSCRIPTION_PLAN_OFFERS
import com.example.data.StudentLocation
import com.example.data.Track
import com.example.data.VerificationStatus
import com.example.data.VideoComment
import com.example.data.openTelegramSupport
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark

@Composable
fun VerifiedHandleBadge(
    username: String,
    verified: Boolean,
    modifier: Modifier = Modifier,
    proBadge: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = "@${username.ifBlank { "student" }}",
            style = MaterialTheme.typography.labelMedium,
            color = if (verified) QimmaGold else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (verified) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (verified) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(QimmaGold),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "حساب موثّق رسمياً",
                    tint = Color.Black,
                    modifier = Modifier.size(13.dp),
                )
            }
        } else if (proBadge) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = "حساب مشترك موثّق",
                tint = QimmaElectric,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun VipPromoBanner(
    onOpenPlans: () -> Unit,
    onRedeemCode: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, QimmaElectric.copy(alpha = 0.42f)),
        shadowElevation = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            NavyDeep,
                            QimmaPrimaryDeep,
                            Color(0xFF064E54),
                        )
                    )
                )
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(QimmaGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = QimmaGold,
                                modifier = Modifier.size(25.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "القمة VIP",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                                AlQimmaBadge(
                                    text = "تنزيل المذكرات",
                                    containerColor = QimmaElectric.copy(alpha = 0.2f),
                                    contentColor = QimmaElectric,
                                )
                            }
                            Text(
                                text = "افتح كل المراجعات وتنزيل ملفات PDF أوفلاين بلا إعلانات",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f),
                            )
                        }
                    }
                    if (onDismiss != null) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "إخفاء الإعلان",
                                tint = Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onOpenPlans,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QimmaElectric,
                            contentColor = NavyDeep,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("vip_promo_plans_button"),
                    ) {
                        Text("عرض الباقات", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            openTelegramSupport(
                                context,
                                "السلام عليكم، أرغب في الاشتراك في باقات منصة القمة VIP.",
                            )
                        },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("vip_promo_telegram_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("تفعيل فوري", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                TextButton(
                    onClick = onRedeemCode,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("لدي كود تفعيل بالفعل", color = QimmaGold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionPlansSheet(
    currentPlan: PlanTier,
    studentName: String,
    username: String,
    gradeLabel: String,
    onOpenRedeemCode: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var selectedTier by remember { mutableStateOf(PlanTier.TERM) }
    val selectedOffer = SUBSCRIPTION_PLAN_OFFERS.firstOrNull { it.tier == selectedTier } ?: SUBSCRIPTION_PLAN_OFFERS[2]

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(NavyDeep, QimmaPrimaryDeep))),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(26.dp))
                            Text(
                                text = "خطط اشتراك القمة VIP",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                        }
                        Text(
                            text = buildString {
                                append("باقتك الحالية: ${currentPlan.labelAr}")
                                if (gradeLabel.isNotBlank()) append(" • $gradeLabel")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = QimmaElectric,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "اختر الباقة المناسبة لك — تفعيل فوري عبر تليجرام أو بكود الاشتراك.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                }
            }
            items(SUBSCRIPTION_PLAN_OFFERS, key = { it.tier.name }) { offer ->
                val isSelected = offer.tier == selectedTier
                val isCurrent = offer.tier == currentPlan
                Surface(
                    onClick = { selectedTier = offer.tier },
                    shape = RoundedCornerShape(20.dp),
                    color = when {
                        isSelected -> QimmaPrimary.copy(alpha = 0.12f)
                        offer.highlighted -> QimmaPrimary.copy(alpha = 0.05f)
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = when {
                            isSelected -> QimmaPrimary
                            offer.highlighted -> QimmaElectric.copy(alpha = 0.55f)
                            isCurrent -> StatusSuccessDark.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = offer.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    offer.badge?.let { badge ->
                                        AlQimmaBadge(
                                            text = badge,
                                            containerColor = if (offer.highlighted) QimmaGold else QimmaPrimary.copy(alpha = 0.16f),
                                            contentColor = if (offer.highlighted) NavyDeep else QimmaPrimary,
                                        )
                                    }
                                    if (isCurrent) {
                                        AlQimmaBadge(
                                            text = "الحالية",
                                            containerColor = StatusSuccessDark.copy(alpha = 0.16f),
                                            contentColor = StatusSuccessDark,
                                        )
                                    }
                                }
                                Text(
                                    text = offer.durationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = offer.priceLabel,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (offer.tier == PlanTier.FREE) MaterialTheme.colorScheme.onSurface else accentTextColor(),
                            )
                        }
                        offer.perks.forEach { perk ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusSuccessDark,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(perk, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AlQimmaGradientButton(
                        text = "اشترك الآن (${selectedOffer.title}) عبر تليجرام",
                        icon = Icons.AutoMirrored.Rounded.Send,
                        onClick = {
                            val msg = buildString {
                                append("السلام عليكم، أرغب في الاشتراك في منصة القمة.\n")
                                append("الباقة: ${selectedOffer.title} (${selectedOffer.priceLabel})\n")
                                append("الاسم: ${studentName.ifBlank { "طالب" }}\n")
                                if (username.isNotBlank()) append("اليوزر: @$username\n")
                                if (gradeLabel.isNotBlank()) append("الصف والمسار: $gradeLabel")
                            }
                            openTelegramSupport(context, msg)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subscribe_telegram_button"),
                    )
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenRedeemCode()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("معايا كود اشتراك — تفعيل فوري")
                    }
                    Text(
                        text = "الدعم الرسمي: t.me/Students_support_team",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    targetId: String,
    title: String,
    authorName: String,
    authorUsername: String,
    authorVerified: Boolean,
    onDismiss: () -> Unit,
    onCountChanged: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    var comments by remember(targetId) { mutableStateOf(LocalSocialStore.loadComments(context, targetId)) }
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "التعليقات (${comments.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (comments.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "كن أول من يكتب سؤالاً أو تعليقاً على هذا المحتوى!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(22.dp),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(comments, key = { it.id }) { item ->
                        CommentCard(
                            comment = item,
                            onLike = {
                                comments = LocalSocialStore.toggleCommentLike(context, targetId, item.id)
                            },
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("اكتب تعليقك أو سؤالك...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                )
                Surface(
                    onClick = {
                        if (draft.isNotBlank()) {
                            comments = LocalSocialStore.addComment(
                                context = context,
                                targetId = targetId,
                                authorName = authorName,
                                authorUsername = authorUsername,
                                authorVerified = authorVerified,
                                body = draft,
                            )
                            draft = ""
                            onCountChanged(comments.size)
                        }
                    },
                    shape = CircleShape,
                    color = QimmaPrimary,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_comment_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "إرسال التعليق",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentCard(
    comment: VideoComment,
    onLike: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = comment.authorName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    VerifiedHandleBadge(
                        username = comment.authorUsername,
                        verified = comment.authorVerified,
                    )
                }
                Text(
                    text = comment.createdLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = comment.body, style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onLike,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = if (comment.likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "إعجاب بالتعليق",
                        tint = if (comment.likedByMe) StatusDangerDark else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("${comment.likes}")
                }
            }
        }
    }
}

@Composable
fun AccountVerificationDialog(
    currentStatus: VerificationStatus,
    username: String,
    displayName: String,
    gradeLabel: String,
    onSubmit: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var handle by remember { mutableStateOf(username) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("توثيق الحساب في القمّة") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = when (currentStatus) {
                        VerificationStatus.VERIFIED -> "حسابك موثّق بالفعل وتظهر علامة التوثيق بجانب اسمك."
                        VerificationStatus.PENDING -> "طلبك قيد المراجعة الآن. يمكنك أيضاً تسريع المراجعة عبر فريق الدعم على تليجرام."
                        VerificationStatus.NONE -> "أرسل طلب مراجعة لتوثيق حسابك والحصول على الشارة الذهبية بجانب اسم المستخدم."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = LocalSocialStore.sanitizeUsername(it) },
                    label = { Text("اسم المستخدم (@username)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("سبب التوثيق / المدرسة أو الصفة") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = {
                        val msg = "طلب توثيق حساب منصة القمة:\nالاسم: $displayName\nاليوزر: @${handle.ifBlank { "student" }}\nالصف: $gradeLabel\nالتفاصيل: $note"
                        openTelegramSupport(context, msg)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("إرسال للمراجعة عبر تليجرام")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(handle.ifBlank { username }, note)
                    onDismiss()
                },
                enabled = currentStatus != VerificationStatus.VERIFIED,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("حفظ الطلب")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        },
    )
}

@Composable
fun GuestEntryDialog(
    onEnter: (GuestProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    LocalAuthDialog(
        onAuthenticated = onEnter,
        onDismiss = onDismiss,
    )
}

@Composable
fun LocalAuthDialog(
    onAuthenticated: (GuestProfile) -> Unit,
    onDismiss: () -> Unit,
    initialTab: Int = 1,
) {
    val context = LocalContext.current
    val hasSavedAccounts = remember { LocalSocialStore.listSavedAccountsCount(context) > 0 }
    var activeTab by remember { mutableIntStateOf(if (hasSavedAccounts) 0 else initialTab) }

    // Login state
    var loginIdentifier by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }

    // Register state
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }
    var system by remember { mutableStateOf(EducationSystem.THANAWEya) }
    var grade by remember { mutableStateOf(Grade.THIRD) }
    var track by remember { mutableStateOf(Track.SCIENCE) }
    var bacTrack by remember { mutableStateOf(BaccalaureateTrack.MEDICINE_LIFE) }
    var bacElective by remember { mutableStateOf(BaccalaureateTrack.MEDICINE_LIFE.electiveChoices.first()) }
    var location by remember { mutableStateOf(StudentLocation()) }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var authError by remember { mutableStateOf<String?>(null) }

    val cleanHandle = LocalSocialStore.sanitizeUsername(username)
    val canRegister = name.trim().length >= 2 &&
        cleanHandle.length >= 3 &&
        usernameError == null &&
        LocalSocialStore.isValidEmail(email) &&
        regPassword.length >= 6
    val canLogin = loginIdentifier.trim().isNotEmpty() && loginPassword.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.School, contentDescription = null, tint = QimmaGold)
                Text(
                    text = if (activeTab == 0) "تسجيل الدخول" else "إنشاء حساب طالب جديد",
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PrimaryTabRow(
                    selectedTabIndex = activeTab,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0; authError = null },
                        text = { Text("دخول", fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("local_auth_tab_login"),
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1; authError = null },
                        text = { Text("حساب جديد", fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("local_auth_tab_register"),
                    )
                }

                authError?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                if (activeTab == 0) {
                    Text(
                        text = "ادخل بالبريد الإلكتروني أو اسم المستخدم وكلمة السر. كل درجاتك ومهامك محفوظة حتى لو سجلت خروجاً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = loginIdentifier,
                        onValueChange = { loginIdentifier = it; authError = null },
                        label = { Text("البريد الإلكتروني أو @username") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("local_login_identifier"),
                    )
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it; authError = null },
                        label = { Text("كلمة السر") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                Icon(
                                    imageVector = if (showLoginPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showLoginPassword) "إخفاء كلمة السر" else "إظهار كلمة السر",
                                )
                            }
                        },
                        visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("local_login_password"),
                    )
                } else {
                    Text(
                        text = "لا نطلب تأكيد بريد إلكتروني. بياناتك تُحفظ بأمان ومشفرة بكلمة سرك ولا تُمسح عند تسجيل الخروج.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; authError = null },
                        label = { Text("الاسم الكامل") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("guest_name_input"),
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { raw ->
                            val cleaned = LocalSocialStore.sanitizeUsername(raw)
                            username = cleaned
                            authError = null
                            usernameError = when {
                                cleaned.isBlank() -> null
                                cleaned.length < 3 -> "3 أحرف إنجليزية على الأقل"
                                !LocalSocialStore.isUsernameAvailable(context, cleaned, "pending_new", false) ->
                                    "هذا اليوزر محجوز لطالب آخر أو للمالك"
                                else -> null
                            }
                        },
                        isError = usernameError != null,
                        supportingText = usernameError?.let { msg -> { Text(msg) } },
                        label = { Text("اسم المستخدم الفريد (@username)") },
                        placeholder = { Text("مثال: ahmed_2027") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("guest_username_input"),
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; authError = null },
                        label = { Text("البريد الإلكتروني") },
                        placeholder = { Text("example@mail.com") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("local_register_email"),
                    )
                    OutlinedTextField(
                        value = regPassword,
                        onValueChange = { regPassword = it; authError = null },
                        label = { Text("كلمة السر (6 أحرف أو أرقام على الأقل)") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                Icon(
                                    imageVector = if (showRegPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showRegPassword) "إخفاء كلمة السر" else "إظهار كلمة السر",
                                )
                            }
                        },
                        visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("local_register_password"),
                    )
                    AcademicSelectorsBlock(
                        system = system,
                        grade = grade,
                        track = track,
                        bacTrack = bacTrack,
                        bacElective = bacElective,
                        onSystemChange = { system = it },
                        onGradeChange = { grade = it },
                        onTrackChange = { track = it },
                        onBacTrackChange = { newTrack ->
                            bacTrack = newTrack
                            bacElective = newTrack.electiveChoices.firstOrNull().orEmpty()
                        },
                        onBacElectiveChange = { bacElective = it },
                    )
                    EgyptLocationPicker(
                        location = location,
                        onLocationChange = { location = it },
                    )
                }
            }
        },
        confirmButton = {
            if (activeTab == 0) {
                AlQimmaGradientButton(
                    text = "تسجيل الدخول",
                    enabled = canLogin,
                    onClick = {
                        LocalSocialStore.loginLocalAccount(context, loginIdentifier, loginPassword)
                            .onSuccess(onAuthenticated)
                            .onFailure { authError = it.message }
                    },
                    modifier = Modifier.testTag("local_login_confirm_button"),
                )
            } else {
                AlQimmaGradientButton(
                    text = "إنشاء الحساب وابدأ",
                    enabled = canRegister,
                    onClick = {
                        LocalSocialStore.registerLocalAccount(
                            context = context,
                            displayName = name,
                            username = cleanHandle,
                            email = email,
                            password = regPassword,
                            system = system,
                            grade = grade,
                            track = track,
                            bacTrack = bacTrack,
                            bacElective = bacElective,
                            governorate = location.governorate,
                            district = location.district,
                            school = location.toSchoolStorageString(),
                        )
                            .onSuccess { created ->
                                if (location.governorate.isNotBlank() || location.schoolName.isNotBlank()) {
                                    EgyptLocations.saveLocation(context, created.accountId, location)
                                }
                                onAuthenticated(created)
                            }
                            .onFailure { authError = it.message }
                    },
                    modifier = Modifier.testTag("guest_enter_confirm_button"),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}

@Composable
fun AcademicSetupDialog(
    initialName: String,
    initialUsername: String,
    initialSystem: EducationSystem,
    initialGrade: Grade,
    initialTrack: Track,
    initialBacTrack: BaccalaureateTrack,
    ownerKey: String,
    isOwner: Boolean,
    onSave: (String, String, EducationSystem, Grade, Track, BaccalaureateTrack) -> Unit,
    onDismiss: (() -> Unit)? = null,
    onLocationSaved: (StudentLocation) -> Unit = {},
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialName) }
    var username by remember { mutableStateOf(if (isOwner) "Hamo" else initialUsername) }
    var system by remember { mutableStateOf(initialSystem) }
    var grade by remember { mutableStateOf(initialGrade) }
    var track by remember { mutableStateOf(initialTrack) }
    var bacTrack by remember { mutableStateOf(initialBacTrack) }
    var location by remember(ownerKey) { mutableStateOf(EgyptLocations.loadLocation(context, ownerKey)) }
    var usernameError by remember { mutableStateOf<String?>(null) }

    val cleanHandle = if (isOwner) "Hamo" else LocalSocialStore.sanitizeUsername(username)
    val canSubmit = name.trim().length >= 2 && cleanHandle.length >= 3 && usernameError == null

    AlertDialog(
        onDismissRequest = { onDismiss?.invoke() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.School, contentDescription = null, tint = QimmaGold)
                Text("حدّد صفك ومسارك الدراسي")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "سنعرض لك فقط الدروس والملفات والامتحانات المناسبة لسنتك وتخصصك بدون أي تشتيت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { raw ->
                        if (isOwner) return@OutlinedTextField
                        val cleaned = LocalSocialStore.sanitizeUsername(raw)
                        username = cleaned
                        usernameError = when {
                            cleaned.isBlank() -> null
                            cleaned.length < 3 -> "3 أحرف على الأقل"
                            !LocalSocialStore.isUsernameAvailable(context, cleaned, ownerKey, isOwner) ->
                                "اليوزر محجوز — اختر اسماً مختلفاً"
                            else -> null
                        }
                    },
                    enabled = !isOwner,
                    isError = usernameError != null,
                    supportingText = if (isOwner) {
                        { Text("معرّف المالك الرسمي الموثّق") }
                    } else usernameError?.let { msg -> { Text(msg) } },
                    label = { Text("اسم المستخدم (@username)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                AcademicSelectorsBlock(
                    system = system,
                    grade = grade,
                    track = track,
                    bacTrack = bacTrack,
                    onSystemChange = { system = it },
                    onGradeChange = { grade = it },
                    onTrackChange = { track = it },
                    onBacTrackChange = { bacTrack = it },
                )
                EgyptLocationPicker(
                    location = location,
                    onLocationChange = { location = it },
                )
            }
        },
        confirmButton = {
            AlQimmaGradientButton(
                text = "حفظ ومتابعة",
                enabled = canSubmit,
                onClick = {
                    if (!isOwner && !LocalSocialStore.isUsernameAvailable(context, cleanHandle, ownerKey, false)) {
                        usernameError = "اليوزر مستخدم بالفعل"
                        return@AlQimmaGradientButton
                    }
                    if (location.governorate.isNotBlank() || location.schoolName.isNotBlank()) {
                        EgyptLocations.saveLocation(context, ownerKey, location)
                        onLocationSaved(location)
                    }
                    onSave(name.trim(), cleanHandle, system, grade, track, bacTrack)
                },
            )
        },
        dismissButton = onDismiss?.let { dismiss ->
            { TextButton(onClick = dismiss) { Text("لاحقاً") } }
        },
    )
}

@Composable
fun AcademicSelectorsBlock(
    system: EducationSystem,
    grade: Grade,
    track: Track,
    bacTrack: BaccalaureateTrack,
    bacElective: String = bacTrack.electiveChoices.firstOrNull().orEmpty(),
    onSystemChange: (EducationSystem) -> Unit,
    onGradeChange: (Grade) -> Unit,
    onTrackChange: (Track) -> Unit,
    onBacTrackChange: (BaccalaureateTrack) -> Unit,
    onBacElectiveChange: (String) -> Unit = {},
) {
    Text("النظام الدراسي", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(EducationSystem.entries) { sys ->
            FilterChip(
                selected = system == sys,
                onClick = { onSystemChange(sys) },
                label = { Text(sys.labelAr) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
    Text("الصف الدراسي", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(Grade.entries) { g ->
            val label = if (system == EducationSystem.BACCALAUREATE) {
                when (g) {
                    Grade.FIRST -> "أولى بكالوريا"
                    Grade.SECOND -> "ثانية بكالوريا"
                    Grade.THIRD -> "ثالثة بكالوريا"
                }
            } else g.labelAr
            FilterChip(
                selected = grade == g,
                onClick = { onGradeChange(g) },
                label = { Text(label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
    if (grade != Grade.FIRST) {
        if (system == EducationSystem.THANAWEya) {
            Text("الشعبة", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Track.entries) { t ->
                    FilterChip(
                        selected = track == t,
                        onClick = { onTrackChange(t) },
                        label = { Text(t.labelAr) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        } else {
            Text("مسار البكالوريا المصرية (الرسمي)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BaccalaureateTrack.entries) { bt ->
                    FilterChip(
                        selected = bacTrack == bt,
                        onClick = { onBacTrackChange(bt) },
                        label = { Text(bt.labelAr) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            if (grade == Grade.SECOND) {
                Text("المادة التخصصية الاختيارية (ثانية بكالوريا)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bacTrack.electiveChoices) { choice ->
                        FilterChip(
                            selected = bacElective == choice,
                            onClick = { onBacElectiveChange(choice) },
                            label = { Text(choice) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = QimmaPrimary.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, QimmaPrimary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (grade == Grade.SECOND) "مواد المسار: ${bacTrack.grade2Choices}"
                        else "مواد التخصص: ${bacTrack.grade3Subjects}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = bacTrack.examRuleNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    } else if (system == EducationSystem.BACCALAUREATE) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = QimmaPrimary.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, QimmaPrimary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "السنة التأسيسية (داخل المجموع): عربي • إنجليزي • تاريخ • رياضيات • علوم متكاملة • فلسفة • تربية دينية (+ البرمجة واللغة الثانية خارج المجموع).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}
