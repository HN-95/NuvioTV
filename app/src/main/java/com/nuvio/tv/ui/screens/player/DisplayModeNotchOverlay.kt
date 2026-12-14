@file:OptIn(androidx.tv.material3.ExperimentalTvMaterial3Api::class)

package com.nuvio.tv.ui.screens.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.util.keepLtr
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val NotchEnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val NotchTopOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 0f)

// Elevated dark obsidian-slate glass fill: stays dark over bright scenes while
// remaining clearly distinguishable against pure #000000 black letterbox bars.
private val NotchFillColors = listOf(
    Color(0xF2202633),
    Color(0xF5141822)
)
private val NotchRimColors = listOf(
    Color(0x28FFFFFF),
    Color(0x56FFFFFF),
    Color(0x64FFFFFF),
    Color(0x56FFFFFF),
    Color(0x28FFFFFF)
)

// Lifecycle durations synchronized with HdrBadgeOverlay.
private const val NOTCH_ENTER_ALPHA_MS = 300
private const val NOTCH_ENTER_MORPH_MS = 360
private const val NOTCH_CONTENT_DELAY_MS = 100L
private const val NOTCH_CONTENT_FADE_IN_MS = 220
private const val NOTCH_SHEEN_DURATION_MS = 620
private const val NOTCH_HOLD_DURATION_MS = 4_000L
private const val NOTCH_EXIT_CONTENT_MS = 160
private const val NOTCH_EXIT_DURATION_MS = 260

private const val NOTCH_ENTER_SCALE_X = 0.62f
private const val NOTCH_ENTER_SCALE_Y = 0.86f
private const val NOTCH_EXIT_SCALE_X = 0.72f
private const val NOTCH_EXIT_SCALE_Y = 0.88f
private const val NOTCH_WARMUP_ALPHA = 0.001f

@Composable
fun DisplayModeNotchOverlay(
    info: DisplayModeInfo?,
    isVisible: Boolean,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier,
    brightnessFactor: Float = 1f,
    deferEntrance: Boolean = false
) {
    if (info == null) return

    val density = LocalDensity.current
    val enterOffsetPx = remember(density) { with(density) { 26.dp.toPx() } }
    val exitOffsetPx = remember(density) { with(density) { 18.dp.toPx() } }
    val currentDeferEntranceState = rememberUpdatedState(deferEntrance)
    val currentOnAnimationComplete by rememberUpdatedState(onAnimationComplete)

    var isRendered by remember { mutableStateOf(false) }
    val alpha = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val translateY = remember { Animatable(-enterOffsetPx) }
    val scaleX = remember { Animatable(NOTCH_ENTER_SCALE_X) }
    val scaleY = remember { Animatable(NOTCH_ENTER_SCALE_Y) }
    val sheenProgress = remember { Animatable(-0.5f) }

    LaunchedEffect(isVisible, info) {
        if (isVisible) {
            val wasDeferred = currentDeferEntranceState.value
            if (!isRendered) {
                alpha.snapTo(NOTCH_WARMUP_ALPHA)
                contentAlpha.snapTo(0f)
                translateY.snapTo(-enterOffsetPx)
                scaleX.snapTo(NOTCH_ENTER_SCALE_X)
                scaleY.snapTo(NOTCH_ENTER_SCALE_Y)
                sheenProgress.snapTo(-0.5f)
                isRendered = true
                // Submit one invisible warm-up frame so drawWithCache paths and shaders
                // compile before frame 1 of the entrance tween starts ticking.
                withFrameNanos { }
            }
            if (wasDeferred) {
                snapshotFlow { currentDeferEntranceState.value }.first { !it }
            }
            if (alpha.value < 1f) {
                withFrameNanos { }
                val enterAlpha = launch {
                    alpha.animateTo(1f, tween(durationMillis = NOTCH_ENTER_ALPHA_MS, easing = FastOutSlowInEasing))
                }
                val enterDrop = launch {
                    translateY.animateTo(0f, tween(durationMillis = NOTCH_ENTER_MORPH_MS, easing = NotchEnterEasing))
                }
                val enterScaleX = launch {
                    scaleX.animateTo(1f, tween(durationMillis = NOTCH_ENTER_MORPH_MS, easing = NotchEnterEasing))
                }
                val enterScaleY = launch {
                    scaleY.animateTo(1f, tween(durationMillis = NOTCH_ENTER_MORPH_MS, easing = NotchEnterEasing))
                }
                val enterContent = launch {
                    delay(NOTCH_CONTENT_DELAY_MS)
                    contentAlpha.animateTo(
                        1f,
                        tween(durationMillis = NOTCH_CONTENT_FADE_IN_MS, easing = FastOutSlowInEasing)
                    )
                }
                enterAlpha.join()
                enterDrop.join()
                enterScaleX.join()
                enterScaleY.join()
                enterContent.join()
            } else if (contentAlpha.value < 1f) {
                contentAlpha.animateTo(
                    1f,
                    tween(durationMillis = NOTCH_CONTENT_FADE_IN_MS, easing = FastOutSlowInEasing)
                )
            }

            // One-shot diagonal sheen sweep across the notch; stops immediately when finished.
            sheenProgress.snapTo(-0.5f)
            sheenProgress.animateTo(
                targetValue = 1.5f,
                animationSpec = tween(durationMillis = NOTCH_SHEEN_DURATION_MS, easing = FastOutSlowInEasing)
            )

            delay(NOTCH_HOLD_DURATION_MS)

            val exitContent = launch {
                contentAlpha.animateTo(
                    0f,
                    tween(durationMillis = NOTCH_EXIT_CONTENT_MS, easing = FastOutSlowInEasing)
                )
            }
            val exitAlpha = launch {
                alpha.animateTo(0f, tween(durationMillis = NOTCH_EXIT_DURATION_MS, easing = FastOutSlowInEasing))
            }
            val exitRetract = launch {
                translateY.animateTo(
                    -exitOffsetPx,
                    tween(durationMillis = NOTCH_EXIT_DURATION_MS, easing = FastOutSlowInEasing)
                )
            }
            val exitScaleX = launch {
                scaleX.animateTo(
                    NOTCH_EXIT_SCALE_X,
                    tween(durationMillis = NOTCH_EXIT_DURATION_MS, easing = FastOutSlowInEasing)
                )
            }
            val exitScaleY = launch {
                scaleY.animateTo(
                    NOTCH_EXIT_SCALE_Y,
                    tween(durationMillis = NOTCH_EXIT_DURATION_MS, easing = FastOutSlowInEasing)
                )
            }
            exitContent.join()
            exitAlpha.join()
            exitRetract.join()
            exitScaleX.join()
            exitScaleY.join()

            isRendered = false
            currentOnAnimationComplete()
        } else {
            isRendered = false
            alpha.snapTo(0f)
            contentAlpha.snapTo(0f)
            translateY.snapTo(-enterOffsetPx)
            scaleX.snapTo(NOTCH_ENTER_SCALE_X)
            scaleY.snapTo(NOTCH_ENTER_SCALE_Y)
            sheenProgress.snapTo(-0.5f)
        }
    }

    if (!isRendered) return

    val resolutionLabel = remember(info.width, info.height) {
        formatResolutionTier(info.width, info.height)
    }
    val refreshLabel = remember(info.refreshRate) {
        formatNotchHz(info.refreshRate)
    }
    val statusMessage = info.statusMessage?.takeIf { it.isNotBlank() }

    Column(
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha.value
                this.translationY = translateY.value
                this.scaleX = scaleX.value
                this.scaleY = scaleY.value
                this.transformOrigin = NotchTopOrigin
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DisplayModeNotchCard(
            resolutionLabel = resolutionLabel,
            refreshLabel = refreshLabel,
            brightnessFactor = brightnessFactor,
            contentAlpha = { contentAlpha.value },
            sheenProgress = { sheenProgress.value }
        )

        if (statusMessage != null) {
            Text(
                text = statusMessage,
                fontSize = 11.sp,
                color = NuvioTheme.colors.Secondary.scaleNotchRgb(brightnessFactor),
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .graphicsLayer { this.alpha = contentAlpha.value }
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xD9141822).scaleNotchRgb(brightnessFactor))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
internal fun DisplayModeNotchCard(
    resolutionLabel: String,
    refreshLabel: String,
    modifier: Modifier = Modifier,
    brightnessFactor: Float = 1f,
    contentAlpha: () -> Float = { 1f },
    sheenProgress: () -> Float = { -0.5f }
) {
    val accentColor = NuvioTheme.colors.Secondary
    val fillColors = remember(brightnessFactor) {
        if (brightnessFactor >= 1f) NotchFillColors else NotchFillColors.map { it.scaleNotchRgb(brightnessFactor) }
    }
    val rimColors = remember(brightnessFactor) {
        if (brightnessFactor >= 1f) NotchRimColors else NotchRimColors.map { it.scaleNotchRgb(brightnessFactor) }
    }
    val dimmedAccentColor = accentColor.scaleNotchRgb(brightnessFactor)
    val dimmedWhite = Color.White.scaleNotchRgb(brightnessFactor)

    Box(
        modifier = modifier
            .drawWithCache {
                val w = size.width
                val h = size.height
                val earR = 12.dp.toPx().coerceAtMost(h * 0.48f).coerceAtMost(w * 0.16f)
                val botR = 13.dp.toPx().coerceAtMost(h - earR).coerceAtMost((w - earR * 2f) * 0.35f)
                val strokeWidth = 1.dp.toPx()
                val halfStroke = strokeWidth / 2f

                // Unified closed notch silhouette: concave shoulders flowing from y = 0
                // down into rounded bottom corners.
                val fillPath = Path().apply {
                    moveTo(0f, 0f)
                    quadraticTo(earR, 0f, earR, earR)
                    lineTo(earR, h - botR)
                    quadraticTo(earR, h, earR + botR, h)
                    lineTo(w - earR - botR, h)
                    quadraticTo(w - earR, h, w - earR, h - botR)
                    lineTo(w - earR, earR)
                    quadraticTo(w - earR, 0f, w, 0f)
                    close()
                }

                // Exposed outer contour only (omits the flush top edge at y = 0).
                val rimPath = Path().apply {
                    moveTo(halfStroke, halfStroke)
                    quadraticTo(earR + halfStroke, halfStroke, earR + halfStroke, earR)
                    lineTo(earR + halfStroke, h - botR)
                    quadraticTo(earR + halfStroke, h - halfStroke, earR + botR, h - halfStroke)
                    lineTo(w - earR - botR, h - halfStroke)
                    quadraticTo(w - earR - halfStroke, h - halfStroke, w - earR - halfStroke, h - botR)
                    lineTo(w - earR - halfStroke, earR)
                    quadraticTo(w - earR - halfStroke, halfStroke, w - halfStroke, halfStroke)
                }

                val fillBrush = Brush.verticalGradient(
                    colors = fillColors,
                    startY = 0f,
                    endY = h
                )
                val rimBrush = Brush.horizontalGradient(
                    colors = rimColors,
                    startX = 0f,
                    endX = w
                )
                val bandWidth = w * 0.42f
                val sheenBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        dimmedWhite.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    start = Offset(-bandWidth, 0f),
                    end = Offset(bandWidth, h)
                )
                val accentHalfWidth = 28.dp.toPx().coerceAtMost((w - earR * 2f - botR * 2f) * 0.45f)
                val accentStartX = (w / 2f) - accentHalfWidth
                val accentEndX = (w / 2f) + accentHalfWidth
                val accentBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        dimmedAccentColor.copy(alpha = 0.92f),
                        Color.Transparent
                    ),
                    startX = accentStartX,
                    endX = accentEndX
                )
                val accentThickness = 1.75.dp.toPx()

                onDrawWithContent {
                    // 1. Dark elevated glass fill
                    drawPath(path = fillPath, brush = fillBrush)

                    // 2. One-shot diagonal sheen clipped to notch silhouette (only clip while active)
                    val sheen = sheenProgress()
                    if (sheen in -0.35f..1.35f) {
                        val centerX = w * sheen
                        clipPath(fillPath) {
                            translate(left = centerX) {
                                drawRect(
                                    brush = sheenBrush,
                                    topLeft = Offset(-centerX, 0f),
                                    size = size
                                )
                            }
                        }
                    }

                    // 3. Crisp frosted outer contour so the notch stays defined on pure black letterboxes
                    drawPath(
                        path = rimPath,
                        brush = rimBrush,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // 4. Signature Style 4 subtle centered bottom accent hairline
                    if (accentHalfWidth > 0f) {
                        drawLine(
                            brush = accentBrush,
                            start = Offset(accentStartX, h - accentThickness * 0.5f),
                            end = Offset(accentEndX, h - accentThickness * 0.5f),
                            strokeWidth = accentThickness,
                            cap = StrokeCap.Round
                        )
                    }

                    drawContent()
                }
            }
            // Extra horizontal padding accounts for the 12.dp concave ears on both sides.
            .padding(start = 30.dp, end = 30.dp, top = 5.dp, bottom = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.graphicsLayer { this.alpha = contentAlpha() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = resolutionLabel.keepLtr(),
                fontSize = 12.sp,
                color = dimmedWhite,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "•",
                fontSize = 11.sp,
                color = dimmedWhite.copy(alpha = 0.42f),
                fontWeight = FontWeight.Medium
            )
            Text(
                text = refreshLabel.keepLtr(),
                fontSize = 12.sp,
                color = dimmedWhite.copy(alpha = 0.88f),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            )
        }
    }
}

private fun Color.scaleNotchRgb(factor: Float): Color {
    if (factor >= 1f) return this
    val s = factor.coerceIn(0f, 1f)
    return copy(red = red * s, green = green * s, blue = blue * s)
}

internal fun formatResolutionTier(width: Int, height: Int): String = when {
    width >= 7680 || height >= 4320 -> "8K"
    width >= 3840 || height >= 2160 -> "4K"
    width >= 2560 || height >= 1440 -> "2K"
    width >= 1920 || height >= 1080 -> "FHD"
    width >= 1280 || height >= 720 -> "HD"
    else -> "SD"
}

internal fun formatNotchHz(rate: Float): String {
    val rounded = (rate * 1000f).roundToInt() / 1000f
    val whole = rounded.roundToInt()
    val display = if (abs(rounded - whole.toFloat()) < 0.01f) {
        whole.toString()
    } else {
        String.format(Locale.US, "%.3f", rounded)
    }
    return "$display Hz"
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 360, heightDp = 180)
@Composable
private fun DisplayModeNotchOnPureBlackLetterboxPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        DisplayModeNotchCard(
            resolutionLabel = "4K",
            refreshLabel = "23.976 Hz",
            sheenProgress = { 0.45f }
        )
        DisplayModeNotchCard(
            resolutionLabel = "FHD",
            refreshLabel = "60 Hz",
            sheenProgress = { -0.5f }
        )
        DisplayModeNotchCard(
            resolutionLabel = "HD",
            refreshLabel = "59.940 Hz",
            sheenProgress = { -0.5f }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF2B3B54, widthDp = 360, heightDp = 80)
@Composable
private fun DisplayModeNotchOnBrightScenePreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2B3B54)),
        contentAlignment = Alignment.TopCenter
    ) {
        DisplayModeNotchCard(
            resolutionLabel = "4K",
            refreshLabel = "23.976 Hz",
            sheenProgress = { 0.45f }
        )
    }
}
