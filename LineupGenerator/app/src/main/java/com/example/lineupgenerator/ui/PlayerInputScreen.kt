package com.example.lineupgenerator.ui

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.lineupgenerator.data.Player
import com.example.lineupgenerator.data.isNameTooLong
import com.example.lineupgenerator.data.isNameTooShort
import com.example.lineupgenerator.data.nameHasNumber

@Composable
fun PlayerInputScreen(players: List<Player>, onPlayerChange: (Player) -> Unit) {
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.
    fillMaxSize()
    .padding(all = 15.dp)
    .verticalScroll(scrollState)
    .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text("Lineup Generator",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text("Enter Players", style = MaterialTheme.typography.headlineSmall)

        Text("Men", style = MaterialTheme.typography.titleLarge)

        Row(modifier = Modifier.padding(horizontal = 30.dp)) {
            Text("Name", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.weight(1f))
            Text("Level", style = MaterialTheme.typography.titleLarge)
        }
        HorizontalDivider(modifier = Modifier.height(1.dp))

        NameLevelPair(1, "m", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(2, "m", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(3, "m", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(4, "m", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(5, "m", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(6, "m", players, onPlayerChange)

        Text("Women", style = MaterialTheme.typography.titleLarge)

        Row(modifier = Modifier.padding(horizontal = 30.dp)) {
            Text("Name", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.weight(1f))
            Text("Level", style = MaterialTheme.typography.titleLarge)
        }
        HorizontalDivider(modifier = Modifier.height(1.dp))

        NameLevelPair(7, "f", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(8, "f", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(9, "f", players, onPlayerChange)
        HorizontalDivider(modifier = Modifier.height(1.dp))
        NameLevelPair(10, "f", players, onPlayerChange)
    }
}

@Composable
fun NameLevelPair(id: Int, gender: String, players: List<Player>, onPlayerChange: (Player) -> Unit){
    val currentPlayer = players.find { it.id == id } ?: Player(id, "", 1, gender)

    Row(modifier = Modifier.padding(horizontal = 30.dp)) {
        TextField(
            value = currentPlayer.name,
            onValueChange = { newName ->
                onPlayerChange(currentPlayer.copy(name = newName))
            },
            singleLine = true,
            maxLines = 1,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            isError = isNameTooShort(currentPlayer) || isNameTooLong(currentPlayer) ||
                    nameHasNumber(currentPlayer),
            supportingText = {
                if (isNameTooShort(currentPlayer)) {
                    Text(
                        text = "Name must be at least 2 characters long",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (isNameTooLong(currentPlayer)) {
                    Text(
                        text = "Name must shorter than 10 characters",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (nameHasNumber(currentPlayer)) {
                    Text(
                        text = "Name can't have a number",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            placeholder = { Text("Enter Name")},
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.width(190.dp)
                .testTag("player_name_field_${id}"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,

                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        LevelDropdown(
            currentLevel = currentPlayer.level,
            onLevelSelected = { newLevel ->
                onPlayerChange(currentPlayer.copy(level = newLevel))
            },
            id = id)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelDropdown(currentLevel: Int, onLevelSelected: (Int) -> Unit, id: Int) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        Row(
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .border(1.dp, MaterialTheme.colorScheme.outline,
                    MaterialTheme.shapes.small
                )
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .clickable { expanded = true }
                .testTag("level_dropdown_${id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = currentLevel.toString(), style = MaterialTheme.typography.bodyLarge)
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            (1..10).forEach { number ->
                DropdownMenuItem(
                    text = { Text(text = number.toString()) },
                    onClick = {
                        onLevelSelected(number)
                        expanded = false
                        Log.i("USER_ENTRY", "Selected level: $number")
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
