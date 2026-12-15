package com.lisss79.smt2.data.managers

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.BufferedOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.collections.iterator

class FilesManager(val appContext: Context) {
    private val contentResolver = appContext.contentResolver
    private val cacheDir = appContext.cacheDir
    private val providerAuthority = "${appContext.packageName}.fileprovider"

    fun writeToFile(text: String, jobId: String): Uri? {
        return runCatching {
            val subDir = File(cacheDir, "smt2")
            if (!subDir.exists() && !subDir.mkdirs()) return null
            val file = File(subDir, "$jobId.txt")
            file.writeText(text)
            FileProvider.getUriForFile(
                appContext, providerAuthority, file
            )
        }.getOrElse {
            it.printStackTrace()
            null
        }
    }

    fun checkForDownloadedTranscript(jobId: String): Uri? {
        val file = File("${cacheDir}/smt2/$jobId.txt")
        return if (file.exists()) {
            FileProvider.getUriForFile(
                appContext, providerAuthority, file
            )
        } else null
    }

    fun copyFromUriToUri(sourceUri: Uri, destinationUri: Uri): Boolean {
        return try {
            val resolver = appContext.contentResolver
            resolver.openInputStream(sourceUri)?.use { inputStream ->
                resolver.openOutputStream(destinationUri, "wt")?.use { outputStream ->
                    inputStream.copyTo(outputStream)
                    true
                }
            } ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun createShareableCopy(
        sourceUri: Uri,
        fileName: String,
        onErrorCallback: () -> Unit
    ): Uri? {
        return try {
            val shareDir = File(appContext.cacheDir, "shared").apply { mkdirs() }
            val copyFile = File(shareDir, fileName)

            appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                copyFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            FileProvider.getUriForFile(
                appContext, providerAuthority, copyFile
            )
        } catch (e: Exception) {
            e.printStackTrace()
            onErrorCallback()
            null
        }
    }

    fun writeToArchive(filesMap: Map<Uri, String>, archiveUri: Uri): ArchiveResult {
        var partlyError = false
        return runCatching {
            val outputStream =
                contentResolver.openOutputStream(archiveUri) ?: return ArchiveResult.FAIL

            ZipOutputStream(BufferedOutputStream(outputStream)).use { zipOut ->
                for ((fileUri, entryName) in filesMap) {
                    try {
                        contentResolver.openInputStream(fileUri)!!.use { origin ->
                            zipOut.putNextEntry(ZipEntry(entryName))
                            try {
                                origin.copyTo(zipOut)
                            } finally {
                                zipOut.closeEntry()
                            }
                        }
                    } catch (e: Exception) {
                        partlyError = true
                    }
                }
            }
            if (partlyError) ArchiveResult.PARTLY_SUCCESS else ArchiveResult.SUCCESS
        }.getOrDefault(ArchiveResult.FAIL)
    }

    fun setReadUriPermission(uris: List<Uri>) {
        val readFlag: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
        uris.forEach { uri ->
            appContext.contentResolver.takePersistableUriPermission(uri, readFlag)
        }
    }

    enum class ArchiveResult {
        SUCCESS, FAIL, PARTLY_SUCCESS
    }
}