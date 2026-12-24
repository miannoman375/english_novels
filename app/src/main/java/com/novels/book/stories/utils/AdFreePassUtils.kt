package com.novels.book.stories.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.content.SharedPreferences
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import java.lang.ref.WeakReference
import java.util.WeakHashMap
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.novels.book.stories.R
import java.util.Locale
import java.util.concurrent.TimeUnit

object AdFreePassUtils {

    private val dialogs = WeakHashMap<Activity, WeakReference<Dialog>>()

    fun showDefaultDialog(activity: Activity) {
        showDialog(
            activity,
            onWatchAd = { reward, finished ->
                RewardAdUtils.showCreditRewardAd(activity, reward, finished)
            },
            onPassActivated = { Admobutils.hideAdsForPass(activity) }
        )
    }

    /** Observe activation and expiry only while the owning screen is started. */
    fun observeChanges(context: Context, onChange: () -> Unit): () -> Unit {
        val appContext = context.applicationContext
        val handler = Handler(Looper.getMainLooper())
        val preferences = prefs(appContext)
        var stopped = false
        var previous: Boolean? = null
        lateinit var check: Runnable
        check = Runnable {
            if (!stopped) {
                val active = isPassActive(appContext)
                if (previous != active) {
                    previous = active
                    onChange()
                }
                handler.removeCallbacks(check)
                val remaining = getRemainingMillis(appContext)
                handler.postDelayed(check, if (active) remaining.coerceIn(1L, 60_000L) else 60_000L)
            }
        }
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            handler.post(check)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        handler.post(check)
        return {
            stopped = true
            handler.removeCallbacks(check)
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    private const val PREFS = "ad_free_pass"
    private const val KEY_CREDITS = "credits"
    private const val KEY_EXPIRY = "expiry"

    private const val REQUIRED_CREDITS = 5
    private val PASS_DURATION = TimeUnit.HOURS.toMillis(24)

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

    fun getCredits(context: Context): Int {
        return prefs(context)
            .getInt(KEY_CREDITS, 0)
            .coerceIn(0, REQUIRED_CREDITS)
    }

    fun getRemainingMillis(context: Context): Long {
        val expiry = prefs(context).getLong(KEY_EXPIRY, 0L)

        return (expiry - System.currentTimeMillis())
            .coerceAtLeast(0L)
    }

    fun isPassActive(context: Context): Boolean {
        return getRemainingMillis(context) > 0L
    }

    fun canShowAds(
        context: Context,
        firebaseAdsEnabled: Boolean,
        isPremium: Boolean = false
    ): Boolean {
        return firebaseAdsEnabled &&
                !isPremium &&
                !isPassActive(context)
    }

    @Synchronized
    private fun addCredit(context: Context) {
        if (isPassActive(context)) return

        val currentCredits = getCredits(context)

        if (currentCredits < REQUIRED_CREDITS) {
            prefs(context).edit()
                .putInt(KEY_CREDITS, currentCredits + 1)
                .apply()
        }
    }

    @Synchronized
    private fun activatePass(context: Context): Boolean {
        if (
            isPassActive(context) ||
            getCredits(context) < REQUIRED_CREDITS
        ) {
            return false
        }

        prefs(context).edit()
            .putInt(KEY_CREDITS, 0)
            .putLong(
                KEY_EXPIRY,
                System.currentTimeMillis() + PASS_DURATION
            )
            .apply()

        return true
    }

    private fun formatRemaining(millis: Long): String {
        // Round up so a newly activated pass displays 24:00:00.
        val totalSeconds = (millis.coerceAtLeast(0L) + 999L) / 1000L

        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        return String.format(
            Locale.US,
            "%02d:%02d:%02d",
            hours,
            minutes,
            seconds
        )
    }

    fun showDialog(
        activity: Activity,
        onWatchAd: (
            onReward: () -> Unit,
            onFinished: () -> Unit
        ) -> Unit,
        onPassActivated: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed || dialogs[activity]?.get()?.isShowing == true) return

        val dialog = Dialog(activity, R.style.rounddialog)
        dialog.setContentView(R.layout.dialog_ad_free_pass)
        dialog.setCancelable(true)
        dialogs[activity] = WeakReference(dialog)
        val owner = activity as? LifecycleOwner
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) dialog.dismiss()
        }
        owner?.lifecycle?.addObserver(lifecycleObserver)

        val creditText =
            dialog.findViewById<TextView>(
                R.id.pass_credit_progress
            )

        val statusText =
            dialog.findViewById<TextView>(
                R.id.pass_status
            )

        val progressBar =
            dialog.findViewById<LinearProgressIndicator>(
                R.id.pass_progress_bar
            )

        val watchButton =
            dialog.findViewById<MaterialButton>(
                R.id.pass_watch_btn
            )

        val activateButton =
            dialog.findViewById<MaterialButton>(
                R.id.pass_activate_btn
            )

        val closeButton =
            dialog.findViewById<MaterialButton>(
                R.id.pass_close_btn
            )

        var timer: CountDownTimer? = null
        var busy = false

        fun render() {
            val active = isPassActive(activity)
            val credits = getCredits(activity)

            creditText.text = activity.getString(
                R.string.pass_credit_count,
                credits,
                REQUIRED_CREDITS
            )

            progressBar.max = REQUIRED_CREDITS
            progressBar.progress =
                if (active) REQUIRED_CREDITS else credits

            statusText.text = when {
                active -> activity.getString(
                    R.string.pass_remaining,
                    formatRemaining(getRemainingMillis(activity))
                )

                credits >= REQUIRED_CREDITS ->
                    activity.getString(R.string.pass_ready)

                else ->
                    activity.getString(R.string.pass_not_active)
            }

            watchButton.visibility =
                if (!active && credits < REQUIRED_CREDITS) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            activateButton.visibility =
                if (!active && credits >= REQUIRED_CREDITS) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            watchButton.isEnabled =
                !busy && !active && credits < REQUIRED_CREDITS

            activateButton.isEnabled =
                !busy && !active && credits >= REQUIRED_CREDITS

            watchButton.setText(
                if (busy) {
                    R.string.pass_loading
                } else {
                    R.string.pass_watch
                }
            )

            closeButton.setText(
                if (active) {
                    R.string.pass_continue
                } else {
                    R.string.pass_maybe_later
                }
            )

            // User can leave while an ad is loading.
            // Earned rewards are still saved by the callback.
            closeButton.isEnabled = true
            dialog.setCancelable(true)
        }

        fun startTimer() {
            timer?.cancel()
            timer = null

            val remaining = getRemainingMillis(activity)
            if (remaining <= 0L) return

            timer = object : CountDownTimer(remaining, 1000L) {

                override fun onTick(millisUntilFinished: Long) {
                    if (
                        activity.isFinishing ||
                        activity.isDestroyed ||
                        !dialog.isShowing
                    ) {
                        cancel()
                        return
                    }

                    render()
                }

                override fun onFinish() {
                    if (
                        !activity.isFinishing &&
                        !activity.isDestroyed &&
                        dialog.isShowing
                    ) {
                        render()

                        // Handle a small timing difference at expiry.
                        if (isPassActive(activity)) {
                            startTimer()
                        }
                    }
                }
            }.start()
        }

        watchButton.setOnClickListener {
            if (
                busy ||
                isPassActive(activity) ||
                getCredits(activity) >= REQUIRED_CREDITS
            ) {
                return@setOnClickListener
            }

            busy = true
            render()

            var rewardHandled = false

            onWatchAd(
                {
                    activity.runOnUiThread {
                        // One credit per earned reward attempt.
                        if (!rewardHandled) {
                            rewardHandled = true
                            addCredit(activity.applicationContext)
                        }

                        if (
                            !activity.isFinishing &&
                            !activity.isDestroyed &&
                            dialog.isShowing
                        ) {
                            render()
                        }
                    }
                },
                {
                    activity.runOnUiThread {
                        busy = false

                        if (
                            !activity.isFinishing &&
                            !activity.isDestroyed &&
                            dialog.isShowing
                        ) {
                            render()
                        }
                    }
                }
            )
        }

        activateButton.setOnClickListener {
            if (busy) return@setOnClickListener

            if (activatePass(activity)) {
                render()
                startTimer()

                // Remove existing ads immediately.
                onPassActivated()
            } else {
                render()
            }
        }

        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setOnDismissListener {
            RewardAdUtils.cancelCreditRewardAd(activity)
            owner?.lifecycle?.removeObserver(lifecycleObserver)
            dialogs.remove(activity)
            timer?.cancel()
            timer = null
        }

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.9f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        render()
        startTimer()
    }
}