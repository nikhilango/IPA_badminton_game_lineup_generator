package com.example.lineupgenerator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.lineupgenerator.data.TeamDetails


@Composable
fun ContextInputScreen(
    teamDetails: TeamDetails,
    onTeamDetailsChange: (TeamDetails) -> Unit
){
    val maxContextLength = 550
    val minContextLength = 15
    val isOwnTeamContextNotBlank = teamDetails.ownTeamContext.isNotBlank()
    val isOpponentsTeamContextNotBlank = teamDetails.opponentsTeamContext.isNotBlank()


    val isOwnContextTooLong = isOwnTeamContextNotBlank && teamDetails.ownTeamContext.length > maxContextLength
    val isOpponentsContextTooLong = isOpponentsTeamContextNotBlank && teamDetails.opponentsTeamContext.length > maxContextLength
    val isOwnContextTooShort = isOwnTeamContextNotBlank && teamDetails.ownTeamContext.length < minContextLength
    val isOpponentsContextTooShort = isOpponentsTeamContextNotBlank && teamDetails.opponentsTeamContext.length < minContextLength

    Column(modifier = Modifier.
        fillMaxSize().
        padding(all = 15.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text("Lineup Generator",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text("Enter further details", style = MaterialTheme.typography.headlineSmall)

        Text("Your team", style = MaterialTheme.typography.titleLarge)
        TextField(
            value = teamDetails.ownTeamContext,
            onValueChange = { newOwnTeamContext ->
                onTeamDetailsChange(teamDetails.copy(ownTeamContext = newOwnTeamContext))
            },
            isError = isOwnContextTooLong || isOwnContextTooShort,
            supportingText = {
                if (isOwnContextTooLong) {
                    Text(
                        text = "Write a shorter context",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (isOwnContextTooShort) {
                    Text(
                        text = "Add a bit more context",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            placeholder = { Text("Max prefers to play mixed...")},
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.height(190.dp).fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,

                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )

        Text("Opponent's team", style = MaterialTheme.typography.titleLarge)
        TextField(
            value = teamDetails.opponentsTeamContext,
            onValueChange = { newOpponentsTeamContext ->
                onTeamDetailsChange(teamDetails.copy(opponentsTeamContext = newOpponentsTeamContext))
            },
            isError = isOpponentsContextTooLong || isOpponentsContextTooShort,
            supportingText = {
                if (isOpponentsContextTooLong) {
                    Text(
                        text = "Write a shorter context",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (isOpponentsContextTooShort) {
                    Text(
                        text = "Add a bit more context",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            placeholder = { Text("Their men's doubles pair is very strong...")},
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.height(190.dp).fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,

                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )

        Text("Game focus", style = MaterialTheme.typography.titleLarge)
        DropdownSelection(teamDetails, onTeamDetailsChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelection(teamDetails: TeamDetails, onTeamDetailsChange: (TeamDetails) -> Unit) {
    val options = listOf("Men's Singles", "Men's Doubles", "Women's Singles", "Women's Doubles", "Mixed Doubles")
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.width(210.dp)
    ) {
        OutlinedTextField(
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            value = teamDetails.gameFocus,
            onValueChange = {},
            label = { Text("Focus") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = {
                        onTeamDetailsChange(teamDetails.copy(gameFocus = selectionOption))
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}
