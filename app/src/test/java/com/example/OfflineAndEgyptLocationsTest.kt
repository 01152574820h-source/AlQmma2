package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.EgyptLocations
import com.example.data.Grade
import com.example.data.Lesson
import com.example.data.LocalSocialStore
import com.example.data.MediaUrlHelper
import com.example.data.OfflineMediaManager
import com.example.data.StudentLocation
import com.example.data.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OfflineAndEgyptLocationsTest {

    private fun ctx(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun containsAll27GovernoratesIncludingBeniSuefAlWasta() {
        assertEquals(27, EgyptLocations.GOVERNORATES.size)
        val beniSuefDistricts = EgyptLocations.districtsFor("بني سويف")
        assertTrue(beniSuefDistricts.contains("الواسطى"))
        assertTrue(beniSuefDistricts.contains("ناصر"))
        assertTrue(beniSuefDistricts.contains("الفشن"))
    }

    @Test
    fun autoBuildsSchoolDistrictAndGovernorateGroupsAndPersistsLocation() {
        val context = ctx()
        val loc = StudentLocation(
            governorate = "بني سويف",
            district = "الواسطى",
            schoolName = "مدرسة الواسطى الثانوية بنين",
        )
        EgyptLocations.saveLocation(context, "student_test_bs", loc)
        val loaded = EgyptLocations.loadLocation(context, "student_test_bs")
        assertEquals("بني سويف", loaded.governorate)
        assertEquals("الواسطى", loaded.district)
        assertEquals("مدرسة الواسطى الثانوية بنين", loaded.schoolName)

        val groups = EgyptLocations.buildLocalGroups(loaded, Grade.THIRD)
        assertEquals(3, groups.size)
        assertTrue(groups[0].id.startsWith("loc_school_"))
        assertTrue(groups[0].name.contains("مدرسة الواسطى الثانوية بنين"))
        assertTrue(groups[1].id.startsWith("loc_dist_"))
        assertTrue(groups[1].name.contains("الواسطى"))
        assertTrue(groups[2].id.startsWith("loc_gov_"))
        assertTrue(groups[2].name.contains("بني سويف"))
    }

    @Test
    fun youtubeIframeHtmlIncludesOriginReferrerAndLowDataHint() {
        val html = MediaUrlHelper.buildYouTubeIframeHtml(
            rawUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            autoplay = false,
            loop = false,
            mute = false,
            lowData = true,
        )
        assertNotNull(html)
        assertTrue(html!!.contains("origin=https://www.youtube.com"))
        assertTrue(html.contains("strict-origin-when-cross-origin"))
        assertTrue(html.contains("vq=medium"))

        val lightThumb = MediaUrlHelper.extractYouTubeThumbnailUrl(
            "https://youtu.be/dQw4w9WgXcQ",
            lowData = true,
        )
        assertEquals("https://i.ytimg.com/vi/dQw4w9WgXcQ/mqdefault.jpg", lightThumb)
    }

    @Test
    fun offlinePdfAndDirectVideoResolversHandleValidAndInvalidUrls() {
        val gdriveUrl = "https://drive.google.com/file/d/1AbCdEfGhIjKlMnOpQrStUvWxYz/view?usp=sharing"
        assertEquals(
            "https://drive.google.com/uc?export=download&id=1AbCdEfGhIjKlMnOpQrStUvWxYz",
            OfflineMediaManager.resolveDirectPdfDownloadUrl(gdriveUrl),
        )
        assertEquals(
            "https://cdn.example.com/physics_ch1.pdf",
            OfflineMediaManager.resolveDirectPdfDownloadUrl("https://cdn.example.com/physics_ch1.pdf"),
        )
        assertNull(OfflineMediaManager.resolveDirectPdfDownloadUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertTrue(OfflineMediaManager.isDirectVideoUrl("https://cdn.example.com/lesson1.mp4"))
        assertFalse(OfflineMediaManager.isDirectVideoUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
    }

    @Test
    fun dataSaverDefaultsOnAndOfflineStudyPacksPersistAndDelete() {
        val context = ctx()
        assertTrue(OfflineMediaManager.isDataSaverEnabled(context))

        val lesson = Lesson(
            id = "offline_test_phys_1",
            title = "قانون أوم للدائرة المغلقة",
            subject = "الفيزياء",
            unitName = "الوحدة الأولى",
            teacherName = "أ. القمة",
            grade = Grade.THIRD.name,
            track = Track.SCIENCE.name,
            durationMinutes = 35L,
            videoUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            summary = "ملخص شامل للقوانين والأفكار الأساسية.",
        )
        OfflineMediaManager.saveOfflineLessonPack(context, lesson, hasLocalVideo = false)
        assertTrue(OfflineMediaManager.listOfflineLessons(context).any { it.lessonId == lesson.id })

        OfflineMediaManager.removeOfflineLesson(context, lesson.id)
        assertFalse(OfflineMediaManager.listOfflineLessons(context).any { it.lessonId == lesson.id })
    }

    @Test
    fun ownerAccessVerificationRejectsInvalidIdentifiersSafely() {
        assertFalse(LocalSocialStore.verifyOwnerAccessCode("other_user", "anything123456"))
        assertFalse(LocalSocialStore.verifyOwnerAccessCode("Hamo", ""))
        assertFalse(LocalSocialStore.verifyOwnerAccessCode("Hamo", "wrong_pass_value"))
    }
}
