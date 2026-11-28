package com.app.max.tglab.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.max.tglab.R
import com.app.max.tglab.feature.home.presentation.HomeRoute
import com.app.max.tglab.feature.players.presentation.PlayersRoute

@Composable
fun TgLabApp() {
    val navController = rememberNavController()
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination

    Scaffold(
        bottomBar = {
            if (currentDestination.isTopLevelDestination()) {
                NavigationBar(modifier = Modifier.testTag("main_navigation_bar")) {
                    NavigationBarItem(
                        selected = currentDestination?.hasRoute<HomeRoute>() == true,
                        onClick = { navController.navigate(HomeRoute) { launchSingleTop = true } },
                        icon = { Icon(imageVector = Icons.Default.Home, contentDescription = null) },
                        label = { Text(text = stringResource(R.string.main_nav_home_label)) },
                        modifier = Modifier.testTag("main_nav_item_home"),
                    )
                    NavigationBarItem(
                        selected = currentDestination?.hasRoute<PlayersRoute>() == true,
                        onClick = { navController.navigate(PlayersRoute) { launchSingleTop = true } },
                        icon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                        label = { Text(text = stringResource(R.string.main_nav_players_label)) },
                        modifier = Modifier.testTag("main_nav_item_players"),
                    )
                }
            }
        },
    ) { contentPadding ->
        TgLabNavHost(navController = navController, contentPadding = contentPadding)
    }
}

private fun NavDestination?.isTopLevelDestination(): Boolean =
    this?.hasRoute<HomeRoute>() == true || this?.hasRoute<PlayersRoute>() == true
