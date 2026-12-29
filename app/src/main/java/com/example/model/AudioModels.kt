package com.example.model

enum class MainTab {
    BLUETOOTH,
    DEVICES,
}

enum class PlaybackMode {
    INDIVIDUAL,
    GROUP_PLAY,
}

enum class BtDeviceCategory {
    HEADPHONES,
    EARBUDS,
    SPEAKER,
    SOUND_BAR,
    CAR_AUDIO,
    PHONE_SPEAKER,
    OTHER,
}

enum class DeviceConnectionState {
    CONNECTED,
    CONNECTING,
    PAIRED,
    AVAILABLE,
}

data class AudioTrackItem(
    val uriString: String,
    val title: String,
    val subtitle: String = "Local Audio",
    val durationMs: Long = 0L,
)

data class BtDeviceUiModel(
    val address: String,
    val name: String,
    val category: BtDeviceCategory,
    val connectionState: DeviceConnectionState,
    val rssiDbm: Int? = null,
    val batteryPercent: Int? = null,
    val isActiveAudioRoute: Boolean = false,
    val isLocalFallback: Boolean = false,
    val volumePercent: Int = 72,
    val isMuted: Boolean = false,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playlist: List<AudioTrackItem> = emptyList(),
    val currentTrackIndex: Int = 0,
    val lastError: String? = null,
) {
    val currentTrack: AudioTrackItem?
        get() = playlist.getOrNull(currentTrackIndex)

    val effectiveDurationMs: Long
        get() = if (durationMs > 0L) durationMs else (currentTrack?.durationMs ?: 0L)

    val progressFraction: Float
        get() {
            val dur = effectiveDurationMs
            return if (dur > 0L) (positionMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
        }

    val isAudioCapableOutput: Boolean
        get() = connectionState == DeviceConnectionState.CONNECTED || isLocalFallback
}

data class BluetoothHardwareCapabilities(
    val hasBluetoothAdapter: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val activeA2dpConnectedCount: Int = 0,
    val supportsLeAudioBroadcast: Boolean = false,
    val multiDeviceHardwareDetected: Boolean = false,
    val activeOutputName: String = "Phone Speaker",
    val statusSummary: String = "Standard Android A2DP routing",
)

data class GroupPlaybackState(
    val selectedTrack: AudioTrackItem? = null,
    val playlist: List<AudioTrackItem> = emptyList(),
    val currentTrackIndex: Int = 0,
    val isPlaying: Boolean = false,
    val masterVolumePercent: Int = 75,
    val isMuted: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val syncedDeviceAddresses: Set<String> = emptySet(),
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

data class MultiSyncUiState(
    val activeTab: MainTab = MainTab.DEVICES,
    val playbackMode: PlaybackMode = PlaybackMode.INDIVIDUAL,
    val capabilities: BluetoothHardwareCapabilities = BluetoothHardwareCapabilities(),
    val isScanning: Boolean = false,
    val connectedDevices: List<BtDeviceUiModel> = emptyList(),
    val pairedDevices: List<BtDeviceUiModel> = emptyList(),
    val availableDevices: List<BtDeviceUiModel> = emptyList(),
    val localFallbackDevice: BtDeviceUiModel = BtDeviceUiModel(
        address = LOCAL_SPEAKER_ADDRESS,
        name = "Phone Speaker",
        category = BtDeviceCategory.PHONE_SPEAKER,
        connectionState = DeviceConnectionState.CONNECTED,
        isActiveAudioRoute = true,
        isLocalFallback = true,
        volumePercent = 70,
    ),
    val groupPlayback: GroupPlaybackState = GroupPlaybackState(),
    val selectedSettingsDeviceAddress: String? = null,
    val showHardwareInfoSheet: Boolean = false,
    val statusBannerMessage: String? = null,
) {
    val studioOutputDevices: List<BtDeviceUiModel>
        get() = if (connectedDevices.isNotEmpty()) {
            connectedDevices + localFallbackDevice
        } else {
            listOf(localFallbackDevice)
        }
}

const val LOCAL_SPEAKER_ADDRESS = "LOCAL_SPEAKER"

fun formatTimeMs(ms: Long): String {
    val safeMs = ms.coerceAtLeast(0L)
    val totalSeconds = safeMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
