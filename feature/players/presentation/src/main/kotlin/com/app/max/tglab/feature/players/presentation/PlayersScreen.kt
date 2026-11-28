package com.app.max.tglab.feature.players.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.app.max.tglab.core.designsystem.theme.TgLabTheme
import com.app.max.tglab.core.ui.EmptyState
import com.app.max.tglab.core.ui.ErrorState
import com.app.max.tglab.core.ui.LoadingState

private const val PLAYERS_ERROR_RETRY_BUTTON_TEST_TAG = "players_error_retry_button"
private const val PAGINATION_FOOTER_ITEM_KEY = "pagination_footer"

@Composable
fun PlayersScreen(
    state: PlayersUiState,
    onIntent: (PlayersUiIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    Scaffold(
        modifier = modifier.testTag("players_screen"),
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.players_title)) }) },
    ) { contentPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
            when (state) {
                is PlayersUiState.Loading ->
                    LoadingState(
                        message = stringResource(R.string.players_loading_message),
                        modifier = Modifier.testTag("players_loading_state"),
                    )
                is PlayersUiState.Content ->
                    PlayersContentList(
                        content = state,
                        onIntent = onIntent,
                        listState = listState,
                    )
                is PlayersUiState.Empty ->
                    EmptyState(
                        message = stringResource(R.string.players_empty_message),
                        modifier = Modifier.testTag("players_empty_state"),
                    )
                is PlayersUiState.Error -> PlayersErrorContent(reason = state.reason, onIntent = onIntent)
            }
        }
    }
}

@Composable
private fun PlayersContentList(
    content: PlayersUiState.Content,
    onIntent: (PlayersUiIntent) -> Unit,
    listState: LazyListState,
) {
    LazyColumn(modifier = Modifier.testTag("players_list"), state = listState) {
        items(items = content.players, key = { it.id }) { player ->
            PlayerListItem(player = player, modifier = Modifier.testTag("players_player_item_${player.id}"))
        }
        if (content.pagination != PaginationState.Idle) {
            item(key = PAGINATION_FOOTER_ITEM_KEY) {
                PlayersPaginationFooter(
                    pagination = content.pagination,
                    onRetry = { onIntent(PlayersUiIntent.LoadMorePlayers) },
                    modifier = Modifier.testTag("players_pagination_footer"),
                )
            }
        }
    }
}

@Composable
private fun PlayersErrorContent(
    reason: PlayersErrorReason,
    onIntent: (PlayersUiIntent) -> Unit,
) {
    val title =
        when (reason) {
            PlayersErrorReason.NETWORK_UNAVAILABLE -> stringResource(R.string.players_error_offline_title)
            PlayersErrorReason.SERVER, PlayersErrorReason.UNKNOWN ->
                stringResource(
                    R.string.players_error_generic_title,
                )
        }
    val message =
        when (reason) {
            PlayersErrorReason.NETWORK_UNAVAILABLE -> ""
            PlayersErrorReason.SERVER, PlayersErrorReason.UNKNOWN ->
                stringResource(
                    R.string.players_error_generic_message,
                )
        }

    ErrorState(
        title = title,
        message = message,
        onRetry = { onIntent(PlayersUiIntent.LoadPlayers) },
        modifier = Modifier.testTag("players_error_state"),
        retryButtonTestTag = PLAYERS_ERROR_RETRY_BUTTON_TEST_TAG,
    )
}

@Preview
@Composable
private fun PlayersScreenContentPreview() {
    TgLabTheme {
        PlayersScreen(
            state =
                PlayersUiState.Content(
                    players =
                        listOf(
                            PlayerUiModel(
                                id = 1,
                                firstName = "LeBron",
                                lastName = "James",
                                teamFullName = "Los Angeles Lakers",
                            ),
                            PlayerUiModel(
                                id = 2,
                                firstName = "Jayson",
                                lastName = "Tatum",
                                teamFullName = "Boston Celtics",
                            ),
                        ),
                ),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun PlayersScreenLoadingPreview() {
    TgLabTheme {
        PlayersScreen(state = PlayersUiState.Loading, onIntent = {})
    }
}

@Preview
@Composable
private fun PlayersScreenEmptyPreview() {
    TgLabTheme {
        PlayersScreen(state = PlayersUiState.Empty, onIntent = {})
    }
}

@Preview
@Composable
private fun PlayersScreenErrorPreview() {
    TgLabTheme {
        PlayersScreen(state = PlayersUiState.Error(reason = PlayersErrorReason.SERVER), onIntent = {})
    }
}

@Preview
@Composable
private fun PlayersScreenLoadingMorePreview() {
    TgLabTheme {
        PlayersScreen(
            state =
                PlayersUiState.Content(
                    players =
                        listOf(
                            PlayerUiModel(
                                id = 1,
                                firstName = "LeBron",
                                lastName = "James",
                                teamFullName = "Los Angeles Lakers",
                            ),
                        ),
                    pagination = PaginationState.LoadingMore,
                ),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun PlayersScreenPaginationErrorPreview() {
    TgLabTheme {
        PlayersScreen(
            state =
                PlayersUiState.Content(
                    players =
                        listOf(
                            PlayerUiModel(
                                id = 1,
                                firstName = "LeBron",
                                lastName = "James",
                                teamFullName = "Los Angeles Lakers",
                            ),
                        ),
                    pagination = PaginationState.ErrorLoadingMore(PlayersErrorReason.SERVER),
                ),
            onIntent = {},
        )
    }
}
