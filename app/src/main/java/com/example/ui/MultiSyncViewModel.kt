package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MultiDeviceAudioEngine
import com.example.bluetooth.BluetoothController
import com.example.bluetooth.RawBluetoothDevice
import com.example.data.DeviceSettingsStore
import com.example.data.SavedDeviceConfig
import com.example.model.AudioTrackItem
import com.example.model.BtDeviceCategory
import com.example.model.BtDeviceUiModel
import com.example.model.DeviceConnectionState
import com.example.model.GroupPlaybackState
import com.example.model.LOCAL_SPEAKER_ADDRESS
import com.example.model.MainTab
import com.example.model.MultiSyncUiState
import com.example.model.PlaybackMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MultiSyncViewModel(application: Application) : AndroidViewModel(application) {

    val bluetoothController = BluetoothController(application.applicationContext)
    private val audioEngine = MultiDeviceAudioEngine(application.applicationContext)
    private val settingsStore = DeviceSettingsStore(application.applicationContext)

    private val deviceConfigs = MutableStateFlow<Map<String, SavedDeviceConfig>>(emptyMap())
    private val activeTab = MutableStateFlow(MainTab.DEVICES)
    private val playbackMode = MutableStateFlow(PlaybackMode.INDIVIDUAL)
    private val settingsAddress = MutableStateFlow<String?>(null)
    private val showHardwareInfo = MutableStateFlow(false)
    private val localBanner = MutableStateFlow<String?>(null)
    private val groupState = MutableStateFlow(GroupPlaybackState())

    private val _uiState = MutableStateFlow(MultiSyncUiState())
    val uiState: StateFlow<MultiSyncUiState> = _uiState.asStateFlow()

    init {
        bluetoothController.start()
        loadConfigIfMissing(LOCAL_SPEAKER_ADDRESS)
        loadConfigIfMissing(MultiDeviceAudioEngine.GROUP_STREAM_KEY)

        viewModelScope.launch {
            while (isActive) {
                audioEngine.pollPositions()
                delay(350L)
            }
        }

        viewModelScope.launch {
            combine(
                bluetoothController.snapshot,
                audioEngine.streamStates,
                deviceConfigs,
                activeTab,
                playbackMode,
            ) { bt, streams, configs, tab, mode ->
                bt.connected.forEach { loadConfigIfMissing(it.address) }
                bt.paired.forEach { loadConfigIfMissing(it.address) }

                val connectedModels = bt.connected.map { raw ->
                    raw.toUiModel(configs[raw.address], streams[raw.address])
                }
                val pairedModels = bt.paired.map { raw ->
                    raw.toUiModel(configs[raw.address], streams[raw.address])
                }
                val availableModels = bt.available.map { raw ->
                    raw.toUiModel(configs[raw.address], streams[raw.address])
                }

                val localConfig = configs[LOCAL_SPEAKER_ADDRESS] ?: SavedDeviceConfig(volumePercent = 70)
                val localStream = streams[LOCAL_SPEAKER_ADDRESS]
                val localModel = BtDeviceUiModel(
                    address = LOCAL_SPEAKER_ADDRESS,
                    name = "Phone Speaker",
                    category = BtDeviceCategory.PHONE_SPEAKER,
                    connectionState = DeviceConnectionState.CONNECTED,
                    isActiveAudioRoute = connectedModels.none { it.isActiveAudioRoute },
                    isLocalFallback = true,
                    volumePercent = localConfig.volumePercent,
                    isMuted = localConfig.isMuted,
                    isPlaying = localStream?.isPlaying ?: false,
                    positionMs = localStream?.positionMs ?: 0L,
                    durationMs = localStream?.durationMs ?: 0L,
                    playlist = localConfig.playlist,
                    currentTrackIndex = localConfig.currentTrackIndex,
                    lastError = localStream?.error,
                )

                val gConfig = configs[MultiDeviceAudioEngine.GROUP_STREAM_KEY]
                    ?: SavedDeviceConfig(volumePercent = 75)
                val gStream = streams[MultiDeviceAudioEngine.GROUP_STREAM_KEY]
                val gTrack = gConfig.playlist.getOrNull(gConfig.currentTrackIndex)
                val syncedSet = if (connectedModels.isNotEmpty()) {
                    connectedModels.map { it.address }.toSet()
                } else {
                    setOf(LOCAL_SPEAKER_ADDRESS)
                }

                val updatedGroup = GroupPlaybackState(
                    selectedTrack = gTrack,
                    playlist = gConfig.playlist,
                    currentTrackIndex = gConfig.currentTrackIndex,
                    isPlaying = gStream?.isPlaying ?: false,
                    masterVolumePercent = gConfig.volumePercent,
                    isMuted = gConfig.isMuted,
                    positionMs = gStream?.positionMs ?: 0L,
                    durationMs = (gStream?.durationMs ?: 0L).coerceAtLeast(gTrack?.durationMs ?: 0L),
                    syncedDeviceAddresses = syncedSet,
                )
                groupState.value = updatedGroup

                MultiSyncUiState(
                    activeTab = tab,
                    playbackMode = mode,
                    capabilities = bt.capabilities,
                    isScanning = bt.isScanning,
                    connectedDevices = connectedModels,
                    pairedDevices = pairedModels,
                    availableDevices = availableModels,
                    localFallbackDevice = localModel,
                    groupPlayback = updatedGroup,
                    selectedSettingsDeviceAddress = settingsAddress.value,
                    showHardwareInfoSheet = showHardwareInfo.value,
                    statusBannerMessage = localBanner.value ?: bt.lastMessage,
                )
            }.combine(
                combine(settingsAddress, showHardwareInfo, localBanner) { s, h, b -> Triple(s, h, b) }
            ) { state, (sAddr, hInfo, banner) ->
                state.copy(
                    selectedSettingsDeviceAddress = sAddr,
                    showHardwareInfoSheet = hInfo,
                    statusBannerMessage = banner ?: state.statusBannerMessage,
                )
            }.collect { combined ->
                _uiState.value = combined
            }
        }
    }

    fun selectTab(tab: MainTab) {
        activeTab.value = tab
    }

    fun selectPlaybackMode(mode: PlaybackMode) {
        if (playbackMode.value == mode) return
        // Cleanly pause opposite mode stream so tracks never accidentally overlap unexpectedly
        if (mode == PlaybackMode.GROUP_PLAY) {
            _uiState.value.studioOutputDevices.forEach { audioEngine.pause(it.address) }
        } else {
            audioEngine.pause(MultiDeviceAudioEngine.GROUP_STREAM_KEY)
        }
        playbackMode.value = mode
    }

    fun onPermissionsResult() {
        bluetoothController.refreshState()
        bluetoothController.bindA2dpProfile()
    }

    fun onBluetoothEnabledResult() {
        bluetoothController.refreshState()
        bluetoothController.bindA2dpProfile()
    }

    fun toggleScan() {
        if (_uiState.value.isScanning) {
            bluetoothController.stopScan()
        } else {
            bluetoothController.startScan()
        }
    }

    fun pairDevice(address: String) = bluetoothController.pairDevice(address)

    fun connectDevice(address: String) = bluetoothController.connectDevice(address)

    fun disconnectDevice(address: String) {
        audioEngine.releaseStream(address)
        bluetoothController.disconnectDevice(address)
    }

    fun setActiveOutputRoute(address: String) {
        if (address == LOCAL_SPEAKER_ADDRESS) {
            bluetoothController.selectPreferredRoute(null)
            audioEngine.setPreferredDevice(
                address,
                bluetoothController.findBuiltInSpeaker(),
            )
            emitBanner("Routing Local Speaker output")
        } else {
            bluetoothController.selectPreferredRoute(address)
            val devInfo = bluetoothController.findAudioDeviceInfoForAddress(address)
            audioEngine.setPreferredDevice(address, devInfo)
            val name = _uiState.value.connectedDevices.firstOrNull { it.address == address }?.name ?: "device"
            emitBanner("Preferred audio route set to $name")
        }
    }

    fun openDeviceSettings(address: String?) {
        settingsAddress.value = address
    }

    fun setHardwareInfoVisible(visible: Boolean) {
        showHardwareInfo.value = visible
    }

    fun dismissBanner() {
        localBanner.value = null
        bluetoothController.clearMessage()
    }

    fun setDeviceVolume(address: String, volumePercent: Int) {
        val clamped = volumePercent.coerceIn(0, 100)
        val current = deviceConfigs.value[address] ?: SavedDeviceConfig()
        val updated = current.copy(
            volumePercent = clamped,
            isMuted = if (clamped > 0 && current.isMuted) false else current.isMuted,
        )
        deviceConfigs.update { it + (address to updated) }
        audioEngine.setVolume(address, clamped, updated.isMuted)
        viewModelScope.launch {
            settingsStore.saveVolume(address, clamped)
            if (updated.isMuted != current.isMuted) {
                settingsStore.saveMuted(address, updated.isMuted)
            }
        }
    }

    fun toggleDeviceMute(address: String) {
        val current = deviceConfigs.value[address] ?: SavedDeviceConfig()
        val updated = current.copy(isMuted = !current.isMuted)
        deviceConfigs.update { it + (address to updated) }
        audioEngine.setVolume(address, updated.volumePercent, updated.isMuted)
        viewModelScope.launch {
            settingsStore.saveMuted(address, updated.isMuted)
        }
    }

    fun assignTrackToDevice(address: String, uri: Uri) {
        runCatching {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        viewModelScope.launch {
            val item = withContext(Dispatchers.IO) {
                audioEngine.resolveTrackMetadata(uri)
            }
            val current = deviceConfigs.value[address] ?: SavedDeviceConfig()
            val deduped = current.playlist.filterNot { it.uriString == item.uriString } + item
            val newIndex = deduped.lastIndex
            val updated = current.copy(playlist = deduped, currentTrackIndex = newIndex)
            deviceConfigs.update { it + (address to updated) }
            settingsStore.savePlaylist(address, deduped, newIndex)

            val preferred = resolvePreferredAudioDevice(address)
            audioEngine.playOrResume(
                streamKey = address,
                track = item,
                volumePercent = updated.volumePercent,
                isMuted = updated.isMuted,
                preferredDevice = preferred,
                onCompleted = { playNextTrack(address) },
            )
        }
    }

    fun clearDeviceTracks(address: String) {
        audioEngine.releaseStream(address)
        val current = deviceConfigs.value[address] ?: SavedDeviceConfig()
        val updated = current.copy(playlist = emptyList(), currentTrackIndex = 0)
        deviceConfigs.update { it + (address to updated) }
        viewModelScope.launch {
            settingsStore.savePlaylist(address, emptyList(), 0)
        }
    }

    fun togglePlayPause(address: String) {
        val current = deviceConfigs.value[address] ?: SavedDeviceConfig()
        val track = current.playlist.getOrNull(current.currentTrackIndex)
        if (track == null) {
            emitBanner("Select an audio track first")
            return
        }
        val runtime = audioEngine.streamStates.value[address]
        if (runtime?.isPlaying == true) {
            audioEngine.pause(address)
        } else {
            val preferred = resolvePreferredAudioDevice(address)
            audioEngine.playOrResume(
                streamKey = address,
                track = track,
                volumePercent = current.volumePercent,
                isMuted = current.isMuted,
                preferredDevice = preferred,
                onCompleted = { playNextTrack(address) },
            )
        }
    }

    fun playNextTrack(address: String) {
        val current = deviceConfigs.value[address] ?: return
        if (current.playlist.isEmpty()) return
        val nextIndex = (current.currentTrackIndex + 1) % current.playlist.size
        playTrackAtIndex(address, nextIndex)
    }

    fun playPreviousTrack(address: String) {
        val current = deviceConfigs.value[address] ?: return
        if (current.playlist.isEmpty()) return
        val runtimePos = audioEngine.streamStates.value[address]?.positionMs ?: 0L
        if (runtimePos > 3000L) {
            audioEngine.seekTo(address, 0L)
            return
        }
        val prevIndex = if (current.currentTrackIndex - 1 < 0) {
            current.playlist.lastIndex
        } else {
            current.currentTrackIndex - 1
        }
        playTrackAtIndex(address, prevIndex)
    }

    fun seekDevice(address: String, progressFraction: Float) {
        val runtime = audioEngine.streamStates.value[address] ?: return
        val duration = runtime.durationMs
        if (duration <= 0L) return
        val target = (duration * progressFraction.coerceIn(0f, 1f)).toLong()
        audioEngine.seekTo(address, target)
    }

    fun selectTrackFromQueue(address: String, index: Int) {
        playTrackAtIndex(address, index)
    }

    private fun playTrackAtIndex(address: String, index: Int) {
        val current = deviceConfigs.value[address] ?: return
        if (current.playlist.isEmpty()) return
        val safeIdx = index.coerceIn(0, current.playlist.lastIndex)
        val track = current.playlist[safeIdx]
        val updated = current.copy(currentTrackIndex = safeIdx)
        deviceConfigs.update { it + (address to updated) }
        viewModelScope.launch {
            settingsStore.savePlaylist(address, updated.playlist, safeIdx)
        }
        audioEngine.playOrResume(
            streamKey = address,
            track = track,
            volumePercent = updated.volumePercent,
            isMuted = updated.isMuted,
            preferredDevice = resolvePreferredAudioDevice(address),
            onCompleted = { playNextTrack(address) },
        )
    }

    fun resetAllVolumes() {
        val targets = _uiState.value.studioOutputDevices.map { it.address } +
            MultiDeviceAudioEngine.GROUP_STREAM_KEY
        targets.forEach { addr -> setDeviceVolume(addr, 70) }
        emitBanner("Output levels balanced to 70%")
    }

    fun openSystemBluetoothSettings() {
        bluetoothController.openSystemBluetoothSettings()
    }

    private fun resolvePreferredAudioDevice(address: String) = when (address) {
        LOCAL_SPEAKER_ADDRESS -> bluetoothController.findBuiltInSpeaker()
        MultiDeviceAudioEngine.GROUP_STREAM_KEY -> {
            val activeAddr = _uiState.value.connectedDevices
                .firstOrNull { it.isActiveAudioRoute }?.address
            activeAddr?.let { bluetoothController.findAudioDeviceInfoForAddress(it) }
                ?: bluetoothController.findBuiltInSpeaker()
        }
        else -> bluetoothController.findAudioDeviceInfoForAddress(address)
    }

    private fun loadConfigIfMissing(address: String) {
        if (deviceConfigs.value.containsKey(address)) return
        // Seed in-memory placeholder synchronously to prevent duplicate concurrent reads
        val defaultVol = if (address == LOCAL_SPEAKER_ADDRESS) 70 else 72
        deviceConfigs.update { it + (address to SavedDeviceConfig(volumePercent = defaultVol)) }
        viewModelScope.launch {
            val saved = settingsStore.loadDeviceConfig(address)
            deviceConfigs.update { it + (address to saved) }
        }
    }

    private fun emitBanner(message: String) {
        localBanner.value = message
    }

    private fun RawBluetoothDevice.toUiModel(
        config: SavedDeviceConfig?,
        runtime: com.example.audio.StreamRuntimeState?,
    ): BtDeviceUiModel = BtDeviceUiModel(
        address = address,
        name = name,
        category = category,
        connectionState = connectionState,
        rssiDbm = rssiDbm,
        batteryPercent = batteryPercent,
        isActiveAudioRoute = isActiveAudioRoute,
        isLocalFallback = false,
        volumePercent = config?.volumePercent ?: 72,
        isMuted = config?.isMuted ?: false,
        isPlaying = runtime?.isPlaying ?: false,
        positionMs = runtime?.positionMs ?: 0L,
        durationMs = runtime?.durationMs ?: 0L,
        playlist = config?.playlist ?: emptyList(),
        currentTrackIndex = config?.currentTrackIndex ?: 0,
        lastError = runtime?.error,
    )

    override fun onCleared() {
        super.onCleared()
        audioEngine.releaseAll()
        bluetoothController.stop()
    }
}
