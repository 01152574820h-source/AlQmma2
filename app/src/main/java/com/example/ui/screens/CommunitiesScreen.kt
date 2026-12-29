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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.AccessLevel
import com.example.data.Community
import com.example.data.CommunityMessage
import com.example.data.CommunityType
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaCard
import com.example.ui.components.AlQimmaEmptyState
import com.example.ui.components.AlQimmaErrorState
import com.example.ui.components.AlQimmaGradientButton
import com.example.ui.components.AlQimmaLoadingBox
import com.example.ui.components.AlQimmaSearchBar
import com.example.ui.components.accentTextColor
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary

@Composable
fun CommunitiesScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    communitiesState: UiState<List<Community>>,
    activeCommunity: Community?,
    messagesState: UiState<List<CommunityMessage>>,
    onOpenCommunity: (Community?) -> Unit,
    onJoinCommunity: (String) -> Unit,
    onSendMessage: (Community, String) -> Unit,
    onOpenRedeemCode: () -> Unit,
    isGuestMode: Boolean = false,
    onRequireSignIn: (() -> Unit)? = null,
    onOpenCompetitions: (() -> Unit)? = null,
) {
    if (activeCommunity != null) {
        CommunityChatScreen(
            community = activeCommunity,
            currentUid = profile?.userId.orEmpty(),
            isAdmin = isAdmin,
            isGuestMode = isGuestMode,
            onRequireSignIn = onRequireSignIn,
            messagesState = messagesState,
            onBack = { onOpenCommunity(null) },
            onJoin = { onJoinCommunity(activeCommunity.id) },
            onSendMessage = { text -> onSendMessage(activeCommunity, text) },
        )
        return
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
                shape = RoundedCornerShape(16.dp),
                color = QimmaGold.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("communities_competitions_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(QimmaGold.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("المسابقات والتحديات الحية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = QimmaGold)
                        Text("نافس أبطال دفعتك وارفع ترتيبك في القمة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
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
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filtered, key = { it.id }) { comm ->
                            val isChannel = comm.typeEnum == CommunityType.CHANNEL
                            val isOfficial = comm.id == "ch_alqimma_official" || isChannel
                            val accent = if (isOfficial) QimmaGold else AccentCyan
                            val locked = comm.accessLevel == AccessLevel.PRO.name && !hasPro
                            AlQimmaCard(
                                borderColor = accent.copy(alpha = if (comm.id == "ch_alqimma_official") 0.65f else 0.35f),
                                onClick = {
                                    if (locked) onOpenRedeemCode() else onOpenCommunity(comm)
                                },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (locked) Icons.Rounded.Lock
                                            else if (isChannel) Icons.Rounded.Campaign
                                            else Icons.Rounded.Groups,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(25.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            AlQimmaBadge(
                                                text = if (comm.id == "ch_alqimma_official") "قناة رسمية" else comm.typeEnum.labelAr,
                                                containerColor = accent.copy(0.18f),
                                                contentColor = accent,
                                            )
                                            AlQimmaBadge(text = comm.subject)
                                            if (comm.accessLevel == AccessLevel.PRO.name) {
                                                AlQimmaBadge(
                                                    text = "VIP",
                                                    containerColor = QimmaGold.copy(0.2f),
                                                    contentColor = QimmaGold,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                comm.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (isOfficial) {
                                                TelegramVerifiedCircle(size = 18.dp)
                                            }
                                        }
                                        Text(
                                            comm.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "${comm.memberCount} عضو • ${comm.gradeScopeEnum.labelAr}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accentTextColor(),
                                        )
                                    }
                                }
                            }
                        }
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
    onSendMessage: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    var text by remember { mutableStateOf("") }
    var joined by remember { mutableStateOf(false) }
    val isChannel = community.typeEnum == CommunityType.CHANNEL
    val canPost = !isGuestMode && (isAdmin || !isChannel)

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            community.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isChannel || community.id == "ch_alqimma_official") {
                            TelegramVerifiedCircle(size = 17.dp)
                        }
                    }
                    Text(
                        "${community.typeEnum.labelAr} • ${community.memberCount} عضو",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!joined) {
                    AlQimmaGradientButton(
                        text = "انضمام",
                        onClick = {
                            joined = true
                            onJoin()
                        },
                    )
                }
            }
        }

        if (community.pinnedNotice.isNotBlank()) {
            Surface(
                color = QimmaGold.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(16.dp))
                    Text(
                        community.pinnedNotice,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (messagesState) {
                is UiState.Loading -> AlQimmaLoadingBox("جاري تحميل الرسائل...")
                is UiState.Error -> Box(Modifier.padding(16.dp)) { AlQimmaErrorState(messagesState.message) }
                is UiState.Success -> {
                    if (messagesState.data.isEmpty()) {
                        Box(Modifier.padding(16.dp)) {
                            AlQimmaEmptyState(
                                title = if (isChannel) "لا توجد منشورات بعد" else "ابدأ أول نقاش في المجموعة",
                                message = if (isChannel) "ستظهر هنا إعلانات ومنشورات إدارة المنصة." else "اسأل زملاءك أو شارك ملخصاً مفيداً.",
                                icon = if (isChannel) Icons.Rounded.Campaign else Icons.Rounded.Groups,
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(messagesState.data, key = { it.id }) { msg ->
                                val isMine = msg.authorUid == currentUid
                                val isAdminMsg = msg.authorRole == UserRole.ADMIN.name
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isChannel) Arrangement.Center
                                    else if (isMine) Arrangement.End
                                    else Arrangement.Start,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    if (!isChannel && !isMine) {
                                        val avatarAccent = if (isAdminMsg) QimmaGold else AccentCyan
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(avatarAccent.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = msg.authorName.firstOrNull()?.toString() ?: "ط",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = avatarAccent,
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isMine && !isChannel) 16.dp else 4.dp,
                                            bottomEnd = if (isMine && !isChannel) 4.dp else 16.dp,
                                        ),
                                        color = when {
                                            isAdminMsg -> QimmaGold.copy(0.14f)
                                            isMine -> QimmaPrimary
                                            else -> MaterialTheme.colorScheme.surfaceContainer
                                        },
                                        border = if (isAdminMsg) BorderStroke(1.dp, QimmaGold.copy(0.45f))
                                        else if (!isMine) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        else null,
                                        modifier = Modifier.fillMaxWidth(if (isChannel) 1f else 0.80f),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = msg.authorName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when {
                                                        isAdminMsg -> QimmaGold
                                                        isMine -> Color.White.copy(0.92f)
                                                        else -> accentTextColor()
                                                    },
                                                )
                                                if (isAdminMsg) {
                                                    TelegramVerifiedCircle(size = 15.dp)
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = msg.body,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isMine && !isAdminMsg) Color.White else MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
            if (canPost) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = {
                            Text(if (isChannel) "اكتب منشوراً للقناة..." else "اكتب رسالة للمجموعة...")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("community_message_input"),
                        shape = RoundedCornerShape(16.dp),
                        maxLines = 3,
                    )
                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSendMessage(text)
                                text = ""
                            }
                        },
                        enabled = text.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (text.isNotBlank()) QimmaPrimary else MaterialTheme.colorScheme.surfaceContainerHigh),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "إرسال",
                            tint = if (text.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else if (isChannel) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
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
                    Text(
                        "هنا تصلك أحدث المراجعات، الجداول، وتحديثات القمة VIP مباشرة.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            colors = ButtonDefaults.textButtonColors(contentColor = QimmaGold),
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
