package com.app.max.tglab.feature.players.presentation

import com.app.max.tglab.core.ui.MviViewModel

sealed interface PlayersUiIntent : MviViewModel.UiIntent {
    data object LoadPlayers : PlayersUiIntent

    data object LoadMorePlayers : PlayersUiIntent
}
