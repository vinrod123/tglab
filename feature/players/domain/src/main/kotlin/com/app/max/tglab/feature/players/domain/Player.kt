package com.app.max.tglab.feature.players.domain

data class Player(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val team: PlayerTeam?,
)
