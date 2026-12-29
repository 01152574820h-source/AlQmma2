package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BaccalaureateTrack
import com.example.data.EducationSystem
import com.example.data.Grade
import com.example.data.LeagueTier
import com.example.data.MistakeEntry
import com.example.data.SmartLearningStores
import com.example.data.Track
import com.example.data.YouTubeLiveService
import com.example.data.YouTubeSortOrder
import com.example.data.formatArabicCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SmartLearningAndYouTubeTest {

    private fun ctx(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun buildsTargetedQueriesForBaccalaureateAndSecondary() {
        val bacQuery = YouTubeLiveService.buildQuery(
            system = EducationSystem.BACCALAUREATE,
            grade = Grade.SECOND,
            track = Track.SCIENCE,
            bacTrack = BaccalaureateTrack.MEDICINE_LIFE,
            subject = "الأحياء",
        )
        assertTrue(bacQuery.contains("بكالوريا مصرية"))
        assertTrue(bacQuery.contains("الأحياء"))
        assertTrue(bacQuery.contains(BaccalaureateTrack.MEDICINE_LIFE.labelAr))

        val thanaweyaQuery = YouTubeLiveService.buildQuery(
            system = EducationSystem.THANAWEya,
            grade = Grade.THIRD,
            track = Track.SCIENCE,
            bacTrack = BaccalaureateTrack.ENGINEERING_CS,
            subject = "الفيزياء",
        )
        assertTrue(thanaweyaQuery.contains("الفيزياء"))
        assertTrue(thanaweyaQuery.contains("الثالث الثانوي"))
    }

    @Test
    fun parsesYouTubeStatsAndSortsByViewsOrDate() {
        val searchJson = """
            {"items":[
                {"id":{"videoId":"vid_aaa11111"}},
                {"id":{"videoId":"vid_bbb22222"}}
            ]}
        """.trimIndent()
        val ids = YouTubeLiveService.parseVideoIdsFromSearch(searchJson)
        assertEquals(listOf("vid_aaa11111", "vid_bbb22222"), ids)

        val detailsJson = """
            {"items":[
                {
                    "id":"vid_aaa11111",
                    "snippet":{"title":"قديم مشاهدات عالية","channelTitle":"قناة 1","description":"desc","publishedAt":"2025-01-10T10:00:00Z","thumbnails":{"high":{"url":"https://i.ytimg.com/vi/a/hqdefault.jpg"}}},
                    "statistics":{"viewCount":"150000","likeCount":"5200"},
                    "contentDetails":{"duration":"PT1H5M40S"}
                },
                {
                    "id":"vid_bbb22222",
                    "snippet":{"title":"جديد مشاهدات أقل","channelTitle":"قناة 2","description":"desc","publishedAt":"2026-12-20T10:00:00Z","thumbnails":{"high":{"url":"https://i.ytimg.com/vi/b/hqdefault.jpg"}}},
                    "statistics":{"viewCount":"12000","likeCount":"900"},
                    "contentDetails":{"duration":"PT22M10S"}
                }
            ]}
        """.trimIndent()

        val byViews = YouTubeLiveService.parseVideoDetails(detailsJson, "الفيزياء", Grade.THIRD, Track.SCIENCE, YouTubeSortOrder.MOST_VIEWED)
        assertEquals("vid_aaa11111", byViews.first().videoId)
        assertEquals(66L, byViews.first().durationMinutes)

        val byDate = YouTubeLiveService.parseVideoDetails(detailsJson, "الفيزياء", Grade.THIRD, Track.SCIENCE, YouTubeSortOrder.LATEST)
        assertEquals("vid_bbb22222", byDate.first().videoId)
        assertEquals(22L, byDate.first().durationMinutes)

        assertEquals("1.2 مليون", formatArabicCount(1_250_000L))
        assertEquals("14 ألف", formatArabicCount(14_500L))
        assertEquals("320", formatArabicCount(320L))
    }

    @Test
    fun timestampedNotesAndMistakesBankPersistPerAccount() {
        val context = ctx()
        val acct = "smart_test_user_1"
        val lessonId = "les_chem_1"

        val added = SmartLearningStores.addNoteForLesson(context, acct, lessonId, 135L, "احفظ معادلة الأكسدة هنا")
        assertEquals(1, added.size)
        assertEquals("02:15", added.first().formattedTimestamp)
        val afterDelete = SmartLearningStores.deleteNoteForLesson(context, acct, lessonId, added.first().id)
        assertTrue(afterDelete.isEmpty())

        SmartLearningStores.recordMistakes(
            context,
            acct,
            listOf(
                MistakeEntry(
                    subject = "الفيزياء",
                    examTitle = "امتحان الفصل الأول",
                    questionText = "وحدة شدة التيار؟",
                    options = listOf("الأمبير", "الأوم", "الفولت"),
                    correctIndex = 0,
                    chosenIndex = 1,
                    explanation = "الأمبير يقيس شدة التيار.",
                )
            ),
        )
        assertEquals(1, SmartLearningStores.unmasteredMistakesCount(context, acct))
        val m = SmartLearningStores.loadMistakes(context, acct).first()
        SmartLearningStores.toggleMistakeMastered(context, acct, m.id)
        assertEquals(0, SmartLearningStores.unmasteredMistakesCount(context, acct))
    }

    @Test
    fun leagueTierProgressionWorks() {
        assertEquals(LeagueTier.BRONZE, LeagueTier.forXp(0L))
        assertEquals(LeagueTier.SILVER, LeagueTier.forXp(300L))
        assertEquals(LeagueTier.GOLD, LeagueTier.forXp(900L))
        assertEquals(LeagueTier.QIMMA, LeagueTier.forXp(2000L))
        assertEquals(1f, LeagueTier.QIMMA.progressFor(2000L), 0.001f)
    }
}
