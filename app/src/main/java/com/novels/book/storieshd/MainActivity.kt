package com.novels.book.storieshd

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.util.Log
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
import com.novels.book.storieshd.Apis.ApiService
import com.novels.book.storieshd.Apis.RetrofitClient
import com.novels.book.storieshd.View_mode.App_view_model
import com.novels.book.storieshd.View_mode.home_view_model
import com.novels.book.storieshd.databinding.ActivityMainBinding
import com.novels.book.storieshd.repository.HomeRpo
import com.novels.book.storieshd.repository.app_repo
import com.novels.book.storieshd.response_class.response
import com.novels.book.storieshd.viewmodel_factory.app_view_model_fac
import com.novels.book.storieshd.viewmodel_factory.home_view_model_fac
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.log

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
    private lateinit var viewmodelhome: home_view_model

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
                val currentfragment = navControler.currentDestination?.id

                if (currentfragment == R.id.explore_id) {
                    exitdialog()
                } else {
                    val popped = navControler.popBackStack(R.id.explore_id, false)
                    if (!popped) {
                        navControler.navigate(R.id.explore_id) {
                            popUpTo(navControler.graph.id) { inclusive = false }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }

            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)


        val repooo = HomeRpo(RetrofitClient.api)

        viewmodelhome =
            ViewModelProvider(this, home_view_model_fac(repooo))[home_view_model::class.java]
        viewmodelhome.load_home()
        loaddata()

//        homedata()
    }

    private fun homedata() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val apidata = RetrofitClient.api.gethomeData()

                withContext(Dispatchers.Main){
                    Log.d("API_TEST", "API Success: ${apidata.size} items")
                    apidata.forEach { category  ->
                        category.novels.forEach {
                            novel ->
                            Log.d("API_TEST", "title : ${novel.title}     Auther : ${novel.auther}   ")
                        }
                        Log.d("API_TEST", "Category: ${category.category}")
                    }
                }
            }catch (e : Exception)
            {
                withContext(Dispatchers.Main) {
                    Log.d("API_TEST", "API Error: ${e.message}")
                }
            }
        }
    }

        private fun loaddata() {
        viewmodelhome.home_content.observe(this@MainActivity)
        {
            when (it) {
                is response.success -> {
                    it.data?.forEach { catag ->
                        catag.novels.forEach { novel ->
                            Log.d("apiload", "Title : ${novel.title}   Auther : ${novel.auther}")
                        }
                    }
                    Log.d("apiload", "api success")}
                is response.error_class -> {Log.d("apiload","error" )}
                is response.loading_clas -> {Log.d("apiload", "api loading")}
            }

        }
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