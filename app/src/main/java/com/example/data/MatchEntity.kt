package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.BatsmanState
import com.example.model.BowlerState
import com.example.model.CricketMatchState
import com.example.model.MatchImages
import com.example.model.TeamInfo

@Entity(tableName = "match_state")
data class MatchEntity(
    @PrimaryKey val id: Int = 1,
    val runs: Int,
    val wickets: Int,
    val balls: Int,
    val bat1Name: String,
    val bat1Runs: Int,
    val bat1Balls: Int,
    val bat2Name: String,
    val bat2Runs: Int,
    val bat2Balls: Int,
    val bowlerName: String,
    val bowlerRuns: Int,
    val bowlerWickets: Int,
    val bowlerBalls: Int,
    val bowlerMaidens: Int,
    val bowlerCurrentOverRuns: Int,
    val striker: Int,
    val battingTeamIndex: Int,
    val tourney: String,
    val matchTime: String,
    val team1Name: String,
    val team1Short: String,
    val team1SquadSerialized: String,
    val team2Name: String,
    val team2Short: String,
    val team2SquadSerialized: String,
    val bat1ImgUri: String?,
    val bat2ImgUri: String?,
    val bowlImgUri: String?,
    val flag1ImgUri: String?,
    val flag2ImgUri: String?
) {
    fun toDomain(): CricketMatchState {
        val squad1 = team1SquadSerialized
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { CricketMatchState.DEFAULT_SQUAD_1 }
        val squad2 = team2SquadSerialized
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { CricketMatchState.DEFAULT_SQUAD_2 }

        return CricketMatchState(
            runs = runs,
            wickets = wickets,
            balls = balls,
            bat1 = BatsmanState(name = bat1Name, runs = bat1Runs, balls = bat1Balls),
            bat2 = BatsmanState(name = bat2Name, runs = bat2Runs, balls = bat2Balls),
            bowler = BowlerState(
                name = bowlerName,
                runs = bowlerRuns,
                wickets = bowlerWickets,
                balls = bowlerBalls,
                maidens = bowlerMaidens,
                currentOverRuns = bowlerCurrentOverRuns
            ),
            striker = striker,
            battingTeamIndex = battingTeamIndex,
            tourney = tourney,
            matchTime = matchTime,
            team1 = TeamInfo(fullName = team1Name, shortName = team1Short, squad = squad1),
            team2 = TeamInfo(fullName = team2Name, shortName = team2Short, squad = squad2),
            images = MatchImages(
                bat1Uri = bat1ImgUri,
                bat2Uri = bat2ImgUri,
                bowlUri = bowlImgUri,
                flag1Uri = flag1ImgUri,
                flag2Uri = flag2ImgUri
            )
        )
    }

    companion object {
        fun fromDomain(state: CricketMatchState): MatchEntity = MatchEntity(
            id = 1,
            runs = state.runs,
            wickets = state.wickets,
            balls = state.balls,
            bat1Name = state.bat1.name,
            bat1Runs = state.bat1.runs,
            bat1Balls = state.bat1.balls,
            bat2Name = state.bat2.name,
            bat2Runs = state.bat2.runs,
            bat2Balls = state.bat2.balls,
            bowlerName = state.bowler.name,
            bowlerRuns = state.bowler.runs,
            bowlerWickets = state.bowler.wickets,
            bowlerBalls = state.bowler.balls,
            bowlerMaidens = state.bowler.maidens,
            bowlerCurrentOverRuns = state.bowler.currentOverRuns,
            striker = state.striker,
            battingTeamIndex = state.battingTeamIndex,
            tourney = state.tourney,
            matchTime = state.matchTime,
            team1Name = state.team1.fullName,
            team1Short = state.team1.shortName,
            team1SquadSerialized = state.team1.squad.joinToString("\n"),
            team2Name = state.team2.fullName,
            team2Short = state.team2.shortName,
            team2SquadSerialized = state.team2.squad.joinToString("\n"),
            bat1ImgUri = state.images.bat1Uri,
            bat2ImgUri = state.images.bat2Uri,
            bowlImgUri = state.images.bowlUri,
            flag1ImgUri = state.images.flag1Uri,
            flag2ImgUri = state.images.flag2Uri
        )
    }
}
