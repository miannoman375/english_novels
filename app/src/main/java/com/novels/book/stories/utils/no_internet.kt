package com.novels.book.stories.utils

import android.app.AlertDialog
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkRequest
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import com.google.android.material.button.MaterialButton
import com.novels.book.stories.R

class no_internet(private val context : Context) {
    private var connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var receiver: BroadcastReceiver? = null
    private var noInternetDialog: Dialog? = null

    fun registerNetworkListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // ✅ New API (Nougat+)
            val request = NetworkRequest.Builder().build()
            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    dismissDialog()
                }

                override fun onLost(network: Network) {
                    showNoInternetDialog()
                }
            }
            connectivityManager.registerNetworkCallback(request, networkCallback!!)
        } else {
            // ✅ Old API (Pre-Nougat)
            receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    if (isInternetConnected()) {
                        dismissDialog()
                    } else {
                        showNoInternetDialog()
                    }
                }
            }
            context.registerReceiver(receiver,
                IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
            )
        }
    }

    fun unregisterNetworkListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            networkCallback?.let { connectivityManager.unregisterNetworkCallback(it) }
        } else {
            receiver?.let { context.unregisterReceiver(it) }
        }
    }

    private fun isInternetConnected(): Boolean {
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.isConnected
    }

    private fun showNoInternetDialog() {
        if (noInternetDialog?.isShowing == true) return

        val dialogbuilder = AlertDialog.Builder(context, R.style.rounddialog)
        val layoutInflater = LayoutInflater.from(context).inflate(R.layout.item_no_internet, null)
        dialogbuilder.setView(layoutInflater)
        val retryBtn: MaterialButton = layoutInflater.findViewById(R.id.retry_btn)
        noInternetDialog = dialogbuilder.create()
        noInternetDialog?.show()
        noInternetDialog?.setCancelable(false)
        noInternetDialog?.window?.setGravity(Gravity.CENTER)

        retryBtn.setOnClickListener {
            noInternetDialog?.dismiss()
            if (!isInternetConnected()) {
                showNoInternetDialog()
            }
        }
    }

    private fun dismissDialog() {
        noInternetDialog?.dismiss()
    }
}