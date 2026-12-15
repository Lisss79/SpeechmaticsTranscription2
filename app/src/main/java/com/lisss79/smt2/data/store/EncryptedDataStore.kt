package com.lisss79.smt2.data.store

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.google.crypto.tink.integration.android.AndroidKeystoreKmsClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private const val STRING_SEPARATOR = " "

class EncryptedDataStore(context: Context) {

    // ─── DataStore ──────────────────────────────────────────────
    private val dataStore: DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = {
                context.preferencesDataStoreFile("encrypted_prefs")
            }
        )

    // ─── Tink AEAD ─────────────────────────────────────────────
    private val aead: Aead

    init {
        // 1. Регистрируем AEAD-примитивы Tink
        AeadConfig.register()

        // 2. Создаём / загружаем keyset, защищённый мастер-ключом
        //    из Android Keystore (AES-256-GCM)
        val keysetHandle = AndroidKeysetManager.Builder()
            .withSharedPref(
                context.applicationContext,
                TINK_KEYSET_NAME,
                TINK_PREF_FILE
            )
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(
                AndroidKeystoreKmsClient.PREFIX + MASTER_KEY_ALIAS
            )
            .build()
            .keysetHandle

        // 3. Получаем примитив AEAD
        aead = keysetHandle.getPrimitive(Aead::class.java)
    }

    // ─── Public API ─────────────────────────────────────────────

    /**
     * Шифрует [value] и сохраняет в DataStore по ключу [key].
     */
    suspend fun save(key: String, value: String) {
        val encrypted: ByteArray = aead.encrypt(
            value.toByteArray(Charsets.UTF_8),
            /* associatedData = */ key.toByteArray(Charsets.UTF_8)
        )
        val encoded = Base64.encodeToString(encrypted, Base64.NO_WRAP)

        dataStore.edit { prefs ->
            prefs[stringPreferencesKey(key)] = encoded
        }
    }

    suspend fun saveEncryptedMap(key: String, map: Map<String, String>) {
        val value = Json.encodeToString(map)
        val encrypted: ByteArray = aead.encrypt(
            value.toByteArray(Charsets.UTF_8),
            /* associatedData = */ key.toByteArray(Charsets.UTF_8)
        )
        val encoded = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        saveString(key, encoded)
    }

    suspend fun saveListString(key: String, values: List<String>) {
        dataStore.edit { prefs ->
            val savedValue = values.joinToString(STRING_SEPARATOR)
            prefs[stringPreferencesKey(key)] = savedValue
        }
    }

    suspend fun saveString(key: String, value: String) {
        dataStore.edit { prefs ->
            prefs[stringPreferencesKey(key)] = value
        }
    }

    suspend fun saveBoolean(key: String, value: Boolean) {
        dataStore.edit { prefs ->
            prefs[booleanPreferencesKey(key)] = value
        }
    }

    suspend fun deleteFromListString(key: String, value: String) {
        dataStore.updateData {
            it.toMutablePreferences().also { prefs ->
                val prefKey = stringPreferencesKey(key)
                val currentList = prefs[prefKey]?.split(STRING_SEPARATOR) ?: listOf()
                val updatedList = currentList - value
                if (updatedList.isEmpty()) {
                    prefs.remove(prefKey)
                } else {
                    prefs[prefKey] = updatedList.joinToString(STRING_SEPARATOR)
                }
            }
        }
    }

    /**
     * Читает и дешифрует строку по ключу [key].
     * Возвращает `null`, если ключ не найден.
     * Бросает [SecurityException], если данные повреждены / подменены.
     */
    suspend fun read(key: String): String? {
        val encoded = dataStore.data
            .map { it[stringPreferencesKey(key)] }
            .first()
            ?: return null

        val encrypted = Base64.decode(encoded, Base64.NO_WRAP)
        val decrypted = aead.decrypt(
            encrypted,
            /* associatedData = */ key.toByteArray(Charsets.UTF_8)
        )
        return String(decrypted, Charsets.UTF_8)
    }

    suspend fun readDecryptedMap(key: String): Map<String, String>? {
        val encoded = readString(key) ?: return null

        val encrypted = Base64.decode(encoded, Base64.NO_WRAP)
        val decrypted = aead.decrypt(
            encrypted,
            /* associatedData = */ key.toByteArray(Charsets.UTF_8)
        )
        val value = String(decrypted, Charsets.UTF_8)
        val list = Json.decodeFromString<Map<String, String>>(value)
        return list
    }

    suspend fun readListString(key: String): List<String>? {
        val value = dataStore.data
            .map { it[stringPreferencesKey(key)] }
            .first()
        return value?.split(STRING_SEPARATOR)
    }

    suspend fun readString(key: String): String? {
        val value = dataStore.data
            .map { it[stringPreferencesKey(key)] }
            .first()
        return value
    }

    fun readStringFlow(key: String) =
        dataStore.data.map { it[stringPreferencesKey(key)] }

    suspend fun readBoolean(key: String): Boolean? {
        val value = dataStore.data
            .map { it[booleanPreferencesKey(key)] }
            .first()
        return value
    }

    fun readBooleanFlow(key: String) =
        dataStore.data.map { it[booleanPreferencesKey(key)] }

    /**
     * Удаляет записи по ключу.
     */
    suspend fun remove(key: String) {
        dataStore.edit { prefs ->
            prefs.remove(stringPreferencesKey(key))
        }
    }

    /**
     * Проверяет записи по ключу.
     */
    suspend fun contain(key: String): Boolean {
        return dataStore.data
            .map { it.contains(stringPreferencesKey(key)) }
            .first()
    }

    // ─── Constants ──────────────────────────────────────────────
    private companion object {
        const val TINK_KEYSET_NAME = "enc_datastore_keyset"
        const val TINK_PREF_FILE = "enc_datastore_tink_prefs"
        const val MASTER_KEY_ALIAS = "enc_datastore_master_key"
    }
}