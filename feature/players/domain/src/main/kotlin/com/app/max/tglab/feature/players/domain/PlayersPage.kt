package com.app.max.tglab.feature.players.domain

data class PlayersPage(
    val players: List<Player>,
    val nextCursor: Long?,
)
