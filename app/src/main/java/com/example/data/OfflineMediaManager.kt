package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class OfflineLessonEntry(
    val lessonId: String,
    val title: String,
    val subject: String,
    val teacherName: String,
    val summary: String,
    val unitName: String,
    val durationMinutes: Long,
    val videoUrl: String,
    val hasLocalVideoFile: Boolean,
    val savedAtMs: Long,
)

/**
 * Policy-compliant in-app offline media storage (all saved privately inside app `filesDir` —
 * ZERO storage permissions required, never dumped into public Downloads):
 * 1. Real cached PDF binaries for direct HTTPS `.pdf` and Google Drive links (rendered natively via PdfRenderer).
 * 2. Real private offline `.mp4` video downloads for owner-hosted / direct HTTPS video links (played via VideoView).
 * 3. Full offline study packs (summary + key concepts + notes) for YouTube lessons (YouTube ToS forbids
 *    ripping streams directly from YouTube servers).
 * 4. Persistent low-data ("توفير الباقة") toggle defaulting to ON for Egyptian mobile networks.
 */
object OfflineMediaManager {
    private const val PREFS_NAME = "alqimma_offline_media_v1"
    private const val KEY_DATA_SAVER = "data_saver_enabled"
    private const val KEY_OFFLINE_LESSONS = "offline_lessons_json"
    private const val PDF_DIR = "offline_pdfs"
    private const val VIDEO_DIR = "offline_videos"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safeId(raw: String): String =
        raw.trim().ifBlank { "item" }.replace(Regex("[^A-Za-z0-9_-]"), "_")

    // --- Low-Data Saver Toggle (Default ON to minimize mobile data usage!) ---
    fun isDataSaverEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DATA_SAVER, true)

    fun setDataSaverEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DATA_SAVER, enabled).apply()
    }

    // --- Direct PDF & Google Drive Converter ---
    private val GDRIVE_FILE_REGEX = Regex("drive\\.google\\.com/(?:file/d/|open\\?id=)([A-Za-z0-9_-]{15,})")

    fun resolveDirectPdfDownloadUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (!trimmed.lowercase().startsWith("https://")) return null
        val pathOnly = trimmed.lowercase().substringBefore('?').substringBefore('#')
        if (pathOnly.endsWith(".pdf")) return trimmed
        val match = GDRIVE_FILE_REGEX.find(trimmed)
        val fileId = match?.groupValues?.getOrNull(1)
        if (!fileId.isNullOrBlank()) {
            return "https://drive.google.com/uc?export=download&id=$fileId"
        }
        return null
    }

    fun isDirectVideoUrl(rawUrl: String): Boolean {
        val lower = rawUrl.trim().lowercase()
        if (!lower.startsWith("https://")) return false
        val pathOnly = lower.substringBefore('?').substringBefore('#')
        return pathOnly.endsWith(".mp4") || pathOnly.endsWith(".webm") || pathOnly.endsWith(".m3u8")
    }

    // --- Private App PDF Cache (Zero-Permission, Native PdfRenderer Ready) ---
    fun cachedPdfFile(context: Context, itemId: String): File {
        val dir = File(context.applicationContext.filesDir, PDF_DIR)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "${safeId(itemId)}.pdf")
    }

    fun hasCachedPdf(context: Context, itemId: String): Boolean {
        val f = cachedPdfFile(context, itemId)
        return f.exists() && f.length() > 512L
    }

    suspend fun downloadPdfToAppCache(
        context: Context,
        itemId: String,
        rawUrl: String,
        onProgress: (Float) -> Unit = {},
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val downloadUrl = resolveDirectPdfDownloadUrl(rawUrl)
                ?: throw IllegalArgumentException("الرابط ليس ملف PDF مباشر")
            val target = cachedPdfFile(context, itemId)
            val tmp = File(target.parentFile, "${target.name}.tmp")

            val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 25_000
                setRequestProperty("User-Agent", "AlQimmaApp/1.0")
            }
            try {
                conn.connect()
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("تعذّر تحميل الملف (HTTP $code)")
                }
                val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: -1L
                var readTotal = 0L
                conn.inputStream.use { input ->
                    tmp.outputStream().use { out ->
                        val buf = ByteArray(16 * 1024)
                        var n: Int
                        while (input.read(buf).also { n = it } != -1) {
                            out.write(buf, 0, n)
                            readTotal += n
                            if (totalBytes > 0L) {
                                onProgress((readTotal.toFloat() / totalBytes).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                // Quick PDF magic header sanity check (%PDF)
                val header = tmp.inputStream().use { inp ->
                    val b = ByteArray(4)
                    val got = inp.read(b)
                    if (got == 4) String(b, Charsets.US_ASCII) else ""
                }
                if (!header.startsWith("%PDF")) {
                    tmp.delete()
                    throw IllegalStateException("المحتوى المستلم ليس ملف PDF صالح")
                }
                if (target.exists()) target.delete()
                tmp.renameTo(target)
                onProgress(1f)
                target
            } finally {
                conn.disconnect()
            }
        }
    }

    // --- Private App Video Cache (Direct HTTPS .mp4 only — Play/YouTube Policy Compliant) ---
    fun cachedVideoFile(context: Context, lessonId: String): File {
        val dir = File(context.applicationContext.filesDir, VIDEO_DIR)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "${safeId(lessonId)}.mp4")
    }

    fun hasCachedVideo(context: Context, lessonId: String): Boolean {
        val f = cachedVideoFile(context, lessonId)
        return f.exists() && f.length() > 1024L
    }

    suspend fun downloadDirectVideoToApp(
        context: Context,
        lesson: Lesson,
        onProgress: (Float) -> Unit = {},
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            if (!isDirectVideoUrl(lesson.videoUrl)) {
                throw IllegalArgumentException("هذا الفيديو مستضاف على YouTube ولا يسمح بتنزيل البث مباشرة. تم حفظ ملخصه للمذاكرة أوفلاين داخل التطبيق.")
            }
            val target = cachedVideoFile(context, lesson.id)
            val tmp = File(target.parentFile, "${target.name}.tmp")
            val conn = (URL(lesson.videoUrl.trim()).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 45_000
                setRequestProperty("User-Agent", "AlQimmaApp/1.0")
            }
            try {
                conn.connect()
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("تعذّر تنزيل الفيديو (HTTP $code)")
                }
                val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: -1L
                var readTotal = 0L
                conn.inputStream.use { input ->
                    tmp.outputStream().use { out ->
                        val buf = ByteArray(32 * 1024)
                        var n: Int
                        while (input.read(buf).also { n = it } != -1) {
                            out.write(buf, 0, n)
                            readTotal += n
                            if (totalBytes > 0L) {
                                onProgress((readTotal.toFloat() / totalBytes).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                if (target.exists()) target.delete()
                tmp.renameTo(target)
                saveOfflineLessonPack(context, lesson, hasLocalVideo = true)
                onProgress(1f)
                target
            } finally {
                conn.disconnect()
            }
        }
    }

    // --- Saved In-App Offline Lessons Library (Study Pack + Local Video Flag) ---
    fun listOfflineLessons(context: Context): List<OfflineLessonEntry> {
        val raw = prefs(context).getString(KEY_OFFLINE_LESSONS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = o.optString("lessonId")
                    if (id.isNotBlank()) {
                        add(
                            OfflineLessonEntry(
                                lessonId = id,
                                title = o.optString("title"),
                                subject = o.optString("subject"),
                                teacherName = o.optString("teacherName"),
                                summary = o.optString("summary"),
                                unitName = o.optString("unitName"),
                                durationMinutes = o.optLong("durationMinutes", 30L),
                                videoUrl = o.optString("videoUrl"),
                                hasLocalVideoFile = hasCachedVideo(context, id),
                                savedAtMs = o.optLong("savedAtMs", 0L),
                            )
                        )
                    }
                }
            }.sortedByDescending { it.savedAtMs }
        }.getOrDefault(emptyList())
    }

    fun isLessonSavedOffline(context: Context, lessonId: String): Boolean =
        listOfflineLessons(context).any { it.lessonId == lessonId }

    fun saveOfflineLessonPack(
        context: Context,
        lesson: Lesson,
        hasLocalVideo: Boolean = hasCachedVideo(context, lesson.id),
    ) {
        val existing = listOfflineLessons(context).filterNot { it.lessonId == lesson.id }
        val newEntry = OfflineLessonEntry(
            lessonId = lesson.id,
            title = lesson.title,
            subject = lesson.subject,
            teacherName = lesson.teacherName,
            summary = lesson.summary,
            unitName = lesson.unitName,
            durationMinutes = lesson.durationMinutes,
            videoUrl = lesson.videoUrl,
            hasLocalVideoFile = hasLocalVideo,
            savedAtMs = System.currentTimeMillis(),
        )
        val arr = JSONArray()
        (listOf(newEntry) + existing).take(100).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("lessonId", e.lessonId)
                    put("title", e.title)
                    put("subject", e.subject)
                    put("teacherName", e.teacherName)
                    put("summary", e.summary)
                    put("unitName", e.unitName)
                    put("durationMinutes", e.durationMinutes)
                    put("videoUrl", e.videoUrl)
                    put("savedAtMs", e.savedAtMs)
                }
            )
        }
        prefs(context).edit().putString(KEY_OFFLINE_LESSONS, arr.toString()).apply()
    }

    fun removeOfflineLesson(context: Context, lessonId: String) {
        val remaining = listOfflineLessons(context).filterNot { it.lessonId == lessonId }
        val arr = JSONArray()
        remaining.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("lessonId", e.lessonId)
                    put("title", e.title)
                    put("subject", e.subject)
                    put("teacherName", e.teacherName)
                    put("summary", e.summary)
                    put("unitName", e.unitName)
                    put("durationMinutes", e.durationMinutes)
                    put("videoUrl", e.videoUrl)
                    put("savedAtMs", e.savedAtMs)
                }
            )
        }
        prefs(context).edit().putString(KEY_OFFLINE_LESSONS, arr.toString()).apply()
        runCatching { cachedVideoFile(context, lessonId).delete() }
    }

    fun totalOfflineStorageLabel(context: Context): String {
        val pdfBytes = File(context.applicationContext.filesDir, PDF_DIR)
            .walkTopDown().filter { it.isFile }.sumOf { it.length() }
        val vidBytes = File(context.applicationContext.filesDir, VIDEO_DIR)
            .walkTopDown().filter { it.isFile }.sumOf { it.length() }
        val totalMb = (pdfBytes + vidBytes) / (1024.0 * 1024.0)
        return if (totalMb < 1.0) "${((pdfBytes + vidBytes) / 1024L).coerceAtLeast(0L)} KB"
        else "%.1f MB".format(totalMb)
    }
}
