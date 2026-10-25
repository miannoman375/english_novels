package com.novels.book.stories.utils

import android.content.Context
import android.content.SharedPreferences

object PrefUtils {

    private const val PREF_NAME = "app_prefs"
    private const val KEY_FIRST_TIME = "is_first_time"

    private const val KEY_UNLOCKED_PREFIX = "unlocked_until_"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isFirstTime(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_FIRST_TIME, true)
    }

    fun setFirstTimeFalse(context: Context) {
        getPrefs(context).edit().putBoolean(KEY_FIRST_TIME, false).apply()
    }
    fun getUnlockedUntil(context: Context, novelId: Int): Int {
        return getPrefs(context).getInt(KEY_UNLOCKED_PREFIX + novelId, -1)
    }
    fun setUnlockedUntil(context: Context, novelId: Int, lastUnlockedIndex: Int) {
        getPrefs(context).edit().putInt(KEY_UNLOCKED_PREFIX + novelId, lastUnlockedIndex).apply()
    }

    // Reader Settings
    private const val KEY_READER_TEXT_SIZE = "reader_text_size"
    private const val KEY_READER_LINE_SPACING = "reader_line_spacing"
    private const val KEY_READER_THEME = "reader_theme" // "day", "sepia", "night"
    private const val KEY_READER_ALIGNMENT = "reader_alignment" // "right", "center", "justify"

    fun getReaderTextSize(context: Context): Float {
        return getPrefs(context).getFloat(KEY_READER_TEXT_SIZE, 20f)
    }

    fun setReaderTextSize(context: Context, size: Float) {
        getPrefs(context).edit().putFloat(KEY_READER_TEXT_SIZE, size).apply()
    }

    fun getReaderLineSpacing(context: Context): Float {
        return getPrefs(context).getFloat(KEY_READER_LINE_SPACING, 1.2f)
    }

    fun setReaderLineSpacing(context: Context, spacing: Float) {
        getPrefs(context).edit().putFloat(KEY_READER_LINE_SPACING, spacing).apply()
    }

    fun getReaderTheme(context: Context): String {
        return getPrefs(context).getString(KEY_READER_THEME, "day") ?: "day"
    }

    fun setReaderTheme(context: Context, theme: String) {
        getPrefs(context).edit().putString(KEY_READER_THEME, theme).apply()
    }

    fun getReaderAlignment(context: Context): String {
        return getPrefs(context).getString(KEY_READER_ALIGNMENT, "right") ?: "right"
    }

    fun setReaderAlignment(context: Context, alignment: String) {
        getPrefs(context).edit().putString(KEY_READER_ALIGNMENT, alignment).apply()
    }

    // Cached API Key & Ads Status
    private const val KEY_CACHED_API_KEY = "cached_api_key"
    private const val KEY_CACHED_ADS_ENABLED = "cached_ads_enabled"

    fun getCachedApiKey(context: Context): String? {
        return getPrefs(context).getString(KEY_CACHED_API_KEY, null)
    }

    fun setCachedApiKey(context: Context, apiKey: String?) {
        getPrefs(context).edit().putString(KEY_CACHED_API_KEY, apiKey).apply()
    }

    fun getCachedAdsEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_CACHED_ADS_ENABLED, true)
    }

    fun setCachedAdsEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_CACHED_ADS_ENABLED, enabled).apply()
    }

    // Last Read Bookmark
    private const val KEY_LAST_READ_NOVEL_ID = "last_read_novel_id"
    private const val KEY_LAST_READ_CHAP_POS = "last_read_chap_pos_"
    private const val KEY_LAST_READ_NOVEL_TITLE = "last_read_novel_title"
    private const val KEY_LAST_READ_CHAP_TITLE = "last_read_chap_title"

    fun saveLastRead(context: Context, novelId: Int, chapPos: Int, novelTitle: String, chapTitle: String) {
        getPrefs(context).edit()
            .putInt(KEY_LAST_READ_NOVEL_ID, novelId)
            .putInt(KEY_LAST_READ_CHAP_POS + novelId, chapPos)
            .putString(KEY_LAST_READ_NOVEL_TITLE, novelTitle)
            .putString(KEY_LAST_READ_CHAP_TITLE, chapTitle)
            .apply()
    }

    fun getLastReadChapPos(context: Context, novelId: Int): Int {
        return getPrefs(context).getInt(KEY_LAST_READ_CHAP_POS + novelId, 0)
    }
}
