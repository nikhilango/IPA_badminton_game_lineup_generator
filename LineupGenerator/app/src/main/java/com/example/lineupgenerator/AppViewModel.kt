package com.example.lineupgenerator

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lineupgenerator.data.AppData
import com.example.lineupgenerator.data.AppUiState
import com.example.lineupgenerator.data.Player
import com.example.lineupgenerator.data.TeamDetails
import com.example.lineupgenerator.ui.LineupResponse
import com.example.lineupgenerator.ui.parseResponse
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
                LineupResponse(emptyList(), "")),
        )
    )
    private var lastPrompt = ""
    var isLoading by mutableStateOf(false)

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


    /*val jsonString = """
                {
                  "lineups": [
                    { "type": "MS1", "player": "Axelsen" },
                    { "type": "MS2", "player": "Antonsen" },
                    { "type": "MS3", "player": "Vitidsarn" },
                    { "type": "WS",  "player": "Marin" },
                    { "type": "MD",  "player": "Liang, Wang" },
                    { "type": "WD",  "player": "Chen, Jia" },
                    { "type": "XD",  "player": "Zheng, Huang" }
                  ],
                  "tips": "Focus on high clears to the backcourt to reset the rally. Keep the MD pair in a front-and-back formation during attacks to maximize smash angles and maintain pressure at the net."
                }
                """.trimIndent()*/
    var jsonString = ""
    fun generateLineup(prompt: String) {
        if (prompt == lastPrompt) {
            return
        }
        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-3-flash-preview")
        viewModelScope.launch {
            try {
                isLoading = true

                jsonString = model.generateContent(prompt).text ?: ""
                Log.i("AI_DEBUG", "Request sent successfully")

                val response = parseResponse(jsonString)
                uiState = uiState.copy(appData = AppData(response))

                lastPrompt = prompt
                // delay(2000)
            } catch (e: Exception) {
                Log.e("AI_DEBUG", "Gemini failed: ${e.message}", e)
            } finally {
                isLoading = false
            }
        }
    }

    fun updateResponse(newResponse: LineupResponse) {
        uiState = uiState.copy(appData = AppData(newResponse))
    }
}