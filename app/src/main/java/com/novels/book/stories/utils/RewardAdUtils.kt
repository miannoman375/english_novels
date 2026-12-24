package com.novels.book.stories.utils

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import android.util.Log
import android.widget.Toast
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.novels.book.stories.R

object RewardAdUtils {

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false


    fun loadRewardAd(context: Context) {
        if (!AdEligibility.canShowAds(context)) {
            rewardedAd = null
            return
        }

        if (rewardedAd != null || isLoading) return

        isLoading = true

        val appContext = context.applicationContext

        RewardedAd.load(
            appContext,
            appContext.getString(R.string.REWARDID),
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {

                override fun onAdLoaded(ad: RewardedAd) {
                    isLoading = false

                    rewardedAd =
                        if (AdEligibility.canShowAds(appContext)) {
                            ad
                        } else {
                            null
                        }

                    Log.d("RewardAdUtils", "Reward loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    rewardedAd = null

                    Log.w(
                        "RewardAdUtils",
                        "Reward load failed: ${error.message}"
                    )
                }
            }
        )
    }


    fun checkAndShow(
        activity: Activity,
        onAdReady: () -> Unit,
        onAdNotAvailable: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) return

        if (!AdEligibility.canShowAds(activity)) {
            rewardedAd = null
            onAdNotAvailable()
            return
        }

        if (rewardedAd != null) {
            onAdReady()
        } else {
            loadRewardAd(activity)
            onAdNotAvailable()
        }
    }


    fun showRewardAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onNavigateNext: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) return

        if (!AdEligibility.canShowAds(activity)) {
            rewardedAd = null
            onNavigateNext()
            return
        }

        val ad = rewardedAd

        if (ad == null) {
            loadRewardAd(activity)

            Toast.makeText(
                activity,
                "Ad unavailable. Please try again.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        rewardedAd = null

        val fullScreenToken = Any()
        if (!FullScreenAdGate.acquire(fullScreenToken)) {
            onNavigateNext()
            return
        }

        var rewardGiven = false
        var dismissed = false
        var navigated = false

        fun navigateIfReady() {
            if (
                rewardGiven &&
                dismissed &&
                !navigated &&
                !activity.isFinishing &&
                !activity.isDestroyed
            ) {
                navigated = true
                onNavigateNext()
            }
        }

        ad.fullScreenContentCallback =
            object : FullScreenContentCallback() {

                override fun onAdDismissedFullScreenContent() {
                    FullScreenAdGate.release(fullScreenToken)
                    dismissed = true
                    navigateIfReady()

                    loadRewardAd(activity.applicationContext)
                }

                override fun onAdFailedToShowFullScreenContent(
                    error: AdError
                ) {
                    FullScreenAdGate.release(fullScreenToken)
                    Log.w(
                        "RewardAdUtils",
                        "Reward show failed: ${error.message}"
                    )

                    Toast.makeText(
                        activity,
                        "Ad unavailable. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadRewardAd(activity.applicationContext)
                }
            }

        try {
            ad.show(activity) {
                if (!rewardGiven) {
                    rewardGiven = true
                    onRewardEarned()
                    navigateIfReady()
                }
            }
        } catch (error: Exception) {
            FullScreenAdGate.release(fullScreenToken)
            Log.w("RewardAdUtils", "Unable to show episode reward", error)
            onNavigateNext()
        }
    }
    fun clearCachedAd() {
        rewardedAd = null
    }

    private val handler = Handler(Looper.getMainLooper())

    private class CreditAttempt(
        val activity: Activity,
        val onFinished: () -> Unit
    ) {
        var cancelled = false
        var showing = false
        var finished = false
        var timeout: Runnable? = null
        var observer: LifecycleEventObserver? = null
    }

    private var creditAttempt: CreditAttempt? = null

    private fun finishCreditAttempt(attempt: CreditAttempt) {
        if (attempt.finished) return
        attempt.finished = true
        attempt.timeout?.let { handler.removeCallbacks(it) }
        attempt.observer?.let { observer ->
            (attempt.activity as? LifecycleOwner)?.lifecycle?.removeObserver(observer)
        }
        FullScreenAdGate.release(attempt)
        if (creditAttempt === attempt) creditAttempt = null
        attempt.onFinished()
    }

    /** Cancels only a pending load. An already shown ad can still deliver its earned reward. */
    fun cancelCreditRewardAd(activity: Activity) {
        val attempt = creditAttempt ?: return
        if (attempt.activity !== activity || attempt.showing) return
        attempt.cancelled = true
        finishCreditAttempt(attempt)
    }

    fun showCreditRewardAd(
        activity: Activity,
        onReward: () -> Unit,
        onFinished: () -> Unit
    ) {
        val owner = activity as? LifecycleOwner ?: run {
            onFinished()
            return
        }
        if (activity.isFinishing || activity.isDestroyed || creditAttempt != null ||
            !owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
            !AdEligibility.canEarnPassCredits(activity)
        ) {
            onFinished()
            return
        }

        val attempt = CreditAttempt(activity, onFinished)
        creditAttempt = attempt
        var rewardDelivered = false
        attempt.observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP || event == Lifecycle.Event.ON_DESTROY) {
                cancelCreditRewardAd(activity)
            }
        }
        owner.lifecycle.addObserver(attempt.observer!!)
        attempt.timeout = Runnable {
            if (!attempt.showing) {
                attempt.cancelled = true
                finishCreditAttempt(attempt)
                if (!activity.isFinishing && !activity.isDestroyed) {
                    Toast.makeText(activity, "Ad loading timed out. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        handler.postDelayed(attempt.timeout!!, 30_000L)

        RewardedAd.load(
            activity.applicationContext,
            activity.getString(R.string.REWARDID),
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    if (attempt.cancelled || attempt.finished || creditAttempt !== attempt ||
                        activity.isFinishing || activity.isDestroyed ||
                        !owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
                        !AdEligibility.canEarnPassCredits(activity)
                    ) {
                        finishCreditAttempt(attempt)
                        return
                    }
                    if (!FullScreenAdGate.acquire(attempt)) {
                        finishCreditAttempt(attempt)
                        return
                    }
                    attempt.showing = true
                    attempt.timeout?.let { handler.removeCallbacks(it) }
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            finishCreditAttempt(attempt)
                        }

                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            Log.w("CreditReward", "Show failed: ${error.message}")
                            if (!activity.isFinishing && !activity.isDestroyed) {
                                Toast.makeText(activity, "Ad unavailable. Please try again.", Toast.LENGTH_SHORT).show()
                            }
                            finishCreditAttempt(attempt)
                        }
                    }
                    try {
                        ad.show(activity) {
                            if (!rewardDelivered) {
                                rewardDelivered = true
                                onReward()
                            }
                        }
                    } catch (error: Exception) {
                        Log.w("CreditReward", "Unable to show rewarded ad", error)
                        finishCreditAttempt(attempt)
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (attempt.cancelled || attempt.finished) return
                    Log.w("CreditReward", "Load failed: ${error.message}")
                    Toast.makeText(activity, "Ad unavailable. Please try again.", Toast.LENGTH_SHORT).show()
                    finishCreditAttempt(attempt)
                }
            }
        )
    }
}
