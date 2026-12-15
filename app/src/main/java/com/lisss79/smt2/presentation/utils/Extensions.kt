package com.lisss79.smt2.presentation.utils

import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_SEND
import android.net.Uri
import com.lisss79.smt2.presentation.screens.MIME_TYPE_TEXT

fun String.toTxtName() = this.substringBeforeLast('.') + ".txt"

fun Context.shareTextFile(uri: Uri) {
    val shareIntent = Intent().apply {
        action = ACTION_SEND
        putExtra(Intent.EXTRA_STREAM, uri)
        type = MIME_TYPE_TEXT
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(shareIntent, null))
}