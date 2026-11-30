package com.muthurajt.adukalam

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.muthurajt.adukalam.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = UserPreferences(application)

    private val _isWelcomeCompleted = MutableStateFlow(preferences.isWelcomeCompleted)
    val isWelcomeCompleted: StateFlow<Boolean> = _isWelcomeCompleted.asStateFlow()

    fun completeWelcome() {
        preferences.isWelcomeCompleted = true
        _isWelcomeCompleted.value = true
    }

    fun resetWelcome() {
        preferences.isWelcomeCompleted = false
        _isWelcomeCompleted.value = false
    }
}
