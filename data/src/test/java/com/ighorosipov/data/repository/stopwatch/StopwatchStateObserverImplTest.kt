package com.ighorosipov.data.repository.stopwatch

import com.ighorosipov.core_testing.fake.stopwatch.FakeStopwatchEngine
import com.ighorosipov.data.stopwatch.StopwatchStateObserverImpl
import com.ighorosipov.domain.stopwatch.model.Stopwatch
import com.ighorosipov.domain.stopwatch.model.StopwatchStatus
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

class StopwatchStateObserverImplTest {

    private lateinit var fakeEngine: FakeStopwatchEngine
    private lateinit var observer: StopwatchStateObserverImpl

    @org.junit.Before
    fun setup() {
        fakeEngine = FakeStopwatchEngine()
        observer = StopwatchStateObserverImpl(fakeEngine)
    }

    @Test
    fun `snapshot returns list from engine`() {
        val stopwatch = Stopwatch(
            id = "1", name = "Test", elapsedMs = 1000L,
            colorHex = "#FFF", status = StopwatchStatus.RUNNING, laps = emptyList()
        )
        fakeEngine.statesMap = mapOf("1" to stopwatch)

        val result = observer.snapshot()

        assertEquals(1, result.size)
        assertEquals("1", result[0].id)
    }

    @Test
    fun `isRunning returns true when engine has running stopwatch with given id`() {
        val runningStopwatch = Stopwatch(
            id = "1", name = "Test", elapsedMs = 1000L,
            colorHex = "#FFF", status = StopwatchStatus.RUNNING, laps = emptyList()
        )
        fakeEngine.statesMap = mapOf("1" to runningStopwatch)

        assertTrue(observer.isRunning("1"))
    }

    @Test
    fun `isRunning returns false when stopwatch is paused`() {
        val pausedStopwatch = Stopwatch(
            id = "1", name = "Test", elapsedMs = 1000L,
            colorHex = "#FFF", status = StopwatchStatus.PAUSED, laps = emptyList()
        )
        fakeEngine.statesMap = mapOf("1" to pausedStopwatch)

        assertFalse(observer.isRunning("1"))
    }

    @Test
    fun `isRunning returns false when id not found`() {
        fakeEngine.statesMap = emptyMap()
        assertFalse(observer.isRunning("unknown_id"))
    }
}