package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BaccalaureateTrack
import com.example.data.CurriculumSeed
import com.example.data.EducationSystem
import com.example.data.ExamAttempt
import com.example.data.Grade
import com.example.data.LocalSocialStore
import com.example.data.PasswordHasher
import com.example.data.StudyTask
import com.example.data.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class LocalAccountVaultTest {

    @Test
    fun passwordHasher_usesSaltedSha256_andVerifies() {
        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword("Secret123", salt)
        assertFalse(hash.contains("Secret123"))
        assertTrue(PasswordHasher.verify("Secret123", salt, hash))
        assertFalse(PasswordHasher.verify("WrongPass", salt, hash))
    }

    @Test
    fun localAccount_persistsAcrossSignOut_andWipesOnlyOnDelete() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()

        val reg = LocalSocialStore.registerLocalAccount(
            context = ctx,
            displayName = "أحمد محمد",
            username = "ahmed_bac",
            email = "ahmed@example.com",
            password = "pass2027",
            system = EducationSystem.BACCALAUREATE,
            grade = Grade.SECOND,
            track = Track.SCIENCE,
            bacTrack = BaccalaureateTrack.MEDICINE_LIFE,
            bacElective = "الفيزياء",
        )
        assertTrue(reg.isSuccess)
        val created = reg.getOrThrow()
        assertEquals("الفيزياء", created.selectedBacElective)

        // Add XP, a task, and an exam attempt
        val boosted = created.copy(xp = 120L, lessonsCompleted = 3L, examsTaken = 1L)
        LocalSocialStore.saveGuestProfile(ctx, boosted)
        LocalSocialStore.saveLocalTasks(
            ctx,
            created.accountId,
            listOf(StudyTask(id = "t1", title = "مراجعة كيمياء", subject = "الكيمياء", dueLabel = "اليوم")),
        )
        LocalSocialStore.saveLocalAttempts(
            ctx,
            created.accountId,
            listOf(ExamAttempt(id = "a1", examId = "e1", examTitle = "اختبار", subject = "الفيزياء", score = 4, totalQuestions = 4, percent = 100, passed = true)),
        )

        // Sign out clears ONLY session pointer
        LocalSocialStore.signOutLocalAccount(ctx)
        assertNull(LocalSocialStore.loadGuestProfile(ctx))

        // Wrong password fails
        assertTrue(LocalSocialStore.loginLocalAccount(ctx, "ahmed@example.com", "wrong").isFailure)

        // Re-login by @username restores EVERYTHING
        val login = LocalSocialStore.loginLocalAccount(ctx, "@ahmed_bac", "pass2027")
        assertTrue(login.isSuccess)
        val restored = login.getOrThrow()
        assertEquals(120L, restored.xp)
        assertEquals("الفيزياء", restored.selectedBacElective)
        assertEquals(1, LocalSocialStore.loadLocalTasks(ctx, restored.accountId).size)
        assertEquals(1, LocalSocialStore.loadLocalAttempts(ctx, restored.accountId).size)

        // Delete account permanently removes data
        LocalSocialStore.deleteLocalAccount(ctx, restored.accountId)
        assertNull(LocalSocialStore.loadGuestProfile(ctx))
        assertTrue(LocalSocialStore.loginLocalAccount(ctx, "ahmed@example.com", "pass2027").isFailure)
        assertTrue(LocalSocialStore.loadLocalTasks(ctx, restored.accountId).isEmpty())
    }

    @Test
    fun ownerHandleAndEmail_areReservedFromLocalRegistration() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val resHandle = LocalSocialStore.registerLocalAccount(
            ctx, "Test", "Hamo", "someone@test.com", "123456",
            EducationSystem.THANAWEya, Grade.THIRD, Track.SCIENCE, BaccalaureateTrack.MEDICINE_LIFE, "",
        )
        assertTrue(resHandle.isFailure)

        val resEmail = LocalSocialStore.registerLocalAccount(
            ctx, "Test", "valid_user", "01152574820h@gmail.com", "123456",
            EducationSystem.THANAWEya, Grade.THIRD, Track.SCIENCE, BaccalaureateTrack.MEDICINE_LIFE, "",
        )
        assertTrue(resEmail.isFailure)
    }

    @Test
    fun curriculumSeed_hasExpandedLessonsWithDirectYouTubeLinks() {
        val lessons = CurriculumSeed.localBundledLessons()
        assertTrue("Expected >= 35 lessons, got ${lessons.size}", lessons.size >= 35)
        lessons.forEach { lesson ->
            assertFalse(
                "Lesson ${lesson.id} still uses search_query URL: ${lesson.videoUrl}",
                lesson.videoUrl.contains("search_query="),
            )
            assertTrue(
                "Lesson ${lesson.id} missing valid YouTube URL: ${lesson.videoUrl}",
                lesson.videoUrl.startsWith("https://www.youtube.com/watch?v=") ||
                    lesson.videoUrl.startsWith("https://www.youtube.com/@"),
            )
        }
        assertNotNull(CurriculumSeed.localBundledCompetitions().firstOrNull())
    }
}
