package com.novels.book.stories.utils

import android.app.Activity
import android.content.Context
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

//    fun loadRewardAd(context: Context) {
//        if (rewardedAd != null || isLoading) return
//        if (FirebaseUtils.isAdEnable == true) {
//            val adUnitId = context.getString(R.string.REWARDID)
//            val adRequest = AdRequest.Builder().build()
//            RewardedAd.load(context, adUnitId, adRequest, object : RewardedAdLoadCallback() {
//                override fun onAdLoaded(ad: RewardedAd) {
//                    rewardedAd = ad
//                    isLoading = false
//                    Log.d("ads_con", "Ad Loaded Successfully")
//                }
//
//                override fun onAdFailedToLoad(adError: LoadAdError) {
//                    rewardedAd = null
//                    isLoading = false
//                    Log.d("ads_con", "Ad Loaded Successfully")
//                }
//            })
//        }
//    }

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

//    fun checkAndShow(activity: Activity, onAdReady: () -> Unit, onAdNotAvailable: () -> Unit) {
//        if (FirebaseUtils.isAdEnable != true) {
//            onAdNotAvailable()
//            return
//        }
//
//        if (rewardedAd != null) {
//            onAdReady()
//        } else {
//            loadRewardAd(activity)
//            onAdNotAvailable()
//        }
//    }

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

//    fun showRewardAd(
//        activity: Activity,
//        onRewardEarned: () -> Unit,
//        onNavigateNext: () -> Unit
//    ) {
//        val ad = rewardedAd ?: return
//
//        var rewardGiven = false // 🔥 KEY FIX
//
//        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
//
//            override fun onAdDismissedFullScreenContent() {
//                rewardedAd = null
//                loadRewardAd(activity)
//
//                if (rewardGiven) {
//                    onNavigateNext() // ✅ navigate ONLY AFTER dismiss
//                }
//            }
//
//            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
//                rewardedAd = null
//                loadRewardAd(activity)
//            }
//        }
//
//        ad.show(activity, OnUserEarnedRewardListener {
//            rewardGiven = true
//            onRewardEarned() // ✅ unlock ONLY
//        })
//    }

    fun showRewardAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onNavigateNext: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) return

        // Ad-free pass ke dauran episode reward show nahi karna.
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

        // Consume immediately to prevent showing the same ad twice.
        rewardedAd = null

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
                    dismissed = true
                    navigateIfReady()

                    loadRewardAd(activity.applicationContext)
                }

                override fun onAdFailedToShowFullScreenContent(
                    error: AdError
                ) {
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

        ad.show(activity) {
            if (!rewardGiven) {
                rewardGiven = true
                onRewardEarned()
                navigateIfReady()
            }
        }
    }
    fun clearCachedAd() {
        rewardedAd = null
    }

    private var creditAdBusy = false

    fun showCreditRewardAd(
        activity: Activity,
        onReward: () -> Unit,
        onFinished: () -> Unit
    ) {
        if (
            activity.isFinishing ||
            activity.isDestroyed ||
            creditAdBusy ||
            !AdEligibility.canEarnPassCredits(activity)
        ) {
            onFinished()
            return
        }

        creditAdBusy = true

        var rewardDelivered = false
        var flowFinished = false

        fun finishFlow() {
            if (flowFinished) return
            flowFinished = true
            creditAdBusy = false
            onFinished()
        }

        fun showError() {
            if (!activity.isFinishing && !activity.isDestroyed) {
                Toast.makeText(
                    activity,
                    "Ad unavailable. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        RewardedAd.load(
            activity.applicationContext,
            activity.getString(R.string.REWARDID),
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {

                override fun onAdLoaded(ad: RewardedAd) {
                    if (
                        activity.isFinishing ||
                        activity.isDestroyed ||
                        !AdEligibility.canEarnPassCredits(activity)
                    ) {
                        finishFlow()
                        return
                    }

                    ad.fullScreenContentCallback =
                        object : FullScreenContentCallback() {

                            override fun onAdDismissedFullScreenContent() {
                                finishFlow()
                            }

                            override fun onAdFailedToShowFullScreenContent(
                                error: AdError
                            ) {
                                Log.w(
                                    "CreditReward",
                                    "Show failed: ${error.message}"
                                )
                                showError()
                                finishFlow()
                            }
                        }

                    ad.show(activity) {
                        if (!rewardDelivered) {
                            rewardDelivered = true
                            onReward()
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(
                        "CreditReward",
                        "Load failed: ${error.message}"
                    )
                    showError()
                    finishFlow()
                }
            }
        )
    }

}



