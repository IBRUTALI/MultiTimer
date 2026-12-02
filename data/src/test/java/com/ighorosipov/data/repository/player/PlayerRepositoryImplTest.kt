package com.ighorosipov.data.repository.player

import android.content.Context
import android.media.MediaPlayer
import com.ighorosipov.data.timer.repository.PlayerRepositoryImpl
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlayerRepositoryImplTest {

    private val context: Context = mockk(relaxed = true)
    private val mediaPlayer: MediaPlayer = mockk(relaxed = true)

    private val repository = PlayerRepositoryImpl(
        context = context,
        mediaPlayer = mediaPlayer
    )

    @Test
    fun `play calls reset, setDataSource, prepare and start in order`() = runTest {
        val uriString = "content://media/test"

        repository.play(uriString)

        verifyOrder {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(context, any())
            mediaPlayer.prepare()
            mediaPlayer.start()
        }
    }

    @Test
    fun `pause calls pause on media player`() = runTest {
        repository.pause()
        verify { mediaPlayer.pause() }
    }

    @Test
    fun `stop calls stop and reset on media player`() = runTest {
        repository.stop()

        verifyOrder {
            mediaPlayer.stop()
            mediaPlayer.reset()
        }
    }

    @Test
    fun `isPlaying returns true when media player is playing`() {
        every { mediaPlayer.isPlaying } returns true

        assertTrue(repository.isPlaying())
    }

    @Test
    fun `isPlaying returns false when media player is not playing`() {
        every { mediaPlayer.isPlaying } returns false

        assertFalse(repository.isPlaying())
    }
}