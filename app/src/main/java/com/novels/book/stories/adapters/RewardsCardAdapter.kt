package com.novels.book.stories.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.stories.R
import com.novels.book.stories.activity.ReadingRewardsActivity
import com.novels.book.stories.utils.AdFreePassUtils

/** A scrollable Home header, so the reward card never squeezes the novel list. */
class RewardsCardAdapter(
    private val activity: Activity,
    private val owner: LifecycleOwner
) : RecyclerView.Adapter<RewardsCardAdapter.Holder>() {
    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_rewards_home_card, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.render()
    override fun onViewAttachedToWindow(holder: Holder) { super.onViewAttachedToWindow(holder); holder.attach() }
    override fun onViewDetachedFromWindow(holder: Holder) { holder.detach(); super.onViewDetachedFromWindow(holder) }
    override fun onViewRecycled(holder: Holder) { holder.detach(); super.onViewRecycled(holder) }

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private var observing: (() -> Unit)? = null
        private var attached = false
        private val title = view.findViewById<TextView>(R.id.rewards_home_title)
        private val summary = view.findViewById<TextView>(R.id.rewards_home_summary)
        private val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> start()
                Lifecycle.Event.ON_PAUSE -> stop()
                Lifecycle.Event.ON_DESTROY -> detach()
                else -> Unit
            }
        }

        init {
            itemView.setOnClickListener { ReadingRewardsActivity.open(activity) }
        }

        fun attach() {
            if (attached || owner.lifecycle.currentState == Lifecycle.State.DESTROYED) return
            attached = true
            owner.lifecycle.addObserver(observer)
            render()
            if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
        }

        fun detach() {
            attached = false
            stop()
            owner.lifecycle.removeObserver(observer)
        }

        private fun start() {
            if (attached && observing == null) observing = AdFreePassUtils.observeState(activity) { render() }
        }

        private fun stop() { observing?.invoke(); observing = null }

        fun render() {
            val credits = AdFreePassUtils.getCredits(activity)
            val active = AdFreePassUtils.isPassActive(activity)
            title.setText(when {
                active -> R.string.rewards_home_active
                credits >= 5 -> R.string.rewards_home_ready
                else -> R.string.rewards_home_earning
            })
            summary.text = when {
                active -> activity.getString(
                    R.string.rewards_home_time,
                    AdFreePassUtils.formatRemaining(AdFreePassUtils.getRemainingMillis(activity))
                )
                credits >= 5 -> activity.getString(R.string.rewards_home_ready_body)
                else -> activity.getString(R.string.rewards_home_progress, credits)
            }
        }
    }
}
