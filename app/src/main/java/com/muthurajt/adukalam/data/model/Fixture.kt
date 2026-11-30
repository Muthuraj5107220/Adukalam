package com.muthurajt.adukalam.data.model

data class Fixture(
    val id: String = java.util.UUID.randomUUID().toString(),
    val roundName: String,
    val team1: String,
    val team2: String,
    val status: FixtureStatus = FixtureStatus.UPCOMING,
    val resultScore: String? = null,
    val winner: String? = null
)

enum class FixtureStatus {
    UPCOMING, IN_PROGRESS, COMPLETED
}
