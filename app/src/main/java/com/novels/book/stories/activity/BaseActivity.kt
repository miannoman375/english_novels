package com.novels.book.stories.activity

import android.graphics.Color
import android.os.Build
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.novels.book.stories.R

abstract class BaseActivity : AppCompatActivity() {

    fun setupEdgeToEdge(view: View) {
        applyLightSystemBars(
            view = view,
            includeBottomInset = true
        )
    }

    fun setupMainActivityEdgeToEdge(view: View) {
        applyLightSystemBars(
            view = view,
            includeBottomInset = false
        )
    }

    @Suppress("DEPRECATION")
    private fun applyLightSystemBars(
        view: View,
        includeBottomInset: Boolean
    ) {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Transparent bars show the same cream background underneath.
        val backgroundColor = ContextCompat.getColor(
            this,
            R.color.primary_bg
        )

        window.decorView.setBackgroundColor(backgroundColor)
        view.setBackgroundColor(backgroundColor)

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }

        // Preserve the layout's existing padding.
        val initialLeft = view.paddingLeft
        val initialTop = view.paddingTop
        val initialRight = view.paddingRight
        val initialBottom = view.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val safeInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            v.setPadding(
                initialLeft + safeInsets.left,
                initialTop + safeInsets.top,
                initialRight + safeInsets.right,
                initialBottom + if (includeBottomInset) {
                    safeInsets.bottom
                } else {
                    0
                }
            )

            insets
        }

        ViewCompat.requestApplyInsets(view)
    }
}