package com.novels.book.stories.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.novels.book.stories.activity.MainActivity
import com.novels.book.stories.R
import com.novels.book.stories.databinding.ActivitySplashScreenBinding
import com.novels.book.stories.utils.PrefUtils
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.utils.FirebaseUtils

class SplashScreen : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ///// edge to edge
        ///// edge to edge
        WindowCompat.enableEdgeToEdge(window)
        window.statusBarColor = getColor(R.color.accent_color)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true // Dark icons for light background
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, sysBars.top, 0, sysBars.bottom)
            insets
        }


        // Firebase se data fetch karein
        Log.d("SplashScreen", "Fetching Firebase data...")

        FirebaseUtils.fetchAppData { isAdEnable, apikey ->
            Log.d("SplashScreen", "Callback received - Ads: $isAdEnable, API: $apikey")

            if (isAdEnable) {
                Admobutils.load_inters(this@SplashScreen,getString(R.string.INTERSID))
                Log.d("SplashScreen", "✓ Ads are ENABLED")
                // Yahan ad load kar sakte hain
                // firebase_utils.load_inters(this@Splash_screen, getString(R.string.INTERSID))
            } else {
                Log.d("SplashScreen", "✗ Ads are DISABLED or Error occurred")
            }

            if (apikey != null) {
                Log.d("SplashScreen", "✓ API Key found: $apikey")
                // API key ko use karein
                // App_Constants.Api_Key = apikey
            } else {
                Log.d("SplashScreen", "✗ API Key NOT found")
            }

            // MainActivity ko navigate karein
            Log.d("SplashScreen", "Navigating to MainActivity...")
            val intent = if (PrefUtils.isFirstTime(this@SplashScreen)) {
                Intent(this@SplashScreen, OnBoardingScreens::class.java)
            } else {
                Intent(this@SplashScreen, MainActivity::class.java)
            }
            startActivity(intent)
            finish()
        }
    }
}