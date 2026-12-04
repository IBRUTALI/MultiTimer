package com.ighorosipov.data.repository.timer

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.ighorosipov.data.timer.AndroidTimerController
import com.ighorosipov.data.timer.service.TimerService
import com.ighorosipov.domain.timer.TimerServiceActions
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows

@RunWith(RobolectricTestRunner::class)
class AndroidTimerControllerTest {

    private lateinit var context: Context
    private lateinit var controller: AndroidTimerController

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        controller = AndroidTimerController(context)
    }

    @Test
    fun `start creates intent with START action and extras`() {
        controller.start("test_id", 60000L, "Test Name", "content://ringtone", "#FFFFFF")


        val app = context.applicationContext as android.app.Application
        val shadowApp = Shadows.shadowOf(app)
        val intent = shadowApp.nextStartedService
        assertNotNull(intent)
        assertEquals(TimerService::class.java.name, intent.component?.className)
        assertEquals(TimerServiceActions.START, intent.action)
        assertEquals("test_id", intent.getStringExtra(TimerServiceActions.EXTRA_TIMER_ID))
        assertEquals(60000L, intent.getLongExtra(TimerServiceActions.EXTRA_DURATION_MS, 0L))
        assertEquals("Test Name", intent.getStringExtra(TimerServiceActions.EXTRA_NAME))
        assertEquals("content://ringtone", intent.getStringExtra(TimerServiceActions.EXTRA_RINGTONE_URI))
        assertEquals("#FFFFFF", intent.getStringExtra(TimerServiceActions.EXTRA_COLOR_HEX))
    }

    @Test
    fun `pause creates intent with PAUSE action`() {
        controller.pause("test_id")


        val app = context.applicationContext as android.app.Application
        val shadowApp = Shadows.shadowOf(app)
        val intent = shadowApp.nextStartedService
        assertEquals(TimerServiceActions.PAUSE, intent.action)
        assertEquals("test_id", intent.getStringExtra(TimerServiceActions.EXTRA_TIMER_ID))
    }

    @Test
    fun `stop creates intent with STOP action and duration`() {
        controller.stop("test_id", 120000L)


        val app = context.applicationContext as android.app.Application
        val shadowApp = Shadows.shadowOf(app)
        val intent = shadowApp.nextStartedService
        assertEquals(TimerServiceActions.STOP, intent.action)
        assertEquals("test_id", intent.getStringExtra(TimerServiceActions.EXTRA_TIMER_ID))
        assertEquals(120000L, intent.getLongExtra(TimerServiceActions.EXTRA_DURATION_MS, 0L))
    }

    @Test
    fun `stopAll creates intent with STOP_ALL action`() {
        controller.stopAll()


        val app = context.applicationContext as android.app.Application
        val shadowApp = Shadows.shadowOf(app)
        val intent = shadowApp.nextStartedService
        assertEquals(TimerServiceActions.STOP_ALL, intent.action)
    }
}