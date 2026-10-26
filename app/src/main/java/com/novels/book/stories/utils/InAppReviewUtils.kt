package com.novels.book.stories.utils

import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory
import java.util.concurrent.TimeUnit

object InAppReviewUtils {

    private const val PREF_NAME = "in_app_review_prefs"
    private const val KEY_EPISODE_TRANSITIONS = "episode_transitions"
    private const val KEY_LAST_REQUEST = "last_request"

    private const val MIN_EPISODE_TRANSITIONS = 3
    private val REQUEST_INTERVAL = TimeUnit.DAYS.toMillis(7)

    private var requestInProgress = false

    fun onNextEpisode(
        activity: Activity,
        onContinue: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) return

        // Ignore repeated taps while the review flow is running.
        if (requestInProgress) return

        val prefs = activity.applicationContext.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val transitions = (
                prefs.getInt(KEY_EPISODE_TRANSITIONS, 0) + 1
                ).coerceAtMost(MIN_EPISODE_TRANSITIONS)

        prefs.edit()
            .putInt(KEY_EPISODE_TRANSITIONS, transitions)
            .apply()

        val now = System.currentTimeMillis()
        val lastRequest = prefs.getLong(KEY_LAST_REQUEST, 0L)

        val cooldownActive = lastRequest != 0L &&
                now - lastRequest < REQUEST_INTERVAL

        if (
            transitions < MIN_EPISODE_TRANSITIONS ||
            cooldownActive
        ) {
            onContinue()
            return
        }

        requestInProgress = true

        fun continueReading() {
            requestInProgress = false

            if (!activity.isFinishing && !activity.isDestroyed) {
                onContinue()
            }
        }

        val manager = ReviewManagerFactory.create(activity)

        manager.requestReviewFlow()
            .addOnCompleteListener { request ->

                if (
                    !request.isSuccessful ||
                    activity.isFinishing ||
                    activity.isDestroyed
                ) {
                    continueReading()
                    return@addOnCompleteListener
                }

                // Record a request attempt, not a submitted review.
                prefs.edit()
                    .putLong(KEY_LAST_REQUEST, System.currentTimeMillis())
                    .putInt(KEY_EPISODE_TRANSITIONS, 0)
                    .apply()

                manager.launchReviewFlow(activity, request.result)
                    .addOnCompleteListener {
                        continueReading()
                    }
            }
    }
}