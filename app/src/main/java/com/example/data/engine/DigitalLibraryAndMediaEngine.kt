package com.example.data.engine

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class LibraryItemCategory(val labelAr: String) {
    BOOK("كتاب"),
    NOTE("مذكرة"),
    PDF("ملف PDF"),
    WORKSHEET("ورقة عمل"),
    SUMMARY("ملخص"),
    LECTURE_ATTACHMENT("مرفق محاضرة"),
}

enum class VideoQualityPref(
    val labelAr: String,
    val youtubeVq: String,
    val shortLabelAr: String,
) {
    AUTO("تلقائية حسب الشبكة", "auto", "تلقائي"),
    LOW_240P("موفرة جداً (240p)", "small", "240p"),
    LOW_DATA_360P("توفير البيانات (360p)", "medium", "360p"),
    BALANCED_480P("متوازنة (480p)", "large", "480p"),
    HD_720P("جودة عالية (720p)", "hd720", "720p"),
    FULL_HD_1080P("فائقة الوضوح (1080p)", "hd1080", "1080p"),
}

data class VideoTelemetryEvent(
    val lessonId: String,
    val networkType: String,
    val eventType: String, // PLAY_START | BUFFERING | ERROR | COMPLETE
    val detail: String = "",
    val timestampMs: Long = System.currentTimeMillis(),
)

data class VideoHealthSummary(
    val totalEvents: Int,
    val bufferingCount: Int,
    val errorCount: Int,
    val completionsCount: Int,
    val recommendedQuality: VideoQualityPref,
    val diagnosisAr: String,
)

/**
 * Digital Learning Library state store + Advanced Video Player preferences & telemetry.
 * Supports favorites, recent files, last-read page, PDF corruption detection,
 * preferred video quality, playback speed, watch-later queue, and network-aware diagnostics.
 */
object DigitalLibraryAndMediaEngine {
    private const val PREFS_NAME = "alqimma_library_media_v1"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safe(raw: String) = raw.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")

    // ---- Digital Library Category Classifier ----

    fun classifyLibraryTitle(title: String): LibraryItemCategory {
        val norm = GlobalSearchEngine.normalizeArabic(title)
        return when {
            norm.contains("كتاب") -> LibraryItemCategory.BOOK
            norm.contains("ورق") || norm.contains("تدريب") || norm.contains("شيت") -> LibraryItemCategory.WORKSHEET
            norm.contains("ملخص") || norm.contains("مراجع") -> LibraryItemCategory.SUMMARY
            norm.contains("مرفق") || norm.contains("محاضر") -> LibraryItemCategory.LECTURE_ATTACHMENT
            norm.contains("مذكر") || norm.contains("ملزم") -> LibraryItemCategory.NOTE
            else -> LibraryItemCategory.PDF
        }
    }

    // ---- Library Favorites, Recent Files, Last Read Page ----

    fun toggleFavoriteFile(context: Context, accountKey: String, fileId: String): Set<String> {
        val key = "fav_files_${safe(accountKey)}"
        val current = loadStringSet(context, key).toMutableSet()
        if (!current.add(fileId)) current.remove(fileId)
        saveStringSet(context, key, current)
        return current
    }

    fun loadFavoriteFiles(context: Context, accountKey: String): Set<String> =
        loadStringSet(context, "fav_files_${safe(accountKey)}")

    fun recordRecentFile(context: Context, accountKey: String, fileId: String): List<String> {
        val key = "recent_files_${safe(accountKey)}"
        val updated = (listOf(fileId) + loadStringList(context, key).filterNot { it == fileId }).take(20)
        prefs(context).edit().putString(key, JSONArray(updated).toString()).apply()
        return updated
    }

    fun loadRecentFiles(context: Context, accountKey: String): List<String> =
        loadStringList(context, "recent_files_${safe(accountKey)}")

    fun saveLastReadPage(context: Context, accountKey: String, fileId: String, page: Int) {
        prefs(context).edit()
            .putInt("page_${safe(accountKey)}_${safe(fileId)}", page.coerceAtLeast(1))
            .apply()
    }

    fun loadLastReadPage(context: Context, accountKey: String, fileId: String): Int =
        prefs(context).getInt("page_${safe(accountKey)}_${safe(fileId)}", 1)

    /**
     * Validates a downloaded PDF file on disk for zero-byte truncation or missing `%PDF` header.
     */
    fun isDownloadedPdfHealthy(file: File): Boolean {
        if (!file.exists() || !file.isFile || file.length() < 64L) return false
        return runCatching {
            file.inputStream().use { input ->
                val header = ByteArray(5)
                val read = input.read(header)
                read >= 4 && String(header, 0, read, Charsets.US_ASCII).startsWith("%PDF")
            }
        }.getOrDefault(false)
    }

    // ---- Video Preferences & Watch-Later Queue ----

    fun savePreferredQuality(context: Context, accountKey: String, quality: VideoQualityPref) {
        prefs(context).edit().putString("vq_${safe(accountKey)}", quality.name).apply()
    }

    fun loadPreferredQuality(context: Context, accountKey: String): VideoQualityPref {
        val raw = prefs(context).getString("vq_${safe(accountKey)}", VideoQualityPref.AUTO.name)
        return VideoQualityPref.entries.firstOrNull { it.name == raw } ?: VideoQualityPref.AUTO
    }

    fun saveDataSaverEnabled(context: Context, accountKey: String, enabled: Boolean) {
        prefs(context).edit().putBoolean("datasaver_${safe(accountKey)}", enabled).apply()
    }

    fun isDataSaverEnabled(context: Context, accountKey: String): Boolean =
        prefs(context).getBoolean("datasaver_${safe(accountKey)}", true)

    fun savePlaybackSpeed(context: Context, accountKey: String, speed: Float) {
        prefs(context).edit().putFloat("speed_${safe(accountKey)}", speed.coerceIn(0.5f, 2.5f)).apply()
    }

    fun loadPlaybackSpeed(context: Context, accountKey: String): Float =
        prefs(context).getFloat("speed_${safe(accountKey)}", 1.0f)

    fun saveLessonResumePositionSec(context: Context, accountKey: String, lessonId: String, sec: Long) {
        prefs(context).edit()
            .putLong("resume_${safe(accountKey)}_${safe(lessonId)}", sec.coerceAtLeast(0L))
            .apply()
    }

    fun loadLessonResumePositionSec(context: Context, accountKey: String, lessonId: String): Long =
        prefs(context).getLong("resume_${safe(accountKey)}_${safe(lessonId)}", 0L)

    fun toggleWatchLater(context: Context, accountKey: String, lessonId: String): Set<String> {
        val key = "watch_later_${safe(accountKey)}"
        val current = loadStringSet(context, key).toMutableSet()
        if (!current.add(lessonId)) current.remove(lessonId)
        saveStringSet(context, key, current)
        return current
    }

    fun loadWatchLater(context: Context, accountKey: String): Set<String> =
        loadStringSet(context, "watch_later_${safe(accountKey)}")

    // ---- Video Experience Telemetry & Adaptive Quality Recommendation ----

    fun recordVideoTelemetry(context: Context, event: VideoTelemetryEvent) {
        val key = "video_telemetry_log"
        val current = loadTelemetry(context).toMutableList()
        current.add(0, event)
        val trimmed = current.take(100)
        val arr = JSONArray()
        trimmed.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("lessonId", e.lessonId)
                    put("networkType", e.networkType)
                    put("eventType", e.eventType)
                    put("detail", e.detail)
                    put("timestampMs", e.timestampMs)
                }
            )
        }
        prefs(context).edit().putString(key, arr.toString()).apply()
    }

    fun loadTelemetry(context: Context): List<VideoTelemetryEvent> {
        val raw = prefs(context).getString("video_telemetry_log", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        VideoTelemetryEvent(
                            lessonId = o.optString("lessonId"),
                            networkType = o.optString("networkType"),
                            eventType = o.optString("eventType"),
                            detail = o.optString("detail"),
                            timestampMs = o.optLong("timestampMs"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun summarizeVideoHealth(
        events: List<VideoTelemetryEvent>,
        currentNetwork: NetworkStatusKind,
    ): VideoHealthSummary {
        val buffering = events.count { it.eventType == "BUFFERING" }
        val errors = events.count { it.eventType == "ERROR" }
        val completions = events.count { it.eventType == "COMPLETE" }
        val recommended = when {
            currentNetwork == NetworkStatusKind.OFFLINE -> VideoQualityPref.LOW_DATA_360P
            currentNetwork == NetworkStatusKind.CELLULAR_METERED || buffering >= 3 -> VideoQualityPref.LOW_DATA_360P
            currentNetwork == NetworkStatusKind.CELLULAR -> VideoQualityPref.BALANCED_480P
            else -> VideoQualityPref.HD_720P
        }
        val diagnosis = when {
            errors >= 2 -> "رُصدت $errors أعطال تشغيل — تحقق من جودة الشبكة أو صلاحية الرابط."
            buffering >= 3 -> "تقطّع متكرر ($buffering مرات) — يُنصح بتفعيل توفير البيانات (360p)."
            currentNetwork == NetworkStatusKind.OFFLINE -> "لا يوجد اتصال — استخدم المحاضرات المحمّلة محلياً."
            events.isEmpty() -> "لا توجد أحداث تشغيل مسجلة بعد."
            else -> "أداء المشغل مستقر ($completions مشاهدة مكتملة)."
        }
        return VideoHealthSummary(
            totalEvents = events.size,
            bufferingCount = buffering,
            errorCount = errors,
            completionsCount = completions,
            recommendedQuality = recommended,
            diagnosisAr = diagnosis,
        )
    }

    private fun loadStringSet(context: Context, key: String): Set<String> =
        loadStringList(context, key).toSet()

    private fun loadStringList(context: Context, key: String): List<String> {
        val raw = prefs(context).getString(key, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList { for (i in 0 until arr.length()) add(arr.optString(i)) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun saveStringSet(context: Context, key: String, set: Set<String>) {
        prefs(context).edit().putString(key, JSONArray(set.toList()).toString()).apply()
    }
}
