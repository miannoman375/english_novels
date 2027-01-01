package com.novels.book.stories.ui.rewards

import android.app.Activity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.novels.book.stories.R
import com.novels.book.stories.activity.ReadingRewardsActivity
import java.lang.ref.WeakReference
import java.util.WeakHashMap

object ReadingRewardsSheet {
    private val dialogs = WeakHashMap<Activity, WeakReference<BottomSheetDialog>>()

    fun show(
        activity: Activity,
        onWatchAd: (onReward: () -> Unit, onFinished: () -> Unit) -> Unit,
        onPassActivated: () -> Unit
    ) {
        val owner = activity as? LifecycleOwner ?: return
        if (activity.isFinishing || activity.isDestroyed ||
            !owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
            dialogs[activity]?.get()?.isShowing == true
        ) return

        val dialog = BottomSheetDialog(activity)
        val content = activity.layoutInflater.inflate(R.layout.dialog_ad_free_pass, null)
        dialog.setContentView(content)
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true)
        dialogs[activity] = WeakReference(dialog)

        val presenter = ReadingRewardsPresenter(
            activity, owner, content, sheet = true,
            onWatchAd = onWatchAd, onPassActivated = onPassActivated,
            onClose = { dialog.dismiss() },
            onDetails = {
                dialog.dismiss()
                ReadingRewardsActivity.open(activity)
            }
        )
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) dialog.dismiss()
        }
        owner.lifecycle.addObserver(observer)
        dialog.setOnDismissListener {
            presenter.dispose()
            owner.lifecycle.removeObserver(observer)
            if (dialogs[activity]?.get() === dialog) dialogs.remove(activity)
        }
        val bottomPadding = content.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            view.setPadding(view.paddingLeft, view.paddingTop, view.paddingRight, bottomPadding + safe.bottom)
            insets
        }
        dialog.setOnShowListener {
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                ?.setBackgroundResource(android.R.color.transparent)
            dialog.behavior.maxHeight = (activity.resources.displayMetrics.heightPixels * 0.9f).toInt()
            dialog.behavior.maxWidth = (600 * activity.resources.displayMetrics.density).toInt()
            dialog.behavior.skipCollapsed = true
            dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
            ViewCompat.requestApplyInsets(content)
        }
        dialog.show()
    }
}
