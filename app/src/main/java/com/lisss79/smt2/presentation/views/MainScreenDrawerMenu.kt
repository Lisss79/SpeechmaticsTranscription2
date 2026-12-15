package com.lisss79.smt2.presentation.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lisss79.smt2.R
import com.lisss79.smt2.presentation.mappers.toDisplayName
import com.lisss79.smt2.presentation.models.MainEvent
import com.lisss79.smt2.presentation.models.TokenRequestDialogMode
import com.lisss79.smt2.presentation.screens.SelectionBottomSheet
import com.lisss79.smt2sdk.domain.model.common.Diarization
import com.lisss79.smt2sdk.domain.model.common.LanguageType
import com.lisss79.smt2sdk.domain.model.common.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val DELAY_BEFORE_UPDATE = 400L

@Composable
fun MainScreenDrawerMenu(
    modifier: Modifier = Modifier,
    version: String,
    selectedLanguage: LanguageType,
    selectedModel: Model,
    selectedDiarization: Diarization,
    mockServer: Boolean,
    drawerState: DrawerState,
    scope: CoroutineScope,
    onEvent: (MainEvent) -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var showSelectionBottomSheet by remember {
        mutableStateOf<ShowSelectionBottomSheet?>(null)
    }
    var realServerState by remember { mutableStateOf(!mockServer) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = modifier
                    .systemBarsPadding()
                    .fillMaxWidth(0.85f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.drawer_menu_main_header),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    HorizontalDivider()
                    Text(
                        text = stringResource(R.string.drawer_menu_header_auth),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = stringResource(R.string.drawer_menu_item_select_token),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onEvent(
                                MainEvent.ChangeTokenDialogState(
                                    TokenRequestDialogMode.SelectToken(false)
                                )
                            )
                        }
                    )
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = stringResource(R.string.drawer_menu_item_add_token),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onEvent(
                                MainEvent.ChangeTokenDialogState(
                                    TokenRequestDialogMode.NewTokenOnly(false)
                                )
                            )
                        }
                    )
                    HorizontalDivider()
                    Text(
                        text = stringResource(R.string.drawer_menu_header_setting),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                    SettingsItem(
                        text = stringResource(R.string.drawer_menu_item_language),
                        value = selectedLanguage.toDisplayName(context),
                        onClick = {
                            showSelectionBottomSheet = ShowSelectionBottomSheet.LANGUAGE
                        }
                    )
                    SettingsItem(
                        text = stringResource(R.string.drawer_menu_item_model),
                        value = selectedModel.toDisplayName(context),
                        onClick = {
                            showSelectionBottomSheet = ShowSelectionBottomSheet.MODEL
                        }
                    )
                    SettingsItem(
                        text = stringResource(R.string.drawer_menu_item_diarization),
                        value = selectedDiarization.toDisplayName(context),
                        onClick = {
                            showSelectionBottomSheet = ShowSelectionBottomSheet.DIARIZATION
                        }
                    )
                    HorizontalDivider()
                    NavigationDrawerItem(
                        modifier = modifier,
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.drawer_menu_item_real_server),
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Switch(
                                    modifier = Modifier.size(16.dp),
                                    checked = realServerState,
                                    onCheckedChange = null,
                                    thumbContent = {
                                        if (realServerState) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_check),
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    },
                                )
                            }
                        },
                        selected = false,
                        onClick = {
                            scope.launch {
                                realServerState = realServerState.not()
                                delay(DELAY_BEFORE_UPDATE.milliseconds)
                                onDismiss()
                                onEvent(MainEvent.ChangeServerMode(mockServer.not()))
                            }
                        },
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Speechmatics Transcription 2\nVersion $version",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        },
    ) {
        content()
        when (showSelectionBottomSheet) {
            ShowSelectionBottomSheet.MODEL -> {
                SelectionBottomSheet(
                    items = Model.entries.toList(),
                    showBottomSheet = true,
                    selectedItem = selectedModel,
                    nameProducer = { it.toDisplayName(context) },
                    onItemSelected = {
                        onEvent(MainEvent.ChangeJobConfig(model = it))
                        showSelectionBottomSheet = null
                    },
                    onDismiss = { showSelectionBottomSheet = null }
                )
            }

            ShowSelectionBottomSheet.LANGUAGE -> {
                SelectionBottomSheet(
                    items = LanguageType.entries.toList(),
                    showBottomSheet = true,
                    selectedItem = selectedLanguage,
                    nameProducer = { it.toDisplayName(context) },
                    onItemSelected = {
                        onEvent(MainEvent.ChangeJobConfig(language = it))
                        showSelectionBottomSheet = null
                    },
                    onDismiss = { showSelectionBottomSheet = null }
                )
            }

            ShowSelectionBottomSheet.DIARIZATION -> {
                SelectionBottomSheet(
                    items = Diarization.entries.toList(),
                    showBottomSheet = true,
                    selectedItem = selectedDiarization,
                    nameProducer = { it.toDisplayName(context) },
                    onItemSelected = {
                        onEvent(MainEvent.ChangeJobConfig(diarization = it))
                        showSelectionBottomSheet = null
                    },
                    onDismiss = { showSelectionBottomSheet = null }
                )
            }

            else -> {}
        }
    }
}

@Composable
private fun SettingsItem(
    modifier: Modifier = Modifier,
    text: String,
    value: String,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        modifier = modifier,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    modifier = Modifier.padding(end = 8.dp),
                    color = MaterialTheme.colorScheme.outline,
                )
                Icon(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        selected = false,
        onClick = onClick,
    )
}

private enum class ShowSelectionBottomSheet {
    LANGUAGE, MODEL, DIARIZATION;
}