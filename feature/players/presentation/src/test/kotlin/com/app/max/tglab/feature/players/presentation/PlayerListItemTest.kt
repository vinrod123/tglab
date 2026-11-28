package com.app.max.tglab.feature.players.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlayerListItemTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `should display the Sem time associado fallback text as supportingContent when teamFullName is null (AC-6)`() {
        val playerWithoutTeam =
            PlayerUiModel(id = 999, firstName = "Jogador", lastName = "Sem Time", teamFullName = null)

        composeTestRule.setContent {
            PlayerListItem(player = playerWithoutTeam)
        }

        composeTestRule.onNodeWithText("Sem time associado", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `should expose a single combined semantics node ending with sem time associado when teamFullName is null (AC-6)`() {
        val playerWithoutTeam =
            PlayerUiModel(id = 999, firstName = "Jogador", lastName = "Sem Time", teamFullName = null)

        composeTestRule.setContent {
            PlayerListItem(player = playerWithoutTeam)
        }

        composeTestRule
            .onNodeWithContentDescription("Jogador Sem Time, sem time associado")
            .assertExists()
    }

    @Test
    fun `should expose a single combined semantics node with the team name when teamFullName is present (AC-6)`() {
        val playerWithTeam =
            PlayerUiModel(id = 237, firstName = "LeBron", lastName = "James", teamFullName = "Los Angeles Lakers")

        composeTestRule.setContent {
            PlayerListItem(player = playerWithTeam)
        }

        composeTestRule
            .onNodeWithContentDescription("LeBron James, time Los Angeles Lakers")
            .assertExists()
    }
}
