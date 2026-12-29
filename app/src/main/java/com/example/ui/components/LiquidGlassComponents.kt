package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Earbuds
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BtDeviceCategory
import com.example.model.MainTab
import com.example.model.formatTimeMs
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderDim
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassFillActive
import com.example.ui.theme.GlassFillBottom
import com.example.ui.theme.GlassFillStrongBottom
import com.example.ui.theme.GlassFillStrongTop
import com.example.ui.theme.GlassFillTop
import com.example.ui.theme.GlassHighlightLine
import com.example.ui.theme.GlassInnerSheen
import com.example.ui.theme.LuminousIconDark
import com.example.ui.theme.LuminousWhite
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.NumericReadoutStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SpecularAuraWhite
import com.example.ui.theme.TickInactive
import kotlin.math.roundToInt

/**
 * Razor-sharp glossy 3D Multi Blutooth brand emblem with specular chrome rim and optional aura.
 */
@Composable
fun MultiBlutoothEmblem(
    size: Dp,
    modifier: Modifier = Modifier,
    showGlow: Boolean = false,
) {
    val cornerRadius = size * 0.24f
    val shape = RoundedCornerShape(cornerRadius)
    val rimBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0x99FFFFFF),
                Color(0x28FFFFFF),
                Color(0x55FFFFFF),
            ),
            start = Offset(0f, 0f),
            end = Offset(180f, 180f),
        )
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        if (showGlow) {
            Box(
                modifier = Modifier
                    .size(size * 1.18f)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(SpecularAuraWhite, Color.Transparent),
                            ),
                        )
                    }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (showGlow) 24.dp else 12.dp,
                    shape = shape,
                    ambientColor = Color(0x99000000),
                    spotColor = Color(0x66FFFFFF),
                )
                .clip(shape)
                .background(Color.Black)
                .border(width = 0.9.dp, brush = rimBrush, shape = shape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_multi_blutooth_logo),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Full-screen cinematic obsidian opening reveal showcasing the Multi Blutooth logo front and center.
 */
@Composable
fun BrandSplashOverlay(
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "splash_aura")
    val auraPulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "aura_pulse",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x28FFFFFF),
                            Color(0x0DFFFFFF),
                            Color.Transparent,
                        ),
                        center = Offset(size.width / 2f, size.height * 0.44f),
                        radius = size.minDimension * 0.62f * auraPulse,
                    ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            MultiBlutoothEmblem(
                size = 148.dp,
                showGlow = true,
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp,
                        color = PureWhite,
                    ),
                )
                Text(
                    text = "ULTRA AUDIO SYNC · STUDIO",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = SilverText,
                        letterSpacing = 2.8.sp,
                    ),
                )
            }
        }
    }
}

/**
 * Full-bleed dark basalt rocky mountain wallpaper with dual radial studio key-lights
 * so translucent obsidian glass panels refract with 4K-grade depth and contrast.
 */
@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_rock_wallpaper_1798535823171)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        AsyncImage(
            model = R.drawable.img_rock_wallpaper_1798535823171,
            contentDescription = stringResource(R.string.cd_wallpaper),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Multi-stage atmospheric obsidian vignette + studio spotlight glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x52040507),
                            Color(0x4D06080B),
                            Color(0x8A050608),
                            Color(0xDC040507),
                        )
                    )
                )
                .drawBehind {
                    // Subtle upper-left cool studio rim light
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x1CFFFFFF), Color.Transparent),
                            center = Offset(size.width * 0.16f, size.height * 0.10f),
                            radius = size.maxDimension * 0.45f,
                        ),
                    )
                    // Subtle center-lower obsidian reflection lift
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x10FFFFFF), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.56f),
                            radius = size.maxDimension * 0.42f,
                        ),
                    )
                }
        )

        content()
    }
}

/**
 * 4K sculpted smoked-crystal Liquid Glass container with dual optical edge definition,
 * diagonal upper sheen sweep, specular directional rim border, and crisp top hairline.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    strong: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = remember(strong) {
        if (strong) {
            Brush.verticalGradient(listOf(GlassFillStrongTop, GlassFillStrongBottom))
        } else {
            Brush.verticalGradient(listOf(GlassFillTop, GlassFillBottom))
        }
    }
    val rimBrush = remember(strong) {
        Brush.linearGradient(
            colors = if (strong) {
                listOf(GlassBorderBright, GlassBorderDim, GlassBorderSoft)
            } else {
                listOf(GlassBorderSoft, GlassBorderDim, Color(0x2AFFFFFF))
            },
            start = Offset(0f, 0f),
            end = Offset(620f, 920f),
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (strong) 28.dp else 18.dp,
                shape = shape,
                ambientColor = Color(0x99000000),
                spotColor = Color(0xCC000000),
            )
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .drawBehind {
                // Subtle diagonal optical glass sheen across upper-left facet
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GlassInnerSheen,
                            Color.Transparent,
                            Color.Transparent,
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.72f, size.height * 0.42f),
                    )
                )
                // Razor-sharp inner crystal reflection across upper edge
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            GlassHighlightLine,
                            Color.Transparent,
                        )
                    ),
                    start = Offset(size.width * 0.10f, 1.25f),
                    end = Offset(size.width * 0.90f, 1.25f),
                    strokeWidth = 1.6f,
                    cap = StrokeCap.Round,
                )
            },
        content = content,
    )
}

/**
 * Compact frosted status pill matching the reference image ("Stress Relief" pill shape).
 */
@Composable
fun GlassPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    leadingDot: Boolean = false,
    active: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    val bgBrush = Brush.verticalGradient(
        if (active) listOf(Color(0x40FFFFFF), Color(0x20FFFFFF))
        else listOf(Color(0x38323840), Color(0x4D181B20))
    )
    val borderColor = if (active) Color(0x66FFFFFF) else GlassBorderSoft

    val interactionModifier = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = PureWhite),
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(interactionModifier)
            .clip(shape)
            .background(bgBrush)
            .border(0.85.dp, borderColor, shape)
            .padding(horizontal = 13.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (active) PureWhite else MutedGreyText)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (active) PureWhite else SoftWhite,
                    letterSpacing = 0.4.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Exact reference-image Liquid Glass capsule volume slider:
 * - Tall pill track with subtle evenly spaced dot markers
 * - Smooth expanding frosted inner capsule
 * - Crisp vertical white tick indicator on the right edge of the active fill
 * - Left label ("Volume") and right tabular numeric readout ("54")
 */
@Composable
fun GlassCapsuleSlider(
    label: String,
    valuePercent: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isMuted: Boolean = false,
    testTag: String = "volume_slider",
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(valuePercent / 100f) }

    val targetFraction = if (isDragging) dragFraction else (if (isMuted) 0f else valuePercent / 100f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0f, 1f),
        animationSpec = if (isDragging) spring(stiffness = Spring.StiffnessHigh)
        else spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "slider_fraction",
    )

    val displayedValue = if (isMuted && !isDragging) 0 else (animatedFraction * 100f).roundToInt().coerceIn(0, 100)
    val shape = RoundedCornerShape(50)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .testTag(testTag)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x5222272D), Color(0x70101317))
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(listOf(GlassBorderBright, GlassBorderDim, GlassBorderSoft)),
                shape = shape,
            )
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange((frac * 100f).roundToInt())
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onValueChange((dragFraction * 100f).roundToInt())
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onValueChange((dragFraction * 100f).roundToInt())
                    },
                )
            }
    ) {
        val totalWidth = maxWidth

        // Precision machined micro-ruler ticks across the capsule background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ticks = 13
            val startX = size.width * 0.24f
            val endX = size.width * 0.82f
            val cy = size.height / 2f
            for (i in 0 until ticks) {
                val t = i.toFloat() / (ticks - 1)
                val x = startX + (endX - startX) * t
                val isMajor = i % 3 == 0
                val halfH = if (isMajor) 4.dp.toPx() else 2.2.dp.toPx()
                drawLine(
                    color = if (isMajor) TickInactive else Color(0x28FFFFFF),
                    start = Offset(x, cy - halfH),
                    end = Offset(x, cy + halfH),
                    strokeWidth = if (isMajor) 1.4.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Translucent frosted inner capsule with upper specular glass sheen
        val fillMinWidth = 30.dp
        val fillWidth = (totalWidth * animatedFraction).coerceAtLeast(if (animatedFraction > 0.01f) fillMinWidth else 0.dp)
        if (fillWidth > 0.dp) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(fillWidth)
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0x2AFFFFFF), GlassFillActive)
                        )
                    )
                    .drawBehind {
                        // Crisp upper specular band
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x28FFFFFF), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.48f,
                            )
                        )
                    }
                    .border(
                        width = 0.9.dp,
                        brush = Brush.horizontalGradient(
                            listOf(Color(0x1EFFFFFF), Color(0x78FFFFFF))
                        ),
                        shape = shape,
                    )
            ) {
                // Signature glowing vertical white indicator blade on the right edge
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 13.dp)
                        .width(2.5.dp)
                        .height(16.dp)
                        .shadow(
                            elevation = if (isMuted) 0.dp else 8.dp,
                            shape = RoundedCornerShape(2.dp),
                            spotColor = PureWhite,
                            ambientColor = PureWhite,
                        )
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isMuted) MutedGreyText else PureWhite)
                )
            }
        }

        // Left label & Right crisp tabular numeric readout
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (isMuted) "$label · Muted" else label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                    color = if (isMuted) MutedGreyText else SoftWhite,
                ),
            )
            Text(
                text = displayedValue.toString(),
                style = NumericReadoutStyle.copy(
                    color = if (isMuted) MutedGreyText else PureWhite,
                ),
            )
        }
    }
}

/**
 * Exact reference-image transport button cluster:
 * Dark glass Prev circle + luminous pure-white center Play/Pause circle + dark glass Next circle.
 */
@Composable
fun GlassTransportCluster(
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    previousTag: String = "prev_button",
    playPauseTag: String = "play_pause_button",
    nextTag: String = "next_button",
) {
    val infinite = rememberInfiniteTransition(label = "play_halo")
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "halo_alpha",
    )

    val prevInteraction = remember { MutableInteractionSource() }
    val playInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }
    val prevPressed by prevInteraction.collectIsPressedAsState()
    val playPressed by playInteraction.collectIsPressedAsState()
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val prevScale by animateFloatAsState(if (prevPressed) 0.90f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "prev_scale")
    val playScale by animateFloatAsState(if (playPressed) 0.91f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "play_scale")
    val nextScale by animateFloatAsState(if (nextPressed) 0.90f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "next_scale")

    Box(
        modifier = modifier
            .height(74.dp)
            .shadow(20.dp, RoundedCornerShape(50), ambientColor = Color(0xAA000000), spotColor = Color(0xCC000000))
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x7021262D), Color(0x980A0C10))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(GlassBorderBright, GlassBorderDim, GlassBorderSoft)),
                shape = RoundedCornerShape(50),
            )
            .drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, GlassHighlightLine, Color.Transparent)
                    ),
                    start = Offset(size.width * 0.16f, 1.4f),
                    end = Offset(size.width * 0.84f, 1.4f),
                    strokeWidth = 1.4f,
                    cap = StrokeCap.Round,
                )
            }
            .padding(horizontal = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Previous circle button
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .graphicsLayer { scaleX = prevScale; scaleY = prevScale }
                    .testTag(previousTag)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0x4C2D343D), Color(0x40161A20))))
                    .border(0.9.dp, GlassBorderSoft, CircleShape)
                    .clickable(
                        interactionSource = prevInteraction,
                        indication = ripple(bounded = true, color = PureWhite),
                        onClick = onPrevious,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.cd_previous),
                    tint = SoftWhite,
                    modifier = Modifier.size(22.dp),
                )
            }

            // Center luminous pure-white Play / Pause jewel button
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .alpha(haloAlpha)
                            .clip(CircleShape)
                            .background(PureWhite)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .graphicsLayer { scaleX = playScale; scaleY = playScale }
                        .testTag(playPauseTag)
                        .shadow(16.dp, CircleShape, ambientColor = Color(0x66FFFFFF), spotColor = Color(0x88FFFFFF))
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(PureWhite, Color(0xFFE9EDF2))
                            )
                        )
                        .border(0.9.dp, PureWhite, CircleShape)
                        .clickable(
                            interactionSource = playInteraction,
                            indication = ripple(bounded = true, color = LuminousIconDark),
                            onClick = onPlayPause,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                        tint = LuminousIconDark,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            // Next circle button
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .graphicsLayer { scaleX = nextScale; scaleY = nextScale }
                    .testTag(nextTag)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0x4C2D343D), Color(0x40161A20))))
                    .border(0.9.dp, GlassBorderSoft, CircleShape)
                    .clickable(
                        interactionSource = nextInteraction,
                        indication = ripple(bounded = true, color = PureWhite),
                        onClick = onNext,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.cd_next),
                    tint = SoftWhite,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/**
 * Hairline vertical progress rail matching the right edge of the reference player panel.
 */
@Composable
fun GlassVerticalProgressRail(
    positionMs: Long,
    durationMs: Long,
    progressFraction: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(42.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = formatTimeMs(positionMs),
            style = MaterialTheme.typography.labelSmall.copy(color = SilverText, fontSize = 10.sp),
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
                .width(10.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val trackW = 2.dp.toPx()
                val clamped = progressFraction.coerceIn(0f, 1f)
                drawLine(
                    color = Color(0x30FFFFFF),
                    start = Offset(cx, 0f),
                    end = Offset(cx, size.height),
                    strokeWidth = trackW,
                    cap = StrokeCap.Round,
                )
                val endY = size.height * clamped
                if (endY > 0f) {
                    drawLine(
                        color = PureWhite,
                        start = Offset(cx, 0f),
                        end = Offset(cx, endY),
                        strokeWidth = trackW,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = Color(0x44FFFFFF),
                        radius = 5.dp.toPx(),
                        center = Offset(cx, endY),
                    )
                    drawCircle(
                        color = PureWhite,
                        radius = 2.5.dp.toPx(),
                        center = Offset(cx, endY),
                    )
                }
            }
        }
        Text(
            text = if (durationMs > 0L) formatTimeMs(durationMs) else "0:00",
            style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText, fontSize = 10.sp),
            maxLines = 1,
        )
    }
}

/**
 * Subtle horizontal progress scrub bar for quick seeking on per-device cards.
 */
@Composable
fun GlassSeekBar(
    progressFraction: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    onSeek((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(3.dp)) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = Color(0x2EFFFFFF),
                size = size,
                cornerRadius = radius,
            )
            val fillW = (size.width * progressFraction.coerceIn(0f, 1f))
            if (fillW > 0f) {
                drawRoundRect(
                    color = PureWhite,
                    size = Size(fillW, size.height),
                    cornerRadius = radius,
                )
                drawCircle(
                    color = PureWhite,
                    radius = 4.5.dp.toPx(),
                    center = Offset(fillW.coerceIn(4.dp.toPx(), size.width - 4.dp.toPx()), size.height / 2f),
                )
            }
        }
    }
}

/**
 * Minimal animated playback equalizer bars (monochrome, ultra-subtle).
 */
@Composable
fun AudioPulseIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "audio_pulse")
    val a1 by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar1",
    )
    val a2 by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar2",
    )
    val a3 by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar3",
    )

    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(if (isPlaying) a1 else 0.25f, if (isPlaying) a2 else 0.4f, if (isPlaying) a3 else 0.25f).forEach { h ->
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight(h)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (isPlaying) PureWhite else MutedGreyText)
            )
        }
    }
}

/**
 * Minimal floating monochrome Liquid Glass bottom navigation bar with EXACTLY TWO buttons:
 * 1. Bluetooth
 * 2. Devices (Audio Studio)
 */
@Composable
fun GlassBottomNav(
    activeTab: MainTab,
    connectedCount: Int,
    isBluetoothEnabled: Boolean,
    isScanning: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "bt_glow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bt_glow_alpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 28.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(
            cornerRadius = 50.dp,
            strong = true,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .height(68.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavGlassTab(
                    label = stringResource(R.string.nav_bluetooth),
                    icon = if (activeTab == MainTab.BLUETOOTH) Icons.Rounded.Bluetooth else Icons.Outlined.Bluetooth,
                    selected = activeTab == MainTab.BLUETOOTH,
                    badgeCount = 0,
                    glowActive = isScanning || isBluetoothEnabled,
                    glowAlpha = if (isScanning) glowAlpha else 0.25f,
                    testTag = "nav_bluetooth_button",
                    onClick = { onSelectTab(MainTab.BLUETOOTH) },
                    modifier = Modifier.weight(1f),
                )

                BottomNavGlassTab(
                    label = stringResource(R.string.nav_devices),
                    icon = if (activeTab == MainTab.DEVICES) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq,
                    selected = activeTab == MainTab.DEVICES,
                    badgeCount = connectedCount,
                    glowActive = false,
                    glowAlpha = 0f,
                    testTag = "nav_devices_button",
                    onClick = { onSelectTab(MainTab.DEVICES) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavGlassTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    glowActive: Boolean,
    glowAlpha: Float,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) Color(0xE8F4F6F8) else Color.Transparent,
        animationSpec = tween(220),
        label = "tab_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) LuminousIconDark else SilverText,
        animationSpec = tween(220),
        label = "tab_fg",
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .testTag(testTag)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = if (selected) LuminousIconDark else PureWhite),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (glowActive && !selected) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .alpha(glowAlpha * 0.45f)
                            .clip(CircleShape)
                            .background(PureWhite)
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = contentColor,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                ),
                maxLines = 1,
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (selected) LuminousIconDark.copy(alpha = 0.14f) else Color(0x33FFFFFF)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = contentColor,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Signal strength bars drawn minimally in monochrome for real Bluetooth RSSI values.
 */
@Composable
fun RssiSignalBars(
    rssiDbm: Int,
    modifier: Modifier = Modifier,
) {
    val strength = when {
        rssiDbm >= -55 -> 4
        rssiDbm >= -68 -> 3
        rssiDbm >= -80 -> 2
        else -> 1
    }
    Row(
        modifier = modifier.height(12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for (i in 1..4) {
            val fraction = i / 4f
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (i <= strength) SoftWhite else Color(0x33FFFFFF))
            )
        }
    }
}

fun categoryIcon(category: BtDeviceCategory): ImageVector = when (category) {
    BtDeviceCategory.HEADPHONES -> Icons.Rounded.Headphones
    BtDeviceCategory.EARBUDS -> Icons.Rounded.Earbuds
    BtDeviceCategory.SPEAKER -> Icons.Rounded.Speaker
    BtDeviceCategory.SOUND_BAR -> Icons.Rounded.SurroundSound
    BtDeviceCategory.CAR_AUDIO -> Icons.Rounded.DirectionsCar
    BtDeviceCategory.PHONE_SPEAKER -> Icons.Rounded.PhoneAndroid
    BtDeviceCategory.OTHER -> Icons.Rounded.BluetoothAudio
}

fun categoryLabel(category: BtDeviceCategory): String = when (category) {
    BtDeviceCategory.HEADPHONES -> "Headphones"
    BtDeviceCategory.EARBUDS -> "Earbuds"
    BtDeviceCategory.SPEAKER -> "Speaker"
    BtDeviceCategory.SOUND_BAR -> "Soundbar"
    BtDeviceCategory.CAR_AUDIO -> "Car Audio"
    BtDeviceCategory.PHONE_SPEAKER -> "Local Output"
    BtDeviceCategory.OTHER -> "Audio Device"
}
