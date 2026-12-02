package com.ighorosipov.ringtone.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.ighorosipov.core_presentation.misc.BaseUIIntent
import com.ighorosipov.core_presentation.misc.RingtoneResultBus
import com.ighorosipov.core_testing.fake.player.FakePlayerRepository
import com.ighorosipov.core_testing.fake.ringtone.FakeRingtoneRepository
import com.ighorosipov.domain.ringtone.model.Ringtone
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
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

class SelectRingtoneViewModelTest {

    private lateinit var viewModel: SelectRingtoneViewModel
    private lateinit var fakeRingtoneRepository: FakeRingtoneRepository
    private lateinit var fakePlayerRepository: FakePlayerRepository
    private lateinit var resultBus: RingtoneResultBus

    private val testDispatcher = StandardTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeRingtoneRepository = FakeRingtoneRepository()
        fakePlayerRepository = FakePlayerRepository()
        resultBus = RingtoneResultBus()

        viewModel = SelectRingtoneViewModel(
            savedStateHandle = SavedStateHandle(),
            ringtoneRepository = fakeRingtoneRepository,
            playerRepository = fakePlayerRepository,
            resultBus = resultBus
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onRingtoneClick updates selectedRingtone in state`() = runTest(testDispatcher) {
        val ringtone = Ringtone("Test", "uri://test")

        viewModel.onRingtoneClick(ringtone)

        assertEquals("uri://test", viewModel.state.value.selectedRingtone?.uri)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPlayPauseClick plays ringtone if nothing is playing`() = runTest(testDispatcher) {
        val ringtone = Ringtone("Test", "uri://test")

        viewModel.onPlayPauseClick(ringtone)
        advanceUntilIdle()

        assertTrue(fakePlayerRepository.isPlaying())
        assertEquals("uri://test", fakePlayerRepository.playedUri)
        assertEquals("uri://test", viewModel.state.value.playingRingtoneUri)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPlayPauseClick stops player if same ringtone is playing`() = runTest(testDispatcher) {
        val ringtone = Ringtone("Test", "uri://test")

        viewModel.onPlayPauseClick(ringtone)
        advanceUntilIdle()

        viewModel.onPlayPauseClick(ringtone)
        advanceUntilIdle()

        assertFalse(fakePlayerRepository.isPlaying())
        assertNull(viewModel.state.value.playingRingtoneUri)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPlayPauseClick switches to new ringtone if another is playing`() =
        runTest(testDispatcher) {
            val ringtone1 = Ringtone("Test 1", "uri://1")
            val ringtone2 = Ringtone("Test 2", "uri://2")

            viewModel.onPlayPauseClick(ringtone1)
            advanceUntilIdle()

            viewModel.onPlayPauseClick(ringtone2)
            advanceUntilIdle()

            assertTrue(fakePlayerRepository.isPlaying())
            assertEquals("uri://2", fakePlayerRepository.playedUri)
            assertEquals("uri://2", viewModel.state.value.playingRingtoneUri)
        }

    @Test
    fun `onAddCustomRingtone adds ringtone to top of list and selects it`() =
        runTest(testDispatcher) {
            viewModel.onAddCustomRingtone("Custom", "content://custom")

            assertEquals(1, viewModel.state.value.ringtones.size)
            assertEquals("Custom", viewModel.state.value.ringtones[0].title)
            assertEquals("content://custom", viewModel.state.value.selectedRingtone?.uri)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onSaveClick stops player, emits result to bus and navigates back`() = runTest(testDispatcher) {
        val ringtone = Ringtone("Test", "uri://test")
        viewModel.onRingtoneClick(ringtone)

        fakePlayerRepository.play("uri://test")

        resultBus.events.test busTest@{
            viewModel.globalIntents.test {
                viewModel.onSaveClick()
                advanceUntilIdle()

                val result = this@busTest.awaitItem()
                assertEquals("uri://test", result.uri)
                assertEquals("Test", result.title)
                cancelAndIgnoreRemainingEvents()

                val intent = awaitItem()
                assertTrue(intent is BaseUIIntent.NavigateBack)
                cancelAndIgnoreRemainingEvents()
            }
        }

        assertFalse(fakePlayerRepository.isPlaying())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onBackClick stops player and navigates back`() = runTest(testDispatcher) {
        fakePlayerRepository.play("uri://test")

        viewModel.globalIntents.test {
            viewModel.onBackClick()
            advanceUntilIdle()

            val intent = awaitItem()
            assertTrue(intent is BaseUIIntent.NavigateBack)
            cancelAndIgnoreRemainingEvents()
        }

        assertFalse(fakePlayerRepository.isPlaying())
    }
}