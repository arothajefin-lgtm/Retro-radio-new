package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.RadioStation
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "retro_radio_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val FAVORITES_JSON = stringPreferencesKey("favs_json")
        val VOLUME = floatPreferencesKey("volume")
        val NOISE_ENABLED = booleanPreferencesKey("noise_enabled")
        val LAST_LANGUAGE = stringPreferencesKey("last_language")
    }

    private val stationListType = Types.newParameterizedType(List::class.java, RadioStation::class.java)
    private val stationListAdapter = RadioApiClient.moshi.adapter<List<RadioStation>>(stationListType)

    val favoritesFlow: Flow<List<RadioStation>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.FAVORITES_JSON].orEmpty()
        if (raw.isBlank()) {
            emptyList()
        } else {
            runCatching { stationListAdapter.fromJson(raw).orEmpty() }.getOrDefault(emptyList())
        }
    }

    val volumeFlow: Flow<Float> = context.dataStore.data.map { prefs ->
        (prefs[Keys.VOLUME] ?: 0.8f).coerceIn(0f, 1f)
    }

    val noiseEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOISE_ENABLED] ?: true
    }

    val lastLanguageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_LANGUAGE] ?: "malayalam"
    }

    suspend fun toggleFavorite(station: RadioStation): Boolean {
        var added = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_JSON]
                ?.let { runCatching { stationListAdapter.fromJson(it) }.getOrNull() }
                .orEmpty()
            val exists = current.any { it.urlResolved == station.urlResolved }
            val updated = if (exists) {
                added = false
                current.filterNot { it.urlResolved == station.urlResolved }
            } else {
                added = true
                current + station
            }
            prefs[Keys.FAVORITES_JSON] = stationListAdapter.toJson(updated)
        }
        return added
    }

    suspend fun setVolume(volume: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun setNoiseEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOISE_ENABLED] = enabled
        }
    }

    suspend fun setLastLanguage(languageCode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_LANGUAGE] = languageCode
        }
    }
}
