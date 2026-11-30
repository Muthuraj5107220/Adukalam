package com.muthurajt.adukalam.data

import android.content.Context
import android.content.SharedPreferences
import com.muthurajt.adukalam.data.model.Player
import org.json.JSONArray
import org.json.JSONObject

class PlayerRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getPlayers(): List<Player> {
        val jsonString = prefs.getString(KEY_PLAYERS, null) ?: return defaultPlayers()
        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<Player>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Player(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        dob = obj.optString("dob"),
                        isActive = obj.optBoolean("isActive", true)
                    )
                )
            }
            list
        } catch (e: Exception) {
            defaultPlayers()
        }
    }

    fun savePlayers(players: List<Player>) {
        val jsonArray = JSONArray()
        for (player in players) {
            val obj = JSONObject().apply {
                put("id", player.id)
                put("name", player.name)
                put("dob", player.dob)
                put("isActive", player.isActive)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_PLAYERS, jsonArray.toString()).apply()
    }

    fun addPlayer(player: Player): List<Player> {
        val current = getPlayers().toMutableList()
        current.add(0, player)
        savePlayers(current)
        return current
    }

    fun updatePlayer(updatedPlayer: Player): List<Player> {
        val current = getPlayers().map {
            if (it.id == updatedPlayer.id) updatedPlayer else it
        }
        savePlayers(current)
        return current
    }

    fun togglePlayerStatus(playerId: String): List<Player> {
        val current = getPlayers().map {
            if (it.id == playerId) it.copy(isActive = !it.isActive) else it
        }
        savePlayers(current)
        return current
    }

    fun deletePlayer(playerId: String): List<Player> {
        val current = getPlayers().filterNot { it.id == playerId }
        savePlayers(current)
        return current
    }

    private fun defaultPlayers(): List<Player> {
        val initial = listOf(
            Player(name = "Player 1", dob = "15/08/1998", isActive = true),
            Player(name = "Player 2", dob = "22/03/2000", isActive = true)
        )
        savePlayers(initial)
        return initial
    }

    companion object {
        private const val PREFS_NAME = "adukalam_players_prefs"
        private const val KEY_PLAYERS = "key_players_list"
    }
}
