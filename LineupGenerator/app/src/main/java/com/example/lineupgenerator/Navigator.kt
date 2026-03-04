package com.example.lineupgenerator

import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
import com.example.lineupgenerator.data.isContextValid
import com.example.lineupgenerator.ui.ContextInputScreen
import com.example.lineupgenerator.ui.ResultScreen
import com.example.lineupgenerator.ui.theme.LineupGeneratorTheme
import kotlin.compareTo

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
                    teamDetails = TeamDetails("",
                        "",
                        "Men's Singles"),
                    appData = AppData("")
                )) }
                var showNoNetworkDialog by remember { mutableStateOf(false) }
                var showIncorrectLineupDialog by remember { mutableStateOf(false) }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val context = LocalContext.current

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
                                Button(
                                    onClick = {
                                        if (firstScreenNamesCorrect(uiState.players)){
                                            if (firstScreenDetailsCorrect(uiState.players)) {
                                                navController.navigate("contextInput")
                                            } else {
                                                showIncorrectLineupDialog = true
                                            }
                                        }
                                        Log.i("BUTTONS", "Next button pressed")
                                    }
                                ) {
                                    Text("Next")
                                }
                            } else if (currentRoute == "contextInput") {
                                Button(onClick = {
                                    if (isContextValid(uiState.teamDetails)) {
                                        if (isNetworkAvailable(context)) {
                                            navController.navigate("result")
                                        } else {
                                            showNoNetworkDialog = true
                                        }
                                    }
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
                    if(showNoNetworkDialog) {
                        NoInternetDialog(
                            onRetry = {
                                if (isNetworkAvailable(context)) {
                                    showNoNetworkDialog = false
                                    navController.navigate("result")
                                }
                            },
                            onDismiss = {
                                showNoNetworkDialog = false
                            }
                        )
                    }
                    if(showIncorrectLineupDialog) {
                        IncorrectLineupDialog(
                            onDismiss = {
                                showIncorrectLineupDialog = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoInternetDialog(onRetry: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("No Internet") },
        text = { Text("Connect to WiFi or turn on Mobile Data.") },
        confirmButton = {
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    )
}

@Composable
fun IncorrectLineupDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Not enough players") },
        text = { Text("Enter at least 3 men and 2 women players to continue") },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got it")
            }
        }
    )
}

fun isNetworkAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

fun firstScreenDetailsCorrect(players: List<Player>): Boolean {
    Log.i("INFO", players.toString())
    val maleCount = players.count { it.gender == "m" && it.name.isNotBlank() }
    val femaleCount = players.count { it.gender == "f" && it.name.isNotBlank() }

    return maleCount >= 3 && femaleCount >= 2
}

fun firstScreenNamesCorrect(players: List<Player>): Boolean {
    val invalidNames = players.count { it.name.isNotBlank() && (it.name.length !in 2..10) }
    return invalidNames == 0
}