package com.novels.book.stories.utils

import java.io.File
import java.io.IOException
import java.io.InputStream

/** ID-based cache. Only complete downloads are promoted to a readable filename. */
class ChapterFileStore(private val directory: File) {
    fun file(novelId: Int, chapterId: Int): File =
        File(directory, "novel_${novelId}_chapter_${chapterId}.txt")

    fun existing(novelId: Int, chapterId: Int, recordedPath: String?): File? {
        val current = file(novelId, chapterId)
        if (current.isFile && current.length() > 0L) return current
        // Only trust legacy paths recorded for this chapter in Room, never title matches.
        val legacy = recordedPath?.let { File(it) } ?: return null
        return legacy.takeIf {
            it.canonicalFile.parentFile == directory.canonicalFile &&
                it.isFile && it.length() > 0L
        }
    }

    fun write(
        novelId: Int,
        chapterId: Int,
        input: InputStream,
        expectedBytes: Long,
        cancelled: () -> Boolean
    ): File {
        val staging = File.createTempFile("chapter_", ".part", directory)
        try {
            val count = staging.outputStream().use { output ->
                val buffer = ByteArray(8192)
                var total = 0L
                while (true) {
                    if (cancelled()) throw IOException("Chapter download cancelled")
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    total += read
                }
                output.fd.sync()
                total
            }
            if (count == 0L || (expectedBytes >= 0L && count != expectedBytes)) {
                throw IOException("Incomplete chapter download")
            }
            if (cancelled()) throw IOException("Chapter download cancelled")
            val target = file(novelId, chapterId)
            if (!staging.renameTo(target)) throw IOException("Unable to save chapter")
            return target
        } finally {
            staging.delete()
        }
    }
}
