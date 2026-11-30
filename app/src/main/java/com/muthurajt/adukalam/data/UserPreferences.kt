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

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "adukalam_user_prefs"
        private const val KEY_WELCOME_COMPLETED = "welcome_completed"
    }
}
