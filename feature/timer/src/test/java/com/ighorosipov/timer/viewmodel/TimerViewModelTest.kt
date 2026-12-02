package com.ighorosipov.timer.viewmodel

import app.cash.turbine.test
import com.ighorosipov.core_testing.fake.permission.FakePermissionGateway
import com.ighorosipov.core_testing.fake.timer.FakeTimerController
import com.ighorosipov.core_testing.fake.timer.FakeTimerRepository
import com.ighorosipov.core_testing.fake.timer.FakeTimerStateObserver
import com.ighorosipov.domain.timer.model.Timer
import com.ighorosipov.domain.timer.use_case.PauseTimerUseCase
import com.ighorosipov.domain.timer.use_case.StartTimerUseCase
import com.ighorosipov.domain.timer.use_case.StopTimerUseCase
import com.ighorosipov.timer.screen.timer.TimerScreenIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TimerViewModelTest {

    private lateinit var viewModel: TimerViewModel
    private lateinit var fakeRepository: FakeTimerRepository
    private lateinit var fakeObserver: FakeTimerStateObserver
    private lateinit var fakePermission: FakePermissionGateway
    private lateinit var fakeController: FakeTimerController

    private val testDispatcher = StandardTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeRepository = FakeTimerRepository()
        fakeObserver = FakeTimerStateObserver()
        fakePermission = FakePermissionGateway()
        fakeController = FakeTimerController()

        viewModel = TimerViewModel(
            startTimerUseCase = StartTimerUseCase(fakeController),
            pauseTimerUseCase = PauseTimerUseCase(fakeController),
            stopTimerUseCase = StopTimerUseCase(fakeController),
            timerStateObserver = fakeObserver,
            timerRepository = fakeRepository,
            permissionGateway = fakePermission
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when repository has timers, state contains them`() = runTest(testDispatcher) {
        val timer = Timer(
            id = "1",
            name = "Test",
            durationMs = 60000L,
            colorHex = "#FFFFFF",
            ringtoneUri = null
        )
        fakeRepository.insertTimer(timer)
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.timers.size)
        assertEquals("Test", viewModel.state.value.timers[0].name)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPlayPauseClick with permission starts timer when not running`() = runTest(testDispatcher) {
        fakePermission.hasPermission = true
        val timer = Timer(
            id = "1",
            name = "Test",
            durationMs = 60000L,
            colorHex = "#FFFFFF",
            ringtoneUri = null
        )
        fakeRepository.insertTimer(timer)
        advanceUntilIdle()

        viewModel.onPlayPauseClick("1")
        advanceUntilIdle()

        assertTrue(fakeController.startedTimers.contains("1"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPlayPauseClick with permission pauses timer when running`() = runTest(testDispatcher) {
        fakePermission.hasPermission = true
        val timer = Timer(
            id = "1",
            name = "Test",
            durationMs = 60000L,
            colorHex = "#FFFFFF",
            ringtoneUri = null
        )
        fakeRepository.insertTimer(timer)
        fakeObserver.setRunning("1", isRunning = true)
        advanceUntilIdle()

        viewModel.onPlayPauseClick("1")
        advanceUntilIdle()

        assertTrue(fakeController.pausedTimers.contains("1"))
        assertFalse(fakeController.startedTimers.contains("1"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPlayPauseClick without permission emits RequestPermission intent`() = runTest(testDispatcher) {
        fakePermission.hasPermission = false
        val timer = Timer(
            id = "1",
            name = "Test",
            durationMs = 60000L,
            colorHex = "#FFFFFF",
            ringtoneUri = null
        )
        fakeRepository.insertTimer(timer)
        advanceUntilIdle()

        viewModel.intents.test {
            viewModel.onPlayPauseClick("1")
            val intent = awaitItem()
            assertTrue(intent is TimerScreenIntent.RequestNotificationPermission)
            assertEquals("1", (intent as TimerScreenIntent.RequestNotificationPermission).timerId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPermissionGranted starts timer`() = runTest(testDispatcher) {
        val timer = Timer(
            id = "1",
            name = "Test",
            durationMs = 60000L,
            colorHex = "#FFFFFF",
            ringtoneUri = null
        )
        fakeRepository.insertTimer(timer)
        advanceUntilIdle()

        viewModel.onPermissionGranted("1")
        advanceUntilIdle()

        assertTrue(fakeController.startedTimers.contains("1"))
    }
}