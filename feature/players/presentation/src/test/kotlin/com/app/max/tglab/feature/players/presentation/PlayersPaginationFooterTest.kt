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
class PlayersPaginationFooterTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `should display a loading indicator with a static Carregando mais jogadores description when pagination is LoadingMore (AC-9)`() {
        composeTestRule.setContent {
            PlayersPaginationFooter(pagination = PaginationState.LoadingMore, onRetry = {})
        }

        composeTestRule.onNodeWithTag("players_pagination_loading_indicator").assertExists()
        composeTestRule.onNodeWithText("Carregando mais jogadores").assertExists()
    }

    @Test
    fun `should display an inline error message and a Tentar de novo action when pagination is ErrorLoadingMore (AC-11)`() {
        composeTestRule.setContent {
            PlayersPaginationFooter(
                pagination = PaginationState.ErrorLoadingMore(PlayersErrorReason.SERVER),
                onRetry = {},
            )
        }

        composeTestRule.onNodeWithTag("players_pagination_error_row").assertExists()
        composeTestRule.onNodeWithTag("players_pagination_retry_button").assertExists()
    }

    @Test
    fun `should invoke onRetry when the Tentar de novo action is clicked (AC-11)`() {
        var retryCallCount = 0

        composeTestRule.setContent {
            PlayersPaginationFooter(
                pagination = PaginationState.ErrorLoadingMore(PlayersErrorReason.SERVER),
                onRetry = { retryCallCount++ },
            )
        }
        composeTestRule.onNodeWithTag("players_pagination_retry_button").performClick()

        assertThat(retryCallCount).isEqualTo(1)
    }
}
