package com.example.lineupgenerator

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lineupgenerator.ui.PlayerInputScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lineupgenerator.data.AppData
import com.example.lineupgenerator.data.AppUiState
import com.example.lineupgenerator.data.Player
import com.example.lineupgenerator.data.TeamDetails
import com.example.lineupgenerator.ui.ContextInputScreen
import com.example.lineupgenerator.ui.ResultScreen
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
                    teamDetails = TeamDetails("", "", ""),
                    appData = AppData("")
                )) }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 30.dp, vertical = 5.dp)
                                // space from system bar
                                .windowInsetsPadding(WindowInsets.navigationBars),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // left buttons
                            if (currentRoute == "contextInput" || currentRoute == "result") {
                                Button(onClick = {
                                        navController.popBackStack()
                                        Log.i("BUTTONS", "Back button pressed")
                                    }) {
                                    Text("Back")
                                }
                            } else {
                                Spacer(modifier = Modifier.size(1.dp))
                            }

                            // right buttons
                            if (currentRoute == "playerInput") {
                                Button(onClick = {
                                    navController.navigate("contextInput")
                                    Log.i("BUTTONS", "Next button pressed")
                                }) {
                                    Text("Next")
                                }
                            } else if (currentRoute == "contextInput") {
                                Button(onClick = {
                                    navController.navigate("result")
                                    Log.i("BUTTONS", "Generate button pressed")
                                }) {
                                    Text("Generate")
                                }
                            }
                        }
                    }
                ) { innerPadding ->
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
                                    Log.i("INPUTS", "Player changed")
                                }
                            )
                        }
                        composable(route = "contextInput") {
                            ContextInputScreen(
                                teamDetails = uiState.teamDetails,
                                onTeamDetailsChange = { updatedTeamDetails ->
                                    uiState = uiState.copy(teamDetails = updatedTeamDetails)
                                    Log.i("INPUTS", "Team details changed")
                                }
                            )
                        }
                        composable(route = "result") {
                            ResultScreen(
                                uiState = uiState
                            )
                        }
                    }
                }
            }
        }
    }
}
