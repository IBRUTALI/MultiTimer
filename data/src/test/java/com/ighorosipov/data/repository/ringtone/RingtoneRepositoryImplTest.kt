package com.ighorosipov.data.repository.ringtone

import android.database.Cursor
import android.media.RingtoneManager
import android.net.Uri
import com.ighorosipov.data.ringtone.repository.RingtoneRepositoryImpl
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Test

class RingtoneRepositoryImplTest {

    private val ringtoneManager: RingtoneManager = mockk(relaxed = true)
    private val cursor: Cursor = mockk(relaxed = true)

    private val repository = RingtoneRepositoryImpl(
        ringtoneManager = ringtoneManager,
        dispatcher = Dispatchers.Unconfined
    )

    @Test
    fun `getRingtones returns mapped list`() = runTest {
        every { cursor.count } returns 2

        every { cursor.moveToPosition(0) } returns true
        every { cursor.moveToPosition(1) } returns true

        every { cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX) } returnsMany listOf("Ringtone 1", "Ringtone 2")

        val uri1 = mockk<Uri>()
        val uri2 = mockk<Uri>()
        every { uri1.toString() } returns "content://media/1"
        every { uri2.toString() } returns "content://media/2"
        every { ringtoneManager.getRingtoneUri(0) } returns uri1
        every { ringtoneManager.getRingtoneUri(1) } returns uri2

        every { ringtoneManager.cursor } returns cursor

        val result = repository.getRingtones()

        assertEquals(2, result.size)
        assertEquals("Ringtone 1", result[0].title)
        assertEquals("content://media/1", result[0].uri)
        assertEquals("Ringtone 2", result[1].title)
        assertEquals("content://media/2", result[1].uri)
    }

    @Test
    fun `findTitleByUri returns correct title when uri exists`() = runTest {
        every { cursor.count } returns 1
        every { cursor.moveToPosition(0) } returns true
        every { cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX) } returns "My Alarm"

        val uri = mockk<Uri>()
        every { uri.toString() } returns "content://media/123"
        every { ringtoneManager.getRingtoneUri(0) } returns uri
        every { ringtoneManager.cursor } returns cursor

        val title = repository.findTitleByUri("content://media/123")

        assertEquals("My Alarm", title)
    }

    @Test
    fun `findTitleByUri returns null when uri does not exist`() = runTest {
        every { cursor.count } returns 1
        every { cursor.moveToPosition(0) } returns true
        every { cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX) } returns "My Alarm"

        val uri = mockk<Uri>()
        every { uri.toString() } returns "content://media/123"
        every { ringtoneManager.getRingtoneUri(0) } returns uri
        every { ringtoneManager.cursor } returns cursor

        val title = repository.findTitleByUri("content://media/999")

        assertNull(title)
    }

    @Test
    fun `findTitleByUri returns null when uri is null`() = runTest {
        val title = repository.findTitleByUri(null)
        assertNull(title)
    }
}