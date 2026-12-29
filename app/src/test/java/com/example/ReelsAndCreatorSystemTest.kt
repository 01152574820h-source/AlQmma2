package com.example

import android.app.Application
import com.example.data.CreatorShortsStore
import com.example.data.GradeScope
import com.example.data.MediaUrlHelper
import com.example.data.ReelSourceType
import com.example.data.ShortSubmissionStatus
import com.example.data.WatchAndDownloadStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [36])
class ReelsAndCreatorSystemTest {

    @Test
    fun detectReelSource_identifiesYouTubeTikTokDirectAndUnsupported() {
        assertEquals(
            ReelSourceType.YOUTUBE,
            MediaUrlHelper.detectReelSource("https://www.youtube.com/shorts/dQw4w9WgXcQ"),
        )
        assertEquals(
            ReelSourceType.TIKTOK,
            MediaUrlHelper.detectReelSource("https://www.tiktok.com/@teacher_eg/video/7345678901234567890"),
        )
        assertEquals(
            ReelSourceType.DIRECT_VIDEO,
            MediaUrlHelper.detectReelSource("https://cdn.example.com/lessons/physics_clip.mp4"),
        )
        assertEquals(
            ReelSourceType.UNSUPPORTED,
            MediaUrlHelper.detectReelSource("http://insecure.example.com/video.mp4"),
        )
        assertEquals(
            ReelSourceType.UNSUPPORTED,
            MediaUrlHelper.detectReelSource("https://example.com/article"),
        )
    }

    @Test
    fun extractTikTokVideoId_and_buildIframeHtml() {
        val url = "https://www.tiktok.com/@alqimma/video/7398765432109876543?is_from_webapp=1"
        assertEquals("7398765432109876543", MediaUrlHelper.extractTikTokVideoId(url))
        val html = MediaUrlHelper.buildTikTokIframeHtml(url, autoplay = true, loop = true)
        assertNotNull(html)
        assertTrue(html!!.contains("https://www.tiktok.com/embed/v2/7398765432109876543"))
        assertTrue(html.contains("autoplay=1"))
        assertNull(MediaUrlHelper.extractTikTokVideoId("http://www.tiktok.com/@a/video/7398765432109876543"))
    }

    @Test
    fun creatorShortsStore_submitApproveRejectAndVerifyWorkflow() {
        val ctx = RuntimeEnvironment.getApplication()

        // Validation rejects unsafe http URL
        val badResult = CreatorShortsStore.submitShort(
            context = ctx,
            creatorId = "stu_1",
            creatorName = "أحمد",
            creatorUsername = "ahmed_eg",
            title = "قانون أوم",
            subject = "الفيزياء",
            grade = GradeScope.THIRD,
            durationSec = 45,
            keyTakeaway = "الفرق بين الجهد والتيار ببساطة شديدة",
            videoUrl = "http://insecure.site/clip.mp4",
            bioNote = "طالب متفوق",
        )
        assertTrue(badResult.isFailure)

        // Valid submission -> PENDING
        val sub = CreatorShortsStore.submitShort(
            context = ctx,
            creatorId = "stu_1",
            creatorName = "أحمد محمد",
            creatorUsername = "ahmed_eg",
            title = "سر حل مسائل كيرشوف",
            subject = "الفيزياء",
            grade = GradeScope.THIRD,
            durationSec = 55,
            keyTakeaway = "رتب المعادلات الثلاثة بإشارات واضحة لتضمن الدرجة النهائية",
            videoUrl = "https://www.tiktok.com/@ahmed/video/7398765432109876543",
            bioNote = "شرح مبسط لثانوية عامة",
        ).getOrThrow()
        assertEquals(ShortSubmissionStatus.PENDING, sub.status)
        assertFalse(CreatorShortsStore.isVerifiedCreator(ctx, "stu_1"))

        // Approve as VIP reel -> creator becomes verified & reel appears in published list
        val published = CreatorShortsStore.approveSubmission(ctx, sub.id, isVipOnly = true)
        assertNotNull(published)
        assertTrue(CreatorShortsStore.isVerifiedCreator(ctx, "stu_1"))
        assertTrue(CreatorShortsStore.isVipReel(ctx, published!!.id))
        assertTrue(CreatorShortsStore.listPublishedCreatorShorts(ctx).any { it.id == published.id })

        // Reject second submission with reason
        val sub2 = CreatorShortsStore.submitShort(
            context = ctx,
            creatorId = "stu_2",
            creatorName = "سارة",
            creatorUsername = "sara_eg",
            title = "فكرة سريعة",
            subject = "الكيمياء",
            grade = GradeScope.SECOND,
            durationSec = 30,
            keyTakeaway = "ملاحظة مختصرة في العضوية",
            videoUrl = "",
            bioNote = "",
        ).getOrThrow()
        assertTrue(CreatorShortsStore.rejectSubmission(ctx, sub2.id, "أرفق رابط فيديو أوضح"))
        val rejected = CreatorShortsStore.listMySubmissions(ctx, "stu_2").first()
        assertEquals(ShortSubmissionStatus.REJECTED, rejected.status)
        assertEquals("أرفق رابط فيديو أوضح", rejected.ownerNote)
    }

    @Test
    fun watchAndDownloadStore_togglesAndPersistsShortBookmarks() {
        val ctx = RuntimeEnvironment.getApplication()
        assertFalse(WatchAndDownloadStore.isShortBookmarked(ctx, "reel_42", "acc_test"))
        assertTrue(WatchAndDownloadStore.toggleShortBookmark(ctx, "reel_42", "acc_test"))
        assertTrue(WatchAndDownloadStore.isShortBookmarked(ctx, "reel_42", "acc_test"))
        assertTrue(WatchAndDownloadStore.getBookmarkedShortIds(ctx, "acc_test").contains("reel_42"))
        assertFalse(WatchAndDownloadStore.toggleShortBookmark(ctx, "reel_42", "acc_test"))
        assertFalse(WatchAndDownloadStore.isShortBookmarked(ctx, "reel_42", "acc_test"))
    }
}
