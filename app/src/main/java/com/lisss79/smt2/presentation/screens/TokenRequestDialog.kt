package com.lisss79.smt2.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.lisss79.smt2.R
import com.lisss79.smt2.presentation.models.TokenRequestDialogMode
import com.lisss79.smt2.presentation.views.ConfirmationDialog
import com.lisss79.smt2.presentation.views.InfoBanner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val SHOW_BANNER_DELAY = 3_000

@Composable
fun TokenRequestDialog(
    modifier: Modifier = Modifier,
    dialog: TokenRequestDialogMode,
    error: Boolean = false,
    activeToken: String,
    allTokens: List<String>,
    onNewTokenClick: (String, String, Boolean) -> Unit,
    onDeleteTokenClick: (String) -> Unit,
    onSelectTokenClick: (String) -> Unit,
    onCancelClick: () -> Unit,
) {
    val initialState = remember { dialog }
    var newTokenDialog by remember {
        mutableStateOf(dialog is TokenRequestDialogMode.NewTokenOnly)
    }

    BackHandler { onCancelClick() }

    Box(modifier = modifier.fillMaxSize()) {
        BasicAlertDialog(
            onDismissRequest = onCancelClick,
            modifier = Modifier,
            properties = DialogProperties(),
            content = {
                Surface(
                    modifier = Modifier
                        .wrapContentSize(),
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = AlertDialogDefaults.TonalElevation,
                ) {
                    if (newTokenDialog) {
                        NewTokenDialog(
                            error = error,
                            onNewTokenClick = { name, token, isActive ->
                                if (initialState is TokenRequestDialogMode.SelectToken) {
                                    newTokenDialog = false
                                }
                                onNewTokenClick(name, token, isActive)
                            },
                            onCancelClick = {
                                if (initialState is TokenRequestDialogMode.NewTokenOnly) {
                                    onCancelClick()
                                } else {
                                    newTokenDialog = false
                                }
                            },
                        )
                    } else {
                        SelectTokenDialog(
                            error = error,
                            activeToken = activeToken,
                            allTokens = allTokens,
                            onSelectTokenClick = onSelectTokenClick,
                            onAddNewClick = {
                                newTokenDialog = true
                            },
                            onDeleteClick = onDeleteTokenClick,
                            onCancelClick = onCancelClick,
                        )
                    }
                }
            })
    }
}

@Composable
private fun NewTokenDialog(
    modifier: Modifier = Modifier,
    error: Boolean,
    onNewTokenClick: (String, String, Boolean) -> Unit,
    onCancelClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(false) }
    var showInfoBanner by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
    ) {
        Icon(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 16.dp)
                .size(24.dp),
            painter = painterResource(R.drawable.ic_key),
            tint = MaterialTheme.colorScheme.secondary,
            contentDescription = null,
        )
        if (error) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp),
                    text = stringResource(R.string.auth_error_header),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp),
                    text = stringResource(R.string.new_token_dialog_header),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Text(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp),
                text = stringResource(R.string.new_token_dialog_header),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        OutlinedTextField(
            value = name,
            onValueChange = { newText -> name = newText },
            label = { Text(stringResource(R.string.new_token_dialog_field_name)) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = token,
            onValueChange = { newText -> token = newText },
            label = { Text(stringResource(R.string.new_token_dialog_field_token)) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        AnimatedVisibility(visible = showInfoBanner) {
            InfoBanner(text = stringResource(R.string.new_token_dialog_banner_text))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    isActive = isActive.not()
                }
                .padding(8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = isActive,
                onCheckedChange = null
            )
            Text(
                modifier = Modifier.padding(start = 8.dp),
                text = stringResource(R.string.new_token_dialog_checkbox_select),
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = onCancelClick,
                modifier = Modifier,
            ) {
                Text(stringResource(R.string.button_cancel))
            }
            TextButton(
                onClick = {
                    if (name.isNotEmpty() && token.isNotEmpty()) {
                        onNewTokenClick(name, token, isActive)
                    } else {
                        scope.launch {
                            showInfoBanner = true
                            delay(SHOW_BANNER_DELAY.milliseconds)
                            showInfoBanner = false
                        }
                    }
                },
                modifier = Modifier,
            ) {
                Text(stringResource(R.string.button_confirm))
            }
        }

    }
}

@Composable
private fun SelectTokenDialog(
    modifier: Modifier = Modifier,
    error: Boolean,
    activeToken: String,
    allTokens: List<String>,
    onSelectTokenClick: (String) -> Unit,
    onAddNewClick: () -> Unit,
    onDeleteClick: (String) -> Unit,
    onCancelClick: () -> Unit,
) {
    var selectedName by remember { mutableStateOf(activeToken) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var deletingName by remember { mutableStateOf("") }
    var showInfoBanner by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(activeToken) {
        selectedName = activeToken
    }

    Column(modifier = modifier.padding(16.dp)) {
        Icon(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 16.dp)
                .size(24.dp),
            painter = painterResource(R.drawable.ic_key),
            tint = MaterialTheme.colorScheme.secondary,
            contentDescription = null,
        )
        if (error) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp),
                    text = stringResource(R.string.auth_error_header),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp),
                    text = stringResource(R.string.select_token_dialog_header),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Text(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp),
                text = stringResource(R.string.select_token_dialog_header),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        )
        if (allTokens.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                allTokens.forEach { currentName ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                onClick = { selectedName = currentName }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            modifier = Modifier.size(48.dp),
                            selected = currentName == selectedName,
                            onClick = null,
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = currentName,
                            textAlign = TextAlign.Start,
                        )
                        if (currentName != activeToken) {
                            IconButton(
                                onClick = {
                                    deletingName = currentName
                                    showConfirmDialog = true
                                },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete),
                                    contentDescription = null,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Text(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .fillMaxWidth(),
                text = stringResource(R.string.select_token_dialog_empty_tokens),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        )
        AnimatedVisibility(visible = showInfoBanner) {
            InfoBanner(text = stringResource(R.string.select_token_dialog_banner_text))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(
                    onClick = onAddNewClick
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier
                    .size(48.dp)
                    .padding(horizontal = 12.dp),
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.select_token_dialog_button_add_new),
                textAlign = TextAlign.Start,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = onCancelClick,
                modifier = Modifier,
            ) {
                Text(stringResource(R.string.button_cancel))
            }
            TextButton(
                onClick = { onSelectTokenClick(selectedName) },
                modifier = Modifier,
            ) {
                Text(stringResource(R.string.button_confirm))
            }
        }

    }

    if (showConfirmDialog) {
        ConfirmationDialog(
            text = stringResource(R.string.select_token_dialog_delete_request),
            onConfirm = {
                onDeleteClick(deletingName)
                showConfirmDialog = false
                scope.launch {
                    showInfoBanner = true
                    delay(SHOW_BANNER_DELAY.milliseconds)
                    showInfoBanner = false
                }
            },
            onCancel = {
                showConfirmDialog = false
            }
        )
    }
}