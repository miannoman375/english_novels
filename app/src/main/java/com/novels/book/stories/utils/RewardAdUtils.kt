package com.novels.book.stories.utils

import android.app.Activity
import android.content.Context
import android.util.Log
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
        if (rewardedAd != null || isLoading) return
        if (FirebaseUtils.isAdEnable == true) {
            val adUnitId = context.getString(R.string.REWARDID)
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(context, adUnitId, adRequest, object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isLoading = false
                    Log.d("ads_con", "Ad Loaded Successfully")
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    rewardedAd = null
                    isLoading = false
                    Log.d("ads_con", "Ad Loaded Successfully")
                }
            })
        }
    }

    fun checkAndShow(activity: Activity, onAdReady: () -> Unit, onAdNotAvailable: () -> Unit) {
        if (FirebaseUtils.isAdEnable != true) {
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
        val ad = rewardedAd ?: return

        var rewardGiven = false // 🔥 KEY FIX

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {

            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewardAd(activity)

                if (rewardGiven) {
                    onNavigateNext() // ✅ navigate ONLY AFTER dismiss
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                loadRewardAd(activity)
            }
        }

        ad.show(activity, OnUserEarnedRewardListener {
            rewardGiven = true
            onRewardEarned() // ✅ unlock ONLY
        })
    }

}



