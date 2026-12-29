package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.MultiDeviceAudioEngine
import com.example.model.BtDeviceUiModel
import com.example.model.GroupPlaybackState
import com.example.model.MultiSyncUiState
import com.example.model.PlaybackMode
import com.example.ui.components.AudioPulseIndicator
import com.example.ui.components.GlassCapsuleSlider
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.GlassSeekBar
import com.example.ui.components.GlassTransportCluster
import com.example.ui.components.GlassVerticalProgressRail
import com.example.ui.components.MultiBlutoothEmblem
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
fun AudioStudioScreen(
    uiState: MultiSyncUiState,
    onSelectMode: (PlaybackMode) -> Unit,
    onPickTrackForTarget: (String) -> Unit,
    onVolumeChange: (String, Int) -> Unit,
    onToggleMute: (String) -> Unit,
    onPlayPause: (String) -> Unit,
    onPrevious: (String) -> Unit,
    onNext: (String) -> Unit,
    onSeek: (String, Float) -> Unit,
    onDisconnect: (String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onShowHardwareInfo: () -> Unit,
    onResetVolumes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outputs = uiState.studioOutputDevices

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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Minimal luxury header
            item(key = "studio_header") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                                    text = stringResource(R.string.label_studio_title),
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
                                text = if (uiState.capabilities.multiDeviceHardwareDetected) "Multi-Sink"
                                else "${uiState.connectedDevices.size} BT",
                                leadingDot = true,
                                active = uiState.connectedDevices.isNotEmpty(),
                                onClick = onShowHardwareInfo,
                                modifier = Modifier.testTag("hardware_info_pill"),
                            )
                            IconButton(
                                onClick = onResetVolumes,
                                modifier = Modifier.testTag("reset_volumes_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = stringResource(R.string.action_reset_volume),
                                    tint = SilverText,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    // Individual vs Group Play pill switcher
                    ModeSegmentedGlassSwitch(
                        selectedMode = uiState.playbackMode,
                        onSelectMode = onSelectMode,
                    )
                }
            }

            item(key = "studio_mode_body") {
                AnimatedContent(
                    targetState = uiState.playbackMode,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                    },
                    label = "playback_mode_transition",
                ) { mode ->
                    if (mode == PlaybackMode.GROUP_PLAY) {
                        GroupPlaySection(
                            group = uiState.groupPlayback,
                            outputs = outputs,
                            onPickGroupTrack = { onPickTrackForTarget(MultiDeviceAudioEngine.GROUP_STREAM_KEY) },
                            onGroupVolumeChange = { onVolumeChange(MultiDeviceAudioEngine.GROUP_STREAM_KEY, it) },
                            onGroupPlayPause = { onPlayPause(MultiDeviceAudioEngine.GROUP_STREAM_KEY) },
                            onGroupPrevious = { onPrevious(MultiDeviceAudioEngine.GROUP_STREAM_KEY) },
                            onGroupNext = { onNext(MultiDeviceAudioEngine.GROUP_STREAM_KEY) },
                            onGroupSeek = { onSeek(MultiDeviceAudioEngine.GROUP_STREAM_KEY, it) },
                            onDeviceVolumeChange = onVolumeChange,
                            onDeviceToggleMute = onToggleMute,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            outputs.forEach { device ->
                                DeviceStudioCard(
                                    device = device,
                                    onPickTrack = { onPickTrackForTarget(device.address) },
                                    onVolumeChange = { onVolumeChange(device.address, it) },
                                    onToggleMute = { onToggleMute(device.address) },
                                    onPlayPause = { onPlayPause(device.address) },
                                    onPrevious = { onPrevious(device.address) },
                                    onNext = { onNext(device.address) },
                                    onSeek = { onSeek(device.address, it) },
                                    onDisconnect = { onDisconnect(device.address) },
                                    onOpenSettings = { onOpenSettings(device.address) },
                                )
                            }
                        }
                    }
                }
            }

            // Honest transparent hardware routing footnote
            item(key = "studio_hardware_note") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x28101318))
                        .border(0.8.dp, Color(0x1EFFFFFF), RoundedCornerShape(22.dp))
                        .clickable(onClick = onShowHardwareInfo)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = uiState.capabilities.statusSummary + " · Tap for hardware routing details.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedGreyText),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSegmentedGlassSwitch(
    selectedMode: PlaybackMode,
    onSelectMode: (PlaybackMode) -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(Color(0x4D171A1F))
            .border(0.9.dp, GlassBorderSoft, shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ModeSegmentButton(
            text = stringResource(R.string.action_individual_play),
            selected = selectedMode == PlaybackMode.INDIVIDUAL,
            testTag = "mode_individual_button",
            onClick = { onSelectMode(PlaybackMode.INDIVIDUAL) },
            modifier = Modifier.weight(1f),
        )
        ModeSegmentButton(
            text = stringResource(R.string.action_group_play),
            selected = selectedMode == PlaybackMode.GROUP_PLAY,
            testTag = "mode_group_button",
            onClick = { onSelectMode(PlaybackMode.GROUP_PLAY) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ModeSegmentButton(
    text: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .testTag(testTag)
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color(0xE8F4F6F8) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = if (selected) LuminousIconDark else PureWhite),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (selected) LuminousIconDark else SilverText,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
        )
    }
}

/**
 * Signature individual device Liquid Glass control card closely echoing the reference image.
 */
@Composable
private fun DeviceStudioCard(
    device: BtDeviceUiModel,
    onPickTrack: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onDisconnect: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val track = device.currentTrack
    val badgeLabel = when {
        device.isLocalFallback -> "Local Output"
        device.isActiveAudioRoute -> "Active Output"
        else -> "Standby Output"
    }

    GlassCard(
        cornerRadius = 32.dp,
        strong = device.isPlaying || device.isActiveAudioRoute,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("device_card_${device.address}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(start = 20.dp, end = 12.dp, top = 20.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Primary control column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Top pill badge + device icon + optional battery/pulse
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GlassPillBadge(
                            text = badgeLabel,
                            leadingDot = true,
                            active = device.isActiveAudioRoute,
                        )
                        if (device.batteryPercent != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = SilverText,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${device.batteryPercent}%",
                                    style = MaterialTheme.typography.labelSmall.copy(color = SilverText),
                                )
                            }
                        }
                    }

                    AudioPulseIndicator(isPlaying = device.isPlaying)
                }

                // Device Name + Icon & Track Header (clean hierarchy like reference image)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = categoryIcon(device.category),
                            contentDescription = categoryLabel(device.category),
                            tint = SilverText,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = SilverText,
                                fontWeight = FontWeight.Normal,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Text(
                        text = track?.title ?: stringResource(R.string.label_no_track),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = if (track != null) PureWhite else SoftWhite,
                            fontWeight = FontWeight.Normal,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = device.lastError
                            ?: track?.subtitle
                            ?: stringResource(R.string.label_tap_to_pick),
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedGreyText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Select Track button & utility controls row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier
                            .testTag("pick_track_${device.address}")
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x28FFFFFF))
                            .border(0.8.dp, GlassBorderSoft, RoundedCornerShape(50))
                            .clickable(onClick = onPickTrack)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = stringResource(R.string.cd_pick_audio),
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (track == null) stringResource(R.string.action_select_track) else "Change Track",
                            style = MaterialTheme.typography.labelLarge.copy(color = PureWhite, fontSize = 12.sp),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.testTag("mute_button_${device.address}"),
                        ) {
                            Icon(
                                imageVector = if (device.isMuted) Icons.AutoMirrored.Rounded.VolumeOff
                                else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(
                                    if (device.isMuted) R.string.cd_unmute else R.string.cd_mute
                                ),
                                tint = if (device.isMuted) MutedGreyText else SoftWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("settings_button_${device.address}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = SoftWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        if (!device.isLocalFallback) {
                            IconButton(
                                onClick = onDisconnect,
                                modifier = Modifier.testTag("disconnect_button_${device.address}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = stringResource(R.string.cd_disconnect),
                                    tint = SilverText,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }

                // Exact reference-image Liquid Glass capsule Volume slider
                GlassCapsuleSlider(
                    label = stringResource(R.string.label_volume),
                    valuePercent = device.volumePercent,
                    isMuted = device.isMuted,
                    onValueChange = onVolumeChange,
                    testTag = "volume_slider_${device.address}",
                )

                // Subtle scrubbable progress bar for active track
                if (device.effectiveDurationMs > 0L) {
                    GlassSeekBar(
                        progressFraction = device.progressFraction,
                        onSeek = onSeek,
                    )
                }

                // Exact reference-image luminous white center transport cluster
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    GlassTransportCluster(
                        isPlaying = device.isPlaying,
                        onPrevious = onPrevious,
                        onPlayPause = onPlayPause,
                        onNext = onNext,
                        previousTag = "prev_${device.address}",
                        playPauseTag = "play_${device.address}",
                        nextTag = "next_${device.address}",
                    )
                }
            }

            // Right hairline vertical progress rail (matches reference image exactly!)
            GlassVerticalProgressRail(
                positionMs = device.positionMs,
                durationMs = device.effectiveDurationMs,
                progressFraction = device.progressFraction,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 8.dp),
            )
        }
    }
}

/**
 * Group Play synchronized playback screen — mirrors the exact hero card composition of the
 * reference image, followed by independent per-device volume gain capsules.
 */
@Composable
private fun GroupPlaySection(
    group: GroupPlaybackState,
    outputs: List<BtDeviceUiModel>,
    onPickGroupTrack: () -> Unit,
    onGroupVolumeChange: (Int) -> Unit,
    onGroupPlayPause: () -> Unit,
    onGroupPrevious: () -> Unit,
    onGroupNext: () -> Unit,
    onGroupSeek: (Float) -> Unit,
    onDeviceVolumeChange: (String, Int) -> Unit,
    onDeviceToggleMute: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Unified Group Sync Master Card
        GlassCard(
            cornerRadius = 32.dp,
            strong = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("group_play_card"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(start = 22.dp, end = 12.dp, top = 22.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlassPillBadge(
                            text = stringResource(R.string.label_group_mode),
                            leadingDot = true,
                            active = group.isPlaying,
                        )
                        AudioPulseIndicator(isPlaying = group.isPlaying)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = group.selectedTrack?.title ?: "Select Shared Track",
                            style = MaterialTheme.typography.headlineLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Synced across ${outputs.size} ${if (outputs.size == 1) "output" else "outputs"} · ${outputs.joinToString(" · ") { it.name }}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedGreyText),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .testTag("group_pick_track_button")
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color(0x36FFFFFF), Color(0x1EFFFFFF))))
                            .border(0.8.dp, GlassBorderSoft, RoundedCornerShape(50))
                            .clickable(onClick = onPickGroupTrack)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = stringResource(R.string.cd_pick_audio),
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (group.selectedTrack == null) "Choose Group Audio" else "Change Shared Track",
                            style = MaterialTheme.typography.labelLarge.copy(color = PureWhite),
                        )
                    }

                    GlassCapsuleSlider(
                        label = "Master Volume",
                        valuePercent = group.masterVolumePercent,
                        isMuted = group.isMuted,
                        onValueChange = onGroupVolumeChange,
                        testTag = "group_master_volume_slider",
                    )

                    if (group.durationMs > 0L) {
                        GlassSeekBar(
                            progressFraction = group.progressFraction,
                            onSeek = onGroupSeek,
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        GlassTransportCluster(
                            isPlaying = group.isPlaying,
                            onPrevious = onGroupPrevious,
                            onPlayPause = onGroupPlayPause,
                            onNext = onGroupNext,
                            previousTag = "group_prev_button",
                            playPauseTag = "group_play_pause_button",
                            nextTag = "group_next_button",
                        )
                    }
                }

                GlassVerticalProgressRail(
                    positionMs = group.positionMs,
                    durationMs = group.durationMs,
                    progressFraction = group.progressFraction,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 8.dp),
                )
            }
        }

        // Per-device independent output levels during Group Play
        Text(
            text = "INDIVIDUAL OUTPUT LEVELS",
            style = MaterialTheme.typography.labelMedium.copy(
                color = MutedGreyText,
                letterSpacing = 1.4.sp,
            ),
            modifier = Modifier.padding(start = 6.dp),
        )

        outputs.forEach { device ->
            GlassCard(
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = categoryIcon(device.category),
                                contentDescription = device.name,
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = device.name,
                                style = MaterialTheme.typography.titleMedium.copy(color = PureWhite),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { onDeviceToggleMute(device.address) }) {
                            Icon(
                                imageVector = if (device.isMuted) Icons.AutoMirrored.Rounded.VolumeOff
                                else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(if (device.isMuted) R.string.cd_unmute else R.string.cd_mute),
                                tint = if (device.isMuted) MutedGreyText else SoftWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    GlassCapsuleSlider(
                        label = stringResource(R.string.label_volume),
                        valuePercent = device.volumePercent,
                        isMuted = device.isMuted,
                        onValueChange = { onDeviceVolumeChange(device.address, it) },
                        testTag = "group_device_vol_${device.address}",
                    )
                }
            }
        }
    }
}
