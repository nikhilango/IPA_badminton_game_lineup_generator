package com.example.lineupgenerator.data

data class AppUiState (
    val players: List<Player> = emptyList()
)

data class Player(
    val id: Int,
    val name: String,
    val level: Int,
    val gender: String
)