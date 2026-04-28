package be.jaspersavels.sinnersmenu.data.prefs

import android.content.Context
import android.content.SharedPreferences
import be.jaspersavels.sinnersmenu.domain.model.UserSettings

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    var location: String
        get() = prefs.getString(KEY_LOCATION, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LOCATION, value).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "nl") ?: "nl"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var cachedMenuJson: String
        get() = prefs.getString(KEY_CACHED_MENU, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CACHED_MENU, value).apply()

    var lastCacheTimestamp: Long
        get() = prefs.getLong(KEY_LAST_CACHE, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CACHE, value).apply()

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    fun getUserSettings(): UserSettings = UserSettings(location, language)

    fun isCacheStale(): Boolean {
        val oneHour = 60 * 60 * 1000L
        return System.currentTimeMillis() - lastCacheTimestamp > oneHour
    }

    companion object {
        private const val PREFS_NAME = "sinners_menu_prefs"
        private const val KEY_LOCATION = "location"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_CACHED_MENU = "cached_menu"
        private const val KEY_LAST_CACHE = "last_cache"
        private const val KEY_ONBOARDING = "onboarding"
    }
}
