package com.example.lineupgenerator.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lineupgenerator.ui.theme.LineupGeneratorTheme

@Composable
fun ContextInputScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(all = 16.dp).statusBarsPadding()) {
        Text("Lineup Generator",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(15.dp))
        Text("Enter Players", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(15.dp))

        Text("Men", style = MaterialTheme.typography.titleLarge)

        Row(modifier = Modifier.padding(horizontal = 30.dp, vertical = 15.dp)) {
            Text("Name", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.weight(1f))
            Text("Level", style = MaterialTheme.typography.titleLarge)
        }
        HorizontalDivider(modifier = Modifier.height(1.dp))

        Spacer(modifier = Modifier.height(15.dp))

        Text("Women", style = MaterialTheme.typography.titleLarge)

        Row(modifier = Modifier.padding(horizontal = 30.dp, vertical = 15.dp)) {
            Text("Name", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.weight(1f))
            Text("Level", style = MaterialTheme.typography.titleLarge)
        }
        HorizontalDivider(modifier = Modifier.height(1.dp))

        Button(onClick = {},
            modifier = Modifier.align(Alignment.End).
            padding(horizontal = 15.dp, vertical = 30.dp)
        ) {
            Text("Next")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ContextInputScreenPreview() {
    LineupGeneratorTheme{
        ContextInputScreen()
    }
}
