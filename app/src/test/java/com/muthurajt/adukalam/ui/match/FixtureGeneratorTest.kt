package com.muthurajt.adukalam.ui.match

import com.muthurajt.adukalam.data.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FixtureGeneratorTest {

    @Test
    fun testGenerateRoundRobinFixtures() {
        val players = listOf(
            Player(name = "Player A", dob = "01/01/2000"),
            Player(name = "Player B", dob = "02/02/2000"),
            Player(name = "Player C", dob = "03/03/2000"),
            Player(name = "Player D", dob = "04/04/2000")
        )
        val fixtures = FixtureGenerator.generateFixtures(players, "Singles", "Round Robin")
        assertTrue(fixtures.isNotEmpty())
        assertEquals(6, fixtures.size)
    }

    @Test
    fun testGenerateKnockoutFixtures() {
        val players = listOf(
            Player(name = "Player A", dob = "01/01/2000"),
            Player(name = "Player B", dob = "02/02/2000"),
            Player(name = "Player C", dob = "03/03/2000"),
            Player(name = "Player D", dob = "04/04/2000")
        )
        val fixtures = FixtureGenerator.generateFixtures(players, "Singles", "Single Elimination")
        assertTrue(fixtures.isNotEmpty())
        assertEquals(2, fixtures.size)
    }
}
