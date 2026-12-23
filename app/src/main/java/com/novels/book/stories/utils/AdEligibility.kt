package com.novels.book.stories.utils

import android.content.Context

object AdEligibility {

    fun canShowAds(context: Context): Boolean {
        return FirebaseUtils.isAdEnable == true &&
                !AdFreePassUtils.isPassActive(context)
    }

    fun canEarnPassCredits(context: Context): Boolean {
        return canShowAds(context) &&
                AdFreePassUtils.getCredits(context) < 5
    }
}