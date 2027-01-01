package com.novels.book.stories.utils

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import com.novels.book.stories.ui.rewards.ReadingRewardsSheet
import java.util.Locale
import java.util.concurrent.TimeUnit

object AdFreePassUtils {
    fun showDefaultDialog(activity: Activity) {
        showDialog(activity,
            onWatchAd = { reward, finished ->
                RewardAdUtils.showCreditRewardAd(activity, reward, finished)
            },
            onPassActivated = { Admobutils.hideAdsForPass(activity) }
        )
    }

    // Preserve the existing public API for current callers.
    fun showDialog(
        activity: Activity,
        onWatchAd: (onReward: () -> Unit, onFinished: () -> Unit) -> Unit,
        onPassActivated: () -> Unit
    ) {
        ReadingRewardsSheet.show(activity, onWatchAd, onPassActivated)
    }

    private const val KEY_LAST_HOME_OFFER = "last_home_offer"

    fun shouldOfferOnHome(context: Context): Boolean {
        if (isPassActive(context)) return false
        val last = prefs(context).getLong(KEY_LAST_HOME_OFFER, 0L)
        val now = System.currentTimeMillis()
        return last == 0L || now - last >= TimeUnit.HOURS.toMillis(24)
    }

    fun markHomeOfferShown(context: Context) {
        prefs(context).edit().putLong(KEY_LAST_HOME_OFFER, System.currentTimeMillis()).apply()
    }

    /** Updates credits immediately and the active countdown once per second.
     * The caller must cancel this subscription when its screen is stopped. */
    fun observeState(context: Context, onChange: () -> Unit): () -> Unit {
        val appContext = context.applicationContext
        val handler = Handler(Looper.getMainLooper())
        val preferences = prefs(appContext)
        var stopped = false
        lateinit var tick: Runnable
        tick = Runnable {
            if (!stopped) {
                onChange()
                handler.removeCallbacks(tick)
                handler.postDelayed(tick, 1000L)
            }
        }
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            handler.post(tick)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        handler.post(tick)
        return {
            stopped = true
            handler.removeCallbacks(tick)
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    /** Observe activation and expiry only while the owning screen is started. */
    fun observeChanges(context: Context, onChange: () -> Unit): () -> Unit {
        val appContext = context.applicationContext
        val handler = Handler(Looper.getMainLooper())
        val preferences = prefs(appContext)
        var stopped = false
        var previous: Boolean? = null
        lateinit var check: Runnable
        check = Runnable {
            if (!stopped) {
                val active = isPassActive(appContext)
                if (previous != active) {
                    previous = active
                    onChange()
                }
                handler.removeCallbacks(check)
                val remaining = getRemainingMillis(appContext)
                handler.postDelayed(check, if (active) remaining.coerceIn(1L, 60_000L) else 60_000L)
            }
        }
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            handler.post(check)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        handler.post(check)
        return {
            stopped = true
            handler.removeCallbacks(check)
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    private const val PREFS = "ad_free_pass"
    private const val KEY_CREDITS = "credits"
    private const val KEY_EXPIRY = "expiry"

    private const val REQUIRED_CREDITS = 5
    private val PASS_DURATION = TimeUnit.HOURS.toMillis(24)

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

    fun getCredits(context: Context): Int {
        return prefs(context)
            .getInt(KEY_CREDITS, 0)
            .coerceIn(0, REQUIRED_CREDITS)
    }

    fun getRemainingMillis(context: Context): Long {
        val expiry = prefs(context).getLong(KEY_EXPIRY, 0L)

        return (expiry - System.currentTimeMillis())
            .coerceAtLeast(0L)
    }

    fun isPassActive(context: Context): Boolean {
        return getRemainingMillis(context) > 0L
    }

    fun canShowAds(
        context: Context,
        firebaseAdsEnabled: Boolean,
        isPremium: Boolean = false
    ): Boolean {
        return firebaseAdsEnabled &&
                !isPremium &&
                !isPassActive(context)
    }

    @Synchronized
    internal fun addCredit(context: Context) {
        if (isPassActive(context)) return

        val currentCredits = getCredits(context)

        if (currentCredits < REQUIRED_CREDITS) {
            prefs(context).edit()
                .putInt(KEY_CREDITS, currentCredits + 1)
                .apply()
        }
    }

    @Synchronized
    internal fun activatePass(context: Context): Boolean {
        if (
            isPassActive(context) ||
            getCredits(context) < REQUIRED_CREDITS
        ) {
            return false
        }

        prefs(context).edit()
            .putInt(KEY_CREDITS, 0)
            .putLong(
                KEY_EXPIRY,
                System.currentTimeMillis() + PASS_DURATION
            )
            .apply()

        return true
    }

    fun formatRemaining(millis: Long): String {
        // Round up so a newly activated pass displays 24:00:00.
        val totalSeconds = (millis.coerceAtLeast(0L) + 999L) / 1000L

        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        return String.format(
            Locale.US,
            "%02d:%02d:%02d",
            hours,
            minutes,
            seconds
        )
    }

}
