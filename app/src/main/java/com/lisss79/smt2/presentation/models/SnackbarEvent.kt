package com.lisss79.smt2.presentation.models

import android.content.Context
import com.lisss79.smt2.R

enum class SnackbarEvent {
    TRANSCRIPT_GETTING_SUCCESS, TRANSCRIPT_GETTING_ERROR,
    FILE_SAVE_SUCCESS, FILE_SAVE_PARTLY_SUCCESS, FILE_SAVE_ERROR, FILE_PREPARATION_ERROR,
    AUTH_ERROR,
    TOKEN_DELETED, TOKEN_ADDED,
    NO_INTERNET_CONNECTION, SERVER_NOT_RESPONSE, INTERNAL_SERVER_ERROR,
    JOB_NOT_FOUND, INVALID_AUDIO_FORMAT,
    CANT_CREATE_TRANSCRIPTION_FILE,
    FILE_SENT_SUCCESS,
    FILE_NOT_FOUND,
    FILE_SUCCESSFULLY_PICKED, FILES_SUCCESSFULLY_PICKED, FILES_PARTLY_PICKED, FILES_NOT_PICKED,
    OTHER_ERROR;


    fun mapToRes(context: Context, arg: String?): String = context.getString(
        when (this) {
            TRANSCRIPT_GETTING_SUCCESS -> R.string.snackbar_transcript_getting_success
            TRANSCRIPT_GETTING_ERROR -> R.string.snackbar_transcript_getting_error
            FILE_SAVE_SUCCESS -> R.string.snackbar_file_save_success
            FILE_SAVE_PARTLY_SUCCESS -> R.string.snackbar_file_save_partly_success
            FILE_SAVE_ERROR -> R.string.snackbar_file_save_error
            FILE_PREPARATION_ERROR -> R.string.snackbar_file_preparation_error
            FILE_SENT_SUCCESS -> R.string.snackbar_file_send_success
            AUTH_ERROR -> R.string.snackbar_auth_error
            TOKEN_ADDED -> R.string.snackbar_token_added
            TOKEN_DELETED -> R.string.snackbar_token_deleted
            NO_INTERNET_CONNECTION -> R.string.snackbar_no_internet_connection
            SERVER_NOT_RESPONSE -> R.string.snackbar_server_not_response
            INTERNAL_SERVER_ERROR -> R.string.snackbar_internal_server_error
            JOB_NOT_FOUND -> R.string.snackbar_job_not_found
            INVALID_AUDIO_FORMAT -> R.string.snackbar_invalid_audio_format
            CANT_CREATE_TRANSCRIPTION_FILE -> R.string.snackbar_cant_create_transcription_file
            FILE_NOT_FOUND -> R.string.snackbar_file_not_found
            FILE_SUCCESSFULLY_PICKED -> R.string.snackbar_file_succesfully_picked
            FILES_SUCCESSFULLY_PICKED -> R.string.snackbar_files_succesfully_picked
            FILES_PARTLY_PICKED -> R.string.snackbar_files_partly_picked
            FILES_NOT_PICKED -> R.string.snackbar_files_not_picked
            else -> R.string.snackbar_other_error

        }, arg
    )
}