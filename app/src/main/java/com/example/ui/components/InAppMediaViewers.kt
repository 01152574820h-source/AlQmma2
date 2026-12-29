package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.LocalSocialStore
import com.example.data.MediaUrlHelper
import com.example.data.OfflineMediaManager
import com.example.data.ReelSourceType
import com.example.data.WatchAndDownloadStore
import com.example.ui.screens.subjectBannerRes
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.QimmaPrimary
import com.example.ui.theme.QimmaPrimaryDeep
import com.example.ui.theme.StatusSuccessDark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Displays a real YouTube thumbnail via Coil using ultra-light `mqdefault.jpg` (~12 KB)
 * when Data-Saver is active, falling back instantly to the local subject banner.
 */
@Composable
fun YouTubeThumbnailImage(
    videoUrl: String,
    subject: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    lowData: Boolean = true,
) {
    val thumbUrl = remember(videoUrl, lowData) {
        MediaUrlHelper.extractYouTubeThumbnailUrl(videoUrl, lowData = lowData)
    }
    val fallbackRes = remember(subject) { subjectBannerRes(subject) }
    if (thumbUrl != null) {
        AsyncImage(
            model = thumbUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(fallbackRes),
            error = painterResource(fallbackRes),
            fallback = painterResource(fallbackRes),
            modifier = modifier,
        )
    } else {
        AlQimmaDrawableImage(
            resId = fallbackRes,
            contentDescription = contentDescription,
            modifier = modifier,
        )
    }
}

private val ALLOWED_YOUTUBE_HOSTS = setOf(
    "youtube.com",
    "www.youtube.com",
    "m.youtube.com",
    "youtube-nocookie.com",
    "www.youtube-nocookie.com",
    "youtu.be",
    "googlevideo.com",
    "ytimg.com",
    "i.ytimg.com",
    "ggpht.com",
    "google.com",
    "www.google.com",
    "gstatic.com",
)

private fun isAllowedYouTubeHost(url: String): Boolean {
    if (!url.startsWith("https://", ignoreCase = true)) return false
    val host = runCatching { Uri.parse(url).host?.lowercase().orEmpty() }.getOrDefault("")
    return ALLOWED_YOUTUBE_HOSTS.any { host == it || host.endsWith(".$it") }
}

/**
 * Upgraded secure HTTPS-only embedded YouTube player:
 * - Loads a proper HTML iframe wrapper with `baseUrl = "https://www.youtube.com"` so
 *   YouTube always receives a valid Referer/Origin (fixes Error 153 / 150 / 152!).
 * - Removes `; wv` from the WebView user-agent so YouTube mobile player serves streams reliably.
 * - Supports click-to-stream Data-Saver facade (`وضع توفير الباقة`) so scrolling uses ~0 KB!
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppYouTubeWebView(
    rawUrl: String,
    modifier: Modifier = Modifier,
    subject: String = "عام",
    autoplay: Boolean = false,
    loop: Boolean = false,
    mute: Boolean = false,
    lowData: Boolean = true,
    requireTapToStream: Boolean = false,
    onFallbackOpenExternal: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val iframeHtml = remember(rawUrl, autoplay, loop, mute, lowData) {
        MediaUrlHelper.buildYouTubeIframeHtml(
            rawUrl = rawUrl,
            autoplay = autoplay || requireTapToStream,
            loop = loop,
            mute = mute,
            lowData = lowData,
        )
    }
    var userTappedPlay by remember(rawUrl, requireTapToStream) { mutableStateOf(!requireTapToStream) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var isLoading by remember(iframeHtml, reloadNonce, userTappedPlay) { mutableStateOf(userTappedPlay) }
    var hasError by remember(iframeHtml, reloadNonce) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(NavyDeep),
        contentAlignment = Alignment.Center,
    ) {
        // Click-to-stream Data-Saver facade (0 MB downloaded until student taps!)
        if (!userTappedPlay && iframeHtml != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        userTappedPlay = true
                        isLoading = true
                        hasError = false
                    }
                    .testTag("youtube_lite_play_facade"),
                contentAlignment = Alignment.Center,
            ) {
                YouTubeThumbnailImage(
                    videoUrl = rawUrl,
                    subject = subject,
                    contentDescription = "اضغط لتشغيل الفيديو",
                    lowData = true,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep.copy(alpha = 0.42f)),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = QimmaPrimary.copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, QimmaGold.copy(alpha = 0.85f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(66.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "تشغيل",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = NavyDeep.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DataSaverOn,
                                contentDescription = null,
                                tint = AccentEmerald,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "وضع توفير الباقة • اضغط للتشغيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            return@Box
        }

        if (iframeHtml == null || hasError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(QimmaPrimaryDeep.copy(alpha = 0.65f), NavyDeep)))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (iframeHtml == null) {
                        "هذا المقطع غير متاح للعرض المباشر حالياً"
                    } else {
                        "تعذّر تشغيل البث حالياً — تحقق من اتصال الإنترنت وأعد المحاولة"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (iframeHtml != null) {
                        OutlinedButton(
                            onClick = {
                                hasError = false
                                isLoading = true
                                reloadNonce += 1
                            },
                            border = BorderStroke(1.dp, QimmaElectric),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = QimmaElectric, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("إعادة المحاولة", color = QimmaElectric)
                        }
                    }
                    if (rawUrl.isNotBlank() && MediaUrlHelper.isSafeHttpsUrl(rawUrl) && onFallbackOpenExternal != null) {
                        OutlinedButton(
                            onClick = onFallbackOpenExternal,
                            border = BorderStroke(1.dp, QimmaGold),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فتح الرابط", color = QimmaGold)
                        }
                    }
                }
            }
        } else {
            var webViewRef by remember(iframeHtml, reloadNonce) { mutableStateOf<WebView?>(null) }

            DisposableEffect(iframeHtml, reloadNonce) {
                onDispose {
                    runCatching {
                        webViewRef?.stopLoading()
                        webViewRef?.onPause()
                        webViewRef?.destroy()
                    }
                    webViewRef = null
                }
            }

            AndroidView(
                factory = { ctx ->
                    try {
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            setBackgroundColor(android.graphics.Color.BLACK)
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                allowFileAccess = false
                                allowContentAccess = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                setSupportZoom(false)
                                builtInZoomControls = false
                                displayZoomControls = false
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                // Strip "; wv" token so YouTube embedded HTML5 player works cleanly
                                userAgentString = userAgentString.replace("; wv", "")
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun getDefaultVideoPoster(): Bitmap? =
                                    Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    val url = request?.url?.toString().orEmpty()
                                    if (url.isBlank() || url.startsWith("about:")) return false
                                    // Keep allowed YouTube/Google HTTPS requests inside WebView; block unknown schemes
                                    return !isAllowedYouTubeHost(url)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?,
                                ) {
                                    // Only fail if the main iframe document itself fails (ignore minor ad/tracker errors)
                                    val failedUrl = request?.url?.toString().orEmpty()
                                    if (request?.isForMainFrame == true &&
                                        !failedUrl.contains("doubleclick") &&
                                        !failedUrl.contains("googlesyndication")
                                    ) {
                                        isLoading = false
                                        hasError = true
                                    }
                                }
                            }
                            loadDataWithBaseURL(
                                "https://www.youtube.com",
                                iframeHtml,
                                "text/html",
                                "UTF-8",
                                null,
                            )
                            webViewRef = this
                        }
                    } catch (_: Throwable) {
                        hasError = true
                        isLoading = false
                        View(ctx)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = QimmaElectric,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(34.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (lowData) "جاري التشغيل بجودة موفّرة للنت..." else "جاري تجهيز المقطع...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }
    }
}

private val ALLOWED_REEL_HOSTS = setOf(
    "tiktok.com",
    "www.tiktok.com",
    "m.tiktok.com",
    "vm.tiktok.com",
    "tiktokcdn.com",
    "tiktokcdn-us.com",
    "ttwstatic.com",
    "byteoversea.com",
    "ibyteimg.com",
)

private fun isAllowedReelEmbedHost(url: String): Boolean {
    if (!url.startsWith("https://", ignoreCase = true)) return false
    val host = runCatching { Uri.parse(url).host?.lowercase().orEmpty() }.getOrDefault("")
    return ALLOWED_REEL_HOSTS.any { host == it || host.endsWith(".$it") }
}

/**
 * Neutral embedded player for official TikTok embed v2 URLs with strict HTTPS host allowlist
 * and a Data-Saver tap-to-stream facade. Does not alter or obscure provider player chrome.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppTikTokWebView(
    rawUrl: String,
    modifier: Modifier = Modifier,
    subject: String = "عام",
    autoplay: Boolean = false,
    loop: Boolean = true,
    requireTapToStream: Boolean = false,
) {
    val iframeHtml = remember(rawUrl, autoplay, loop) {
        MediaUrlHelper.buildTikTokIframeHtml(
            rawUrl = rawUrl,
            autoplay = autoplay || requireTapToStream,
            loop = loop,
        )
    }
    var userTappedPlay by remember(rawUrl, requireTapToStream) { mutableStateOf(!requireTapToStream) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var isLoading by remember(iframeHtml, reloadNonce, userTappedPlay) { mutableStateOf(userTappedPlay) }
    var hasError by remember(iframeHtml, reloadNonce) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(NavyDeep),
        contentAlignment = Alignment.Center,
    ) {
        if (!userTappedPlay && iframeHtml != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        userTappedPlay = true
                        isLoading = true
                        hasError = false
                    }
                    .testTag("reel_lite_play_facade"),
                contentAlignment = Alignment.Center,
            ) {
                AlQimmaDrawableImage(
                    resId = remember(subject) { subjectBannerRes(subject) },
                    contentDescription = "اضغط لتشغيل المقطع",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep.copy(alpha = 0.48f)),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = QimmaPrimary.copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, QimmaGold.copy(alpha = 0.85f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(66.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "تشغيل المقطع",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = NavyDeep.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.DataSaverOn, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(14.dp))
                            Text(
                                text = "وضع توفير الباقة • اضغط للتشغيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            return@Box
        }

        if (iframeHtml == null || hasError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(QimmaPrimaryDeep.copy(alpha = 0.55f), NavyDeep)))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "تعذّر تشغيل هذا المقطع الآن — تحقق من الإنترنت وأعد المحاولة",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (iframeHtml != null) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            hasError = false
                            isLoading = true
                            reloadNonce += 1
                        },
                        border = BorderStroke(1.dp, QimmaElectric),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = QimmaElectric, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إعادة المحاولة", color = QimmaElectric)
                    }
                }
            }
        } else {
            var webViewRef by remember(iframeHtml, reloadNonce) { mutableStateOf<WebView?>(null) }

            DisposableEffect(iframeHtml, reloadNonce) {
                onDispose {
                    runCatching {
                        webViewRef?.stopLoading()
                        webViewRef?.onPause()
                        webViewRef?.destroy()
                    }
                    webViewRef = null
                }
            }

            AndroidView(
                factory = { ctx ->
                    try {
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            setBackgroundColor(android.graphics.Color.BLACK)
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                allowFileAccess = false
                                allowContentAccess = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                setSupportZoom(false)
                                builtInZoomControls = false
                                displayZoomControls = false
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                userAgentString = userAgentString.replace("; wv", "")
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun getDefaultVideoPoster(): Bitmap? =
                                    Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    val url = request?.url?.toString().orEmpty()
                                    if (url.isBlank() || url.startsWith("about:")) return false
                                    return !isAllowedReelEmbedHost(url)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?,
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                        hasError = true
                                    }
                                }
                            }
                            loadDataWithBaseURL(
                                "https://www.tiktok.com",
                                iframeHtml,
                                "text/html",
                                "UTF-8",
                                null,
                            )
                            webViewRef = this
                        }
                    } catch (_: Throwable) {
                        hasError = true
                        isLoading = false
                        View(ctx)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = QimmaElectric,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
    }
}

/**
 * Unified seamless player for "ريلز القمة" that supports direct HTTPS videos,
 * short-form vertical embeds, and standard embedded clips behind one clean interface
 * without displaying third-party source branding in our app chrome.
 */
@Composable
fun UnifiedShortPlayer(
    rawUrl: String,
    subject: String,
    modifier: Modifier = Modifier,
    autoplay: Boolean = false,
    loop: Boolean = true,
    lowData: Boolean = true,
    requireTapToStream: Boolean = false,
) {
    val source = remember(rawUrl) { MediaUrlHelper.detectReelSource(rawUrl) }
    when (source) {
        ReelSourceType.DIRECT_VIDEO -> {
            Box(modifier = modifier.background(Color.Black), contentAlignment = Alignment.Center) {
                var started by remember(rawUrl, requireTapToStream) { mutableStateOf(!requireTapToStream) }
                if (!started) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { started = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        AlQimmaDrawableImage(
                            resId = remember(subject) { subjectBannerRes(subject) },
                            contentDescription = "اضغط لتشغيل المقطع",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(Modifier.fillMaxSize().background(NavyDeep.copy(alpha = 0.45f)))
                        Surface(
                            shape = CircleShape,
                            color = QimmaPrimary.copy(alpha = 0.94f),
                            border = BorderStroke(2.dp, QimmaGold.copy(alpha = 0.85f)),
                            modifier = Modifier.size(66.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = Color.White, modifier = Modifier.size(38.dp))
                            }
                        }
                    }
                } else {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                                val mc = MediaController(ctx)
                                mc.setAnchorView(this)
                                setMediaController(mc)
                                setVideoURI(Uri.parse(rawUrl.trim()))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = loop
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        ReelSourceType.TIKTOK -> {
            InAppTikTokWebView(
                rawUrl = rawUrl,
                subject = subject,
                autoplay = autoplay,
                loop = loop,
                requireTapToStream = requireTapToStream,
                modifier = modifier,
            )
        }
        ReelSourceType.YOUTUBE -> {
            InAppYouTubeWebView(
                rawUrl = rawUrl,
                subject = subject,
                autoplay = autoplay,
                loop = loop,
                lowData = lowData,
                requireTapToStream = requireTapToStream,
                modifier = modifier,
            )
        }
        ReelSourceType.UNSUPPORTED -> {
            Box(
                modifier = modifier.background(Brush.verticalGradient(listOf(QimmaPrimaryDeep.copy(alpha = 0.45f), NavyDeep))),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = QimmaGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(30.dp))
                        }
                    }
                    Text(
                        text = "بطاقة فكرة سريعة من القمة",
                        style = MaterialTheme.typography.titleSmall,
                        color = QimmaGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "اقرأ الخلاصة بالأسفل أو احفظها للمراجعة قبل الامتحان",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Native offline MP4 VideoView player for lessons downloaded privately inside `filesDir/offline_videos/`.
 */
@Composable
private fun InAppOfflineVideoPlayer(
    file: File,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    val mc = MediaController(ctx)
                    mc.setAnchorView(this)
                    setMediaController(mc)
                    setVideoURI(Uri.fromFile(file))
                    setOnPreparedListener { mp ->
                        mp.isLooping = false
                        start()
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = AccentEmerald.copy(alpha = 0.88f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(14.dp))
                Text("يعمل أوفلاين من التطبيق", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NavyDeep)
            }
        }
    }
}

/**
 * Full-screen in-app lesson video player with:
 * - Fixed YouTube iframe embedding + Data-Saver Lite mode toggle
 * - Private in-app offline MP4 player when downloaded
 * - Policy-compliant "Save inside App" button (real MP4 for direct URLs, full offline study pack for YouTube)
 * - Live watch timer (+25 XP), Notes, Quick Quiz (+15 XP), Queue, and Comments.
 */
@Composable
fun InAppVideoPlayerScreen(
    lesson: Lesson,
    queueLessons: List<Lesson>,
    accountKey: String,
    authorName: String,
    authorUsername: String,
    authorVerified: Boolean,
    onSelectNextLesson: (Lesson) -> Unit,
    onMarkLessonDone: (Lesson) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var dataSaverEnabled by remember { mutableStateOf(OfflineMediaManager.isDataSaverEnabled(context)) }
    var hasOfflineVideo by remember(lesson.id) { mutableStateOf(OfflineMediaManager.hasCachedVideo(context, lesson.id)) }
    var isSavedOfflinePack by remember(lesson.id) { mutableStateOf(OfflineMediaManager.isLessonSavedOffline(context, lesson.id)) }
    var downloadProgress by remember(lesson.id) { mutableFloatStateOf(-1f) }
    var offlineStatusMsg by remember(lesson.id) { mutableStateOf<String?>(null) }

    var sessionWatchedSec by remember(lesson.id) {
        mutableLongStateOf(WatchAndDownloadStore.getLessonWatchedSeconds(context, lesson.id, accountKey))
    }
    var isWatched by remember(lesson.id) {
        mutableStateOf(WatchAndDownloadStore.isLessonWatched(context, lesson.id, accountKey))
    }
    var showAutoAwardBanner by remember(lesson.id) { mutableStateOf(false) }
    var activeTab by remember(lesson.id) { mutableIntStateOf(0) }
    var showCommentsSheet by remember { mutableStateOf(false) }
    val commentTargetId = "lesson_${lesson.id}"
    var commentCount by remember(commentTargetId) {
        mutableIntStateOf(LocalSocialStore.commentCount(context, commentTargetId))
    }

    LaunchedEffect(lesson.id, accountKey) {
        while (true) {
            delay(1000L)
            val newlyCompleted = WatchAndDownloadStore.recordWatchTick(
                context = context,
                lessonId = lesson.id,
                deltaSeconds = 1L,
                accountKey = accountKey,
            )
            sessionWatchedSec += 1L
            if (newlyCompleted) {
                isWatched = true
                showAutoAwardBanner = true
                onMarkLessonDone(lesson)
            }
        }
    }

    val autoProgress by animateFloatAsState(
        targetValue = (sessionWatchedSec.toFloat() / WatchAndDownloadStore.AUTO_WATCH_THRESHOLD_SEC.toFloat()).coerceIn(0f, 1f),
        label = "watch_auto_progress",
    )

    val formattedTime = remember(sessionWatchedSec) {
        "%02d:%02d".format(sessionWatchedSec / 60L, sessionWatchedSec % 60L)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Slim sticky top bar with Data-Saver toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyDeep)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("video_player_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للدروس", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(lesson.subject, style = MaterialTheme.typography.labelSmall, color = QimmaGold, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            // Low-data toggle button
            IconButton(
                onClick = {
                    val next = !dataSaverEnabled
                    dataSaverEnabled = next
                    OfflineMediaManager.setDataSaverEnabled(context, next)
                    offlineStatusMsg = if (next) "تم تفعيل وضع توفير الباقة ✓" else "تم تفعيل الجودة العادية"
                },
                modifier = Modifier.testTag("video_data_saver_toggle"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DataSaverOn,
                    contentDescription = "تبديل وضع توفير الباقة",
                    tint = if (dataSaverEnabled) AccentEmerald else Color.White.copy(alpha = 0.5f),
                )
            }
            if (lesson.videoUrl.isNotBlank() && MediaUrlHelper.isSafeHttpsUrl(lesson.videoUrl)) {
                TextButton(
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lesson.videoUrl))) }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "فتح الرابط", tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("خارجي", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                }
            }
        }

        // Player: Offline private MP4 first if cached, otherwise fixed YouTube iframe player!
        val playerMod = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .testTag("in_app_youtube_player")

        if (hasOfflineVideo) {
            InAppOfflineVideoPlayer(
                file = remember(lesson.id) { OfflineMediaManager.cachedVideoFile(context, lesson.id) },
                modifier = playerMod,
            )
        } else {
            InAppYouTubeWebView(
                rawUrl = lesson.videoUrl,
                subject = lesson.subject,
                autoplay = false,
                lowData = dataSaverEnabled,
                requireTapToStream = dataSaverEnabled,
                modifier = playerMod,
            )
        }

        // Live Watch Tracker + Offline Save Strip
        Surface(
            color = if (isWatched) StatusSuccessDark.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = { if (downloadProgress >= 0f) downloadProgress else autoProgress },
                    color = if (downloadProgress >= 0f) AccentCyan else if (isWatched) StatusSuccessDark else QimmaGold,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (isWatched) Icons.Rounded.CheckCircle else Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = if (isWatched) StatusSuccessDark else QimmaGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = if (isWatched) "تم تسجيل المشاهدة ✓" else "جاري تسجيل المشاهدة...",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isWatched) StatusSuccessDark else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "المشاهدة: $formattedTime • ${if (dataSaverEnabled) "توفير نت مفعّل" else "جودة عادية"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (OfflineMediaManager.isDirectVideoUrl(lesson.videoUrl)) {
                                    downloadProgress = 0.05f
                                    offlineStatusMsg = "جاري تنزيل الفيديو داخل التطبيق..."
                                    scope.launch {
                                        OfflineMediaManager.downloadDirectVideoToApp(
                                            context = context,
                                            lesson = lesson,
                                            onProgress = { p -> downloadProgress = p },
                                        ).onSuccess {
                                            hasOfflineVideo = true
                                            isSavedOfflinePack = true
                                            downloadProgress = -1f
                                            offlineStatusMsg = "تم تنزيل الفيديو جوه التطبيق! يشتغل أوفلاين الآن ✓"
                                        }.onFailure { err ->
                                            downloadProgress = -1f
                                            offlineStatusMsg = err.message ?: "تعذّر التنزيل"
                                        }
                                    }
                                } else {
                                    OfflineMediaManager.saveOfflineLessonPack(context, lesson, hasLocalVideo = false)
                                    isSavedOfflinePack = true
                                    offlineStatusMsg = "تم حفظ الملخص والدرس في «المحفوظات أوفلاين» جوه التطبيق ✓ (ملاحظة: YouTube لا يسمح بتنزيل بث الفيديو مباشرة)."
                                }
                            },
                            modifier = Modifier.testTag("video_save_offline_button"),
                        ) {
                            Icon(
                                imageVector = if (hasOfflineVideo || isSavedOfflinePack) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                contentDescription = "حفظ أوفلاين داخل التطبيق",
                                tint = if (hasOfflineVideo || isSavedOfflinePack) StatusSuccessDark else QimmaGold,
                            )
                        }
                        if (!isWatched) {
                            Surface(
                                onClick = {
                                    if (WatchAndDownloadStore.markLessonCompleted(context, lesson.id, accountKey)) {
                                        isWatched = true
                                        showAutoAwardBanner = true
                                        onMarkLessonDone(lesson)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = QimmaPrimary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accentTextColor().copy(alpha = 0.45f)),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("video_mark_done_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                    Text("إتمام", style = MaterialTheme.typography.labelSmall, color = accentTextColor(), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = offlineStatusMsg != null, enter = fadeIn(), exit = fadeOut()) {
            Surface(
                color = AccentCyan.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = offlineStatusMsg.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        AnimatedVisibility(visible = showAutoAwardBanner, enter = fadeIn(), exit = fadeOut()) {
            Surface(
                color = QimmaGold.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, QimmaGold.copy(alpha = 0.5f)),
            ) {
                Text(
                    text = "أحسنت! تمت إضافة الدرس لسجل المشاهدة ومنحك +25 XP في ترتيب الدفعة 🏆",
                    style = MaterialTheme.typography.labelMedium,
                    color = QimmaGold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 12.dp,
        ) {
            listOf(
                "الملخص",
                "ملاحظاتي",
                "اختبار سريع",
                "التالية (${queueLessons.size})",
                "التعليقات ($commentCount)",
            ).forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        when (activeTab) {
            0 -> {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlQimmaBadge(text = lesson.subject)
                        AlQimmaBadge(text = lesson.gradeEnum.labelAr, containerColor = QimmaGold.copy(alpha = 0.16f), contentColor = QimmaGold)
                        AlQimmaBadge(
                            text = "${lesson.durationMinutes} د",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            icon = Icons.Rounded.Schedule,
                        )
                    }
                    Text(lesson.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(QimmaPrimary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(lesson.teacherName.firstOrNull()?.toString() ?: "أ", style = MaterialTheme.typography.titleMedium, color = accentTextColor(), fontWeight = FontWeight.ExtraBold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lesson.teacherName.ifBlank { "معلم منصة القمة" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(lesson.unitName.ifBlank { "منهج معتمد • شرح مبسط ومراجعة" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (lesson.summary.isNotBlank()) {
                        AlQimmaCard {
                            Text("أهم أفكار ونقاط الدرس", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accentTextColor())
                            Spacer(Modifier.height(6.dp))
                            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    if (lesson.pdfUrl.isNotBlank() && MediaUrlHelper.isSafeHttpsUrl(lesson.pdfUrl)) {
                        AlQimmaGradientButton(
                            text = "فتح ملزمة الدرس المرفقة",
                            icon = Icons.Rounded.PictureAsPdf,
                            goldAccent = true,
                            onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lesson.pdfUrl))) } },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            1 -> VideoNotesTabContent(
                lessonId = lesson.id,
                accountKey = accountKey,
                currentTimestampSec = sessionWatchedSec,
                modifier = Modifier.weight(1f),
            )

            2 -> VideoQuickQuizTabContent(
                lesson = lesson,
                accountKey = accountKey,
                onQuizCompleted = { passed, _, _ ->
                    if (passed && !isWatched) {
                        if (WatchAndDownloadStore.markLessonCompleted(context, lesson.id, accountKey)) {
                            isWatched = true
                            showAutoAwardBanner = true
                            onMarkLessonDone(lesson)
                        }
                    }
                },
                modifier = Modifier.weight(1f),
            )

            3 -> {
                val others = remember(queueLessons, lesson.id) { queueLessons.filter { it.id != lesson.id } }
                if (others.isEmpty()) {
                    Box(Modifier.weight(1f).padding(16.dp)) {
                        AlQimmaEmptyState(
                            title = "لا توجد دروس أخرى في القائمة",
                            message = "أكمل مشاهدة هذا الدرس لرفع نقاطك وترتيبك!",
                            icon = Icons.Rounded.PlayCircle,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(others, key = { it.id }) { next ->
                            val nextWatched = WatchAndDownloadStore.isLessonWatched(context, next.id, accountKey)
                            Surface(
                                onClick = { onSelectNextLesson(next) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (nextWatched) StatusSuccessDark.copy(alpha = 0.38f)
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.width(108.dp).aspectRatio(16f / 10f).clip(RoundedCornerShape(10.dp))) {
                                        YouTubeThumbnailImage(
                                            videoUrl = next.videoUrl,
                                            subject = next.subject,
                                            contentDescription = next.title,
                                            lowData = dataSaverEnabled,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(modifier = Modifier.align(Alignment.Center).size(30.dp).clip(CircleShape).background(NavyDeep.copy(alpha = 0.72f)), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = QimmaGold, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(next.subject, style = MaterialTheme.typography.labelSmall, color = accentTextColor(), fontWeight = FontWeight.Bold)
                                            if (nextWatched) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = "تمت المشاهدة", tint = StatusSuccessDark, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        Text(next.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text("${next.teacherName} • ${next.durationMinutes} د", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                Column(
                    modifier = Modifier.weight(1f).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AlQimmaCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = accentTextColor())
                            Column(modifier = Modifier.weight(1f)) {
                                Text("مناقشات الطلاب على هذا الدرس", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("اسأل أو شارك ملخصك مع زملائك في الدفعة ($commentCount تعليق)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    AlQimmaGradientButton(
                        text = "فتح التعليقات والمشاركة",
                        icon = Icons.Rounded.ChatBubbleOutline,
                        onClick = { showCommentsSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (showCommentsSheet) {
        CommentsBottomSheet(
            targetId = commentTargetId,
            title = lesson.title,
            authorName = authorName,
            authorUsername = authorUsername,
            authorVerified = authorVerified,
            onDismiss = { showCommentsSheet = false },
            onCountChanged = { commentCount = it },
        )
    }
}

/**
 * Native Android `PdfRenderer` multi-page viewer — works 100% offline inside the app
 * with ZERO WebView failures and ZERO Google Docs rate limits!
 */
@Composable
private fun NativePdfPagesViewer(
    pdfFile: File,
    zoomScale: Float,
    modifier: Modifier = Modifier,
) {
    var pages by remember(pdfFile.absolutePath) { mutableStateOf<List<Bitmap>>(emptyList()) }
    var renderError by remember(pdfFile.absolutePath) { mutableStateOf<String?>(null) }

    LaunchedEffect(pdfFile.absolutePath) {
        withContext(Dispatchers.IO) {
            runCatching {
                val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                pfd.use { fd ->
                    val renderer = PdfRenderer(fd)
                    renderer.use { r ->
                        val maxPages = r.pageCount.coerceAtMost(40)
                        val rendered = buildList {
                            for (i in 0 until maxPages) {
                                r.openPage(i).use { page ->
                                    val targetWidth = 1080
                                    val targetHeight = (page.height.toFloat() / page.width.toFloat() * targetWidth)
                                        .toInt().coerceIn(400, 2200)
                                    val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                                    bmp.eraseColor(android.graphics.Color.WHITE)
                                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    add(bmp)
                                }
                            }
                        }
                        pages = rendered
                    }
                }
            }.onFailure { err ->
                renderError = err.localizedMessage ?: "تعذّر عرض صفحات ملف PDF."
            }
        }
    }

    if (renderError != null) {
        Box(modifier = modifier.padding(20.dp), contentAlignment = Alignment.Center) {
            AlQimmaEmptyState(
                title = "تعذّر فتح ملف PDF",
                message = renderError.orEmpty(),
                icon = Icons.Rounded.PictureAsPdf,
            )
        }
    } else if (pages.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(color = QimmaPrimary)
                Text("جاري تجهيز صفحات PDF للقراءة بدون إنترنت...", style = MaterialTheme.typography.bodySmall)
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(pages) { index, bmp ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(zoomScale.coerceIn(0.85f, 1.5f)),
                ) {
                    Column {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "صفحة ${index + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NavyDeep.copy(alpha = 0.08f))
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "صفحة ${index + 1} من ${pages.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen in-app PDF & Digital Study Booklet Viewer:
 * - FLAG_SECURE screenshot protection
 * - TRUE native `PdfRenderer` for direct HTTPS `.pdf` & Google Drive links (cached privately offline!)
 * - Rich structured multi-section study cards for bundled digital notes (with A-/A+ zoom)
 */
@Composable
fun InAppPdfViewerScreen(
    item: LibraryItem,
    onBack: () -> Unit,
    onNotify: (String) -> Unit = {},
    onOpenCompanionVideo: ((String) -> Unit)? = null,
    hasPro: Boolean = false,
    onOpenPlans: () -> Unit = {},
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    val canDownloadRealPdf = remember(item.pdfUrl) { OfflineMediaManager.resolveDirectPdfDownloadUrl(item.pdfUrl) != null }
    var cachedPdfFile by remember(item.id) {
        mutableStateOf(
            if (OfflineMediaManager.hasCachedPdf(context, item.id)) OfflineMediaManager.cachedPdfFile(context, item.id) else null
        )
    }
    var pdfDownloading by remember(item.id) { mutableStateOf(false) }
    var pdfProgress by remember(item.id) { mutableFloatStateOf(0f) }
    var pdfError by remember(item.id) { mutableStateOf<String?>(null) }

    var savedOffline by remember(item.id, hasPro) {
        mutableStateOf(
            hasPro && (cachedPdfFile != null || WatchAndDownloadStore.isLibrarySavedOffline(context, item.id))
        )
    }
    var showSubRequiredDialog by remember { mutableStateOf(false) }
    var fontSizeSp by remember { mutableIntStateOf(16) }
    var pdfZoom by remember { mutableFloatStateOf(1f) }

    // Stream/cache real PDF temporarily inside private app viewer for instant native rendering.
    // Permanent offline download flag (`savedOffline`) is granted strictly to active subscribers.
    LaunchedEffect(item.id, item.pdfUrl, hasPro) {
        if (canDownloadRealPdf && cachedPdfFile == null && !pdfDownloading) {
            pdfDownloading = true
            pdfError = null
            OfflineMediaManager.downloadPdfToAppCache(
                context = context,
                itemId = item.id,
                rawUrl = item.pdfUrl,
                onProgress = { pdfProgress = it },
            ).onSuccess { file ->
                cachedPdfFile = file
                if (hasPro) savedOffline = true
                pdfDownloading = false
            }.onFailure { err ->
                pdfDownloading = false
                pdfError = err.message ?: "تعذّر تحميل ملف PDF"
            }
        }
    }

    // Parse structured sections marked with 【...】 for beautiful card-by-card booklet reading
    val sections = remember(item.description) {
        val text = item.description.ifBlank {
            "【ملخص المذكرة】\nتضم هذه المذكرة القوانين الأساسية، الأفكار المتكررة في الامتحانات، وملاحظات ذهبية لمراجعة سريعة ومنظمة."
        }
        val regex = Regex("【([^】]+)】")
        val matches = regex.findAll(text).toList()
        if (matches.isEmpty()) {
            listOf("ملخص ومحتوى المذكرة" to text)
        } else {
            matches.mapIndexed { idx, match ->
                val heading = match.groupValues[1].trim()
                val start = match.range.last + 1
                val end = matches.getOrNull(idx + 1)?.range?.first ?: text.length
                val body = text.substring(start, end).trim()
                heading to body
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top Viewer Bar
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pdf_viewer_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للمكتبة")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = StatusSuccessDark, modifier = Modifier.size(12.dp))
                            Text(
                                text = "${item.subject} • ${
                                    when {
                                        cachedPdfFile != null && hasPro -> "PDF محفوظ أوفلاين"
                                        cachedPdfFile != null -> "معاينة داخل التطبيق"
                                        else -> "${item.pagesCount} صفحة"
                                    }
                                } • محمي",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (cachedPdfFile != null) {
                    IconButton(onClick = { pdfZoom = (pdfZoom - 0.1f).coerceAtLeast(0.85f) }) {
                        Icon(Icons.Rounded.ZoomOut, contentDescription = "تصغير")
                    }
                    IconButton(onClick = { pdfZoom = (pdfZoom + 0.1f).coerceAtMost(1.45f) }) {
                        Icon(Icons.Rounded.ZoomIn, contentDescription = "تكبير")
                    }
                } else {
                    IconButton(onClick = { fontSizeSp = (fontSizeSp - 2).coerceAtLeast(13) }, modifier = Modifier.testTag("pdf_font_decrease")) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط")
                    }
                    IconButton(onClick = { fontSizeSp = (fontSizeSp + 2).coerceAtMost(24) }, modifier = Modifier.testTag("pdf_font_increase")) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط")
                    }
                }
            }
        }

        if (cachedPdfFile != null) {
            NativePdfPagesViewer(
                pdfFile = cachedPdfFile!!,
                zoomScale = pdfZoom,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        } else if (pdfDownloading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(24.dp)) {
                    CircularProgressIndicator(color = QimmaGold)
                    Text("جاري تحميل ملف PDF داخل التطبيق...", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { pdfProgress.coerceIn(0.05f, 1f) },
                        color = QimmaGold,
                        modifier = Modifier.fillMaxWidth(0.7f).height(6.dp).clip(RoundedCornerShape(100.dp)),
                    )
                    Text("${(pdfProgress * 100).toInt()}% • يُفتح بعد ذلك أوفلاين فوراً", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            // Crisp structured multi-section Digital Study Booklet Reader (instant, zero data, offline!)
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, QimmaElectric.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.linearGradient(listOf(QimmaPrimaryDeep, NavyDeep))),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AlQimmaBadge(text = item.subject, containerColor = QimmaElectric.copy(0.22f), contentColor = QimmaElectric)
                                AlQimmaBadge(
                                    text = if (savedOffline) "محفوظة أوفلاين ✓" else "معاينة داخل التطبيق",
                                    containerColor = if (savedOffline) StatusSuccessDark.copy(0.25f) else Color.White.copy(0.14f),
                                    contentColor = if (savedOffline) StatusSuccessDark else Color.White,
                                    icon = if (savedOffline) Icons.Rounded.BookmarkAdded else Icons.AutoMirrored.Rounded.MenuBook,
                                )
                            }
                            Text(item.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(
                                text = "إعداد: ${item.teacherName.ifBlank { "فريق القمة" }} • ${item.gradeScopeEnum.labelAr} • ${item.pagesCount} صفحة",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.82f),
                            )
                            if (pdfError != null) {
                                Text(
                                    text = "تنبيه: تعذّر تحميل الملف الخارجي ($pdfError) — تم فتح الملخص الرقمي داخل التطبيق.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QimmaGold,
                                )
                            }
                        }
                    }
                }

                itemsIndexed(sections) { idx, (heading, body) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, (if (idx % 2 == 0) QimmaPrimary else QimmaGold).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape).background(QimmaGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("${idx + 1}", style = MaterialTheme.typography.labelMedium, color = QimmaGold, fontWeight = FontWeight.ExtraBold)
                                }
                                Text(heading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = accentTextColor())
                            }
                            Text(
                                text = body,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.7f).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AccentCyan.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.32f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = AccentCyan)
                            Text(
                                text = "تُفتح المذكرة داخل التطبيق بصفر استهلاك تقريباً وحماية كاملة للشاشة، وتبقى متاحة أوفلاين بعد الحفظ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Bottom Action Bar inside Viewer
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AlQimmaGradientButton(
                    text = when {
                        !hasPro -> "تنزيل أوفلاين (للمشتركين)"
                        savedOffline -> "محفوظة داخل التطبيق ✓"
                        else -> "حفظ أوفلاين داخل التطبيق"
                    },
                    icon = when {
                        !hasPro -> Icons.Rounded.Lock
                        savedOffline -> Icons.Rounded.DownloadDone
                        else -> Icons.Rounded.Download
                    },
                    goldAccent = false,
                    onClick = {
                        if (!hasPro) {
                            showSubRequiredDialog = true
                            return@AlQimmaGradientButton
                        }
                        if (canDownloadRealPdf && cachedPdfFile == null) {
                            pdfDownloading = true
                            scope.launch {
                                OfflineMediaManager.downloadPdfToAppCache(context, item.id, item.pdfUrl, onProgress = { pdfProgress = it })
                                    .onSuccess {
                                        cachedPdfFile = it
                                        savedOffline = true
                                        pdfDownloading = false
                                        onNotify("تم تنزيل ملف PDF وحفظه أوفلاين داخل التطبيق ✓")
                                    }
                                    .onFailure {
                                        pdfDownloading = false
                                        WatchAndDownloadStore.saveStudySheetOffline(context, item)
                                        savedOffline = true
                                        onNotify("تم حفظ الملخص الرقمي داخل التطبيق أوفلاين ✓")
                                    }
                            }
                        } else {
                            WatchAndDownloadStore.saveStudySheetOffline(context, item)
                                .onSuccess {
                                    savedOffline = true
                                    onNotify("تم حفظ المذكرة داخل التطبيق للقراءة بدون إنترنت ✓")
                                }
                                .onFailure { onNotify("تعذّر الحفظ حالياً") }
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("pdf_viewer_download_button"),
                )
                if (onOpenCompanionVideo != null && MediaUrlHelper.extractYouTubeVideoId(item.pdfUrl) != null) {
                    OutlinedButton(
                        onClick = { onOpenCompanionVideo(item.pdfUrl) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 50.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "شاهد الشرح")
                    }
                }
            }
        }
    }

    if (showSubRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showSubRequiredDialog = false },
            icon = { Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = QimmaPrimary) },
            title = { Text("التنزيل أوفلاين متاح للمشتركين", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "يمكنك فتح وقراءة الملفات المجانية بالكامل داخل التطبيق في أي وقت، أما تنزيل الملفات وحفظها للوصول بدون إنترنت فهو ميزة حصرية للمشتركين النشطين."
                )
            },
            confirmButton = {
                AlQimmaGradientButton(
                    text = "استعراض الباقات",
                    onClick = {
                        showSubRequiredDialog = false
                        onOpenPlans()
                    },
                    modifier = Modifier.testTag("pdf_gate_plans_button"),
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showSubRequiredDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("متابعة المعاينة")
                }
            },
        )
    }
}
