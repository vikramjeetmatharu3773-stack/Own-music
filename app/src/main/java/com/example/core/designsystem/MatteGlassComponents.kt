package com.example.core.designsystem

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LumaAmoledBlack
import com.example.ui.theme.LumaCanvasDark
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

object LumaTransitions {
    fun screenEnter(speed: Float = 1f): EnterTransition {
        val ms = (300 / speed).toInt().coerceIn(140, 500)
        return fadeIn(tween(ms, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.96f,
                animationSpec = tween(ms, easing = FastOutSlowInEasing)
            )
    }

    fun screenExit(speed: Float = 1f): ExitTransition {
        val ms = (240 / speed).toInt().coerceIn(120, 420)
        return fadeOut(tween(ms, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 0.96f,
                animationSpec = tween(ms, easing = FastOutSlowInEasing)
            )
    }

    fun nowPlayingOpen(speed: Float = 1f): EnterTransition {
        val ms = (340 / speed).toInt().coerceIn(160, 550)
        return slideInVertically(
            initialOffsetY = { (it * 0.14f).toInt() },
            animationSpec = tween(ms, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(ms, easing = FastOutSlowInEasing))
    }

    fun nowPlayingClose(speed: Float = 1f): ExitTransition {
        val ms = (260 / speed).toInt().coerceIn(120, 450)
        return slideOutVertically(
            targetOffsetY = { (it * 0.14f).toInt() },
            animationSpec = tween(ms, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(ms, easing = FastOutSlowInEasing))
    }
}

/**
 * Calm, low-saturation ambient tint background reflecting the active album art
 * without neon glare. Respects AMOLED True Black and Glass Lab Ambient Glow slider.
 */
@Composable
fun AmbientTintBackground(
    tintColor: Color,
    secondaryTint: Color = tintColor,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalGlassLabConfig.current
    val baseColor = if (config.amoledTrueBlack) LumaAmoledBlack else LumaCanvasDark
    val animatedTint by animateColorAsState(
        targetValue = tintColor,
        animationSpec = tween((650 / config.animationSpeed).toInt().coerceIn(250, 950)),
        label = "ambientPrimary"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = secondaryTint,
        animationSpec = tween((650 / config.animationSpeed).toInt().coerceIn(250, 950)),
        label = "ambientSecondary"
    )
    val glowAlpha = (config.ambientGlowPercent * if (config.amoledTrueBlack) 0.24f else 0.42f)
        .coerceIn(0f, 0.50f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
            .drawBehind {
                if (glowAlpha > 0.01f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animatedTint.copy(alpha = glowAlpha),
                                animatedSecondary.copy(alpha = glowAlpha * 0.35f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.35f, size.height * 0.14f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animatedSecondary.copy(alpha = glowAlpha * 0.26f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.38f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                }
            },
        content = content
    )
}

/**
 * Refined Matte Frosted Liquid Glass surface: soft translucent neutral fill + subtle
 * hairline border with zero shiny water-bubble gloss.
 */
@Composable
fun MatteGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    isActive: Boolean = false,
    darkBackdrop: Boolean = false,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalGlassLabConfig.current
    val resolvedShape = shape ?: RoundedCornerShape(config.resolveCornerDp())

    val fillAlpha = if (darkBackdrop) {
        (0.58f + config.tintPercent * 0.28f + config.frostPercent * 0.08f).coerceIn(0.45f, 0.90f)
    } else {
        (0.05f + config.tintPercent * 0.16f + config.frostPercent * 0.06f + if (isActive) 0.08f else 0f)
            .coerceIn(0.05f, 0.28f)
    }
    val borderAlpha = if (isActive) 0.26f else (0.10f + config.frostPercent * 0.08f)
    val baseFill = if (darkBackdrop) Color(0xFF151922) else Color.White

    Box(
        modifier = modifier
            .clip(resolvedShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        baseFill.copy(alpha = (fillAlpha + if (darkBackdrop) 0.03f else 0.02f).coerceAtMost(0.92f)),
                        baseFill.copy(alpha = fillAlpha)
                    )
                )
            )
            .border(
                BorderStroke(0.85.dp, Color.White.copy(alpha = borderAlpha.coerceIn(0.08f, 0.30f))),
                resolvedShape
            ),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Tactile Matte Glass button with subtle press compression (0.97f) and optional inline expansion.
 */
@Composable
fun MatteReactiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    expanded: Boolean = false,
    shape: Shape? = null,
    horizontalPadding: Dp = 14.dp,
    verticalPadding: Dp = 10.dp,
    expandedContent: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 500f),
        label = "mattePressScale"
    )

    MatteGlassSurface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .animateContentSize(
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 400f)
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        isPressed = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        waitForUpOrCancellation()
                        isPressed = false
                    }
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        isActive = isActive || expanded
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
            if (expanded && expandedContent != null) {
                expandedContent()
            }
        }
    }
}

/**
 * Clean circular Matte Glass icon button guaranteeing a minimum 48dp touch target.
 */
@Composable
fun MatteIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualSize: Dp = 40.dp,
    filledWhite: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "matteIconPress"
    )
    val accent = LocalGlassLabConfig.current.activeAccent

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        waitForUpOrCancellation()
                        pressed = false
                    }
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (filledWhite) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .size(visualSize)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center,
                content = content
            )
        } else {
            MatteGlassSurface(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .size(visualSize),
                shape = CircleShape,
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    }
}

/**
 * Classic minimal white horizontal slider matching the Glass Lab & Equalizer mockup.
 */
@Composable
fun MatteSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val activeColor = LocalGlassLabConfig.current.activeAccent
    val inactiveColor = Color.White.copy(alpha = 0.16f)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    var isDragging by remember { mutableStateOf(false) }
    val thumbRadiusDp by animateFloatAsState(
        targetValue = if (isDragging) 9.5f else 7.5f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "sliderThumb"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(valueRange, onValueChange) {
                detectTapGestures { offset ->
                    val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + f * span)
                    onValueChangeFinished?.invoke()
                }
            }
            .pointerInput(valueRange, onValueChange) {
                detectHorizontalDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        onValueChangeFinished?.invoke()
                    },
                    onDragCancel = { isDragging = false }
                ) { change, _ ->
                    change.consume()
                    val f = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + f * span)
                }
            }
    ) {
        val midY = size.height / 2f
        val pad = 9.dp.toPx()
        val usable = (size.width - pad * 2).coerceAtLeast(1f)
        val activeX = pad + usable * fraction
        val trackH = 3.2.dp.toPx()

        drawLine(
            color = inactiveColor,
            start = Offset(pad, midY),
            end = Offset(size.width - pad, midY),
            strokeWidth = trackH,
            cap = StrokeCap.Round
        )
        drawLine(
            color = activeColor,
            start = Offset(pad, midY),
            end = Offset(activeX, midY),
            strokeWidth = trackH,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White,
            radius = thumbRadiusDp.dp.toPx(),
            center = Offset(activeX, midY)
        )
    }
}

/**
 * Clean vertical Equalizer slider with monochrome studio precision (no rainbow neon bars).
 */
@Composable
fun MatteVerticalEqSlider(
    value: Float, // -1f..1f
    onValueChange: (Float) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val activeColor = if (enabled) LocalGlassLabConfig.current.activeAccent else Color.White.copy(alpha = 0.35f)
    val railColor = Color.White.copy(alpha = if (enabled) 0.18f else 0.08f)
    val fraction = ((value + 1f) / 2f).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .width(44.dp)
            .height(176.dp)
            .pointerInput(enabled, onValueChange) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val pad = 14.dp.toPx()
                    val usable = (size.height - pad * 2).coerceAtLeast(1f)
                    val f = (1f - ((offset.y - pad) / usable)).coerceIn(0f, 1f)
                    onValueChange(f * 2f - 1f)
                }
            }
            .pointerInput(enabled, onValueChange) {
                if (!enabled) return@pointerInput
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val pad = 14.dp.toPx()
                    val usable = (size.height - pad * 2).coerceAtLeast(1f)
                    val f = (1f - ((change.position.y - pad) / usable)).coerceIn(0f, 1f)
                    onValueChange(f * 2f - 1f)
                }
            }
    ) {
        val midX = size.width / 2f
        val pad = 14.dp.toPx()
        val topY = pad
        val bottomY = size.height - pad
        val thumbY = bottomY - (bottomY - topY) * fraction
        val trackW = 3.5.dp.toPx()

        drawLine(
            color = railColor,
            start = Offset(midX, topY),
            end = Offset(midX, bottomY),
            strokeWidth = trackW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = activeColor,
            start = Offset(midX, bottomY),
            end = Offset(midX, thumbY),
            strokeWidth = trackW,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.45f),
            radius = 7.dp.toPx(),
            center = Offset(midX, thumbY)
        )
    }
}

/**
 * All 6 Customizable Music Bar (Playback Scrubber) designs:
 * Line, Wave, Squiggly, Capsule, Ticks, Slim Glow.
 */
@Composable
fun LumaMusicBar(
    progress: Float,
    isPlaying: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    style: MusicBarStyle = LocalGlassLabConfig.current.musicBarStyle,
    waveformAmplitudes: List<Float> = emptyList(),
    interactive: Boolean = true,
    onLongPressStylePicker: (() -> Unit)? = null
) {
    val activeColor = LocalGlassLabConfig.current.activeAccent
    val inactiveColor = Color.White.copy(alpha = 0.22f)
    val clampedProgress = progress.coerceIn(0f, 1f)

    val infiniteTransition = rememberInfiniteTransition(label = "squigglyPhase")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val waveAmplitude by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(300),
        label = "waveAmp"
    )

    val gestureMod = if (interactive) {
        Modifier
            .pointerInput(onSeek, onLongPressStylePicker) {
                detectTapGestures(
                    onTap = { offset ->
                        onSeek((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                    },
                    onLongPress = { onLongPressStylePicker?.invoke() }
                )
            }
            .pointerInput(onSeek) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    onSeek((change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                }
            }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .then(gestureMod)
    ) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val activeX = w * clampedProgress

        when (style) {
            MusicBarStyle.CLASSIC_LINE -> {
                val stroke = 3.dp.toPx()
                drawLine(inactiveColor, Offset(0f, midY), Offset(w, midY), stroke, StrokeCap.Round)
                drawLine(activeColor, Offset(0f, midY), Offset(activeX, midY), stroke, StrokeCap.Round)
                drawCircle(activeColor, radius = 6.dp.toPx(), center = Offset(activeX, midY))
            }

            MusicBarStyle.WAVEFORM -> {
                val bars = if (waveformAmplitudes.isNotEmpty()) waveformAmplitudes else List(46) { idx ->
                    (0.24f + 0.72f * abs(sin(idx * 0.62f) * sin(idx * 0.21f + 0.9f))).coerceIn(0.18f, 1f)
                }
                val step = w / bars.size
                val barWidth = (step * 0.50f).coerceAtLeast(2.dp.toPx())
                bars.forEachIndexed { index, amp ->
                    val x = index * step + step / 2f
                    val barH = (h * 0.86f * amp).coerceAtLeast(4.dp.toPx())
                    val color = if (x <= activeX) activeColor else inactiveColor
                    drawLine(
                        color = color,
                        start = Offset(x, midY - barH / 2f),
                        end = Offset(x, midY + barH / 2f),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            MusicBarStyle.SQUIGGLY -> {
                val stroke = 2.8.dp.toPx()
                drawLine(inactiveColor, Offset(activeX, midY), Offset(w, midY), stroke, StrokeCap.Round)
                val path = Path()
                val maxAmp = 4.2.dp.toPx() * waveAmplitude
                val wavelength = 22.dp.toPx()
                var x = 0f
                var first = true
                while (x <= activeX) {
                    val y = midY + sin((x / wavelength) * 2f * PI.toFloat() - wavePhase) * maxAmp
                    if (first) {
                        path.moveTo(x, y)
                        first = false
                    } else {
                        path.lineTo(x, y)
                    }
                    x += 2f
                }
                if (!first) {
                    drawPath(path, activeColor, style = Stroke(width = stroke, cap = StrokeCap.Round))
                }
                drawCircle(activeColor, radius = 5.5.dp.toPx(), center = Offset(activeX, midY))
            }

            MusicBarStyle.CAPSULE -> {
                val barH = 9.dp.toPx()
                val top = midY - barH / 2f
                val radius = CornerRadius(barH / 2f, barH / 2f)
                drawRoundRect(inactiveColor, Offset(0f, top), Size(w, barH), radius)
                drawRoundRect(activeColor, Offset(0f, top), Size(activeX.coerceAtLeast(barH), barH), radius)
            }

            MusicBarStyle.STUDIO_TICKS -> {
                val tickCount = 38
                val step = w / tickCount
                for (i in 0 until tickCount) {
                    val x = i * step + step / 2f
                    val isMajor = i % 5 == 0
                    val tickH = if (isMajor) 16.dp.toPx() else 8.dp.toPx()
                    drawLine(
                        color = if (x <= activeX) activeColor else inactiveColor,
                        start = Offset(x, midY - tickH / 2f),
                        end = Offset(x, midY + tickH / 2f),
                        strokeWidth = 1.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawLine(
                    color = activeColor,
                    start = Offset(activeX, midY - 12.dp.toPx()),
                    end = Offset(activeX, midY + 12.dp.toPx()),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            MusicBarStyle.SLIM_GLOW -> {
                val stroke = 2.dp.toPx()
                drawLine(inactiveColor, Offset(0f, midY), Offset(w, midY), stroke, StrokeCap.Round)
                drawLine(activeColor, Offset(0f, midY), Offset(activeX, midY), stroke, StrokeCap.Round)
                drawCircle(activeColor.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = Offset(activeX, midY))
                drawCircle(activeColor, radius = 4.dp.toPx(), center = Offset(activeX, midY))
            }
        }
    }
}
