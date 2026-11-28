package com.app.max.tglab.feature.players.domain

import com.app.max.tglab.core.common.DomainResult
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetPlayersUseCaseTest {
    @Test
    fun `should return players in the same order received from the repository, without reordering, when invoked (AC-1)`() =
        runTest {
            val playersInApiOrder =
                listOf(
                    Player(
                        id = 2,
                        firstName = "Jayson",
                        lastName = "Tatum",
                        team = PlayerTeam(id = 1, fullName = "Boston Celtics"),
                    ),
                    Player(
                        id = 1,
                        firstName = "LeBron",
                        lastName = "James",
                        team = PlayerTeam(id = 2, fullName = "Los Angeles Lakers"),
                    ),
                )
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Success(PlayersPage(players = playersInApiOrder, nextCursor = null))
                }
            val getPlayersUseCase = GetPlayersUseCase(fakePlayersRepository)

            val result = getPlayersUseCase()

            val successResult = result as DomainResult.Success
            assertThat(successResult.data.players.map { it.id }).containsExactly(2L, 1L).inOrder()
        }

    @Test
    fun `should return an empty PlayersPage unchanged when repository succeeds with an empty first page (AC-4)`() =
        runTest {
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Success(PlayersPage(players = emptyList(), nextCursor = null))
                }
            val getPlayersUseCase = GetPlayersUseCase(fakePlayersRepository)

            val result = getPlayersUseCase()

            val successResult = result as DomainResult.Success
            assertThat(successResult.data.players).isEmpty()
        }

    @Test
    fun `should return the players and nextCursor returned by the repository unchanged when invoked with a cursor (AC-8)`() =
        runTest {
            val secondPagePlayers = listOf(Player(id = 3, firstName = "Jaylen", lastName = "Brown", team = null))
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Success(PlayersPage(players = secondPagePlayers, nextCursor = 99L))
                }
            val getPlayersUseCase = GetPlayersUseCase(fakePlayersRepository)

            val result = getPlayersUseCase(cursor = 50L)

            assertThat(fakePlayersRepository.lastCursorRequested).isEqualTo(50L)
            val successResult = result as DomainResult.Success
            assertThat(successResult.data.nextCursor).isEqualTo(99L)
            assertThat(successResult.data.players.map { it.id }).containsExactly(3L)
        }
}
