package com.app.max.tglab.feature.players.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

private val PAGINATION_FOOTER_PADDING = 16.dp

@Composable
fun PlayersPaginationFooter(
    pagination: PaginationState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        when (pagination) {
            is PaginationState.Idle -> Unit
            is PaginationState.LoadingMore -> PaginationLoadingIndicator()
            is PaginationState.ErrorLoadingMore ->
                PaginationErrorRow(reason = pagination.reason, onRetry = onRetry)
        }
    }
}

@Composable
private fun PaginationLoadingIndicator() {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(PAGINATION_FOOTER_PADDING)
                .testTag("players_pagination_loading_indicator"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator()
        Text(text = stringResource(R.string.players_pagination_loading_message))
    }
}

@Composable
private fun PaginationErrorRow(
    reason: PlayersErrorReason,
    onRetry: () -> Unit,
) {
    val message =
        when (reason) {
            PlayersErrorReason.NETWORK_UNAVAILABLE -> stringResource(R.string.players_pagination_error_network)
            PlayersErrorReason.SERVER, PlayersErrorReason.UNKNOWN ->
                stringResource(R.string.players_pagination_error_generic)
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(PAGINATION_FOOTER_PADDING)
                .testTag("players_pagination_error_row"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = message)
        TextButton(
            onClick = onRetry,
            modifier = Modifier.testTag("players_pagination_retry_button"),
        ) {
            Text(text = stringResource(R.string.players_pagination_retry_label))
        }
    }
}
