package com.muthurajt.adukalam.data.p2p

import com.muthurajt.adukalam.data.MatchLog
import com.muthurajt.adukalam.data.PlayerRepository
import com.muthurajt.adukalam.data.SavedTournament
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.FixtureStatus
import com.muthurajt.adukalam.data.model.Player

class P2PSyncEngine(
    private val repository: PlayerRepository,
    private val networkManager: P2PNetworkManager,
    private val onTournamentUpdated: (SavedTournament) -> Unit,
    private val onPlayersUpdated: (List<Player>) -> Unit,
    private val onFixtureUpdated: (Fixture) -> Unit
) {
    fun handleIncomingEnvelope(envelope: P2PEnvelope) {
        when (envelope.type) {
            P2PMessageType.TOURNAMENT_SYNC -> {
                envelope.tournament?.let { payload ->
                    val fixtures = payload.fixtures.map { f ->
                        Fixture(
                            id = f.id,
                            roundName = f.roundName,
                            team1 = f.team1,
                            team2 = f.team2,
                            status = try { FixtureStatus.valueOf(f.status) } catch (_: Exception) { FixtureStatus.UPCOMING },
                            resultScore = f.resultScore,
                            winner = f.winner
                        )
                    }
                    val tournament = SavedTournament(
                        id = payload.id,
                        format = payload.format,
                        tournamentType = payload.tournamentType,
                        winPoints = payload.winPoints,
                        bestOfSets = payload.bestOfSets,
                        createdAt = payload.createdAt,
                        isActive = payload.isActive,
                        selectedPlayerIds = payload.selectedPlayerIds,
                        fixtures = fixtures
                    )
                    repository.saveTournament(tournament)
                    onTournamentUpdated(tournament)
                }
            }

            P2PMessageType.SCORE_UPDATE -> {
                envelope.scoreUpdate?.let { log ->
                    repository.logPoint(
                        MatchLog(
                            id = log.id,
                            fixtureId = log.fixtureId,
                            teamName = log.teamName,
                            actionType = log.actionType,
                            team1Score = log.team1Score,
                            team2Score = log.team2Score,
                            setNumber = log.setNumber,
                            timestamp = log.timestamp
                        )
                    )
                }
                envelope.updatedFixture?.let { f ->
                    val fixture = Fixture(
                        id = f.id,
                        roundName = f.roundName,
                        team1 = f.team1,
                        team2 = f.team2,
                        status = try { FixtureStatus.valueOf(f.status) } catch (_: Exception) { FixtureStatus.UPCOMING },
                        resultScore = f.resultScore,
                        winner = f.winner
                    )
                    repository.updateFixture(fixture)
                    onFixtureUpdated(fixture)
                }
            }

            P2PMessageType.PLAYER_ROSTER_SYNC -> {
                envelope.playerRoster?.let { players ->
                    var updatedList: List<Player> = emptyList()
                    players.forEach { p ->
                        updatedList = repository.upsertPlayerFromP2P(
                            Player(id = p.id, name = p.name, dob = p.dob, isActive = p.isActive)
                        )
                    }
                    if (updatedList.isNotEmpty()) {
                        onPlayersUpdated(updatedList)
                    }
                }
            }

            P2PMessageType.PING -> {
                // Heartbeat ping message between peers
            }
        }
    }

    fun broadcastTournament(tournament: SavedTournament) {
        val payload = P2PTournamentPayload(
            id = tournament.id,
            format = tournament.format,
            tournamentType = tournament.tournamentType,
            winPoints = tournament.winPoints,
            bestOfSets = tournament.bestOfSets,
            createdAt = tournament.createdAt,
            isActive = tournament.isActive,
            selectedPlayerIds = tournament.selectedPlayerIds,
            fixtures = tournament.fixtures.map { f ->
                P2PFixturePayload(
                    id = f.id,
                    roundName = f.roundName,
                    team1 = f.team1,
                    team2 = f.team2,
                    status = f.status.name,
                    resultScore = f.resultScore,
                    winner = f.winner
                )
            }
        )
        val envelope = P2PEnvelope(
            type = P2PMessageType.TOURNAMENT_SYNC,
            senderId = "",
            tournament = payload
        )
        networkManager.broadcastMessage(envelope)
    }

    fun broadcastScoreUpdate(fixture: Fixture, matchLog: MatchLog) {
        val fixPayload = P2PFixturePayload(
            id = fixture.id,
            roundName = fixture.roundName,
            team1 = fixture.team1,
            team2 = fixture.team2,
            status = fixture.status.name,
            resultScore = fixture.resultScore,
            winner = fixture.winner
        )
        val logPayload = P2PMatchLogPayload(
            id = matchLog.id,
            fixtureId = matchLog.fixtureId,
            teamName = matchLog.teamName,
            actionType = matchLog.actionType,
            team1Score = matchLog.team1Score,
            team2Score = matchLog.team2Score,
            setNumber = matchLog.setNumber,
            timestamp = matchLog.timestamp
        )
        val envelope = P2PEnvelope(
            type = P2PMessageType.SCORE_UPDATE,
            senderId = "",
            updatedFixture = fixPayload,
            scoreUpdate = logPayload
        )
        networkManager.broadcastMessage(envelope)
    }

    fun broadcastPlayerRoster(players: List<Player>) {
        val payload = players.map { p ->
            P2PPlayerPayload(id = p.id, name = p.name, dob = p.dob, isActive = p.isActive)
        }
        val envelope = P2PEnvelope(
            type = P2PMessageType.PLAYER_ROSTER_SYNC,
            senderId = "",
            playerRoster = payload
        )
        networkManager.broadcastMessage(envelope)
    }
}
