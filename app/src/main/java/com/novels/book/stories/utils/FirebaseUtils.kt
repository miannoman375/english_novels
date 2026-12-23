package com.novels.book.stories.utils

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
object FirebaseUtils {
    var isAdEnable: Boolean? = null
    var Api_key: String? = null

    fun fetchAppData(onComplete: (Boolean, String?) -> Unit) {
        val dbRef = FirebaseDatabase.getInstance().getReference("APP_DATA")

        dbRef.get().addOnSuccessListener { dataSnapshot ->
            try {
                // Get ADS status
                val adsStatus = dataSnapshot.child("ADS").getValue(String::class.java)
                val enable = adsStatus?.equals("on", ignoreCase = true) ?: false
                isAdEnable = enable

                Log.d("FirebaseUtils", "ADS Status: $adsStatus, Enabled: $enable")

                // Get API Key
                val apiKey = dataSnapshot.child("API_KEY").getValue(String::class.java)
                Api_key = apiKey

//                Log.d("FirebaseUtils", "API Key: ${apiKey ?: "null"}")

                onComplete(enable, apiKey)

            } catch (e: Exception) {
                Log.e("FirebaseUtils", "Error parsing data: ${e.message}")
                isAdEnable = false
                Api_key = null
                onComplete(false, null)
            }

        }.addOnFailureListener { exception ->
            Log.e("FirebaseUtils", "Failed to fetch data: ${exception.message}")
            isAdEnable = false
            Api_key = null
            onComplete(false, null)
        }
    }
}