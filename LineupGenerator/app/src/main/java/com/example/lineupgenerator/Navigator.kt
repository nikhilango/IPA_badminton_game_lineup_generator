package com.example.lineupgenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.lineupgenerator.ui.PlayerInputScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.lineupgenerator.data.AppUiState
import com.example.lineupgenerator.data.Player
import com.example.lineupgenerator.data.TeamDetails
import com.example.lineupgenerator.ui.ContextInputScreen
import com.example.lineupgenerator.ui.theme.LineupGeneratorTheme

class Navigator : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LineupGeneratorTheme {
                val navController = rememberNavController()
                var uiState by remember { mutableStateOf(AppUiState(
                    players = (1..6).map { Player(it, "", 1, "m") } +
                            (7..10).map { Player(it, "", 1, "f") },
                    teamDetails = TeamDetails("", "", "")
                )) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "playerInput",
                        modifier = Modifier.padding(innerPadding)
                    ){
                        composable(route = "playerInput") {
                            PlayerInputScreen(
                                players = uiState.players,
                                onPlayerChange = { updatedPlayer ->
                                    val newPlayerList = uiState.players.map {
                                        if (it.id == updatedPlayer.id) updatedPlayer else it
                                    }
                                    uiState = uiState.copy(players = newPlayerList)
                                },
                                onNavigateToContextInput = {
                                    navController.navigate("contextInput")
                                }
                            )
                        }
                        composable(route = "contextInput") {
                            ContextInputScreen(
                                onBack = {
                                    navController.navigate("playerInput")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
