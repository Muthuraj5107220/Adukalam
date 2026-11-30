package com.muthurajt.adukalam.data

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isWelcomeCompleted: Boolean
        get() = prefs.getBoolean(KEY_WELCOME_COMPLETED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_WELCOME_COMPLETED, value).apply()
        }

    var appTheme: String
        get() = prefs.getString(KEY_APP_THEME, "SYSTEM") ?: "SYSTEM"
        set(value) {
            prefs.edit().putString(KEY_APP_THEME, value).apply()
        }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "adukalam_user_prefs"
        private const val KEY_WELCOME_COMPLETED = "welcome_completed"
        private const val KEY_APP_THEME = "app_theme"
    }
}
