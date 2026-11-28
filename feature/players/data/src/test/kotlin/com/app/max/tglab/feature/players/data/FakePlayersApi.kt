package com.app.max.tglab.feature.players.data

class FakePlayersApi(
    private val response: PlayersResponseDto = PlayersResponseDto(data = emptyList()),
    private val exceptionToThrow: Throwable? = null,
) : PlayersApi {
    var lastCursorRequested: Long? = null

    override suspend fun getPlayers(cursor: Long?): PlayersResponseDto {
        lastCursorRequested = cursor
        exceptionToThrow?.let { throw it }
        return response
    }
}
