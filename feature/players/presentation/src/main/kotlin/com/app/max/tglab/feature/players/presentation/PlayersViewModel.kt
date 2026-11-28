package com.app.max.tglab.feature.players.presentation

import com.app.max.tglab.core.common.DomainResult
import com.app.max.tglab.core.ui.MviViewModel
import com.app.max.tglab.feature.players.domain.GetPlayersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PlayersViewModel
    @Inject
    constructor(
        private val getPlayersUseCase: GetPlayersUseCase,
    ) : MviViewModel<PlayersUiState, PlayersUiIntent, PlayersUiEffect>(initialState = PlayersUiState.Loading) {
        private var nextCursor: Long? = null

        override suspend fun handleIntent(intent: PlayersUiIntent) {
            when (intent) {
                is PlayersUiIntent.LoadPlayers -> loadFirstPage()
                is PlayersUiIntent.LoadMorePlayers -> loadNextPage()
            }
        }

        private suspend fun loadFirstPage() {
            updateState { PlayersUiState.Loading }
            when (val result = getPlayersUseCase(cursor = null)) {
                is DomainResult.Success -> {
                    nextCursor = result.data.nextCursor
                    updateState {
                        if (result.data.players.isEmpty()) {
                            PlayersUiState.Empty
                        } else {
                            PlayersUiState.Content(players = result.data.players.map { it.toUiModel() })
                        }
                    }
                }
                is DomainResult.Error -> updateState { PlayersUiState.Error(result.error.toPlayersErrorReason()) }
            }
        }

        private suspend fun loadNextPage() {
            val content = state.value as? PlayersUiState.Content
            val cursor = nextCursor
            val canLoadNextPage = content != null && content.pagination != PaginationState.LoadingMore && cursor != null
            if (!canLoadNextPage) return
            updateState { (it as PlayersUiState.Content).copy(pagination = PaginationState.LoadingMore) }
            when (val result = getPlayersUseCase(cursor = cursor)) {
                is DomainResult.Success -> {
                    nextCursor = result.data.nextCursor
                    updateState { current ->
                        val currentContent = current as PlayersUiState.Content
                        currentContent.copy(
                            players = currentContent.players + result.data.players.map { it.toUiModel() },
                            pagination = PaginationState.Idle,
                        )
                    }
                }
                is DomainResult.Error ->
                    updateState { current ->
                        (current as PlayersUiState.Content).copy(
                            pagination = PaginationState.ErrorLoadingMore(result.error.toPlayersErrorReason()),
                        )
                    }
            }
        }
    }
