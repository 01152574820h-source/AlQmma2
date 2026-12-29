package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaSearchBar
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusSuccessDark

private data class SurahInfo(
    val number: Int,
    val name: String,
    val juz: Int,
    val startPage: Int,
    val ayahsCount: Int,
    val type: String,
)

private enum class AzkarCategory(val labelAr: String) {
    MORNING("الصباح"),
    EVENING("المساء"),
    STUDY("المذاكرة"),
    SLEEP("النوم"),
}

private data class ZikrSessionItem(
    val id: String,
    val category: AzkarCategory,
    val title: String,
    val subtitle: String,
    val targetCount: Int,
)

private val CORE_SURAH_INDEX = listOf(
    SurahInfo(1, "الفاتحة", 1, 1, 7, "مكية"),
    SurahInfo(2, "البقرة", 1, 2, 286, "مدنية"),
    SurahInfo(3, "آل عمران", 3, 50, 200, "مدنية"),
    SurahInfo(4, "النساء", 4, 77, 176, "مدنية"),
    SurahInfo(5, "المائدة", 6, 106, 120, "مدنية"),
    SurahInfo(12, "يوسف", 12, 235, 111, "مكية"),
    SurahInfo(18, "الكهف", 15, 293, 110, "مكية"),
    SurahInfo(19, "مريم", 16, 305, 98, "مكية"),
    SurahInfo(20, "طه", 16, 312, 135, "مكية"),
    SurahInfo(36, "يس", 22, 440, 83, "مكية"),
    SurahInfo(55, "الرحمن", 27, 531, 78, "مدنية"),
    SurahInfo(56, "الواقعة", 27, 534, 96, "مكية"),
    SurahInfo(67, "الملك", 29, 562, 30, "مكية"),
    SurahInfo(78, "النبأ", 30, 582, 40, "مكية"),
    SurahInfo(87, "الأعلى", 30, 591, 19, "مكية"),
    SurahInfo(93, "الضحى", 30, 596, 11, "مكية"),
    SurahInfo(94, "الشرح", 30, 596, 8, "مكية"),
    SurahInfo(103, "العصر", 30, 601, 3, "مكية"),
    SurahInfo(108, "الكوثر", 30, 602, 3, "مكية"),
    SurahInfo(112, "الإخلاص", 30, 604, 4, "مكية"),
    SurahInfo(113, "الفلق", 30, 604, 5, "مكية"),
    SurahInfo(114, "الناس", 30, 604, 6, "مكية"),
)

private val AZKAR_ITEMS = listOf(
    ZikrSessionItem("m1", AzkarCategory.MORNING, "استفتاح اليوم بالحمد", "ذكر الصباح اليومي لبداية مطمئنة", 3),
    ZikrSessionItem("m2", AzkarCategory.MORNING, "التسبيح والتحميد والتهليل", "تسبيح خفيف مع بداية المذاكرة", 33),
    ZikrSessionItem("m3", AzkarCategory.MORNING, "الاستغفار الصباحي", "هدوء وتركيز قبل الدروس", 3),
    ZikrSessionItem("e1", AzkarCategory.EVENING, "حمد المساء والشكر", "مراجعة اليوم بروح هادئة", 3),
    ZikrSessionItem("e2", AzkarCategory.EVENING, "التسبيح بعد المذاكرة", "طمأنينة في ختام جلسة اليوم", 33),
    ZikrSessionItem("e3", AzkarCategory.EVENING, "الصلاة والسلام على النبي", "ذكر مسائي مبارك", 10),
    ZikrSessionItem("st1", AzkarCategory.STUDY, "نية الفهم والعلم النافع", "قبل بدء الحصة أو الامتحان", 1),
    ZikrSessionItem("st2", AzkarCategory.STUDY, "التوكل والسكينة قبل الحل", "لتخفيف التوتر وزيادة التركيز", 3),
    ZikrSessionItem("st3", AzkarCategory.STUDY, "الحمد بعد إنجاز الدرس", "ختام جلسة المذاكرة بالشكر", 3),
    ZikrSessionItem("sl1", AzkarCategory.SLEEP, "التسبيح الهادئ قبل النوم", "33 تسبيحة • 33 تحميدة • 34 تكبيرة", 33),
    ZikrSessionItem("sl2", AzkarCategory.SLEEP, "الاستغفار الختامي", "راحة بال بعد يوم دراسي طويل", 3),
)

private const val PREFS_QURAN = "alqimma_quran_azkar_v1"

private fun qPrefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_QURAN, Context.MODE_PRIVATE)

private fun safeAccount(raw: String) =
    raw.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")

@Composable
fun QuranAzkarScreen(
    accountKey: String,
    onBack: () -> Unit,
    onNotify: (String) -> Unit = {},
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val safeKey = remember(accountKey) { safeAccount(accountKey) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var bookmarkedSurah by remember(safeKey) {
        mutableIntStateOf(qPrefs(context).getInt("bm_surah_$safeKey", 1))
    }
    var pagesDoneToday by remember(safeKey) {
        mutableIntStateOf(qPrefs(context).getInt("wird_done_$safeKey", 0))
    }
    var dailyTargetPages by remember(safeKey) {
        mutableIntStateOf(qPrefs(context).getInt("wird_target_$safeKey", 4))
    }
    var selectedCategory by remember { mutableStateOf(AzkarCategory.MORNING) }
    val counts = remember(safeKey) {
        mutableStateMapOf<String, Int>().apply {
            AZKAR_ITEMS.forEach { item ->
                put(item.id, qPrefs(context).getInt("zikr_${safeKey}_${item.id}", 0))
            }
        }
    }
    var morningReminder by remember(safeKey) {
        mutableStateOf(qPrefs(context).getBoolean("rem_morning_$safeKey", false))
    }
    var eveningReminder by remember(safeKey) {
        mutableStateOf(qPrefs(context).getBoolean("rem_evening_$safeKey", false))
    }
    var studyReminder by remember(safeKey) {
        mutableStateOf(qPrefs(context).getBoolean("rem_study_$safeKey", false))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("quran_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "القرآن والورد والأذكار",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "رفيق السكينة والتركيز أثناء المذاكرة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            listOf("فهرس المصحف والورد", "عدّاد الأذكار", "التنبيهات").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            maxLines = 1,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        when (selectedTab) {
            0 -> {
                val filteredSurahs = remember(searchQuery) {
                    val q = searchQuery.trim()
                    if (q.isEmpty()) CORE_SURAH_INDEX
                    else CORE_SURAH_INDEX.filter {
                        it.name.contains(q) || "${it.number}" == q || "جزء ${it.juz}".contains(q)
                    }
                }
                val savedSurahInfo = CORE_SURAH_INDEX.firstOrNull { it.number == bookmarkedSurah }
                    ?: CORE_SURAH_INDEX.first()
                val progress = if (dailyTargetPages <= 0) 0f else (pagesDoneToday.toFloat() / dailyTargetPages).coerceIn(0f, 1f)

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Daily Wird Tracker Hero Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, QimmaElectric.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(QimmaPrimaryDeep, NavyDeep, Color(0xFF0E3A40))
                                    )
                                ),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = QimmaElectric,
                                        )
                                        Text(
                                            text = "وردك اليومي",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                        )
                                    }
                                    AlQimmaBadge(
                                        text = "علامة: ${savedSurahInfo.name} (ص ${savedSurahInfo.startPage})",
                                        containerColor = QimmaElectric.copy(alpha = 0.2f),
                                        contentColor = QimmaElectric,
                                        icon = Icons.Rounded.Bookmark,
                                    )
                                }
                                Text(
                                    text = "أنجزت $pagesDoneToday من $dailyTargetPages صفحات اليوم",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = QimmaElectric,
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(100.dp)),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        onClick = {
                                            val next = (pagesDoneToday - 1).coerceAtLeast(0)
                                            pagesDoneToday = next
                                            qPrefs(context).edit().putInt("wird_done_$safeKey", next).apply()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص صفحة", tint = Color.White)
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            val next = pagesDoneToday + 1
                                            pagesDoneToday = next
                                            qPrefs(context).edit().putInt("wird_done_$safeKey", next).apply()
                                            if (next == dailyTargetPages) onNotify("تقبّل الله! أتممت وردك اليومي ✓")
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = QimmaPrimary,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("wird_add_page_button"),
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("إضافة صفحة مقروءة", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            pagesDoneToday = 0
                                            qPrefs(context).edit().putInt("wird_done_$safeKey", 0).apply()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = "بدء يوم جديد", tint = Color.White)
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "الهدف اليومي:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                    listOf(2, 4, 8, 20).forEach { goal ->
                                        val selected = dailyTargetPages == goal
                                        Surface(
                                            onClick = {
                                                dailyTargetPages = goal
                                                qPrefs(context).edit().putInt("wird_target_$safeKey", goal).apply()
                                            },
                                            shape = RoundedCornerShape(100.dp),
                                            color = if (selected) QimmaElectric else Color.White.copy(alpha = 0.12f),
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                            ) {
                                                Text(
                                                    text = "$goal ص",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) NavyDeep else Color.White,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        AlQimmaSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "ابحث باسم السورة أو رقم الجزء...",
                        )
                    }

                    items(filteredSurahs, key = { it.number }) { surah ->
                        val isBookmarked = surah.number == bookmarkedSurah
                        AlQimmaCard(
                            onClick = {
                                bookmarkedSurah = surah.number
                                qPrefs(context).edit().putInt("bm_surah_$safeKey", surah.number).apply()
                                onNotify("تم حفظ علامة القراءة عند سورة ${surah.name} (ص ${surah.startPage}) ✓")
                            },
                            borderColor = if (isBookmarked) QimmaPrimary else MaterialTheme.colorScheme.outlineVariant,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isBookmarked) QimmaPrimary.copy(alpha = 0.18f)
                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${surah.number}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isBookmarked) accentTextColor() else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سورة ${surah.name}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${surah.type} • الجزء ${surah.juz} • ${surah.ayahsCount} آية • ص ${surah.startPage}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isBookmarked) "علامة محفوظة" else "حفظ علامة القراءة",
                                    tint = if (isBookmarked) accentTextColor() else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                val categoryItems = remember(selectedCategory) {
                    AZKAR_ITEMS.filter { it.category == selectedCategory }
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(AzkarCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.labelAr, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(categoryItems, key = { it.id }) { item ->
                            val current = counts[item.id] ?: 0
                            val done = current >= item.targetCount
                            AlQimmaCard(
                                onClick = {
                                    if (!done) {
                                        val next = current + 1
                                        counts[item.id] = next
                                        qPrefs(context).edit().putInt("zikr_${safeKey}_${item.id}", next).apply()
                                    }
                                },
                                borderColor = if (done) StatusSuccessDark.copy(alpha = 0.6f) else AccentViolet.copy(alpha = 0.25f),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (done) StatusSuccessDark.copy(alpha = 0.16f)
                                                else AccentViolet.copy(alpha = 0.14f)
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (done) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "مكتمل", tint = StatusSuccessDark)
                                        } else {
                                            Text(
                                                text = "$current/${item.targetCount}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AccentViolet,
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            item.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            counts[item.id] = 0
                                            qPrefs(context).edit().putInt("zikr_${safeKey}_${item.id}", 0).apply()
                                        },
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة العد")
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (current.toFloat() / item.targetCount).coerceIn(0f, 1f) },
                                    color = if (done) StatusSuccessDark else AccentViolet,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(100.dp)),
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        AlQimmaCard(borderColor = QimmaPrimary.copy(alpha = 0.3f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = accentTextColor())
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("تخصيص تذكيرات الأذكار والورد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "اختر الفترات التي تفضّل ظهور تذكير هادئ لها أثناء استخدام المنصة.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    item {
                        ReminderToggleRow(
                            title = "تذكير أذكار الصباح",
                            subtitle = "بداية اليوم قبل أول محاضرة",
                            checked = morningReminder,
                            onCheckedChange = {
                                morningReminder = it
                                qPrefs(context).edit().putBoolean("rem_morning_$safeKey", it).apply()
                            },
                        )
                    }
                    item {
                        ReminderToggleRow(
                            title = "تذكير أذكار المساء والورد",
                            subtitle = "بعد انتهاء جلسات المذاكرة اليومية",
                            checked = eveningReminder,
                            onCheckedChange = {
                                eveningReminder = it
                                qPrefs(context).edit().putBoolean("rem_evening_$safeKey", it).apply()
                            },
                        )
                    }
                    item {
                        ReminderToggleRow(
                            title = "تذكير هادئ مع مؤقت التركيز",
                            subtitle = "اقتراح ذكر قصير أثناء فترة الراحة",
                            checked = studyReminder,
                            onCheckedChange = {
                                studyReminder = it
                                qPrefs(context).edit().putBoolean("rem_study_$safeKey", it).apply()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    AlQimmaCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = AccentViolet)
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
