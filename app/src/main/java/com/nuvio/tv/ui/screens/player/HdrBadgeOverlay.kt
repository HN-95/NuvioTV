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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlinx.coroutines.launch

private val BadgeShape = RoundedCornerShape(11.dp)
private val EnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val BadgeBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xD916181E),
        Color(0xE80A0C10)
    )
)
private val DefaultBorderColor = Color(0x30FFFFFF)
private val Hdr10PlusBorderColor = Color(0x5CF2C66D)
private val DefaultTopHighlightColor = Color(0x28FFFFFF)
private val Hdr10PlusTopHighlightColor = Color(0x3DF7DF99)

private const val BADGE_HOLD_DURATION_MS = 4_000L

@Composable
fun HdrBadgeOverlay(
    format: EffectiveHdrFormat?,
    isVisible: Boolean,
    hasDisplayModeAbove: Boolean,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (format == null) return

    val density = LocalDensity.current
    val enterOffsetPx = remember(density) { with(density) { 22.dp.toPx() } }
    val exitOffsetPx = remember(density) { with(density) { 10.dp.toPx() } }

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

    LaunchedEffect(isVisible, format) {
        if (isVisible) {
            if (!isRendered) {
                alpha.snapTo(0f)
                translateX.snapTo(enterOffsetPx)
                scale.snapTo(0.93f)
                sheenProgress.snapTo(-0.5f)
                isRendered = true
            }

            if (alpha.value < 1f) {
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
            onAnimationComplete()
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
    modifier: Modifier = Modifier
) {
    val isHdr10Plus = format == EffectiveHdrFormat.HDR10_PLUS
    val borderColor = if (isHdr10Plus) Hdr10PlusBorderColor else DefaultBorderColor
    val topHighlightColor = if (isHdr10Plus) Hdr10PlusTopHighlightColor else DefaultTopHighlightColor

    Box(
        modifier = modifier
            .clip(BadgeShape)
            .background(BadgeBackgroundBrush)
            .border(width = 1.dp, color = borderColor, shape = BadgeShape)
            .drawWithContent {
                drawContent()
                // Crisp subtle top specular edge inside the glass card
                drawLine(
                    color = topHighlightColor,
                    start = Offset(x = size.height * 0.35f, y = 1.dp.toPx()),
                    end = Offset(x = size.width - size.height * 0.35f, y = 1.dp.toPx()),
                    strokeWidth = 0.75.dp.toPx()
                )
                // One-shot diagonal sheen sweep on entrance (read deferred to Draw phase)
                val sheen = sheenProgress()
                if (sheen in -0.35f..1.35f) {
                    val centerX = size.width * sheen
                    val bandWidth = size.width * 0.42f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            start = Offset(centerX - bandWidth, 0f),
                            end = Offset(centerX + bandWidth, size.height)
                        )
                    )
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
                modifier = Modifier
                    .height(targetFormat.badgeIconHeight())
                    .wrapContentWidth()
            )
        }
    }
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
