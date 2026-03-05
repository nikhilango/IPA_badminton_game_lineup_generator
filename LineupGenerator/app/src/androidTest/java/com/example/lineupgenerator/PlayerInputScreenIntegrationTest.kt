package com.example.lineupgenerator

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onChild
import androidx.compose.ui.test.onChildAt
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.lineupgenerator.data.Player
import com.example.lineupgenerator.ui.PlayerInputScreen
import com.example.lineupgenerator.ui.theme.LineupGeneratorTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerInputScreenIntegrationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<Navigator>()

    @Test
    fun test_complete_valid_entry_sequence() {

        val menNames = listOf("Nikhil", "Andreas", "Thomas")
        menNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 1}")
                .performTextInput(name)
        }

        val womenNames = listOf("Sabine", "Maria")
        womenNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 7}")
                .performTextInput(name)
        }

        composeTestRule.onNodeWithText("Name must be at least 2 characters").assertDoesNotExist()

        composeTestRule.onNodeWithTag("level_dropdown_1").performScrollTo().performClick()

        composeTestRule.onNodeWithText("5").performClick()

        composeTestRule
            .onNodeWithTag("level_dropdown_1", useUnmergedTree = true)
            .onChildAt(0)
            .assertTextContains("5")

        Espresso.closeSoftKeyboard()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Next").performClick()

        composeTestRule.onNodeWithText("Enter further details").assertIsDisplayed()
    }

    @Test
    fun test_incomplete_valid_entry_sequence() {

        val menNames = listOf("Nikhil", "Andreas")
        menNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 1}")
                .performTextInput(name)
        }

        val womenNames = listOf("Sabine", "Maria")
        womenNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 7}")
                .performTextInput(name)
        }

        composeTestRule.onNodeWithText("Name must be at least 2 characters").assertDoesNotExist()

        Espresso.closeSoftKeyboard()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Next").performClick()

        composeTestRule.onNodeWithText("Not enough players").assertIsDisplayed()
    }

    @Test
    fun test_complete_invalid_entry_sequence() {

        val menNames = listOf("Nikhil", "A", "Thomas")
        menNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 1}")
                .performTextInput(name)
        }

        val womenNames = listOf("Sabine", "Maria")
        womenNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 7}")
                .performTextInput(name)
        }

        Espresso.closeSoftKeyboard()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Next").performClick()

        composeTestRule.onNodeWithText("Name must be at least 2 characters").assertIsDisplayed()
    }

    @Test
    fun test_incomplete_invalid_entry_sequence() {

        val menNames = listOf("Nikhil", "A")
        menNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 1}")
                .performTextInput(name)
        }

        val womenNames = listOf("Sabine", "Maria")
        womenNames.forEachIndexed { index, name ->
            composeTestRule
                .onNodeWithTag("player_name_field_${index + 7}")
                .performTextInput(name)
        }

        Espresso.closeSoftKeyboard()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Next").performClick()

        composeTestRule.onNodeWithText("Name must be at least 2 characters").assertIsDisplayed()
    }

    @Test
    fun test_single_char_fails_but_empty_field_is_ignored() {
        composeTestRule.onNodeWithTag("player_name_field_1").performTextInput("A")
        composeTestRule.onNodeWithText("Name must be at least 2 characters").assertIsDisplayed()

        composeTestRule.onNodeWithTag("player_name_field_1").performTextReplacement("")

        composeTestRule.onNodeWithText("Name must be at least 2 characters").assertDoesNotExist()
    }

    @Test
    fun test_boundary_length_validation() {
        composeTestRule.onNodeWithTag("player_name_field_1").performTextInput("Jo")

        composeTestRule.onNodeWithText("Name must be at least 2 characters").assertDoesNotExist()

        composeTestRule.onNodeWithTag("player_name_field_1")
            .performTextReplacement("Maximilian")

        composeTestRule.onNodeWithText("Name must shorter than 10 characters").assertDoesNotExist()
    }

    @Test
    fun test_out_of_bounds_length_validation() {
        composeTestRule.onNodeWithTag("player_name_field_1")
            .performTextInput("ThisIsAVeryLongName")

        composeTestRule.onNodeWithText("Name must shorter than 10 characters").assertIsDisplayed()
    }
}