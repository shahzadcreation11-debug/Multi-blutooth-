package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.MainTab
import com.example.ui.MultiSyncViewModel
import com.example.ui.components.BrandSplashOverlay
import com.example.ui.components.DeviceSettingsOverlay
import com.example.ui.components.GlassBottomNav
import com.example.ui.components.GlassCard
import com.example.ui.components.HardwareInfoOverlay
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.AudioStudioScreen
import com.example.ui.screens.BluetoothScreen
import com.example.ui.theme.MultiSyncTheme
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: MultiSyncViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            MultiSyncTheme {
                MultiSyncApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun MultiSyncApp(viewModel: MultiSyncViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh Bluetooth state whenever the user returns from system Bluetooth settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.bluetoothController.refreshState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Show cinematic Multi Blutooth logo intro briefly on cold launch
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1150L)
        showSplash = false
    }

    // Track which device/stream requested the audio file picker
    var pendingAudioTarget by remember { mutableStateOf<String?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val target = pendingAudioTarget
        pendingAudioTarget = null
        if (uri != null && target != null) {
            viewModel.assignTrackToDevice(target, uri)
        }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.onPermissionsResult()
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.onBluetoothEnabledResult()
    }

    // Auto-dismiss transient feedback pill
    LaunchedEffect(uiState.statusBannerMessage) {
        if (uiState.statusBannerMessage != null) {
            delay(3200L)
            viewModel.dismissBanner()
        }
    }

    // Back from Bluetooth tab returns to Audio Studio Devices tab
    BackHandler(
        enabled = uiState.activeTab == MainTab.BLUETOOTH &&
            uiState.selectedSettingsDeviceAddress == null &&
            !uiState.showHardwareInfoSheet,
    ) {
        viewModel.selectTab(MainTab.DEVICES)
    }

    LiquidGlassBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            // Two-screen transition between Bluetooth and Audio Studio Devices
            AnimatedContent(
                targetState = uiState.activeTab,
                transitionSpec = {
                    val forward = targetState == MainTab.DEVICES
                    (slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
                        initialOffsetX = { full -> if (forward) full / 4 else -full / 4 },
                    ) + fadeIn(tween(220))) togetherWith (slideOutHorizontally(
                        animationSpec = tween(200),
                        targetOffsetX = { full -> if (forward) -full / 4 else full / 4 },
                    ) + fadeOut(tween(180)))
                },
                label = "main_tab_transition",
            ) { tab ->
                when (tab) {
                    MainTab.BLUETOOTH -> BluetoothScreen(
                        uiState = uiState,
                        onRequestPermissions = {
                            permissionsLauncher.launch(viewModel.bluetoothController.requiredPermissions())
                        },
                        onEnableBluetooth = {
                            runCatching {
                                enableBtLauncher.launch(viewModel.bluetoothController.createEnableBluetoothIntent())
                            }.onFailure {
                                viewModel.openSystemBluetoothSettings()
                            }
                        },
                        onToggleScan = viewModel::toggleScan,
                        onPairDevice = viewModel::pairDevice,
                        onConnectDevice = viewModel::connectDevice,
                        onDisconnectDevice = viewModel::disconnectDevice,
                        onSetRoute = viewModel::setActiveOutputRoute,
                        onOpenSystemSettings = viewModel::openSystemBluetoothSettings,
                    )

                    MainTab.DEVICES -> AudioStudioScreen(
                        uiState = uiState,
                        onSelectMode = viewModel::selectPlaybackMode,
                        onPickTrackForTarget = { target ->
                            pendingAudioTarget = target
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        },
                        onVolumeChange = viewModel::setDeviceVolume,
                        onToggleMute = viewModel::toggleDeviceMute,
                        onPlayPause = viewModel::togglePlayPause,
                        onPrevious = viewModel::playPreviousTrack,
                        onNext = viewModel::playNextTrack,
                        onSeek = viewModel::seekDevice,
                        onDisconnect = viewModel::disconnectDevice,
                        onOpenSettings = { viewModel.openDeviceSettings(it) },
                        onShowHardwareInfo = { viewModel.setHardwareInfoVisible(true) },
                        onResetVolumes = viewModel::resetAllVolumes,
                    )
                }
            }

            // Transient frosted status pill above bottom navigation bar
            AnimatedVisibility(
                visible = uiState.statusBannerMessage != null,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(tween(180)),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(tween(160)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 96.dp, start = 24.dp, end = 24.dp),
            ) {
                uiState.statusBannerMessage?.let { message ->
                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = true,
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .clickable(onClick = viewModel::dismissBanner),
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium.copy(color = PureWhite),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                }
            }

            // Floating Liquid Glass bottom navigation with EXACTLY TWO buttons
            GlassBottomNav(
                activeTab = uiState.activeTab,
                connectedCount = uiState.connectedDevices.size,
                isBluetoothEnabled = uiState.capabilities.isBluetoothEnabled,
                isScanning = uiState.isScanning,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier.align(Alignment.BottomCenter),
            )

            // Per-device Settings modal overlay
            val settingsDevice = uiState.selectedSettingsDeviceAddress?.let { addr ->
                uiState.studioOutputDevices.firstOrNull { it.address == addr }
            }
            AnimatedVisibility(
                visible = settingsDevice != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(160)),
            ) {
                settingsDevice?.let { device ->
                    DeviceSettingsOverlay(
                        device = device,
                        onDismiss = { viewModel.openDeviceSettings(null) },
                        onSetActiveRoute = { viewModel.setActiveOutputRoute(device.address) },
                        onSelectTrackIndex = { idx -> viewModel.selectTrackFromQueue(device.address, idx) },
                        onPickNewTrack = {
                            pendingAudioTarget = device.address
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        },
                        onClearTracks = { viewModel.clearDeviceTracks(device.address) },
                        onDisconnect = { viewModel.disconnectDevice(device.address) },
                        onOpenSystemSettings = viewModel::openSystemBluetoothSettings,
                    )
                }
            }

            // Honest Hardware Output Notice modal overlay
            AnimatedVisibility(
                visible = uiState.showHardwareInfoSheet,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(160)),
            ) {
                HardwareInfoOverlay(
                    capabilities = uiState.capabilities,
                    onDismiss = { viewModel.setHardwareInfoVisible(false) },
                    onOpenSystemSettings = viewModel::openSystemBluetoothSettings,
                )
            }

            // Cinematic front-screen Multi Blutooth logo splash reveal
            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.06f, animationSpec = tween(420)),
            ) {
                BrandSplashOverlay()
            }
        }
    }
}
