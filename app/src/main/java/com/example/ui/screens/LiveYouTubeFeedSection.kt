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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BaccalaureateTrack
import com.example.data.CurriculumFilter
import com.example.data.EducationSystem
import com.example.data.Grade
import com.example.data.Lesson
import com.example.data.Track
import com.example.data.YouTubeFeedResult
import com.example.data.YouTubeLiveService
import com.example.data.YouTubeLiveVideo
import com.example.data.YouTubeSortOrder
import com.example.data.formatArabicCount
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentRose
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.StatusSuccessDark

/**
 * Live YouTube Data API v3 Discovery Screen tailored strictly to the student's
 * grade, education system (ثانوية عامة / بكالوريا مصرية), track, and subject.
 * Ranks videos by MOST VIEWED (الأكثر مشاهدة) or LATEST (الأحدث) with real statistics,
 * and opens every video directly INSIDE the in-app player.
 */
@Composable
fun LiveYouTubeFeedScreen(
    system: EducationSystem,
    grade: Grade,
    track: Track,
    bacTrack: BaccalaureateTrack,
    onPlayLessonInApp: (Lesson) -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenCuratedLessons: (() -> Unit)? = null,
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    val context = LocalContext.current
    var sortOrder by remember { mutableStateOf(YouTubeSortOrder.MOST_VIEWED) }
    var selectedSubject by remember { mutableStateOf("الكل") }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var feedState by remember { mutableStateOf<YouTubeFeedResult?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val gradeLabel = remember(system, grade, track, bacTrack) {
        CurriculumFilter.gradeTrackTitle(system, grade, track, bacTrack)
    }
    val subjects = remember(system, grade, track, bacTrack) {
        listOf("الكل") + listOf(
            "اللغة العربية",
            "اللغة الإنجليزية",
            "الفيزياء",
            "الكيمياء",
            "الأحياء",
            "الرياضيات",
            "التاريخ",
            "الجغرافيا",
            "الفلسفة",
            "البرمجة",
        )
    }

    LaunchedEffect(system, grade, track, bacTrack, selectedSubject, sortOrder, refreshNonce) {
        isLoading = true
        feedState = YouTubeLiveService.fetchVideos(
            context = context,
            system = system,
            grade = grade,
            track = track,
            bacTrack = bacTrack,
            subject = selectedSubject,
            sortOrder = sortOrder,
            forceRefresh = refreshNonce > 0,
        )
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (onBack != null) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الأكثر رواجاً لصفك الآن", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(gradeLabel, style = MaterialTheme.typography.labelSmall, color = QimmaGold)
                    }
                    IconButton(
                        onClick = { refreshNonce += 1 },
                        modifier = Modifier.testTag("youtube_live_refresh"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "تحديث الفيديوهات", tint = QimmaElectric)
                    }
                }
            }
        }

        // Sort Chips: Most Viewed vs Latest
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            YouTubeSortOrder.entries.forEach { order ->
                FilterChip(
                    selected = sortOrder == order,
                    onClick = { sortOrder = order },
                    label = { Text(order.labelAr, fontWeight = if (sortOrder == order) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            if (onBack == null) {
                IconButton(onClick = { refreshNonce += 1 }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تحديث", tint = QimmaElectric)
                }
            }
        }

        // Subject Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(subjects) { s ->
                FilterChip(
                    selected = selectedSubject == s,
                    onClick = { selectedSubject = s },
                    label = { Text(s) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = QimmaPrimary)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "جاري جلب أحدث وأعلى فيديوهات $gradeLabel من YouTube...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            feedState is YouTubeFeedResult.ApiKeyMissing -> {
                Box(modifier = Modifier.padding(16.dp)) {
                    AlQimmaCard(borderColor = QimmaGold.copy(0.45f)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(40.dp))
                            Text(
                                text = "ميزة الترند المباشر جاهزة للتفعيل",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "أضف مفتاح YouTube Data API v3 باسم YOUTUBE_API_KEY في لوحة Secrets داخل AI Studio، وهتظهر تلقائياً أحدث وأعلى الفيديوهات مشاهدة لـ $gradeLabel بإحصائياتها الحقيقية وتشتغل جوه التطبيق.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            if (onOpenCuratedLessons != null) {
                                AlQimmaGradientButton(
                                    text = "تصفّح دروس القمة الجاهزة الآن",
                                    icon = Icons.Rounded.AutoAwesome,
                                    goldAccent = true,
                                    onClick = onOpenCuratedLessons,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }

            feedState is YouTubeFeedResult.Error -> {
                val msg = (feedState as YouTubeFeedResult.Error).message
                Box(modifier = Modifier.padding(16.dp)) {
                    AlQimmaEmptyState(
                        title = "تعذّر التحديث المباشر",
                        message = msg,
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        actionLabel = "إعادة المحاولة",
                        onAction = { refreshNonce += 1 },
                    )
                }
            }

            feedState is YouTubeFeedResult.Success -> {
                val res = feedState as YouTubeFeedResult.Success
                if (res.videos.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        AlQimmaEmptyState(
                            title = "لا توجد نتائج مطابقة حالياً",
                            message = "جرّب تغيير المادة أو اضغط تحديث.",
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            actionLabel = "عرض كل المواد",
                            onAction = { selectedSubject = "الكل" },
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AlQimmaBadge(
                                    text = if (res.fromCache) "مُحدّث مؤخراً • محفوظ لتوفير الباقة" else "بث حي من YouTube الآن ✓",
                                    containerColor = StatusSuccessDark.copy(0.16f),
                                    contentColor = StatusSuccessDark,
                                )
                                Text(
                                    text = "${res.videos.size} فيديو",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        items(res.videos, key = { it.videoId }) { video ->
                            LiveYouTubeVideoCard(
                                video = video,
                                onClick = { onPlayLessonInApp(video.toLesson()) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveYouTubeVideoCard(
    video: YouTubeLiveVideo,
    onClick: () -> Unit,
) {
    val fallbackRes = remember(video.subject) { subjectBannerRes(video.subject) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, AccentRose.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(fallbackRes),
                    error = painterResource(fallbackRes),
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep.copy(alpha = 0.28f)),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(QimmaPrimary.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل داخل التطبيق", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyDeep.copy(alpha = 0.82f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${video.durationMinutes} د",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = QimmaGold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${formatArabicCount(video.viewCount)} مشاهدة",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = video.channelTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentTextColor(),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (video.likeCount > 0L) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(13.dp))
                                Text(formatArabicCount(video.likeCount), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (video.publishedAt.length >= 10) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                                Text(video.publishedAt.take(10), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
