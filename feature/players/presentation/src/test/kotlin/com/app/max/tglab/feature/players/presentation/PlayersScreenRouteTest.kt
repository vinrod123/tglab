package com.app.max.tglab.feature.players.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import com.app.max.tglab.core.common.DomainResult
import com.app.max.tglab.core.testing.MainDispatcherRule
import com.app.max.tglab.feature.players.domain.GetPlayersUseCase
import com.app.max.tglab.feature.players.domain.PlayersPage
import com.app.max.tglab.feature.players.domain.PlayersRepository
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlayersScreenRouteTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakePlayersRepository : PlayersRepository {
        var result: DomainResult<PlayersPage> = DomainResult.Success(PlayersPage(players = emptyList(), nextCursor = null))
        var getPlayersCallCount = 0

        override suspend fun getPlayers(cursor: Long?): DomainResult<PlayersPage> {
            getPlayersCallCount++
            return result
        }
    }

    @Test
    fun `should dispatch LoadPlayers intent on first composition (AC-1, AC-7)`() {
        val fakePlayersRepository = FakePlayersRepository()
        val playersViewModel = PlayersViewModel(GetPlayersUseCase(fakePlayersRepository))

        composeTestRule.setContent {
            PlayersScreenRoute(playersViewModel = playersViewModel)
        }
        composeTestRule.waitForIdle()

        assertThat(fakePlayersRepository.getPlayersCallCount).isEqualTo(1)
    }
}
