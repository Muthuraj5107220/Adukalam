package com.muthurajt.adukalam.ui.match

import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.FixtureStatus
import com.muthurajt.adukalam.data.model.Player

object FixtureGenerator {

    fun generateFixtures(
        players: List<Player>,
        format: String,
        tournamentType: String
    ): List<Fixture> {
        val names = players.map { it.name }
        val fixtures = mutableListOf<Fixture>()

        // If Doubles, form pairs
        val participants = if (format.contains("Doubles") && names.size >= 4) {
            val teams = mutableListOf<String>()
            for (i in 0 until names.size step 2) {
                if (i + 1 < names.size) {
                    teams.add("${names[i]} & ${names[i + 1]}")
                }
            }
            teams
        } else {
            names
        }

        if (tournamentType == "Round Robin") {
            // Generate Round Robin pairings
            val n = participants.size
            val list = participants.toMutableList()
            if (n % 2 != 0) {
                list.add("Bye")
            }
            val numRounds = list.size - 1
            val halfSize = list.size / 2

            for (round in 0 until numRounds) {
                val roundLabel = "Round ${round + 1}"
                for (i in 0 until halfSize) {
                    val p1 = list[i]
                    val p2 = list[list.size - 1 - i]
                    if (p1 != "Bye" && p2 != "Bye") {
                        fixtures.add(
                            Fixture(
                                roundName = roundLabel,
                                team1 = p1,
                                team2 = p2,
                                status = FixtureStatus.UPCOMING
                            )
                        )
                    }
                }
                // Rotate list (keep first element fixed)
                val last = list.removeAt(list.size - 1)
                list.add(1, last)
            }
        } else {
            // Knockout Fixtures
            val roundName = if (participants.size > 4) "Quarterfinals" else if (participants.size > 2) "Semifinals" else "Finals"
            var matchNum = 1
            for (i in 0 until participants.size step 2) {
                if (i + 1 < participants.size) {
                    fixtures.add(
                        Fixture(
                            roundName = "$roundName (Match $matchNum)",
                            team1 = participants[i],
                            team2 = participants[i + 1],
                            status = FixtureStatus.UPCOMING
                        )
                    )
                    matchNum++
                }
            }
        }

        return fixtures
    }
}
