package com.example.model

data class BatsmanState(
    val name: String,
    val runs: Int = 0,
    val balls: Int = 0
)

data class BowlerState(
    val name: String,
    val runs: Int = 0,
    val wickets: Int = 0,
    val balls: Int = 0,
    val maidens: Int = 0,
    val currentOverRuns: Int = 0
)

data class TeamInfo(
    val fullName: String,
    val shortName: String,
    val squad: List<String>
)

data class MatchImages(
    val bat1Uri: String? = null,
    val bat2Uri: String? = null,
    val bowlUri: String? = null,
    val flag1Uri: String? = null,
    val flag2Uri: String? = null
)

enum class ExtraType {
    WIDE,
    NOBALL,
    BYE,
    LEGBYE
}

data class CricketMatchState(
    val runs: Int = 0,
    val wickets: Int = 0,
    val balls: Int = 0,
    val bat1: BatsmanState = BatsmanState(name = "Shakib Al Hasan"),
    val bat2: BatsmanState = BatsmanState(name = "Towhid Hridoy"),
    val bowler: BowlerState = BowlerState(name = "Jasprit Bumrah"),
    val striker: Int = 1,
    val battingTeamIndex: Int = 1,
    val tourney: String = "ICC T20 World Cup 2024",
    val matchTime: String = "8:45 PM",
    val team1: TeamInfo = TeamInfo(
        fullName = "Bangladesh",
        shortName = "BAN",
        squad = DEFAULT_SQUAD_1
    ),
    val team2: TeamInfo = TeamInfo(
        fullName = "India",
        shortName = "IND",
        squad = DEFAULT_SQUAD_2
    ),
    val images: MatchImages = MatchImages()
) {
    val activeBattingTeam: TeamInfo
        get() = if (battingTeamIndex == 1) team1 else team2

    val activeBowlingTeam: TeamInfo
        get() = if (battingTeamIndex == 1) team2 else team1

    companion object {
        val DEFAULT_SQUAD_1 = listOf(
            "Shakib Al Hasan",
            "Mushfiqur Rahim",
            "Litton Das",
            "Towhid Hridoy",
            "Mahmudullah",
            "Mehidy Hasan",
            "Taskin Ahmed",
            "Mustafizur Rahman",
            "Shoriful Islam",
            "Rishad Hossain",
            "Tanzid Hasan"
        )

        val DEFAULT_SQUAD_2 = listOf(
            "Rohit Sharma",
            "Virat Kohli",
            "Suryakumar Yadav",
            "Rishabh Pant",
            "Hardik Pandya",
            "Jasprit Bumrah",
            "Arshdeep Singh",
            "Kuldeep Yadav",
            "Axar Patel",
            "Shivam Dube",
            "Sanju Samson"
        )
    }
}
