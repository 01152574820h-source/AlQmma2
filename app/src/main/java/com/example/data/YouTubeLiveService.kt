package com.example.data

import android.content.Context
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class YouTubeSortOrder(val apiValue: String, val labelAr: String) {
    MOST_VIEWED("viewCount", "الأكثر مشاهدة 🔥"),
    LATEST("date", "الأحدث 🆕"),
}

data class YouTubeLiveVideo(
    val videoId: String,
    val title: String,
    val channelTitle: String,
    val description: String,
    val publishedAt: String,
    val thumbnailUrl: String,
    val viewCount: Long,
    val likeCount: Long,
    val durationMinutes: Long,
    val subject: String,
    val grade: Grade,
    val track: Track,
) {
    val videoUrl: String get() = "https://www.youtube.com/watch?v=$videoId"

    fun toLesson(): Lesson = Lesson(
        id = "yt_live_$videoId",
        title = title,
        subject = subject,
        unitName = "YouTube مباشر • ${formatArabicCount(viewCount)} مشاهدة",
        teacherName = channelTitle.ifBlank { "قناة تعليمية" },
        grade = grade.name,
        track = track.name,
        durationMinutes = durationMinutes.coerceAtLeast(1L),
        videoUrl = videoUrl,
        summary = buildString {
            append("فيديو مُحدّث تلقائياً من YouTube (")
            append(formatArabicCount(viewCount))
            append(" مشاهدة")
            if (likeCount > 0L) {
                append(" • ")
                append(formatArabicCount(likeCount))
                append(" إعجاب")
            }
            if (publishedAt.length >= 10) {
                append(" • نُشر في ")
                append(publishedAt.take(10))
            }
            append(").\n\n")
            if (description.isNotBlank()) append(description.take(400))
        },
        accessLevel = AccessLevel.FREE.name,
    )
}

sealed class YouTubeFeedResult {
    data class Success(val videos: List<YouTubeLiveVideo>, val fromCache: Boolean) : YouTubeFeedResult()
    data object ApiKeyMissing : YouTubeFeedResult()
    data class Error(val message: String) : YouTubeFeedResult()
}

object YouTubeLiveService {
    private const val PREFS_NAME = "alqimma_youtube_live_cache_v1"
    private const val CACHE_TTL_MS = 30L * 60L * 1000L // 30 minutes
    private const val DEFAULT_PLACEHOLDER = "YOUR_YOUTUBE_DATA_API_V3_KEY"

    fun apiKey(): String = runCatching { BuildConfig.YOUTUBE_API_KEY.trim() }.getOrDefault("")

    fun isConfigured(): Boolean {
        val key = apiKey()
        return key.isNotBlank() && key != DEFAULT_PLACEHOLDER && key.length >= 16
    }

    /**
     * Builds a focused Arabic YouTube search query strictly matching the student's
     * education system, grade, track, Baccalaureate specialization, and optional subject.
     */
    fun buildQuery(
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
        subject: String,
    ): String {
        val gradePart = when (system) {
            EducationSystem.BACCALAUREATE -> when (grade) {
                Grade.FIRST -> "الصف الاول الثانوي بكالوريا مصرية"
                Grade.SECOND -> "الصف الثاني الثانوي بكالوريا مصرية ${bacTrack.labelAr}"
                Grade.THIRD -> "الثالث الثانوي بكالوريا مصرية ${bacTrack.labelAr}"
            }
            EducationSystem.THANAWEya -> when (grade) {
                Grade.FIRST -> "الصف الاول الثانوي"
                Grade.SECOND -> "الصف الثاني الثانوي ${track.labelAr}"
                Grade.THIRD -> "الثالث الثانوي ${track.labelAr}"
            }
        }
        val subjectPart = if (subject == "الكل" || subject.isBlank()) "شرح مراجعة" else "شرح $subject"
        return "$subjectPart $gradePart 2026"
    }

    suspend fun fetchVideos(
        context: Context,
        system: EducationSystem,
        grade: Grade,
        track: Track,
        bacTrack: BaccalaureateTrack,
        subject: String = "الكل",
        sortOrder: YouTubeSortOrder = YouTubeSortOrder.MOST_VIEWED,
        forceRefresh: Boolean = false,
        maxResults: Int = 12,
    ): YouTubeFeedResult = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext YouTubeFeedResult.ApiKeyMissing

        val cacheKey = "${system.name}_${grade.name}_${track.name}_${bacTrack.name}_${subject}_${sortOrder.apiValue}"
        if (!forceRefresh) {
            loadCached(context, cacheKey)?.let { cached ->
                return@withContext YouTubeFeedResult.Success(cached, fromCache = true)
            }
        }

        try {
            val key = apiKey()
            val query = buildQuery(system, grade, track, bacTrack, subject)
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val searchUrl = "https://www.googleapis.com/youtube/v3/search" +
                "?part=snippet&type=video&maxResults=$maxResults" +
                "&relevanceLanguage=ar&regionCode=EG&videoEmbeddable=true" +
                "&order=${sortOrder.apiValue}&q=$encodedQuery&key=$key"

            val searchJson = httpGet(searchUrl)
            val ids = parseVideoIdsFromSearch(searchJson)
            if (ids.isEmpty()) {
                return@withContext YouTubeFeedResult.Success(emptyList(), fromCache = false)
            }

            val statsUrl = "https://www.googleapis.com/youtube/v3/videos" +
                "?part=snippet,statistics,contentDetails&id=${ids.joinToString(",")}&key=$key"
            val statsJson = httpGet(statsUrl)
            val videos = parseVideoDetails(
                json = statsJson,
                fallbackSubject = if (subject == "الكل") "منوعات" else subject,
                grade = grade,
                track = track,
                sortOrder = sortOrder,
            )

            saveCache(context, cacheKey, videos)
            YouTubeFeedResult.Success(videos, fromCache = false)
        } catch (t: Throwable) {
            val cached = loadCached(context, cacheKey, ignoreTtl = true)
            if (!cached.isNullOrEmpty()) {
                YouTubeFeedResult.Success(cached, fromCache = true)
            } else {
                YouTubeFeedResult.Error("تعذّر تحديث فيديوهات YouTube حالياً — تحقق من الاتصال بالإنترنت وصلاحية المفتاح.")
            }
        }
    }

    internal fun parseVideoIdsFromSearch(rawJson: String): List<String> {
        val root = JSONObject(rawJson)
        val items = root.optJSONArray("items") ?: return emptyList()
        return buildList {
            for (i in 0 until items.length()) {
                val idObj = items.optJSONObject(i)?.optJSONObject("id") ?: continue
                val vid = idObj.optString("videoId")
                if (vid.isNotBlank()) add(vid)
            }
        }.distinct()
    }

    internal fun parseVideoDetails(
        json: String,
        fallbackSubject: String,
        grade: Grade,
        track: Track,
        sortOrder: YouTubeSortOrder,
    ): List<YouTubeLiveVideo> {
        val root = JSONObject(json)
        val items = root.optJSONArray("items") ?: return emptyList()
        val parsed = buildList {
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val videoId = item.optString("id")
                if (videoId.isBlank()) continue
                val snippet = item.optJSONObject("snippet") ?: continue
                val stats = item.optJSONObject("statistics")
                val content = item.optJSONObject("contentDetails")
                val thumbs = snippet.optJSONObject("thumbnails")
                val thumbUrl = thumbs?.optJSONObject("high")?.optString("url")
                    ?.takeIf { it.startsWith("https://") }
                    ?: thumbs?.optJSONObject("medium")?.optString("url")
                        ?.takeIf { it.startsWith("https://") }
                    ?: "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
                add(
                    YouTubeLiveVideo(
                        videoId = videoId,
                        title = snippet.optString("title"),
                        channelTitle = snippet.optString("channelTitle"),
                        description = snippet.optString("description"),
                        publishedAt = snippet.optString("publishedAt"),
                        thumbnailUrl = thumbUrl,
                        viewCount = stats?.optString("viewCount")?.toLongOrNull() ?: 0L,
                        likeCount = stats?.optString("likeCount")?.toLongOrNull() ?: 0L,
                        durationMinutes = parseIsoDurationMinutes(content?.optString("duration").orEmpty()),
                        subject = fallbackSubject,
                        grade = grade,
                        track = track,
                    )
                )
            }
        }
        return when (sortOrder) {
            YouTubeSortOrder.MOST_VIEWED -> parsed.sortedByDescending { it.viewCount }
            YouTubeSortOrder.LATEST -> parsed.sortedByDescending { it.publishedAt }
        }
    }

    internal fun parseIsoDurationMinutes(iso: String): Long {
        if (iso.isBlank()) return 15L
        val h = Regex("(\\d+)H").find(iso)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val m = Regex("(\\d+)M").find(iso)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val s = Regex("(\\d+)S").find(iso)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val total = h * 60L + m + if (s >= 30L) 1L else 0L
        return total.coerceAtLeast(1L)
    }

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("YouTube API HTTP $code")
            }
            return body
        } finally {
            conn.disconnect()
        }
    }

    private fun saveCache(context: Context, key: String, videos: List<YouTubeLiveVideo>) {
        val arr = JSONArray()
        videos.forEach { v ->
            arr.put(
                JSONObject().apply {
                    put("videoId", v.videoId)
                    put("title", v.title)
                    put("channelTitle", v.channelTitle)
                    put("description", v.description)
                    put("publishedAt", v.publishedAt)
                    put("thumbnailUrl", v.thumbnailUrl)
                    put("viewCount", v.viewCount)
                    put("likeCount", v.likeCount)
                    put("durationMinutes", v.durationMinutes)
                    put("subject", v.subject)
                    put("grade", v.grade.name)
                    put("track", v.track.name)
                }
            )
        }
        val wrapper = JSONObject().apply {
            put("ts", System.currentTimeMillis())
            put("items", arr)
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, wrapper.toString())
            .apply()
    }

    private fun loadCached(
        context: Context,
        key: String,
        ignoreTtl: Boolean = false,
    ): List<YouTubeLiveVideo>? {
        val raw = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(key, null) ?: return null
        return runCatching {
            val wrapper = JSONObject(raw)
            val ts = wrapper.optLong("ts", 0L)
            if (!ignoreTtl && System.currentTimeMillis() - ts > CACHE_TTL_MS) return null
            val arr = wrapper.optJSONArray("items") ?: return null
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        YouTubeLiveVideo(
                            videoId = o.optString("videoId"),
                            title = o.optString("title"),
                            channelTitle = o.optString("channelTitle"),
                            description = o.optString("description"),
                            publishedAt = o.optString("publishedAt"),
                            thumbnailUrl = o.optString("thumbnailUrl"),
                            viewCount = o.optLong("viewCount"),
                            likeCount = o.optLong("likeCount"),
                            durationMinutes = o.optLong("durationMinutes", 15L),
                            subject = o.optString("subject", "منوعات"),
                            grade = Grade.safeParse(o.optString("grade")),
                            track = Track.safeParse(o.optString("track")),
                        )
                    )
                }
            }
        }.getOrNull()
    }
}

fun formatArabicCount(count: Long): String = when {
    count >= 1_000_000L -> {
        val m = count / 100_000L
        "${m / 10}.${m % 10} مليون"
    }
    count >= 1_000L -> {
        val k = count / 1_000L
        "$k ألف"
    }
    else -> count.toString()
}
