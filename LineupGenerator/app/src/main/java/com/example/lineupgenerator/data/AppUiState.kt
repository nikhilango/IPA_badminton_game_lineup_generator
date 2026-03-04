package com.example.lineupgenerator.data

import com.example.lineupgenerator.ui.LineupResponse

data class AppUiState (
    val players: List<Player> = emptyList(),
    val teamDetails: TeamDetails,
    val appData: AppData
)

data class Player(
    val id: Int,
    val name: String,
    val level: Int,
    val gender: String
)

data class TeamDetails(
    val ownTeamContext: String,
    val opponentsTeamContext: String,
    val gameFocus: String
)

data class AppData(
    val response: LineupResponse,
    val inputsChanged: Boolean
)