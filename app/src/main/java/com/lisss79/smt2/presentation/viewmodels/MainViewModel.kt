package com.lisss79.smt2.presentation.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lisss79.smt2.BuildConfig
import com.lisss79.smt2.data.store.EncryptedDataStore
import com.lisss79.smt2.data.store.TokensStore
import com.lisss79.smt2.data.managers.FilesManager
import com.lisss79.smt2.presentation.mappers.toSnackbarEvent
import com.lisss79.smt2.presentation.mappers.toUiState
import com.lisss79.smt2.presentation.models.MainEvent
import com.lisss79.smt2.presentation.models.MainState
import com.lisss79.smt2.presentation.models.SnackbarEvent
import com.lisss79.smt2.presentation.models.TokenRequestDialogMode
import com.lisss79.smt2.presentation.utils.JobUiStateFactory
import com.lisss79.smt2.presentation.utils.addJobsAtStart
import com.lisss79.smt2.presentation.utils.deleteJob
import com.lisss79.smt2.presentation.utils.filterJobs
import com.lisss79.smt2.presentation.utils.getLocalJobsIds
import com.lisss79.smt2.presentation.utils.getSelectedJobsIds
import com.lisss79.smt2.presentation.utils.markJobAsFailedToSent
import com.lisss79.smt2.presentation.utils.markJobAsSent
import com.lisss79.smt2.presentation.utils.markJobAsTranscriptLoading
import com.lisss79.smt2.presentation.utils.markJobInProcess
import com.lisss79.smt2.presentation.utils.markJobsAsTranscriptLoading
import com.lisss79.smt2.presentation.utils.replaceJob
import com.lisss79.smt2.presentation.utils.replaceJobs
import com.lisss79.smt2.presentation.utils.replaceRemoteJobs
import com.lisss79.smt2.presentation.utils.selectAllJobs
import com.lisss79.smt2.presentation.utils.toTxtName
import com.lisss79.smt2.presentation.utils.toggleJobAsSelected
import com.lisss79.smt2.presentation.utils.uniqueUris
import com.lisss79.smt2.presentation.utils.unmarkJobAsTranscriptLoading
import com.lisss79.smt2.presentation.utils.unmarkJobInProcess
import com.lisss79.smt2.presentation.utils.unmarkJobsAsTranscriptLoading
import com.lisss79.smt2.presentation.utils.updateJobConfig
import com.lisss79.smt2.presentation.utils.updateJobWithData
import com.lisss79.smt2.presentation.utils.updateJobWithSendingStatus
import com.lisss79.smt2.presentation.utils.updateShowTranscriptDialog
import com.lisss79.smt2.presentation.utils.updateTokens
import com.lisss79.smt2.presentation.views.JobElementAction
import com.lisss79.smt2sdk.data.file.getAudioFileInfo
import com.lisss79.smt2sdk.domain.model.common.JobConfig
import com.lisss79.smt2sdk.domain.result.Smt2Result
import com.lisss79.smt2sdk.main.Smt2Client
import com.lisss79.smt2sdk.main.Smt2StatusesPollClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.milliseconds

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = getApplication<Application>().applicationContext
    private val jobSendingSemaphore = Semaphore(5)
    private var baseClient = Smt2Client.createMock(context = appContext, scope = viewModelScope)
    private var pollClient = Smt2StatusesPollClient(baseClient)
    private var pollJob: Job? = null
    private val tokensStore = TokensStore(EncryptedDataStore(appContext))
    private val filesManager = FilesManager(appContext)
    private val activeCoroutineJobs = ConcurrentHashMap<String, Job>()


    private val _state = MutableStateFlow(MainState(version = getAppVersion()))


    val state: StateFlow<MainState> = _state.asStateFlow()

    private val _transcriptUriState = MutableSharedFlow<TranscriptUri?>()
    val transcriptUriState: SharedFlow<TranscriptUri?> = _transcriptUriState.asSharedFlow()

    private val _snackbarState: MutableSharedFlow<Pair<SnackbarEvent, String?>> =
        MutableSharedFlow()
    val snackbarState: SharedFlow<Pair<SnackbarEvent, String?>> = _snackbarState.asSharedFlow()

    private var activeJobConfig = JobConfig.default()
    private var mockServer = false

    val filteredJobsState = combine(
        state.map { it.jobsState }.distinctUntilChanged(),
        state.map { it.filter }.distinctUntilChanged(),
    ) { jobs, filter ->
        jobs.filterJobs(filter)
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf()
        )

    init {
        viewModelScope.launch { updateTokensState() }
        createActiveTokenAndServerWatcher()
        createJobConfigWatcher()
        readLocalElementsList()
    }

    private fun getAppVersion(): String {
        val buildDate = Date(BuildConfig.BUILD_TIME)
        val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        return formatter.format(buildDate)
    }

    private fun createActiveTokenAndServerWatcher() {
        viewModelScope.launch {
            val tokenFlow = tokensStore
                .readActiveTokenFlow()
                .distinctUntilChanged()
            val serverModeFlow = tokensStore
                .readServerModeFlow()
                .distinctUntilChanged()

            combine(tokenFlow, serverModeFlow) { token, mock ->
                token to mock
            }
                .collect { (token, mock) ->
                    mockServer = mock ?: true
                    _state.update { state ->
                        state.copy(
                            isLoading = true,
                            mockServer = mockServer,
                        )
                    }
                    initClients(token = token.orEmpty())
                    getAllJobs()
                    createPoll()
                }
        }
    }

    private fun createJobConfigWatcher() {
        viewModelScope.launch {
            tokensStore
                .readJobConfigFlow()
                .distinctUntilChanged()
                .collect { config ->
                    activeJobConfig = config
                    _state.update { it.updateJobConfig(activeJobConfig) }
                }
        }
    }

    private fun showSnackbar(event: SnackbarEvent, arg: String? = null) {
        viewModelScope.launch { _snackbarState.emit(event to arg) }
    }

    private suspend fun updateTokensState() {
        _state.update {
            it.updateTokens(tokensStore)
        }
    }

    private fun initClients(token: String) {
        val client = if (!mockServer) {
            Smt2Client.createClient(context = appContext, token = token)
        } else {
            Smt2Client.createMock(context = appContext, scope = viewModelScope)
        }
        baseClient = client
        pollClient = Smt2StatusesPollClient(client)
    }

    private suspend fun getAllJobs() {
        baseClient.getAllJobs()
            .ifSuccess { jobs ->
                val newRemoteJobs = jobs.map { it.toUiState() }
                _state.update { it.replaceRemoteJobs(newRemoteJobs) }
                _state.update { state ->
                    state.copy(isLoading = false, actualData = true)
                }
                pollClient.addToList(state.value.jobsState.map { it.jobId })
            }
            .ifError { error ->
                _state.update { state ->
                    state.copy(isLoading = false, actualData = false)
                }
                trackError(error)
            }
    }

    private fun deleteJob(jobId: String) {
        _state.update { it.markJobInProcess(jobId) }
        viewModelScope.launch {
            baseClient.deleteJob(jobId)
                .ifSuccess { job ->
                    _state.update { it.replaceJob(newJob = job.toUiState(false)) }
                }
                .ifError { error ->
                    _state.update { it.unmarkJobInProcess(jobId) }
                    trackError(error)
                }
        }
    }

    private fun trackError(error: Smt2Result.Error) {
        viewModelScope.launch {
            when {
                error.isAuthError() -> {
                    val showTokenDialog = shouldShowTokenDialog(true)
                    _state.update { state ->
                        state.copy(
                            isLoading = false,
                            showTokenRequest = showTokenDialog,
                        )
                    }
                }

                else -> {
                    showSnackbar(error.toSnackbarEvent())
                }
            }
        }
    }

    private fun createPoll() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            delay(200.milliseconds)
            pollClient.startPoll().collect { (id, newJobData) ->
                _state.update { it.updateJobWithData(id, newJobData) }
            }
        }
    }

    fun onEvent(event: MainEvent) {
        when (event) {
            is MainEvent.Update -> {
                viewModelScope.launch {
                    _state.update { it.copy(isRefreshing = true) }
                    getAllJobs()
                    createPoll()
                    _state.update { it.copy(isRefreshing = false) }
                }
            }

            is MainEvent.OnFilesPicked -> {
                val uniqueUris = _state.value.uniqueUris(event.uris)
                if (uniqueUris.isNotEmpty()) {
                    filesManager.setReadUriPermission(uniqueUris)
                    addLocalFilesToJobs(uniqueUris)
                }
                val added = uniqueUris.size
                val notAdded = event.uris.size - uniqueUris.size
                val snackbarEvent = when {
                    notAdded > 0 && added > 0 -> SnackbarEvent.FILES_PARTLY_PICKED
                    notAdded == 0 && added == 1 -> SnackbarEvent.FILE_SUCCESSFULLY_PICKED
                    notAdded == 0 && added > 1 -> SnackbarEvent.FILES_SUCCESSFULLY_PICKED
                    else -> SnackbarEvent.FILES_NOT_PICKED
                }
                showSnackbar(snackbarEvent)
            }

            is MainEvent.SaveToFile -> {
                viewModelScope.launch {
                    val transcriptUri = getTranscriptUri(event.jobId) ?: return@launch
                    val result = filesManager.copyFromUriToUri(
                        sourceUri = transcriptUri,
                        destinationUri = event.destinationUri,
                    )
                    showSnackbar(
                        if (result) SnackbarEvent.FILE_SAVE_SUCCESS
                        else SnackbarEvent.FILE_SAVE_ERROR
                    )
                }
            }

            is MainEvent.PutCurrentJobId -> {
                _state.update { it.copy(currentJobId = event.jobId) }
            }

            is MainEvent.SaveToArchive -> {
                viewModelScope.launch {
                    val jobIds = state.value.getSelectedJobsIds()
                    _state.update { it.markJobsAsTranscriptLoading(jobIds) }
                    val transcriptsMap = jobIds.associate { jobId ->
                        val fileName = state.value.getJobById(jobId)?.fileName.orEmpty().toTxtName()
                        val transcriptUri = getTranscriptUri(jobId)
                        if (transcriptUri == null) {
                            _state.update { it.unmarkJobsAsTranscriptLoading(jobIds) }
                            return@launch
                        }
                        transcriptUri to fileName
                    }
                    val result = filesManager.writeToArchive(
                        filesMap = transcriptsMap,
                        archiveUri = event.destinationUri,
                    )
                    _state.update { it.unmarkJobsAsTranscriptLoading(jobIds) }
                    when (result) {
                        FilesManager.ArchiveResult.SUCCESS -> {
                            _state.update { it.selectAllJobs(false) }
                            showSnackbar(SnackbarEvent.FILE_SAVE_SUCCESS)
                        }

                        FilesManager.ArchiveResult.PARTLY_SUCCESS -> {
                            _state.update { it.selectAllJobs(false) }
                            showSnackbar(SnackbarEvent.FILE_SAVE_PARTLY_SUCCESS)
                        }

                        FilesManager.ArchiveResult.FAIL -> {
                            showSnackbar(SnackbarEvent.FILE_SAVE_ERROR)
                        }
                    }
                }
            }

            is MainEvent.ActionButtonClicked -> {
                when (event.action) {
                    JobElementAction.DELETE_JOB -> deleteJob(jobId = event.jobId)
                    JobElementAction.DELETE_FROM_LIST -> deleteJobFromList(jobId = event.jobId)
                    JobElementAction.SEND_FILE -> createTranscriptionJob(jobId = event.jobId)
                    JobElementAction.SHOW_TRANSCRIPT -> showTranscript(jobId = event.jobId)
                    JobElementAction.SHARE_TRANSCRIPT -> shareTranscript(jobId = event.jobId)
                    JobElementAction.SELECT_ELEMENT -> {
                        _state.update { it.toggleJobAsSelected(jobId = event.jobId) }
                    }

                    else -> {}
                }
            }

            is MainEvent.ChangeTokenDialogState -> {
                _state.update { it.copy(showTokenRequest = event.state) }
            }

            is MainEvent.AddNewToken -> {
                viewModelScope.launch {
                    tokensStore.saveToken(event.name, event.token)
                    if (event.isActive) tokensStore.setActiveToken(event.name)
                    showSnackbar(SnackbarEvent.TOKEN_ADDED)
                    updateTokensState()
                }
            }

            is MainEvent.SelectToken -> {
                viewModelScope.launch {
                    tokensStore.setActiveToken(event.name)
                    updateTokensState()
                }
            }

            is MainEvent.DeleteToken -> {
                viewModelScope.launch {
                    tokensStore.deleteToken(event.name)
                    updateTokensState()
                }
            }

            is MainEvent.ChangeTranscriptDialogState -> {
                _state.update { it.copy(showTranscript = event.state) }
            }

            is MainEvent.FilterChange -> {
                _state.update { it.copy(filter = event.filter) }
            }

            is MainEvent.ChangeJobConfig -> {
                viewModelScope.launch {
                    event.language?.let { tokensStore.saveLanguage(it) }
                    event.model?.let { tokensStore.saveModel(it) }
                    event.diarization?.let { tokensStore.saveDiarization(it) }
                }
            }

            is MainEvent.ChangeServerMode -> {
                viewModelScope.launch {
                    tokensStore.saveServerMode(event.mockServer)
                }
            }

            is MainEvent.UnselectAll -> {
                _state.update { it.selectAllJobs(false) }
            }

            is MainEvent.DeleteSelectedJobs -> {
                val jobIds = state.value.getSelectedJobsIds()
                deleteAndCancelLocalJobs(jobIds)
            }

            is MainEvent.DeleteUnsentJobs -> {
                val jobIds = state.value.getLocalJobsIds()
                deleteAndCancelLocalJobs(jobIds)
            }

            is MainEvent.SendSelectedJobs -> {
                val jobIds = state.value.getSelectedJobsIds()
                jobIds.forEach { jobId ->
                    createTranscriptionJob(jobId)
                    _state.update { it.toggleJobAsSelected(jobId, false) }
                }
            }

            is MainEvent.SendUnsentJobs -> {
                val jobIds = state.value.getLocalJobsIds()
                jobIds.forEach { jobId ->
                    createTranscriptionJob(jobId)
                    _state.update { it.toggleJobAsSelected(jobId, false) }
                }
            }
        }
    }

    private fun addLocalFilesToJobs(uris: List<Uri>) {
        val idUris = uris.map { uri -> JobUiStateFactory.generateId() to uri }
        val newPlaceholderJobs = idUris.map { (id, _) ->
            JobUiStateFactory.createPlaceholder(id)
        }
        _state.update { it.addJobsAtStart(newPlaceholderJobs) }

        viewModelScope.launch(Dispatchers.IO) {
            val newJobs = idUris.map { (id, uri) ->
                async {
                    val info = getAudioFileInfo(appContext, uri)
                    JobUiStateFactory.createFromFileInfo(id, info)
                }.also { job ->
                    activeCoroutineJobs[id] = job
                    job.invokeOnCompletion { activeCoroutineJobs.remove(id) }
                }
            }.mapNotNull { deferred ->
                runCatching { deferred.await() }.getOrNull()
            }

            _state.update { it.replaceJobs(newJobs) }
            updateLocalElementsList()
        }
    }

    private fun deleteAndCancelLocalJobs(jobIds: List<String>) {
        jobIds.forEach { jobId ->
            val job = activeCoroutineJobs[jobId]
            job?.cancel()
            activeCoroutineJobs.remove(jobId)
            deleteJobFromList(jobId)
        }
    }

    private fun updateLocalElementsList() {
        viewModelScope.launch {
            val localJobsUris = _state.value.jobsState
                .filter { it.isLocal() }
                .map { it.fileStatus.info.uri.toString() }
                .filter { it.isNotBlank() }
            tokensStore.savePickedFilesUris(localJobsUris)
        }
    }

    private fun readLocalElementsList() {
        viewModelScope.launch {
            val savedJobsUrisList = tokensStore
                .readPickedFilesUris()
                .filter { it.isNotBlank() }
                .map(Uri::parse)
            addLocalFilesToJobs(savedJobsUrisList)
        }
    }

    private fun showTranscript(jobId: String) {
        viewModelScope.launch {
            try {
                _state.update { it.markJobAsTranscriptLoading(jobId) }
                val uri = getTranscriptUri(jobId) ?: return@launch
                val transcript = appContext.contentResolver.openInputStream(uri).use { stream ->
                    stream?.bufferedReader()?.use { it.readText() }
                }
                _state.update { it.updateShowTranscriptDialog(jobId, transcript) }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _state.update { it.unmarkJobAsTranscriptLoading(jobId) }
            }
        }
    }

    private fun shareTranscript(jobId: String) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }
                val uri = getTranscriptUri(jobId) ?: return@launch
                val textFileName =
                    _state.value.getJobById(jobId)?.fileName?.toTxtName().orEmpty()
                val shareableUri = filesManager.createShareableCopy(
                    sourceUri = uri,
                    fileName = textFileName,
                    onErrorCallback = { showSnackbar(SnackbarEvent.FILE_PREPARATION_ERROR) }
                ) ?: return@launch
                _state.update { it.copy(isLoading = false) }
                _transcriptUriState.emit(
                    TranscriptUri(
                        uri = shareableUri,
                        fileName = textFileName,
                    )
                )
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun getTranscriptUri(jobId: String): Uri? {
        filesManager.checkForDownloadedTranscript(jobId)?.let { return it }
        var uri: Uri? = null

        baseClient.getTranscript(jobId)
            .ifSuccess { transcript ->
                uri = filesManager.writeToFile(transcript.toText(), jobId)
            }
            .ifError { error ->
                trackError(error)
            }
        return uri
    }

    private fun createTranscriptionJob(jobId: String) {
        val fileInfo = _state.value.getFileInfoById(jobId) ?: return

        _state.update { it.updateJobWithSendingStatus(jobId, 0) }
        viewModelScope.launch {
            jobSendingSemaphore.withPermit {
                launch {
                    baseClient.createTranscriptionJob(
                        uri = fileInfo.uri,
                        config = activeJobConfig,
                        onProgress = { percent ->
                            _state.update { it.updateJobWithSendingStatus(jobId, percent) }
                        },
                    )
                        .ifSuccess { newJobId ->
                            _state.update { it.markJobAsSent(jobId, newJobId) }
                            pollClient.addToList(newJobId)
                            showSnackbar(SnackbarEvent.FILE_SENT_SUCCESS, fileInfo.displayName)
                            tokensStore.deleteFromPickedFiles(fileInfo.uri.toString())
                        }
                        .ifError { error ->
                            _state.update {
                                it.markJobAsFailedToSent(jobId, error)
                            }
                            trackError(error)
                        }
                }.also { job ->
                    activeCoroutineJobs[jobId] = job
                    job.invokeOnCompletion { activeCoroutineJobs.remove(jobId) }
                }
            }
        }
    }

    private fun deleteJobFromList(jobId: String) {
        _state.update { it.deleteJob(jobId) }
        updateLocalElementsList()
    }

    private suspend fun shouldShowTokenDialog(authError: Boolean): TokenRequestDialogMode? {
        val noTokens = tokensStore.isClear()
        val noActiveToken = !tokensStore.activeTokenExist()
        return when {
            noTokens -> TokenRequestDialogMode.NewTokenOnly(authError)
            noActiveToken || authError -> TokenRequestDialogMode.SelectToken(authError)
            else -> null
        }
    }

    data class TranscriptUri(
        val uri: Uri?,
        val fileName: String,
    )
}