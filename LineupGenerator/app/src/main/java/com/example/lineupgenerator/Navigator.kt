package com.example.lineupgenerator

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lineupgenerator.ui.PlayerInputScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lineupgenerator.data.hasDuplicateNames
import com.example.lineupgenerator.data.lineupDetailsCorrect
import com.example.lineupgenerator.data.playerNamesCorrect
import com.example.lineupgenerator.data.isContextValid
import com.example.lineupgenerator.service.GeminiLineupService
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
                val viewModel: AppViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return AppViewModel(GeminiLineupService()) as T
                        }
                    }
                )
                var showNoNetworkDialog by remember { mutableStateOf(false) }
                var showIncorrectLineupDialog by remember { mutableStateOf(false) }
                var showDuplicateNamesDialog by remember { mutableStateOf(false) }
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
                                        if (playerNamesCorrect(viewModel.uiState.players)){
                                            if (lineupDetailsCorrect(viewModel.uiState.players)) {
                                                if (!hasDuplicateNames(viewModel.uiState.players)) {
                                                    navController.navigate("contextInput")
                                                    Log.i("VALIDATION",
                                                        "No duplicate name")
                                                } else{
                                                    showDuplicateNamesDialog = true
                                                    Log.e("VALIDATION",
                                                        "Duplicate names")

                                                }
                                            } else {
                                                showIncorrectLineupDialog = true
                                                Log.e("VALIDATION", "Lineup invalid")
                                            }
                                        } else {
                                            Log.e("VALIDATION", "Player names " +
                                                    "invalid")
                                        }
                                        Log.i("BUTTONS", "Next button pressed")
                                        Log.i("USER_ENTRY", "Entered players and " +
                                                "levels: ${viewModel.uiState.players}")
                                    }
                                ) {
                                    Text("Next")
                                }
                            } else if (currentRoute == "contextInput") {
                                Button(onClick = {
                                    if (isContextValid(viewModel.uiState.teamDetails)) {
                                        if (isNetworkAvailable(context)) {
                                            navController.navigate("result")
                                            Log.i("VALIDATION", "Network connection " +
                                                    "available")
                                        } else {
                                            showNoNetworkDialog = true
                                            Log.e("VALIDATION", "No network connection")
                                        }
                                        Log.i("VALIDATION", "Context valid")
                                    } else {
                                        Log.e("VALIDATION", "Context invalid")
                                    }
                                    Log.i("BUTTONS", "Generate button pressed")
                                    Log.i("USER_ENTRY", "Entered context" +
                                            " and game focus: ${viewModel.uiState.teamDetails}")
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
                        modifier = Modifier.padding(
                            bottom = innerPadding.calculateBottomPadding(), // Protect the bottom bar
                            top = 0.dp // GO ALL THE WAY TO THE TOP 🚀
                        )
                    ){
                        composable(route = "playerInput") {
                            PlayerInputScreen(
                                players = viewModel.uiState.players,
                                onPlayerChange = { updatedPlayer ->
                                    viewModel.updatePlayer(updatedPlayer)
                                }
                            )
                        }
                        composable(route = "contextInput") {
                            ContextInputScreen(
                                teamDetails = viewModel.uiState.teamDetails,
                                onTeamDetailsChange = { updatedTeamDetails ->
                                    viewModel.updateTeamDetails(updatedTeamDetails)
                                }
                            )
                        }
                        composable(route = "result") {
                            ResultScreen(
                                uiState = viewModel.uiState,
                                appViewModel = viewModel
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
                    if(showDuplicateNamesDialog) {
                        DuplicateNamesDialog(
                            onDismiss = {
                                showDuplicateNamesDialog = false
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
                Log.i("BUTTONS", "Retry button pressed")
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
                Log.i("BUTTONS", "IncorrectLineupDialog - Got it button pressed")
            }
        }
    )
}

@Composable
fun DuplicateNamesDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Duplicate players") },
        text = { Text("Enter unique names for each of the players") },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got it")
                Log.i("BUTTONS", "DuplicateNamesDialog - Got it button pressed")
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
