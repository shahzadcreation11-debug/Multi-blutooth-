package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BluetoothHardwareCapabilities
import com.example.model.BtDeviceUiModel
import com.example.model.formatTimeMs
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.LuminousIconDark
import com.example.ui.theme.LuminousWhite
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.SoftWhite

@Composable
fun DeviceSettingsOverlay(
    device: BtDeviceUiModel,
    onDismiss: () -> Unit,
    onSetActiveRoute: () -> Unit,
    onSelectTrackIndex: (Int) -> Unit,
    onPickNewTrack: () -> Unit,
    onClearTracks: () -> Unit,
    onDisconnect: () -> Unit,
    onOpenSystemSettings: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6030406))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 24.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        GlassCard(
            strong = true,
            cornerRadius = 32.dp,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clickable(enabled = false) {},
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0x2EFFFFFF))
                                .border(0.8.dp, GlassBorderSoft, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = categoryIcon(device.category),
                                contentDescription = device.name,
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = device.name,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${categoryLabel(device.category)} · ${if (device.isLocalFallback) "Built-in" else device.address}",
                                style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = SoftWhite,
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HairlineDivider))

                // Routing Action
                GlassActionRow(
                    icon = if (device.isActiveAudioRoute) Icons.Rounded.Check else Icons.Rounded.Bluetooth,
                    title = if (device.isActiveAudioRoute) "Active Preferred Output" else "Set as Preferred Output",
                    subtitle = if (device.isActiveAudioRoute) {
                        "Hardware audio stream currently prefers this sink"
                    } else {
                        "Bind this device's MediaPlayer stream where supported"
                    },
                    highlighted = device.isActiveAudioRoute,
                    onClick = onSetActiveRoute,
                    testTag = "settings_route_button",
                )

                // Assigned Track Queue
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ASSIGNED TRACKS (${device.playlist.size})",
                            style = MaterialTheme.typography.labelMedium.copy(color = MutedGreyText),
                        )
                        GlassPillBadge(
                            text = "Add Audio",
                            onClick = onPickNewTrack,
                            modifier = Modifier.testTag("settings_add_track_button"),
                        )
                    }

                    if (device.playlist.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0x22FFFFFF))
                                .padding(16.dp),
                        ) {
                            Text(
                                text = "No audio files assigned to this device yet. Add a track from phone storage to play independently.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = SilverText),
                            )
                        }
                    } else {
                        device.playlist.forEachIndexed { idx, track ->
                            val selected = idx == device.currentTrackIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) Color(0x30FFFFFF) else Color(0x16FFFFFF))
                                    .border(
                                        0.7.dp,
                                        if (selected) Color(0x55FFFFFF) else Color.Transparent,
                                        RoundedCornerShape(16.dp),
                                    )
                                    .clickable { onSelectTrackIndex(idx) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = if (selected) PureWhite else MutedGreyText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = if (selected) PureWhite else SoftWhite,
                                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = track.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (track.durationMs > 0L) {
                                    Text(
                                        text = formatTimeMs(track.durationMs),
                                        style = MaterialTheme.typography.labelSmall.copy(color = SilverText),
                                    )
                                }
                            }
                        }

                        GlassActionRow(
                            icon = Icons.Rounded.DeleteOutline,
                            title = stringResource(R.string.action_clear_track),
                            subtitle = "Remove assigned tracks from this output",
                            onClick = onClearTracks,
                            testTag = "settings_clear_tracks_button",
                        )
                    }
                }

                if (!device.isLocalFallback) {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HairlineDivider))
                    GlassActionRow(
                        icon = Icons.Rounded.Settings,
                        title = stringResource(R.string.action_system_bt),
                        subtitle = "Configure codec, LDAC/AAC, or OEM Dual Audio",
                        onClick = onOpenSystemSettings,
                        testTag = "settings_system_bt_button",
                    )
                    GlassActionRow(
                        icon = Icons.Rounded.LinkOff,
                        title = stringResource(R.string.action_disconnect),
                        subtitle = "Disconnect Bluetooth A2DP link",
                        onClick = {
                            onDisconnect()
                            onDismiss()
                        },
                        testTag = "settings_disconnect_button",
                    )
                }
            }
        }
    }
}

@Composable
fun HardwareInfoOverlay(
    capabilities: BluetoothHardwareCapabilities,
    onDismiss: () -> Unit,
    onOpenSystemSettings: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6030406))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(
            strong = true,
            cornerRadius = 32.dp,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {},
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(R.string.label_hardware_note),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = SoftWhite,
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.label_hardware_note_body),
                    style = MaterialTheme.typography.bodyLarge.copy(color = SilverText),
                )

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HairlineDivider))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CapabilityRow("Bluetooth Adapter", if (capabilities.hasBluetoothAdapter) "Detected" else "Unavailable")
                    CapabilityRow("Adapter State", if (capabilities.isBluetoothEnabled) "Active" else "Off")
                    CapabilityRow("Connected A2DP Sinks", capabilities.activeA2dpConnectedCount.toString())
                    CapabilityRow(
                        "LE Audio Broadcast",
                        if (capabilities.supportsLeAudioBroadcast) "Supported" else "Not Reported",
                    )
                    CapabilityRow("Active Output", capabilities.activeOutputName)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("hardware_open_bt_settings_button")
                        .clip(RoundedCornerShape(50))
                        .background(LuminousWhite)
                        .clickable(onClick = onOpenSystemSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.action_system_bt),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = LuminousIconDark,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun CapabilityRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedGreyText),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(color = PureWhite, fontWeight = FontWeight.Medium),
        )
    }
}

@Composable
private fun GlassActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .background(if (highlighted) Color(0x32FFFFFF) else Color(0x1CFFFFFF))
            .border(
                0.8.dp,
                if (highlighted) Color(0x55FFFFFF) else GlassBorderSoft,
                RoundedCornerShape(20.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PureWhite,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(color = PureWhite),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = SilverText),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
