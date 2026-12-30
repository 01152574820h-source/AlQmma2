package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.Community
import com.example.data.CommunityLinkGuard
import com.example.data.CommunityMessage
import com.example.data.CommunityType
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.WatchAndDownloadStore
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaErrorState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaLoadingBox
import com.example.ui.components.AlQimmaSearchBar
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CommunitiesScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    communitiesState: UiState<List<Community>>,
    activeCommunity: Community?,
    messagesState: UiState<List<CommunityMessage>>,
    onOpenCommunity: (Community?) -> Unit,
    onJoinCommunity: (String) -> Unit,
    onSendMessage: (Community, String, CommunityMessage?) -> Unit,
    onDeleteMessage: (Community, CommunityMessage) -> Unit = { _, _ -> },
    onToggleAllowLinks: (Community, Boolean) -> Unit = { _, _ -> },
    onUpdatePinnedNotice: (Community, String) -> Unit = { _, _ -> },
    onOpenRedeemCode: () -> Unit,
    isGuestMode: Boolean = false,
    onRequireSignIn: (() -> Unit)? = null,
    onOpenCompetitions: (() -> Unit)? = null,
) {
    if (activeCommunity != null) {
        val syncedCommunity = (communitiesState as? UiState.Success)?.data
            ?.firstOrNull { it.id == activeCommunity.id }
            ?: activeCommunity
        CommunityChatScreen(
            community = syncedCommunity,
            currentUid = profile?.userId.orEmpty(),
            isAdmin = isAdmin,
            isGuestMode = isGuestMode,
            onRequireSignIn = onRequireSignIn,
            messagesState = messagesState,
            onBack = { onOpenCommunity(null) },
            onJoin = { onJoinCommunity(syncedCommunity.id) },
            onSendMessage = { text, replyTo -> onSendMessage(syncedCommunity, text, replyTo) },
            onDeleteMessage = { msg -> onDeleteMessage(syncedCommunity, msg) },
            onToggleAllowLinks = { allow -> onToggleAllowLinks(syncedCommunity, allow) },
            onUpdatePinnedNotice = { notice -> onUpdatePinnedNotice(syncedCommunity, notice) },
        )
        return
    }

    val context = LocalContext.current
    val currentUid = profile?.userId.orEmpty()
    val joinedIds = remember(currentUid, activeCommunity) {
        WatchAndDownloadStore.getJoinedCommunityIds(context, currentUid.ifBlank { "default" })
    }

    var tab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val hasPro = profile?.hasProAccess == true
    val q = searchQuery.trim()

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
            listOf("الكل", "المجموعات", "القنوات").forEachIndexed { idx, label ->
                Tab(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    text = { Text(label, fontWeight = if (tab == idx) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            AlQimmaSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "ابحث عن مجموعة أو قناة مادة...",
            )
        }

        if (onOpenCompetitions != null) {
            Surface(
                onClick = onOpenCompetitions,
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(NavyDeep, QimmaPrimaryDeep, AccentViolet.copy(alpha = 0.85f))
                        )
                    )
                    .testTag("communities_competitions_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("المسابقات والتحديات الحية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("نافس أبطال دفعتك وارفع ترتيبك في القمة", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f))
                    }
                    AlQimmaBadge(
                        text = "شارك",
                        containerColor = QimmaElectric.copy(alpha = 0.22f),
                        contentColor = QimmaElectric,
                    )
                }
            }
        }

        when (communitiesState) {
            is UiState.Loading -> AlQimmaLoadingBox("جاري تحميل المجموعات والقنوات...")
            is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(communitiesState.message) }
            is UiState.Success -> {
                val filtered = communitiesState.data.filter {
                    val tabOk = when (tab) {
                        1 -> it.typeEnum == CommunityType.GROUP
                        2 -> it.typeEnum == CommunityType.CHANNEL
                        else -> true
                    }
                    val queryOk = q.isEmpty() || it.name.contains(q, true) || it.subject.contains(q, true) || it.description.contains(q, true)
                    tabOk && queryOk
                }.sortedBy {
                    when {
                        it.id == "ch_alqimma_official" -> 0
                        it.typeEnum == CommunityType.CHANNEL -> 1
                        else -> 2
                    }
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        AlQimmaEmptyState(
                            title = "لا توجد مجموعات أو قنوات مطابقة",
                            message = "جرّب تغيير البحث أو انتظر إضافة مجموعات وقنوات جديدة من الإدارة.",
                            icon = Icons.Rounded.Groups,
                        )
                    }
                } else {
                    val channels = filtered.filter { it.typeEnum == CommunityType.CHANNEL }
                    val groups = filtered.filter { it.typeEnum == CommunityType.GROUP }

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (channels.isNotEmpty() && tab != 1) {
                            item {
                                Text(
                                    text = "القنوات الرسمية (${channels.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentTextColor(),
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            items(channels, key = { it.id }) { comm ->
                                CommunityListCard(
                                    comm = comm,
                                    hasPro = hasPro,
                                    isAdmin = isAdmin,
                                    isJoined = isAdmin || comm.id in joinedIds,
                                    onClick = {
                                        if (comm.accessLevel == AccessLevel.PRO.name && !hasPro) onOpenRedeemCode()
                                        else onOpenCommunity(comm)
                                    },
                                )
                            }
                        }
                        if (groups.isNotEmpty() && tab != 2) {
                            item {
                                Text(
                                    text = "مجموعات المذاكرة (${groups.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            items(groups, key = { it.id }) { comm ->
                                CommunityListCard(
                                    comm = comm,
                                    hasPro = hasPro,
                                    isAdmin = isAdmin,
                                    isJoined = isAdmin || comm.id in joinedIds,
                                    onClick = {
                                        if (comm.accessLevel == AccessLevel.PRO.name && !hasPro) onOpenRedeemCode()
                                        else onOpenCommunity(comm)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityListCard(
    comm: Community,
    hasPro: Boolean,
    isAdmin: Boolean,
    isJoined: Boolean,
    onClick: () -> Unit,
) {
    val isChannel = comm.typeEnum == CommunityType.CHANNEL
    val isOfficial = comm.id == "ch_alqimma_official" || isChannel
    val accent = when {
        comm.id == "ch_alqimma_official" -> QimmaPrimary
        isChannel -> QimmaElectric
        else -> AccentCyan
    }
    val locked = comm.accessLevel == AccessLevel.PRO.name && !hasPro

    AlQimmaCard(
        borderColor = when {
            comm.id == "ch_alqimma_official" -> QimmaPrimary.copy(alpha = 0.55f)
            isChannel -> accent.copy(alpha = 0.30f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Telegram-style circular avatar with clean gradient
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            comm.id == "ch_alqimma_official" -> Brush.linearGradient(listOf(NavyDeep, QimmaPrimary))
                            isChannel -> Brush.linearGradient(listOf(QimmaPrimaryDeep, QimmaElectric.copy(alpha = 0.85f)))
                            else -> Brush.linearGradient(listOf(accent.copy(alpha = 0.25f), AccentViolet.copy(alpha = 0.2f)))
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (locked) Icons.Rounded.Lock
                    else if (isChannel) Icons.Rounded.Campaign
                    else Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = if (isChannel) Color.White else accent,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            comm.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isOfficial) TelegramVerifiedCircle(size = 17.dp)
                    }
                    if (!isChannel && !comm.allowLinks) {
                        Icon(
                            imageVector = Icons.Rounded.LinkOff,
                            contentDescription = "الروابط موقوفة إلا بإذن المالك",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    comm.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AlQimmaBadge(
                        text = if (comm.id == "ch_alqimma_official") "قناة رسمية" else comm.typeEnum.labelAr,
                        containerColor = accent.copy(0.14f),
                        contentColor = accent,
                    )
                    AlQimmaBadge(text = "${comm.memberCount} عضو")
                    if (comm.accessLevel == AccessLevel.PRO.name) {
                        AlQimmaBadge(
                            text = "VIP",
                            containerColor = QimmaGold.copy(0.18f),
                            contentColor = QimmaGold,
                        )
                    }
                    if (isJoined) {
                        AlQimmaBadge(
                            text = if (isAdmin) "إدارة" else "منضم",
                            containerColor = AccentEmerald.copy(0.14f),
                            contentColor = AccentEmerald,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TelegramVerifiedCircle(size: androidx.compose.ui.unit.Dp = 18.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(QimmaGold),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = "توثيق رسمي",
            tint = NavyDeep,
            modifier = Modifier.size(size * 0.72f),
        )
    }
}

private sealed class ChatListEntry {
    data class DateHeader(val label: String) : ChatListEntry()
    data class MessageItem(val message: CommunityMessage) : ChatListEntry()
}

@Composable
private fun CommunityChatScreen(
    community: Community,
    currentUid: String,
    isAdmin: Boolean,
    isGuestMode: Boolean = false,
    onRequireSignIn: (() -> Unit)? = null,
    messagesState: UiState<List<CommunityMessage>>,
    onBack: () -> Unit,
    onJoin: () -> Unit,
    onSendMessage: (String, CommunityMessage?) -> Unit,
    onDeleteMessage: (CommunityMessage) -> Unit,
    onToggleAllowLinks: (Boolean) -> Unit,
    onUpdatePinnedNotice: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val accountKey = currentUid.ifBlank { "default" }
    var text by remember(community.id) { mutableStateOf("") }
    var replyingTo by remember(community.id) { mutableStateOf<CommunityMessage?>(null) }
    var moderationWarning by remember(community.id) { mutableStateOf<String?>(null) }
    var showSearch by remember(community.id) { mutableStateOf(false) }
    var msgQuery by remember(community.id) { mutableStateOf("") }
    var showOwnerMenu by remember(community.id) { mutableStateOf(false) }
    var showPinDialog by remember(community.id) { mutableStateOf(false) }
    var pinDraft by remember(community.id, community.pinnedNotice) { mutableStateOf(community.pinnedNotice) }
    var joined by remember(community.id, accountKey, isAdmin) {
        mutableStateOf(isAdmin || WatchAndDownloadStore.isCommunityJoined(context, community.id, accountKey))
    }
    val isChannel = community.typeEnum == CommunityType.CHANNEL
    val canPost = !isGuestMode && (isAdmin || !isChannel)

    val chatBackdrop = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.surfaceContainerLowest,
            QimmaPrimary.copy(alpha = 0.045f),
            MaterialTheme.colorScheme.surfaceContainerLow,
        )
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Telegram-style sleek top bar
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isChannel) listOf(NavyDeep, QimmaPrimary)
                                    else listOf(QimmaPrimaryDeep, AccentCyan)
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isChannel) Icons.Rounded.Campaign else Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                community.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (isChannel || community.id == "ch_alqimma_official") {
                                TelegramVerifiedCircle(size = 16.dp)
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                "${community.memberCount} عضو",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (!isChannel) {
                                Text(
                                    text = if (community.allowLinks) "• الروابط مسموحة" else "• بدون روابط",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (community.allowLinks) AccentEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (community.allowLinks) FontWeight.Bold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) msgQuery = ""
                        },
                        modifier = Modifier.testTag("community_search_toggle"),
                    ) {
                        Icon(
                            if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "بحث في الرسائل",
                        )
                    }
                    if (isAdmin) {
                        Box {
                            IconButton(
                                onClick = { showOwnerMenu = true },
                                modifier = Modifier.testTag("community_owner_menu_button"),
                            ) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "إعدادات المالك")
                            }
                            DropdownMenu(expanded = showOwnerMenu, onDismissRequest = { showOwnerMenu = false }) {
                                if (!isChannel) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                if (community.allowLinks) Icons.Rounded.LinkOff else Icons.Rounded.Link,
                                                contentDescription = null,
                                            )
                                        },
                                        text = {
                                            Text(
                                                if (community.allowLinks) "منع الطلاب من إرسال الروابط"
                                                else "السماح للطلاب بإرسال الروابط"
                                            )
                                        },
                                        onClick = {
                                            showOwnerMenu = false
                                            onToggleAllowLinks(!community.allowLinks)
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
                                    text = { Text("تعديل الرسالة المثبتة") },
                                    onClick = {
                                        showOwnerMenu = false
                                        pinDraft = community.pinnedNotice
                                        showPinDialog = true
                                    },
                                )
                            }
                        }
                    } else if (!joined) {
                        AlQimmaGradientButton(
                            text = "انضمام",
                            onClick = {
                                joined = true
                                WatchAndDownloadStore.markCommunityJoined(context, community.id, accountKey)
                                onJoin()
                            },
                            modifier = Modifier.testTag("community_join_button"),
                        )
                    }
                }
                if (showSearch) {
                    Box(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp)) {
                        AlQimmaSearchBar(
                            query = msgQuery,
                            onQueryChange = { msgQuery = it },
                            placeholder = "ابحث داخل الرسائل والمنشورات...",
                        )
                    }
                }
            }
        }

        // Telegram-style Pinned Message bar
        if (community.pinnedNotice.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isAdmin) {
                        pinDraft = community.pinnedNotice
                        showPinDialog = true
                    },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(30.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(QimmaPrimary),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null, tint = QimmaPrimary, modifier = Modifier.size(13.dp))
                            Text(
                                text = "رسالة مثبّتة",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentTextColor(),
                            )
                        }
                        Text(
                            text = community.pinnedNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Messages area with Telegram-style subtle backdrop
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(chatBackdrop),
        ) {
            when (messagesState) {
                is UiState.Loading -> AlQimmaLoadingBox("جاري تحميل الرسائل...")
                is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(messagesState.message) }
                is UiState.Success -> {
                    val q = msgQuery.trim()
                    val visibleMessages = remember(messagesState.data, q) {
                        if (q.isEmpty()) messagesState.data
                        else messagesState.data.filter {
                            it.body.contains(q, ignoreCase = true) || it.authorName.contains(q, ignoreCase = true)
                        }
                    }
                    val entries = remember(visibleMessages) { buildChatEntries(visibleMessages) }
                    if (visibleMessages.isEmpty()) {
                        Box(Modifier.padding(16.dp)) {
                            AlQimmaEmptyState(
                                title = if (q.isNotEmpty()) "لا توجد رسائل مطابقة للبحث"
                                else if (isChannel) "لا توجد منشورات بعد"
                                else "ابدأ أول نقاش في المجموعة",
                                message = if (q.isNotEmpty()) "جرّب كلمة بحث أخرى."
                                else if (isChannel) "ستظهر هنا إعلانات ومنشورات إدارة المنصة."
                                else "اسأل زملاءك أو اضغط على أي رسالة للرد عليها.",
                                icon = if (isChannel) Icons.Rounded.Campaign else Icons.Rounded.Groups,
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                items = entries,
                                key = { entry ->
                                    when (entry) {
                                        is ChatListEntry.DateHeader -> "date_${entry.label}"
                                        is ChatListEntry.MessageItem -> entry.message.id
                                    }
                                },
                            ) { entry ->
                                when (entry) {
                                    is ChatListEntry.DateHeader -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(100.dp),
                                                color = NavyDeep.copy(alpha = 0.58f),
                                            ) {
                                                Text(
                                                    text = entry.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                    }

                                    is ChatListEntry.MessageItem -> {
                                        val msg = entry.message
                                        val isMine = msg.authorUid == currentUid && currentUid.isNotBlank()
                                        val isAdminMsg = msg.authorRole == UserRole.ADMIN.name
                                        val canDelete = isAdmin || isMine
                                        TelegramMessageBubble(
                                            msg = msg,
                                            isChannel = isChannel,
                                            isMine = isMine,
                                            isAdminMsg = isAdminMsg,
                                            canReply = canPost && !isChannel,
                                            canDelete = canDelete,
                                            onReply = {
                                                replyingTo = msg
                                                moderationWarning = null
                                            },
                                            onCopy = {
                                                copyToClipboard(context, msg.body)
                                                moderationWarning = "تم نسخ نص الرسالة ✓"
                                            },
                                            onDelete = { onDeleteMessage(msg) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Composer + Reply quote bar + Anti-link warning banner
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AnimatedVisibility(visible = moderationWarning != null, enter = fadeIn(), exit = fadeOut()) {
                    val isCopyToast = moderationWarning?.contains("تم نسخ") == true
                    Surface(
                        color = if (isCopyToast) AccentEmerald.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isCopyToast) Icons.Rounded.CheckCircle else Icons.Rounded.LinkOff,
                                contentDescription = null,
                                tint = if (isCopyToast) AccentEmerald else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = moderationWarning.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCopyToast) AccentEmerald else MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { moderationWarning = null },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "إغلاق التنبيه", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Floating Reply Preview Bar (Telegram style)
                AnimatedVisibility(visible = replyingTo != null, enter = fadeIn(), exit = fadeOut()) {
                    replyingTo?.let { target ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(QimmaPrimary.copy(alpha = 0.08f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Reply,
                                contentDescription = null,
                                tint = QimmaPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(QimmaPrimary),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "رد على ${target.authorName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentTextColor(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = target.body,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = { replyingTo = null },
                                modifier = Modifier.testTag("cancel_reply_button"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "إلغاء الرد", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                if (canPost) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = text,
                            onValueChange = {
                                text = it
                                if (moderationWarning != null) moderationWarning = null
                            },
                            placeholder = {
                                Text(
                                    when {
                                        isChannel -> "اكتب منشوراً للقناة الرسمية..."
                                        !isAdmin && !community.allowLinks -> "اكتب رسالة (الروابط بإذن المالك)..."
                                        else -> "اكتب رسالة للمجموعة..."
                                    }
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("community_message_input"),
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 4,
                        )
                        IconButton(
                            onClick = {
                                val trimmed = text.trim()
                                if (trimmed.isEmpty()) return@IconButton
                                if (!isAdmin && !community.allowLinks && CommunityLinkGuard.containsExternalLink(trimmed)) {
                                    moderationWarning = "إرسال الروابط موقوف في هذه المجموعة إلا بإذن المالك."
                                    return@IconButton
                                }
                                onSendMessage(trimmed, replyingTo)
                                text = ""
                                replyingTo = null
                                moderationWarning = null
                            },
                            enabled = text.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (text.isNotBlank()) QimmaPrimary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .testTag("community_send_button"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "إرسال",
                                tint = if (text.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else if (isChannel) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TelegramVerifiedCircle(size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "قناة بث رسمية موثّقة — النشر للمالك فقط",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "للمشاركة في النقاش سجّل الدخول بـ Google",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        if (onRequireSignIn != null) {
                            TextButton(
                                onClick = onRequireSignIn,
                                colors = ButtonDefaults.textButtonColors(contentColor = QimmaPrimary),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("تسجيل الدخول", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog && isAdmin) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("تعديل الرسالة المثبتة", fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = pinDraft,
                    onValueChange = { pinDraft = it },
                    label = { Text("نص التنبيه المثبّت") },
                    placeholder = { Text("اتركه فارغاً لإزالة التثبيت") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                AlQimmaGradientButton(
                    text = "حفظ",
                    onClick = {
                        onUpdatePinnedNotice(pinDraft.trim())
                        showPinDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("إلغاء") }
            },
        )
    }
}

@Composable
private fun TelegramMessageBubble(
    msg: CommunityMessage,
    isChannel: Boolean,
    isMine: Boolean,
    isAdminMsg: Boolean,
    canReply: Boolean,
    canDelete: Boolean,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val timeLabel = remember(msg.createdAt) { formatCommunityTime(msg.createdAt?.toDate()?.time) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = when {
            isChannel -> Arrangement.Center
            isMine -> Arrangement.End
            else -> Arrangement.Start
        },
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!isChannel && !isMine) {
            val avatarColor = if (isAdminMsg) NavyDeep else AccentCyan
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(avatarColor.copy(alpha = if (isAdminMsg) 0.94f else 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = msg.authorName.firstOrNull()?.toString() ?: "ط",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isAdminMsg) QimmaGold else avatarColor,
                )
            }
            Spacer(Modifier.width(8.dp))
        }

        Box(modifier = Modifier.widthIn(max = if (isChannel) 620.dp else 300.dp)) {
            Surface(
                onClick = { menuExpanded = true },
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isMine && !isChannel) 18.dp else 5.dp,
                    bottomEnd = if (isMine && !isChannel) 5.dp else 18.dp,
                ),
                color = when {
                    isChannel -> MaterialTheme.colorScheme.surface
                    isAdminMsg -> QimmaPrimaryDeep.copy(alpha = 0.09f)
                    isMine -> QimmaPrimary
                    else -> MaterialTheme.colorScheme.surface
                },
                border = when {
                    isChannel -> BorderStroke(1.dp, QimmaPrimary.copy(alpha = 0.24f))
                    isAdminMsg -> BorderStroke(1.dp, QimmaPrimary.copy(alpha = 0.45f))
                    !isMine -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    else -> null
                },
                shadowElevation = if (isChannel || !isMine) 1.dp else 0.dp,
                modifier = if (isChannel) Modifier.fillMaxWidth() else Modifier,
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                    // Author header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (!isMine || isChannel || isAdminMsg) {
                                Text(
                                    text = msg.authorName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMine && !isAdminMsg) Color.White.copy(0.92f) else accentTextColor(),
                                )
                            }
                            if (isAdminMsg) {
                                TelegramVerifiedCircle(size = 15.dp)
                                if (isChannel) {
                                    AlQimmaBadge(
                                        text = "إدارة القمة",
                                        containerColor = QimmaPrimary.copy(alpha = 0.14f),
                                        contentColor = QimmaPrimary,
                                    )
                                }
                            }
                        }
                        if (canReply) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Reply,
                                contentDescription = "رد على الرسالة",
                                tint = if (isMine && !isAdminMsg) Color.White.copy(0.72f)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable(onClick = onReply),
                            )
                        }
                    }

                    // Telegram-style Reply Quote block inside message
                    if (msg.replyToBody.isNotBlank()) {
                        Spacer(Modifier.height(5.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isMine && !isAdminMsg) Color.White.copy(alpha = 0.16f)
                            else QimmaPrimary.copy(alpha = 0.09f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight()
                                        .heightIn(min = 24.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(if (isMine && !isAdminMsg) QimmaElectric else QimmaPrimary),
                                )
                                Column {
                                    Text(
                                        text = msg.replyToAuthorName.ifBlank { "عضو" },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isMine && !isAdminMsg) QimmaElectric else accentTextColor(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = msg.replyToBody,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine && !isAdminMsg) Color.White.copy(0.84f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = msg.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isMine && !isAdminMsg) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                    if (timeLabel.isNotEmpty() || isMine) {
                        Spacer(Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (timeLabel.isNotEmpty()) {
                                Text(
                                    text = timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMine && !isAdminMsg) Color.White.copy(0.75f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isMine && !isChannel) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "تم الإرسال",
                                    tint = if (isAdminMsg) accentTextColor() else QimmaElectric,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }
            }

            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                if (canReply) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null) },
                        text = { Text("رد على الرسالة") },
                        onClick = {
                            menuExpanded = false
                            onReply()
                        },
                    )
                }
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                    text = { Text("نسخ النص") },
                    onClick = {
                        menuExpanded = false
                        onCopy()
                    },
                )
                if (canDelete) {
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        },
                        text = { Text("حذف الرسالة", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

private fun buildChatEntries(messages: List<CommunityMessage>): List<ChatListEntry> {
    if (messages.isEmpty()) return emptyList()
    val result = mutableListOf<ChatListEntry>()
    var lastDayLabel: String? = null
    for (msg in messages) {
        val label = formatCommunityDay(msg.createdAt?.toDate()?.time)
        if (label.isNotEmpty() && label != lastDayLabel) {
            result.add(ChatListEntry.DateHeader(label))
            lastDayLabel = label
        }
        result.add(ChatListEntry.MessageItem(msg))
    }
    return result
}

private fun formatCommunityDay(millis: Long?): String {
    if (millis == null || millis <= 0L) return ""
    return runCatching {
        val cal = Calendar.getInstance()
        val todayYear = cal.get(Calendar.YEAR)
        val todayDay = cal.get(Calendar.DAY_OF_YEAR)
        cal.timeInMillis = millis
        val msgYear = cal.get(Calendar.YEAR)
        val msgDay = cal.get(Calendar.DAY_OF_YEAR)
        when {
            todayYear == msgYear && todayDay == msgDay -> "اليوم"
            todayYear == msgYear && todayDay - msgDay == 1 -> "أمس"
            else -> SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ar-EG")).format(Date(millis))
        }
    }.getOrDefault("")
}

private fun formatCommunityTime(millis: Long?): String {
    if (millis == null || millis <= 0L) return ""
    return runCatching {
        SimpleDateFormat("hh:mm a", Locale.forLanguageTag("ar-EG")).format(Date(millis))
    }.getOrDefault("")
}

private fun copyToClipboard(context: Context, value: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("القمة", value))
}
