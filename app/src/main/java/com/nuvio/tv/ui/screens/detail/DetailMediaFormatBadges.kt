package com.nuvio.tv.ui.screens.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.nuvio.tv.R
import com.nuvio.tv.domain.model.DetailAudioFormatBadge
import com.nuvio.tv.domain.model.DetailDynamicRangeBadge
import com.nuvio.tv.domain.model.DetailMediaBadgeStyle
import com.nuvio.tv.domain.model.DetailMediaFormatBadges
import com.nuvio.tv.domain.model.DetailResolutionBadge

@Composable
internal fun DetailMediaFormatBadgeGroup(
    badges: DetailMediaFormatBadges,
    style: DetailMediaBadgeStyle,
    modifier: Modifier = Modifier
) {
    if (!badges.isNotEmpty) return

    when (style) {
        DetailMediaBadgeStyle.OUTLINED -> OutlinedFormatBadges(badges, modifier)
        DetailMediaBadgeStyle.PREMIUM_MARKS -> PremiumMarkFormatBadges(badges, modifier)
        DetailMediaBadgeStyle.FROSTED_GLASS -> FrostedGlassFormatBadges(badges, modifier)
        DetailMediaBadgeStyle.UNIFIED_CAPSULE -> UnifiedCapsuleFormatBadges(badges, modifier)
    }
}

@Composable
private fun OutlinedFormatBadges(
    badges: DetailMediaFormatBadges,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        badges.resolution?.let { res ->
            OutlinedBadgeBox(
                text = res.compactLabel,
                dimmed = res == DetailResolutionBadge.SD
            )
        }
        badges.dynamicRange?.let { dr ->
            OutlinedBadgeBox(
                text = dr.shortLabel,
                showDolbyMark = dr == DetailDynamicRangeBadge.DOLBY_VISION,
                showHdr10PlusPrism = dr == DetailDynamicRangeBadge.HDR10_PLUS,
                dimmed = dr == DetailDynamicRangeBadge.SDR
            )
        }
        badges.audio?.takeIf { it.label.isNotBlank() }?.let { audio ->
            OutlinedBadgeBox(
                text = audio.label,
                showDolbyMark = audio.usesDolbyMark,
                dimmed = audio.channels == "2.0" && !audio.usesDolbyMark
            )
        }
    }
}

@Composable
private fun OutlinedBadgeBox(
    text: String,
    showDolbyMark: Boolean = false,
    showHdr10PlusPrism: Boolean = false,
    dimmed: Boolean = false
) {
    val contentColor = if (dimmed) Color.White.copy(alpha = 0.72f) else Color.White
    val borderColor = if (dimmed) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.46f)
    val shape = RoundedCornerShape(5.dp)

    Row(
        modifier = Modifier
            .height(22.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.04f))
            .border(BorderStroke(1.dp, borderColor), shape)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BadgeMarkIcon(
            showDolbyMark = showDolbyMark,
            showHdr10PlusPrism = showHdr10PlusPrism,
            tint = contentColor
        )
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.35.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun PremiumMarkFormatBadges(
    badges: DetailMediaFormatBadges,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        badges.resolution?.let { res ->
            PremiumBoxMark(
                text = res.compactLabel,
                dimmed = res == DetailResolutionBadge.SD
            )
        }
        badges.dynamicRange?.let { dr ->
            when (dr) {
                DetailDynamicRangeBadge.DOLBY_VISION -> {
                    PremiumOpenMark(
                        text = dr.shortLabel,
                        showDolbyMark = true
                    )
                }
                DetailDynamicRangeBadge.HDR10_PLUS -> {
                    PremiumOpenMark(
                        text = dr.shortLabel,
                        showHdr10PlusPrism = true
                    )
                }
                else -> {
                    PremiumBoxMark(
                        text = dr.shortLabel,
                        dimmed = dr == DetailDynamicRangeBadge.SDR
                    )
                }
            }
        }
        badges.audio?.takeIf { it.label.isNotBlank() }?.let { audio ->
            if (audio.usesDolbyMark) {
                PremiumOpenMark(
                    text = audio.label,
                    showDolbyMark = true
                )
            } else {
                PremiumBoxMark(
                    text = audio.label,
                    dimmed = audio.channels == "2.0"
                )
            }
        }
    }
}

@Composable
private fun PremiumBoxMark(
    text: String,
    dimmed: Boolean = false
) {
    val contentColor = if (dimmed) Color.White.copy(alpha = 0.72f) else Color.White
    val borderColor = if (dimmed) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.88f)
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = Modifier
            .height(20.dp)
            .border(BorderStroke(1.3.dp, borderColor), shape)
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.35.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun PremiumOpenMark(
    text: String,
    showDolbyMark: Boolean = false,
    showHdr10PlusPrism: Boolean = false
) {
    Row(
        modifier = Modifier.height(21.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BadgeMarkIcon(
            showDolbyMark = showDolbyMark,
            showHdr10PlusPrism = showHdr10PlusPrism,
            tint = Color.White
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.9.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun FrostedGlassFormatBadges(
    badges: DetailMediaFormatBadges,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        badges.resolution?.let { res ->
            FrostedGlassPill(
                text = res.expandedLabel,
                topTint = Color.White.copy(alpha = 0.14f),
                bottomTint = Color.White.copy(alpha = 0.05f),
                borderColor = Color.White.copy(alpha = 0.24f),
                textColor = if (res == DetailResolutionBadge.SD) Color.White.copy(alpha = 0.78f) else Color.White
            )
        }
        badges.dynamicRange?.let { dr ->
            when (dr) {
                DetailDynamicRangeBadge.DOLBY_VISION -> FrostedGlassPill(
                    text = dr.fullLabel,
                    showDolbyMark = true,
                    topTint = Color(0xFF6EAFFF).copy(alpha = 0.20f),
                    bottomTint = Color(0xFF6EAFFF).copy(alpha = 0.06f),
                    borderColor = Color(0xFF96C8FF).copy(alpha = 0.45f),
                    textColor = Color.White
                )
                DetailDynamicRangeBadge.HDR10_PLUS -> FrostedGlassPill(
                    text = dr.fullLabel,
                    showHdr10PlusPrism = true,
                    topTint = Color(0xFFF2C66D).copy(alpha = 0.20f),
                    bottomTint = Color(0xFFF2C66D).copy(alpha = 0.06f),
                    borderColor = Color(0xFFF2C66D).copy(alpha = 0.50f),
                    textColor = Color(0xFFFCE2A6)
                )
                DetailDynamicRangeBadge.HDR10,
                DetailDynamicRangeBadge.HLG -> FrostedGlassPill(
                    text = dr.fullLabel,
                    topTint = Color.White.copy(alpha = 0.14f),
                    bottomTint = Color.White.copy(alpha = 0.05f),
                    borderColor = Color.White.copy(alpha = 0.28f),
                    textColor = Color.White
                )
                DetailDynamicRangeBadge.SDR -> FrostedGlassPill(
                    text = dr.fullLabel,
                    topTint = Color.White.copy(alpha = 0.07f),
                    bottomTint = Color.White.copy(alpha = 0.03f),
                    borderColor = Color.White.copy(alpha = 0.16f),
                    textColor = Color.White.copy(alpha = 0.74f)
                )
            }
        }
        badges.audio?.takeIf { it.label.isNotBlank() }?.let { audio ->
            FrostedGlassPill(
                text = audio.label,
                showDolbyMark = audio.usesDolbyMark,
                topTint = Color(0xFFA58CFF).copy(alpha = 0.19f),
                bottomTint = Color(0xFFA58CFF).copy(alpha = 0.06f),
                borderColor = Color(0xFFB9A5FF).copy(alpha = 0.44f),
                textColor = Color.White
            )
        }
    }
}

@Composable
private fun FrostedGlassPill(
    text: String,
    topTint: Color,
    bottomTint: Color,
    borderColor: Color,
    textColor: Color,
    showDolbyMark: Boolean = false,
    showHdr10PlusPrism: Boolean = false
) {
    val shape = RoundedCornerShape(7.dp)
    Row(
        modifier = Modifier
            .height(23.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topTint, bottomTint)))
            .border(BorderStroke(1.dp, borderColor), shape)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BadgeMarkIcon(
            showDolbyMark = showDolbyMark,
            showHdr10PlusPrism = showHdr10PlusPrism,
            tint = textColor
        )
        Text(
            text = text,
            color = textColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun UnifiedCapsuleFormatBadges(
    badges: DetailMediaFormatBadges,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    val items = buildList<@Composable () -> Unit> {
        badges.resolution?.let { res ->
            add {
                Text(
                    text = res.compactLabel,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.35.sp,
                    maxLines = 1
                )
            }
        }
        badges.dynamicRange?.let { dr ->
            add {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BadgeMarkIcon(
                        showDolbyMark = dr == DetailDynamicRangeBadge.DOLBY_VISION,
                        showHdr10PlusPrism = dr == DetailDynamicRangeBadge.HDR10_PLUS,
                        tint = Color.White
                    )
                    Text(
                        text = dr.shortLabel,
                        color = if (dr == DetailDynamicRangeBadge.SDR) Color.White.copy(alpha = 0.78f) else Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.35.sp,
                        maxLines = 1
                    )
                }
            }
        }
        badges.audio?.takeIf { it.label.isNotBlank() }?.let { audio ->
            add {
                UnifiedAudioSegment(audio)
            }
        }
    }

    if (items.isEmpty()) return

    Row(
        modifier = modifier
            .height(22.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)), shape)
            .padding(horizontal = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, renderItem ->
            renderItem()
            if (index < items.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(10.dp)
                        .background(Color.White.copy(alpha = 0.36f))
                )
            }
        }
    }
}

@Composable
private fun UnifiedAudioSegment(audio: DetailAudioFormatBadge) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (audio.usesDolbyMark) {
            BadgeMarkIcon(showDolbyMark = true, tint = Color.White)
        }
        Text(
            text = audio.label,
            color = Color.White,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.35.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun BadgeMarkIcon(
    showDolbyMark: Boolean = false,
    showHdr10PlusPrism: Boolean = false,
    tint: Color = Color.White
) {
    when {
        showDolbyMark -> Image(
            painter = painterResource(id = R.drawable.ic_dolby_mark),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(width = 13.dp, height = 9.dp)
        )
        showHdr10PlusPrism -> Image(
            painter = painterResource(id = R.drawable.ic_hdr10_plus_prism),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(width = 12.dp, height = 10.dp)
        )
    }
}
