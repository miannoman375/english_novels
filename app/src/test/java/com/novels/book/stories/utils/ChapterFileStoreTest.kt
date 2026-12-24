package com.novels.book.stories.utils

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files

class ChapterFileStoreTest {
    private fun inCache(block: (File, ChapterFileStore) -> Unit) {
        val directory = Files.createTempDirectory("chapter-test").toFile()
        try { block(directory, ChapterFileStore(directory)) }
        finally { directory.deleteRecursively() }
    }

    @Test fun idsKeepEqualTitlesSeparate() = inCache { _, cache ->
        assertNotEquals(cache.file(1, 7), cache.file(2, 7))
        assertNotEquals(cache.file(1, 7), cache.file(1, 8))
    }

    @Test fun completeDownloadIsReadable() = inCache { directory, cache ->
        val bytes = "Urdu chapter".toByteArray()
        val file = cache.write(1, 2, ByteArrayInputStream(bytes), bytes.size.toLong()) { false }
        assertEquals("Urdu chapter", file.readText())
        assertEquals(file, cache.existing(1, 2, null))
        assertEquals(1, directory.listFiles()!!.size)
    }

    @Test fun truncatedDownloadNeverBecomesCached() = inCache { directory, cache ->
        try {
            cache.write(1, 2, ByteArrayInputStream(byteArrayOf(1)), 10L) { false }
            fail("Expected incomplete download failure")
        } catch (_: IOException) { }
        assertNull(cache.existing(1, 2, null))
        assertTrue(directory.listFiles()!!.isEmpty())
    }

    @Test fun cancelledDownloadLeavesNoPartialFile() = inCache { directory, cache ->
        try {
            cache.write(1, 2, ByteArrayInputStream(byteArrayOf(1)), 1L) { true }
            fail("Expected cancellation")
        } catch (_: IOException) { }
        assertTrue(directory.listFiles()!!.isEmpty())
    }

    @Test fun interruptedWritePreservesPreviousCompleteFile() = inCache { directory, cache ->
        val old = cache.file(1, 2).apply { writeText("previous") }
        val interrupted = object : InputStream() {
            override fun read(): Int = throw IOException("Storage failure")
        }
        try {
            cache.write(1, 2, interrupted, -1L) { false }
            fail("Expected write failure")
        } catch (_: IOException) { }
        assertEquals("previous", old.readText())
        assertEquals(1, directory.listFiles()!!.size)
    }

    @Test fun recordedLegacyDownloadRemainsAvailable() = inCache { directory, cache ->
        val legacy = File(directory, "Old title_Chapter.txt").apply { writeText("saved") }
        assertEquals(legacy, cache.existing(1, 2, legacy.absolutePath))
        assertNull(cache.existing(1, 3, null))
    }

    @Test fun emptyDownloadIsRejected() = inCache { directory, cache ->
        try {
            cache.write(1, 2, ByteArrayInputStream(byteArrayOf()), 0L) { false }
            fail("Expected empty file rejection")
        } catch (_: IOException) { }
        assertTrue(directory.listFiles()!!.isEmpty())
    }
}
