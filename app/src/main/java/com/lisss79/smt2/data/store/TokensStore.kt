package com.lisss79.smt2.data.store

import com.lisss79.smt2sdk.domain.model.common.Diarization
import com.lisss79.smt2sdk.domain.model.common.JobConfig
import com.lisss79.smt2sdk.domain.model.common.LanguageType
import com.lisss79.smt2sdk.domain.model.common.Model
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

private const val TOKENS_KEY = "TOKENS_KEY"
private const val ACTIVE_TOKEN_KEY = "ACTIVE_TOKEN_KEY"
private const val LANGUAGE_KEY = "LANGUAGE_KEY"
private const val MODEL_KEY = "MODEL_KEY"
private const val DIARIZATION_KEY = "DIARIZATION_KEY"
private const val SERVER_MODE_KEY = "SERVER_KEY"
private const val PICKED_FILES_URIS_KEY = "PICKED_FILES_URIS_KEY"


class TokensStore(val encryptedDataStore: EncryptedDataStore) {

    suspend fun readTokensNames() = readTokens()?.map { it.key } ?: listOf()

    suspend fun readTokens() = encryptedDataStore.readDecryptedMap(TOKENS_KEY)

    suspend fun saveTokens(tokens: Map<String, String>) {
        encryptedDataStore.saveEncryptedMap(TOKENS_KEY, tokens)
    }

    suspend fun deleteToken(token: String) {
        val tokens = readTokens() ?: mapOf()
        val newTokens = buildMap {
            putAll(tokens)
            remove(token)
        }
        saveTokens(newTokens)
    }

    suspend fun isClear(): Boolean {
        val tokens = readTokens()
        return tokens.isNullOrEmpty()
    }

    suspend fun readTokenByName(name: String): String? {
        val tokens = readTokens()
        return tokens?.get(name)
    }

    suspend fun saveToken(name: String, token: String) {
        val tokens = readTokens() ?: mapOf()
        val newTokens = buildMap {
            put(name, token)
            putAll(tokens)
        }
        saveTokens(newTokens)
    }

    suspend fun readActiveTokenName() = encryptedDataStore.readString(ACTIVE_TOKEN_KEY)

    suspend fun activeTokenExist() = readTokensNames().contains(readActiveTokenName())

    suspend fun readActiveToken(): String? {
        val name = readActiveTokenName()
        val tokens = readTokens()
        return if (name != null && tokens != null) tokens[name]
        else null
    }

    fun readActiveTokenFlow(): Flow<String?> {
        val activeTokenNameFlow = encryptedDataStore.readStringFlow(ACTIVE_TOKEN_KEY)
        return activeTokenNameFlow
            .map { name ->
                val tokens = readTokens()
                if (name != null && tokens != null) tokens[name] else null
            }
    }

    suspend fun setActiveToken(name: String) {
        encryptedDataStore.saveString(ACTIVE_TOKEN_KEY, name)
    }

    suspend fun clearTokens() {
        encryptedDataStore.remove(TOKENS_KEY)
        encryptedDataStore.remove(ACTIVE_TOKEN_KEY)
    }

    suspend fun setInitialToken(
        name: String,
        token: String,
        clear: Boolean = true
    ) {
        if (clear) clearTokens()
        saveToken(name, token)
        setActiveToken(name)
    }

    suspend fun saveLanguage(language: LanguageType) {
        val rawLanguage = language.toText()
        encryptedDataStore.saveString(LANGUAGE_KEY, rawLanguage)
    }

    suspend fun saveModel(model: Model) {
        val rawModel = model.toText()
        encryptedDataStore.saveString(MODEL_KEY, rawModel)
    }

    suspend fun saveDiarization(diarization: Diarization) {
        val rawDiarization = diarization.toText()
        encryptedDataStore.saveString(DIARIZATION_KEY, rawDiarization)
    }

    suspend fun saveServerMode(mock: Boolean) {
        encryptedDataStore.saveBoolean(SERVER_MODE_KEY, mock)
    }

    suspend fun savePickedFilesUris(uris: List<String>) {
        encryptedDataStore.saveListString(PICKED_FILES_URIS_KEY, uris)
    }

    suspend fun readPickedFilesUris(): List<String> {
        return encryptedDataStore.readListString(PICKED_FILES_URIS_KEY) ?: listOf()
    }

    suspend fun deleteFromPickedFiles(uri: String) {
        encryptedDataStore.deleteFromListString(PICKED_FILES_URIS_KEY, uri)
        /*
        val currentValue = readPickedFilesUris().toMutableList()
        currentValue.remove(uri)
        savePickedFilesUris(currentValue)

         */
    }

    fun readJobConfigFlow(): Flow<JobConfig> {
        val keys = listOf(LANGUAGE_KEY, MODEL_KEY, DIARIZATION_KEY)
        return combine(
            keys.map { encryptedDataStore.readStringFlow(it) }
        ) { params ->
            val languageText = params[0]
            val modelText = params[1]
            val diarizationText = params[2]
            val language = LanguageType.fromText(languageText)
            val model = Model.fromText(modelText)
            val diarization = Diarization.fromText(diarizationText)
            JobConfig.Builder()
                .language(language)
                .model(model)
                .diarization(diarization)
                .build()
        }
    }

    fun readServerModeFlow(): Flow<Boolean?> =
        encryptedDataStore.readBooleanFlow(SERVER_MODE_KEY)

    suspend fun clearPickedFilesUris() {
        encryptedDataStore.remove(PICKED_FILES_URIS_KEY)
    }
}