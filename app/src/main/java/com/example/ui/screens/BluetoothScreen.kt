package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BtDeviceUiModel
import com.example.model.DeviceConnectionState
import com.example.model.MultiSyncUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.MultiBlutoothEmblem
import com.example.ui.components.RssiSignalBars
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryLabel
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.LuminousIconDark
import com.example.ui.theme.LuminousWhite
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.SoftWhite

@Composable
fun BluetoothScreen(
    uiState: MultiSyncUiState,
    onRequestPermissions: () -> Unit,
    onEnableBluetooth: () -> Unit,
    onToggleScan: () -> Unit,
    onPairDevice: (String) -> Unit,
    onConnectDevice: (String) -> Unit,
    onDisconnectDevice: (String) -> Unit,
    onSetRoute: (String) -> Unit,
    onOpenSystemSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val caps = uiState.capabilities

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 18.dp,
                bottom = 124.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Minimal header
            item(key = "bt_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MultiBlutoothEmblem(
                            size = 44.dp,
                            showGlow = true,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "MULTI BLUTOOTH",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SilverText,
                                    letterSpacing = 2.0.sp,
                                ),
                            )
                            Text(
                                text = stringResource(R.string.label_bt_title),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 30.sp,
                                    lineHeight = 34.sp,
                                ),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        GlassPillBadge(
                            text = when {
                                !caps.hasBluetoothAdapter -> stringResource(R.string.status_bt_unavailable)
                                !caps.hasPermissions -> "Access"
                                !caps.isBluetoothEnabled -> stringResource(R.string.status_bt_off)
                                uiState.isScanning -> stringResource(R.string.action_scanning)
                                else -> "${uiState.connectedDevices.size} Connected"
                            },
                            leadingDot = true,
                            active = caps.isBluetoothEnabled && uiState.connectedDevices.isNotEmpty(),
                        )
                        IconButton(
                            onClick = onOpenSystemSettings,
                            modifier = Modifier.testTag("bt_system_settings_icon"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.action_system_bt),
                                tint = SilverText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Minimalist liquid glass radar scan hero card
            item(key = "bt_radar_card") {
                GlassCard(
                    cornerRadius = 32.dp,
                    strong = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        BluetoothRadarPulse(
                            isScanning = uiState.isScanning,
                            isEnabled = caps.isBluetoothEnabled,
                            hasAdapter = caps.hasBluetoothAdapter,
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = when {
                                    !caps.hasBluetoothAdapter -> "No Bluetooth Hardware"
                                    !caps.hasPermissions -> stringResource(R.string.label_permission_title)
                                    !caps.isBluetoothEnabled -> stringResource(R.string.label_bt_disabled_title)
                                    uiState.isScanning -> "Scanning Nearby Devices…"
                                    else -> "Ready to Pair"
                                },
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = when {
                                    !caps.hasBluetoothAdapter -> "This device does not expose a Bluetooth radio. Use Phone Speaker in Audio Studio."
                                    !caps.hasPermissions -> stringResource(R.string.label_permission_body)
                                    !caps.isBluetoothEnabled -> stringResource(R.string.label_bt_disabled_body)
                                    else -> caps.statusSummary
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = SilverText),
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                        }

                        // Primary luminous white pill action
                        val buttonLabel = when {
                            !caps.hasBluetoothAdapter -> stringResource(R.string.action_system_bt)
                            !caps.hasPermissions -> stringResource(R.string.action_grant_permission)
                            !caps.isBluetoothEnabled -> stringResource(R.string.action_enable_bt)
                            uiState.isScanning -> "Stop Scan"
                            else -> stringResource(R.string.action_scan)
                        }
                        val buttonAction = when {
                            !caps.hasBluetoothAdapter -> onOpenSystemSettings
                            !caps.hasPermissions -> onRequestPermissions
                            !caps.isBluetoothEnabled -> onEnableBluetooth
                            else -> onToggleScan
                        }

                        Box(
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("bt_primary_action_button")
                                .clip(RoundedCornerShape(50))
                                .background(LuminousWhite)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true, color = LuminousIconDark),
                                    onClick = buttonAction,
                                )
                                .padding(horizontal = 32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = buttonLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = LuminousIconDark,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }
                }
            }

            // Connected devices section
            if (uiState.connectedDevices.isNotEmpty()) {
                item(key = "header_connected") {
                    SectionLabel(stringResource(R.string.section_connected), uiState.connectedDevices.size)
                }
                items(
                    items = uiState.connectedDevices,
                    key = { "conn_${it.address}" },
                ) { device ->
                    BluetoothDeviceGlassRow(
                        device = device,
                        primaryLabel = if (device.isActiveAudioRoute) "Active" else stringResource(R.string.action_route),
                        primaryHighlighted = device.isActiveAudioRoute,
                        onPrimaryClick = { onSetRoute(device.address) },
                        secondaryLabel = stringResource(R.string.action_disconnect),
                        onSecondaryClick = { onDisconnectDevice(device.address) },
                    )
                }
            }

            // Previously paired devices section
            if (uiState.pairedDevices.isNotEmpty()) {
                item(key = "header_paired") {
                    SectionLabel(stringResource(R.string.section_paired), uiState.pairedDevices.size)
                }
                items(
                    items = uiState.pairedDevices,
                    key = { "pair_${it.address}" },
                ) { device ->
                    BluetoothDeviceGlassRow(
                        device = device,
                        primaryLabel = stringResource(R.string.action_connect),
                        primaryHighlighted = false,
                        onPrimaryClick = { onConnectDevice(device.address) },
                        secondaryLabel = null,
                        onSecondaryClick = null,
                    )
                }
            }

            // Nearby available discovered devices section
            item(key = "header_available") {
                SectionLabel(stringResource(R.string.section_available), uiState.availableDevices.size)
            }

            if (uiState.availableDevices.isEmpty()) {
                item(key = "available_empty") {
                    GlassCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.label_no_devices_found),
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedGreyText),
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.availableDevices,
                    key = { "avail_${it.address}" },
                ) { device ->
                    BluetoothDeviceGlassRow(
                        device = device,
                        primaryLabel = stringResource(R.string.action_pair),
                        primaryHighlighted = false,
                        onPrimaryClick = { onPairDevice(device.address) },
                        secondaryLabel = null,
                        onSecondaryClick = null,
                    )
                }
            }
        }
    }
}

@Composable
private fun BluetoothRadarPulse(
    isScanning: Boolean,
    isEnabled: Boolean,
    hasAdapter: Boolean,
) {
    val infinite = rememberInfiniteTransition(label = "radar")
    val ring1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "r1",
    )
    val ring2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, delayMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "r2",
    )
    val coreGlow by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )

    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sweep",
    )

    Box(
        modifier = Modifier.size(144.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val maxR = size.minDimension / 2f
            val midR = maxR * 0.80f
            val baseR = 40.dp.toPx()

            // Outer precision optical guide ring
            drawCircle(
                color = Color(0x28FFFFFF),
                radius = maxR - 2.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            // Inner orbital guide ring
            drawCircle(
                color = Color(0x18FFFFFF),
                radius = midR,
                center = center,
                style = Stroke(width = 0.8.dp.toPx()),
            )

            // Rotating specular orbital arc
            if (isEnabled && hasAdapter) {
                drawArc(
                    color = if (isScanning) PureWhite.copy(alpha = 0.72f) else PureWhite.copy(alpha = 0.30f),
                    startAngle = sweepAngle,
                    sweepAngle = if (isScanning) 78f else 48f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(
                        center.x - (maxR - 2.dp.toPx()),
                        center.y - (maxR - 2.dp.toPx()),
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        (maxR - 2.dp.toPx()) * 2f,
                        (maxR - 2.dp.toPx()) * 2f,
                    ),
                    style = Stroke(width = if (isScanning) 2.dp.toPx() else 1.4.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            if (isScanning) {
                listOf(ring1, ring2).forEach { progress ->
                    val r = baseR + (maxR - baseR) * progress
                    val alpha = (1f - progress) * 0.50f
                    drawCircle(
                        color = PureWhite.copy(alpha = alpha),
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
        }

        // Core aura lift
        if (isEnabled && hasAdapter) {
            Box(
                modifier = Modifier
                    .size(102.dp)
                    .alpha(if (isScanning) coreGlow * 0.65f else 0.25f)
                    .clip(CircleShape)
                    .background(Color(0x28FFFFFF))
            )
        }

        // Flagship glossy 3D Multi Blutooth emblem at center of radar
        MultiBlutoothEmblem(
            size = 84.dp,
            showGlow = isEnabled && hasAdapter,
            modifier = Modifier.alpha(if (isEnabled && hasAdapter) 1f else 0.45f),
        )

        // Subtle bottom-right status badge icon when BT is off or unavailable
        if (!isEnabled || !hasAdapter) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 22.dp, bottom = 22.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xE614171D))
                    .border(0.9.dp, GlassBorderSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.BluetoothDisabled,
                    contentDescription = stringResource(R.string.cd_bluetooth_status),
                    tint = SilverText,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MutedGreyText,
                letterSpacing = 1.4.sp,
            ),
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText),
        )
    }
}

@Composable
private fun BluetoothDeviceGlassRow(
    device: BtDeviceUiModel,
    primaryLabel: String,
    primaryHighlighted: Boolean,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String?,
    onSecondaryClick: (() -> Unit)?,
) {
    GlassCard(
        cornerRadius = 26.dp,
        strong = device.connectionState == DeviceConnectionState.CONNECTED,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bt_device_${device.address}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (device.connectionState == DeviceConnectionState.CONNECTED) Color(0x36FFFFFF)
                            else Color(0x1EFFFFFF)
                        )
                        .border(0.8.dp, GlassBorderSoft, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = categoryIcon(device.category),
                        contentDescription = categoryLabel(device.category),
                        tint = if (device.connectionState == DeviceConnectionState.CONNECTED) PureWhite else SilverText,
                        modifier = Modifier.size(21.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PureWhite,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = buildString {
                                append(categoryLabel(device.category))
                                when (device.connectionState) {
                                    DeviceConnectionState.CONNECTED -> append(" · Connected")
                                    DeviceConnectionState.CONNECTING -> append(" · Connecting…")
                                    DeviceConnectionState.PAIRED -> append(" · Paired")
                                    DeviceConnectionState.AVAILABLE -> append(" · Available")
                                }
                                if (device.batteryPercent != null) append(" · ${device.batteryPercent}%")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (device.rssiDbm != null) {
                            RssiSignalBars(rssiDbm = device.rssiDbm)
                            Text(
                                text = "${device.rssiDbm} dBm",
                                style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText, fontSize = 10.sp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (secondaryLabel != null && onSecondaryClick != null) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bt_secondary_${device.address}")
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x1EFFFFFF))
                            .border(0.8.dp, GlassBorderSoft, RoundedCornerShape(50))
                            .clickable(onClick = onSecondaryClick)
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = secondaryLabel,
                            style = MaterialTheme.typography.labelLarge.copy(color = SoftWhite),
                        )
                    }
                    Spacer(modifier = Modifier.size(10.dp))
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("bt_primary_${device.address}")
                        .clip(RoundedCornerShape(50))
                        .background(if (primaryHighlighted) LuminousWhite else Color(0x32FFFFFF))
                        .border(
                            0.8.dp,
                            if (primaryHighlighted) PureWhite else GlassBorderSoft,
                            RoundedCornerShape(50),
                        )
                        .clickable(onClick = onPrimaryClick)
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (primaryHighlighted) LuminousIconDark else PureWhite,
                            fontWeight = if (primaryHighlighted) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                    )
                }
            }
        }
    }
}
