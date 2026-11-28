package com.app.max.tglab.feature.players.presentation

import com.app.max.tglab.core.common.DomainError
import com.app.max.tglab.core.common.DomainResult
import com.app.max.tglab.core.testing.MainDispatcherRule
import com.app.max.tglab.feature.players.domain.GetPlayersUseCase
import com.app.max.tglab.feature.players.domain.Player
import com.app.max.tglab.feature.players.domain.PlayerTeam
import com.app.max.tglab.feature.players.domain.PlayersPage
import com.app.max.tglab.feature.players.domain.PlayersRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class PlayersViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakePlayersRepository : PlayersRepository {
        var result: DomainResult<PlayersPage> = DomainResult.Success(PlayersPage(players = emptyList(), nextCursor = null))
        var getPlayersCallCount = 0
        var lastCursorRequested: Long? = null

        override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> {
            getPlayersCallCount++
            lastCursorRequested = cursor
            return result
        }
    }

    private class SuspendingFakePlayersRepository : PlayersRepository {
        var wasCalled = false
        private val resultDeferred = CompletableDeferred<DomainResult<PlayersPage>>()

        override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> {
            wasCalled = true
            return resultDeferred.await()
        }
    }

    private class CursorAwareFakePlayersRepository : PlayersRepository {
        var firstPageResult: DomainResult<PlayersPage> = DomainResult.Success(PlayersPage(players = emptyList(), nextCursor = null))
        var nextPageCallCount = 0
        var lastNextCursorRequested: Long? = null
        private val nextPageDeferred = CompletableDeferred<DomainResult<PlayersPage>>()

        override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> =
            if (cursor == null) {
                firstPageResult
            } else {
                nextPageCallCount++
                lastNextCursorRequested = cursor
                nextPageDeferred.await()
            }
    }

    private class SequencedFakePlayersRepository(
        private val pages: List<DomainResult<PlayersPage>>,
    ) : PlayersRepository {
        var callCount = 0
        val cursorsRequested = mutableListOf<Long?>()

        override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> {
            cursorsRequested.add(cursor)
            val page = pages[callCount]
            callCount++
            return page
        }
    }

    @Test
    fun `should emit Content state with players mapped in the order received when LoadPlayers succeeds with a non-empty first page (AC-1)`() =
        runTest {
            val playersInApiOrder =
                listOf(
                    Player(id = 2, firstName = "Jayson", lastName = "Tatum", team = PlayerTeam(id = 1, fullName = "Boston Celtics")),
                    Player(id = 1, firstName = "LeBron", lastName = "James", team = PlayerTeam(id = 2, fullName = "Los Angeles Lakers")),
                )
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Success(PlayersPage(players = playersInApiOrder, nextCursor = null))
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            val state = playersViewModel.state.value
            assertThat(state).isInstanceOf(PlayersUiState.Content::class.java)
            assertThat((state as PlayersUiState.Content).players.map { it.id }).containsExactly(2L, 1L).inOrder()
        }

    @Test
    fun `should emit Loading state immediately when LoadPlayers is dispatched, before the repository result arrives (AC-2)`() =
        runTest {
            val suspendingFakePlayersRepository = SuspendingFakePlayersRepository()
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(suspendingFakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            assertThat(suspendingFakePlayersRepository.wasCalled).isTrue()
            assertThat(playersViewModel.state.value).isEqualTo(PlayersUiState.Loading)
        }

    @Test
    fun `should emit Error state with reason SERVER when GetPlayersUseCase returns DomainError Http (AC-3)`() =
        runTest {
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Error(DomainError.Http(500))
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            assertThat(playersViewModel.state.value).isEqualTo(PlayersUiState.Error(PlayersErrorReason.SERVER))
        }

    @Test
    fun `should emit Error state with reason UNKNOWN when GetPlayersUseCase returns DomainError Unknown (AC-3)`() =
        runTest {
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Error(DomainError.Unknown)
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            assertThat(playersViewModel.state.value).isEqualTo(PlayersUiState.Error(PlayersErrorReason.UNKNOWN))
        }

    @Test
    fun `should call GetPlayersUseCase again with a null cursor when LoadPlayers is dispatched after an Error state (AC-3)`() =
        runTest {
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Error(DomainError.Http(500))
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)
            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            assertThat(fakePlayersRepository.getPlayersCallCount).isEqualTo(2)
            assertThat(fakePlayersRepository.lastCursorRequested).isNull()
        }

    @Test
    fun `should emit Empty state when GetPlayersUseCase succeeds with an empty list of players on the first page (AC-4)`() =
        runTest {
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Success(PlayersPage(players = emptyList(), nextCursor = null))
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            assertThat(playersViewModel.state.value).isEqualTo(PlayersUiState.Empty)
        }

    @Test
    fun `should emit Error state with reason NETWORK_UNAVAILABLE when GetPlayersUseCase returns DomainError NetworkUnavailable (AC-5)`() =
        runTest {
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Error(DomainError.NetworkUnavailable)
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            assertThat(playersViewModel.state.value).isEqualTo(PlayersUiState.Error(PlayersErrorReason.NETWORK_UNAVAILABLE))
        }

    @Test
    fun `should include a player with teamFullName null in the Content state when the mapped player has no team (AC-6)`() =
        runTest {
            val playerWithoutTeam = Player(id = 999, firstName = "Jogador", lastName = "Sem Time", team = null)
            val fakePlayersRepository =
                FakePlayersRepository().apply {
                    result = DomainResult.Success(PlayersPage(players = listOf(playerWithoutTeam), nextCursor = null))
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            val state = playersViewModel.state.value
            assertThat(state).isInstanceOf(PlayersUiState.Content::class.java)
            val playerUiModel = (state as PlayersUiState.Content).players.single { it.id == 999L }
            assertThat(playerUiModel.teamFullName).isNull()
        }

    @Test
    fun `should append the new page players to the existing list, preserving order and without duplicating any player, when LoadMorePlayers succeeds after a successful first page (AC-8)`() =
        runTest {
            val firstPagePlayer = Player(id = 1, firstName = "LeBron", lastName = "James", team = null)
            val secondPagePlayer = Player(id = 2, firstName = "Jayson", lastName = "Tatum", team = null)
            val fakePlayersRepository =
                SequencedFakePlayersRepository(
                    pages =
                        listOf(
                            DomainResult.Success(PlayersPage(players = listOf(firstPagePlayer), nextCursor = 10L)),
                            DomainResult.Success(PlayersPage(players = listOf(secondPagePlayer), nextCursor = null)),
                        ),
                )
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)
            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            val state = playersViewModel.state.value
            assertThat(state).isInstanceOf(PlayersUiState.Content::class.java)
            assertThat((state as PlayersUiState.Content).players.map { it.id }).containsExactly(1L, 2L).inOrder()
        }

    @Test
    fun `should set pagination to LoadingMore immediately when LoadMorePlayers is dispatched, before the repository result arrives (AC-9)`() =
        runTest {
            val firstPagePlayer = Player(id = 1, firstName = "LeBron", lastName = "James", team = null)
            val fakePlayersRepository =
                CursorAwareFakePlayersRepository().apply {
                    firstPageResult = DomainResult.Success(PlayersPage(players = listOf(firstPagePlayer), nextCursor = 25L))
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))
            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            assertThat(fakePlayersRepository.nextPageCallCount).isEqualTo(1)
            val state = playersViewModel.state.value
            assertThat(state).isInstanceOf(PlayersUiState.Content::class.java)
            assertThat((state as PlayersUiState.Content).pagination).isEqualTo(PaginationState.LoadingMore)
        }

    @Test
    fun `should ignore a second LoadMorePlayers intent when pagination is already LoadingMore (AC-9)`() =
        runTest {
            val firstPagePlayer = Player(id = 1, firstName = "LeBron", lastName = "James", team = null)
            val fakePlayersRepository =
                CursorAwareFakePlayersRepository().apply {
                    firstPageResult = DomainResult.Success(PlayersPage(players = listOf(firstPagePlayer), nextCursor = 25L))
                }
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))
            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)
            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            assertThat(fakePlayersRepository.nextPageCallCount).isEqualTo(1)
        }

    @Test
    fun `should not call GetPlayersUseCase and should keep pagination unchanged when LoadMorePlayers is dispatched after nextCursor became null on a previous successful page (AC-10)`() =
        runTest {
            val firstPagePlayer = Player(id = 1, firstName = "LeBron", lastName = "James", team = null)
            val secondPagePlayer = Player(id = 2, firstName = "Jayson", lastName = "Tatum", team = null)
            val fakePlayersRepository =
                SequencedFakePlayersRepository(
                    pages =
                        listOf(
                            DomainResult.Success(PlayersPage(players = listOf(firstPagePlayer), nextCursor = 10L)),
                            DomainResult.Success(PlayersPage(players = listOf(secondPagePlayer), nextCursor = null)),
                        ),
                )
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))
            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)
            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            assertThat(fakePlayersRepository.callCount).isEqualTo(2)
            val state = playersViewModel.state.value
            assertThat(state).isInstanceOf(PlayersUiState.Content::class.java)
            assertThat((state as PlayersUiState.Content).pagination).isEqualTo(PaginationState.Idle)
        }

    @Test
    fun `should set pagination to ErrorLoadingMore with the mapped reason, without discarding the already loaded players, when LoadMorePlayers fails (AC-11)`() =
        runTest {
            val firstPagePlayer = Player(id = 1, firstName = "LeBron", lastName = "James", team = null)
            val fakePlayersRepository =
                SequencedFakePlayersRepository(
                    pages =
                        listOf(
                            DomainResult.Success(PlayersPage(players = listOf(firstPagePlayer), nextCursor = 10L)),
                            DomainResult.Error(DomainError.Http(500)),
                        ),
                )
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))
            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)

            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            val state = playersViewModel.state.value
            assertThat(state).isInstanceOf(PlayersUiState.Content::class.java)
            val content = state as PlayersUiState.Content
            assertThat(content.pagination).isEqualTo(PaginationState.ErrorLoadingMore(PlayersErrorReason.SERVER))
            assertThat(content.players.map { it.id }).containsExactly(1L)
        }

    @Test
    fun `should call GetPlayersUseCase again with the same cursor, without losing the already loaded players, when LoadMorePlayers is dispatched again after a pagination ErrorLoadingMore state (AC-11)`() =
        runTest {
            val firstPagePlayer = Player(id = 1, firstName = "LeBron", lastName = "James", team = null)
            val fakePlayersRepository =
                SequencedFakePlayersRepository(
                    pages =
                        listOf(
                            DomainResult.Success(PlayersPage(players = listOf(firstPagePlayer), nextCursor = 10L)),
                            DomainResult.Error(DomainError.Http(500)),
                            DomainResult.Success(PlayersPage(players = emptyList(), nextCursor = null)),
                        ),
                )
            val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))
            playersViewModel.onIntent(PlayersUiIntent.LoadPlayers)
            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            playersViewModel.onIntent(PlayersUiIntent.LoadMorePlayers)

            assertThat(fakePlayersRepository.cursorsRequested).containsExactly(null, 10L, 10L).inOrder()
            val state = playersViewModel.state.value
            assertThat(state).isInstanceOf(PlayersUiState.Content::class.java)
            assertThat((state as PlayersUiState.Content).players.map { it.id }).containsExactly(1L)
        }
}
