package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.model.BluetoothHardwareCapabilities
import com.example.model.BtDeviceCategory
import com.example.model.DeviceConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RawBluetoothDevice(
    val address: String,
    val name: String,
    val category: BtDeviceCategory,
    val connectionState: DeviceConnectionState,
    val rssiDbm: Int? = null,
    val batteryPercent: Int? = null,
    val isActiveAudioRoute: Boolean = false,
)

data class BluetoothSnapshot(
    val capabilities: BluetoothHardwareCapabilities = BluetoothHardwareCapabilities(),
    val isScanning: Boolean = false,
    val connected: List<RawBluetoothDevice> = emptyList(),
    val paired: List<RawBluetoothDevice> = emptyList(),
    val available: List<RawBluetoothDevice> = emptyList(),
    val preferredRouteAddress: String? = null,
    val lastMessage: String? = null,
)

class BluetoothController(private val context: Context) {

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter
    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private var a2dpProxy: BluetoothA2dp? = null
    private var receiverRegistered = false
    private var audioCallbackRegistered = false

    private val discoveredMap = LinkedHashMap<String, RawBluetoothDevice>()
    private val rssiCache = HashMap<String, Int>()
    private val connectingAddresses = HashSet<String>()

    private val _snapshot = MutableStateFlow(BluetoothSnapshot())
    val snapshot: StateFlow<BluetoothSnapshot> = _snapshot.asStateFlow()

    private val profileListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile?) {
            if (profile == BluetoothProfile.A2DP && proxy is BluetoothA2dp) {
                a2dpProxy = proxy
                refreshState()
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.A2DP) {
                a2dpProxy = null
                refreshState()
            }
        }
    }

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            refreshState()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refreshState()
        }
    }

    private val btReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            when (action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    if (state == BluetoothAdapter.STATE_OFF) {
                        discoveredMap.clear()
                        connectingAddresses.clear()
                    }
                    refreshState()
                }

                BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                    _snapshot.update { it.copy(isScanning = true) }
                }

                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _snapshot.update { it.copy(isScanning = false) }
                }

                BluetoothDevice.ACTION_FOUND -> {
                    if (!hasBluetoothPermissions()) return
                    val device = extractDevice(intent) ?: return
                    val address = device.address ?: return
                    val rssi = if (intent.hasExtra(BluetoothDevice.EXTRA_RSSI)) {
                        intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE).toInt()
                            .takeIf { it != Short.MIN_VALUE.toInt() }
                    } else null
                    if (rssi != null) rssiCache[address] = rssi

                    val name = safeDeviceName(device)
                    val category = classifyDevice(device, name)
                    if (device.bondState != BluetoothDevice.BOND_BONDED) {
                        discoveredMap[address] = RawBluetoothDevice(
                            address = address,
                            name = name,
                            category = category,
                            connectionState = DeviceConnectionState.AVAILABLE,
                            rssiDbm = rssi,
                        )
                    }
                    refreshState()
                }

                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    if (!hasBluetoothPermissions()) return
                    val device = extractDevice(intent)
                    val bondState = intent.getIntExtra(
                        BluetoothDevice.EXTRA_BOND_STATE,
                        BluetoothDevice.BOND_NONE
                    )
                    device?.address?.let { addr ->
                        if (bondState == BluetoothDevice.BOND_BONDED) {
                            discoveredMap.remove(addr)
                            emitMessage("Paired with ${safeDeviceName(device)}")
                        } else if (bondState == BluetoothDevice.BOND_NONE) {
                            connectingAddresses.remove(addr)
                        }
                    }
                    refreshState()
                }

                BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED -> {
                    if (!hasBluetoothPermissions()) return
                    val device = extractDevice(intent)
                    val state = intent.getIntExtra(
                        BluetoothProfile.EXTRA_STATE,
                        BluetoothProfile.STATE_DISCONNECTED
                    )
                    device?.address?.let { addr ->
                        when (state) {
                            BluetoothProfile.STATE_CONNECTED -> {
                                connectingAddresses.remove(addr)
                                emitMessage("Connected to ${safeDeviceName(device)}")
                            }
                            BluetoothProfile.STATE_CONNECTING -> {
                                connectingAddresses.add(addr)
                            }
                            BluetoothProfile.STATE_DISCONNECTED -> {
                                connectingAddresses.remove(addr)
                                emitMessage("Disconnected from ${safeDeviceName(device)}")
                            }
                        }
                    }
                    refreshState()
                }

                BluetoothDevice.ACTION_ACL_CONNECTED,
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    refreshState()
                }
            }
        }
    }

    fun start() {
        registerReceiversIfNeeded()
        bindA2dpProfile()
        refreshState()
    }

    fun stop() {
        stopScan()
        if (receiverRegistered) {
            runCatching { context.unregisterReceiver(btReceiver) }
            receiverRegistered = false
        }
        if (audioCallbackRegistered && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching { audioManager?.unregisterAudioDeviceCallback(audioDeviceCallback) }
            audioCallbackRegistered = false
        }
        a2dpProxy?.let { proxy ->
            runCatching { bluetoothAdapter?.closeProfileProxy(BluetoothProfile.A2DP, proxy) }
        }
        a2dpProxy = null
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        }
    }

    fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun bindA2dpProfile() {
        val adapter = bluetoothAdapter ?: return
        if (a2dpProxy != null || !hasBluetoothPermissions()) return
        runCatching {
            adapter.getProfileProxy(context, profileListener, BluetoothProfile.A2DP)
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshState() {
        val hasAdapter = bluetoothAdapter != null
        val hasPerm = hasBluetoothPermissions()
        val isEnabled = if (hasAdapter && (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || hasPerm)) {
            runCatching { bluetoothAdapter?.isEnabled == true }.getOrDefault(false)
        } else {
            false
        }

        if (!hasAdapter || !hasPerm || !isEnabled) {
            val status = when {
                !hasAdapter -> "Bluetooth adapter unavailable on this device"
                !hasPerm -> "Bluetooth permissions required"
                else -> "Bluetooth is turned off"
            }
            _snapshot.update {
                it.copy(
                    capabilities = BluetoothHardwareCapabilities(
                        hasBluetoothAdapter = hasAdapter,
                        isBluetoothEnabled = isEnabled,
                        hasPermissions = hasPerm,
                        activeA2dpConnectedCount = 0,
                        supportsLeAudioBroadcast = false,
                        multiDeviceHardwareDetected = false,
                        activeOutputName = "Phone Speaker",
                        statusSummary = status,
                    ),
                    connected = emptyList(),
                    paired = emptyList(),
                    available = if (isEnabled) it.available else emptyList(),
                    isScanning = if (isEnabled) it.isScanning else false,
                )
            }
            return
        }

        bindA2dpProfile()

        val a2dpConnected = runCatching {
            a2dpProxy?.connectedDevices.orEmpty()
        }.getOrDefault(emptyList())
        val a2dpAddresses = a2dpConnected.mapNotNull { it.address }.toSet()

        val outputAudioDevices = runCatching {
            audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
        }.getOrDefault(emptyArray())

        val activeAudioAddresses = outputAudioDevices
            .filter { info ->
                info.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        (info.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                            info.type == AudioDeviceInfo.TYPE_BLE_SPEAKER ||
                            info.type == AudioDeviceInfo.TYPE_BLE_BROADCAST))
            }
            .mapNotNull { info ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    info.address.takeIf { it.isNotBlank() }
                } else {
                    null
                }
            }
            .toSet()

        val bondedDevices = runCatching {
            bluetoothAdapter?.bondedDevices.orEmpty()
        }.getOrDefault(emptySet())

        val connectedList = mutableListOf<RawBluetoothDevice>()
        val pairedList = mutableListOf<RawBluetoothDevice>()
        val preferredAddr = _snapshot.value.preferredRouteAddress

        val allBondedByAddr = LinkedHashMap<String, BluetoothDevice>()
        a2dpConnected.forEach { d -> d.address?.let { allBondedByAddr[it] = d } }
        bondedDevices.forEach { d -> d.address?.let { allBondedByAddr.putIfAbsent(it, d) } }

        for ((addr, dev) in allBondedByAddr) {
            val name = safeDeviceName(dev)
            val category = classifyDevice(dev, name)
            val isConnected = addr in a2dpAddresses || addr in activeAudioAddresses || isDeviceConnectedReflection(dev)
            val isConnecting = addr in connectingAddresses && !isConnected
            val battery = readBatteryReflection(dev)
            val item = RawBluetoothDevice(
                address = addr,
                name = name,
                category = category,
                connectionState = when {
                    isConnected -> DeviceConnectionState.CONNECTED
                    isConnecting -> DeviceConnectionState.CONNECTING
                    else -> DeviceConnectionState.PAIRED
                },
                rssiDbm = rssiCache[addr],
                batteryPercent = battery,
                isActiveAudioRoute = isConnected && (addr == preferredAddr || (preferredAddr == null && connectedList.isEmpty())),
            )
            if (isConnected || isConnecting) {
                connectedList.add(item)
            } else {
                pairedList.add(item)
            }
            discoveredMap.remove(addr)
        }

        val supportsLeAudioBroadcast = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                bluetoothAdapter?.isLeAudioBroadcastSourceSupported ==
                    android.bluetooth.BluetoothStatusCodes.FEATURE_SUPPORTED
            }.getOrDefault(false)
        } else {
            false
        }

        val connectedCount = connectedList.count { it.connectionState == DeviceConnectionState.CONNECTED }
        val multiHardware = connectedCount > 1 || supportsLeAudioBroadcast
        val activeOutputName = connectedList.firstOrNull { it.isActiveAudioRoute }?.name
            ?: connectedList.firstOrNull { it.connectionState == DeviceConnectionState.CONNECTED }?.name
            ?: "Phone Speaker"

        val statusSummary = when {
            supportsLeAudioBroadcast -> "LE Audio broadcast hardware supported"
            connectedCount > 1 -> "$connectedCount A2DP sinks connected — hardware dual-output active if OEM-enabled"
            connectedCount == 1 -> "1 Bluetooth A2DP sink active ($activeOutputName)"
            else -> "No Bluetooth audio sinks connected — using Phone Speaker"
        }

        _snapshot.update {
            it.copy(
                capabilities = BluetoothHardwareCapabilities(
                    hasBluetoothAdapter = true,
                    isBluetoothEnabled = true,
                    hasPermissions = true,
                    activeA2dpConnectedCount = connectedCount,
                    supportsLeAudioBroadcast = supportsLeAudioBroadcast,
                    multiDeviceHardwareDetected = multiHardware,
                    activeOutputName = activeOutputName,
                    statusSummary = statusSummary,
                ),
                connected = connectedList.sortedBy { d -> d.name.lowercase() },
                paired = pairedList.sortedBy { d -> d.name.lowercase() },
                available = discoveredMap.values.sortedByDescending { d -> d.rssiDbm ?: -120 },
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan(): Boolean {
        val adapter = bluetoothAdapter ?: run {
            emitMessage("No Bluetooth hardware adapter detected.")
            return false
        }
        if (!hasBluetoothPermissions()) {
            emitMessage("Grant Bluetooth permissions to scan nearby devices.")
            return false
        }
        if (!runCatching { adapter.isEnabled }.getOrDefault(false)) {
            emitMessage("Enable Bluetooth before scanning.")
            return false
        }
        return runCatching {
            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
            val started = adapter.startDiscovery()
            if (started) {
                _snapshot.update { it.copy(isScanning = true) }
            } else {
                emitMessage("Could not start Bluetooth discovery on this device.")
            }
            started
        }.getOrElse { e ->
            emitMessage(e.localizedMessage ?: "Bluetooth scan failed")
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        val adapter = bluetoothAdapter ?: return
        if (!hasBluetoothPermissions()) return
        runCatching {
            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
        }
        _snapshot.update { it.copy(isScanning = false) }
    }

    @SuppressLint("MissingPermission")
    fun pairDevice(address: String) {
        val adapter = bluetoothAdapter ?: return
        if (!hasBluetoothPermissions()) return
        stopScan()
        runCatching {
            val device = adapter.getRemoteDevice(address)
            val initiated = device.createBond()
            if (initiated) {
                emitMessage("Pairing request sent to ${safeDeviceName(device)}")
            } else {
                emitMessage("Unable to initiate pairing. Opening system settings.")
                openSystemBluetoothSettings()
            }
        }.onFailure {
            emitMessage("Pairing requires system Bluetooth confirmation.")
            openSystemBluetoothSettings()
        }
    }

    @SuppressLint("MissingPermission")
    fun connectDevice(address: String) {
        val adapter = bluetoothAdapter ?: return
        if (!hasBluetoothPermissions()) return
        stopScan()
        val device = runCatching { adapter.getRemoteDevice(address) }.getOrNull() ?: return
        connectingAddresses.add(address)
        refreshState()

        val proxy = a2dpProxy
        if (proxy != null) {
            val invoked = runCatching {
                val method = proxy.javaClass.getMethod("connect", BluetoothDevice::class.java)
                method.invoke(proxy, device) as? Boolean ?: false
            }.getOrDefault(false)
            if (invoked) {
                emitMessage("Connecting A2DP audio to ${safeDeviceName(device)}…")
                return
            }
        }

        connectingAddresses.remove(address)
        refreshState()
        emitMessage("Android restricts direct A2DP switching on this build. Select ${safeDeviceName(device)} in Bluetooth Settings.")
        openSystemBluetoothSettings()
    }

    @SuppressLint("MissingPermission")
    fun disconnectDevice(address: String) {
        val adapter = bluetoothAdapter ?: return
        if (!hasBluetoothPermissions()) return
        val device = runCatching { adapter.getRemoteDevice(address) }.getOrNull() ?: return

        val proxy = a2dpProxy
        if (proxy != null) {
            val invoked = runCatching {
                val method = proxy.javaClass.getMethod("disconnect", BluetoothDevice::class.java)
                method.invoke(proxy, device) as? Boolean ?: false
            }.getOrDefault(false)
            if (invoked) {
                emitMessage("Disconnecting ${safeDeviceName(device)}…")
                return
            }
        }

        emitMessage("Manage disconnection for ${safeDeviceName(device)} in Bluetooth Settings.")
        openSystemBluetoothSettings()
    }

    fun selectPreferredRoute(address: String?) {
        _snapshot.update { it.copy(preferredRouteAddress = address) }
        refreshState()
    }

    fun findAudioDeviceInfoForAddress(address: String): AudioDeviceInfo? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        val devices = runCatching {
            audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
        }.getOrDefault(emptyArray())
        return devices.firstOrNull { info ->
            info.address.equals(address, ignoreCase = true)
        }
    }

    fun findBuiltInSpeaker(): AudioDeviceInfo? {
        val devices = runCatching {
            audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
        }.getOrDefault(emptyArray())
        return devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
    }

    fun openSystemBluetoothSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun createEnableBluetoothIntent(): Intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)

    fun clearMessage() {
        _snapshot.update { it.copy(lastMessage = null) }
    }

    private fun emitMessage(message: String) {
        _snapshot.update { it.copy(lastMessage = message) }
    }

    private fun registerReceiversIfNeeded() {
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
                addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
                addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
            }
            ContextCompat.registerReceiver(
                context,
                btReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED,
            )
            receiverRegistered = true
        }
        if (!audioCallbackRegistered && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                audioManager?.registerAudioDeviceCallback(audioDeviceCallback, null)
                audioCallbackRegistered = true
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun safeDeviceName(device: BluetoothDevice): String {
        return runCatching { device.name }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: "Bluetooth Device (${device.address.takeLast(5)})"
    }

    @SuppressLint("MissingPermission")
    private fun classifyDevice(device: BluetoothDevice, name: String): BtDeviceCategory {
        val lower = name.lowercase()
        return when {
            lower.contains("pod") || lower.contains("bud") || lower.contains("ear") -> BtDeviceCategory.EARBUDS
            lower.contains("soundbar") || lower.contains("bar") -> BtDeviceCategory.SOUND_BAR
            lower.contains("car") || lower.contains("auto") -> BtDeviceCategory.CAR_AUDIO
            lower.contains("speaker") || lower.contains("jbl") || lower.contains("bose") ||
                lower.contains("boom") || lower.contains("marshall") -> BtDeviceCategory.SPEAKER
            lower.contains("head") || lower.contains("sony") || lower.contains("wh-") ||
                lower.contains("beats") || lower.contains("sennheiser") -> BtDeviceCategory.HEADPHONES
            else -> {
                val majorMinor = runCatching { device.bluetoothClass?.deviceClass }.getOrNull()
                when (majorMinor) {
                    BluetoothClass.Device.AUDIO_VIDEO_HEADPHONES -> BtDeviceCategory.HEADPHONES
                    BluetoothClass.Device.AUDIO_VIDEO_WEARABLE_HEADSET -> BtDeviceCategory.EARBUDS
                    BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER,
                    BluetoothClass.Device.AUDIO_VIDEO_PORTABLE_AUDIO -> BtDeviceCategory.SPEAKER
                    BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO -> BtDeviceCategory.CAR_AUDIO
                    else -> BtDeviceCategory.OTHER
                }
            }
        }
    }

    private fun isDeviceConnectedReflection(device: BluetoothDevice): Boolean {
        return runCatching {
            val method = device.javaClass.getMethod("isConnected")
            method.invoke(device) as? Boolean ?: false
        }.getOrDefault(false)
    }

    private fun readBatteryReflection(device: BluetoothDevice): Int? {
        return runCatching {
            val method = device.javaClass.getMethod("getBatteryLevel")
            val level = method.invoke(device) as? Int ?: -1
            if (level in 0..100) level else null
        }.getOrNull()
    }

    private fun extractDevice(intent: Intent): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }
}
