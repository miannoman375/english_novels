package com.novels.book.stories.fragment

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.novels.book.stories.R
import com.novels.book.stories.databinding.FragmentSettingFragmentBinding

class setting_fragment : Fragment() {

    lateinit var binding: FragmentSettingFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentSettingFragmentBinding.inflate(inflater,container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.apply {
            rateUsBtn.setOnClickListener { rate_us_fun(requireActivity()) }
            moreBtn.setOnClickListener { more_app_fun(requireActivity()) }
            privacyBtn.setOnClickListener { privacy_policy_fun(requireActivity()) }
            shareBtn.setOnClickListener { share_app_fun(requireActivity()) }
            disclaimBtn.setOnClickListener { disc_dialog() }
        }
    }


    fun rate_us_fun(activity: Activity) {
        val appName = activity.getPackageName()
        try {
            activity.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + appName)
                )
            )
        } catch (anfe: ActivityNotFoundException) {
            activity.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("http://play.google.com/store/apps/details?id=" + appName)
                )
            )
        }
    }

    fun more_app_fun(activity: Activity) {
        val appName = activity.getPackageName()
        try {
            activity.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + appName)
                )
            )
        } catch (anfe: ActivityNotFoundException) {
            activity.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("http://play.google.com/store/apps/details?id=" + appName)
                )
            )
        }
    }

    fun privacy_policy_fun(activity: Activity) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setData(Uri.parse("https://sites.google.com/view/urdu-novels-privacy-policy/home"))
        activity.startActivity(intent)
    }

    fun share_app_fun(activity: Activity) {
        val appLink = "\nhttps://play.google.com/store/apps/details?id=" + activity.getPackageName()
        val sendInt = Intent(Intent.ACTION_SEND)
        sendInt.putExtra(Intent.EXTRA_SUBJECT, R.string.app_name)
        sendInt.putExtra(Intent.EXTRA_TEXT, activity.getString(R.string.Share_Message) + appLink)
        sendInt.setType("text/plain")
        activity.startActivity(Intent.createChooser(sendInt, "Share"))
    }


    fun disc_dialog() {
        val dialog = Dialog(requireActivity(), R.style.rounddialog)
        dialog.setContentView(R.layout.item_disclaim_layout)
        dialog.setCancelable(true)
        dialog.show()

        (dialog.findViewById<View>(R.id.disc_close_button) as ConstraintLayout).setOnClickListener { view: View? -> dialog.dismiss() }
    }
}