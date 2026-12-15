package com.lisss79.smt2.presentation.views

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lisss79.smt2.R

@Composable
fun MainScreenDropdownMenu(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    isUnselectAvailable: Boolean,
    isSendAllAvailable: Boolean,
    isDeleteAllAvailable: Boolean,
    isLocalAvailable: Boolean,
    isDownloadAllSelectedAvailable: Boolean,
    onDismiss: () -> Unit,
    onAction: (MainScreenDropdownMenuActions) -> Unit,
) {
    DropdownMenu(
        modifier = modifier,
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        DropdownMenuItem(
            onClick = { onAction(MainScreenDropdownMenuActions.UNSELECT_ALL) },
            enabled = isUnselectAvailable,
            text = {
                Text(text = stringResource(R.string.dropdown_menu_unselect_all))
            }
        )
        HorizontalDivider()
        DropdownMenuItem(
            onClick = { onAction(MainScreenDropdownMenuActions.SEND_SELECTED) },
            enabled = isSendAllAvailable,
            text = {
                Text(text = stringResource(R.string.dropdown_menu_send_selected))
            }
        )
        DropdownMenuItem(
            onClick = { onAction(MainScreenDropdownMenuActions.DELETE_SELECTED) },
            enabled = isDeleteAllAvailable,
            text = {
                Text(text = stringResource(R.string.dropdown_menu_delete_selected))
            }
        )
        HorizontalDivider()
        DropdownMenuItem(
            onClick = { onAction(MainScreenDropdownMenuActions.SEND_UNSENT) },
            enabled = isLocalAvailable,
            text = {
                Text(text = stringResource(R.string.dropdown_menu_send_unsent))
            }
        )
        DropdownMenuItem(
            onClick = { onAction(MainScreenDropdownMenuActions.DELETE_UNSENT) },
            enabled = isLocalAvailable,
            text = {
                Text(text = stringResource(R.string.dropdown_menu_delete_unsent))
            }
        )
        HorizontalDivider()
        DropdownMenuItem(
            onClick = { onAction(MainScreenDropdownMenuActions.DOWNLOAD_SELECTED) },
            enabled = isDownloadAllSelectedAvailable,
            text = {
                Text(text = stringResource(R.string.dropdown_menu_download_selected))
            }
        )
    }
}

enum class MainScreenDropdownMenuActions {
    UNSELECT_ALL,
    SEND_SELECTED, DELETE_SELECTED,
    SEND_UNSENT, DELETE_UNSENT,
    DOWNLOAD_SELECTED
}