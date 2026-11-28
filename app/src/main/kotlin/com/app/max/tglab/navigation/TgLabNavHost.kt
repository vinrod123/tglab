package com.app.max.tglab.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.app.max.tglab.feature.home.presentation.HomeRoute
import com.app.max.tglab.feature.home.presentation.HomeScreenRoute
import com.app.max.tglab.feature.players.presentation.PlayersRoute
import com.app.max.tglab.feature.players.presentation.PlayersScreenRoute
import com.app.max.tglab.feature.teamdetail.presentation.TeamDetailBottomSheetRoute
import com.app.max.tglab.feature.teamdetail.presentation.TeamDetailRoute

@Composable
fun TgLabNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = Modifier.padding(contentPadding),
    ) {
        composable<HomeRoute> {
            HomeScreenRoute(
                onNavigateToTeamDetail = { teamId, teamName ->
                    navController.navigate(TeamDetailRoute(teamId = teamId, teamName = teamName))
                },
            )
        }
        composable<PlayersRoute> {
            PlayersScreenRoute()
        }
        composable<TeamDetailRoute> {
            TeamDetailBottomSheetRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
