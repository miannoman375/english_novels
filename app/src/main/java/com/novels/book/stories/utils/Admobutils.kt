package com.novels.book.stories.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.WindowMetrics
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.core.view.isVisible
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
import kotlin.apply
import kotlin.let
import kotlin.run

object Admobutils {

    private const val TAG = "interstitialAd"
    private var mInterstitialAd: InterstitialAd? = null
    private var clickCounter = 0
    var nativeAd: NativeAd? = null

    private var progressDialog: Dialog? = null

    private fun showADLoading(activity: Activity) {
        if (progressDialog == null) {
            progressDialog = Dialog(activity, R.style.rounddialog)
            progressDialog?.setContentView(R.layout.item_ad_loading_progress)
            progressDialog?.setCancelable(false)
        }
        progressDialog?.show()
    }

    private fun dismissADLoading() {
        progressDialog?.dismiss()
        progressDialog = null
    }


    fun BannerAd(activity: Activity, bID: String) {
        val adcontainer = activity.findViewById<FrameLayout>(R.id.fl_banner_ad) ?: return
        val banner_placeholder = adcontainer.findViewById<View>(R.id.banner_placeholder)

        if (FirebaseUtils.isAdEnable == true) {
            // 1. Show placeholder immediately
            banner_placeholder?.visibility = View.VISIBLE

            val adview = AdView(activity)
            adview.adUnitId = bID
            val adSize = getadSize(activity, adcontainer)
            adview.setAdSize(adSize)

            // 2. Set AdListener to handle the transition
            adview.adListener = object : AdListener() {
                override fun onAdLoaded() {
                    super.onAdLoaded()
                    // Hide placeholder and add the ad only when it's actually ready
                    banner_placeholder?.visibility = View.GONE
                    adcontainer.removeAllViews()
                    adcontainer.addView(adview)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    super.onAdFailedToLoad(error)
                    // Hide everything if ad fails so there's no empty dark box
                    adcontainer.visibility = View.GONE
                }
            }

            val adRequest = AdRequest.Builder().build()
            adview.loadAd(adRequest)

        } else {
            adcontainer.visibility = View.GONE
        }
    }

    /// banner ad size
    private fun getadSize(activity: Activity, adcontainer: FrameLayout): AdSize {
        var windowMetrics: WindowMetrics? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowMetrics = activity.windowManager.currentWindowMetrics
        }
        var bounds: Rect? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            bounds = windowMetrics?.bounds
        }
        var adwidthpixel = adcontainer.width.toFloat()
        if (adwidthpixel == 0f) {
            if (bounds != null) {
                adwidthpixel = bounds.width().toFloat()
            }
        }

        val density = activity.resources.displayMetrics.density
        val adwidth = (adwidthpixel / density).toInt()

        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adwidth)

    }


    ///// load Interstitial
    fun load_inters(activity: Activity, adunitID: String) {
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            activity,
            adunitID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    super.onAdLoaded(ad)
                    mInterstitialAd = ad
                    Log.d("ad_check", "Ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    super.onAdFailedToLoad(error)
                    mInterstitialAd = null
                    Log.d("ad_check", "Ad failed to load: ${error.message}")
                }
            }
        )
    }


    ///// Show Interstitial
    fun showInterst(activity: Activity, adUnitId: String, onComplete: () -> Unit) {
        if (FirebaseUtils.isAdEnable != true) {
            onComplete()
            return
        }
        if (mInterstitialAd != null) {
            showADLoading(activity)
            Handler(Looper.getMainLooper()).postDelayed({
                mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        Log.d("ad_check", "Ad dismissed")
                        dismissADLoading()
                        // Reload the next ad
                        onComplete()
                        mInterstitialAd = null
                        load_inters(activity, adUnitId)
                    }

                    override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                        dismissADLoading()
                        Log.d("ad_check", "Ad failed to show: ${p0.message}")
                        mInterstitialAd = null
                        onComplete()
                    }

                    override fun onAdShowedFullScreenContent() {
                        dismissADLoading()
                        Log.d("ad_check", "Ad showed")
                    }
                }
                mInterstitialAd?.show(activity)
            }, 800)

        } else {
            Log.d("ad_check", "Ad not ready, calling callback directly")
            onComplete()
            load_inters(activity, adUnitId)
        }
    }

    //// handle Click
    fun handleClick(activity: Activity, adUnitId: String, onComplete: () -> Unit) {
        if (FirebaseUtils.isAdEnable != true) {
            onComplete()
            return
        }
        clickCounter++
        if (clickCounter == 5) {
            clickCounter = 0
            showInterst(activity, adUnitId, onComplete)
        } else {
            onComplete()
        }
    }


    fun loadNativeAd(activity: Activity, adUnitId: String) {
        val framelayout = activity.findViewById<FrameLayout>(R.id.fl_native_ad)
        val placeholder = framelayout?.findViewById<View>(R.id.native_placeholder)

        if (FirebaseUtils.isAdEnable == true) {
            placeholder?.visibility = View.VISIBLE
            val builder = AdLoader.Builder(activity, adUnitId)

            builder.forNativeAd { ad ->
                if (activity.isDestroyed) {
                    ad.destroy()
                    return@forNativeAd
                }

                nativeAd?.destroy()
                nativeAd = ad


                @SuppressLint("InflateParams")
                val adView = activity.layoutInflater.inflate(
                    R.layout.item_native_ad_layout,
                    null
                ) as NativeAdView
                populateUnifiedNativeAdView(ad, adView)

                framelayout?.apply {
                    removeAllViews()
                    addView(adView)
                }
            }

            val adLoader = builder.withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                }
            }).withNativeAdOptions(
                NativeAdOptions.Builder().build()
            ).build()

            adLoader.loadAd(AdRequest.Builder().build())
        } else {
            framelayout.visibility = View.GONE
        }
    }

    @SuppressLint("SetTextI18n")
    private fun populateUnifiedNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {

        adView.mediaView = adView.findViewById(R.id.ad_media)
        adView.headlineView = adView.findViewById(R.id.ad_headline)
        adView.bodyView = adView.findViewById(R.id.ad_body)
        adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
        adView.iconView = adView.findViewById(R.id.ad_app_icon)
        adView.priceView = adView.findViewById(R.id.ad_price)
        adView.starRatingView = adView.findViewById(R.id.ad_stars)
        adView.storeView = adView.findViewById(R.id.ad_store)
        adView.advertiserView = adView.findViewById(R.id.ad_advertiser)

        (adView.headlineView as? TextView)?.text = nativeAd.headline
        adView.mediaView?.setMediaContent(nativeAd.mediaContent)

        nativeAd.body?.let {
            adView.bodyView?.apply {
                isVisible = true
                (this as TextView).text = it
            }
        } ?: run {
            adView.bodyView?.isVisible = false
        }

        nativeAd.callToAction?.let {
            adView.callToActionView?.apply {
                isVisible = true
                (this as Button).text = it
            }
        } ?: run {
            adView.callToActionView?.isVisible = false
        }

        nativeAd.icon?.let {
            adView.iconView?.apply {
                isVisible = true
                (this as ImageView).setImageDrawable(it.drawable)
            }
        } ?: run {
            adView.iconView?.isVisible = false
        }

        nativeAd.price?.let {
            adView.priceView?.apply {
                isVisible = true
                (this as TextView).text = it
            }
        } ?: run {
            adView.priceView?.isVisible = false
        }

        nativeAd.store?.let {
            adView.storeView?.apply {
                isVisible = true
                (this as TextView).text = it
            }
        } ?: run {
            adView.storeView?.isVisible = false
        }

        nativeAd.starRating?.let {
            adView.starRatingView?.apply {
                isVisible = true
                (this as RatingBar).rating = it.toFloat()
            }
        } ?: run {
            adView.starRatingView?.isVisible = false
        }

        nativeAd.advertiser?.let {
            adView.advertiserView?.apply {
                isVisible = true
                (this as TextView).text = it
            }
        } ?: run {
            adView.advertiserView?.isVisible = false
        }

        adView.setNativeAd(nativeAd)
    }

}