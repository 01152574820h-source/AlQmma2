package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.computeAchievements
import com.example.ui.components.computeStudentLevel
import com.example.ui.screens.subjectBannerRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AlQimmaStartupTest {

    @Test
    fun `app name and icon resources resolve cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("القمة", context.getString(R.string.app_name))
        assertNotNull(context.getDrawable(R.mipmap.ic_launcher))
        assertNotNull(context.getDrawable(R.mipmap.ic_launcher_round))
        assertNotNull(context.getDrawable(R.drawable.ic_alqimma_logo))
    }

    @Test
    fun `main activity launches without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertNotNull(controller.get())
        controller.destroy()
    }

    @Test
    fun `subject banner mapper and gamification helpers return valid results`() {
        assertEquals(R.drawable.img_subj_arabic_1798360641396, subjectBannerRes("اللغة العربية"))
        assertEquals(R.drawable.img_subj_english_1798360642033, subjectBannerRes("اللغة الإنجليزية"))
        assertEquals(R.drawable.img_subj_physics_1798360641662, subjectBannerRes("الفيزياء"))
        assertEquals(R.drawable.img_subj_math_1798360641864, subjectBannerRes("الرياضيات البحتة"))

        val lvl = computeStudentLevel(520L)
        assertTrue(lvl.level >= 3)
        val badges = computeAchievements(null, emptyList(), emptyList())
        assertEquals(9, badges.size)
    }
}
