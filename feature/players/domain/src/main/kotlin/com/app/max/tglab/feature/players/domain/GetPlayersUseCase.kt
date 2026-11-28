package com.app.max.tglab.feature.players.domain

import com.app.max.tglab.core.common.DomainResult

class GetPlayersUseCase(
    private val playersRepository: PlayersRepository,
) {
    suspend operator fun invoke(cursor: Long? = null): DomainResult<PlayersPage> = playersRepository.getPlayers(cursor)
}
