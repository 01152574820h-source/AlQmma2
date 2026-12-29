package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.onGoogleSignInClicked
import com.example.core.openAddGoogleAccountSettings
import com.example.data.GuestProfile
import com.example.data.openTelegramSupport
import com.example.ui.components.AlQimmaAmbientBackground
import com.example.ui.components.AlQimmaBadge
import com.example.ui.components.AlQimmaDrawableImage
import com.example.ui.components.LocalAuthDialog
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import kotlinx.coroutines.delay

private data class OnboardingSlide(
    val badge: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val bannerRes: Int,
    val accent: Color,
)

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onEnterGuest: (GuestProfile) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showLocalAuthDialog by remember { mutableStateOf(false) }

    val slides = remember {
        listOf(
            OnboardingSlide(
                badge = "القمة • ALQIMMA",
                title = "مستقبلك يبدأ من هنا..",
                subtitle = "منصة الثانوية العامة والبكالوريا المصرية — شروحات مدمجة، مذكرات محمية، ومساعد ذكي مخصص لصفك.",
                icon = Icons.Rounded.VerifiedUser,
                bannerRes = R.drawable.img_alqimma_crown_hero_1798535361554,
                accent = QimmaGold,
            ),
            OnboardingSlide(
                badge = "مشاهدة ذكية داخل التطبيق",
                title = "فيديوهات وشورتس بدون ما تطلع بره",
                subtitle = "شاهد شروحاتك ومقاطع المراجعة السريعة داخل التطبيق مع تسجيل تلقائي لوقت المذاكرة ورفع ترتيبك في الدفعة.",
                icon = Icons.Rounded.PlayCircle,
                bannerRes = R.drawable.img_hero_alqimma_1798324064479,
                accent = QimmaElectric,
            ),
            OnboardingSlide(
                badge = "مكتبة PDF محمية",
                title = "معاينة وتنزيل المذكرات بضغطة",
                subtitle = "افتح ملخصاتك ومذكرات PDF داخل التطبيق بحماية كاملة ونزّل نسخة للقراءة في أي وقت بدون إنترنت.",
                icon = Icons.Rounded.PictureAsPdf,
                bannerRes = R.drawable.img_library_banner_1798324065537,
                accent = QimmaGold,
            ),
            OnboardingSlide(
                badge = "الثانوية • البكالوريا المصرية",
                title = "مجتمعات، مسابقات ونِبراس الذكي",
                subtitle = "محتوى مخصص لصفك ومسارك بدقة، قناة رسمية موثّقة، تحديات أسبوعية، ومساعد مذاكرة يرتب يومك.",
                icon = Icons.Rounded.AutoAwesome,
                bannerRes = R.drawable.img_nibras_ai_1798324065257,
                accent = AccentCyan,
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    // Gentle auto-advance across slides while user is reading
    LaunchedEffect(pagerState.currentPage) {
        delay(5200L)
        if (!pagerState.isScrollInProgress) {
            val next = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(next, animationSpec = tween(550))
        }
    }

    AlQimmaAmbientBackground(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        primaryGlow = QimmaPrimary,
        secondaryGlow = QimmaGold,
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Brand Header
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { -it / 5 },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.5.dp, QimmaGold.copy(alpha = 0.7f)),
                            shadowElevation = 6.dp,
                        ) {
                            AlQimmaDrawableImage(
                                resId = R.drawable.ic_alqimma_logo,
                                contentDescription = "شعار القمة",
                                modifier = Modifier.size(44.dp).padding(2.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "منصة القمّة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "رفيقك للتفوق في الثانوية المصرية",
                                style = MaterialTheme.typography.labelSmall,
                                color = QimmaGold,
                            )
                        }
                    }

                    AlQimmaBadge(
                        text = "نسخة 2026",
                        containerColor = QimmaPrimary.copy(alpha = 0.16f),
                        contentColor = QimmaElectric,
                        icon = Icons.Rounded.VerifiedUser,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Swipeable Hero Showcase Carousel
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                pageSpacing = 14.dp,
            ) { page ->
                val slide = slides[page]
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, slide.accent.copy(alpha = 0.42f)),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9.8f),
                        ) {
                            AlQimmaDrawableImage(
                                resId = slide.bannerRes,
                                contentDescription = slide.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                NavyDeep.copy(alpha = 0.42f),
                                                NavyDeep.copy(alpha = 0.94f),
                                            )
                                        )
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp),
                            ) {
                                AlQimmaBadge(
                                    text = slide.badge,
                                    containerColor = NavyDeep.copy(alpha = 0.78f),
                                    contentColor = slide.accent,
                                    icon = slide.icon,
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                            ) {
                                Text(
                                    text = slide.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                            }
                        }

                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Animated Carousel Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                slides.indices.forEach { idx ->
                    val selected = idx == pagerState.currentPage
                    val dotWidth by animateDpAsState(if (selected) 26.dp else 8.dp, label = "dot_w")
                    val dotColor by animateColorAsState(
                        if (selected) QimmaGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        label = "dot_c",
                    )
                    Box(
                        modifier = Modifier
                            .width(dotWidth)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Highlight Strip (compact 3 trust chips)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TrustMiniPill(
                    icon = Icons.Rounded.PlayCircle,
                    label = "مشغّل مدمج",
                    accent = QimmaElectric,
                    modifier = Modifier.weight(1f),
                )
                TrustMiniPill(
                    icon = Icons.Rounded.PictureAsPdf,
                    label = "PDF أوفلاين",
                    accent = QimmaGold,
                    modifier = Modifier.weight(1f),
                )
                TrustMiniPill(
                    icon = Icons.Rounded.Groups,
                    label = "تخصيص الصف",
                    accent = AccentCyan,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(22.dp))

            // Sleek Bottom Auth Action Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "ابدأ رحلتك نحو القمة الآن",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    if (errorMessage != null) {
                        var copiedErr by remember(errorMessage) { mutableStateOf(false) }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                )
                                TextButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("AlQimmaAuthError", errorMessage))
                                        copiedErr = true
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(
                                        text = if (copiedErr) "تم نسخ رسالة الخطأ ✓" else "نسخ رسالة الخطأ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                if (errorMessage.orEmpty().contains("NoCredential", ignoreCase = true) ||
                                    errorMessage.orEmpty().contains("no credential", ignoreCase = true)
                                ) {
                                    OutlinedButton(
                                        onClick = { openAddGoogleAccountSettings(context) },
                                        border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    ) {
                                        Text(
                                            text = "إضافة حساب Google في إعدادات الهاتف",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = QimmaGold,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Primary Google Sign-In
                    Surface(
                        onClick = {
                            if (!isLoading) {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    },
                                )
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, QimmaElectric.copy(alpha = 0.5f)),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(QimmaPrimary, QimmaPrimaryDeep)))
                            .testTag("google_sign_in_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "جاري تسجيل الدخول...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Login,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "الدخول السريع بحساب Google",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Secondary Persistent Email + Password
                    OutlinedButton(
                        onClick = { showLocalAuthDialog = true },
                        border = BorderStroke(1.2.dp, QimmaGold.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("guest_entry_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = null,
                            tint = QimmaGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "دخول أو حساب جديد بالبريد وكلمة السر",
                            style = MaterialTheme.typography.labelLarge,
                            color = QimmaGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = "بياناتك ونقاطك ومشاهداتك محفوظة بالكامل حتى بعد تسجيل الخروج • حساب Google للمزامنة ولوحة المالك.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            TextButton(
                onClick = {
                    openTelegramSupport(
                        context,
                        "السلام عليكم، أحتاج مساعدة في تسجيل الدخول أو الاشتراك في منصة القمة.",
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.HeadsetMic,
                    contentDescription = null,
                    tint = QimmaElectric,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "تواصل مع فريق دعم القمة عبر تليجرام",
                    style = MaterialTheme.typography.labelSmall,
                    color = QimmaElectric,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    if (showLocalAuthDialog) {
        LocalAuthDialog(
            onAuthenticated = { account ->
                showLocalAuthDialog = false
                onEnterGuest(account)
            },
            onDismiss = { showLocalAuthDialog = false },
        )
    }
}

@Composable
private fun TrustMiniPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}
