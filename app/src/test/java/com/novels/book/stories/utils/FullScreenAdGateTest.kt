package com.novels.book.stories.utils

import org.junit.Assert.*
import org.junit.Test

class FullScreenAdGateTest {
    @Test fun onlyOwnerCanReleaseAnAdSlot() {
        val owner = Any()
        val other = Any()
        try {
            assertTrue(FullScreenAdGate.acquire(owner))
            assertFalse(FullScreenAdGate.acquire(other))
            FullScreenAdGate.release(other)
            assertFalse(FullScreenAdGate.acquire(other))
            FullScreenAdGate.release(owner)
            assertTrue(FullScreenAdGate.acquire(other))
        } finally {
            FullScreenAdGate.release(owner)
            FullScreenAdGate.release(other)
        }
    }
}
