package com.muthurajt.adukalam

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.muthurajt.adukalam.data.MatchLog
import com.muthurajt.adukalam.data.PlayerRepository
import com.muthurajt.adukalam.data.SavedTournament
import com.muthurajt.adukalam.data.UserPreferences
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.Player
import com.muthurajt.adukalam.ui.theme.AppTheme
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

    private val _activeTournament = MutableStateFlow<SavedTournament?>(playerRepository.getActiveTournament())
    val activeTournament: StateFlow<SavedTournament?> = _activeTournament.asStateFlow()

    private val _appTheme = MutableStateFlow(
        try { AppTheme.valueOf(preferences.appTheme) } catch (_: Exception) { AppTheme.SYSTEM }
    )
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    fun completeWelcome() {
        preferences.isWelcomeCompleted = true
        _isWelcomeCompleted.value = true
    }

    fun resetWelcome() {
        preferences.isWelcomeCompleted = false
        _isWelcomeCompleted.value = false
        playerRepository.clearActiveTournament()
        _activeTournament.value = null
    }

    fun setAppTheme(theme: AppTheme) {
        preferences.appTheme = theme.name
        _appTheme.value = theme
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

    fun saveAndStartTournament(
        format: String,
        tournamentType: String,
        winPoints: Int,
        bestOfSets: Int,
        selectedPlayerIds: List<String>,
        fixtures: List<Fixture>
    ) {
        val tournament = SavedTournament(
            format = format,
            tournamentType = tournamentType,
            winPoints = winPoints,
            bestOfSets = bestOfSets,
            selectedPlayerIds = selectedPlayerIds,
            fixtures = fixtures
        )
        playerRepository.saveTournament(tournament)
        _activeTournament.value = tournament
    }

    fun updateFixtureInActiveTournament(fixture: Fixture) {
        playerRepository.updateFixture(fixture)
        val current = _activeTournament.value
        if (current != null) {
            val updatedFixtures = current.fixtures.map { if (it.id == fixture.id) fixture else it }
            _activeTournament.value = current.copy(fixtures = updatedFixtures)
        }
    }

    fun clearActiveTournament() {
        playerRepository.clearActiveTournament()
        _activeTournament.value = null
    }

    fun logPoint(fixtureId: String, teamName: String, actionType: String, team1Score: Int, team2Score: Int, setNumber: Int) {
        val log = MatchLog(
            fixtureId = fixtureId,
            teamName = teamName,
            actionType = actionType,
            team1Score = team1Score,
            team2Score = team2Score,
            setNumber = setNumber
        )
        playerRepository.logPoint(log)
    }

    fun getLogsForFixture(fixtureId: String): List<MatchLog> {
        return playerRepository.getLogsForFixture(fixtureId)
    }
}
