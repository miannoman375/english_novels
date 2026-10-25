package com.novels.book.stories.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.novels.book.stories.R
import com.novels.book.stories.databinding.ActivitySplashScreenBinding
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.utils.FirebaseUtils
import com.novels.book.stories.utils.PrefUtils
import com.novels.book.stories.utils.RewardAdUtils

class SplashScreen : BaseActivity() {

    private lateinit var binding: ActivitySplashScreenBinding
    private var hasNavigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge(binding.root)

        setupSplashInsets()
        fetchAppConfiguration()
    }

    private fun setupSplashInsets() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowCompat.getInsetsController(
            window,
            binding.root
        ).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) {
                view, insets ->

            val safeInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                safeInsets.left,
                safeInsets.top,
                safeInsets.right,
                safeInsets.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun fetchAppConfiguration() {
        FirebaseUtils.fetchAppData { isAdEnable, apiKey ->

            runOnUiThread {
                if (!isFinishing && !isDestroyed && !hasNavigated) {

                    // Save configuration using your existing PrefUtils.
                    PrefUtils.setCachedAdsEnabled(
                        this@SplashScreen,
                        isAdEnable
                    )

                    if (!apiKey.isNullOrBlank()) {
                        PrefUtils.setCachedApiKey(
                            this@SplashScreen,
                            apiKey
                        )
                    }

                    if (isAdEnable) {
                        Admobutils.load_inters(
                            this@SplashScreen,
                            getString(R.string.INTERSID)
                        )

                        RewardAdUtils.loadRewardAd(
                            this@SplashScreen
                        )
                    }

                    openNextScreen()
                }
            }
        }
    }

    private fun openNextScreen() {
        if (hasNavigated || isFinishing || isDestroyed) return

        hasNavigated = true

        val destination = if (PrefUtils.isFirstTime(this)) {
            OnBoardingScreens::class.java
        } else {
            MainActivity::class.java
        }

        startActivity(Intent(this, destination))
        finish()
    }
}