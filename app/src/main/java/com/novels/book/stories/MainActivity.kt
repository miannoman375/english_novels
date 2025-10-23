package com.novels.book.stories

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI.setupWithNavController
import com.google.android.material.button.MaterialButton
import com.novels.book.stories.databinding.ActivityMainBinding
import com.novels.book.stories.utils.no_internet

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    lateinit var navControler: NavController

    private lateinit var networkUtils: no_internet

    var show =true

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
        val splash_screen : SplashScreen = installSplashScreen()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        splash_screen.setKeepOnScreenCondition { show }
        val handler= Handler(Looper.getMainLooper())
        handler.postDelayed({show=false},500)

        networkUtils=no_internet(this@MainActivity)

        //// notification
        askNotificationPermission()

        val fragment = supportFragmentManager.findFragmentById(R.id.frag_view) as NavHostFragment
        navControler = fragment.navController
        setupWithNavController(binding.bottomNavig, navControler)

        navControler.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.library_id, // root fragments
                R.id.explore_id,
                R.id.setting_id -> binding.bottomNavig.visibility = View.VISIBLE
                else -> binding.bottomNavig.visibility = View.GONE
            }
        }

        val onBackPressedCallback: OnBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentfragment = navControler.currentDestination?.id

                if (currentfragment == R.id.explore_id) {
                    exitdialog()
                } else {
                    navControler.popBackStack()
                }

            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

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
        if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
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
//        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
//        registerReceiver(internetlist, filter)
        super.onStart()
        networkUtils.registerNetworkListener()
    }

    override fun onStop() {
        networkUtils.unregisterNetworkListener()
//        unregisterReceiver(internetlist)
        super.onStop()
    }
}