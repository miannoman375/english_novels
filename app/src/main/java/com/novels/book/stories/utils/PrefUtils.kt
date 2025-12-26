package com.novels.book.stories.utils

import android.content.Context
import android.content.SharedPreferences

object PrefUtils {

    private const val PREF_NAME = "app_prefs"
    private const val KEY_FIRST_TIME = "is_first_time"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isFirstTime(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_FIRST_TIME, true)
    }

    fun setFirstTimeFalse(context: Context) {
        getPrefs(context).edit().putBoolean(KEY_FIRST_TIME, false).apply()
    }
}
