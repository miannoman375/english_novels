package com.novels.book.stories.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.novels.book.stories.R
import java.lang.ref.WeakReference
import java.util.WeakHashMap

object Admobutils {

    private const val TAG = "Admobutils"

    private const val CLICKS_PER_INTERSTITIAL = 5
    private const val AD_CACHE_DURATION = 55 * 60 * 1000L

    private val mainHandler = Handler(Looper.getMainLooper())

    private var mInterstitialAd: InterstitialAd? = null
    private var interstitialUnitId: String? = null
    private var interstitialLoadedAt = 0L
    private var isInterstitialLoading = false
    private var isInterstitialShowing = false
    private var interstitialGeneration = 0

    private var clickCounter = 0

    // Kept for compatibility with existing code.
    var nativeAd: NativeAd? = null

    private val bannerPlacements = WeakHashMap<Activity, String>()
    private val nativePlacements = WeakHashMap<Activity, String>()

    private val banners =
        WeakHashMap<Activity, WeakReference<AdView>>()

    private val nativeAds =
        WeakHashMap<Activity, NativeAd>()

    private val bannerRequests =
        WeakHashMap<Activity, Any>()

    private val nativeRequests =
        WeakHashMap<Activity, Any>()

    private val trackedActivities =
        WeakHashMap<Activity, Boolean>()

    private fun isActivityUsable(activity: Activity): Boolean {
        return !activity.isFinishing && !activity.isDestroyed
    }

    private fun canRequestAds(activity: Activity): Boolean {
        return isActivityUsable(activity) &&
                AdEligibility.canShowAds(activity)
    }

    private fun hasFreshInterstitial(adUnitId: String): Boolean {
        return mInterstitialAd != null &&
                interstitialUnitId == adUnitId &&
                android.os.SystemClock.elapsedRealtime() -
                interstitialLoadedAt < AD_CACHE_DURATION
    }

    // ---------------------------------------------------------
    // Banner
    // ---------------------------------------------------------

    fun BannerAd(activity: Activity, bID: String) {
        val container =
            activity.findViewById<FrameLayout>(R.id.fl_banner_ad)
                ?: return

        trackedActivities[activity] = true
        bannerPlacements[activity] = bID

        if (!canRequestAds(activity)) {
            removeBanner(activity)
            return
        }

        // Prevent duplicate banner requests on the same activity.
        if (banners[activity]?.get() != null) {
            container.visibility = View.VISIBLE
            return
        }

        val placeholder =
            container.findViewById<View>(R.id.banner_placeholder)

        container.visibility = View.VISIBLE
        placeholder?.visibility = View.VISIBLE

        val requestToken = Any()
        bannerRequests[activity] = requestToken

        val adView = AdView(activity).apply {
            adUnitId = bID
            setAdSize(getAdSize(activity, container))
        }

        banners[activity] = WeakReference(adView)

        // Attach before loading so the view has a lifecycle owner
        // through its containing Activity layout.
        container.addView(adView)

        adView.adListener = object : AdListener() {

            override fun onAdLoaded() {
                if (
                    bannerRequests[activity] !== requestToken ||
                    !canRequestAds(activity)
                ) {
                    adView.destroy()

                    if (bannerRequests[activity] === requestToken) {
                        removeBanner(activity)
                    }
                    return
                }

                placeholder?.visibility = View.GONE
                container.visibility = View.VISIBLE
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                Log.w(TAG, "Banner failed: ${error.message}")

                if (bannerRequests[activity] === requestToken) {
                    removeBanner(activity)
                } else {
                    adView.destroy()
                }
            }
        }

        adView.loadAd(AdRequest.Builder().build())
    }

    private fun getAdSize(
        activity: Activity,
        container: FrameLayout
    ): AdSize {
        val density = activity.resources.displayMetrics.density

        val availableWidth = if (container.width > 0) {
            container.width -
                    container.paddingLeft -
                    container.paddingRight
        } else {
            activity.resources.displayMetrics.widthPixels
        }

        val widthDp = (availableWidth / density)
            .toInt()
            .coerceAtLeast(1)

        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
            activity,
            widthDp
        )
    }

    private fun removeBanner(activity: Activity) {
        bannerRequests.remove(activity)

        banners.remove(activity)?.get()?.destroy()

        activity.findViewById<FrameLayout>(R.id.fl_banner_ad)?.apply {
            removeAllViews()
            visibility = View.GONE
        }
    }

    // ---------------------------------------------------------
    // Interstitial
    // ---------------------------------------------------------

    fun load_inters(activity: Activity, adunitID: String) {
        if (!canRequestAds(activity)) {
            clearInterstitialCache()
            return
        }

        if (
            isInterstitialLoading ||
            isInterstitialShowing ||
            hasFreshInterstitial(adunitID)
        ) {
            return
        }

        mInterstitialAd = null
        isInterstitialLoading = true

        val generation = interstitialGeneration
        val appContext = activity.applicationContext

        InterstitialAd.load(
            appContext,
            adunitID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {
                    // Ignore requests invalidated by pass activation.
                    if (generation != interstitialGeneration) return

                    isInterstitialLoading = false

                    if (!AdEligibility.canShowAds(appContext)) {
                        mInterstitialAd = null
                        return
                    }

                    mInterstitialAd = ad
                    interstitialUnitId = adunitID
                    interstitialLoadedAt =
                        android.os.SystemClock.elapsedRealtime()

                    Log.d(TAG, "Interstitial loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (generation != interstitialGeneration) return

                    isInterstitialLoading = false
                    mInterstitialAd = null

                    Log.w(TAG, "Interstitial failed: ${error.message}")
                }
            }
        )
    }

    fun showInterst(
        activity: Activity,
        adUnitId: String,
        onComplete: () -> Unit
    ) {
        if (
            !canRequestAds(activity) ||
            isInterstitialShowing
        ) {
            onComplete()
            return
        }

        if (!hasFreshInterstitial(adUnitId)) {
            mInterstitialAd = null
            load_inters(activity, adUnitId)
            onComplete()
            return
        }

        val ad = mInterstitialAd ?: run {
            onComplete()
            return
        }

        // A loaded ad must only be shown once.
        val fullScreenToken = Any()
        if (!FullScreenAdGate.acquire(fullScreenToken)) {
            onComplete()
            return
        }
        mInterstitialAd = null
        isInterstitialShowing = true

        var completed = false

        fun completeFlow() {
            if (completed) return

            completed = true
            FullScreenAdGate.release(fullScreenToken)
            isInterstitialShowing = false

            // Clear state before navigating.
            if (canRequestAds(activity)) {
                load_inters(activity, adUnitId)
            }

            onComplete()
        }

        ad.fullScreenContentCallback =
            object : FullScreenContentCallback() {

                override fun onAdDismissedFullScreenContent() {
                    completeFlow()
                }

                override fun onAdFailedToShowFullScreenContent(
                    error: AdError
                ) {
                    Log.w(
                        TAG,
                        "Interstitial show failed: ${error.message}"
                    )

                    completeFlow()
                }
            }

        // Recheck immediately before showing.
        if (!canRequestAds(activity)) {
            completeFlow()
            return
        }

        try {
            ad.show(activity)
        } catch (error: Exception) {
            Log.w(TAG, "Unable to show interstitial", error)
            completeFlow()
        }
    }

    fun handleClick(
        activity: Activity,
        adUnitId: String,
        onComplete: () -> Unit
    ) {
        if (!canRequestAds(activity)) {
            clickCounter = 0
            onComplete()
            return
        }

        clickCounter++

        if (clickCounter >= CLICKS_PER_INTERSTITIAL) {
            clickCounter = 0
            showInterst(activity, adUnitId, onComplete)
        } else {
            onComplete()

            if (canRequestAds(activity)) {
                load_inters(activity, adUnitId)
            }
        }
    }

    private fun clearInterstitialCache() {
        interstitialGeneration++

        mInterstitialAd = null
        interstitialUnitId = null
        interstitialLoadedAt = 0L
        isInterstitialLoading = false
        clickCounter = 0
    }

    // ---------------------------------------------------------
    // Native
    // ---------------------------------------------------------

    fun loadNativeAd(activity: Activity, adUnitId: String) {
        val container =
            activity.findViewById<FrameLayout>(R.id.fl_native_ad)
                ?: return

        trackedActivities[activity] = true
        nativePlacements[activity] = adUnitId

        if (!canRequestAds(activity)) {
            removeNativeAd(activity)
            return
        }

        if (
            nativeAds.containsKey(activity) ||
            nativeRequests.containsKey(activity)
        ) {
            container.visibility = View.VISIBLE
            return
        }

        val requestToken = Any()
        nativeRequests[activity] = requestToken

        val placeholder =
            container.findViewById<View>(R.id.native_placeholder)

        container.visibility = View.VISIBLE
        placeholder?.visibility = View.VISIBLE

        AdLoader.Builder(activity.applicationContext, adUnitId)
            .forNativeAd { ad ->
                if (
                    nativeRequests[activity] !== requestToken ||
                    !canRequestAds(activity)
                ) {
                    ad.destroy()

                    if (nativeRequests[activity] === requestToken) {
                        removeNativeAd(activity)
                    }

                    return@forNativeAd
                }

                nativeRequests.remove(activity)

                nativeAds.remove(activity)?.destroy()
                nativeAds[activity] = ad
                nativeAd = ad

                @SuppressLint("InflateParams")
                val adView = activity.layoutInflater.inflate(
                    R.layout.item_native_ad_layout,
                    container,
                    false
                ) as NativeAdView

                populateUnifiedNativeAdView(ad, adView)

                container.removeAllViews()
                container.addView(adView)
                container.visibility = View.VISIBLE
            }
            .withAdListener(object : AdListener() {

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Native failed: ${error.message}")

                    if (nativeRequests[activity] === requestToken) {
                        nativeRequests.remove(activity)
                        placeholder?.visibility = View.GONE
                        container.visibility = View.GONE
                    }
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder().build()
            )
            .build()
            .loadAd(AdRequest.Builder().build())
    }

    private fun removeNativeAd(activity: Activity) {
        nativeRequests.remove(activity)

        val ad = nativeAds.remove(activity)

        if (nativeAd === ad) {
            nativeAd = null
        }

        ad?.destroy()

        activity.findViewById<FrameLayout>(R.id.fl_native_ad)?.apply {
            removeAllViews()
            visibility = View.GONE
        }
    }

    private fun populateUnifiedNativeAdView(
        ad: NativeAd,
        adView: NativeAdView
    ) {
        adView.mediaView = adView.findViewById(R.id.ad_media)
        adView.headlineView = adView.findViewById(R.id.ad_headline)
        adView.bodyView = adView.findViewById(R.id.ad_body)
        adView.callToActionView =
            adView.findViewById(R.id.ad_call_to_action)
        adView.iconView = adView.findViewById(R.id.ad_app_icon)
        adView.priceView = adView.findViewById(R.id.ad_price)
        adView.starRatingView = adView.findViewById(R.id.ad_stars)
        adView.storeView = adView.findViewById(R.id.ad_store)
        adView.advertiserView =
            adView.findViewById(R.id.ad_advertiser)

        (adView.headlineView as? TextView)?.text = ad.headline

        adView.mediaView?.mediaContent = ad.mediaContent

        bindText(adView.bodyView, ad.body)
        bindText(adView.callToActionView, ad.callToAction)
        bindText(adView.priceView, ad.price)
        bindText(adView.storeView, ad.store)
        bindText(adView.advertiserView, ad.advertiser)

        (adView.iconView as? ImageView)?.apply {
            if (ad.icon != null) {
                setImageDrawable(ad.icon?.drawable)
                visibility = View.VISIBLE
            } else {
                visibility = View.GONE
            }
        }

        (adView.starRatingView as? RatingBar)?.apply {
            val stars = ad.starRating

            if (stars != null) {
                rating = stars.toFloat()
                visibility = View.VISIBLE
            } else {
                visibility = View.GONE
            }
        }

        adView.setNativeAd(ad)
    }

    private fun bindText(view: View?, value: String?) {
        view?.visibility =
            if (value.isNullOrBlank()) View.GONE else View.VISIBLE

        when (view) {
            is Button -> view.text = value
            is TextView -> view.text = value
        }
    }

    // ---------------------------------------------------------
    // Pass activation and Activity lifecycle
    // ---------------------------------------------------------

    /**
     * Call immediately after activating the pass.
     * Removes ads from all Activities tracked by this utility.
     */
    fun hideAdsForPass(activity: Activity) {
        runOnMain {
            clearInterstitialCache()
            RewardAdUtils.clearCachedAd()

            val activities = trackedActivities.keys.toList()

            activities.forEach { trackedActivity ->
                removeBanner(trackedActivity)
                removeNativeAd(trackedActivity)
            }

            // Also handles the caller if it had no tracked request.
            removeBanner(activity)
            removeNativeAd(activity)
        }
    }

    fun pauseBanner(activity: Activity) {
        banners[activity]?.get()?.pause()
    }

    fun resumeBanner(activity: Activity) {
        refreshAds(activity)
        banners[activity]?.get()?.resume()
    }

    fun refreshAds(activity: Activity) {
        if (!isActivityUsable(activity)) return
        if (!AdEligibility.canShowAds(activity)) {
            removeBanner(activity)
            removeNativeAd(activity)
            return
        }

        bannerPlacements[activity]?.let { BannerAd(activity, it) }
        nativePlacements[activity]?.let { loadNativeAd(activity, it) }
    }

    /**
     * Call from Activity.onDestroy().
     */
    fun releaseAds(activity: Activity) {
        removeBanner(activity)
        removeNativeAd(activity)
        trackedActivities.remove(activity)
        bannerPlacements.remove(activity)
        nativePlacements.remove(activity)
    }

    private fun runOnMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post { action() }
        }
    }
}