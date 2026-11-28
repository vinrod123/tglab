package com.app.max.tglab.feature.players.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayersMetaDto(
    @SerialName("next_cursor") val nextCursor: Long? = null,
)
