package com.luma.music.core.designsystem.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * 6 Selectable Music Bar (Playback Scrubber) Designs.
 * Users can switch anytime in Glass Lab or by long-pressing the Now Playing scrubber.
 */
enum class MusicBarStyle(val displayName: String) {
    CLASSIC_LINE("Line"),
    WAVEFORM("Wave"),
    SQUIGGLY("Squiggly"),
    CAPSULE("Capsule"),
    STUDIO_TICKS("Ticks"),
    SLIM_GLOW("Slim Glow")
}

/**
 * Live state controlled by Glass Lab.
 * Focused on refined matte frosted glass—no shiny water-bubble domes or loud neon clutter.
 */
@Immutable
data class GlassLabConfig(
    val musicBarStyle: MusicBarStyle = MusicBarStyle.WAVEFORM,
    val blurPercent: Float = 0.55f,          // 0f..1f
    val frostPercent: Float = 0.40f,         // 0f..1f matte diffusion density
    val tintPercent: Float = 0.22f,          // 0f..1f dark neutral glass opacity
    val cornerRadiusPercent: Float = 0.55f,  // 0f..1f classic 8.dp..22.dp range
    val ambientGlowPercent: Float = 0.35f,   // 0f..1f restrained album backdrop tint
    val animationSpeed: Float = 1.0f,        // 0.5f..1.5f
    val amoledTrueBlack: Boolean = false,
    val activeAccent: Color = Color(0xFFF4F6FA)
) {
    fun resolveCornerDp(minDp: Dp = 8.dp, maxDp: Dp = 22.dp): Dp =
        minDp + (maxDp - minDp) * cornerRadiusPercent.coerceIn(0f, 1f)
}

val LocalGlassLabConfig = compositionLocalOf { GlassLabConfig() }

/**
 * Flagship Opening, Closing & Navigation Transition Specs for Luma.
 * Designed for crisp 120Hz fluidity and Android 14/15/16 Predictive Back.
 */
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
 * Classic Matte Frosted Liquid Glass container.
 * Uses soft diffused translucent matte fill and a delicate 1px hairline border—never glossy water bubbles.
 */
@Composable
fun MatteGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    isActive: Boolean = false,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalGlassLabConfig.current
    val resolvedShape = shape ?: RoundedCornerShape(config.resolveCornerDp())

    val fillAlpha = (0.05f + config.tintPercent * 0.16f + config.frostPercent * 0.06f) +
        if (isActive) 0.08f else 0f
    val borderAlpha = if (isActive) 0.26f else (0.10f + config.frostPercent * 0.08f)

    Box(
        modifier = modifier
            .clip(resolvedShape)
            .background(Color.White.copy(alpha = fillAlpha.coerceIn(0.05f, 0.28f)))
            .border(
                BorderStroke(0.9.dp, Color.White.copy(alpha = borderAlpha.coerceIn(0.08f, 0.30f))),
                resolvedShape
            ),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Clean, responsive Matte Button with subtle tactile press and optional inline expansion.
 */
@Composable
fun MatteReactiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    expanded: Boolean = false,
    shape: Shape? = null,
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
                onClick = onClick
            ),
        shape = shape,
        isActive = isActive || expanded
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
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
 * Customizable Now Playing Music Bar supporting all 6 classic & modern scrubber designs.
 * Long-press triggers optional quick style-picker sheet.
 */
@Composable
fun LumaMusicBar(
    progress: Float,
    isPlaying: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    style: MusicBarStyle = LocalGlassLabConfig.current.musicBarStyle,
    waveformAmplitudes: List<Float> = emptyList(),
    onLongPressStylePicker: (() -> Unit)? = null
) {
    val activeColor = LocalGlassLabConfig.current.activeAccent
    val inactiveColor = Color.White.copy(alpha = 0.20f)
    val clampedProgress = progress.coerceIn(0f, 1f)

    // Smooth wave phase for SQUIGGLY style (freezes/flattens smoothly when paused)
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

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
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
                val bars = if (waveformAmplitudes.isNotEmpty()) waveformAmplitudes else List(48) { idx ->
                    (0.28f + 0.65f * kotlin.math.abs(sin(idx * 0.55f))).coerceIn(0.2f, 1f)
                }
                val step = w / bars.size
                val barWidth = (step * 0.52f).coerceAtLeast(2.dp.toPx())
                bars.forEachIndexed { index, amp ->
                    val x = index * step + step / 2f
                    val barH = (h * 0.85f * amp).coerceAtLeast(4.dp.toPx())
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
                val stroke = 3.dp.toPx()
                drawLine(inactiveColor, Offset(activeX, midY), Offset(w, midY), stroke, StrokeCap.Round)
                val path = Path()
                val maxAmp = 4.5.dp.toPx() * waveAmplitude
                val wavelength = 24.dp.toPx()
                var x = 0f
                while (x <= activeX) {
                    val y = midY + sin((x / wavelength) * 2f * PI.toFloat() - wavePhase) * maxAmp
                    if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                    x += 2f
                }
                drawPath(path, activeColor, style = Stroke(width = stroke, cap = StrokeCap.Round))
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
                val tickCount = 40
                val step = w / tickCount
                for (i in 0 until tickCount) {
                    val x = i * step + step / 2f
                    val isMajor = i % 5 == 0
                    val tickH = if (isMajor) 14.dp.toPx() else 7.dp.toPx()
                    drawLine(
                        color = if (x <= activeX) activeColor else inactiveColor,
                        start = Offset(x, midY - tickH / 2f),
                        end = Offset(x, midY + tickH / 2f),
                        strokeWidth = 2.dp.toPx(),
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
                drawCircle(activeColor.copy(alpha = 0.28f), radius = 10.dp.toPx(), center = Offset(activeX, midY))
                drawCircle(activeColor, radius = 4.dp.toPx(), center = Offset(activeX, midY))
            }
        }
    }
}
