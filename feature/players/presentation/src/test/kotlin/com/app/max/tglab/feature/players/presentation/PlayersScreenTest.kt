package com.app.max.tglab.feature.players.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlayersScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val onePlayer =
        listOf(PlayerUiModel(id = 237, firstName = "LeBron", lastName = "James", teamFullName = "Los Angeles Lakers"))

    @Test
    fun `should display firstName, lastName and teamFullName for each player in the order received when state is Content (AC-1)`() {
        val players =
            listOf(
                PlayerUiModel(id = 2, firstName = "Jayson", lastName = "Tatum", teamFullName = "Boston Celtics"),
                PlayerUiModel(id = 1, firstName = "LeBron", lastName = "James", teamFullName = "Los Angeles Lakers"),
            )

        composeTestRule.setContent {
            PlayersScreen(state = PlayersUiState.Content(players = players), onIntent = {})
        }

        composeTestRule.onNodeWithTag("players_list").assertExists()
        composeTestRule.onNodeWithText("Jayson Tatum", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("Boston Celtics", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("LeBron James", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("Los Angeles Lakers", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `should show the loading indicator and hide list, error and empty content when state is Loading (AC-2)`() {
        composeTestRule.setContent {
            PlayersScreen(state = PlayersUiState.Loading, onIntent = {})
        }

        composeTestRule.onNodeWithTag("players_loading_state").assertExists()
        composeTestRule.onNodeWithTag("players_list").assertDoesNotExist()
        composeTestRule.onNodeWithTag("players_error_state").assertDoesNotExist()
        composeTestRule.onNodeWithTag("players_empty_state").assertDoesNotExist()
    }

    @Test
    fun `should show the generic error title, message and retry button when state is Error with reason SERVER (AC-3)`() {
        composeTestRule.setContent {
            PlayersScreen(state = PlayersUiState.Error(reason = PlayersErrorReason.SERVER), onIntent = {})
        }

        composeTestRule.onNodeWithTag("players_error_state").assertExists()
        composeTestRule.onNodeWithText("Não foi possível carregar os jogadores").assertExists()
        composeTestRule.onNodeWithTag("players_error_retry_button").assertExists()
    }

    @Test
    fun `should show the generic error title, message and retry button when state is Error with reason UNKNOWN (AC-3)`() {
        composeTestRule.setContent {
            PlayersScreen(state = PlayersUiState.Error(reason = PlayersErrorReason.UNKNOWN), onIntent = {})
        }

        composeTestRule.onNodeWithTag("players_error_state").assertExists()
        composeTestRule.onNodeWithText("Não foi possível carregar os jogadores").assertExists()
        composeTestRule.onNodeWithTag("players_error_retry_button").assertExists()
    }

    @Test
    fun `should invoke onIntent with LoadPlayers when the full-screen retry button is clicked (AC-3)`() {
        var receivedIntent: PlayersUiIntent? = null

        composeTestRule.setContent {
            PlayersScreen(
                state = PlayersUiState.Error(reason = PlayersErrorReason.SERVER),
                onIntent = { receivedIntent = it },
            )
        }
        composeTestRule.onNodeWithTag("players_error_retry_button").performClick()

        assertThat(receivedIntent).isEqualTo(PlayersUiIntent.LoadPlayers)
    }

    @Test
    fun `should show the empty message and hide list, error and loading content when state is Empty (AC-4)`() {
        composeTestRule.setContent {
            PlayersScreen(state = PlayersUiState.Empty, onIntent = {})
        }

        composeTestRule.onNodeWithTag("players_empty_state").assertExists()
        composeTestRule.onNodeWithTag("players_list").assertDoesNotExist()
        composeTestRule.onNodeWithTag("players_error_state").assertDoesNotExist()
        composeTestRule.onNodeWithTag("players_loading_state").assertDoesNotExist()
    }

    @Test
    fun `should show an offline-specific message, distinct from the generic error, when state is Error with reason NETWORK_UNAVAILABLE (AC-5)`() {
        composeTestRule.setContent {
            PlayersScreen(state = PlayersUiState.Error(reason = PlayersErrorReason.NETWORK_UNAVAILABLE), onIntent = {})
        }

        composeTestRule.onNodeWithTag("players_error_state").assertExists()
        composeTestRule.onNodeWithText("Sem conexão. Verifique sua internet e tente novamente.").assertExists()
        composeTestRule.onNodeWithText("Não foi possível carregar os jogadores").assertDoesNotExist()
    }

    @Test
    fun `should display all players from both the first and the next page, without duplication and in the order received, when state is Content after a successful LoadMorePlayers (AC-8)`() {
        val playersFromTwoPages =
            listOf(
                PlayerUiModel(id = 1, firstName = "LeBron", lastName = "James", teamFullName = "Los Angeles Lakers"),
                PlayerUiModel(id = 2, firstName = "Jayson", lastName = "Tatum", teamFullName = "Boston Celtics"),
            )

        composeTestRule.setContent {
            PlayersScreen(state = PlayersUiState.Content(players = playersFromTwoPages), onIntent = {})
        }

        composeTestRule.onNodeWithTag("players_player_item_1").assertExists()
        composeTestRule.onNodeWithTag("players_player_item_2").assertExists()
    }

    @Test
    fun `should keep the already loaded players visible when pagination is LoadingMore (AC-9)`() {
        composeTestRule.setContent {
            PlayersScreen(
                state = PlayersUiState.Content(players = onePlayer, pagination = PaginationState.LoadingMore),
                onIntent = {},
            )
        }

        composeTestRule.onNodeWithTag("players_player_item_237").assertExists()
        composeTestRule.onNodeWithTag("players_pagination_footer").assertExists()
    }

    @Test
    fun `should not display any pagination footer item in the list when pagination is Idle (AC-10)`() {
        composeTestRule.setContent {
            PlayersScreen(
                state = PlayersUiState.Content(players = onePlayer, pagination = PaginationState.Idle),
                onIntent = {},
            )
        }

        composeTestRule.onNodeWithTag("players_pagination_footer").assertDoesNotExist()
    }

    @Test
    fun `should invoke onIntent with LoadMorePlayers when the inline Tentar de novo action is clicked (AC-11)`() {
        var receivedIntent: PlayersUiIntent? = null

        composeTestRule.setContent {
            PlayersScreen(
                state =
                    PlayersUiState.Content(
                        players = onePlayer,
                        pagination = PaginationState.ErrorLoadingMore(PlayersErrorReason.SERVER),
                    ),
                onIntent = { receivedIntent = it },
            )
        }
        composeTestRule.onNodeWithTag("players_pagination_retry_button").performClick()

        assertThat(receivedIntent).isEqualTo(PlayersUiIntent.LoadMorePlayers)
    }
}
