package com.example.lineupgenerator

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.lineupgenerator.data.AppData
import com.example.lineupgenerator.data.AppUiState
import com.example.lineupgenerator.data.Player
import com.example.lineupgenerator.data.TeamDetails
import com.example.lineupgenerator.ui.LineupResponse

class AppViewModel : ViewModel() {
    var uiState by mutableStateOf(
        AppUiState(
            players = (1..6).map { Player(it, "", 1, "m") } +
                    (7..10).map { Player(it, "", 1, "f") },
            teamDetails = TeamDetails(
                "",
                "",
                "Men's Singles"
            ),
            appData = AppData(
                LineupResponse(emptyList(), ""),
                inputsChanged = false),
        )
    )

    fun updatePlayer(updatedPlayer: Player) {
        val newPlayerList = uiState.players.map {
            if (it.id == updatedPlayer.id) updatedPlayer else it
        }
        uiState = uiState.copy(players = newPlayerList)
        Log.i("INPUTS", "Player changed")
    }

    fun updateTeamDetails(updatedTeamDetails: TeamDetails) {
        uiState = uiState.copy(teamDetails = updatedTeamDetails)
        Log.i("INPUTS", "Team details changed")
    }
}