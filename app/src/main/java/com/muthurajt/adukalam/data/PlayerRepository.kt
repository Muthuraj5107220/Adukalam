package com.muthurajt.adukalam.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.muthurajt.adukalam.data.model.Player

class PlayerRepository(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_PLAYERS (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_DOB TEXT NOT NULL,
                $COLUMN_IS_ACTIVE INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)

        // Insert default initial players
        val defaultPlayers = listOf(
            Player(name = "Rahul Sharma", dob = "15/08/1998", isActive = true),
            Player(name = "Vikas Kumar", dob = "22/03/2000", isActive = true)
        )
        for (player in defaultPlayers) {
            val values = ContentValues().apply {
                put(COLUMN_ID, player.id)
                put(COLUMN_NAME, player.name)
                put(COLUMN_DOB, player.dob)
                put(COLUMN_IS_ACTIVE, if (player.isActive) 1 else 0)
            }
            db.insert(TABLE_PLAYERS, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PLAYERS")
        onCreate(db)
    }

    fun getPlayers(): List<Player> {
        val playerList = mutableListOf<Player>()
        val db = readableDatabase
        val cursor = db.query(TABLE_PLAYERS, null, null, null, null, null, "$COLUMN_NAME ASC")

        cursor.use {
            val idIndex = it.getColumnIndex(COLUMN_ID)
            val nameIndex = it.getColumnIndex(COLUMN_NAME)
            val dobIndex = it.getColumnIndex(COLUMN_DOB)
            val isActiveIndex = it.getColumnIndex(COLUMN_IS_ACTIVE)

            while (it.moveToNext()) {
                val id = if (idIndex != -1) it.getString(idIndex) else ""
                val name = if (nameIndex != -1) it.getString(nameIndex) else ""
                val dob = if (dobIndex != -1) it.getString(dobIndex) else ""
                val isActive = if (isActiveIndex != -1) it.getInt(isActiveIndex) == 1 else true

                playerList.add(Player(id = id, name = name, dob = dob, isActive = isActive))
            }
        }
        return playerList
    }

    fun addPlayer(player: Player): List<Player> {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, player.id)
            put(COLUMN_NAME, player.name)
            put(COLUMN_DOB, player.dob)
            put(COLUMN_IS_ACTIVE, if (player.isActive) 1 else 0)
        }
        db.insert(TABLE_PLAYERS, null, values)
        return getPlayers()
    }

    fun updatePlayer(player: Player): List<Player> {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, player.name)
            put(COLUMN_DOB, player.dob)
            put(COLUMN_IS_ACTIVE, if (player.isActive) 1 else 0)
        }
        db.update(TABLE_PLAYERS, values, "$COLUMN_ID = ?", arrayOf(player.id))
        return getPlayers()
    }

    fun togglePlayerStatus(playerId: String): List<Player> {
        val players = getPlayers()
        val target = players.find { it.id == playerId }
        if (target != null) {
            val updated = target.copy(isActive = !target.isActive)
            updatePlayer(updated)
        }
        return getPlayers()
    }

    fun deletePlayer(playerId: String): List<Player> {
        val db = writableDatabase
        db.delete(TABLE_PLAYERS, "$COLUMN_ID = ?", arrayOf(playerId))
        return getPlayers()
    }

    companion object {
        private const val DATABASE_NAME = "adukalam_relational.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_PLAYERS = "players"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_DOB = "dob"
        private const val COLUMN_IS_ACTIVE = "is_active"
    }
}
