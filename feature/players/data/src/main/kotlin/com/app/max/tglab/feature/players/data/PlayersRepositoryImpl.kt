package com.app.max.tglab.feature.players.data

import com.app.max.tglab.core.common.DispatcherProvider
import com.app.max.tglab.core.common.DomainResult
import com.app.max.tglab.feature.players.domain.PlayersPage
import com.app.max.tglab.feature.players.domain.PlayersRepository
import javax.inject.Inject

class PlayersRepositoryImpl
    @Inject
    constructor(
        private val playersApi: PlayersApi,
        private val dispatcherProvider: DispatcherProvider,
    ) : PlayersRepository {
        override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> = TODO()
    }
