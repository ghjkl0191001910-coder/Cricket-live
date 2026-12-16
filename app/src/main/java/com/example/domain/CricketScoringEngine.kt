package com.example.domain

import com.example.model.BowlerState
import com.example.model.CricketMatchState
import com.example.model.ExtraType
import java.util.Locale

object CricketScoringEngine {

    fun applyRun(state: CricketMatchState, runsScored: Int): CricketMatchState {
        val newTeamRuns = state.runs + runsScored
        val newTeamBalls = state.balls + 1

        val updatedBat1 = if (state.striker == 1) {
            state.bat1.copy(runs = state.bat1.runs + runsScored, balls = state.bat1.balls + 1)
        } else {
            state.bat1
        }
        val updatedBat2 = if (state.striker == 2) {
            state.bat2.copy(runs = state.bat2.runs + runsScored, balls = state.bat2.balls + 1)
        } else {
            state.bat2
        }

        val updatedBowler = advanceBowlerLegalBall(
            bowler = state.bowler,
            runsConceded = runsScored,
            wicketTaken = false
        )

        var nextStriker = if (runsScored % 2 == 1) toggleStriker(state.striker) else state.striker
        if (newTeamBalls % 6 == 0) {
            nextStriker = toggleStriker(nextStriker)
        }

        return state.copy(
            runs = newTeamRuns,
            balls = newTeamBalls,
            bat1 = updatedBat1,
            bat2 = updatedBat2,
            bowler = updatedBowler,
            striker = nextStriker
        )
    }

    fun applyWicket(state: CricketMatchState): CricketMatchState {
        if (state.wickets >= 10) return state
        val newTeamBalls = state.balls + 1

        val updatedBat1 = if (state.striker == 1) {
            state.bat1.copy(balls = state.bat1.balls + 1)
        } else {
            state.bat1
        }
        val updatedBat2 = if (state.striker == 2) {
            state.bat2.copy(balls = state.bat2.balls + 1)
        } else {
            state.bat2
        }

        val updatedBowler = advanceBowlerLegalBall(
            bowler = state.bowler,
            runsConceded = 0,
            wicketTaken = true
        )

        val nextStriker = if (newTeamBalls % 6 == 0) toggleStriker(state.striker) else state.striker

        return state.copy(
            wickets = state.wickets + 1,
            balls = newTeamBalls,
            bat1 = updatedBat1,
            bat2 = updatedBat2,
            bowler = updatedBowler,
            striker = nextStriker
        )
    }

    fun applyExtra(state: CricketMatchState, type: ExtraType): CricketMatchState {
        return when (type) {
            ExtraType.WIDE, ExtraType.NOBALL -> {
                state.copy(
                    runs = state.runs + 1,
                    bowler = state.bowler.copy(
                        runs = state.bowler.runs + 1,
                        currentOverRuns = state.bowler.currentOverRuns + 1
                    )
                )
            }
            ExtraType.BYE, ExtraType.LEGBYE -> {
                val newTeamBalls = state.balls + 1
                val updatedBat1 = if (state.striker == 1) {
                    state.bat1.copy(balls = state.bat1.balls + 1)
                } else {
                    state.bat1
                }
                val updatedBat2 = if (state.striker == 2) {
                    state.bat2.copy(balls = state.bat2.balls + 1)
                } else {
                    state.bat2
                }
                val updatedBowler = advanceBowlerLegalBall(
                    bowler = state.bowler,
                    runsConceded = 0,
                    wicketTaken = false
                )
                // 1 run bye/legbye swaps strike, then end-of-over swaps again if 6th ball
                var nextStriker = toggleStriker(state.striker)
                if (newTeamBalls % 6 == 0) {
                    nextStriker = toggleStriker(nextStriker)
                }
                state.copy(
                    runs = state.runs + 1,
                    balls = newTeamBalls,
                    bat1 = updatedBat1,
                    bat2 = updatedBat2,
                    bowler = updatedBowler,
                    striker = nextStriker
                )
            }
        }
    }

    fun swapStriker(state: CricketMatchState): CricketMatchState {
        return state.copy(striker = toggleStriker(state.striker))
    }

    fun resetScore(state: CricketMatchState): CricketMatchState {
        return state.copy(
            runs = 0,
            wickets = 0,
            balls = 0,
            bat1 = state.bat1.copy(runs = 0, balls = 0),
            bat2 = state.bat2.copy(runs = 0, balls = 0),
            bowler = state.bowler.copy(
                runs = 0,
                wickets = 0,
                balls = 0,
                maidens = 0,
                currentOverRuns = 0
            ),
            striker = 1
        )
    }

    private fun advanceBowlerLegalBall(
        bowler: BowlerState,
        runsConceded: Int,
        wicketTaken: Boolean
    ): BowlerState {
        val newBalls = bowler.balls + 1
        val newOverRuns = bowler.currentOverRuns + runsConceded
        val overCompleted = newBalls % 6 == 0
        val earnedMaiden = overCompleted && newOverRuns == 0

        return bowler.copy(
            balls = newBalls,
            runs = bowler.runs + runsConceded,
            wickets = bowler.wickets + if (wicketTaken) 1 else 0,
            maidens = bowler.maidens + if (earnedMaiden) 1 else 0,
            currentOverRuns = if (overCompleted) 0 else newOverRuns
        )
    }

    private fun toggleStriker(striker: Int): Int = if (striker == 1) 2 else 1

    fun formatOvers(balls: Int): String = "${balls / 6}.${balls % 6}"

    fun calculateRunRate(runs: Int, balls: Int): String {
        if (balls <= 0) return "0.00"
        val overs = balls / 6.0
        return String.format(Locale.US, "%.2f", runs / overs)
    }

    fun formatBowlerStats(bowler: BowlerState): String {
        return "${formatOvers(bowler.balls)}-${bowler.maidens}-${bowler.runs}-${bowler.wickets}"
    }
}
