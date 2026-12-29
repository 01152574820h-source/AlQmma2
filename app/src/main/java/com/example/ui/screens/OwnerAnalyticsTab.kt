package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccessLevel
import com.example.data.BaccalaureateTrack
import com.example.data.CodeStatus
import com.example.data.EducationSystem
import com.example.data.Grade
import com.example.data.LeagueTier
import com.example.data.Lesson
import com.example.data.SubscriptionCode
import com.example.data.Track
import com.example.data.UserProfile
import com.example.data.YouTubeFeedResult
import com.example.data.YouTubeLiveService
import com.example.data.YouTubeSortOrder
import com.example.data.formatArabicCount
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaStatTile
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentRose
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.data.engine.ContentManagementEngine
import com.example.data.engine.DigitalLibraryAndMediaEngine
import com.example.data.engine.OfflineSyncEngine
import com.example.ui.theme.StatusSuccessDark

@Composable
fun OwnerAnalyticsTab(
    users: List<UserProfile>,
    codes: List<SubscriptionCode>,
    lessons: List<Lesson>,
    onPublishTrendingLesson: (
        title: String,
        subject: String,
        unit: String,
        teacher: String,
        grade: Grade,
        track: Track,
        durationMin: Int,
        videoUrl: String,
        summary: String,
        access: AccessLevel,
    ) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val totalUsers = users.size
    val vipUsers = users.count { it.hasProAccess }
    val vipPercent = if (totalUsers == 0) 0 else (vipUsers * 100) / totalUsers
    val totalCodes = codes.size
    val usedCodes = codes.count { it.statusEnum == CodeStatus.USED }
    val codeUsePercent = if (totalCodes == 0) 0 else (usedCodes * 100) / totalCodes
    val totalLessonsCompleted = users.sumOf { it.lessonsCompleted }
    val totalExamsTaken = users.sumOf { it.examsTaken }
    val topStudents = remember(users) { users.sortedByDescending { it.xp }.take(10) }
    val contentAudit = remember(lessons) {
        ContentManagementEngine.auditCatalog(lessons = lessons, exams = emptyList(), libraryItems = emptyList())
    }
    val videoHealth = remember {
        DigitalLibraryAndMediaEngine.summarizeVideoHealth(
            events = DigitalLibraryAndMediaEngine.loadTelemetry(context),
            currentNetwork = OfflineSyncEngine.detectNetworkStatus(context),
        )
    }

    val apiConfigured = remember { YouTubeLiveService.isConfigured() }
    var targetGrade by remember { mutableStateOf(Grade.THIRD) }
    var targetSystem by remember { mutableStateOf(EducationSystem.THANAWEya) }
    var sortOrder by remember { mutableStateOf(YouTubeSortOrder.MOST_VIEWED) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var ytResult by remember { mutableStateOf<YouTubeFeedResult?>(null) }
    var ytLoading by remember { mutableStateOf(false) }

    LaunchedEffect(targetGrade, targetSystem, sortOrder, refreshNonce) {
        if (!apiConfigured) {
            ytResult = YouTubeFeedResult.ApiKeyMissing
            return@LaunchedEffect
        }
        ytLoading = true
        ytResult = YouTubeLiveService.fetchVideos(
            context = context,
            system = targetSystem,
            grade = targetGrade,
            track = Track.SCIENCE,
            bacTrack = BaccalaureateTrack.MEDICINE_LIFE,
            subject = "الكل",
            sortOrder = sortOrder,
            forceRefresh = refreshNonce > 0,
            maxResults = 6,
        )
        ytLoading = false
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // KPI Conversion Tiles
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AlQimmaStatTile(
                    label = "نسبة المشتركين VIP",
                    value = "$vipPercent%",
                    icon = Icons.Rounded.WorkspacePremium,
                    accent = QimmaGold,
                    modifier = Modifier.weight(1f),
                )
                AlQimmaStatTile(
                    label = "استهلاك الأكواد",
                    value = "$codeUsePercent%",
                    icon = Icons.Rounded.Key,
                    accent = StatusSuccessDark,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AlQimmaStatTile(
                    label = "دروس مكتملة",
                    value = "$totalLessonsCompleted",
                    icon = Icons.Rounded.CheckCircle,
                    accent = QimmaElectric,
                    modifier = Modifier.weight(1f),
                )
                AlQimmaStatTile(
                    label = "امتحانات محلولة",
                    value = "$totalExamsTaken",
                    icon = Icons.Rounded.Analytics,
                    accent = AccentCyan,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Content Health, Completeness & Video Telemetry Audit
        item {
            AlQimmaCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "تدقيق جودة المحتوى وأداء الفيديو",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlQimmaBadge(
                            text = "اكتمال: ${contentAudit.completenessScorePercent}%",
                            containerColor = (if (contentAudit.completenessScorePercent >= 80) StatusSuccessDark else QimmaGold).copy(alpha = 0.16f),
                            contentColor = if (contentAudit.completenessScorePercent >= 80) StatusSuccessDark else QimmaGold,
                        )
                        AlQimmaBadge(
                            text = "تكرارات: ${contentAudit.duplicates.size}",
                            containerColor = (if (contentAudit.duplicates.isEmpty()) StatusSuccessDark else AccentRose).copy(alpha = 0.16f),
                            contentColor = if (contentAudit.duplicates.isEmpty()) StatusSuccessDark else AccentRose,
                        )
                        AlQimmaBadge(
                            text = "ملاحظات: ${contentAudit.issues.size}",
                            containerColor = QimmaElectric.copy(alpha = 0.16f),
                            contentColor = QimmaElectric,
                        )
                    }
                    Text(
                        text = "الدروس المنشورة: ${contentAudit.publishedLessons} • المخفية/المؤرشفة: ${contentAudit.archivedOrHiddenLessons}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "تشخيص المشغل: ${videoHealth.diagnosisAr} (تقطّع: ${videoHealth.bufferingCount} • أخطاء: ${videoHealth.errorCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Grade Distribution Bars
        item {
            AlQimmaCard {
                Text("توزيع الطلاب حسب الصف الدراسي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Grade.entries.forEach { g ->
                        val count = users.count { it.gradeEnum == g }
                        val ratio = if (totalUsers == 0) 0f else count.toFloat() / totalUsers.toFloat()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(g.labelAr, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("$count طالب (${(ratio * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = QimmaElectric,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(100.dp)),
                            )
                        }
                    }
                }
            }
        }

        // Top Active Students
        item {
            AlQimmaCard(borderColor = QimmaGold.copy(0.38f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = QimmaGold)
                    Text("أنشط الطلاب على المنصة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                if (topStudents.isEmpty()) {
                    Text("لا يوجد طلاب مسجلون بعد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topStudents.forEachIndexed { idx, s ->
                            val league = LeagueTier.forXp(s.xp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (idx < 3) QimmaGold.copy(0.24f) else MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (idx < 3) QimmaGold else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.displayName.ifBlank { "طالب القمة" }, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${s.gradeEnum.labelAr} • ${league.labelAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                AlQimmaBadge(text = "${s.xp} XP", containerColor = QimmaGold.copy(0.18f), contentColor = QimmaGold)
                            }
                        }
                    }
                }
            }
        }

        // Live YouTube Trending Sync Panel for Owner
        item {
            AlQimmaCard(borderColor = AccentRose.copy(0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = AccentRose)
                        Text("استيراد دروس من ترند YouTube", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (apiConfigured) {
                        IconButton(onClick = { refreshNonce += 1 }, modifier = Modifier.testTag("owner_yt_refresh")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "تحديث")
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                AlQimmaBadge(
                    text = if (apiConfigured) "YouTube API متصل ✓" else "بانتظار مفتاح YOUTUBE_API_KEY في Secrets",
                    containerColor = if (apiConfigured) StatusSuccessDark.copy(0.18f) else QimmaGold.copy(0.18f),
                    contentColor = if (apiConfigured) StatusSuccessDark else QimmaGold,
                )
                Spacer(Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EducationSystem.entries) { sys ->
                        FilterChip(
                            selected = targetSystem == sys,
                            onClick = { targetSystem = sys },
                            label = { Text(sys.labelAr) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                    items(Grade.entries) { g ->
                        FilterChip(
                            selected = targetGrade == g,
                            onClick = { targetGrade = g },
                            label = { Text(g.labelAr) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    YouTubeSortOrder.entries.forEach { order ->
                        FilterChip(
                            selected = sortOrder == order,
                            onClick = { sortOrder = order },
                            label = { Text(order.labelAr) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                when {
                    !apiConfigured -> {
                        Text(
                            text = "بعد إضافة YOUTUBE_API_KEY في لوحة Secrets داخل AI Studio، تقدر تستعرض هنا أعلى الفيديوهات مشاهدة وأحدثها لكل صف ومسار وتنشرها للطلاب داخل المنصة بضغطة واحدة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ytLoading -> {
                        Box(modifier = Modifier.fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AccentRose, modifier = Modifier.size(28.dp))
                        }
                    }
                    ytResult is YouTubeFeedResult.Success -> {
                        val vids = (ytResult as YouTubeFeedResult.Success).videos
                        if (vids.isEmpty()) {
                            Text("لا توجد نتائج حالياً.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                vids.forEach { v ->
                                    val alreadyAdded = lessons.any { it.videoUrl == v.videoUrl }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.5f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(v.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    "${v.channelTitle} • ${formatArabicCount(v.viewCount)} مشاهدة • ${v.durationMinutes} د",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accentTextColor(),
                                                )
                                            }
                                            IconButton(
                                                enabled = !alreadyAdded,
                                                onClick = {
                                                    onPublishTrendingLesson(
                                                        v.title,
                                                        v.subject,
                                                        "مُختار من ترند YouTube (${formatArabicCount(v.viewCount)} مشاهدة)",
                                                        v.channelTitle,
                                                        v.grade,
                                                        v.track,
                                                        v.durationMinutes.toInt(),
                                                        v.videoUrl,
                                                        v.description.take(280),
                                                        AccessLevel.FREE,
                                                    )
                                                    onNotify("تم نشر «${v.title.take(30)}» للطلاب ✓")
                                                },
                                            ) {
                                                Icon(
                                                    imageVector = if (alreadyAdded) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircle,
                                                    contentDescription = "نشر الدرس للطلاب",
                                                    tint = if (alreadyAdded) StatusSuccessDark else QimmaGold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    ytResult is YouTubeFeedResult.Error -> {
                        Text(
                            text = (ytResult as YouTubeFeedResult.Error).message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
