package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LibraryItem
import com.example.data.MediaUrlHelper
import com.example.data.WatchAndDownloadStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WatchAndDownloadStoreTest {

    private fun ctx(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun extractsYouTubeIdsAndEmbedUrlsForAllFormats() {
        val watchUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=12s"
        val shortUrl = "https://youtu.be/abcDEF_1234"
        val shortsUrl = "https://www.youtube.com/shorts/Zxy987-6543"
        val channelUrl = "https://www.youtube.com/@Mr.MohamedEldeeb"

        assertEquals("dQw4w9WgXcQ", MediaUrlHelper.extractYouTubeVideoId(watchUrl))
        assertEquals("abcDEF_1234", MediaUrlHelper.extractYouTubeVideoId(shortUrl))
        assertEquals("Zxy987-6543", MediaUrlHelper.extractYouTubeVideoId(shortsUrl))
        assertNull(MediaUrlHelper.extractYouTubeVideoId(channelUrl))

        val embed = MediaUrlHelper.extractYouTubeEmbedUrl(shortsUrl, loop = true)
        assertNotNull(embed)
        assertTrue(embed!!.startsWith("https://www.youtube.com/embed/Zxy987-6543"))
        assertTrue(embed.contains("playsinline=1"))
        assertTrue(embed.contains("loop=1"))
        assertTrue(embed.contains("origin=https://www.youtube.com"))
        assertTrue(embed.contains("vq=medium"))

        assertEquals(
            "https://i.ytimg.com/vi/dQw4w9WgXcQ/mqdefault.jpg",
            MediaUrlHelper.extractYouTubeThumbnailUrl(watchUrl, lowData = true),
        )
        assertEquals(
            "https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg",
            MediaUrlHelper.extractYouTubeThumbnailUrl(watchUrl, lowData = false),
        )
    }

    @Test
    fun detectsDirectHttpsPdfUrlsAndBuildsViewerUrl() {
        assertTrue(MediaUrlHelper.isDirectPdfUrl("https://example.com/physics_ch1.pdf"))
        assertTrue(MediaUrlHelper.isDirectPdfUrl("https://example.com/notes.PDF?download=1"))
        assertFalse(MediaUrlHelper.isDirectPdfUrl("http://insecure.example.com/notes.pdf"))
        assertFalse(MediaUrlHelper.isDirectPdfUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))

        val viewer = MediaUrlHelper.buildGooglePdfViewerUrl("https://example.com/ch1.pdf")
        assertNotNull(viewer)
        assertTrue(viewer!!.startsWith("https://docs.google.com/gview?embedded=true&url="))
    }

    @Test
    fun autoWatchTrackingAwardsOnceAfterThreshold() {
        val context = ctx()
        val acct = "test_watch_acct_1"
        val lessonId = "lesson_phys_1"

        assertFalse(WatchAndDownloadStore.isLessonWatched(context, lessonId, acct))

        // 10 seconds is below the 15s auto-complete threshold
        assertFalse(WatchAndDownloadStore.recordWatchTick(context, lessonId, 10L, acct))
        assertFalse(WatchAndDownloadStore.isLessonWatched(context, lessonId, acct))
        assertEquals(10L, WatchAndDownloadStore.getLessonWatchedSeconds(context, lessonId, acct))

        // Crossing 15s returns true ONCE
        assertTrue(WatchAndDownloadStore.recordWatchTick(context, lessonId, 6L, acct))
        assertTrue(WatchAndDownloadStore.isLessonWatched(context, lessonId, acct))
        assertEquals(lessonId, WatchAndDownloadStore.getLastWatchedLessonId(context, acct))

        // Subsequent ticks keep counting time, without double-awarding completion
        assertFalse(WatchAndDownloadStore.recordWatchTick(context, lessonId, 50L, acct))
        assertEquals(66L, WatchAndDownloadStore.getLessonWatchedSeconds(context, lessonId, acct))
        assertEquals(1L, WatchAndDownloadStore.getTotalWatchedMinutes(context, acct))
    }

    @Test
    fun offlineStudySheetSavesAndLoadsZeroPermission() {
        val context = ctx()
        val item = LibraryItem(
            id = "lib_offline_test_1",
            title = "ملخص الفيزياء — الفصل الأول",
            subject = "الفيزياء",
            teacherName = "أ. محمود مجدي",
            pagesCount = 12L,
            description = "قانون أوم للدائرة المغلقة وتوزيع الجهد والتيار.",
        )

        val saveResult = WatchAndDownloadStore.saveStudySheetOffline(context, item)
        assertTrue(saveResult.isSuccess)
        assertTrue(WatchAndDownloadStore.isLibrarySavedOffline(context, item.id))

        val loaded = WatchAndDownloadStore.loadOfflineStudySheet(context, item.id)
        assertNotNull(loaded)
        assertTrue(loaded!!.contains("قانون أوم"))
    }
}
