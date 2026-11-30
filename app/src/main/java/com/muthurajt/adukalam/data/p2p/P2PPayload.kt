package com.muthurajt.adukalam.data.p2p

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
enum class P2PMessageType {
    TOURNAMENT_SYNC,
    SCORE_UPDATE,
    PLAYER_ROSTER_SYNC,
    PING
}

@Serializable
data class P2PPlayerPayload(
    val id: String,
    val name: String,
    val dob: String,
    val isActive: Boolean
)

@Serializable
data class P2PFixturePayload(
    val id: String,
    val roundName: String,
    val team1: String,
    val team2: String,
    val status: String,
    val resultScore: String? = null,
    val winner: String? = null
)

@Serializable
data class P2PMatchLogPayload(
    val id: String,
    val fixtureId: String,
    val teamName: String,
    val actionType: String,
    val team1Score: Int,
    val team2Score: Int,
    val setNumber: Int,
    val timestamp: Long
)

@Serializable
data class P2PTournamentPayload(
    val id: String,
    val format: String,
    val tournamentType: String,
    val winPoints: Int,
    val bestOfSets: Int,
    val createdAt: Long,
    val isActive: Boolean,
    val selectedPlayerIds: List<String>,
    val fixtures: List<P2PFixturePayload>
)

@Serializable
data class P2PEnvelope(
    val type: P2PMessageType,
    val senderId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val tournament: P2PTournamentPayload? = null,
    val scoreUpdate: P2PMatchLogPayload? = null,
    val updatedFixture: P2PFixturePayload? = null,
    val playerRoster: List<P2PPlayerPayload>? = null
)

object P2PSerializer {
    private val jsonFormatter = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun encode(envelope: P2PEnvelope): String {
        return jsonFormatter.encodeToString(envelope)
    }

    fun decode(jsonString: String): P2PEnvelope? {
        return try {
            jsonFormatter.decodeFromString<P2PEnvelope>(jsonString)
        } catch (e: Exception) {
            null
        }
    }
}
