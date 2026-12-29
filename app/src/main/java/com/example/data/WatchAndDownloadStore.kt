package com.example.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class ReelSourceType {
    YOUTUBE,
    TIKTOK,
    DIRECT_VIDEO,
    UNSUPPORTED,
}

/**
 * Shared video & PDF URL parsing helpers plus persistent watch-tracking,
 * reel like/bookmark state, and zero-permission offline library downloads.
 */
object MediaUrlHelper {
    private val YOUTUBE_PATTERNS = listOf(
        Regex("[?&]v=([A-Za-z0-9_-]{11})"),
        Regex("youtu\\.be/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/embed/([A-Za-z0-9_-]{11})"),
        Regex("youtube-nocookie\\.com/embed/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/live/([A-Za-z0-9_-]{11})"),
    )

    private val TIKTOK_PATTERNS = listOf(
        Regex("tiktok\\.com/@[^/\\s?#]+/video/(\\d{8,25})"),
        Regex("tiktok\\.com/embed(?:/v2)?/(\\d{8,25})"),
        Regex("m\\.tiktok\\.com/v/(\\d{8,25})"),
        Regex("tiktok\\.com/.*/video/(\\d{8,25})"),
        Regex("[?&]item_id=(\\d{8,25})"),
    )

    private val TIKTOK_SHORT_LINK = Regex(
        "https?://(?:vm|vt)\\.tiktok\\.com/[A-Za-z0-9_-]+|https?://(?:www\\.)?tiktok\\.com/t/[A-Za-z0-9_-]+",
        RegexOption.IGNORE_CASE,
    )

    fun extractYouTubeVideoId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        for (pattern in YOUTUBE_PATTERNS) {
            val match = pattern.find(trimmed)
            val id = match?.groupValues?.getOrNull(1)
            if (!id.isNullOrBlank()) return id
        }
        return null
    }

    fun extractTikTokVideoId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || !isSafeHttpsUrl(trimmed)) return null
        for (pattern in TIKTOK_PATTERNS) {
            val match = pattern.find(trimmed)
            val id = match?.groupValues?.getOrNull(1)
            if (!id.isNullOrBlank()) return id
        }
        return null
    }

    fun isTikTokShortUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return isSafeHttpsUrl(trimmed) && TIKTOK_SHORT_LINK.containsMatchIn(trimmed)
    }

    fun isAnyTikTokUrl(rawUrl: String): Boolean =
        extractTikTokVideoId(rawUrl) != null || isTikTokShortUrl(rawUrl)

    /**
     * Resolves official TikTok short redirect links (`vm.tiktok.com`, `vt.tiktok.com`, `/t/...`)
     * into a playable video ID on an IO thread without external scrapers.
     */
    suspend fun resolveTikTokVideoId(rawUrl: String): String? = withContext(Dispatchers.IO) {
        val direct = extractTikTokVideoId(rawUrl)
        if (direct != null) return@withContext direct
        if (!isTikTokShortUrl(rawUrl)) return@withContext null

        var currentUrl = rawUrl.trim()
        repeat(4) {
            if (!isSafeHttpsUrl(currentUrl)) return@withContext null
            val host = runCatching { URL(currentUrl).host.lowercase() }.getOrDefault("")
            if (!host.endsWith("tiktok.com")) return@withContext null

            val conn = runCatching {
                (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                    )
                }
            }.getOrNull() ?: return@withContext null

            val location = runCatching {
                conn.connect()
                conn.getHeaderField("Location")
            }.getOrNull()
            runCatching { conn.disconnect() }

            if (location.isNullOrBlank()) return@withContext null
            val resolved = if (location.startsWith("/")) "https://$host$location" else location
            extractTikTokVideoId(resolved)?.let { return@withContext it }
            currentUrl = resolved
        }
        null
    }

    fun detectReelSource(rawUrl: String): ReelSourceType {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || !isSafeHttpsUrl(trimmed)) return ReelSourceType.UNSUPPORTED
        if (OfflineMediaManager.isDirectVideoUrl(trimmed)) return ReelSourceType.DIRECT_VIDEO
        if (isAnyTikTokUrl(trimmed)) return ReelSourceType.TIKTOK
        if (extractYouTubeVideoId(trimmed) != null) return ReelSourceType.YOUTUBE
        return ReelSourceType.UNSUPPORTED
    }

    fun sourceLabelAr(rawUrl: String): String = when (detectReelSource(rawUrl)) {
        ReelSourceType.YOUTUBE -> "يوتيوب (مدمج)"
        ReelSourceType.TIKTOK -> "تيك توك (مدمج)"
        ReelSourceType.DIRECT_VIDEO -> "فيديو مباشر MP4"
        ReelSourceType.UNSUPPORTED -> "رابط غير مدعوم / نص فقط"
    }

    fun extractYouTubeEmbedUrl(
        rawUrl: String,
        autoplay: Boolean = false,
        loop: Boolean = false,
        mute: Boolean = false,
        lowData: Boolean = true,
        startSeconds: Long = 0L,
        qualityVq: String? = null,
    ): String? {
        val id = extractYouTubeVideoId(rawUrl) ?: return null
        val resolvedVq = when {
            qualityVq == "auto" -> null
            qualityVq != null && qualityVq in setOf("small", "medium", "large", "hd720", "hd1080") -> qualityVq
            lowData -> "medium"
            else -> "hd720"
        }
        val params = buildList {
            add("rel=0")
            add("playsinline=1")
            add("modestbranding=1")
            add("iv_load_policy=3")
            add("fs=1")
            add("enablejsapi=1")
            add("origin=https://www.youtube.com")
            if (resolvedVq != null) add("vq=$resolvedVq")
            if (autoplay) add("autoplay=1")
            if (mute) add("mute=1")
            if (startSeconds > 3L) add("start=${startSeconds.coerceAtMost(86400L)}")
            if (loop) {
                add("loop=1")
                add("playlist=$id")
            }
        }.joinToString("&")
        return "https://www.youtube.com/embed/$id?$params"
    }

    /**
     * Wraps the official YouTube IFrame API inside a responsive page loaded with baseURL
     * `https://www.youtube.com` so Android WebView gets a valid Origin/Referer AND exposes
     * real JS control functions (`qimmaPlay`, `qimmaPause`, `qimmaSeekBy`, `qimmaSetRate`,
     * `qimmaSetMute`, `qimmaSetQuality`, `qimmaGetState`).
     */
    fun buildYouTubeIframeHtml(
        rawUrl: String,
        autoplay: Boolean = false,
        loop: Boolean = false,
        mute: Boolean = false,
        lowData: Boolean = true,
        startSeconds: Long = 0L,
        qualityVq: String? = null,
        initialSpeed: Float = 1f,
    ): String? {
        val id = extractYouTubeVideoId(rawUrl) ?: return null
        val start = if (startSeconds > 3L) startSeconds.coerceAtMost(86400L) else 0L
        val safeQuality = qualityVq?.takeIf { it in setOf("small", "medium", "large", "hd720", "hd1080", "auto") }
            ?: if (lowData) "medium" else "hd720"
        val safeSpeed = initialSpeed.coerceIn(0.5f, 2f)
        val embedUrl = extractYouTubeEmbedUrl(
            rawUrl = rawUrl,
            autoplay = autoplay,
            loop = loop,
            mute = mute,
            lowData = lowData,
            startSeconds = start,
            qualityVq = safeQuality,
        ) ?: return null
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
              <meta name="referrer" content="strict-origin-when-cross-origin"/>
              <link rel="preconnect" href="https://www.youtube.com"/>
              <link rel="preconnect" href="https://i.ytimg.com"/>
              <style>
                html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
                #player, iframe { border: 0; width: 100%; height: 100%; display: block; }
              </style>
            </head>
            <body>
              <iframe
                id="player"
                src="$embedUrl"
                title="Al-Qimma Player"
                referrerpolicy="strict-origin-when-cross-origin"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share; fullscreen"
                allowfullscreen>
              </iframe>
              <script src="https://www.youtube.com/iframe_api" async></script>
              <script>
                var qPlayer = null;
                var qLastTime = $start;
                var qIsPlaying = false;
                var qDuration = 0;
                function onYouTubeIframeAPIReady() {
                  try {
                    qPlayer = new YT.Player('player', {
                      events: {
                        'onReady': function(e) {
                          try {
                            if ('$safeQuality' !== 'auto') e.target.setPlaybackQuality('$safeQuality');
                            if ($safeSpeed !== 1) e.target.setPlaybackRate($safeSpeed);
                            if ($mute) e.target.mute();
                            if ($autoplay) e.target.playVideo();
                          } catch (_) {}
                        },
                        'onStateChange': function(e) {
                          qIsPlaying = (e.data === YT.PlayerState.PLAYING);
                          try {
                            if (qPlayer && qPlayer.getDuration) qDuration = qPlayer.getDuration() || 0;
                          } catch (_) {}
                          if (e.data === YT.PlayerState.ENDED && $loop) {
                            try { e.target.seekTo(0); e.target.playVideo(); } catch (_) {}
                          }
                        }
                      }
                    });
                  } catch (_) {}
                }
                function qimmaPlay() {
                  try { if (qPlayer && qPlayer.playVideo) qPlayer.playVideo(); } catch (_) {}
                }
                function qimmaPause() {
                  try { if (qPlayer && qPlayer.pauseVideo) qPlayer.pauseVideo(); } catch (_) {}
                }
                function qimmaTogglePlay() {
                  if (qIsPlaying) qimmaPause(); else qimmaPlay();
                }
                function qimmaSeekBy(delta) {
                  try {
                    if (qPlayer && qPlayer.getCurrentTime && qPlayer.seekTo) {
                      var t = Math.max(0, (qPlayer.getCurrentTime() || 0) + delta);
                      qPlayer.seekTo(t, true);
                    }
                  } catch (_) {}
                }
                function qimmaSeekTo(sec) {
                  try { if (qPlayer && qPlayer.seekTo) qPlayer.seekTo(Math.max(0, sec), true); } catch (_) {}
                }
                function qimmaSetRate(rate) {
                  try { if (qPlayer && qPlayer.setPlaybackRate) qPlayer.setPlaybackRate(rate); } catch (_) {}
                }
                function qimmaSetMute(muted) {
                  try {
                    if (!qPlayer) return;
                    if (muted) qPlayer.mute(); else qPlayer.unMute();
                  } catch (_) {}
                }
                function qimmaSetQuality(q) {
                  try { if (qPlayer && qPlayer.setPlaybackQuality) qPlayer.setPlaybackQuality(q); } catch (_) {}
                }
                function qimmaGetState() {
                  try {
                    var t = (qPlayer && qPlayer.getCurrentTime) ? Math.floor(qPlayer.getCurrentTime() || 0) : qLastTime;
                    var d = (qPlayer && qPlayer.getDuration) ? Math.floor(qPlayer.getDuration() || 0) : qDuration;
                    qLastTime = t;
                    return JSON.stringify({playing: qIsPlaying, time: t, duration: d, id: '$id'});
                  } catch (_) {
                    return JSON.stringify({playing: false, time: qLastTime, duration: 0, id: '$id'});
                  }
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    /**
     * Builds a responsive HTML wrapper for TikTok's official embed v2 endpoint given a resolved video ID
     * or raw URL, keeping official player controls intact.
     */
    fun buildTikTokIframeHtml(
        rawUrl: String,
        autoplay: Boolean = false,
        loop: Boolean = true,
        resolvedVideoId: String? = null,
    ): String? {
        val id = resolvedVideoId?.takeIf { it.matches(Regex("^\\d{8,25}$")) }
            ?: extractTikTokVideoId(rawUrl)
            ?: return null
        val params = buildList {
            add("lang=ar")
            if (autoplay) add("autoplay=1")
            if (loop) add("loop=1")
        }.joinToString("&")
        val embedUrl = "https://www.tiktok.com/embed/v2/$id?$params"
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
              <meta name="referrer" content="strict-origin-when-cross-origin"/>
              <style>
                html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
                iframe { border: 0; width: 100%; height: 100%; display: block; }
              </style>
            </head>
            <body>
              <iframe
                src="$embedUrl"
                title="Al-Qimma Reel"
                referrerpolicy="strict-origin-when-cross-origin"
                allow="autoplay; encrypted-media; fullscreen; picture-in-picture"
                allowfullscreen>
              </iframe>
            </body>
            </html>
        """.trimIndent()
    }

    fun extractYouTubeThumbnailUrl(rawUrl: String, lowData: Boolean = true): String? {
        val id = extractYouTubeVideoId(rawUrl) ?: return null
        val quality = if (lowData) "mqdefault.jpg" else "hqdefault.jpg"
        return "https://i.ytimg.com/vi/$id/$quality"
    }

    fun isDirectPdfUrl(rawUrl: String): Boolean =
        OfflineMediaManager.resolveDirectPdfDownloadUrl(rawUrl) != null

    fun buildGooglePdfViewerUrl(rawUrl: String): String? {
        val trimmed = OfflineMediaManager.resolveDirectPdfDownloadUrl(rawUrl) ?: return null
        val encoded = runCatching { URLEncoder.encode(trimmed, "UTF-8") }.getOrNull() ?: return null
        return "https://docs.google.com/gview?embedded=true&url=$encoded"
    }

    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim().lowercase()
        return trimmed.startsWith("https://")
    }
}

object WatchAndDownloadStore {
    private const val PREFS_NAME = "alqimma_watch_download_v1"
    const val AUTO_WATCH_THRESHOLD_SEC = 15L
    private const val OFFLINE_DIR_NAME = "library_offline"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safeKey(raw: String): String =
        raw.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")

    private fun watchedMapKey(accountKey: String) = "watch_map_${safeKey(accountKey)}"
    private fun watchedIdsKey(accountKey: String) = "watched_ids_${safeKey(accountKey)}"
    private fun lastLessonKey(accountKey: String) = "last_lesson_${safeKey(accountKey)}"
    private fun totalSecondsKey(accountKey: String) = "total_sec_${safeKey(accountKey)}"
    private fun shortWatchedKey(accountKey: String) = "short_watched_${safeKey(accountKey)}"
    private fun shortLikesKey(accountKey: String) = "short_likes_${safeKey(accountKey)}"
    private fun shortBookmarksKey(accountKey: String) = "short_bookmarks_${safeKey(accountKey)}"
    private fun offlineSavedIdsKey() = "offline_saved_ids"

    /**
     * Records live watch time for a lesson.
     * Returns `true` ONLY the first time the lesson crosses the auto-watch threshold (15s),
     * so callers can safely award XP and update Firestore/local stats once.
     */
    fun recordWatchTick(
        context: Context,
        lessonId: String,
        deltaSeconds: Long,
        accountKey: String = "default",
    ): Boolean {
        if (lessonId.isBlank() || deltaSeconds <= 0L) return false
        val p = prefs(context)
        val rawMap = p.getString(watchedMapKey(accountKey), null)
        val obj = runCatching { if (rawMap.isNullOrBlank()) JSONObject() else JSONObject(rawMap) }
            .getOrDefault(JSONObject())
        val prevSec = obj.optLong(lessonId, 0L)
        val nextSec = prevSec + deltaSeconds
        obj.put(lessonId, nextSec)

        val watchedSet = getWatchedLessonIds(context, accountKey).toMutableSet()
        val newlyCompleted = nextSec >= AUTO_WATCH_THRESHOLD_SEC && watchedSet.add(lessonId)

        val prevTotal = p.getLong(totalSecondsKey(accountKey), 0L)
        p.edit()
            .putString(watchedMapKey(accountKey), obj.toString())
            .putString(watchedIdsKey(accountKey), JSONArray(watchedSet.toList()).toString())
            .putString(lastLessonKey(accountKey), lessonId)
            .putLong(totalSecondsKey(accountKey), prevTotal + deltaSeconds)
            .apply()
        return newlyCompleted
    }

    /**
     * Explicitly marks a lesson as completed (e.g., manual button tap).
     * Returns `true` if it wasn't already completed.
     */
    fun markLessonCompleted(
        context: Context,
        lessonId: String,
        accountKey: String = "default",
    ): Boolean {
        if (lessonId.isBlank()) return false
        val p = prefs(context)
        val watchedSet = getWatchedLessonIds(context, accountKey).toMutableSet()
        val added = watchedSet.add(lessonId)
        p.edit()
            .putString(watchedIdsKey(accountKey), JSONArray(watchedSet.toList()).toString())
            .putString(lastLessonKey(accountKey), lessonId)
            .apply()
        return added
    }

    fun isLessonWatched(context: Context, lessonId: String, accountKey: String = "default"): Boolean =
        getWatchedLessonIds(context, accountKey).contains(lessonId)

    fun getLessonWatchedSeconds(context: Context, lessonId: String, accountKey: String = "default"): Long {
        val rawMap = prefs(context).getString(watchedMapKey(accountKey), null) ?: return 0L
        return runCatching { JSONObject(rawMap).optLong(lessonId, 0L) }.getOrDefault(0L)
    }

    fun getWatchedLessonIds(context: Context, accountKey: String = "default"): Set<String> {
        val raw = prefs(context).getString(watchedIdsKey(accountKey), null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    fun getTotalWatchedMinutes(context: Context, accountKey: String = "default"): Long {
        val totalSec = prefs(context).getLong(totalSecondsKey(accountKey), 0L)
        return totalSec / 60L
    }

    fun getTotalWatchedSeconds(context: Context, accountKey: String = "default"): Long =
        prefs(context).getLong(totalSecondsKey(accountKey), 0L)

    fun getLastWatchedLessonId(context: Context, accountKey: String = "default"): String? =
        prefs(context).getString(lastLessonKey(accountKey), null)?.takeIf { it.isNotBlank() }

    /**
     * Marks a Short video as watched. Returns `true` the first time it's watched.
     */
    fun markShortWatched(
        context: Context,
        shortId: String,
        accountKey: String = "default",
    ): Boolean {
        if (shortId.isBlank()) return false
        val p = prefs(context)
        val set = getWatchedShortIds(context, accountKey).toMutableSet()
        val added = set.add(shortId)
        if (added) {
            p.edit()
                .putString(shortWatchedKey(accountKey), JSONArray(set.toList()).toString())
                .putLong(totalSecondsKey(accountKey), p.getLong(totalSecondsKey(accountKey), 0L) + 15L)
                .apply()
        }
        return added
    }

    fun getWatchedShortIds(context: Context, accountKey: String = "default"): Set<String> {
        val raw = prefs(context).getString(shortWatchedKey(accountKey), null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    fun isShortLiked(context: Context, shortId: String, accountKey: String = "default"): Boolean =
        getLikedShortIds(context, accountKey).contains(shortId)

    fun toggleShortLike(context: Context, shortId: String, accountKey: String = "default"): Boolean {
        val set = getLikedShortIds(context, accountKey).toMutableSet()
        val nowLiked = if (set.contains(shortId)) {
            set.remove(shortId)
            false
        } else {
            set.add(shortId)
            true
        }
        prefs(context).edit()
            .putString(shortLikesKey(accountKey), JSONArray(set.toList()).toString())
            .apply()
        return nowLiked
    }

    private fun getLikedShortIds(context: Context, accountKey: String): Set<String> {
        val raw = prefs(context).getString(shortLikesKey(accountKey), null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    fun isShortBookmarked(context: Context, shortId: String, accountKey: String = "default"): Boolean =
        getBookmarkedShortIds(context, accountKey).contains(shortId)

    fun toggleShortBookmark(context: Context, shortId: String, accountKey: String = "default"): Boolean {
        val set = getBookmarkedShortIds(context, accountKey).toMutableSet()
        val nowSaved = if (set.contains(shortId)) {
            set.remove(shortId)
            false
        } else {
            set.add(shortId)
            true
        }
        prefs(context).edit()
            .putString(shortBookmarksKey(accountKey), JSONArray(set.toList()).toString())
            .apply()
        return nowSaved
    }

    fun getBookmarkedShortIds(context: Context, accountKey: String = "default"): Set<String> {
        val raw = prefs(context).getString(shortBookmarksKey(accountKey), null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    // ---- Zero-Permission Offline Library Downloads ----

    fun getSavedOfflineIds(context: Context): Set<String> {
        val raw = prefs(context).getString(offlineSavedIdsKey(), null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    fun isLibrarySavedOffline(context: Context, itemId: String): Boolean {
        if (itemId.isBlank()) return false
        if (getSavedOfflineIds(context).contains(itemId)) return true
        return offlineFileFor(context, itemId).exists()
    }

    private fun markOfflineSaved(context: Context, itemId: String) {
        val set = getSavedOfflineIds(context).toMutableSet()
        set.add(itemId)
        prefs(context).edit()
            .putString(offlineSavedIdsKey(), JSONArray(set.toList()).toString())
            .apply()
    }

    private fun offlineFileFor(context: Context, itemId: String): File {
        val dir = File(context.applicationContext.filesDir, OFFLINE_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "${safeKey(itemId)}.txt")
    }

    /**
     * Saves a structured offline study sheet inside app-private `filesDir` (zero runtime permissions).
     */
    fun saveStudySheetOffline(context: Context, item: LibraryItem): Result<File> = runCatching {
        val file = offlineFileFor(context, item.id)
        val body = buildString {
            appendLine("منصة القمة — مذكرة محفوظة للقراءة بدون إنترنت")
            appendLine("العنوان: ${item.title}")
            appendLine("المادة: ${item.subject}")
            appendLine("الصف: ${item.gradeScopeEnum.labelAr}")
            appendLine("المدرس: ${item.teacherName}")
            appendLine("عدد الصفحات: ${item.pagesCount}")
            if (item.pdfUrl.isNotBlank()) appendLine("المرجع: ${item.pdfUrl}")
            appendLine("────────────────────────")
            appendLine()
            appendLine(item.description.ifBlank { "ملخص منظم ومراجعة مركزة جاهزة للاستذكار السريع." })
        }
        file.writeText(body, Charsets.UTF_8)
        markOfflineSaved(context, item.id)
        file
    }

    fun loadOfflineStudySheet(context: Context, itemId: String): String? = runCatching {
        val f = offlineFileFor(context, itemId)
        if (f.exists()) f.readText(Charsets.UTF_8) else null
    }.getOrNull()

    /**
     * Uses Android's zero-permission DownloadManager for direct HTTPS `.pdf` links.
     * Falls back cleanly to saving the offline study sheet inside `filesDir` when the URL
     * is not a direct PDF binary.
     */
    fun downloadLibraryItem(context: Context, item: LibraryItem): Result<String> {
        if (MediaUrlHelper.isDirectPdfUrl(item.pdfUrl)) {
            return runCatching {
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val safeFileName = "AlQimma_${safeKey(item.id)}.pdf"
                val request = DownloadManager.Request(Uri.parse(item.pdfUrl.trim()))
                    .setTitle(item.title)
                    .setDescription("تنزيل مذكرة من منصة القمة (${item.subject})")
                    .setMimeType("application/pdf")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeFileName)
                dm.enqueue(request)
                markOfflineSaved(context, item.id)
                "بدأ تنزيل ملف PDF إلى مجلد التنزيلات (Downloads) ✓"
            }
        }
        return saveStudySheetOffline(context, item).map {
            "تم حفظ المذكرة داخل التطبيق للقراءة في أي وقت ✓"
        }
    }

    private fun resumeMapKey(accountKey: String) = "resume_map_${safeKey(accountKey)}"
    private fun joinedCommsKey(accountKey: String) = "joined_comms_${safeKey(accountKey)}"

    fun saveLessonResumeSeconds(
        context: Context,
        lessonId: String,
        seconds: Long,
        accountKey: String = "default",
    ) {
        if (lessonId.isBlank() || seconds < 0L) return
        val p = prefs(context)
        val raw = p.getString(resumeMapKey(accountKey), null)
        val obj = runCatching { if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw) }
            .getOrDefault(JSONObject())
        obj.put(lessonId, seconds)
        p.edit()
            .putString(resumeMapKey(accountKey), obj.toString())
            .putString(lastLessonKey(accountKey), lessonId)
            .apply()
    }

    fun getLessonResumeSeconds(
        context: Context,
        lessonId: String,
        accountKey: String = "default",
    ): Long {
        if (lessonId.isBlank()) return 0L
        val raw = prefs(context).getString(resumeMapKey(accountKey), null) ?: return 0L
        return runCatching { JSONObject(raw).optLong(lessonId, 0L) }.getOrDefault(0L)
    }

    fun getJoinedCommunityIds(context: Context, accountKey: String = "default"): Set<String> {
        val raw = prefs(context).getString(joinedCommsKey(accountKey), null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    fun isCommunityJoined(context: Context, communityId: String, accountKey: String = "default"): Boolean =
        communityId.isNotBlank() && getJoinedCommunityIds(context, accountKey).contains(communityId)

    fun markCommunityJoined(context: Context, communityId: String, accountKey: String = "default") {
        if (communityId.isBlank()) return
        val set = getJoinedCommunityIds(context, accountKey).toMutableSet()
        if (set.add(communityId)) {
            prefs(context).edit()
                .putString(joinedCommsKey(accountKey), JSONArray(set.toList()).toString())
                .apply()
        }
    }
}
