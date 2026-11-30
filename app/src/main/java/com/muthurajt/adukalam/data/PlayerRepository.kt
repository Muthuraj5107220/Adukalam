package com.muthurajt.adukalam.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.FixtureStatus
import com.muthurajt.adukalam.data.model.Player

data class SavedTournament(
    val id: String = java.util.UUID.randomUUID().toString(),
    val format: String,
    val tournamentType: String,
    val winPoints: Int,
    val bestOfSets: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val selectedPlayerIds: List<String> = emptyList(),
    val fixtures: List<Fixture> = emptyList()
)

data class MatchLog(
    val id: String = java.util.UUID.randomUUID().toString(),
    val fixtureId: String,
    val teamName: String,
    val actionType: String, // e.g. "+1 Point" or "-1 Point"
    val team1Score: Int,
    val team2Score: Int,
    val setNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)

class PlayerRepository(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createPlayersTable = """
            CREATE TABLE $TABLE_PLAYERS (
                $COLUMN_PLAYER_ID TEXT PRIMARY KEY,
                $COLUMN_PLAYER_NAME TEXT NOT NULL,
                $COLUMN_PLAYER_DOB TEXT NOT NULL,
                $COLUMN_PLAYER_IS_ACTIVE INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createPlayersTable)

        val createTournamentsTable = """
            CREATE TABLE $TABLE_TOURNAMENTS (
                $COLUMN_TOURNEY_ID TEXT PRIMARY KEY,
                $COLUMN_TOURNEY_FORMAT TEXT NOT NULL,
                $COLUMN_TOURNEY_TYPE TEXT NOT NULL,
                $COLUMN_TOURNEY_WIN_POINTS INTEGER NOT NULL,
                $COLUMN_TOURNEY_BEST_OF_SETS INTEGER NOT NULL,
                $COLUMN_TOURNEY_CREATED_AT INTEGER NOT NULL,
                $COLUMN_TOURNEY_IS_ACTIVE INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTournamentsTable)

        val createTournamentPlayersTable = """
            CREATE TABLE $TABLE_TOURNAMENT_PLAYERS (
                $COLUMN_TP_TOURNEY_ID TEXT NOT NULL,
                $COLUMN_TP_PLAYER_ID TEXT NOT NULL,
                PRIMARY KEY ($COLUMN_TP_TOURNEY_ID, $COLUMN_TP_PLAYER_ID),
                FOREIGN KEY ($COLUMN_TP_TOURNEY_ID) REFERENCES $TABLE_TOURNAMENTS($COLUMN_TOURNEY_ID) ON DELETE CASCADE,
                FOREIGN KEY ($COLUMN_TP_PLAYER_ID) REFERENCES $TABLE_PLAYERS($COLUMN_PLAYER_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createTournamentPlayersTable)

        val createFixturesTable = """
            CREATE TABLE $TABLE_FIXTURES (
                $COLUMN_FIX_ID TEXT PRIMARY KEY,
                $COLUMN_FIX_TOURNEY_ID TEXT NOT NULL,
                $COLUMN_FIX_ROUND_NAME TEXT NOT NULL,
                $COLUMN_FIX_TEAM1 TEXT NOT NULL,
                $COLUMN_FIX_TEAM2 TEXT NOT NULL,
                $COLUMN_FIX_STATUS TEXT NOT NULL,
                $COLUMN_FIX_RESULT_SCORE TEXT,
                $COLUMN_FIX_WINNER TEXT,
                FOREIGN KEY ($COLUMN_FIX_TOURNEY_ID) REFERENCES $TABLE_TOURNAMENTS($COLUMN_TOURNEY_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createFixturesTable)

        val createMatchLogsTable = """
            CREATE TABLE $TABLE_MATCH_LOGS (
                $COLUMN_LOG_ID TEXT PRIMARY KEY,
                $COLUMN_LOG_FIXTURE_ID TEXT NOT NULL,
                $COLUMN_LOG_TEAM_NAME TEXT NOT NULL,
                $COLUMN_LOG_ACTION_TYPE TEXT NOT NULL,
                $COLUMN_LOG_T1_SCORE INTEGER NOT NULL,
                $COLUMN_LOG_T2_SCORE INTEGER NOT NULL,
                $COLUMN_LOG_SET_NUMBER INTEGER NOT NULL,
                $COLUMN_LOG_TIMESTAMP INTEGER NOT NULL,
                FOREIGN KEY ($COLUMN_LOG_FIXTURE_ID) REFERENCES $TABLE_FIXTURES($COLUMN_FIX_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createMatchLogsTable)

        // Database Performance Indices
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_fixtures_tourney_id ON $TABLE_FIXTURES($COLUMN_FIX_TOURNEY_ID)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_match_logs_fixture_id ON $TABLE_MATCH_LOGS($COLUMN_LOG_FIXTURE_ID)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tournaments_active ON $TABLE_TOURNAMENTS($COLUMN_TOURNEY_IS_ACTIVE)")

        // Insert default initial players including 10 with Tamil names
        val defaultPlayers = listOf(
            Player(name = "Karthikeyan", dob = "12/04/1995", isActive = true),
            Player(name = "Murugan", dob = "05/11/1997", isActive = true),
            Player(name = "Senthil Kumar", dob = "19/02/1994", isActive = true),
            Player(name = "Saravanan", dob = "30/07/1996", isActive = true),
            Player(name = "Elango", dob = "14/09/1999", isActive = true),
            Player(name = "Kumaran", dob = "03/01/1995", isActive = true),
            Player(name = "Manickam", dob = "18/06/1997", isActive = true),
            Player(name = "Arivazhagan", dob = "25/10/1993", isActive = true),
            Player(name = "Pugazhenthi", dob = "08/12/1998", isActive = true),
            Player(name = "Senthil Nathan", dob = "11/05/1996", isActive = true)
        )
        for (player in defaultPlayers) {
            val values = ContentValues().apply {
                put(COLUMN_PLAYER_ID, player.id)
                put(COLUMN_PLAYER_NAME, player.name)
                put(COLUMN_PLAYER_DOB, player.dob)
                put(COLUMN_PLAYER_IS_ACTIVE, if (player.isActive) 1 else 0)
            }
            db.insert(TABLE_PLAYERS, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MATCH_LOGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FIXTURES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TOURNAMENT_PLAYERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TOURNAMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PLAYERS")
        onCreate(db)
    }

    // --- Player Operations ---
    fun getPlayers(): List<Player> {
        val playerList = mutableListOf<Player>()
        val db = readableDatabase
        val cursor = db.query(TABLE_PLAYERS, null, null, null, null, null, "$COLUMN_PLAYER_NAME ASC")

        cursor.use {
            val idIdx = it.getColumnIndex(COLUMN_PLAYER_ID)
            val nameIdx = it.getColumnIndex(COLUMN_PLAYER_NAME)
            val dobIdx = it.getColumnIndex(COLUMN_PLAYER_DOB)
            val activeIdx = it.getColumnIndex(COLUMN_PLAYER_IS_ACTIVE)

            while (it.moveToNext()) {
                val id = if (idIdx != -1) it.getString(idIdx) else ""
                val name = if (nameIdx != -1) it.getString(nameIdx) else ""
                val dob = if (dobIdx != -1) it.getString(dobIdx) else ""
                val isActive = if (activeIdx != -1) it.getInt(activeIdx) == 1 else true
                playerList.add(Player(id = id, name = name, dob = dob, isActive = isActive))
            }
        }
        return playerList
    }

    fun addPlayer(player: Player): List<Player> {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PLAYER_ID, player.id)
            put(COLUMN_PLAYER_NAME, player.name)
            put(COLUMN_PLAYER_DOB, player.dob)
            put(COLUMN_PLAYER_IS_ACTIVE, if (player.isActive) 1 else 0)
        }
        db.insert(TABLE_PLAYERS, null, values)
        return getPlayers()
    }

    fun updatePlayer(player: Player): List<Player> {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PLAYER_NAME, player.name)
            put(COLUMN_PLAYER_DOB, player.dob)
            put(COLUMN_PLAYER_IS_ACTIVE, if (player.isActive) 1 else 0)
        }
        db.update(TABLE_PLAYERS, values, "$COLUMN_PLAYER_ID = ?", arrayOf(player.id))
        return getPlayers()
    }

    fun upsertPlayerFromP2P(player: Player): List<Player> {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PLAYER_ID, player.id)
            put(COLUMN_PLAYER_NAME, player.name)
            put(COLUMN_PLAYER_DOB, player.dob)
            put(COLUMN_PLAYER_IS_ACTIVE, if (player.isActive) 1 else 0)
        }
        db.insertWithOnConflict(TABLE_PLAYERS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return getPlayers()
    }

    fun togglePlayerStatus(playerId: String): List<Player> {
        val players = getPlayers()
        val target = players.find { it.id == playerId }
        if (target != null) {
            updatePlayer(target.copy(isActive = !target.isActive))
        }
        return getPlayers()
    }

    fun deletePlayer(playerId: String): List<Player> {
        val db = writableDatabase
        db.delete(TABLE_PLAYERS, "$COLUMN_PLAYER_ID = ?", arrayOf(playerId))
        return getPlayers()
    }

    // --- Tournament & Fixture Relational Operations ---
    fun saveTournament(tournament: SavedTournament) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Deactivate any existing active tournaments
            val deactivateValues = ContentValues().apply { put(COLUMN_TOURNEY_IS_ACTIVE, 0) }
            db.update(TABLE_TOURNAMENTS, deactivateValues, null, null)

            // Insert new tournament
            val tourneyValues = ContentValues().apply {
                put(COLUMN_TOURNEY_ID, tournament.id)
                put(COLUMN_TOURNEY_FORMAT, tournament.format)
                put(COLUMN_TOURNEY_TYPE, tournament.tournamentType)
                put(COLUMN_TOURNEY_WIN_POINTS, tournament.winPoints)
                put(COLUMN_TOURNEY_BEST_OF_SETS, tournament.bestOfSets)
                put(COLUMN_TOURNEY_CREATED_AT, tournament.createdAt)
                put(COLUMN_TOURNEY_IS_ACTIVE, 1)
            }
            db.insertWithOnConflict(TABLE_TOURNAMENTS, null, tourneyValues, SQLiteDatabase.CONFLICT_REPLACE)

            // Insert tournament-player relations into junction table
            for (playerId in tournament.selectedPlayerIds) {
                val tpValues = ContentValues().apply {
                    put(COLUMN_TP_TOURNEY_ID, tournament.id)
                    put(COLUMN_TP_PLAYER_ID, playerId)
                }
                db.insertWithOnConflict(TABLE_TOURNAMENT_PLAYERS, null, tpValues, SQLiteDatabase.CONFLICT_REPLACE)
            }

            // Insert fixtures linked to tournament
            for (fixture in tournament.fixtures) {
                val fixValues = ContentValues().apply {
                    put(COLUMN_FIX_ID, fixture.id)
                    put(COLUMN_FIX_TOURNEY_ID, tournament.id)
                    put(COLUMN_FIX_ROUND_NAME, fixture.roundName)
                    put(COLUMN_FIX_TEAM1, fixture.team1)
                    put(COLUMN_FIX_TEAM2, fixture.team2)
                    put(COLUMN_FIX_STATUS, fixture.status.name)
                    put(COLUMN_FIX_RESULT_SCORE, fixture.resultScore)
                    put(COLUMN_FIX_WINNER, fixture.winner)
                }
                db.insertWithOnConflict(TABLE_FIXTURES, null, fixValues, SQLiteDatabase.CONFLICT_REPLACE)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getActiveTournament(): SavedTournament? {
        val db = readableDatabase
        val tourneyCursor = db.query(
            TABLE_TOURNAMENTS,
            null,
            "$COLUMN_TOURNEY_IS_ACTIVE = 1",
            null,
            null,
            null,
            null,
            "1"
        )

        var tournament: SavedTournament? = null
        tourneyCursor.use {
            if (it.moveToFirst()) {
                val idIdx = it.getColumnIndex(COLUMN_TOURNEY_ID)
                val formatIdx = it.getColumnIndex(COLUMN_TOURNEY_FORMAT)
                val typeIdx = it.getColumnIndex(COLUMN_TOURNEY_TYPE)
                val winPtsIdx = it.getColumnIndex(COLUMN_TOURNEY_WIN_POINTS)
                val bestSetsIdx = it.getColumnIndex(COLUMN_TOURNEY_BEST_OF_SETS)
                val createdAtIdx = it.getColumnIndex(COLUMN_TOURNEY_CREATED_AT)

                val id = if (idIdx != -1) it.getString(idIdx) else ""
                val format = if (formatIdx != -1) it.getString(formatIdx) else ""
                val tournamentType = if (typeIdx != -1) it.getString(typeIdx) else ""
                val winPoints = if (winPtsIdx != -1) it.getInt(winPtsIdx) else 21
                val bestOfSets = if (bestSetsIdx != -1) it.getInt(bestSetsIdx) else 3
                val createdAt = if (createdAtIdx != -1) it.getLong(createdAtIdx) else 0L

                // Get selected player IDs from junction table
                val playerIds = mutableListOf<String>()
                val tpCursor = db.query(
                    TABLE_TOURNAMENT_PLAYERS,
                    arrayOf(COLUMN_TP_PLAYER_ID),
                    "$COLUMN_TP_TOURNEY_ID = ?",
                    arrayOf(id),
                    null,
                    null,
                    null
                )
                tpCursor.use { tp ->
                    val pIdIdx = tp.getColumnIndex(COLUMN_TP_PLAYER_ID)
                    while (tp.moveToNext()) {
                        if (pIdIdx != -1) playerIds.add(tp.getString(pIdIdx))
                    }
                }

                // Get fixtures linked to tournament
                val fixtures = mutableListOf<Fixture>()
                val fixCursor = db.query(
                    TABLE_FIXTURES,
                    null,
                    "$COLUMN_FIX_TOURNEY_ID = ?",
                    arrayOf(id),
                    null,
                    null,
                    null
                )
                fixCursor.use { fix ->
                    val fIdIdx = fix.getColumnIndex(COLUMN_FIX_ID)
                    val rNameIdx = fix.getColumnIndex(COLUMN_FIX_ROUND_NAME)
                    val t1Idx = fix.getColumnIndex(COLUMN_FIX_TEAM1)
                    val t2Idx = fix.getColumnIndex(COLUMN_FIX_TEAM2)
                    val statusIdx = fix.getColumnIndex(COLUMN_FIX_STATUS)
                    val resScoreIdx = fix.getColumnIndex(COLUMN_FIX_RESULT_SCORE)
                    val winnerIdx = fix.getColumnIndex(COLUMN_FIX_WINNER)

                    while (fix.moveToNext()) {
                        val fId = if (fIdIdx != -1) fix.getString(fIdIdx) else ""
                        val rName = if (rNameIdx != -1) fix.getString(rNameIdx) else ""
                        val t1 = if (t1Idx != -1) fix.getString(t1Idx) else ""
                        val t2 = if (t2Idx != -1) fix.getString(t2Idx) else ""
                        val statusStr = if (statusIdx != -1) fix.getString(statusIdx) else "UPCOMING"
                        val status = try { FixtureStatus.valueOf(statusStr) } catch (ex: Exception) { FixtureStatus.UPCOMING }
                        val resScore = if (resScoreIdx != -1) fix.getString(resScoreIdx) else null
                        val winner = if (winnerIdx != -1) fix.getString(winnerIdx) else null

                        fixtures.add(Fixture(id = fId, roundName = rName, team1 = t1, team2 = t2, status = status, resultScore = resScore, winner = winner))
                    }
                }

                tournament = SavedTournament(
                    id = id,
                    format = format,
                    tournamentType = tournamentType,
                    winPoints = winPoints,
                    bestOfSets = bestOfSets,
                    createdAt = createdAt,
                    isActive = true,
                    selectedPlayerIds = playerIds,
                    fixtures = fixtures
                )
            }
        }
        return tournament
    }

    fun updateFixture(fixture: Fixture) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FIX_STATUS, fixture.status.name)
            put(COLUMN_FIX_RESULT_SCORE, fixture.resultScore)
            put(COLUMN_FIX_WINNER, fixture.winner)
        }
        db.update(TABLE_FIXTURES, values, "$COLUMN_FIX_ID = ?", arrayOf(fixture.id))
    }

    fun clearActiveTournament() {
        val db = writableDatabase
        val values = ContentValues().apply { put(COLUMN_TOURNEY_IS_ACTIVE, 0) }
        db.update(TABLE_TOURNAMENTS, values, null, null)
    }

    // --- Match Logs Operations ---
    fun logPoint(log: MatchLog) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LOG_ID, log.id)
            put(COLUMN_LOG_FIXTURE_ID, log.fixtureId)
            put(COLUMN_LOG_TEAM_NAME, log.teamName)
            put(COLUMN_LOG_ACTION_TYPE, log.actionType)
            put(COLUMN_LOG_T1_SCORE, log.team1Score)
            put(COLUMN_LOG_T2_SCORE, log.team2Score)
            put(COLUMN_LOG_SET_NUMBER, log.setNumber)
            put(COLUMN_LOG_TIMESTAMP, log.timestamp)
        }
        db.insertWithOnConflict(TABLE_MATCH_LOGS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getLogsForFixture(fixtureId: String): List<MatchLog> {
        val logs = mutableListOf<MatchLog>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_MATCH_LOGS,
            null,
            "$COLUMN_LOG_FIXTURE_ID = ?",
            arrayOf(fixtureId),
            null,
            null,
            "$COLUMN_LOG_TIMESTAMP ASC"
        )
        cursor.use {
            val idIdx = it.getColumnIndex(COLUMN_LOG_ID)
            val fIdIdx = it.getColumnIndex(COLUMN_LOG_FIXTURE_ID)
            val teamIdx = it.getColumnIndex(COLUMN_LOG_TEAM_NAME)
            val actionIdx = it.getColumnIndex(COLUMN_LOG_ACTION_TYPE)
            val t1Idx = it.getColumnIndex(COLUMN_LOG_T1_SCORE)
            val t2Idx = it.getColumnIndex(COLUMN_LOG_T2_SCORE)
            val setIdx = it.getColumnIndex(COLUMN_LOG_SET_NUMBER)
            val timeIdx = it.getColumnIndex(COLUMN_LOG_TIMESTAMP)

            while (it.moveToNext()) {
                val id = if (idIdx != -1) it.getString(idIdx) else ""
                val fId = if (fIdIdx != -1) it.getString(fIdIdx) else ""
                val team = if (teamIdx != -1) it.getString(teamIdx) else ""
                val action = if (actionIdx != -1) it.getString(actionIdx) else ""
                val t1 = if (t1Idx != -1) it.getInt(t1Idx) else 0
                val t2 = if (t2Idx != -1) it.getInt(t2Idx) else 0
                val setNum = if (setIdx != -1) it.getInt(setIdx) else 1
                val time = if (timeIdx != -1) it.getLong(timeIdx) else 0L

                logs.add(MatchLog(id = id, fixtureId = fId, teamName = team, actionType = action, team1Score = t1, team2Score = t2, setNumber = setNum, timestamp = time))
            }
        }
        return logs
    }

    companion object {
        private const val DATABASE_NAME = "adukalam_relational.db"
        private const val DATABASE_VERSION = 4

        private const val TABLE_PLAYERS = "players"
        private const val COLUMN_PLAYER_ID = "id"
        private const val COLUMN_PLAYER_NAME = "name"
        private const val COLUMN_PLAYER_DOB = "dob"
        private const val COLUMN_PLAYER_IS_ACTIVE = "is_active"

        private const val TABLE_TOURNAMENTS = "tournaments"
        private const val COLUMN_TOURNEY_ID = "id"
        private const val COLUMN_TOURNEY_FORMAT = "format"
        private const val COLUMN_TOURNEY_TYPE = "tournament_type"
        private const val COLUMN_TOURNEY_WIN_POINTS = "win_points"
        private const val COLUMN_TOURNEY_BEST_OF_SETS = "best_of_sets"
        private const val COLUMN_TOURNEY_CREATED_AT = "created_at"
        private const val COLUMN_TOURNEY_IS_ACTIVE = "is_active"

        private const val TABLE_TOURNAMENT_PLAYERS = "tournament_players"
        private const val COLUMN_TP_TOURNEY_ID = "tournament_id"
        private const val COLUMN_TP_PLAYER_ID = "player_id"

        private const val TABLE_FIXTURES = "fixtures"
        private const val COLUMN_FIX_ID = "id"
        private const val COLUMN_FIX_TOURNEY_ID = "tournament_id"
        private const val COLUMN_FIX_ROUND_NAME = "round_name"
        private const val COLUMN_FIX_TEAM1 = "team1"
        private const val COLUMN_FIX_TEAM2 = "team2"
        private const val COLUMN_FIX_STATUS = "status"
        private const val COLUMN_FIX_RESULT_SCORE = "result_score"
        private const val COLUMN_FIX_WINNER = "winner"

        private const val TABLE_MATCH_LOGS = "match_logs"
        private const val COLUMN_LOG_ID = "id"
        private const val COLUMN_LOG_FIXTURE_ID = "fixture_id"
        private const val COLUMN_LOG_TEAM_NAME = "team_name"
        private const val COLUMN_LOG_ACTION_TYPE = "action_type"
        private const val COLUMN_LOG_T1_SCORE = "team1_score"
        private const val COLUMN_LOG_T2_SCORE = "team2_score"
        private const val COLUMN_LOG_SET_NUMBER = "set_number"
        private const val COLUMN_LOG_TIMESTAMP = "timestamp"
    }
}
