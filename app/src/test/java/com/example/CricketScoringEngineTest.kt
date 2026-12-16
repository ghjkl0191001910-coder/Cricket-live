package com.example

import com.example.domain.CricketScoringEngine
import com.example.model.CricketMatchState
import com.example.model.ExtraType
import org.junit.Assert.assertEquals
import org.junit.Test

class CricketScoringEngineTest {

    @Test
    fun `scoring runs updates team, striker, bowler, and swaps strike on odd runs`() {
        var state = CricketMatchState()
        state = CricketScoringEngine.applyRun(state, 4)
        assertEquals(4, state.runs)
        assertEquals(1, state.balls)
        assertEquals(4, state.bat1.runs)
        assertEquals(1, state.bat1.balls)
        assertEquals(1, state.striker)

        state = CricketScoringEngine.applyRun(state, 1)
        assertEquals(5, state.runs)
        assertEquals(2, state.balls)
        assertEquals(5, state.bat1.runs)
        assertEquals(2, state.bat1.balls)
        assertEquals(2, state.striker)
        assertEquals("0.2-0-5-0", CricketScoringEngine.formatBowlerStats(state.bowler))
    }

    @Test
    fun `completing maiden over increments maidens and rotates strike`() {
        var state = CricketMatchState()
        repeat(6) {
            state = CricketScoringEngine.applyRun(state, 0)
        }
        assertEquals(6, state.balls)
        assertEquals("1.0", CricketScoringEngine.formatOvers(state.balls))
        assertEquals(2, state.striker)
        assertEquals("1.0-1-0-0", CricketScoringEngine.formatBowlerStats(state.bowler))
    }

    @Test
    fun `wide and noball add run without counting legal ball`() {
        var state = CricketMatchState()
        state = CricketScoringEngine.applyExtra(state, ExtraType.WIDE)
        state = CricketScoringEngine.applyExtra(state, ExtraType.NOBALL)
        assertEquals(2, state.runs)
        assertEquals(0, state.balls)
        assertEquals(0, state.bat1.balls)
        assertEquals("0.0-0-2-0", CricketScoringEngine.formatBowlerStats(state.bowler))
    }

    @Test
    fun `bye and legbye count legal ball without adding bowler runs`() {
        var state = CricketMatchState()
        state = CricketScoringEngine.applyExtra(state, ExtraType.BYE)
        assertEquals(1, state.runs)
        assertEquals(1, state.balls)
        assertEquals(2, state.striker)
        assertEquals("0.1-0-0-0", CricketScoringEngine.formatBowlerStats(state.bowler))
    }

    @Test
    fun `wicket increments wickets and bowler wickets`() {
        var state = CricketMatchState()
        state = CricketScoringEngine.applyWicket(state)
        assertEquals(1, state.wickets)
        assertEquals(1, state.balls)
        assertEquals("0.1-0-0-1", CricketScoringEngine.formatBowlerStats(state.bowler))
    }

    @Test
    fun `reset clears score while preserving team names and squads`() {
        var state = CricketMatchState()
        state = CricketScoringEngine.applyRun(state, 6)
        state = CricketScoringEngine.applyWicket(state)
        val reset = CricketScoringEngine.resetScore(state)
        assertEquals(0, reset.runs)
        assertEquals(0, reset.wickets)
        assertEquals(0, reset.balls)
        assertEquals("Bangladesh", reset.team1.fullName)
        assertEquals("India", reset.team2.fullName)
        assertEquals(11, reset.team1.squad.size)
    }
}
