package com.app.max.tglab.feature.players.presentation

import com.app.max.tglab.core.common.DomainError
import com.app.max.tglab.feature.players.domain.Player

fun Player.toUiModel(): PlayerUiModel =
    PlayerUiModel(
        id = id,
        firstName = firstName,
        lastName = lastName,
        teamFullName = team?.fullName,
    )

fun DomainError.toPlayersErrorReason(): PlayersErrorReason =
    when (this) {
        is DomainError.NetworkUnavailable -> PlayersErrorReason.NETWORK_UNAVAILABLE
        is DomainError.Http -> PlayersErrorReason.SERVER
        is DomainError.Unknown -> PlayersErrorReason.UNKNOWN
    }
