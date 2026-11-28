package com.app.max.tglab.feature.players.presentation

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
        override suspend fun handleIntent(intent: PlayersUiIntent) {
            TODO()
        }
    }
