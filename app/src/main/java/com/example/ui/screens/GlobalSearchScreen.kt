package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Community
import com.example.data.Exam
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.MistakeEntry
import com.example.data.StudyShort
import com.example.data.engine.AcademicProfile
import com.example.data.engine.EducationalIdentityEngine
import com.example.data.engine.GlobalSearchEngine
import com.example.data.engine.SearchContentType
import com.example.data.engine.SearchFilters
import com.example.data.engine.SearchResultItem
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaSearchBar
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary

@Composable
fun GlobalSearchScreen(
    accountKey: String,
    profile: AcademicProfile,
    lessons: List<Lesson>,
    exams: List<Exam>,
    libraryItems: List<LibraryItem>,
    shorts: List<StudyShort>,
    communities: List<Community>,
    mistakes: List<MistakeEntry>,
    onBack: () -> Unit,
    onOpenLesson: (Lesson) -> Unit,
    onOpenExams: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenShorts: () -> Unit,
    onOpenCommunities: () -> Unit,
    onOpenMistakes: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var query by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf(SearchContentType.ALL) }
    var selectedSubject by rememberSaveable { mutableStateOf("") }
    var recentSearches by remember(accountKey) {
        mutableStateOf(GlobalSearchEngine.loadRecentSearches(context, accountKey))
    }

    val normalizedProfile = remember(profile) { EducationalIdentityEngine.normalizeProfile(profile) }
    val officialSubjects = remember(normalizedProfile) {
        EducationalIdentityEngine.officialSubjectsFor(normalizedProfile).map { it.name }
    }

    val suggestions = remember(query, normalizedProfile, lessons, exams, libraryItems) {
        GlobalSearchEngine.suggestions(query, normalizedProfile, lessons, exams, libraryItems, limit = 6)
    }

    val hiddenShortIds = remember(shorts) {
        com.example.data.CreatorShortsStore.getHiddenShortIds(context)
    }
    val visibleShorts = remember(shorts, hiddenShortIds) {
        shorts.filter { it.visibility == "PUBLISHED" && it.id !in hiddenShortIds }
    }

    val results = remember(query, selectedType, selectedSubject, normalizedProfile, lessons, exams, libraryItems, visibleShorts, communities, mistakes) {
        GlobalSearchEngine.search(
            query = query,
            rawProfile = normalizedProfile,
            filters = SearchFilters(type = selectedType, subject = selectedSubject),
            lessons = lessons,
            exams = exams,
            libraryItems = libraryItems,
            shorts = visibleShorts,
            communities = communities,
            mistakes = mistakes,
            limit = 50,
        )
    }

    val commitSearch: (String) -> Unit = { q ->
        val clean = q.trim()
        query = clean
        if (clean.length >= 2) {
            recentSearches = GlobalSearchEngine.recordSearch(context, accountKey, clean)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("global_search_back"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "البحث الذكي الموحد",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = normalizedProfile.identityBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Search input
        AlQimmaSearchBar(
            query = query,
            onQueryChange = { query = it },
            placeholder = "ابحث عن درس، مدرس، مادة، امتحان، أو مذكرة...",
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .testTag("global_search_input"),
        )

        Spacer(Modifier.height(8.dp))

        // Scope isolation assurance pill
        Surface(
            color = AccentEmerald.copy(alpha = 0.12f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = AccentEmerald,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "النتائج مفلترة تلقائياً لمنهجك فقط — لا يظهر محتوى خارج نظامك أو صفك أو مسارك.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Content type chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SearchContentType.entries) { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type.labelAr, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("search_type_${type.name}"),
                )
            }
        }

        // Subject filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = selectedSubject.isBlank(),
                    onClick = { selectedSubject = "" },
                    label = { Text("كل المواد") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            items(officialSubjects) { subj ->
                FilterChip(
                    selected = selectedSubject == subj,
                    onClick = { selectedSubject = if (selectedSubject == subj) "" else subj },
                    label = { Text(subj, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Live autocomplete suggestions when typing
            if (query.isNotBlank() && suggestions.isNotEmpty()) {
                item {
                    Text(
                        text = "اقتراحات سريعة",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(suggestions) { sug ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { commitSearch(sug) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = QimmaPrimary)
                                    Text(sug, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // Recent search history when query is blank
            if (query.isBlank() && recentSearches.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = QimmaGold)
                            Text("عمليات البحث الأخيرة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = {
                                GlobalSearchEngine.clearRecentSearches(context, accountKey)
                                recentSearches = emptyList()
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("مسح")
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentSearches) { item ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { commitSearch(item) },
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(item, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Results count
            item {
                Text(
                    text = if (query.isBlank()) "المحتوى المتاح في مسارك (${results.size})" else "نتائج البحث (${results.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            if (results.isEmpty()) {
                item {
                    AlQimmaEmptyState(
                        icon = Icons.Rounded.Search,
                        title = "لا توجد نتائج مطابقة داخل منهجك",
                        message = "جرّب كتابة كلمة أبسط أو تغيير نوع المحتوى أو المادة.",
                    )
                }
            } else {
                items(results, key = { it.id }) { item ->
                    SearchResultCard(
                        item = item,
                        onClick = {
                            if (query.trim().length >= 2) {
                                recentSearches = GlobalSearchEngine.recordSearch(context, accountKey, query.trim())
                            }
                            when (item.type) {
                                SearchContentType.LESSON -> {
                                    val found = lessons.firstOrNull { it.id == item.targetId }
                                    if (found != null) onOpenLesson(found)
                                }
                                SearchContentType.EXAM -> onOpenExams()
                                SearchContentType.LIBRARY -> onOpenLibrary()
                                SearchContentType.SHORT -> onOpenShorts()
                                SearchContentType.COMMUNITY -> onOpenCommunities()
                                SearchContentType.QUESTION -> onOpenMistakes()
                                SearchContentType.SUBJECT -> selectedSubject = item.targetId
                                SearchContentType.TEACHER -> commitSearch(item.targetId)
                                SearchContentType.ALL -> Unit
                            }
                        },
                    )
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SearchResultCard(
    item: SearchResultItem,
    onClick: () -> Unit,
) {
    val (icon: ImageVector, tint: Color) = when (item.type) {
        SearchContentType.LESSON -> Icons.Rounded.PlayCircle to QimmaPrimary
        SearchContentType.EXAM -> Icons.Rounded.Quiz to QimmaGold
        SearchContentType.LIBRARY -> Icons.Rounded.PictureAsPdf to AccentCyan
        SearchContentType.SHORT -> Icons.Rounded.VideoLibrary to AccentViolet
        SearchContentType.TEACHER -> Icons.Rounded.Person to AccentEmerald
        SearchContentType.SUBJECT -> Icons.AutoMirrored.Rounded.MenuBook to QimmaPrimary
        SearchContentType.COMMUNITY -> Icons.Rounded.Groups to AccentCyan
        SearchContentType.QUESTION -> Icons.Rounded.AutoAwesome to QimmaGold
        SearchContentType.ALL -> Icons.Rounded.Search to QimmaPrimary
    }

    AlQimmaCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("search_result_${item.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = tint.copy(alpha = 0.14f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = item.type.labelAr, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AlQimmaBadge(
                text = item.type.labelAr,
                containerColor = tint.copy(alpha = 0.16f),
                contentColor = tint,
            )
        }
    }
}
