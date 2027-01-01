package com.novels.book.stories.utils

/** UI state shared by the sheet, full screen and Home card. */
data class RewardsProgress(
    val credits: Int,
    val remainingMillis: Long,
    val busy: Boolean,
    val adsEnabled: Boolean
) {
    val active: Boolean get() = remainingMillis > 0L
    val ready: Boolean get() = !active && credits >= REQUIRED_CREDITS
    val filledSteps: Int get() = if (active) REQUIRED_CREDITS else credits.coerceIn(0, REQUIRED_CREDITS)
    val creditsNeeded: Int get() = (REQUIRED_CREDITS - credits).coerceIn(0, REQUIRED_CREDITS)
    val canWatch: Boolean get() = !active && !ready && !busy && adsEnabled
    val canActivate: Boolean get() = ready && !busy

    companion object {
        const val REQUIRED_CREDITS = 5
    }
}
