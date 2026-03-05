package com.example.lineupgenerator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.lineupgenerator.data.TeamDetails
import com.example.lineupgenerator.ui.ContextInputScreen
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContextInputScreenIntegrationTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        composeTestRule.setContent {
            var testDetails by remember {
                mutableStateOf(TeamDetails(
                    "",
                    "",
                    "Mixed Doubles"))
            }

            ContextInputScreen(
                teamDetails = testDetails,
                onTeamDetailsChange = { updated ->
                    testDetails = updated
                }
            )
        }
    }

    @Test
    fun test_own_context_validation_error_visibility() {
        composeTestRule.onNodeWithTag("own_context_field").performTextInput("A")

        composeTestRule.onNodeWithText("Add a bit more context").assertIsDisplayed()

        composeTestRule.onNodeWithTag("own_context_field")
            .performTextReplacement("This is a valid context with 15 characters.")

        composeTestRule.onNodeWithText("Add a bit more context").assertDoesNotExist()

        val wayTooLong = "a".repeat(551)
        composeTestRule.onNodeWithTag("own_context_field")
            .performTextReplacement(wayTooLong)

        composeTestRule.onNodeWithText("Write a shorter context").assertIsDisplayed()
    }

    @Test
    fun test_opponent_context_validation_error_visibility() {
        composeTestRule.onNodeWithTag("opponents_context_field")
            .performTextInput("A")

        composeTestRule.onNodeWithText("Add a bit more context").assertIsDisplayed()

        composeTestRule.onNodeWithTag("opponents_context_field")
            .performTextReplacement("This is a valid context with 15 characters.")

        composeTestRule.onNodeWithText("Add a bit more context").assertDoesNotExist()

        val wayTooLong = "a".repeat(551)
        composeTestRule.onNodeWithTag("opponents_context_field")
            .performTextReplacement(wayTooLong)

        composeTestRule.onNodeWithText("Write a shorter context").assertIsDisplayed()
    }

    @Test
    fun test_dropdown_selection_updates_ui_text() {
        composeTestRule.onNodeWithTag("game_focus_dropdown").performClick()

        composeTestRule.onNodeWithText("Men's Singles").performClick()

        composeTestRule
            .onNodeWithText("Men's Singles")
            .assertIsDisplayed()
    }
}