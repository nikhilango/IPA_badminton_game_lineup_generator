package com.example.lineupgenerator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.lineupgenerator.ui.ResultScreen
import org.junit.Rule
import org.junit.Test

import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class ResultScreenIntegrationTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun test_response_displays_correctly_from_fake_service() {
        val fakeService = FakeLineupService()
        val viewModel = AppViewModel(fakeService)

        composeTestRule.setContent {
            ResultScreen(
                uiState = viewModel.uiState,
                appViewModel = viewModel
            )
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Axelsen")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Axelsen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Focus on high clears to the backcourt to reset the rally.")
            .assertIsDisplayed()
    }

    @Test
    fun test_skeletons_display_while_loading() {
        val viewModel = AppViewModel(FakeLineupService())

        composeTestRule.setContent {
            ResultScreen(uiState = viewModel.uiState, appViewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Axelsen").assertDoesNotExist()

        composeTestRule.onNodeWithTag("players_skeleton").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tips_skeleton").assertIsDisplayed()

    }
}