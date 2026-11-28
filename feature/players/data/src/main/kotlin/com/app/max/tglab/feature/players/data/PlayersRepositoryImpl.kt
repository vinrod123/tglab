package com.app.max.tglab.feature.players.data

import com.app.max.tglab.core.common.DispatcherProvider
import com.app.max.tglab.core.common.DomainError
import com.app.max.tglab.core.common.DomainResult
import com.app.max.tglab.feature.players.domain.PlayersPage
import com.app.max.tglab.feature.players.domain.PlayersRepository
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PlayersRepositoryImpl
    @Inject
    constructor(
        private val playersApi: PlayersApi,
        private val dispatcherProvider: DispatcherProvider,
    ) : PlayersRepository {
        @Suppress("TooGenericExceptionCaught", "SwallowedException")
        override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> =
            withContext(dispatcherProvider.io) {
                try {
                    val response = playersApi.getPlayers(cursor)
                    val players = response.data.map { it.toDomain() }
                    val nextCursor = if (players.isEmpty()) null else response.meta?.nextCursor
                    DomainResult.Success(PlayersPage(players = players, nextCursor = nextCursor))
                } catch (exception: IOException) {
                    DomainResult.Error(DomainError.NetworkUnavailable)
                } catch (exception: HttpException) {
                    DomainResult.Error(DomainError.Http(exception.code()))
                } catch (exception: Exception) {
                    DomainResult.Error(DomainError.Unknown)
                }
            }
    }
