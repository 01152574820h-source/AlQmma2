package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.CodeStatus
import com.example.data.EGYPTIAN_SUBJECTS
import com.example.data.GradeScope
import com.example.data.PlanTier
import com.example.data.SubscriptionCode
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaLoadingBox
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.StatusDangerDark
import com.example.ui.theme.StatusSuccessDark

@Composable
fun OwnerCodeGeneratorTab(
    codesState: UiState<List<SubscriptionCode>>,
    lastGeneratedCodes: List<String>,
    isBusy: Boolean,
    onGenerate: (prefix: String, count: Int, tier: PlanTier, days: Int, grade: GradeScope, subject: String, batch: String, note: String) -> Unit,
    onClearLastGenerated: () -> Unit,
    onSetStatus: (String, CodeStatus) -> Unit,
    onDeleteCode: (String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    var prefix by remember { mutableStateOf("QM") }
    var countText by remember { mutableStateOf("5") }
    var selectedTier by remember { mutableStateOf(PlanTier.MONTHLY) }
    var daysText by remember { mutableStateOf("30") }
    var gradeScope by remember { mutableStateOf(GradeScope.ALL) }
    var subjectScope by remember { mutableStateOf("ALL") }
    var batchName by remember { mutableStateOf("دفعة جديدة") }
    var note by remember { mutableStateOf("") }
    var filterStatus by remember { mutableIntStateOf(0) } // 0=all,1=active,2=used,3=revoked
    var search by remember { mutableStateOf("") }

    val allCodes = (codesState as? UiState.Success)?.data.orEmpty()
    val filteredCodes = remember(allCodes, filterStatus, search) {
        allCodes.filter { c ->
            val matchStatus = when (filterStatus) {
                1 -> c.statusEnum == CodeStatus.ACTIVE
                2 -> c.statusEnum == CodeStatus.USED
                3 -> c.statusEnum == CodeStatus.REVOKED
                else -> true
            }
            val q = search.trim().uppercase()
            val matchSearch = q.isEmpty() || c.code.contains(q) || c.batchName.uppercase().contains(q) || c.usedByName.uppercase().contains(q)
            matchStatus && matchSearch
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Generator Form
        item {
            AlQimmaCard(borderColor = QimmaGold.copy(0.45f)) {
                Text("مولد أكواد الاشتراكات", style = MaterialTheme.typography.titleLarge, color = QimmaGold)
                Text(
                    "أنشئ كوداً واحداً أو دفعة حتى 50 كوداً بضغطة واحدة وشاركها مع الأدمن والطلاب.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prefix,
                        onValueChange = { prefix = it.uppercase().take(6) },
                        label = { Text("بادئة الكود") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = countText,
                        onValueChange = { countText = it.filter(Char::isDigit).take(2) },
                        label = { Text("العدد (1-50)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it.filter(Char::isDigit).take(4) },
                        label = { Text("الأيام") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("نوع الباقة", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PlanTier.paidTiers) { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = {
                                selectedTier = tier
                                daysText = tier.defaultDays.toString()
                            },
                            label = { Text(tier.labelAr) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Text("الصف المستهدف", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GradeScope.entries) { g ->
                        FilterChip(
                            selected = gradeScope == g,
                            onClick = { gradeScope = g },
                            label = { Text(g.labelAr) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                if (selectedTier == PlanTier.SUBJECT) {
                    Text("المادة", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EGYPTIAN_SUBJECTS.take(8)) { s ->
                            FilterChip(
                                selected = subjectScope == s,
                                onClick = { subjectScope = s },
                                label = { Text(s) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = batchName,
                        onValueChange = { batchName = it },
                        label = { Text("اسم الدفعة / الأدمن") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("ملاحظة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(12.dp))
                AlQimmaGradientButton(
                    text = if (isBusy) "جاري التوليد..." else "توليد الأكواد الآن",
                    icon = Icons.Rounded.Key,
                    goldAccent = true,
                    enabled = !isBusy,
                    onClick = {
                        onGenerate(
                            prefix,
                            countText.toIntOrNull()?.coerceIn(1, 50) ?: 1,
                            selectedTier,
                            daysText.toIntOrNull()?.coerceIn(1, 3650) ?: selectedTier.defaultDays,
                            gradeScope,
                            if (selectedTier == PlanTier.SUBJECT) subjectScope else "ALL",
                            batchName,
                            note,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_codes_button"),
                )
            }
        }

        // Freshly generated batch box
        if (lastGeneratedCodes.isNotEmpty()) {
            item {
                val joined = lastGeneratedCodes.joinToString("\n")
                AlQimmaCard(borderColor = StatusSuccessDark.copy(0.6f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("تم توليد ${lastGeneratedCodes.size} كود جاهز", style = MaterialTheme.typography.titleMedium, color = StatusSuccessDark)
                        TextButton(onClick = onClearLastGenerated) { Text("إخفاء") }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = joined,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                copyText(context, "Al-Qimma Codes", joined)
                                onNotify("تم نسخ كل الأكواد")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("نسخ الكل")
                        }
                        OutlinedButton(
                            onClick = { shareText(context, "أكواد اشتراك منصة القمة:\n$joined") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("مشاركة")
                        }
                    }
                }
            }
        }

        // Filter & Search
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("ابحث بالكود أو اسم الدفعة أو الطالب...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val labels = listOf(
                    "الكل (${allCodes.size})",
                    "متاح (${allCodes.count { it.statusEnum == CodeStatus.ACTIVE }})",
                    "مستخدم (${allCodes.count { it.statusEnum == CodeStatus.USED }})",
                    "ملغي (${allCodes.count { it.statusEnum == CodeStatus.REVOKED }})",
                )
                items(labels.indices.toList()) { idx ->
                    FilterChip(
                        selected = filterStatus == idx,
                        onClick = { filterStatus = idx },
                        label = { Text(labels[idx]) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        if (codesState is UiState.Loading) {
            item { AlQimmaLoadingBox("جاري تحميل الأكواد...") }
        } else if (filteredCodes.isEmpty()) {
            item {
                AlQimmaEmptyState(
                    title = "لا توجد أكواد مطابقة",
                    message = "استخدم النموذج بالأعلى لتوليد أكواد اشتراك جديدة.",
                    icon = Icons.Rounded.Key,
                )
            }
        } else {
            items(filteredCodes, key = { it.code }) { item ->
                val statusColor = when (item.statusEnum) {
                    CodeStatus.ACTIVE -> StatusSuccessDark
                    CodeStatus.USED -> QimmaElectric
                    CodeStatus.REVOKED -> StatusDangerDark
                }
                AlQimmaCard(borderColor = statusColor.copy(0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${item.planEnum.labelAr} • ${item.durationDays} يوم • ${item.batchName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (item.usedByName.isNotBlank()) {
                                Text(
                                    text = "استخدمه: ${item.usedByName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QimmaGold,
                                )
                            }
                        }
                        AlQimmaBadge(
                            text = item.statusEnum.labelAr,
                            containerColor = statusColor.copy(0.18f),
                            contentColor = statusColor,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = {
                            copyText(context, "Code", item.code)
                            onNotify("تم نسخ ${item.code}")
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الكود")
                        }
                        IconButton(onClick = {
                            shareText(context, "كود اشتراك منصة القمة (${item.planEnum.labelAr}):\n${item.code}")
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "مشاركة الكود")
                        }
                        if (item.statusEnum == CodeStatus.ACTIVE) {
                            IconButton(onClick = { onSetStatus(item.code, CodeStatus.REVOKED) }) {
                                Icon(Icons.Rounded.Block, contentDescription = "إلغاء الكود", tint = QimmaGold)
                            }
                        } else if (item.statusEnum == CodeStatus.REVOKED) {
                            IconButton(onClick = { onSetStatus(item.code, CodeStatus.ACTIVE) }) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "إعادة تفعيل", tint = StatusSuccessDark)
                            }
                        }
                        IconButton(onClick = { onDeleteCode(item.code) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف الكود", tint = StatusDangerDark)
                        }
                    }
                }
            }
        }
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "مشاركة أكواد القمة"))
    }
}
