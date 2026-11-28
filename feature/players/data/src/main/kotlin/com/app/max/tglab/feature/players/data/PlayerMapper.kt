package com.app.max.tglab.feature.players.data

import com.app.max.tglab.feature.players.domain.Player
import com.app.max.tglab.feature.players.domain.PlayerTeam

fun PlayerDto.toDomain(): Player =
    Player(
        id = id,
        firstName = firstName,
        lastName = lastName,
        team = team?.let { PlayerTeam(id = it.id, fullName = it.fullName) },
    )
