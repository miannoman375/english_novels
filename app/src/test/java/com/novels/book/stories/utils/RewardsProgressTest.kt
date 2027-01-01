package com.novels.book.stories.utils

import org.junit.Assert.*
import org.junit.Test

class RewardsProgressTest {
    @Test fun partialCreditsDoNotStartThePass() {
        val state = RewardsProgress(3, 0L, false, true)
        assertFalse(state.active)
        assertFalse(state.ready)
        assertEquals(2, state.creditsNeeded)
        assertEquals(3, state.filledSteps)
        assertTrue(state.canWatch)
        assertFalse(state.canActivate)
    }

    @Test fun fifthCreditRequiresManualActivation() {
        val state = RewardsProgress(5, 0L, false, true)
        assertFalse(state.active)
        assertTrue(state.ready)
        assertFalse(state.canWatch)
        assertTrue(state.canActivate)
    }

    @Test fun readyCreditsCanBeActivatedWhileAdsAreDisabled() {
        assertTrue(RewardsProgress(5, 0L, false, false).canActivate)
        assertFalse(RewardsProgress(3, 0L, false, false).canWatch)
    }

    @Test fun activePassDisablesEarningAndActivation() {
        val state = RewardsProgress(0, 86_400_000L, false, true)
        assertTrue(state.active)
        assertEquals(5, state.filledSteps)
        assertFalse(state.canWatch)
        assertFalse(state.canActivate)
    }

    @Test fun expiryReturnsToEarningWithoutAutoWatching() {
        val state = RewardsProgress(0, 0L, false, true)
        assertFalse(state.active)
        assertFalse(state.ready)
        assertTrue(state.canWatch)
        assertEquals(5, state.creditsNeeded)
    }

    @Test fun busyStatePreventsDuplicateActions() {
        assertFalse(RewardsProgress(3, 0L, true, true).canWatch)
        assertFalse(RewardsProgress(5, 0L, true, true).canActivate)
    }

    @Test fun stepCountIsAlwaysBetweenZeroAndFive() {
        assertEquals(0, RewardsProgress(-1, 0L, false, true).filledSteps)
        assertEquals(5, RewardsProgress(99, 0L, false, true).filledSteps)
    }
}
