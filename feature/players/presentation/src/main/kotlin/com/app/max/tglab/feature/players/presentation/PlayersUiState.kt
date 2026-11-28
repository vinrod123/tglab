package com.app.max.tglab.feature.players.presentation

import com.app.max.tglab.core.ui.MviViewModel

sealed interface PlayersUiState : MviViewModel.UiState {
    data object Loading : PlayersUiState

    data class Content(
        val players: List<PlayerUiModel>,
        val pagination: PaginationState = PaginationState.Idle,
    ) : PlayersUiState

    data object Empty : PlayersUiState

    data class Error(
        val reason: PlayersErrorReason,
    ) : PlayersUiState
}

sealed interface PaginationState {
    data object Idle : PaginationState

    data object LoadingMore : PaginationState

    data class ErrorLoadingMore(
        val reason: PlayersErrorReason,
    ) : PaginationState
}
