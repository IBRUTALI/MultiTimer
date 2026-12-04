package com.ighorosipov.stopwatch.viewmodel

import app.cash.turbine.test
import com.ighorosipov.core_testing.fake.permission.FakePermissionGateway
import com.ighorosipov.core_testing.fake.stopwatch.FakeStopwatchController
import com.ighorosipov.core_testing.fake.stopwatch.FakeStopwatchStateObserver
import com.ighorosipov.domain.stopwatch.model.Stopwatch
import com.ighorosipov.domain.stopwatch.model.StopwatchStatus
import com.ighorosipov.domain.stopwatch.use_case.LapStopwatchUseCase
import com.ighorosipov.domain.stopwatch.use_case.PauseStopwatchUseCase
import com.ighorosipov.domain.stopwatch.use_case.ResumeStopwatchUseCase
import com.ighorosipov.domain.stopwatch.use_case.StartStopwatchUseCase
import com.ighorosipov.domain.stopwatch.use_case.StopStopwatchUseCase
import com.ighorosipov.stopwatch.screen.StopwatchScreenIntent
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class StopwatchViewModelTest {

    private lateinit var viewModel: StopwatchViewModel
    private lateinit var fakeController: FakeStopwatchController
    private lateinit var fakeObserver: FakeStopwatchStateObserver
    private lateinit var fakePermission: FakePermissionGateway

    private val testDispatcher = StandardTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeController = FakeStopwatchController()
        fakeObserver = FakeStopwatchStateObserver()
        fakePermission = FakePermissionGateway()

        viewModel = StopwatchViewModel(
            startStopwatchUseCase = StartStopwatchUseCase(fakeController),
            pauseStopwatchUseCase = PauseStopwatchUseCase(fakeController),
            resumeStopwatchUseCase = ResumeStopwatchUseCase(fakeController),
            lapStopwatchUseCase = LapStopwatchUseCase(fakeController),
            stopStopwatchUseCase = StopStopwatchUseCase(fakeController),
            stateObserver = fakeObserver,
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
    fun `onStart with permission calls start use case`() = runTest(testDispatcher) {
        fakePermission.hasPermission = true

        viewModel.onStart()
        advanceUntilIdle()

        assertTrue(fakeController.startedIds.contains("single_stopwatch"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onStart without permission emits RequestNotificationPermission intent`() = runTest(testDispatcher) {
        fakePermission.hasPermission = false

        viewModel.intents.test {
            viewModel.onStart()
            advanceUntilIdle()

            val intent = awaitItem()
            assertTrue(intent is StopwatchScreenIntent.RequestNotificationPermission)
            cancelAndIgnoreRemainingEvents()
        }

        assertTrue(fakeController.startedIds.isEmpty())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPermissionGranted calls start use case`() = runTest(testDispatcher) {
        viewModel.onPermissionGranted()
        advanceUntilIdle()

        assertTrue(fakeController.startedIds.contains("single_stopwatch"))
    }

    @Test
    fun `onPause calls pause use case`() = runTest(testDispatcher) {
        viewModel.onPause()
        assertTrue(fakeController.pausedIds.contains("single_stopwatch"))
    }

    @Test
    fun `onResume calls resume use case`() = runTest(testDispatcher) {
        viewModel.onResume()
        assertTrue(fakeController.resumedIds.contains("single_stopwatch"))
    }

    @Test
    fun `onLap calls lap use case`() = runTest(testDispatcher) {
        viewModel.onLap()
        assertTrue(fakeController.lappedIds.contains("single_stopwatch"))
    }

    @Test
    fun `onReset calls stop use case`() = runTest(testDispatcher) {
        viewModel.onReset()
        assertTrue(fakeController.stoppedIds.contains("single_stopwatch"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `observer state updates viewModel state`() = runTest(testDispatcher) {
        val runningStopwatch = Stopwatch(
            id = "single_stopwatch",
            name = "Stopwatch",
            elapsedMs = 5000L,
            colorHex = "#6750A4",
            status = StopwatchStatus.RUNNING,
            laps = emptyList()
        )

        fakeObserver.emitState(runningStopwatch)
        advanceUntilIdle()

        assertEquals(5000L, viewModel.state.value.elapsedMs)
        assertTrue(viewModel.state.value.isRunning)
        assertEquals(5000f / 60000f, viewModel.state.value.progress, 0.001f)
    }
}