package com.app.max.tglab.feature.players.presentation

import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Composable
fun PlayerListItem(
    player: PlayerUiModel,
    modifier: Modifier = Modifier,
) {
    val teamFullName = player.teamFullName
    val supportingText = teamFullName ?: stringResource(R.string.players_team_fallback)
    val combinedDescription =
        if (teamFullName != null) {
            stringResource(
                R.string.players_item_description_with_team,
                player.firstName,
                player.lastName,
                teamFullName,
            )
        } else {
            stringResource(R.string.players_item_description_without_team, player.firstName, player.lastName)
        }
    ListItem(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = combinedDescription },
        headlineContent = {
            Text(
                text = stringResource(R.string.players_full_name, player.firstName, player.lastName),
            )
        },
        supportingContent = { Text(text = supportingText) },
    )
}
