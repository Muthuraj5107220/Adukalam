package com.muthurajt.adukalam.data.p2p

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class P2PPayloadTest {

    @Test
    fun testP2PEnvelopeSerializationAndDeserialization() {
        val scorePayload = P2PMatchLogPayload(
            id = "log-1",
            fixtureId = "fix-100",
            teamName = "Team A",
            actionType = "+1 Point",
            team1Score = 15,
            team2Score = 12,
            setNumber = 1,
            timestamp = 1700000000000L
        )

        val envelope = P2PEnvelope(
            type = P2PMessageType.SCORE_UPDATE,
            senderId = "NODE1234",
            scoreUpdate = scorePayload
        )

        val jsonStr = P2PSerializer.encode(envelope)
        assertTrue(jsonStr.contains("SCORE_UPDATE"))
        assertTrue(jsonStr.contains("Team A"))

        val decoded = P2PSerializer.decode(jsonStr)
        assertNotNull(decoded)
        assertEquals(P2PMessageType.SCORE_UPDATE, decoded?.type)
        assertEquals("NODE1234", decoded?.senderId)
        assertEquals(15, decoded?.scoreUpdate?.team1Score)
        assertEquals(12, decoded?.scoreUpdate?.team2Score)
    }

    @Test
    fun testOpenDhtInfoHashComputation() {
        val node = OpenDhtNode()
        val hash = node.computeInfoHash("ADUK42")
        assertNotNull(hash)
        assertEquals(40, hash.length) // SHA-1 hex string is 40 characters long
    }
}
