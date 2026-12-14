package com.nuvio.tv.ui.screens.player

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.tv.R
import com.nuvio.tv.ui.theme.NuvioTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val BadgeShape = RoundedCornerShape(11.dp)
private val EnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val BadgeBackgroundColors = listOf(
    Color(0xD916181E),
    Color(0xE80A0C10)
)
private val BadgeBackgroundBrush = Brush.verticalGradient(colors = BadgeBackgroundColors)
private val DefaultBorderColor = Color(0x30FFFFFF)
private val Hdr10PlusBorderColor = Color(0x5CF2C66D)
private val DefaultTopHighlightColor = Color(0x28FFFFFF)
private val Hdr10PlusTopHighlightColor = Color(0x3DF7DF99)

private const val BADGE_HOLD_DURATION_MS = 4_000L
private const val BADGE_WARMUP_ALPHA = 0.001f

@Composable
fun HdrBadgeOverlay(
    format: EffectiveHdrFormat?,
    isVisible: Boolean,
    hasDisplayModeAbove: Boolean,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier,
    brightnessFactor: Float = 1f,
    deferEntrance: Boolean = false
) {
    if (format == null) return

    val density = LocalDensity.current
    val enterOffsetPx = remember(density) { with(density) { 22.dp.toPx() } }
    val exitOffsetPx = remember(density) { with(density) { 10.dp.toPx() } }
    val currentDeferEntranceState = rememberUpdatedState(deferEntrance)
    val currentOnAnimationComplete by rememberUpdatedState(onAnimationComplete)

    var isRendered by remember { mutableStateOf(false) }
    val alpha = remember { Animatable(0f) }
    val translateX = remember { Animatable(enterOffsetPx) }
    val scale = remember { Animatable(0.93f) }
    val sheenProgress = remember { Animatable(-0.5f) }

    val topPadding by animateDpAsState(
        targetValue = if (hasDisplayModeAbove) 10.dp else NuvioTheme.spacing.xl,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "hdr_badge_top_padding"
    )

    // Key only on isVisible so late format upgrades (e.g. HDR -> HDR10+ / DV) crossfade
    // seamlessly in-place without cancelling or kinking an in-flight entrance animation.
    LaunchedEffect(isVisible) {
        if (isVisible) {
            val wasDeferred = currentDeferEntranceState.value
            if (!isRendered) {
                alpha.snapTo(BADGE_WARMUP_ALPHA)
                translateX.snapTo(enterOffsetPx)
                scale.snapTo(0.93f)
                sheenProgress.snapTo(-0.5f)
                isRendered = true
                // Submit one invisible warm-up frame so the vector drawable (e.g. HDR10+
                // multi-gradient paths) and sheen shader upload to the GPU before frame 1.
                withFrameNanos { }
            }
            if (wasDeferred) {
                snapshotFlow { currentDeferEntranceState.value }.first { !it }
            }
            if (alpha.value < 1f) {
                withFrameNanos { }
                val enterAlpha = launch {
                    alpha.animateTo(1f, tween(durationMillis = 300, easing = FastOutSlowInEasing))
                }
                val enterSlide = launch {
                    translateX.animateTo(0f, tween(durationMillis = 360, easing = EnterEasing))
                }
                val enterScale = launch {
                    scale.animateTo(1f, tween(durationMillis = 360, easing = EnterEasing))
                }
                enterAlpha.join()
                enterSlide.join()
                enterScale.join()
            }

            // One-shot light glint sweep across the glass pill; stops immediately when finished.
            sheenProgress.snapTo(-0.5f)
            sheenProgress.animateTo(
                targetValue = 1.5f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )

            delay(BADGE_HOLD_DURATION_MS)

            val exitAlpha = launch {
                alpha.animateTo(0f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            val exitSlide = launch {
                translateX.animateTo(exitOffsetPx, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            val exitScale = launch {
                scale.animateTo(0.96f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            exitAlpha.join()
            exitSlide.join()
            exitScale.join()

            isRendered = false
            currentOnAnimationComplete()
        } else {
            isRendered = false
            alpha.snapTo(0f)
            translateX.snapTo(enterOffsetPx)
            scale.snapTo(0.93f)
            sheenProgress.snapTo(-0.5f)
        }
    }

    if (!isRendered) return

    HdrBadgeCard(
        format = format,
        brightnessFactor = brightnessFactor,
        sheenProgress = { sheenProgress.value },
        modifier = modifier
            .padding(top = topPadding, end = NuvioTheme.spacing.xxl)
            .graphicsLayer {
                this.alpha = alpha.value
                this.translationX = translateX.value
                this.scaleX = scale.value
                this.scaleY = scale.value
            }
    )
}

@Composable
internal fun HdrBadgeCard(
    format: EffectiveHdrFormat,
    sheenProgress: () -> Float = { -0.5f },
    modifier: Modifier = Modifier,
    brightnessFactor: Float = 1f
) {
    val isHdr10Plus = format == EffectiveHdrFormat.HDR10_PLUS
    val backgroundBrush = remember(brightnessFactor) {
        if (brightnessFactor >= 1f) {
            BadgeBackgroundBrush
        } else {
            Brush.verticalGradient(colors = BadgeBackgroundColors.map { it.scaleBadgeRgb(brightnessFactor) })
        }
    }
    val borderColor = (if (isHdr10Plus) Hdr10PlusBorderColor else DefaultBorderColor)
        .scaleBadgeRgb(brightnessFactor)
    val topHighlightColor = (if (isHdr10Plus) Hdr10PlusTopHighlightColor else DefaultTopHighlightColor)
        .scaleBadgeRgb(brightnessFactor)
    val sheenColor = Color.White.scaleBadgeRgb(brightnessFactor).copy(alpha = 0.14f)
    val iconColorFilter = remember(brightnessFactor) {
        if (brightnessFactor >= 1f) {
            null
        } else {
            val s = brightnessFactor.coerceIn(0f, 1f)
            ColorFilter.colorMatrix(ColorMatrix().apply { setToScale(s, s, s, 1f) })
        }
    }

    Box(
        modifier = modifier
            .clip(BadgeShape)
            .background(backgroundBrush)
            .border(width = 1.dp, color = borderColor, shape = BadgeShape)
            .drawWithCache {
                val topLineY = 1.dp.toPx()
                val topLineStrokePx = 0.75.dp.toPx()
                val topInset = size.height * 0.35f
                val bandWidth = size.width * 0.42f
                val sheenBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        sheenColor,
                        Color.Transparent
                    ),
                    start = Offset(-bandWidth, 0f),
                    end = Offset(bandWidth, size.height)
                )

                onDrawWithContent {
                    drawContent()
                    // Crisp subtle top specular edge inside the glass card
                    drawLine(
                        color = topHighlightColor,
                        start = Offset(x = topInset, y = topLineY),
                        end = Offset(x = size.width - topInset, y = topLineY),
                        strokeWidth = topLineStrokePx
                    )
                    // One-shot diagonal sheen sweep on entrance (pre-cached shader, translated in Draw phase)
                    val sheen = sheenProgress()
                    if (sheen in -0.35f..1.35f) {
                        val centerX = size.width * sheen
                        translate(left = centerX) {
                            drawRect(
                                brush = sheenBrush,
                                topLeft = Offset(-centerX, 0f),
                                size = size
                            )
                        }
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = format,
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            label = "hdr_badge_icon_crossfade"
        ) { targetFormat ->
            Image(
                painter = painterResource(id = targetFormat.badgeDrawableRes()),
                contentDescription = targetFormat.displayLabel,
                contentScale = ContentScale.FillHeight,
                colorFilter = iconColorFilter,
                modifier = Modifier
                    .height(targetFormat.badgeIconHeight())
                    .wrapContentWidth()
            )
        }
    }
}

private fun Color.scaleBadgeRgb(factor: Float): Color {
    if (factor >= 1f) return this
    val s = factor.coerceIn(0f, 1f)
    return copy(red = red * s, green = green * s, blue = blue * s)
}

@DrawableRes
private fun EffectiveHdrFormat.badgeDrawableRes(): Int = when (this) {
    EffectiveHdrFormat.DOLBY_VISION -> R.drawable.ic_hdr_badge_dolby_vision
    EffectiveHdrFormat.HDR10_PLUS -> R.drawable.ic_hdr_badge_hdr10_plus
    EffectiveHdrFormat.HDR -> R.drawable.ic_hdr_badge_hdr
    EffectiveHdrFormat.HLG -> R.drawable.ic_hdr_badge_hlg
}

private fun EffectiveHdrFormat.badgeIconHeight(): Dp = when (this) {
    EffectiveHdrFormat.DOLBY_VISION -> 19.dp
    EffectiveHdrFormat.HDR10_PLUS -> 22.dp
    EffectiveHdrFormat.HDR -> 17.dp
    EffectiveHdrFormat.HLG -> 17.dp
}

@Preview(showBackground = true, backgroundColor = 0xFF0E131D)
@Composable
private fun HdrBadgeCardsPreview() {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.End
    ) {
        HdrBadgeCard(format = EffectiveHdrFormat.DOLBY_VISION, sheenProgress = { 0.45f })
        HdrBadgeCard(format = EffectiveHdrFormat.HDR10_PLUS, sheenProgress = { 0.45f })
        HdrBadgeCard(format = EffectiveHdrFormat.HDR, sheenProgress = { 0.45f })
        HdrBadgeCard(format = EffectiveHdrFormat.HLG, sheenProgress = { 0.45f })
    }
}
