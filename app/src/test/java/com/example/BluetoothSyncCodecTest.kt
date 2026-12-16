package com.example

import com.example.bluetooth.BluetoothSyncCodec
import com.example.model.BatsmanState
import com.example.model.BowlerState
import com.example.model.CricketMatchState
import com.example.model.TeamInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BluetoothSyncCodecTest {

    @Test
    fun `encode and decode round-trip preserves full match state and squads`() {
        val original = CricketMatchState(
            runs = 148,
            wickets = 4,
            balls = 98,
            bat1 = BatsmanState(name = "Litton Das", runs = 62, balls = 41),
            bat2 = BatsmanState(name = "Mahmudullah", runs = 24, balls = 16),
            bowler = BowlerState(name = "Arshdeep Singh", runs = 29, wickets = 2, balls = 18, maidens = 0, currentOverRuns = 4),
            striker = 2,
            battingTeamIndex = 1,
            tourney = "Asia Cup Final",
            matchTime = "7:30 PM",
            team1 = TeamInfo("Bangladesh", "BAN", listOf("Litton Das", "Mahmudullah")),
            team2 = TeamInfo("India", "IND", listOf("Rohit Sharma", "Arshdeep Singh"))
        )

        val packet = BluetoothSyncCodec.encodeStatePacket(original, includeImages = false)
        val decoded = BluetoothSyncCodec.decodeStatePacket(packet, CricketMatchState())

        assertNotNull(decoded)
        assertEquals(148, decoded!!.runs)
        assertEquals(4, decoded.wickets)
        assertEquals(98, decoded.balls)
        assertEquals(2, decoded.striker)
        assertEquals("Litton Das", decoded.bat1.name)
        assertEquals(62, decoded.bat1.runs)
        assertEquals("Arshdeep Singh", decoded.bowler.name)
        assertEquals("Asia Cup Final", decoded.tourney)
        assertEquals(listOf("Litton Das", "Mahmudullah"), decoded.team1.squad)
    }

    @Test
    fun `invalid packet returns null safely`() {
        val decoded = BluetoothSyncCodec.decodeStatePacket("not-json", CricketMatchState())
        assertNull(decoded)
    }
}
