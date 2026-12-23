//package com.novels.book.stories.utils
//
//import android.app.AlertDialog
//import android.app.Dialog
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.content.IntentFilter
//import android.net.ConnectivityManager
//import android.net.Network
//import android.net.NetworkRequest
//import android.os.Build
//import android.view.Gravity
//import android.view.LayoutInflater
//import com.google.android.material.button.MaterialButton
//import com.novels.book.stories.R
//
//class NoInternet(private val context : Context) {
//    private var connectivityManager =
//        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
//    private var networkCallback: ConnectivityManager.NetworkCallback? = null
//    private var receiver: BroadcastReceiver? = null
//    private var noInternetDialog: Dialog? = null
//
//    fun registerNetworkListener() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            // ✅ New API (Nougat+)
//            val request = NetworkRequest.Builder().build()
//            networkCallback = object : ConnectivityManager.NetworkCallback() {
//                override fun onAvailable(network: Network) {
//                    dismissDialog()
//                }
//
//                override fun onLost(network: Network) {
//                    showNoInternetDialog()
//                }
//            }
//            connectivityManager.registerNetworkCallback(request, networkCallback!!)
//        } else {
//            // ✅ Old API (Pre-Nougat)
//            receiver = object : BroadcastReceiver() {
//                override fun onReceive(ctx: Context?, intent: Intent?) {
//                    if (isInternetConnected()) {
//                        dismissDialog()
//                    } else {
//                        showNoInternetDialog()
//                    }
//                }
//            }
//            context.registerReceiver(receiver,
//                IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
//            )
//        }
//    }
//
//    fun unregisterNetworkListener() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            networkCallback?.let { connectivityManager.unregisterNetworkCallback(it) }
//        } else {
//            receiver?.let { context.unregisterReceiver(it) }
//        }
//    }
//
//    private fun isInternetConnected(): Boolean {
//        val networkInfo = connectivityManager.activeNetworkInfo
//        return networkInfo != null && networkInfo.isConnected
//    }
//
//    private fun showNoInternetDialog() {
//        if (noInternetDialog?.isShowing == true) return
//
//        val dialogbuilder = AlertDialog.Builder(context, R.style.rounddialog)
//        val layoutInflater = LayoutInflater.from(context).inflate(R.layout.item_no_internet, null)
//        dialogbuilder.setView(layoutInflater)
//        val retryBtn: MaterialButton = layoutInflater.findViewById(R.id.retry_btn)
//        noInternetDialog = dialogbuilder.create()
//        noInternetDialog?.show()
//        noInternetDialog?.setCancelable(false)
//        noInternetDialog?.window?.setGravity(Gravity.CENTER)
//
//        retryBtn.setOnClickListener {
//            noInternetDialog?.dismiss()
//            if (!isInternetConnected()) {
//                showNoInternetDialog()
//            }
//        }
//    }
//
//    private fun dismissDialog() {
//        noInternetDialog?.dismiss()
//    }
//}


package com.novels.book.stories.utils

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import com.google.android.material.button.MaterialButton
import com.novels.book.stories.R

class NoInternet(
    private val context: Context,
    private val onOpenDownloads: (() -> Unit)? = null
) {

    private val connectivityManager =
        context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

    private val mainHandler = Handler(Looper.getMainLooper())

    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var noInternetDialog: AlertDialog? = null

    private var isRegistered = false
    private var dialogEnabled = true

    fun isInternetConnected(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(network)
                ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) && capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        )
    }

    fun registerNetworkListener() {
        if (isRegistered) return

        val callback = object : ConnectivityManager.NetworkCallback() {

            override fun onCapabilitiesChanged(
                network: Network,
                capabilities: NetworkCapabilities
            ) {
                refreshConnectionState()
            }

            override fun onLost(network: Network) {
                refreshConnectionState()
            }
        }

        connectivityManager.registerDefaultNetworkCallback(callback)

        networkCallback = callback
        isRegistered = true

        // App pehle se offline open ho to bhi dialog aaye.
        refreshConnectionState()
    }

    fun unregisterNetworkListener() {
        isRegistered = false

        networkCallback?.let {
            connectivityManager.unregisterNetworkCallback(it)
        }

        networkCallback = null

        mainHandler.removeCallbacksAndMessages(null)
        dismissDialog()
    }

    // Downloads par false, online screens par true.
    fun setDialogEnabled(enabled: Boolean) {
        dialogEnabled = enabled
        refreshConnectionState()
    }

    private fun refreshConnectionState() {
        mainHandler.post {
            if (!isRegistered || !dialogEnabled) {
                dismissDialog()
                return@post
            }

            if (isInternetConnected()) {
                dismissDialog()
            } else {
                showNoInternetDialog()
            }
        }
    }

    private fun showNoInternetDialog() {
        val activity = context as? Activity ?: return

        if (
            activity.isFinishing ||
            activity.isDestroyed ||
            noInternetDialog?.isShowing == true
        ) {
            return
        }

        val content = LayoutInflater.from(context)
            .inflate(R.layout.item_no_internet, null)

        val retryBtn =
            content.findViewById<MaterialButton>(R.id.retry_btn)

        val downloadsBtn =
            content.findViewById<MaterialButton>(R.id.downloads_btn)

        val dialog = AlertDialog.Builder(context, R.style.rounddialog)
            .setView(content)
            .setCancelable(false)
            .create()

        noInternetDialog = dialog

        retryBtn.setOnClickListener {
            refreshConnectionState()
        }

        downloadsBtn.visibility =
            if (onOpenDownloads != null) View.VISIBLE else View.GONE

        downloadsBtn.setOnClickListener {
            // Offline reading ke dauran dialog dobara na aaye.
            dialogEnabled = false
            dismissDialog()
            onOpenDownloads?.invoke()
        }

        dialog.setOnDismissListener {
            if (noInternetDialog === dialog) {
                noInternetDialog = null
            }
        }

        dialog.show()
        dialog.window?.setGravity(Gravity.CENTER)
    }

    private fun dismissDialog() {
        noInternetDialog?.dismiss()
        noInternetDialog = null
    }
}