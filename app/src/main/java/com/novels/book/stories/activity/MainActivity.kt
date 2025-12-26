package com.novels.book.stories.activity

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import com.google.android.material.button.MaterialButton
import com.novels.book.stories.R
import com.novels.book.stories.databinding.ActivityMainBinding
import com.novels.book.stories.fragment.CategoriesFragment
import com.novels.book.stories.fragment.DownloadsFragment
import com.novels.book.stories.fragment.FavFragment
import com.novels.book.stories.fragment.HomeFragment
import com.novels.book.stories.fragment.SettingFragment
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.utils.NoInternet

class MainActivity : BaseActivity() {

    lateinit var binding: ActivityMainBinding
    lateinit var navControler: NavController

    private lateinit var networkUtils: NoInternet
    
    private var activeFragment: Fragment? = null


    // ✅ Cache all fragments - create once, reuse forever
    private var homeFragment: HomeFragment? = null
    private var libraryFragment: CategoriesFragment? = null
    private var favFragment: FavFragment? = null
    private var downloadFragment: DownloadsFragment? = null
    private var settingFragment: SettingFragment? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission Granted
        } else {
            // Permission Denied / Cancel
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ///// edge to edge
        setupEdgeToEdge(binding.root)

        //// banner ad
        Admobutils.BannerAd(this@MainActivity, getString(R.string.BANNERID))


        networkUtils = NoInternet(this@MainActivity)

        //// bottom navig
        binding.bottomNavig.itemActiveIndicatorColor =
            ColorStateList.valueOf(
                Color.TRANSPARENT
            )
        //// notification
        askNotificationPermission()
        switchFragment { getHomeFragment() }



        val onBackPressedCallback: OnBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (activeFragment) {
                    is HomeFragment -> {
                        exitdialog()
                    }

                    else -> {
                        binding.bottomNavig.selectedItemId = R.id.explore_id
                    }
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

        setupBottomNavigation()

    }


    private fun setupBottomNavigation() {
        binding.bottomNavig.setOnItemSelectedListener { item ->
            Admobutils.handleClick(this@MainActivity, getString(R.string.INTERSID)) {
                when (item.itemId) {
                    R.id.explore_id -> switchFragment { getHomeFragment() }
                    R.id.library_id -> switchFragment { getLibraryFragment() }
                    R.id.favourite_id -> switchFragment { getFavFragment() }
                    R.id.download_id -> switchFragment { getDownloadFragment() }
                    R.id.setting_id -> switchFragment { getSettingFragment() }
                }
            }

            true
        }
    }

    // ✅ Get or create fragments (lazy initialization)
    private fun getHomeFragment(): HomeFragment {
        if (homeFragment == null) {
            homeFragment = HomeFragment()
        }
        return homeFragment!!
    }


    private fun getLibraryFragment(): CategoriesFragment {
        if (libraryFragment == null) {
            libraryFragment = CategoriesFragment()
        }
        return libraryFragment!!
    }

    private fun getFavFragment(): FavFragment {
        if (favFragment == null) {
            favFragment = FavFragment()
        }
        return favFragment!!
    }

    private fun getDownloadFragment(): DownloadsFragment {
        if (downloadFragment == null) {
            downloadFragment = DownloadsFragment()
        }
        return downloadFragment!!
    }

    private fun getSettingFragment(): SettingFragment {
        if (settingFragment == null) {
            settingFragment = SettingFragment()
        }
        return settingFragment!!
    }

    // ✅ CRITICAL: Use show/hide instead of replace
    private fun switchFragment(fragmentProvider: () -> Fragment) {
        val newFragment = fragmentProvider()
        if (newFragment == activeFragment) return
        val transaction = supportFragmentManager.beginTransaction()
        activeFragment?.let { transaction.hide(it) }
        if (newFragment.isAdded) {
            transaction.show(newFragment)
        } else {
            transaction.add(R.id.frame_view, newFragment, newFragment.javaClass.simpleName)
        }
        transaction.commitNow()
        activeFragment = newFragment
    }


    fun exitdialog() {
        val dialog = Dialog(this@MainActivity, R.style.rounddialog)
        dialog.setContentView(R.layout.layout_exit_dialog)
        dialog.setCancelable(true)
        dialog.show()

        (dialog.findViewById<View>(R.id.no_btn) as MaterialButton).setOnClickListener { view: View? -> dialog.dismiss() }
        (dialog.findViewById<View>(R.id.yes_btn) as MaterialButton).setOnClickListener { view: View? ->
            dialog.dismiss()
            finishAffinity()
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // Do your task on permission granted
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                // TODO: display an educational UI explaining to the user the features that will be enabled
                //       by them granting the POST_NOTIFICATION permission. This UI should provide the user
                //       "OK" and "No thanks" buttons. If the user selects "OK," directly request the permission.
                //       If the user selects "No thanks," allow the user to continue without notifications.
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        networkUtils.registerNetworkListener()
    }

    override fun onStop() {
        networkUtils.unregisterNetworkListener()
        super.onStop()
    }


}