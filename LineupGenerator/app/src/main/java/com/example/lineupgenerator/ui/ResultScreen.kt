package com.example.lineupgenerator.ui

import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lineupgenerator.R
import com.example.lineupgenerator.data.AppUiState
import com.example.lineupgenerator.ui.theme.LineupGeneratorTheme
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable
@Composable
fun ResultScreen(uiState: AppUiState) {
    var isLoading by remember { mutableStateOf(true) }
    var jsonResponse by remember {
        mutableStateOf(
            LineupResponse(
                lineups = emptyList(),
                tips = ""
            )
        )
    }
    val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3-flash-preview")
    val prompt = """
    You are a badminton coach, who has the function to generate the best lineup.
    Two teams will be playing against each other and the player names and their names from the own team will be provided.
    Additionally context for the own team and for the opponents team will be provided. 
    For each player there will be an ID which you can ignore, but the name, level (1-10) and gender have to be considered.
    A game focus will also be provided, this will be a selection from the following games types:
    Men's singles,
    Women's singles,
    Men's doubles,
    Women's doubles,
    Mixed doubles
    
    MS1-3 is mens singles (1 strongest, 3 least strong)
    WS is women's singles
    MD is men's doubles
    WD is women's doubles
    XD is mixed doubles
    for doubles obviously insert two names and not one
    
    Context from the current team:
    Players:
    ${uiState.players}
    
    Context of own team:
    ${uiState.teamDetails.ownTeamContext}
    
    Context of opponents team:
    ${uiState.teamDetails.opponentsTeamContext}

    Game focus:
    ${uiState.teamDetails.gameFocus}
    
    Some rules for creating the lineup:
    A player can play a maximum of 2 games.
    The men's singles games have to be assigned based on strength, so MS1 has to be the strongest
    out of the three men's singles games and MS3 has to be the least strong out of the men's singles players.
    
    Return a JSON object only. No prose, no markdown formatting.
    Structure:
    {
      "lineups": [
        { "type": "MS1", "player": "Insert player name here" },
        { "type": "MS2", "player": "Insert player name here" },
        { "type": "MS3", "player": "Insert player name here" },
        { "type": "WS",  "player": "Insert player name here" },
        { "type": "MD",  "player": "Insert player names here" },
        { "type": "WD",  "player": "Insert player names here" },
        { "type": "XD",  "player": "Insert player names here" }
      ],
      "tips": "Add some tips for the games based on the given data"
    }
    """.trimIndent()
    var jsonString = ""
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            // jsonString = model.generateContent(prompt).text ?: ""
            Log.i("AI_DEBUG", "Request sent successfully")
            jsonString = """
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
            """.trimIndent()
            jsonResponse = parseResponse(jsonString)
            delay(2000)
        } catch (e: Exception) {
            Log.e("AI_DEBUG", "Gemini failed: ${e.message}", e)
        } finally {
            isLoading = false
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(all = 15.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "Lineup Generator",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text("Suggestion", style = MaterialTheme.typography.headlineSmall)

        Row {
            Text("Game", style = MaterialTheme.typography.titleLarge)
            Text("Player/s",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 60.dp)
            )
        }
        HorizontalDivider(modifier = Modifier.height(1.dp))
        Row {
            Column (verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Text("MS1", style = MaterialTheme.typography.titleLarge)
                Text("MS2", style = MaterialTheme.typography.titleLarge)
                Text("MS3", style = MaterialTheme.typography.titleLarge)
                Text("WS", style = MaterialTheme.typography.titleLarge)
                Text("MD", style = MaterialTheme.typography.titleLarge)
                Text("WD", style = MaterialTheme.typography.titleLarge)
                Text("XD", style = MaterialTheme.typography.titleLarge)

            }
            if (isLoading) {
                PlayersSkeletonComponent()
            } else {
                Column(
                    modifier = Modifier.padding(start = 70.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ){
                    for(assignment in jsonResponse.lineups) {
                        Text(assignment.player, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        Row(modifier = Modifier.padding(top = 10.dp)) {
            Text("Tips from Gemini", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.width(15.dp))
            Image(
                painter = painterResource(R.drawable.gemini_logo),
                contentDescription = "Gemini logo",
                modifier = Modifier
                    .width(25.dp)
                    .padding(top = 5.dp)
            )
        }
        if (isLoading) {
            TipsSkeletonComponent()
        } else {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(5.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = jsonResponse.tips,
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun PlayersSkeletonComponent() {
    val typography = MaterialTheme.typography.titleLarge
    val density = LocalDensity.current

    val titleHeight = with(density) {
        typography.lineHeight.toDp()
    }
    Column(
        modifier = Modifier.padding(start = 70.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ){
        (1..7).forEach {
            Surface(
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(titleHeight)
            ) {
                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(shimmerEffect()))
            }
        }
    }
}

@Composable
fun TipsSkeletonComponent() {
    Surface(
        color = Color.Transparent,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(shimmerEffect())
    ) {}
}

@Composable
fun shimmerEffect(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val shimmerColors = listOf(
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )
    return brush
}

fun parseResponse(jsonString: String): LineupResponse {
    val cleanedJson = jsonString.removeSurrounding("```json", "```").trim()
    return Json.decodeFromString<LineupResponse>(cleanedJson)
}

@Serializable
data class LineupResponse(
    val lineups: List<GameAssignment>,
    val tips: String
)

@Serializable
data class GameAssignment(
    val type: String,
    val player: String
)