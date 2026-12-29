package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AudioTrackItem
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.multiSyncDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "multisync_device_settings"
)

data class SavedDeviceConfig(
    val volumePercent: Int = 72,
    val isMuted: Boolean = false,
    val playlist: List<AudioTrackItem> = emptyList(),
    val currentTrackIndex: Int = 0,
)

class DeviceSettingsStore(private val context: Context) {

    private fun sanitizeKey(address: String): String =
        address.replace(":", "_").replace(Regex("[^A-Za-z0-9_]"), "_")

    suspend fun loadDeviceConfig(address: String): SavedDeviceConfig {
        val prefs = context.multiSyncDataStore.data.first()
        val key = sanitizeKey(address)
        val volume = prefs[intPreferencesKey("vol_$key")] ?: 72
        val muted = prefs[booleanPreferencesKey("mute_$key")] ?: false
        val index = prefs[intPreferencesKey("idx_$key")] ?: 0
        val playlistJson = prefs[stringPreferencesKey("playlist_$key")]
        val playlist = decodePlaylist(playlistJson)
        return SavedDeviceConfig(
            volumePercent = volume.coerceIn(0, 100),
            isMuted = muted,
            playlist = playlist,
            currentTrackIndex = if (playlist.isEmpty()) 0 else index.coerceIn(0, playlist.lastIndex),
        )
    }

    suspend fun saveVolume(address: String, volumePercent: Int) {
        val key = sanitizeKey(address)
        context.multiSyncDataStore.edit { prefs ->
            prefs[intPreferencesKey("vol_$key")] = volumePercent.coerceIn(0, 100)
        }
    }

    suspend fun saveMuted(address: String, muted: Boolean) {
        val key = sanitizeKey(address)
        context.multiSyncDataStore.edit { prefs ->
            prefs[booleanPreferencesKey("mute_$key")] = muted
        }
    }

    suspend fun savePlaylist(address: String, playlist: List<AudioTrackItem>, currentIndex: Int) {
        val key = sanitizeKey(address)
        context.multiSyncDataStore.edit { prefs ->
            prefs[stringPreferencesKey("playlist_$key")] = encodePlaylist(playlist)
            prefs[intPreferencesKey("idx_$key")] = currentIndex.coerceAtLeast(0)
        }
    }

    private fun encodePlaylist(items: List<AudioTrackItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("uri", item.uriString)
            obj.put("title", item.title)
            obj.put("subtitle", item.subtitle)
            obj.put("durationMs", item.durationMs)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodePlaylist(raw: String?): List<AudioTrackItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val uri = obj.optString("uri")
                    val title = obj.optString("title")
                    if (uri.isNotBlank() && title.isNotBlank()) {
                        add(
                            AudioTrackItem(
                                uriString = uri,
                                title = title,
                                subtitle = obj.optString("subtitle", "Local Audio"),
                                durationMs = obj.optLong("durationMs", 0L),
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
