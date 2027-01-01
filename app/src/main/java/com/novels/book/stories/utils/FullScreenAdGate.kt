package com.novels.book.stories.utils

/** Shared ownership for all full-screen AdMob formats; used from the main thread. */
object FullScreenAdGate {
    private var owner: Any? = null

    @Synchronized
    fun acquire(token: Any): Boolean {
        if (owner != null) return false
        owner = token
        return true
    }

    @Synchronized
    fun release(token: Any) {
        if (owner === token) owner = null
    }
}
