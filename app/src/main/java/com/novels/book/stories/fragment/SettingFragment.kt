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
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.novels.book.stories.BuildConfig
import com.novels.book.stories.R
import com.novels.book.stories.databinding.FragmentSettingFragmentBinding
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.utils.AdFreePassUtils
import com.novels.book.stories.activity.ReadingRewardsActivity
import com.novels.book.stories.utils.ReaderSettingsSheet
import com.novels.book.stories.utils.RewardAdUtils

class SettingFragment : Fragment() {

    lateinit var binding: FragmentSettingFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSettingFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        //// toolbar text
        binding.toolbar.toolbarText.text = "Settings"
        ///// version text
        val version = BuildConfig.VERSION_NAME
        val app_name = getString(R.string.app_name)
        binding.tvVersion.text = "$app_name :  V $version"


        //// buttons click
        binding.apply {

            optionRate.setOnClickListener {
                Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
                {
                    rate_us_fun(requireActivity())
                }
            }
            optionPrivacy.setOnClickListener {
                Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
                { privacy_policy_fun(requireActivity()) }
            }
            optionShare.setOnClickListener {
//                RewardAdUtils.showRewardAd(requireActivity())
//                {
//                    unlockNextEpisode()}
                Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
                { share_app_fun(requireActivity()) }
            }
            optionDisclaimer.setOnClickListener {
                Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
                { disc_dialog() }
            }
            optionMoreapp.setOnClickListener { Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
            { more_app_fun(requireActivity()) }}

            optionSugges.setOnClickListener { Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
            { suggestion_fun(requireActivity()) }}

            binding.optionAdFreePass.setOnClickListener {
                ReadingRewardsActivity.open(requireActivity())
            }

            binding.optionReaderSettings.setOnClickListener {
                ReaderSettingsSheet.show(requireContext())
            }
        }
    }

    fun unlockNextEpisode()
    {
        Toast.makeText(requireActivity(), "Episode Unlocked!", Toast.LENGTH_SHORT).show()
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
        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        (dialog.findViewById<View>(R.id.disc_close_button) as ConstraintLayout).setOnClickListener { view: View? -> dialog.dismiss() }
    }

    fun suggestion_fun(activity: Activity) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setData(Uri.parse("https://docs.google.com/forms/d/e/1FAIpQLSdnLG0JKVr_HNxRHgGbflOaJxcke8UMAcmqGRDS5R8RtAL2pg/viewform?usp=header"))
        activity.startActivity(intent)
    }
}