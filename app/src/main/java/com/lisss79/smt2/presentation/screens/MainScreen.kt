package com.lisss79.smt2.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lisss79.smt2.R
import com.lisss79.smt2.presentation.models.JobFilter
import com.lisss79.smt2.presentation.models.JobUiState
import com.lisss79.smt2.presentation.models.MainEvent
import com.lisss79.smt2.presentation.models.MainState
import com.lisss79.smt2.presentation.models.SnackbarEvent
import com.lisss79.smt2.presentation.models.TokenRequestDialogMode
import com.lisss79.smt2.presentation.utils.hasDoneSelected
import com.lisss79.smt2.presentation.utils.hasLocal
import com.lisss79.smt2.presentation.utils.hasLocalSelected
import com.lisss79.smt2.presentation.utils.hasSelected
import com.lisss79.smt2.presentation.utils.shareTextFile
import com.lisss79.smt2.presentation.utils.toTxtName
import com.lisss79.smt2.presentation.viewmodels.MainViewModel
import com.lisss79.smt2.presentation.views.JobElement
import com.lisss79.smt2.presentation.views.JobElementAction
import com.lisss79.smt2.presentation.views.MainScreenDrawerMenu
import com.lisss79.smt2.presentation.views.MainScreenDropdownMenu
import com.lisss79.smt2.presentation.views.MainScreenDropdownMenuActions
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

private const val MIME_TYPE_AUDIO = "audio/*"
const val MIME_TYPE_TEXT = "text/plain"
private const val MIME_TYPE_ARCHIVE = "application/zip"
private const val DEFAULT_ARCHIVE_NAME = "downloaded.zip"

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val filteredJobsState by viewModel.filteredJobsState.collectAsStateWithLifecycle()
    val onEvent = viewModel::onEvent

    MainScreenContent(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(8.dp),
        uiState = state,
        filteredJobsState = filteredJobsState,
        uriState = viewModel.transcriptUriState,
        snackbarState = viewModel.snackbarState,
        onEvent = onEvent,
    )
}

@Composable
private fun MainScreenContent(
    modifier: Modifier = Modifier,
    uiState: MainState,
    filteredJobsState: List<JobUiState>,
    uriState: SharedFlow<MainViewModel.TranscriptUri?>,
    snackbarState: SharedFlow<Pair<SnackbarEvent, String?>>,
    onEvent: (MainEvent) -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val selectFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        onEvent(MainEvent.OnFilesPicked(uris))
    }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(MIME_TYPE_TEXT)
    ) { destinationUri ->
        val currentJobId = uiState.currentJobId
        if (destinationUri != null && currentJobId != null) {
            onEvent(MainEvent.SaveToFile(currentJobId, destinationUri))
        }
        onEvent(MainEvent.PutCurrentJobId(null))
    }

    val saveArchiveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(MIME_TYPE_ARCHIVE)
    ) { destinationUri ->
        if (destinationUri != null) {
            onEvent(MainEvent.SaveToArchive(destinationUri))
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val listState = rememberLazyListState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.jobsState.size) {
        if (uiState.jobsState.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(context, uriState) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            uriState.collect { state ->
                state?.uri?.let { transcriptUri ->
                    context.shareTextFile(transcriptUri)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        snackbarState.collect { (event, arg) ->
            val text = event.mapToRes(context, arg)
            if (text.isNotEmpty()) snackbarHostState.showSnackbar(text)
        }
    }

    if (!uiState.isLoading) {
        MainScreenDrawerMenu(
            version = uiState.version,
            drawerState = drawerState,
            scope = scope,
            selectedLanguage = uiState.selectedLanguage,
            selectedModel = uiState.selectedModel,
            selectedDiarization = uiState.selectedDiarization,
            mockServer = uiState.mockServer,
            onEvent = onEvent,
            onDismiss = {
                scope.launch { drawerState.close() }
            }
        ) {
            Scaffold(
                modifier = modifier,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState)
                },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(text = stringResource(R.string.main_screen_header))
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        drawerState.apply {
                                            if (isClosed) open() else close()
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_menu),
                                    contentDescription = null,
                                )
                            }
                        },
                        actions = {
                            SingleChoiceSegmentedButtonRow {
                                val entries = JobFilter.entries
                                entries.forEachIndexed { index, filter ->
                                    SegmentedButton(
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = entries.size
                                        ),
                                        onClick = {
                                            onEvent(MainEvent.FilterChange(filter))
                                        },
                                        selected = filter == uiState.filter,
                                        label = { Text(filter.toName(context)) }
                                    )
                                }
                            }
                            Box {
                                IconButton(onClick = { dropdownMenuExpanded = true }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_dropdown_menu),
                                        contentDescription = null,
                                    )
                                }
                                MainScreenDropdownMenu(
                                    expanded = dropdownMenuExpanded,
                                    isUnselectAvailable = uiState.hasSelected(),
                                    isSendAllAvailable = uiState.hasLocalSelected(),
                                    isDeleteAllAvailable = uiState.hasLocalSelected(),
                                    isLocalAvailable = uiState.hasLocal(),
                                    isDownloadAllSelectedAvailable = uiState.hasDoneSelected(),
                                    onDismiss = {
                                        dropdownMenuExpanded = false
                                    },
                                    onAction = { action ->
                                        dropdownMenuExpanded = false
                                        when (action) {
                                            MainScreenDropdownMenuActions.UNSELECT_ALL -> {
                                                onEvent(MainEvent.UnselectAll)
                                            }

                                            MainScreenDropdownMenuActions.SEND_SELECTED -> {
                                                onEvent(MainEvent.SendSelectedJobs)
                                            }

                                            MainScreenDropdownMenuActions.DELETE_SELECTED -> {
                                                onEvent(MainEvent.DeleteSelectedJobs)
                                            }

                                            MainScreenDropdownMenuActions.SEND_UNSENT -> {
                                                onEvent(MainEvent.SendUnsentJobs)
                                            }

                                            MainScreenDropdownMenuActions.DELETE_UNSENT -> {
                                                onEvent(MainEvent.DeleteUnsentJobs)
                                            }

                                            MainScreenDropdownMenuActions.DOWNLOAD_SELECTED -> {
                                                saveArchiveLauncher.launch(DEFAULT_ARCHIVE_NAME)
                                            }
                                        }
                                    }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            selectFileLauncher.launch(arrayOf(MIME_TYPE_AUDIO))
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                        )
                    }
                }
            ) { padding ->
                PullToRefreshBox(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { onEvent(MainEvent.Update) }
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        state = listState,
                    ) {
                        items(items = filteredJobsState, key = { it.elementId }) { job ->
                            JobElement(
                                modifier = Modifier
                                    .animateItem(),
                                job = job,
                                actualData = uiState.actualData,
                                onAction = {
                                    when (it) {
                                        JobElementAction.SAVE_TRANSCRIPT -> {
                                            onEvent(MainEvent.PutCurrentJobId(job.jobId))
                                            saveFileLauncher.launch(
                                                job.fileName?.toTxtName().orEmpty()
                                            )
                                        }

                                        else -> onEvent(
                                            MainEvent.ActionButtonClicked(job.jobId, it)
                                        )
                                    }
                                }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(70.dp))
                        }
                    }
                }
                if (uiState.showTokenRequest != null) {
                    val showRequest = uiState.showTokenRequest
                    TokenRequestDialog(
                        dialog = showRequest,
                        error = showRequest.authError,
                        activeToken = uiState.activeToken,
                        allTokens = uiState.allTokens,
                        onNewTokenClick = { name, token, isActive ->
                            if (showRequest is TokenRequestDialogMode.NewTokenOnly) {
                                onEvent(MainEvent.ChangeTokenDialogState(null))
                            }
                            onEvent(MainEvent.AddNewToken(name, token, isActive))
                        },
                        onSelectTokenClick = { name ->
                            onEvent(MainEvent.ChangeTokenDialogState(null))
                            onEvent(MainEvent.SelectToken(name))
                        },
                        onDeleteTokenClick = { name ->
                            onEvent(MainEvent.DeleteToken(name))
                        },
                        onCancelClick = {
                            onEvent(MainEvent.ChangeTokenDialogState(null))
                        },
                    )
                }
                if (uiState.showTranscript != null) {
                    val data = uiState.showTranscript
                    FullScreenTranscriptDialog(
                        transcript = uiState.showTranscript.text,
                        onSaveClick = {
                            onEvent(MainEvent.PutCurrentJobId(data.jobId))
                            saveFileLauncher.launch(data.fileName)
                            onEvent(MainEvent.ChangeTranscriptDialogState(null))
                        },
                        onShareClick = {
                            onEvent(
                                MainEvent.ActionButtonClicked(
                                    jobId = data.jobId,
                                    action = JobElementAction.SHARE_TRANSCRIPT
                                )
                            )
                            onEvent(MainEvent.ChangeTranscriptDialogState(null))
                        },
                        onDismiss = { onEvent(MainEvent.ChangeTranscriptDialogState(null)) }
                    )
                }
            }
        }
    } else {
        LoadingScreen(
            modifier = Modifier.fillMaxSize()
        )
    }

}