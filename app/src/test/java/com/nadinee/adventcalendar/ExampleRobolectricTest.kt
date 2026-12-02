package com.nadinee.adventcalendar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.nadinee.adventcalendar.data.AdventRepository
import com.nadinee.adventcalendar.data.AdventSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Advent Calendar", appName)
    }

    @Test
    fun `seed data contains 24 valid advent days`() {
        assertEquals(24, AdventSeedData.days.size)
        AdventSeedData.days.forEachIndexed { index, dayContent ->
            assertEquals(index + 1, dayContent.day)
            assertTrue(dayContent.quizOptions.size == 4)
            assertTrue(dayContent.correctOptionIndex in 0..3)
            assertTrue(dayContent.title.isNotBlank())
            assertTrue(dayContent.storyText.isNotBlank())
        }
    }

    @Test
    fun `curated initial progress seeds 7 opened days and 4 completed days`() {
        val initial = AdventRepository.defaultInitialProgress()
        assertEquals(24, initial.size)
        assertEquals(7, initial.count { it.isOpened })
        assertEquals(4, initial.count { it.isCompleted })
        assertTrue(initial[0].isOpened)
        assertFalse(initial[7].isOpened)
        assertFalse(initial[23].isOpened)
    }

    @Test
    fun `main activity launches successfully`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertNotNull(controller.get())
    }
}
