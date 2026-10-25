package com.novels.book.stories.activity

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds

class MyNovelsApp() : Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) { initializationStatus ->
            val statusMap = initializationStatus.adapterStatusMap
            for (adapterClass in statusMap.keys) {
                val status = statusMap[adapterClass]
                Log.d("AdMob", "Adapter: $adapterClass, Status: ${status?.initializationState}, Description: ${status?.description}")
            }
            Log.d("AdMob", "✓ AdMob Initialized Successfully")
        }
    }
}