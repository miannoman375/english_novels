package com.novels.book.stories.ui.rewards

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.novels.book.stories.R
import com.novels.book.stories.utils.AdFreePassUtils
import com.novels.book.stories.utils.FirebaseUtils
import com.novels.book.stories.utils.RewardAdUtils
import com.novels.book.stories.utils.RewardsProgress

/** One renderer for earning, ready-to-activate and active-pass states. */
class ReadingRewardsPresenter(
    private val activity: Activity,
    private val owner: LifecycleOwner,
    private val root: View,
    private val sheet: Boolean,
    private val onWatchAd: (onReward: () -> Unit, onFinished: () -> Unit) -> Unit,
    private val onPassActivated: () -> Unit,
    onClose: () -> Unit,
    onDetails: () -> Unit
) {
    private val appContext = activity.applicationContext
    private val creditText = root.findViewById<TextView>(R.id.pass_credit_progress)
    private val status = root.findViewById<TextView>(R.id.pass_status)
    private val watch = root.findViewById<MaterialButton>(R.id.pass_watch_btn)
    private val activate = root.findViewById<MaterialButton>(R.id.pass_activate_btn)
    private val close = root.findViewById<MaterialButton>(R.id.pass_close_btn)
    private val details = root.findViewById<MaterialButton>(R.id.rewards_details_btn)
    private val notice = root.findViewById<TextView>(R.id.rewards_notice)
    private val steps = listOf(
        R.id.rewards_step_1, R.id.rewards_step_2, R.id.rewards_step_3,
        R.id.rewards_step_4, R.id.rewards_step_5
    ).map { root.findViewById<TextView>(it) }
    private var stopObserving: (() -> Unit)? = null
    private var disposed = false
    private var busy = false
    private var lastConnected: Boolean? = null
    private val observer = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_START -> start()
            Lifecycle.Event.ON_STOP -> {
                stop()
                RewardAdUtils.cancelCreditRewardAd(activity)
            }
            Lifecycle.Event.ON_DESTROY -> dispose()
            else -> Unit
        }
    }

    init {
        details.visibility = if (sheet) View.VISIBLE else View.GONE
        details.setOnClickListener { onDetails() }
        close.setOnClickListener { onClose() }
        watch.setOnClickListener { watchOneAd() }
        activate.setOnClickListener {
            if (!busy && AdFreePassUtils.activatePass(appContext)) {
                onPassActivated()
                Toast.makeText(appContext, R.string.rewards_activated, Toast.LENGTH_SHORT).show()
                render()
            }
        }
        render()
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) start()
    }

    private fun start() {
        if (disposed || stopObserving != null) return
        stopObserving = AdFreePassUtils.observeState(appContext) { render() }
    }

    private fun stop() {
        stopObserving?.invoke()
        stopObserving = null
    }

    fun dispose() {
        if (disposed) return
        disposed = true
        stop()
        owner.lifecycle.removeObserver(observer)
        RewardAdUtils.cancelCreditRewardAd(activity)
    }

    private fun connected(): Boolean {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun render() {
        if (disposed || activity.isFinishing || activity.isDestroyed) return
        val online = connected()
        val reconnected = online && lastConnected == false
        lastConnected = online
        if (reconnected) {
            FirebaseUtils.refreshConfiguration(appContext) { _, _ -> render() }
        }
        val state = RewardsProgress(
            AdFreePassUtils.getCredits(appContext),
            AdFreePassUtils.getRemainingMillis(appContext),
            busy,
            FirebaseUtils.isAdEnable == true && online
        )
        root.findViewById<TextView>(R.id.rewards_badge).setText(when {
            state.active -> R.string.rewards_active_badge
            state.ready -> R.string.rewards_ready_badge
            else -> R.string.pass_badge
        })
        root.findViewById<TextView>(R.id.rewards_hero_title).setText(when {
            state.active -> R.string.rewards_hero_active
            state.ready -> if (sheet) R.string.rewards_sheet_ready else R.string.rewards_hero_ready
            else -> if (sheet) R.string.rewards_sheet_title else R.string.rewards_hero_earning
        })
        root.findViewById<TextView>(R.id.rewards_hero_subtitle).setText(when {
            state.active -> R.string.rewards_subtitle_active
            state.ready -> R.string.rewards_subtitle_ready
            else -> R.string.rewards_subtitle_earning
        })
        root.findViewById<View>(R.id.rewards_credit_group).visibility = if (state.active) View.GONE else View.VISIBLE
        root.findViewById<View>(R.id.rewards_time_group).visibility = if (state.active) View.VISIBLE else View.GONE
        root.findViewById<View>(R.id.rewards_rule_card).visibility =
            if (sheet || state.active) View.GONE else View.VISIBLE
        creditText.text = activity.getString(R.string.pass_credit_count, state.credits, RewardsProgress.REQUIRED_CREDITS)
        creditText.contentDescription = activity.getString(R.string.rewards_steps, state.credits, RewardsProgress.REQUIRED_CREDITS)
        root.findViewById<LinearProgressIndicator>(R.id.pass_progress_bar).progress = state.filledSteps
        steps.forEachIndexed { index, step ->
            val saved = index < state.filledSteps
            step.setBackgroundResource(if (saved) R.drawable.bg_rewards_step_saved else R.drawable.bg_rewards_step_empty)
            step.text = if (saved) "✓" else ""
            step.contentDescription = activity.getString(
                R.string.rewards_step_description, index + 1,
                activity.getString(if (saved) R.string.rewards_step_saved else R.string.rewards_step_remaining)
            )
        }
        val remaining = AdFreePassUtils.formatRemaining(state.remainingMillis)
        root.findViewById<TextView>(R.id.rewards_countdown).text = remaining
        root.findViewById<View>(R.id.rewards_time_group).contentDescription =
            activity.getString(R.string.pass_remaining, remaining)
        status.text = when {
            state.active -> activity.getString(R.string.rewards_subtitle_active)
            state.ready -> activity.getString(R.string.rewards_manual_activation)
            else -> activity.getString(
                R.string.rewards_remaining_credits, state.creditsNeeded,
                activity.getString(if (state.creditsNeeded == 1) R.string.rewards_credit_singular else R.string.rewards_credit_plural)
            )
        }
        watch.visibility = if (!state.active && !state.ready) View.VISIBLE else View.GONE
        watch.isEnabled = state.canWatch
        watch.alpha = if (state.canWatch || busy) 1f else 0.5f
        watch.setText(if (busy) R.string.rewards_watch_loading else R.string.rewards_watch_one)
        activate.visibility = if (state.ready) View.VISIBLE else View.GONE
        activate.isEnabled = state.canActivate
        close.setText(if (state.active) R.string.rewards_continue else R.string.rewards_keep_reading)
        val unavailable = !state.active && !state.ready && !state.adsEnabled
        notice.visibility = if (unavailable) View.VISIBLE else View.GONE
        notice.setText(if (!online) R.string.rewards_offline else R.string.rewards_unavailable)
    }

    private fun watchOneAd() {
        if (disposed || busy || !connected() ||
            !owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
            FirebaseUtils.isAdEnable != true ||
            AdFreePassUtils.isPassActive(appContext) ||
            AdFreePassUtils.getCredits(appContext) >= RewardsProgress.REQUIRED_CREDITS
        ) return

        busy = true
        render()
        var rewardHandled = false
        onWatchAd(
            {
                activity.runOnUiThread {
                    // Save a genuine earned reward even if its original UI has closed.
                    if (!rewardHandled) {
                        rewardHandled = true
                        AdFreePassUtils.addCredit(appContext)
                        Toast.makeText(
                            appContext,
                            appContext.getString(R.string.rewards_credit_saved, AdFreePassUtils.getCredits(appContext)),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    render()
                }
            },
            {
                activity.runOnUiThread {
                    busy = false
                    render()
                }
            }
        )
    }
}
