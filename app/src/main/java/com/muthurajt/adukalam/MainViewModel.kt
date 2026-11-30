package com.muthurajt.adukalam

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.muthurajt.adukalam.data.PlayerRepository
import com.muthurajt.adukalam.data.UserPreferences
import com.muthurajt.adukalam.data.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = UserPreferences(application)
    private val playerRepository = PlayerRepository(application)

    private val _isWelcomeCompleted = MutableStateFlow(preferences.isWelcomeCompleted)
    val isWelcomeCompleted: StateFlow<Boolean> = _isWelcomeCompleted.asStateFlow()

    private val _players = MutableStateFlow(playerRepository.getPlayers())
    val players: StateFlow<List<Player>> = _players.asStateFlow()

    fun completeWelcome() {
        preferences.isWelcomeCompleted = true
        _isWelcomeCompleted.value = true
    }

    fun resetWelcome() {
        preferences.isWelcomeCompleted = false
        _isWelcomeCompleted.value = false
    }

    fun addPlayer(player: Player) {
        val updatedList = playerRepository.addPlayer(player)
        _players.value = updatedList
    }

    fun updatePlayer(player: Player) {
        val updatedList = playerRepository.updatePlayer(player)
        _players.value = updatedList
    }

    fun togglePlayerStatus(playerId: String) {
        val updatedList = playerRepository.togglePlayerStatus(playerId)
        _players.value = updatedList
    }

    fun deletePlayer(playerId: String) {
        val updatedList = playerRepository.deletePlayer(playerId)
        _players.value = updatedList
    }
}
