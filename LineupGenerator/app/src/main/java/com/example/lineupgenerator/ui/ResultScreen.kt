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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lineupgenerator.R
import com.example.lineupgenerator.ui.theme.LineupGeneratorTheme
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable
@Composable
fun ResultScreen(response: String) {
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
        .generativeModel("gemini-2.0-flash")
    val prompt = """
    Return a JSON object only. No prose, no markdown formatting.
    Fill out random names into each badminton game category
    only enter the first names and if two players have to be inserted,
    separate them with a comma and space
    
    MS1-3 is mens singles
    WS is women's singles
    MD is men's doubles
    XD is mixed doubles
    for doubles please insert two names and not one
    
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
      "tips": "Add any random badminton tip"
    }
    """.trimIndent()
    var jsonString = ""
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            // jsonString = model.generateContent(prompt).text ?: ""
            jsonString = """
            {
              "lineups": [
                { "type": "MS1", "player": "Reus" },
                { "type": "MS2", "player": "De Bruyne" },
                { "type": "MS3", "player": "Modric" },
                { "type": "WS",  "player": "Putellas" },
                { "type": "MD",  "player": "Haaland, Mbappé" },
                { "type": "WD",  "player": "Bonmatí, Bronze" },
                { "type": "XD",  "player": "Bellingham, Williamson" }
              ],
              "tips": "Focus on high clears to the backcourt to reset the rally. Ensure the MD pair maintains a front and back formation during attacks to maximize smash angles."
            }
            """.trimIndent()
            jsonResponse = parseResponse(jsonString)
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

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    LineupGeneratorTheme {
        ResultScreen("")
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