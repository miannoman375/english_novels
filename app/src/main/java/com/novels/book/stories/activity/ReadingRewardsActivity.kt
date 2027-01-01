package com.novels.book.stories.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Lifecycle
import com.novels.book.stories.R
import com.novels.book.stories.ui.rewards.ReadingRewardsPresenter
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.utils.FirebaseUtils
import com.novels.book.stories.utils.RewardAdUtils

class ReadingRewardsActivity : BaseActivity() {
    // This screen has its own offline message; earned credits can be activated offline.
    override val enableInternetListener: Boolean = false
    private var presenter: ReadingRewardsPresenter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = layoutInflater.inflate(R.layout.activity_reading_rewards, null)
        setContentView(root)
        setupEdgeToEdge(root)
        root.findViewById<View>(R.id.rewards_back).setOnClickListener { finish() }
        presenter = ReadingRewardsPresenter(
            this, this, root, sheet = false,
            onWatchAd = { reward, finished -> RewardAdUtils.showCreditRewardAd(this, reward, finished) },
            onPassActivated = { Admobutils.hideAdsForPass(this) },
            onClose = { finish() },
            onDetails = {}
        )
    }

    override fun onStart() {
        super.onStart()
        FirebaseUtils.refreshConfiguration(this) { _, _ ->
            if (!isFinishing && !isDestroyed &&
                lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            ) presenter?.render()
        }
    }

    override fun onDestroy() {
        presenter?.dispose()
        presenter = null
        super.onDestroy()
    }

    companion object {
        fun open(activity: Activity) {
            if (!activity.isFinishing && !activity.isDestroyed) {
                activity.startActivity(Intent(activity, ReadingRewardsActivity::class.java))
            }
        }
    }
}
