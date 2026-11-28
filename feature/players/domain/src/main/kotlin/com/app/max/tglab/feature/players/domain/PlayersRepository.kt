package com.app.max.tglab.feature.players.domain

import com.app.max.tglab.core.common.DomainResult

interface PlayersRepository {
    suspend fun getPlayers(cursor: Long? = null): DomainResult<PlayersPage>
}
