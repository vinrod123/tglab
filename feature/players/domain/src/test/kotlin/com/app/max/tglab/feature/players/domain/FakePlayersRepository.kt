package com.app.max.tglab.feature.players.domain

import com.app.max.tglab.core.common.DomainResult

class FakePlayersRepository : PlayersRepository {
    var result: DomainResult<PlayersPage> = DomainResult.Success(PlayersPage(players = emptyList(), nextCursor = null))
    var getPlayersCallCount = 0
    var lastCursorRequested: Long? = null

    override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> {
        getPlayersCallCount++
        lastCursorRequested = cursor
        return result
    }
}
