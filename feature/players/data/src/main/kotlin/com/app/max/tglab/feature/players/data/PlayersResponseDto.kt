package com.app.max.tglab.feature.players.data

import kotlinx.serialization.Serializable

@Serializable
data class PlayersResponseDto(
    val data: List<PlayerDto>,
    val meta: PlayersMetaDto? = null,
)
