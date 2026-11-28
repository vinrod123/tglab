package com.app.max.tglab.feature.players.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerTeamDto(
    val id: Long,
    @SerialName("full_name") val fullName: String,
)
