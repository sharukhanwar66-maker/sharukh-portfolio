package com.sharukh.jarvis.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.jarvisDataStore by preferencesDataStore(name = "jarvis_settings")

class SettingsRepository(context: Context) {
    private val dataStore = context.jarvisDataStore

    val settings: Flow<AppSettings> = dataStore.data.map { preferences ->
        AppSettings(
            endpoint = preferences[ENDPOINT].orEmpty(),
            model = preferences[MODEL].orEmpty(),
            language = AssistantLanguage.entries.firstOrNull {
                it.name == preferences[LANGUAGE]
            } ?: AssistantLanguage.ENGLISH,
            voiceOutput = preferences[VOICE_OUTPUT] ?: true,
            speechRate = preferences[SPEECH_RATE] ?: 1f,
            speechVolume = preferences[SPEECH_VOLUME] ?: 1f,
            darkTheme = preferences[DARK_THEME] ?: true,
            saveHistory = preferences[SAVE_HISTORY] ?: true,
            conversationJson = preferences[CONVERSATION].orEmpty()
        )
    }

    suspend fun updateEndpoint(value: String) = dataStore.edit { it[ENDPOINT] = value }
    suspend fun updateModel(value: String) = dataStore.edit { it[MODEL] = value }
    suspend fun updateLanguage(value: AssistantLanguage) =
        dataStore.edit { it[LANGUAGE] = value.name }

    suspend fun updateVoiceOutput(value: Boolean) =
        dataStore.edit { it[VOICE_OUTPUT] = value }

    suspend fun updateSpeechRate(value: Float) = dataStore.edit { it[SPEECH_RATE] = value }
    suspend fun updateSpeechVolume(value: Float) =
        dataStore.edit { it[SPEECH_VOLUME] = value }

    suspend fun updateDarkTheme(value: Boolean) = dataStore.edit { it[DARK_THEME] = value }
    suspend fun updateSaveHistory(value: Boolean) = dataStore.edit {
        it[SAVE_HISTORY] = value
        if (!value) it.remove(CONVERSATION)
    }

    suspend fun saveConversation(messages: List<ChatMessage>) = dataStore.edit { preferences ->
        if (preferences[SAVE_HISTORY] != false) {
            preferences[CONVERSATION] = encodeConversation(messages)
        }
    }

    suspend fun clearConversation() = dataStore.edit { it.remove(CONVERSATION) }

    companion object {
        fun decodeConversation(json: String): List<ChatMessage> {
            if (json.isBlank()) return emptyList()
            return runCatching {
                val array = JSONArray(json)
                buildList {
                    for (index in 0 until array.length()) {
                        val item = array.getJSONObject(index)
                        val role = item.optString("role")
                        val text = item.optString("text")
                        if ((role == "user" || role == "assistant") && text.isNotBlank()) {
                            add(
                                ChatMessage(
                                    role = role,
                                    text = text,
                                    timestamp = item.optLong("timestamp")
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }

        private fun encodeConversation(messages: List<ChatMessage>): String {
            val array = JSONArray()
            messages.forEach { message ->
                array.put(
                    JSONObject()
                        .put("role", message.role)
                        .put("text", message.text)
                        .put("timestamp", message.timestamp)
                )
            }
            return array.toString()
        }

        private val ENDPOINT = stringPreferencesKey("ai_endpoint")
        private val MODEL = stringPreferencesKey("ai_model")
        private val LANGUAGE = stringPreferencesKey("language")
        private val VOICE_OUTPUT = booleanPreferencesKey("voice_output")
        private val SPEECH_RATE = floatPreferencesKey("speech_rate")
        private val SPEECH_VOLUME = floatPreferencesKey("speech_volume")
        private val DARK_THEME = booleanPreferencesKey("dark_theme")
        private val SAVE_HISTORY = booleanPreferencesKey("save_history")
        private val CONVERSATION = stringPreferencesKey("conversation")
    }
}
