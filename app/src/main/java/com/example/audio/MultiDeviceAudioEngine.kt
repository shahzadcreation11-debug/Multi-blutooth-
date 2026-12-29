package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.model.AudioTrackItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentHashMap

data class StreamRuntimeState(
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null,
)

/**
 * Multi-instance audio playback engine using independent Android MediaPlayer streams.
 *
 * Each connected device (and the local Phone Speaker fallback) owns its own MediaPlayer
 * instance with independent volume gain (0..1f), mute state, seek position, and playlist.
 * When Android reports an AudioDeviceInfo matching the device's address (API 28+),
 * setPreferredDevice() binds that stream to the target output where OS/hardware permits.
 */
class MultiDeviceAudioEngine(private val context: Context) {

    companion object {
        const val GROUP_STREAM_KEY = "__GROUP_PLAY_STREAM__"
    }

    private val players = ConcurrentHashMap<String, MediaPlayer>()
    private val preparedKeys = ConcurrentHashMap<String, String>()
    private val _streamStates = MutableStateFlow<Map<String, StreamRuntimeState>>(emptyMap())
    val streamStates: StateFlow<Map<String, StreamRuntimeState>> = _streamStates.asStateFlow()

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    fun resolveTrackMetadata(uri: Uri): AudioTrackItem {
        var displayName: String? = null
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val colIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (colIdx >= 0) displayName = cursor.getString(colIdx)
                }
            }
        }

        var title = displayName?.substringBeforeLast('.')?.replace('_', ' ')?.trim()
        var artist = "Local Audio"
        var durationMs = 0L

        val retriever = MediaMetadataRetriever()
        runCatching {
            retriever.setDataSource(context, uri)
            val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val metaDur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            if (!metaTitle.isNullOrBlank()) title = metaTitle.trim()
            if (!metaArtist.isNullOrBlank()) artist = metaArtist.trim()
            durationMs = metaDur?.toLongOrNull() ?: 0L
        }
        runCatching { retriever.release() }

        return AudioTrackItem(
            uriString = uri.toString(),
            title = title?.takeIf { it.isNotBlank() } ?: "Audio Track",
            subtitle = artist,
            durationMs = durationMs.coerceAtLeast(0L),
        )
    }

    fun playOrResume(
        streamKey: String,
        track: AudioTrackItem,
        volumePercent: Int,
        isMuted: Boolean,
        preferredDevice: AudioDeviceInfo?,
        onCompleted: () -> Unit,
    ) {
        val existing = players[streamKey]
        val existingUri = preparedKeys[streamKey]

        if (existing != null && existingUri == track.uriString) {
            applyPreferredDevice(existing, preferredDevice)
            applyVolume(existing, volumePercent, isMuted)
            runCatching {
                existing.start()
                updateState(
                    streamKey,
                    isPlaying = true,
                    positionMs = existing.currentPosition.toLong(),
                    durationMs = existing.duration.toLong().coerceAtLeast(track.durationMs),
                    error = null,
                )
            }.onFailure { err ->
                updateState(streamKey, isPlaying = false, error = err.localizedMessage ?: "Playback error")
            }
            return
        }

        releaseStream(streamKey)

        val player = MediaPlayer()
        players[streamKey] = player
        preparedKeys[streamKey] = track.uriString

        runCatching {
            player.setAudioAttributes(audioAttributes)
            player.setDataSource(context, Uri.parse(track.uriString))
            applyPreferredDevice(player, preferredDevice)
            applyVolume(player, volumePercent, isMuted)
            player.setOnCompletionListener {
                updateState(
                    streamKey,
                    isPlaying = false,
                    positionMs = 0L,
                    durationMs = runCatching { player.duration.toLong() }.getOrDefault(track.durationMs),
                    error = null,
                )
                onCompleted()
            }
            player.setOnErrorListener { _, what, extra ->
                updateState(
                    streamKey,
                    isPlaying = false,
                    error = "Audio error ($what / $extra)",
                )
                true
            }
            player.setOnPreparedListener { mp ->
                applyPreferredDevice(mp, preferredDevice)
                applyVolume(mp, volumePercent, isMuted)
                mp.start()
                updateState(
                    streamKey,
                    isPlaying = true,
                    positionMs = 0L,
                    durationMs = mp.duration.toLong().coerceAtLeast(track.durationMs),
                    error = null,
                )
            }
            player.prepareAsync()
        }.onFailure { err ->
            releaseStream(streamKey)
            updateState(streamKey, isPlaying = false, error = err.localizedMessage ?: "Unable to open audio file")
        }
    }

    fun pause(streamKey: String) {
        val player = players[streamKey] ?: return
        runCatching {
            if (player.isPlaying) {
                player.pause()
            }
            updateState(
                streamKey,
                isPlaying = false,
                positionMs = player.currentPosition.toLong(),
                durationMs = player.duration.toLong().coerceAtLeast(0L),
                error = null,
            )
        }
    }

    fun pauseAll() {
        players.keys.forEach { key -> pause(key) }
    }

    fun seekTo(streamKey: String, positionMs: Long) {
        val player = players[streamKey] ?: return
        runCatching {
            val clamped = positionMs.coerceIn(0L, player.duration.toLong().coerceAtLeast(0L))
            player.seekTo(clamped.toInt())
            updateState(
                streamKey,
                isPlaying = player.isPlaying,
                positionMs = clamped,
                durationMs = player.duration.toLong().coerceAtLeast(0L),
                error = null,
            )
        }
    }

    fun setVolume(streamKey: String, volumePercent: Int, isMuted: Boolean) {
        val player = players[streamKey] ?: return
        applyVolume(player, volumePercent, isMuted)
    }

    fun setPreferredDevice(streamKey: String, deviceInfo: AudioDeviceInfo?) {
        val player = players[streamKey] ?: return
        applyPreferredDevice(player, deviceInfo)
    }

    fun pollPositions() {
        players.forEach { (key, player) ->
            runCatching {
                val playing = player.isPlaying
                if (playing) {
                    updateState(
                        key,
                        isPlaying = true,
                        positionMs = player.currentPosition.toLong().coerceAtLeast(0L),
                        durationMs = player.duration.toLong().coerceAtLeast(0L),
                        error = null,
                    )
                }
            }
        }
    }

    fun releaseStream(streamKey: String) {
        preparedKeys.remove(streamKey)
        players.remove(streamKey)?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
            }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
        _streamStates.update { map ->
            map + (streamKey to StreamRuntimeState(isPlaying = false, positionMs = 0L))
        }
    }

    fun releaseAll() {
        players.keys.toList().forEach { releaseStream(it) }
    }

    private fun applyVolume(player: MediaPlayer, volumePercent: Int, isMuted: Boolean) {
        val gain = if (isMuted) 0f else (volumePercent.coerceIn(0, 100) / 100f)
        // Use perceptual logarithmic-feel curve so 20%-80% sounds smooth and distinct
        val curvedGain = gain * gain
        runCatching { player.setVolume(curvedGain, curvedGain) }
    }

    private fun applyPreferredDevice(player: MediaPlayer, deviceInfo: AudioDeviceInfo?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { player.setPreferredDevice(deviceInfo) }
        }
    }

    private fun updateState(
        key: String,
        isPlaying: Boolean,
        positionMs: Long = _streamStates.value[key]?.positionMs ?: 0L,
        durationMs: Long = _streamStates.value[key]?.durationMs ?: 0L,
        error: String? = null,
    ) {
        _streamStates.update { map ->
            map + (key to StreamRuntimeState(isPlaying, positionMs, durationMs, error))
        }
    }
}
