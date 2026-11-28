package com.app.max.tglab.feature.players.presentation

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private const val PAGINATION_PREFETCH_THRESHOLD = 5

@Composable
fun PlayersScreenRoute(
    modifier: Modifier = Modifier,
    playersViewModel: PlayersViewModel = hiltViewModel(),
) {
    val state by playersViewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)
    }

    LaunchedEffect(listState, state) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index
        }.collect { lastVisibleIndex ->
            val content = state as? PlayersUiState.Content ?: return@collect
            val nearEnd =
                lastVisibleIndex != null &&
                    lastVisibleIndex >= content.players.lastIndex - PAGINATION_PREFETCH_THRESHOLD
            if (nearEnd && content.pagination == PaginationState.Idle) {
                playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)
            }
        }
    }

    PlayersScreen(
        state = state,
        onIntent = playersViewModel::onIntent,
        modifier = modifier,
        listState = listState,
    )
}
