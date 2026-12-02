package com.ighorosipov.timer.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.ighorosipov.core_presentation.misc.BaseUIIntent
import com.ighorosipov.core_presentation.misc.RingtoneResult
import com.ighorosipov.core_presentation.misc.RingtoneResultBus
import com.ighorosipov.core_testing.fake.ringtone.FakeRingtoneRepository
import com.ighorosipov.core_testing.fake.timer.FakeTimerRepository
import com.ighorosipov.domain.ringtone.model.Ringtone
import com.ighorosipov.utils.TimerEditorScreenType
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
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

class TimerEditorViewModelTest {

    private lateinit var viewModel: TimerEditorViewModel
    private lateinit var fakeTimerRepository: FakeTimerRepository
    private lateinit var fakeRingtoneRepository: FakeRingtoneRepository
    private lateinit var resultBus: RingtoneResultBus

    private val testDispatcher = StandardTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeTimerRepository = FakeTimerRepository()
        fakeRingtoneRepository = FakeRingtoneRepository()
        resultBus = RingtoneResultBus()

        viewModel = TimerEditorViewModel(
            savedStateHandle = SavedStateHandle(),
            screenType = TimerEditorScreenType.Add,
            repository = fakeTimerRepository,
            ringtoneRepository = fakeRingtoneRepository,
            resultBus = resultBus
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onTimerNameChange updates state`() = runTest(testDispatcher) {
        viewModel.onTimerNameChange("New Timer")
        assertEquals("New Timer", viewModel.state.value.timerName)
    }

    @Test
    fun `onTimeChange updates state`() = runTest(testDispatcher) {
        viewModel.onTimeChange(60000L)
        assertEquals(60000L, viewModel.state.value.duration)
    }

    @Test
    fun `onColorChange updates state`() = runTest(testDispatcher) {
        viewModel.onColorChange(2)
        assertEquals(2, viewModel.state.value.selectedColorIndex)
    }

    @Test
    fun `onSwitchSoundClick toggles soundIsMuted`() = runTest(testDispatcher) {
        assertFalse(viewModel.state.value.soundIsMuted)

        viewModel.onSwitchSoundClick()
        assertTrue(viewModel.state.value.soundIsMuted)

        viewModel.onSwitchSoundClick()
        assertFalse(viewModel.state.value.soundIsMuted)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onSaveClick inserts timer and navigates back`() = runTest(testDispatcher) {
        viewModel.onTimerNameChange("Test Save")
        viewModel.onTimeChange(30000L)

        viewModel.globalIntents.test {
            viewModel.onSaveClick()
            advanceUntilIdle()
            val timers = fakeTimerRepository.getTimers().data ?: emptyList()
            assertTrue(timers.any { it.name == "Test Save" })

            val intent = awaitItem()
            assertTrue(intent is BaseUIIntent.NavigateBack)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onSaveClick does nothing if already saving`() = runTest(testDispatcher) {
        viewModel.onTimerNameChange("Test")
        viewModel.onSaveClick()
        advanceUntilIdle()
        viewModel.onSaveClick()
        advanceUntilIdle()
        val timers = fakeTimerRepository.getTimers().data ?: emptyList()
        assertEquals(1, timers.size)
    }

    @Test
    fun `onSelectRingtoneClick sends Navigate intent`() = runTest(testDispatcher) {
        viewModel.globalIntents.test {
            viewModel.onSelectRingtoneClick()
            val intent = awaitItem()
            assertTrue(intent is BaseUIIntent.Navigate)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `resultBus events update selectedRingtone`() = runTest(testDispatcher) {
        val testRingtone = Ringtone(title = "Test Ringtone", uri = "content://test")

        viewModel.onTimerNameChange("Test")
        advanceUntilIdle()
        val ringtoneResult = RingtoneResult(
            title = testRingtone.title,
            uri = testRingtone.uri
        )
        resultBus.emit(ringtoneResult)
        advanceUntilIdle()

        assertEquals("Test Ringtone", viewModel.state.value.selectedRingtone?.title)
        assertEquals("content://test", viewModel.state.value.selectedRingtone?.uri)
    }
}