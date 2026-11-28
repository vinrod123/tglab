package com.app.max.tglab.feature.players.data

import retrofit2.http.GET
import retrofit2.http.Query

interface PlayersApi {
    @GET("players")
    suspend fun getPlayers(
        @Query("cursor") cursor: Long? = null,
    ): PlayersResponseDto
}
