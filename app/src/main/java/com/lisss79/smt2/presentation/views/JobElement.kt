package com.lisss79.smt2.presentation.views

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lisss79.smt2.R
import com.lisss79.smt2.presentation.mappers.toUi
import com.lisss79.smt2.presentation.models.FileStatus
import com.lisss79.smt2.presentation.models.JobUiState
import com.lisss79.smt2sdk.domain.model.response.JobStatus

@Composable
fun JobElement(
    modifier: Modifier = Modifier,
    localColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    remoteColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    job: JobUiState,
    actualData: Boolean,
    onAction: (JobElementAction) -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(CardDefaults.shape)
            .clickable { onAction(JobElementAction.SELECT_ELEMENT) }
            .then(
                if (!actualData) Modifier
                    .blur(1.5.dp)
                    .alpha(0.5f) else Modifier
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (job.isLocal()) localColor else remoteColor
        ),
        border = if (job.isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null
    ) {
        if (job.fileStatus is FileStatus.Processing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shimmer(backgroundColor = localColor)
            )
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val language = job.language
                    if (language != null) {
                        Icon(
                            modifier = Modifier,
                            painter = painterResource(R.drawable.ic_audio),
                            contentDescription = null,
                        )
                        Text(
                            modifier = Modifier,
                            text = language.name,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    } else {
                        Icon(
                            modifier = Modifier,
                            painter = painterResource(R.drawable.ic_audio),
                            contentDescription = null,
                        )
                    }

                }
                Column(
                    modifier = Modifier.weight(4.5f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = job.fileName
                            ?: stringResource(R.string.element_unknown_name),
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = job.createdAt?.toUi()
                            ?: stringResource(R.string.element_unknown_date),
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(4.5f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.weight(1.5f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            modifier = Modifier.weight(2f),
                            text = job.duration?.toUi()
                                ?: stringResource(R.string.element_unknown_duration),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            modifier = Modifier.weight(3f),
                            text = job.displayStatus(),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    ButtonsZone(
                        modifier = Modifier.weight(2f),
                        jobStatus = job.jobStatus,
                        fileStatus = job.fileStatus,
                        inProcess = job.inProcess,
                        isTranscriptLoading = job.isTranscriptLoading,
                        onAction = { if (actualData) onAction(it) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ButtonsZone(
    modifier: Modifier = Modifier,
    jobStatus: JobStatus,
    fileStatus: FileStatus,
    inProcess: Boolean,
    isTranscriptLoading: Boolean,
    onAction: (JobElementAction) -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        when {
            inProcess -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                )
            }

            jobStatus == JobStatus.DONE -> {
                JobDoneButtons(
                    isTranscriptLoading = isTranscriptLoading
                ) { onAction(it) }
            }

            jobStatus == JobStatus.RUNNING -> {
                LinearProgressIndicator(
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }

            jobStatus == JobStatus.REJECTED -> {
                IconButtonWithText(
                    title = stringResource(R.string.button_delete),
                    painter = painterResource(R.drawable.ic_delete),
                    onClick = { onAction(JobElementAction.DELETE_JOB) },
                )
            }

            else -> {
                when (fileStatus) {
                    is FileStatus.Selected,
                    is FileStatus.ErrorSending -> {
                        StandardIconButton(
                            painter = painterResource(R.drawable.ic_delete),
                            onClick = { onAction(JobElementAction.DELETE_FROM_LIST) },
                        )
                        StandardIconButton(
                            painter = painterResource(R.drawable.ic_send),
                            onClick = { onAction(JobElementAction.SEND_FILE) },
                        )
                    }

                    is FileStatus.Sending -> {
                        LinearWavyProgressIndicator(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            progress = { fileStatus.percent.toFloat() / 100f },
                        )
                    }

                    is FileStatus.WrongFormat,
                    is FileStatus.NotFound -> {
                        StandardIconButton(
                            painter = painterResource(R.drawable.ic_delete),
                            onClick = { onAction(JobElementAction.DELETE_FROM_LIST) }
                        )
                    }

                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun JobDoneButtons(
    isTranscriptLoading: Boolean,
    onClick: (JobElementAction) -> Unit
) {
    AnimatedContent(
        targetState = isTranscriptLoading,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "TranscriptLoadingState"
    ) { isLoading ->
        if (isLoading) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                )
            }
        } else {
            StandardIconButton(
                painter = painterResource(R.drawable.ic_transcript),
                onClick = { onClick(JobElementAction.SHOW_TRANSCRIPT) }
            )
        }
    }
    StandardIconButton(
        painter = painterResource(R.drawable.ic_save),
        onClick = { onClick(JobElementAction.SAVE_TRANSCRIPT) }
    )
    StandardIconButton(
        painter = painterResource(R.drawable.ic_share),
        onClick = { onClick(JobElementAction.SHARE_TRANSCRIPT) }
    )
}

@Composable
fun StandardIconButton(
    modifier: Modifier = Modifier,
    painter: Painter,
    onClick: () -> Unit,
) {
    IconButton(
        modifier = modifier.size(48.dp),
        onClick = onClick,
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
        )
    }
}

@Composable
private fun IconButtonWithText(
    title: String,
    painter: Painter,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painter,
            contentDescription = null,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

enum class JobElementAction {
    DELETE_JOB, DELETE_FROM_LIST,
    SHOW_TRANSCRIPT, SAVE_TRANSCRIPT, SHARE_TRANSCRIPT,
    SEND_FILE,
    SELECT_ELEMENT,
}