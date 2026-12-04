package com.ighorosipov.data.repository.timer

import com.ighorosipov.core_testing.fake.timer.FakeTimerEngine
import com.ighorosipov.data.timer.TimerStateObserverImpl
import com.ighorosipov.domain.timer.model.TimerRuntimeState
import com.ighorosipov.domain.timer.model.TimerStatus
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Before
import org.junit.Test

class TimerStateObserverImplTest {

    private lateinit var fakeEngine: FakeTimerEngine
    private lateinit var observer: TimerStateObserverImpl

    @Before
    fun setup() {
        fakeEngine = FakeTimerEngine()
        observer = TimerStateObserverImpl(fakeEngine)
    }

    @Test
    fun `snapshot returns list from engine`() {
        val state = TimerRuntimeState(
            id = "1", name = "Test", remainingMs = 30000L, durationMs = 60000L,
            ringtoneUri = null, colorHex = "#FFF", status = TimerStatus.RUNNING
        )
        fakeEngine.setStates(mapOf("1" to state))

        val result = observer.snapshot()

        assertEquals(1, result.size)
        assertEquals("1", result[0].id)
    }

    @Test
    fun `isRunning returns true when engine has running timer with given id`() {
        val runningState = TimerRuntimeState(
            id = "1", name = "Test", remainingMs = 30000L, durationMs = 60000L,
            ringtoneUri = null, colorHex = "#FFF", status = TimerStatus.RUNNING
        )
        fakeEngine.setStates(mapOf("1" to runningState))

        assertTrue(observer.isRunning("1"))
    }

    @Test
    fun `isRunning returns false when timer is paused`() {
        val pausedState = TimerRuntimeState(
            id = "1", name = "Test", remainingMs = 30000L, durationMs = 60000L,
            ringtoneUri = null, colorHex = "#FFF", status = TimerStatus.PAUSED
        )
        fakeEngine.setStates(mapOf("1" to pausedState))

        assertFalse(observer.isRunning("1"))
    }

    @Test
    fun `isRunning returns false when id not found`() {
        fakeEngine.setStates(emptyMap())
        assertFalse(observer.isRunning("unknown_id"))
    }
}