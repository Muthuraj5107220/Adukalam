package com.muthurajt.adukalam.ui.match

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchScoringLogicTest {

    @Test
    fun testWinningTeamDetermination() {
        val team1 = "Rahul Sharma"
        val team2 = "Vikas Kumar"

        // Team 1 leads
        assertEquals(team1, getWinningTeam(21, 19, team1, team2))

        // Team 2 leads
        assertEquals(team2, getWinningTeam(18, 21, team1, team2))

        // Tied score
        assertNull(getWinningTeam(20, 20, team1, team2))
    }

    private fun getWinningTeam(t1: Int, t2: Int, name1: String, name2: String): String? {
        if (t1 > t2) return name1
        if (t2 > t1) return name2
        return null
    }
}
