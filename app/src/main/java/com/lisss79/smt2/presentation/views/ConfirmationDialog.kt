package com.lisss79.smt2.presentation.views

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.lisss79.smt2.R

@Composable
fun ConfirmationDialog(
    modifier: Modifier = Modifier,
    text: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onCancel,
        title = { Text(text = text) },
        icon = {
            Icon(
                painter = painterResource(R.drawable.ic_warning),
                contentDescription = null,
                modifier = Modifier.size(AlertDialogDefaults.IconSize),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) { Text(stringResource(R.string.button_confirm)) }
        },
        dismissButton = {
            TextButton(
                onClick = onCancel
            ) { Text(stringResource(R.string.button_cancel)) }
        },
    )
}