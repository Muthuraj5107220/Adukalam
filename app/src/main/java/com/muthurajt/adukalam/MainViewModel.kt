package com.muthurajt.adukalam

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muthurajt.adukalam.data.MatchLog
import com.muthurajt.adukalam.data.PlayerRepository
import com.muthurajt.adukalam.data.SavedTournament
import com.muthurajt.adukalam.data.UserPreferences
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.Player
import com.muthurajt.adukalam.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = UserPreferences(application)
    private val playerRepository = PlayerRepository(application)

    private val _isWelcomeCompleted = MutableStateFlow(preferences.isWelcomeCompleted)
    val isWelcomeCompleted: StateFlow<Boolean> = _isWelcomeCompleted.asStateFlow()

    private val _players = MutableStateFlow<List<Player>>(emptyList())
    val players: StateFlow<List<Player>> = _players.asStateFlow()

    private val _activeTournament = MutableStateFlow<SavedTournament?>(null)
    val activeTournament: StateFlow<SavedTournament?> = _activeTournament.asStateFlow()

    private val _activeRoomCode = MutableStateFlow<String?>(null)
    val activeRoomCode: StateFlow<String?> = _activeRoomCode.asStateFlow()

    private val _appTheme = MutableStateFlow(
        try { AppTheme.valueOf(preferences.appTheme) } catch (_: Exception) { AppTheme.SYSTEM }
    )
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val initialPlayers = playerRepository.getPlayers()
            val initialTournament = playerRepository.getActiveTournament()
            withContext(Dispatchers.Main) {
                _players.value = initialPlayers
                _activeTournament.value = initialTournament
            }
        }
    }

    fun completeWelcome() {
        preferences.isWelcomeCompleted = true
        _isWelcomeCompleted.value = true
    }

    fun resetWelcome() {
        preferences.isWelcomeCompleted = false
        _isWelcomeCompleted.value = false
        viewModelScope.launch(Dispatchers.IO) {
            playerRepository.clearActiveTournament()
            withContext(Dispatchers.Main) {
                _activeTournament.value = null
            }
        }
        _activeRoomCode.value = null
    }

    fun setAppTheme(theme: AppTheme) {
        preferences.appTheme = theme.name
        _appTheme.value = theme
    }

    fun addPlayer(player: Player) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedList = playerRepository.addPlayer(player)
            withContext(Dispatchers.Main) {
                _players.value = updatedList
            }
        }
    }

    fun updatePlayer(player: Player) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedList = playerRepository.updatePlayer(player)
            withContext(Dispatchers.Main) {
                _players.value = updatedList
            }
        }
    }

    fun togglePlayerStatus(playerId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedList = playerRepository.togglePlayerStatus(playerId)
            withContext(Dispatchers.Main) {
                _players.value = updatedList
            }
        }
    }

    fun deletePlayer(playerId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedList = playerRepository.deletePlayer(playerId)
            withContext(Dispatchers.Main) {
                _players.value = updatedList
            }
        }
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
        viewModelScope.launch(Dispatchers.IO) {
            playerRepository.saveTournament(tournament)
            withContext(Dispatchers.Main) {
                _activeTournament.value = tournament
            }
        }
    }

    fun updateFixtureInActiveTournament(fixture: Fixture) {
        viewModelScope.launch(Dispatchers.IO) {
            playerRepository.updateFixture(fixture)
            withContext(Dispatchers.Main) {
                val current = _activeTournament.value
                if (current != null) {
                    val updatedFixtures = current.fixtures.map { if (it.id == fixture.id) fixture else it }
                    val updatedTournament = current.copy(fixtures = updatedFixtures)
                    _activeTournament.value = updatedTournament
                }
            }
        }
    }

    fun clearActiveTournament() {
        viewModelScope.launch(Dispatchers.IO) {
            playerRepository.clearActiveTournament()
            withContext(Dispatchers.Main) {
                _activeTournament.value = null
            }
        }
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
        viewModelScope.launch(Dispatchers.IO) {
            playerRepository.logPoint(log)
        }
    }

    fun getLogsForFixture(fixtureId: String): List<MatchLog> {
        return playerRepository.getLogsForFixture(fixtureId)
    }

    fun createOrJoinOnlineRoom(roomCode: String) {
        _activeRoomCode.value = roomCode.trim().uppercase()
    }

    fun leaveOnlineRoom() {
        _activeRoomCode.value = null
    }
}
