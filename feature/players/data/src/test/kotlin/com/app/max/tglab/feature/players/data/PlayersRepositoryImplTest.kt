package com.app.max.tglab.feature.players.data

import com.app.max.tglab.core.common.DomainError
import com.app.max.tglab.core.common.DomainResult
import com.app.max.tglab.core.testing.TestDispatcherProvider
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class PlayersRepositoryImplTest {
    @Test
    fun `should return a PlayersPage with mapped players in the order received when the api call succeeds with a non-empty first page (AC-1)`() =
        runTest {
            val fakePlayersApi =
                FakePlayersApi(
                    response =
                        PlayersResponseDto(
                            data =
                                listOf(
                                    PlayerDto(
                                        id = 2,
                                        firstName = "Jayson",
                                        lastName = "Tatum",
                                        team = PlayerTeamDto(id = 1, fullName = "Boston Celtics"),
                                    ),
                                    PlayerDto(
                                        id = 1,
                                        firstName = "LeBron",
                                        lastName = "James",
                                        team = PlayerTeamDto(id = 2, fullName = "Los Angeles Lakers"),
                                    ),
                                ),
                            meta = PlayersMetaDto(nextCursor = 25L),
                        ),
                )
            val playersRepositoryImpl = PlayersRepositoryImpl(fakePlayersApi, TestDispatcherProvider())

            val result = playersRepositoryImpl.getPlayers()

            val success = result as DomainResult.Success
            assertThat(success.data.players.map { it.id }).containsExactly(2L, 1L).inOrder()
        }

    @Test
    fun `should call playersApi getPlayers with a null cursor when invoked without a cursor (AC-1)`() =
        runTest {
            val fakePlayersApi = FakePlayersApi()
            val playersRepositoryImpl = PlayersRepositoryImpl(fakePlayersApi, TestDispatcherProvider())

            playersRepositoryImpl.getPlayers()

            assertThat(fakePlayersApi.lastCursorRequested).isNull()
        }

    @Test
    fun `should return DomainError Http when the api call throws HttpException (AC-3)`() =
        runTest {
            val httpException = HttpException(Response.error<Any>(500, "".toResponseBody(null)))
            val fakePlayersApi = FakePlayersApi(exceptionToThrow = httpException)
            val playersRepositoryImpl = PlayersRepositoryImpl(fakePlayersApi, TestDispatcherProvider())

            val result = playersRepositoryImpl.getPlayers()

            assertThat(result).isEqualTo(DomainResult.Error(DomainError.Http(500)))
        }

    @Test
    fun `should return DomainError Unknown when the api call throws an unexpected exception (AC-3)`() =
        runTest {
            val fakePlayersApi = FakePlayersApi(exceptionToThrow = IllegalStateException("boom"))
            val playersRepositoryImpl = PlayersRepositoryImpl(fakePlayersApi, TestDispatcherProvider())

            val result = playersRepositoryImpl.getPlayers()

            assertThat(result).isEqualTo(DomainResult.Error(DomainError.Unknown))
        }

    @Test
    fun `should return DomainError NetworkUnavailable when the api call throws IOException (AC-5)`() =
        runTest {
            val fakePlayersApi = FakePlayersApi(exceptionToThrow = IOException("no connection"))
            val playersRepositoryImpl = PlayersRepositoryImpl(fakePlayersApi, TestDispatcherProvider())

            val result = playersRepositoryImpl.getPlayers()

            assertThat(result).isEqualTo(DomainResult.Error(DomainError.NetworkUnavailable))
        }

    @Test
    fun `should pass the given non-null cursor to playersApi getPlayers when invoked with a cursor (AC-8)`() =
        runTest {
            val fakePlayersApi = FakePlayersApi()
            val playersRepositoryImpl = PlayersRepositoryImpl(fakePlayersApi, TestDispatcherProvider())

            playersRepositoryImpl.getPlayers(cursor = 77L)

            assertThat(fakePlayersApi.lastCursorRequested).isEqualTo(77L)
        }
}
