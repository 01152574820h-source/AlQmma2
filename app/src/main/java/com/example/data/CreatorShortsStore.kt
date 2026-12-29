package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class ShortSubmissionStatus(val labelAr: String) {
    PENDING("قيد المراجعة"),
    APPROVED("مقبول ومنشور"),
    REJECTED("مرفوض"),
    ;

    companion object {
        fun fromRaw(raw: String?): ShortSubmissionStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

data class ShortSubmission(
    val id: String = UUID.randomUUID().toString(),
    val creatorId: String = "",
    val creatorName: String = "",
    val creatorUsername: String = "",
    val title: String = "",
    val subject: String = "عام",
    val grade: GradeScope = GradeScope.ALL,
    val durationSec: Int = 60,
    val keyTakeaway: String = "",
    val videoUrl: String = "",
    val bioNote: String = "",
    val status: ShortSubmissionStatus = ShortSubmissionStatus.PENDING,
    val ownerNote: String = "",
    val isVipOnly: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

/**
 * Persistent Creator Submission & Reels VIP Registry.
 * Works immediately for ALL account types (Google, Email/Password, and Owner @Hamo).
 * Zero fake/placeholder submissions are seeded; only real user applications are stored.
 */
object CreatorShortsStore {
    private const val PREFS_NAME = "alqimma_creator_reels_v1"
    private const val KEY_SUBMISSIONS = "submissions_json"
    private const val KEY_VERIFIED_CREATORS = "verified_creators_json"
    private const val KEY_VIP_REEL_IDS = "vip_reel_ids_json"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safeKey(raw: String): String =
        raw.trim().lowercase().ifBlank { "guest" }

    fun listAllSubmissions(context: Context): List<ShortSubmission> {
        val raw = prefs(context).getString(KEY_SUBMISSIONS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(obj.toSubmission())
                }
            }.sortedByDescending { it.createdAtMs }
        }.getOrDefault(emptyList())
    }

    fun listMySubmissions(context: Context, accountKey: String): List<ShortSubmission> {
        val key = safeKey(accountKey)
        return listAllSubmissions(context).filter {
            safeKey(it.creatorId) == key || safeKey(it.creatorUsername) == key
        }
    }

    fun pendingCount(context: Context): Int =
        listAllSubmissions(context).count { it.status == ShortSubmissionStatus.PENDING }

    fun submitShort(
        context: Context,
        creatorId: String,
        creatorName: String,
        creatorUsername: String,
        title: String,
        subject: String,
        grade: GradeScope,
        durationSec: Int,
        keyTakeaway: String,
        videoUrl: String,
        bioNote: String,
    ): Result<ShortSubmission> {
        val cleanTitle = title.trim()
        val cleanTakeaway = keyTakeaway.trim()
        val cleanUrl = videoUrl.trim()
        if (cleanTitle.length < 4) {
            return Result.failure(IllegalArgumentException("اكتب عنواناً واضحاً للمقطع (4 أحرف على الأقل)"))
        }
        if (cleanTakeaway.length < 8) {
            return Result.failure(IllegalArgumentException("اكتب خلاصة تعليمية مفيدة للمقطع"))
        }
        if (cleanUrl.isNotBlank() && !MediaUrlHelper.isSafeHttpsUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("يجب أن يبدأ رابط الفيديو بـ https:// فقط"))
        }

        val item = ShortSubmission(
            id = "sub_${UUID.randomUUID().toString().take(12)}",
            creatorId = creatorId.ifBlank { creatorUsername },
            creatorName = creatorName.trim().ifBlank { "صانع محتوى القمة" },
            creatorUsername = creatorUsername.trim().removePrefix("@").ifBlank { "creator" },
            title = cleanTitle,
            subject = subject.trim().ifBlank { "عام" },
            grade = grade,
            durationSec = durationSec.coerceIn(15, 300),
            keyTakeaway = cleanTakeaway,
            videoUrl = cleanUrl,
            bioNote = bioNote.trim(),
            status = ShortSubmissionStatus.PENDING,
            createdAtMs = System.currentTimeMillis(),
        )
        val updated = listOf(item) + listAllSubmissions(context)
        saveSubmissions(context, updated)
        return Result.success(item)
    }

    /**
     * Approves a creator's submission, verifies them as a creator, marks VIP status if requested,
     * and returns the live [StudyShort] object ready for the Reels feed (and optional Firestore publish).
     */
    fun approveSubmission(
        context: Context,
        submissionId: String,
        ownerNote: String = "تمت الموافقة والنشر في ريلز القمة",
        isVipOnly: Boolean = false,
    ): StudyShort? {
        val current = listAllSubmissions(context).toMutableList()
        val idx = current.indexOfFirst { it.id == submissionId }
        if (idx < 0) return null
        val approved = current[idx].copy(
            status = ShortSubmissionStatus.APPROVED,
            ownerNote = ownerNote.trim(),
            isVipOnly = isVipOnly,
        )
        current[idx] = approved
        saveSubmissions(context, current)

        // Mark creator verified
        val verified = getVerifiedCreators(context).toMutableSet()
        verified.add(safeKey(approved.creatorId))
        verified.add(safeKey(approved.creatorUsername))
        prefs(context).edit()
            .putString(KEY_VERIFIED_CREATORS, JSONArray(verified.toList()).toString())
            .apply()

        val shortId = "reel_${approved.id}"
        if (isVipOnly) {
            setVipReel(context, shortId, true)
        }
        return approved.toStudyShort(shortId)
    }

    fun rejectSubmission(
        context: Context,
        submissionId: String,
        ownerNote: String,
    ): Boolean {
        val current = listAllSubmissions(context).toMutableList()
        val idx = current.indexOfFirst { it.id == submissionId }
        if (idx < 0) return false
        current[idx] = current[idx].copy(
            status = ShortSubmissionStatus.REJECTED,
            ownerNote = ownerNote.trim().ifBlank { "يرجى مراجعة جودة الشرح والرابط والمحاولة مجدداً" },
        )
        saveSubmissions(context, current)
        return true
    }

    fun listPublishedCreatorShorts(context: Context): List<StudyShort> =
        listAllSubmissions(context)
            .filter { it.status == ShortSubmissionStatus.APPROVED }
            .map { it.toStudyShort("reel_${it.id}") }

    fun isVerifiedCreator(context: Context, accountKey: String): Boolean {
        val key = safeKey(accountKey)
        return getVerifiedCreators(context).contains(key)
    }

    private fun getVerifiedCreators(context: Context): Set<String> =
        readStringSet(context, KEY_VERIFIED_CREATORS)

    fun isVipReel(context: Context, shortId: String): Boolean =
        readStringSet(context, KEY_VIP_REEL_IDS).contains(shortId)

    fun getVipReelIds(context: Context): Set<String> =
        readStringSet(context, KEY_VIP_REEL_IDS)

    fun setVipReel(context: Context, shortId: String, isVip: Boolean) {
        val set = readStringSet(context, KEY_VIP_REEL_IDS).toMutableSet()
        if (isVip) set.add(shortId) else set.remove(shortId)
        prefs(context).edit().putString(KEY_VIP_REEL_IDS, JSONArray(set.toList()).toString()).apply()
    }

    private fun saveSubmissions(context: Context, list: List<ShortSubmission>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs(context).edit().putString(KEY_SUBMISSIONS, arr.toString()).apply()
    }

    private fun readStringSet(context: Context, key: String): Set<String> {
        val raw = prefs(context).getString(key, null) ?: return emptySet()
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

    private fun ShortSubmission.toStudyShort(shortId: String): StudyShort = StudyShort(
        id = shortId,
        title = title,
        subject = subject,
        grade = grade.name,
        teacherName = creatorName,
        durationSec = durationSec.toLong(),
        keyTakeaway = keyTakeaway,
        youtubeUrl = videoUrl,
        likesCount = 12L,
    )

    private fun ShortSubmission.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("creatorId", creatorId)
        put("creatorName", creatorName)
        put("creatorUsername", creatorUsername)
        put("title", title)
        put("subject", subject)
        put("grade", grade.name)
        put("durationSec", durationSec)
        put("keyTakeaway", keyTakeaway)
        put("videoUrl", videoUrl)
        put("bioNote", bioNote)
        put("status", status.name)
        put("ownerNote", ownerNote)
        put("isVipOnly", isVipOnly)
        put("createdAtMs", createdAtMs)
    }

    private fun JSONObject.toSubmission(): ShortSubmission = ShortSubmission(
        id = optString("id", UUID.randomUUID().toString()),
        creatorId = optString("creatorId"),
        creatorName = optString("creatorName"),
        creatorUsername = optString("creatorUsername"),
        title = optString("title"),
        subject = optString("subject", "عام"),
        grade = GradeScope.entries.firstOrNull { it.name == optString("grade") } ?: GradeScope.ALL,
        durationSec = optInt("durationSec", 60),
        keyTakeaway = optString("keyTakeaway"),
        videoUrl = optString("videoUrl"),
        bioNote = optString("bioNote"),
        status = ShortSubmissionStatus.fromRaw(optString("status")),
        ownerNote = optString("ownerNote"),
        isVipOnly = optBoolean("isVipOnly", false),
        createdAtMs = optLong("createdAtMs", System.currentTimeMillis()),
    )
}
