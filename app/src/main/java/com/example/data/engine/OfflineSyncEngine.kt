package com.example.data.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.PlanTier
import com.example.data.UserProfile
import com.example.data.UserRole
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class NetworkStatusKind(val labelAr: String, val isOnline: Boolean) {
    WIFI("متصل عبر Wi-Fi", true),
    CELLULAR("متصل ببيانات الهاتف", true),
    CELLULAR_METERED("شبكة محدودة البيانات", true),
    OFFLINE("غير متصل بالإنترنت", false),
}

enum class SyncOperationType {
    LESSON_COMPLETED,
    TASK_TOGGLED,
    EXAM_ATTEMPT_RECORDED,
    LIBRARY_PAGE_SAVED,
}

data class SyncQueueItem(
    val id: String = UUID.randomUUID().toString(),
    val accountKey: String,
    val type: SyncOperationType,
    val entityId: String,
    val payloadJson: String,
    val clientTimestampMs: Long = System.currentTimeMillis(),
    val retryCount: Int = 0,
)

data class OfflineCapabilityRow(
    val featureAr: String,
    val worksOffline: Boolean,
    val detailAr: String,
)

/**
 * Offline-First Connectivity, Capability Matrix, Cache & Conflict-Resolving Sync Engine.
 * Clearly distinguishes offline-capable features from online-required services and
 * strictly enforces subscription expiry rules even when offline.
 */
object OfflineSyncEngine {
    private const val PREFS_NAME = "alqimma_offline_sync_v1"

    val CAPABILITY_MATRIX: List<OfflineCapabilityRow> = listOf(
        OfflineCapabilityRow("الدروس والمذكرات المحمّلة محلياً", true, "تعمل كاملة بدون إنترنت طالما الاشتراك سارٍ."),
        OfflineCapabilityRow("بنك الأخطاء وملاحظات الفيديو", true, "تُحفظ محلياً وتُحدّث تلقائياً."),
        OfflineCapabilityRow("مسودات الامتحانات قيد الحل", true, "لا يضيع تقدمك عند انقطاع الاتصال المؤقت."),
        OfflineCapabilityRow("مخطط المهام ومؤقت بومودورو", true, "تُزامن التعديلات فور عودة الإنترنت."),
        OfflineCapabilityRow("بث فيديوهات YouTube المباشر", false, "يتطلب اتصالاً فعلياً بالإنترنت."),
        OfflineCapabilityRow("المعلم الذكي نِبراس (RAG)", false, "يتطلب اتصالاً لإنشاء إجابات ذكية جديدة."),
        OfflineCapabilityRow("تسجيل Google والمزامنة السحابية", false, "تتطلب اتصالاً للتحقق من الجلسة."),
    )

    fun detectNetworkStatus(context: Context): NetworkStatusKind {
        return runCatching {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return NetworkStatusKind.OFFLINE
            val network = cm.activeNetwork ?: return NetworkStatusKind.OFFLINE
            val caps = cm.getNetworkCapabilities(network) ?: return NetworkStatusKind.OFFLINE
            if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return NetworkStatusKind.OFFLINE
            }
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkStatusKind.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) && cm.isActiveNetworkMetered ->
                    NetworkStatusKind.CELLULAR_METERED
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkStatusKind.CELLULAR
                else -> NetworkStatusKind.WIFI
            }
        }.getOrDefault(NetworkStatusKind.OFFLINE)
    }

    /** Respects subscription expiration timestamps even in offline mode. */
    fun canAccessCachedProContent(profile: UserProfile?, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (profile == null) return false
        if (profile.roleEnum == UserRole.ADMIN || profile.roleEnum == UserRole.TEACHER) return true
        if (profile.planEnum == PlanTier.FREE) return false
        val expiry = profile.subscriptionExpiresAt?.toDate()?.time
        return expiry == null || expiry > nowMs
    }

    // ---- Conflict-Resolving Offline Sync Queue ----

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun queueKey(accountKey: String) =
        "queue_${accountKey.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")}"

    fun enqueueOperation(context: Context, item: SyncQueueItem): List<SyncQueueItem> {
        val current = loadPendingOperations(context, item.accountKey).toMutableList()
        // Conflict resolution: for same (type, entityId), keep latest clientTimestampMs
        val existingIdx = current.indexOfFirst { it.type == item.type && it.entityId == item.entityId }
        if (existingIdx >= 0) {
            val existing = current[existingIdx]
            if (item.clientTimestampMs >= existing.clientTimestampMs) {
                current[existingIdx] = item
            }
        } else {
            current.add(item)
        }
        saveQueue(context, item.accountKey, current)
        return current
    }

    fun resolveConflict(localItem: SyncQueueItem, remoteTimestampMs: Long): Boolean {
        // Monotonic completion flags never regress; state toggles use latest-timestamp-wins.
        return when (localItem.type) {
            SyncOperationType.LESSON_COMPLETED,
            SyncOperationType.EXAM_ATTEMPT_RECORDED -> true
            SyncOperationType.TASK_TOGGLED,
            SyncOperationType.LIBRARY_PAGE_SAVED -> localItem.clientTimestampMs >= remoteTimestampMs
        }
    }

    fun loadPendingOperations(context: Context, accountKey: String): List<SyncQueueItem> {
        val raw = prefs(context).getString(queueKey(accountKey), null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val type = SyncOperationType.entries.firstOrNull { it.name == o.optString("type") }
                        ?: continue
                    add(
                        SyncQueueItem(
                            id = o.optString("id"),
                            accountKey = o.optString("accountKey"),
                            type = type,
                            entityId = o.optString("entityId"),
                            payloadJson = o.optString("payloadJson"),
                            clientTimestampMs = o.optLong("clientTimestampMs"),
                            retryCount = o.optInt("retryCount"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun markOperationsSynced(context: Context, accountKey: String, syncedIds: Set<String>): List<SyncQueueItem> {
        val remaining = loadPendingOperations(context, accountKey).filterNot { it.id in syncedIds }
        saveQueue(context, accountKey, remaining)
        prefs(context).edit().putLong("last_sync_${accountKey.replace(Regex("[^A-Za-z0-9_-]"), "_")}", System.currentTimeMillis()).apply()
        return remaining
    }

    fun lastSyncedAtMs(context: Context, accountKey: String): Long =
        prefs(context).getLong("last_sync_${accountKey.replace(Regex("[^A-Za-z0-9_-]"), "_")}", 0L)

    private fun saveQueue(context: Context, accountKey: String, list: List<SyncQueueItem>) {
        val arr = JSONArray()
        list.take(200).forEach { i ->
            arr.put(
                JSONObject().apply {
                    put("id", i.id)
                    put("accountKey", i.accountKey)
                    put("type", i.type.name)
                    put("entityId", i.entityId)
                    put("payloadJson", i.payloadJson)
                    put("clientTimestampMs", i.clientTimestampMs)
                    put("retryCount", i.retryCount)
                }
            )
        }
        prefs(context).edit().putString(queueKey(accountKey), arr.toString()).apply()
    }
}
