package com.novels.book.stories

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI.setupWithNavController
import com.google.android.material.button.MaterialButton
import com.novels.book.stories.View_mode.App_view_model
import com.novels.book.stories.databinding.ActivityMainBinding
import com.novels.book.stories.repository.app_repo
import com.novels.book.stories.viewmodel_factory.app_view_model_fac

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    lateinit var navControler: NavController


    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission Granted
        } else {
            // Permission Denied / Cancel
        }
    }


    private lateinit var viewmodel: App_view_model

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        //// notification
        askNotificationPermission()

        val fragment = supportFragmentManager.findFragmentById(R.id.frag_view) as NavHostFragment
        navControler = fragment.navController
        setupWithNavController(binding.bottomNavig, navControler)


        val repo = app_repo()
        viewmodel = ViewModelProvider(this, app_view_model_fac(repo))[App_view_model::class.java]

        viewmodel.loadAppdata()


        val onBackPressedCallback: OnBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                exitdialog()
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
}