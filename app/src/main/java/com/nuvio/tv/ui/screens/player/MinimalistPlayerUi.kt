@file:OptIn(
    ExperimentalTvMaterial3Api::class,
    androidx.compose.ui.ExperimentalComposeUiApi::class
)

package com.nuvio.tv.ui.screens.player

import android.text.format.DateFormat
import android.view.KeyEvent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Toc
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusRequester.Companion.Cancel
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nuvio.tv.R
import com.nuvio.tv.data.local.InternalPlayerEngine
import com.nuvio.tv.data.local.NightMode
import com.nuvio.tv.data.local.SubtitleStyleSettings
import com.nuvio.tv.domain.model.MetaCastMember
import com.nuvio.tv.domain.model.StreamBadge
import com.nuvio.tv.domain.model.Subtitle
import com.nuvio.tv.ui.components.LoadingIndicator
import com.nuvio.tv.ui.screens.party.ConfirmDialog
import com.nuvio.tv.ui.screens.player.autosync.AutoSyncPreferences
import com.nuvio.tv.ui.screens.player.autosync.AutoSyncState
import com.nuvio.tv.ui.screens.player.autosync.AutoSyncSyncedSubtitle
import com.nuvio.tv.ui.theme.NuvioMotion
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.util.contentTextDirection
import com.nuvio.tv.ui.util.dpadRepeatThrottle
import com.nuvio.tv.ui.util.isRtlLayout
import com.nuvio.tv.ui.util.keepLtr
import com.nuvio.tv.ui.util.languageCodeToName
import com.nuvio.tv.ui.util.localizeEpisodeTitle
import com.nuvio.tv.ui.util.rememberRawSvgPainter
import com.nuvio.tv.ui.util.toAbsoluteAlignment
import com.nuvio.tv.ui.util.towardEnd
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// =============================================================================
// Style 1 (Apple TV Pure Glass) visual tokens
// =============================================================================

private val MinimalistGlassSurfaceBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xE31C222E),
        Color(0xEC10141C)
    )
)
private val MinimalistCapsuleBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xE8222836),
        Color(0xF0131720)
    )
)
private val MinimalistGlassBorder = Color(0x36FFFFFF)
private val MinimalistGlassTopHighlight = Color(0x30FFFFFF)
private val MinimalistDividerColor = Color(0x22FFFFFF)
private val MinimalistFocusedFill = Color(0x2EFFFFFF)
private val MinimalistFocusedBorder = Color(0x58FFFFFF)
private val MinimalistSelectedFill = Color(0x16FFFFFF)
private val MinimalistPrimaryInk = Color(0xFFF6F8FC)
private val MinimalistSecondaryInk = Color(0xB8E6EBF5)
private val MinimalistTertiaryInk = Color(0x88D0D8E8)
private val MinimalistWhitePillFill = Color(0xFFF5F7FA)
private val MinimalistDarkInk = Color(0xFF0C0F16)
private val MinimalistAccentSky = Color(0xFF7DD3FC)
private val MinimalistSyncedGreen = Color(0xFF4ADE80)
private val MinimalistDrawerShape = RoundedCornerShape(18.dp)
private val MinimalistCapsuleShape = RoundedCornerShape(999.dp)
private val MinimalistDrawerWidth = 324.dp
private val MinimalistSubtitleControlsGap = 8.dp

private const val SUBTITLE_DELAY_HOLD_THRESHOLD_MS = 650L
private const val SUBTITLE_DELAY_HOLD_FAST_THRESHOLD_MS = 1_650L
private const val SUBTITLE_DELAY_HOLD_REPEAT_INTERVAL_MS = 110L
private const val SUBTITLE_DELAY_HOLD_STEP_MS = 200
private const val SUBTITLE_DELAY_HOLD_FAST_STEP_MS = 500

private fun Modifier.minimalistGlassSurface(
    shape: Shape = MinimalistDrawerShape,
    brush: Brush = MinimalistGlassSurfaceBrush
): Modifier = this
    .clip(shape)
    .background(brush)
    .border(width = 1.dp, color = MinimalistGlassBorder, shape = shape)
    .drawWithContent {
        drawContent()
        val inset = 16.dp.toPx().coerceAtMost(size.width * 0.25f)
        drawLine(
            color = MinimalistGlassTopHighlight,
            start = Offset(x = inset, y = 1.dp.toPx()),
            end = Offset(x = size.width - inset, y = 1.dp.toPx()),
            strokeWidth = 0.75.dp.toPx()
        )
    }

// =============================================================================
// Formatting helpers (internal so unit tests can cover them directly)
// =============================================================================

internal fun formatMinimalistDelaySeconds(delayMs: Int, showSignForZero: Boolean = true): String {
    if (delayMs == 0) {
        return if (showSignForZero) "+0.0s" else "0.0s"
    }
    val seconds = delayMs / 1000f
    return if (abs(delayMs) % 100 == 0) {
        String.format(Locale.US, "%+.1fs", seconds)
    } else {
        String.format(Locale.US, "%+.2fs", seconds)
    }
}

internal fun formatMinimalistChannelLayout(channelCount: Int?): String? = when (channelCount) {
    null, 0 -> null
    1 -> "1.0"
    2 -> "2.0"
    6 -> "5.1"
    8 -> "7.1"
    else -> "${channelCount}ch"
}

internal fun formatMinimalistCodecName(rawCodec: String?): String? {
    val codec = rawCodec?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val lower = codec.lowercase(Locale.US)
    return when {
        lower.contains("atmos") -> "Dolby Atmos"
        lower.contains("truehd") || lower.contains("true-hd") || lower.contains("mlp") -> "TrueHD"
        lower.contains("e-ac-3") || lower.contains("eac3") || lower.contains("ec-3") -> "EAC3"
        lower.contains("ac-3") || lower.contains("ac3") -> "AC3"
        lower.contains("dts-hd") || lower.contains("dtshd") -> "DTS-HD"
        lower.contains("dts:x") || lower.contains("dtsx") -> "DTS:X"
        lower.contains("dts") -> "DTS"
        lower.contains("aac") || lower.contains("mp4a") -> "AAC"
        lower.contains("opus") -> "Opus"
        lower.contains("flac") -> "FLAC"
        lower.contains("pcm") -> "PCM"
        else -> codec.uppercase(Locale.US)
    }
}

internal fun formatMinimalistAudioSubtitle(track: TrackInfo): String? {
    val codecLabel = formatMinimalistCodecName(track.codec)
    val channels = formatMinimalistChannelLayout(track.channelCount)
    val nameLower = track.name.lowercase(Locale.US)
    val isAtmos = nameLower.contains("atmos") || (track.codec?.lowercase(Locale.US)?.contains("atmos") == true)

    val parts = buildList {
        if (isAtmos && codecLabel != "Dolby Atmos") {
            add("Dolby Atmos")
        }
        val codecWithChannels = listOfNotNull(codecLabel, channels).joinToString(" ").trim()
        if (codecWithChannels.isNotEmpty()) {
            add(codecWithChannels)
        }
    }
    return parts.joinToString(" • ").takeIf { it.isNotEmpty() }
}

internal fun formatMinimalistAudioPrimaryTitle(track: TrackInfo): String {
    val langName = track.language
        ?.takeIf { it.isNotBlank() && !it.equals("und", ignoreCase = true) }
        ?.let { languageCodeToName(it) }
        ?.takeIf { it.isNotBlank() }
    val rawName = track.name.trim()
    if (langName == null) return rawName.ifBlank { "Audio" }
    if (rawName.isBlank() || rawName.equals(langName, ignoreCase = true)) return langName
    if (rawName.startsWith(langName, ignoreCase = true)) return rawName
    return "$langName • $rawName"
}

internal fun buildMinimalistFormatBadges(
    displayModeInfo: DisplayModeInfo?,
    hdrBadgeFormat: EffectiveHdrFormat?,
    selectedAudioTrack: TrackInfo?
): List<String> = buildList {
    val resolutionLabel = displayModeInfo?.let { info ->
        formatResolutionTier(info.width, info.height)
    }
    val hdrLabel = hdrBadgeFormat?.displayLabel
        ?: displayModeInfo?.hdrFormat?.takeIf { it.isNotBlank() }

    if (resolutionLabel != null && hdrLabel == "HDR") {
        add("$resolutionLabel HDR")
    } else {
        if (resolutionLabel != null) add(resolutionLabel)
        if (hdrLabel != null) add(hdrLabel)
    }

    if (selectedAudioTrack != null) {
        val lowerName = selectedAudioTrack.name.lowercase(Locale.US)
        val lowerCodec = selectedAudioTrack.codec?.lowercase(Locale.US).orEmpty()
        val audioBadge = when {
            lowerName.contains("atmos") || lowerCodec.contains("atmos") -> "Dolby Atmos"
            lowerName.contains("dts:x") || lowerCodec.contains("dtsx") -> "DTS:X"
            else -> listOfNotNull(
                formatMinimalistCodecName(selectedAudioTrack.codec),
                formatMinimalistChannelLayout(selectedAudioTrack.channelCount)
            ).joinToString(" ").takeIf { it.isNotBlank() }
        }
        if (audioBadge != null) add(audioBadge)
    }
}.distinct().take(4)

internal fun formatMinimalistRuntimeMinutes(durationMs: Long): String? {
    if (durationMs <= 0L) return null
    val totalMinutes = (durationMs / 60_000L).toInt().coerceAtLeast(1)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0 && minutes > 0) {
        "${hours}h ${minutes}m"
    } else if (hours > 0) {
        "${hours}h"
    } else {
        "$totalMinutes min"
    }
}

// =============================================================================
// 1. Top Sync Delay Capsule (Style 1 — Dynamic Glass Capsule)
//    Shared by Audio Sync and Subtitle Sync. Settings drawer closes immediately
//    when opened so the user sees the full movie while tuning delay.
// =============================================================================

internal enum class TopSyncMode {
    AUDIO,
    SUBTITLE
}

@Composable
internal fun TopSyncDelayCapsule(
    mode: TopSyncMode,
    delayMs: Int,
    minDelayMs: Int,
    maxDelayMs: Int,
    stepMs: Int,
    onAdjustDelay: (deltaMs: Int) -> Unit,
    onResetDelay: () -> Unit,
    onOpenSyncByLine: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val minusFocusRequester = remember { FocusRequester() }
    val plusFocusRequester = remember { FocusRequester() }
    val resetFocusRequester = remember { FocusRequester() }
    val byLineFocusRequester = remember { FocusRequester() }

    val canDecrease = delayMs > minDelayMs
    val canIncrease = delayMs < maxDelayMs
    val hasByLine = onOpenSyncByLine != null
    val isNonZero = delayMs != 0

    val holdThresholdMs = if (mode == TopSyncMode.AUDIO) {
        AUDIO_DELAY_HOLD_THRESHOLD_MS
    } else {
        SUBTITLE_DELAY_HOLD_THRESHOLD_MS
    }
    val holdFastThresholdMs = if (mode == TopSyncMode.AUDIO) {
        AUDIO_DELAY_HOLD_FAST_THRESHOLD_MS
    } else {
        SUBTITLE_DELAY_HOLD_FAST_THRESHOLD_MS
    }
    val holdIntervalMs = if (mode == TopSyncMode.AUDIO) {
        AUDIO_DELAY_HOLD_REPEAT_INTERVAL_MS
    } else {
        SUBTITLE_DELAY_HOLD_REPEAT_INTERVAL_MS
    }
    val holdStepMs = if (mode == TopSyncMode.AUDIO) {
        AUDIO_DELAY_HOLD_STEP_MS
    } else {
        SUBTITLE_DELAY_HOLD_STEP_MS
    }
    val holdFastStepMs = if (mode == TopSyncMode.AUDIO) {
        AUDIO_DELAY_HOLD_FAST_STEP_MS
    } else {
        SUBTITLE_DELAY_HOLD_FAST_STEP_MS
    }

    LaunchedEffect(mode) {
        delay(60)
        runCatching {
            if (canIncrease) plusFocusRequester.requestFocus()
            else minusFocusRequester.requestFocus()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .minimalistGlassSurface(
                    shape = MinimalistCapsuleShape,
                    brush = MinimalistCapsuleBrush
                )
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Mode badge (icon + uppercase label)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (mode == TopSyncMode.AUDIO) {
                        Icons.Default.GraphicEq
                    } else {
                        Icons.Default.ClosedCaption
                    },
                    contentDescription = null,
                    tint = MinimalistPrimaryInk.copy(alpha = 0.9f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(
                        if (mode == TopSyncMode.AUDIO) {
                            R.string.player_minimalist_sync_audio_title
                        } else {
                            R.string.player_minimalist_sync_subtitle_title
                        }
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = MinimalistSecondaryInk,
                    maxLines = 1,
                    softWrap = false
                )
            }

            CapsuleHairlineDivider()

            // Minus / Value / Plus stepper
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SyncCapsuleStepButton(
                    icon = Icons.Default.Remove,
                    contentDescription = stringResource(R.string.cd_decrease),
                    enabled = canDecrease,
                    focusRequester = minusFocusRequester,
                    leftFocusRequester = minusFocusRequester,
                    rightFocusRequester = if (canIncrease) plusFocusRequester else resetFocusRequester,
                    holdThresholdMs = holdThresholdMs,
                    holdFastThresholdMs = holdFastThresholdMs,
                    holdIntervalMs = holdIntervalMs,
                    holdStepMs = holdStepMs,
                    holdFastStepMs = holdFastStepMs,
                    onClick = { onAdjustDelay(-stepMs) },
                    onHoldTick = { step -> onAdjustDelay(-step) },
                    onBack = onDismiss
                )

                Text(
                    text = formatMinimalistDelaySeconds(delayMs, showSignForZero = true),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isNonZero) MinimalistAccentSky else MinimalistPrimaryInk,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.widthIn(min = 60.dp)
                )

                SyncCapsuleStepButton(
                    icon = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_increase),
                    enabled = canIncrease,
                    focusRequester = plusFocusRequester,
                    leftFocusRequester = if (canDecrease) minusFocusRequester else plusFocusRequester,
                    rightFocusRequester = resetFocusRequester,
                    holdThresholdMs = holdThresholdMs,
                    holdFastThresholdMs = holdFastThresholdMs,
                    holdIntervalMs = holdIntervalMs,
                    holdStepMs = holdStepMs,
                    holdFastStepMs = holdFastStepMs,
                    onClick = { onAdjustDelay(stepMs) },
                    onHoldTick = { step -> onAdjustDelay(step) },
                    onBack = onDismiss
                )
            }

            CapsuleHairlineDivider()

            // Reset pill
            SyncCapsuleActionChip(
                label = stringResource(R.string.subtitle_delay_reset),
                emphasize = false,
                focusRequester = resetFocusRequester,
                leftFocusRequester = if (canIncrease) plusFocusRequester else minusFocusRequester,
                rightFocusRequester = if (hasByLine) byLineFocusRequester else resetFocusRequester,
                onClick = onResetDelay,
                onBack = onDismiss
            )

            // By Line pill (strictly single-line!)
            if (onOpenSyncByLine != null) {
                SyncCapsuleActionChip(
                    label = stringResource(R.string.player_minimalist_sync_by_line),
                    emphasize = true,
                    focusRequester = byLineFocusRequester,
                    leftFocusRequester = resetFocusRequester,
                    rightFocusRequester = byLineFocusRequester,
                    onClick = onOpenSyncByLine,
                    onBack = onDismiss
                )
            }
        }
    }
}

@Composable
private fun CapsuleHairlineDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(20.dp)
            .background(MinimalistDividerColor)
    )
}

@Composable
private fun SyncCapsuleStepButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    focusRequester: FocusRequester,
    leftFocusRequester: FocusRequester,
    rightFocusRequester: FocusRequester,
    holdThresholdMs: Long,
    holdFastThresholdMs: Long,
    holdIntervalMs: Long,
    holdStepMs: Int,
    holdFastStepMs: Int,
    onClick: () -> Unit,
    onHoldTick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val latestOnHoldTick by rememberUpdatedState(onHoldTick)
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed, enabled) {
        if (!isPressed || !enabled) return@LaunchedEffect
        delay(holdThresholdMs)
        var heldMs = holdThresholdMs
        while (isActive) {
            val step = if (heldMs >= holdFastThresholdMs) holdFastStepMs else holdStepMs
            latestOnHoldTick(step)
            delay(holdIntervalMs)
            heldMs += holdIntervalMs
        }
    }

    Card(
        onClick = { if (enabled) onClick() },
        interactionSource = interactionSource,
        modifier = Modifier
            .size(30.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .focusProperties {
                canFocus = enabled
                start = leftFocusRequester
                end = rightFocusRequester
                up = focusRequester
                down = focusRequester
            }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BACK &&
                    keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_UP
                ) {
                    onBack()
                    true
                } else {
                    false
                }
            },
        colors = CardDefaults.colors(
            containerColor = if (enabled) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
            focusedContainerColor = MinimalistWhitePillFill
        ),
        shape = CardDefaults.shape(CircleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = if (enabled) 0.22f else 0.08f)),
                shape = CircleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = CircleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.06f, pressedScale = 0.96f)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = when {
                    !enabled -> Color.White.copy(alpha = 0.30f)
                    isFocused -> MinimalistDarkInk
                    else -> MinimalistPrimaryInk
                },
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SyncCapsuleActionChip(
    label: String,
    emphasize: Boolean,
    focusRequester: FocusRequester,
    leftFocusRequester: FocusRequester,
    rightFocusRequester: FocusRequester,
    onClick: () -> Unit,
    onBack: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = Modifier
            .focusRequester(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .focusProperties {
                start = leftFocusRequester
                end = rightFocusRequester
                up = focusRequester
                down = focusRequester
            }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BACK &&
                    keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_UP
                ) {
                    onBack()
                    true
                } else {
                    false
                }
            },
        colors = CardDefaults.colors(
            containerColor = if (emphasize) {
                Color.White.copy(alpha = 0.14f)
            } else {
                Color.White.copy(alpha = 0.08f)
            },
            focusedContainerColor = MinimalistWhitePillFill
        ),
        shape = CardDefaults.shape(MinimalistCapsuleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(
                    1.dp,
                    if (emphasize) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f)
                ),
                shape = MinimalistCapsuleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = MinimalistCapsuleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.04f, pressedScale = 0.97f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = if (isFocused) MinimalistDarkInk else MinimalistPrimaryInk,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// =============================================================================
// 2. Top-Right Clock Capsule (10:03 AM | ends at 10:16 AM)
// =============================================================================

@Composable
internal fun MinimalistClockCapsule(
    currentTimeText: String,
    endTimeText: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimalistGlassSurface(
                shape = MinimalistCapsuleShape,
                brush = MinimalistCapsuleBrush
            )
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text(
            text = currentTimeText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MinimalistPrimaryInk,
            maxLines = 1,
            softWrap = false
        )
        if (!endTimeText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(12.dp)
                    .background(Color.White.copy(alpha = 0.26f))
            )
            Text(
                text = stringResource(R.string.player_ends_at, endTimeText),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    fontFeatureSettings = "tnum"
                ),
                color = MinimalistSecondaryInk,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun MinimalistClockOverlayHost(
    viewModel: PlayerViewModel,
    playbackSpeed: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val timeFormatter = remember(context) { DateFormat.getTimeFormat(context) }
    val effectiveSpeed = playbackSpeed.takeIf { it > 0f } ?: 1f

    fun computeDisplay(nowMs: Long, timeline: PlaybackTimelineState): Pair<String, String?> {
        val currentText = timeFormatter.format(Date(nowMs))
        if (timeline.isLive) return currentText to null
        val remainingMediaMs = (timeline.duration - timeline.currentPosition).coerceAtLeast(0L)
        val remainingMs = kotlin.math.ceil(remainingMediaMs.toDouble() / effectiveSpeed.toDouble()).toLong()
        val endText = if (timeline.duration > 0L) {
            timeFormatter.format(Date(nowMs + remainingMs))
        } else {
            null
        }
        return currentText to endText
    }

    val initial = remember(viewModel, effectiveSpeed, timeFormatter) {
        computeDisplay(System.currentTimeMillis(), viewModel.playbackTimeline.value)
    }
    var currentTimeText by remember { mutableStateOf(initial.first) }
    var endTimeText by remember { mutableStateOf(initial.second) }

    LaunchedEffect(viewModel, effectiveSpeed, timeFormatter) {
        fun refresh(timeline: PlaybackTimelineState) {
            val (nextCurrent, nextEnd) = computeDisplay(System.currentTimeMillis(), timeline)
            if (currentTimeText != nextCurrent) currentTimeText = nextCurrent
            if (endTimeText != nextEnd) endTimeText = nextEnd
        }
        coroutineScope {
            launch {
                while (true) {
                    val now = System.currentTimeMillis()
                    refresh(viewModel.playbackTimeline.value)
                    val delayMs = (1_000L - (now % 1_000L)).coerceAtLeast(250L)
                    delay(delayMs)
                }
            }
            launch {
                viewModel.playbackTimeline.collect { timeline ->
                    refresh(timeline)
                }
            }
        }
    }

    MinimalistClockCapsule(
        currentTimeText = currentTimeText,
        endTimeText = endTimeText,
        modifier = modifier
    )
}

// =============================================================================
// 3. Top-Right Auto-Sync Status Toast Pill
// =============================================================================

@Composable
internal fun MinimalistAutoSyncToastPill(
    suppressed: Boolean,
    modifier: Modifier = Modifier
) {
    val status by AutoSyncSyncedSubtitle.status.collectAsState()
    var shownState by remember { mutableStateOf<AutoSyncState?>(null) }

    LaunchedEffect(status?.url, status?.state) {
        when (status?.state) {
            AutoSyncState.IN_PROGRESS -> {
                shownState = AutoSyncState.IN_PROGRESS
            }
            AutoSyncState.SYNCED -> {
                shownState = AutoSyncState.SYNCED
                delay(3_500L)
                if (shownState == AutoSyncState.SYNCED) {
                    shownState = null
                }
            }
            else -> {
                shownState = null
            }
        }
    }

    val visible = !suppressed && shownState != null
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(220)) + slideInVertically(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            initialOffsetY = { -it / 2 }
        ),
        exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(
            animationSpec = tween(200),
            targetOffsetY = { -it / 2 }
        ),
        modifier = modifier
    ) {
        val state = shownState
        Row(
            modifier = Modifier
                .minimalistGlassSurface(
                    shape = MinimalistCapsuleShape,
                    brush = MinimalistCapsuleBrush
                )
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state == AutoSyncState.IN_PROGRESS) {
                val infinite = rememberInfiniteTransition(label = "minimalistAutoSyncSpin")
                val angle by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1_100, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "minimalistAutoSyncAngle"
                )
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = MinimalistSecondaryInk,
                    modifier = Modifier
                        .size(15.dp)
                        .graphicsLayer { rotationZ = angle }
                )
                Text(
                    text = stringResource(R.string.player_minimalist_syncing_subtitles),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MinimalistPrimaryInk,
                    maxLines = 1,
                    softWrap = false
                )
            } else if (state == AutoSyncState.SYNCED) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MinimalistSyncedGreen,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = stringResource(R.string.player_minimalist_subtitles_synced),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MinimalistPrimaryInk,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

// =============================================================================
// 4. Minimalist Bottom Control Bar (Style 1 — Apple TV Pure Glass)
// =============================================================================

@Composable
internal fun MinimalistPlayerControlsOverlay(
    uiState: PlayerUiState,
    playerBadges: List<StreamBadge>,
    viewModel: PlayerViewModel,
    playPauseFocusRequester: FocusRequester,
    progressBarFocusRequester: FocusRequester,
    streamInfoFocusRequester: FocusRequester,
    progressBarUpFocusRequester: FocusRequester? = null,
    onPlayPause: () -> Unit,
    onPlayNextEpisode: () -> Unit,
    onShowChaptersPanel: () -> Unit,
    onShowEpisodesPanel: () -> Unit,
    onShowSourcesPanel: () -> Unit,
    onShowPartyPanel: (() -> Unit)?,
    partyActive: Boolean,
    onShowAudioDialog: () -> Unit,
    onShowSubtitleDialog: () -> Unit,
    onToggleSubtitles: () -> Unit,
    onShowSpeedDialog: () -> Unit,
    onShowDiscTitles: () -> Unit,
    onToggleAspectRatio: () -> Unit,
    onSwitchPlayerEngine: () -> Unit,
    onReportPlaybackIssue: () -> Unit,
    onToggleMoreActions: () -> Unit,
    onOpenInExternalPlayer: (() -> Unit)?,
    onShowStreamInfo: () -> Unit,
    onResetHideTimer: () -> Unit,
    onHideControls: () -> Unit,
    reportCodeVisible: Boolean,
    subtitleReportingActive: Boolean = true,
    onSubtitleClearanceChanged: (Float) -> Unit = {},
    onSubtitleTitleBoundsChanged: (Float, Float) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val perfOpt = uiState.playbackPerformanceOptimizationsEnabled
    val density = LocalDensity.current
    val clearanceOffsetPx = with(density) { (28.dp - MinimalistSubtitleControlsGap).toPx() }
    val subtitleGapPx = with(density) { MinimalistSubtitleControlsGap.toPx() }
    val latestClearanceCallback by rememberUpdatedState(onSubtitleClearanceChanged)
    val latestTitleBoundsCallback by rememberUpdatedState(onSubtitleTitleBoundsChanged)
    val titleRights = remember { mutableStateMapOf<String, Float>() }
    var progressBarClearancePx by remember { mutableFloatStateOf(0f) }
    val titleRightPx = titleRights.values.maxOrNull() ?: 0f
    var controlsClearancePx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(subtitleReportingActive, controlsClearancePx) {
        if (subtitleReportingActive && controlsClearancePx > 0f) latestClearanceCallback(controlsClearancePx)
    }
    LaunchedEffect(subtitleReportingActive, progressBarClearancePx, titleRightPx) {
        if (subtitleReportingActive) latestTitleBoundsCallback(progressBarClearancePx, titleRightPx)
    }

    val customSubtitlePainter = rememberRawSvgPainter(R.raw.ic_player_subtitles)
    val customSourcePainter = rememberRawSvgPainter(R.raw.ic_player_source)
    val customAspectPainter = rememberRawSvgPainter(R.raw.ic_player_aspect_ratio)
    val customEpisodesPainter = rememberRawSvgPainter(R.raw.ic_player_episodes)
    var showEngineSwitchConfirm by remember { mutableStateOf(false) }

    val isLivePlayback = if (perfOpt) {
        uiState.isLive
    } else {
        val playbackTimeline by viewModel.playbackTimeline.collectAsState()
        playbackTimeline.isLive
    }
    val progressUpTarget = if (isLivePlayback) {
        progressBarUpFocusRequester ?: playPauseFocusRequester
    } else {
        progressBarFocusRequester
    }

    val selectedAudioTrack = remember(
        uiState.serverAudioTracks,
        uiState.audioTracks,
        uiState.selectedAudioTrackIndex
    ) {
        val tracks = uiState.serverAudioTracks.ifEmpty { uiState.audioTracks }
        tracks.firstOrNull { it.isSelected }
            ?: tracks.firstOrNull { it.index == uiState.selectedAudioTrackIndex }
    }
    val synthesizedBadges = remember(
        uiState.displayModeInfo,
        uiState.hdrBadgeFormat,
        selectedAudioTrack
    ) {
        buildMinimalistFormatBadges(
            displayModeInfo = uiState.displayModeInfo,
            hdrBadgeFormat = uiState.hdrBadgeFormat,
            selectedAudioTrack = selectedAudioTrack
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle top atmospheric scrim for clock readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.50f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Smooth bottom atmospheric scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.86f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .then(
                    if (perfOpt) {
                        Modifier.onPlaced { coordinates ->
                            val rootHeight = coordinates.findRootCoordinates().size.height
                            val top = coordinates.boundsInRoot().top
                            if (rootHeight > 0) {
                                val next = (rootHeight - top - clearanceOffsetPx).coerceAtLeast(0f)
                                if (abs(controlsClearancePx - next) > 1f) {
                                    controlsClearancePx = next
                                }
                            }
                        }
                    } else {
                        Modifier.onGloballyPositioned { coordinates ->
                            val rootHeight = coordinates.findRootCoordinates().size.height
                            val top = coordinates.boundsInRoot().top
                            if (rootHeight > 0) {
                                controlsClearancePx = (rootHeight - top - clearanceOffsetPx).coerceAtLeast(0f)
                            }
                        }
                    }
                )
                .padding(horizontal = 38.dp, vertical = 28.dp)
        ) {
            val skipIntroVisible = uiState.activeSkipInterval != null

            // Left-aligned Logo / Title + Episode line + Muted glass badges
            AnimatedVisibility(
                visible = !skipIntroVisible,
                enter = fadeIn(animationSpec = tween(NuvioMotion.tokens.durations.fast)),
                exit = fadeOut(animationSpec = tween(NuvioMotion.tokens.durations.fast))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(0.62f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val displayName = if (uiState.currentSeason != null && uiState.currentEpisode != null) {
                        uiState.contentName ?: uiState.title
                    } else {
                        uiState.title
                    }

                    MinimalistLogoOrTitle(
                        logoUrl = uiState.logo,
                        title = displayName,
                        maxLogoHeight = 60.dp,
                        modifier = Modifier.reportMinimalistRightEdge("logo", titleRights, perfOpt)
                    )

                    if (uiState.currentSeason != null && uiState.currentEpisode != null) {
                        val seasonEpisode = "S${uiState.currentSeason}:E${uiState.currentEpisode}"
                        val appContext = LocalContext.current
                        val localizedEpisodeTitle = uiState.currentEpisodeTitle
                            ?.takeIf { it.isNotBlank() }
                            ?.localizeEpisodeTitle(appContext)
                        val episodeLine = if (localizedEpisodeTitle != null) {
                            "$seasonEpisode • $localizedEpisodeTitle"
                        } else {
                            seasonEpisode
                        }
                        Text(
                            text = episodeLine,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MinimalistSecondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.reportMinimalistRightEdge("episode", titleRights, perfOpt)
                        )
                    } else if (!uiState.releaseYear.isNullOrBlank()) {
                        Text(
                            text = uiState.releaseYear,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = MinimalistSecondaryInk,
                            maxLines = 1,
                            modifier = Modifier.reportMinimalistRightEdge("year", titleRights, perfOpt)
                        )
                    }

                    if (playerBadges.isNotEmpty()) {
                        PlayerBadges(
                            badges = playerBadges,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .reportMinimalistRightEdge("badges", titleRights, perfOpt)
                        )
                    } else if (synthesizedBadges.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .reportMinimalistRightEdge("badges", titleRights, perfOpt)
                        ) {
                            synthesizedBadges.forEach { label ->
                                MinimalistFormatBadgeChip(label = label)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Slim full-width scrubber + inline elapsed / total time on right
            if (!isLivePlayback) {
                DisposableEffect(Unit) {
                    onDispose { progressBarClearancePx = 0f }
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (perfOpt) {
                                    Modifier.onPlaced { coordinates ->
                                        val rootHeight = coordinates.findRootCoordinates().size.height
                                        if (rootHeight > 0) {
                                            val next = (rootHeight - coordinates.boundsInRoot().top + subtitleGapPx)
                                                .coerceAtLeast(0f)
                                            if (abs(progressBarClearancePx - next) > 1f) {
                                                progressBarClearancePx = next
                                            }
                                        }
                                    }
                                } else {
                                    Modifier.onGloballyPositioned { coordinates ->
                                        val rootHeight = coordinates.findRootCoordinates().size.height
                                        if (rootHeight > 0) {
                                            progressBarClearancePx =
                                                (rootHeight - coordinates.boundsInRoot().top + subtitleGapPx).coerceAtLeast(0f)
                                        }
                                    }
                                }
                            )
                    ) {
                        MinimalistProgressBarRowHost(
                            viewModel = viewModel,
                            chapters = uiState.chapters,
                            showChapterTitle = uiState.showChapterTitle,
                            focusRequester = progressBarFocusRequester,
                            upFocusRequester = progressBarUpFocusRequester,
                            downFocusRequester = playPauseFocusRequester,
                            onUpKey = onHideControls,
                            onFocused = onResetHideTimer,
                            onClick = onPlayPause
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Bottom action buttons row — always LTR
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val hasEpisodeContext = uiState.currentSeason != null && uiState.currentEpisode != null
                        val hasSubtitleControl = uiState.subtitleTracks.isNotEmpty() || uiState.addonSubtitles.isNotEmpty()
                        val hasAudioControl = uiState.audioTracks.isNotEmpty() || uiState.serverAudioTracks.isNotEmpty()
                        val showNextEpisodeButton = uiState.nextEpisode?.hasAired == true &&
                            (uiState.postPlayMode as? PostPlayMode.AutoPlay)?.let {
                                !it.searching && it.countdownSec == null
                            } != false
                        val canPause = uiState.isPlaying || uiState.isExoBufferingWithPlayIntent

                        // Primary luminous Play / Pause pill
                        MinimalistPrimaryPlayPill(
                            isPlaying = canPause,
                            onClick = onPlayPause,
                            focusRequester = playPauseFocusRequester,
                            upFocusRequester = progressUpTarget,
                            onDownKey = onHideControls,
                            onFocused = onResetHideTimer
                        )

                        if (showNextEpisodeButton) {
                            MinimalistCircleActionButton(
                                icon = Icons.Default.SkipNext,
                                contentDescription = stringResource(R.string.next_episode_label),
                                onClick = onPlayNextEpisode,
                                upFocusRequester = progressUpTarget,
                                onDownKey = onHideControls,
                                onFocused = onResetHideTimer
                            )
                        }

                        if (hasSubtitleControl) {
                            MinimalistCircleActionButton(
                                icon = Icons.Default.ClosedCaption,
                                iconPainter = customSubtitlePainter,
                                contentDescription = stringResource(R.string.cd_subtitles),
                                onClick = onShowSubtitleDialog,
                                onLongClick = onToggleSubtitles,
                                upFocusRequester = progressUpTarget,
                                onDownKey = onHideControls,
                                onFocused = onResetHideTimer
                            )
                        }

                        if (hasAudioControl) {
                            MinimalistCircleActionButton(
                                icon = Icons.Default.GraphicEq,
                                contentDescription = stringResource(R.string.cd_audio_tracks),
                                onClick = onShowAudioDialog,
                                upFocusRequester = progressUpTarget,
                                onDownKey = onHideControls,
                                onFocused = onResetHideTimer
                            )
                        }

                        if (uiState.chapters.isNotEmpty() && !isLivePlayback) {
                            MinimalistCircleActionButton(
                                icon = Icons.AutoMirrored.Filled.Toc,
                                contentDescription = stringResource(R.string.player_chapters),
                                onClick = onShowChaptersPanel,
                                upFocusRequester = progressUpTarget,
                                onDownKey = onHideControls,
                                onFocused = onResetHideTimer
                            )
                        }

                        MinimalistCircleActionButton(
                            icon = Icons.Default.SwapHoriz,
                            iconPainter = customSourcePainter,
                            contentDescription = stringResource(R.string.cd_sources),
                            onClick = onShowSourcesPanel,
                            upFocusRequester = progressUpTarget,
                            onDownKey = onHideControls,
                            onFocused = onResetHideTimer
                        )

                        if (uiState.discTitles.size > 1 && uiState.internalPlayerEngine != InternalPlayerEngine.MVP_PLAYER) {
                            MinimalistCircleActionButton(
                                icon = Icons.Default.Album,
                                contentDescription = stringResource(R.string.player_disc_titles),
                                onClick = onShowDiscTitles,
                                upFocusRequester = progressUpTarget,
                                onDownKey = onHideControls,
                                onFocused = onResetHideTimer
                            )
                        }

                        if (hasEpisodeContext) {
                            MinimalistCircleActionButton(
                                icon = Icons.AutoMirrored.Filled.List,
                                iconPainter = customEpisodesPainter,
                                contentDescription = stringResource(R.string.cd_episodes),
                                onClick = onShowEpisodesPanel,
                                upFocusRequester = progressUpTarget,
                                onDownKey = onHideControls,
                                onFocused = onResetHideTimer
                            )
                        }

                        if (onShowPartyPanel != null) {
                            MinimalistCircleActionButton(
                                icon = Icons.Rounded.Groups,
                                contentDescription = stringResource(R.string.party_title),
                                onClick = onShowPartyPanel,
                                upFocusRequester = progressUpTarget,
                                onDownKey = onHideControls,
                                onFocused = onResetHideTimer,
                                iconTint = if (partyActive) MinimalistAccentSky else MinimalistPrimaryInk
                            )
                        }

                        // Expandable More actions (Speed, Aspect, Engine, External, Stream Info, Report)
                        val moreRtl = isRtlLayout()
                        AnimatedVisibility(
                            visible = uiState.showMoreDialog,
                            enter = slideInHorizontally(
                                animationSpec = tween(NuvioMotion.tokens.durations.fast),
                                initialOffsetX = { (it / 2).towardEnd(moreRtl) }
                            ) + fadeIn(animationSpec = tween(NuvioMotion.tokens.durations.fast)),
                            exit = slideOutHorizontally(
                                animationSpec = tween(160),
                                targetOffsetX = { (it / 2).towardEnd(moreRtl) }
                            ) + fadeOut(animationSpec = tween(160))
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MinimalistCircleActionButton(
                                    icon = Icons.Default.Speed,
                                    contentDescription = stringResource(R.string.cd_playback_speed),
                                    onClick = onShowSpeedDialog,
                                    upFocusRequester = progressUpTarget,
                                    onDownKey = onHideControls,
                                    onFocused = onResetHideTimer
                                )
                                MinimalistCircleActionButton(
                                    icon = Icons.Default.AspectRatio,
                                    iconPainter = customAspectPainter,
                                    contentDescription = stringResource(R.string.cd_aspect_ratio),
                                    onClick = onToggleAspectRatio,
                                    upFocusRequester = progressUpTarget,
                                    onDownKey = onHideControls,
                                    onFocused = onResetHideTimer
                                )
                                MinimalistCircleActionButton(
                                    icon = Icons.Default.SwapHoriz,
                                    contentDescription = stringResource(R.string.cd_switch_player_engine),
                                    onClick = { showEngineSwitchConfirm = true },
                                    upFocusRequester = progressUpTarget,
                                    onDownKey = onHideControls,
                                    onFocused = onResetHideTimer
                                )
                                onOpenInExternalPlayer?.let { openExternal ->
                                    MinimalistCircleActionButton(
                                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = stringResource(R.string.cd_open_external_player),
                                        onClick = openExternal,
                                        upFocusRequester = progressUpTarget,
                                        onDownKey = onHideControls,
                                        onFocused = onResetHideTimer
                                    )
                                }
                                MinimalistCircleActionButton(
                                    icon = Icons.Default.Info,
                                    contentDescription = stringResource(R.string.cd_stream_info),
                                    onClick = onShowStreamInfo,
                                    focusRequester = streamInfoFocusRequester,
                                    upFocusRequester = progressUpTarget,
                                    onDownKey = onHideControls,
                                    onFocused = onResetHideTimer
                                )
                                if (uiState.playbackIssueReportsEnabled) {
                                    MinimalistCircleActionButton(
                                        icon = Icons.Default.BugReport,
                                        contentDescription = stringResource(R.string.player_report_issue),
                                        onClick = onReportPlaybackIssue,
                                        enabled = uiState.playbackIssueReportStatus != PlaybackIssueReportStatus.Sending &&
                                            uiState.playbackIssueReportStatus != PlaybackIssueReportStatus.Sent,
                                        upFocusRequester = progressUpTarget,
                                        onDownKey = onHideControls,
                                        onFocused = onResetHideTimer
                                    )
                                }
                            }
                        }

                        MinimalistCircleActionButton(
                            icon = if (uiState.showMoreDialog) {
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft
                            } else {
                                Icons.Default.MoreHoriz
                            },
                            contentDescription = if (uiState.showMoreDialog) {
                                stringResource(R.string.cd_close_more_actions)
                            } else {
                                stringResource(R.string.cd_more_actions)
                            },
                            onClick = onToggleMoreActions,
                            upFocusRequester = progressUpTarget,
                            onDownKey = onHideControls,
                            onFocused = onResetHideTimer
                        )
                    }

                    // Live watched text (VOD time sits inline with the scrubber bar)
                    if (isLivePlayback) {
                        val timeline by viewModel.playbackTimeline.collectAsState()
                        Text(
                            text = stringResource(R.string.player_live_watched, formatTime(timeline.watchedDurationMs)),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MinimalistSecondaryInk,
                            maxLines = 1,
                            softWrap = false
                        )
                    } else if (reportCodeVisible && !uiState.playbackIssueReportId.isNullOrBlank()) {
                        Text(
                            text = uiState.playbackIssueReportId.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MinimalistSyncedGreen,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    if (showEngineSwitchConfirm) {
        val targetEngine = if (uiState.internalPlayerEngine == InternalPlayerEngine.MVP_PLAYER) {
            R.string.playback_engine_exoplayer
        } else {
            R.string.playback_engine_mvplayer
        }
        ConfirmDialog(
            title = stringResource(R.string.player_engine_switch_title, stringResource(targetEngine)),
            message = stringResource(R.string.player_engine_switch_message),
            confirmLabel = stringResource(R.string.action_switch),
            onConfirm = {
                showEngineSwitchConfirm = false
                onSwitchPlayerEngine()
            },
            onDismiss = { showEngineSwitchConfirm = false }
        )
    }
}

@Composable
private fun MinimalistLogoOrTitle(
    logoUrl: String?,
    title: String,
    maxLogoHeight: Dp,
    modifier: Modifier = Modifier
) {
    if (!logoUrl.isNullOrBlank()) {
        var logoFailed by remember(logoUrl) { mutableStateOf(false) }
        if (!logoFailed) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(logoUrl)
                    .memoryCacheKey(logoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = title,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomStart,
                modifier = modifier
                    .heightIn(max = maxLogoHeight)
                    .widthIn(max = 320.dp),
                onError = { logoFailed = true }
            )
            return
        }
    }

    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp
        ),
        color = MinimalistPrimaryInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun MinimalistFormatBadgeChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.13f))
            .border(width = 0.75.dp, color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp
            ),
            color = MinimalistPrimaryInk.copy(alpha = 0.84f),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun MinimalistPrimaryPlayPill(
    isPlaying: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester,
    upFocusRequester: FocusRequester?,
    onDownKey: () -> Unit,
    onFocused: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = Modifier
            .height(40.dp)
            .focusRequester(focusRequester)
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .focusProperties {
                upFocusRequester?.let { up = it }
            }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN &&
                    keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_DOWN
                ) {
                    onDownKey()
                    true
                } else {
                    false
                }
            },
        colors = CardDefaults.colors(
            containerColor = Color(0xA81D222E),
            focusedContainerColor = MinimalistWhitePillFill
        ),
        shape = CardDefaults.shape(MinimalistCapsuleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                shape = MinimalistCapsuleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = MinimalistCapsuleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.04f, pressedScale = 0.97f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = if (isFocused) MinimalistDarkInk else MinimalistPrimaryInk,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(
                    if (isPlaying) R.string.player_minimalist_pause_action
                    else R.string.player_minimalist_play_action
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (isFocused) MinimalistDarkInk else MinimalistPrimaryInk,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun MinimalistCircleActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    iconPainter: Painter? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    upFocusRequester: FocusRequester? = null,
    onDownKey: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
    iconTint: Color = MinimalistPrimaryInk
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        onClick = { if (enabled) onClick() },
        onLongClick = onLongClick?.let { cb -> { if (enabled) cb() } },
        modifier = Modifier
            .size(40.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .focusProperties {
                canFocus = enabled
                upFocusRequester?.let { up = it }
            }
            .onPreviewKeyEvent { keyEvent ->
                if (onDownKey != null &&
                    keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN &&
                    keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_DOWN
                ) {
                    onDownKey()
                    true
                } else {
                    false
                }
            },
        colors = CardDefaults.colors(
            containerColor = Color(0x9E1C212E),
            focusedContainerColor = MinimalistWhitePillFill
        ),
        shape = CardDefaults.shape(CircleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                shape = CircleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = CircleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.07f, pressedScale = 0.96f)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val resolvedTint = when {
                !enabled -> Color.White.copy(alpha = 0.35f)
                isFocused -> MinimalistDarkInk
                else -> iconTint
            }
            if (iconPainter != null) {
                Icon(
                    painter = iconPainter,
                    contentDescription = contentDescription,
                    tint = resolvedTint,
                    modifier = Modifier.size(19.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = resolvedTint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun MinimalistProgressBarRowHost(
    viewModel: PlayerViewModel,
    chapters: List<PlayerChapter>,
    showChapterTitle: Boolean,
    focusRequester: FocusRequester,
    upFocusRequester: FocusRequester?,
    downFocusRequester: FocusRequester?,
    onUpKey: () -> Unit,
    onFocused: () -> Unit,
    onClick: () -> Unit
) {
    val playbackTimeline by viewModel.playbackTimeline.collectAsState()
    val position = playbackTimeline.currentPosition
    val duration = playbackTimeline.duration
    val buffered = playbackTimeline.bufferedPosition

    if (showChapterTitle && chapters.isNotEmpty()) {
        val chapterIdx = PlayerChapters.indexAt(chapters, position)
        if (chapterIdx >= 0) {
            Text(
                text = chapters[chapterIdx].title
                    ?: stringResource(R.string.player_chapter_number, chapterIdx + 1),
                style = MaterialTheme.typography.labelMedium,
                color = MinimalistSecondaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MinimalistSlimProgressBar(
            currentPosition = position,
            duration = duration,
            bufferedPosition = buffered,
            chapters = chapters,
            onSeekPreview = { delta -> viewModel.onEvent(PlayerEvent.OnPreviewSeekBy(delta)) },
            onSeekCommit = { viewModel.onEvent(PlayerEvent.OnCommitPreviewSeek) },
            focusRequester = focusRequester,
            upFocusRequester = upFocusRequester,
            downFocusRequester = downFocusRequester,
            onUpKey = onUpKey,
            onFocused = onFocused,
            onClick = onClick,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = "${formatTime(position)} / ${formatTime(duration)}",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            ),
            color = MinimalistSecondaryInk,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun MinimalistSlimProgressBar(
    currentPosition: Long,
    duration: Long,
    bufferedPosition: Long,
    chapters: List<PlayerChapter>,
    onSeekPreview: (Long) -> Unit,
    onSeekCommit: () -> Unit,
    focusRequester: FocusRequester,
    upFocusRequester: FocusRequester?,
    downFocusRequester: FocusRequester?,
    onUpKey: () -> Unit,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val seekBarLabel = stringResource(R.string.cd_seek_bar)
    val progress = if (duration > 0L) {
        (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val bufferedProgress = if (duration > 0L && bufferedPosition > currentPosition) {
        (bufferedPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(100),
        label = "minimalistProgress"
    )
    val animatedBuffered by animateFloatAsState(
        targetValue = bufferedProgress,
        animationSpec = tween(200),
        label = "minimalistBuffered"
    )
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(18.dp)
            .focusRequester(focusRequester)
            .focusProperties {
                upFocusRequester?.let { up = it }
                downFocusRequester?.let { down = it }
            }
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .focusable()
            .semantics {
                contentDescription = seekBarLabel
                progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
            }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_UP) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT,
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            onSeekCommit()
                            return@onPreviewKeyEvent true
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_NUMPAD_ENTER -> return@onPreviewKeyEvent true
                    }
                    return@onPreviewKeyEvent false
                }
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                            if (keyEvent.nativeKeyEvent.repeatCount == 0) onClick()
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            downFocusRequester?.let { runCatching { it.requestFocus() } }
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            if (upFocusRequester != null) {
                                runCatching { upFocusRequester.requestFocus() }
                            } else {
                                onUpKey()
                            }
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            onSeekPreview(
                                PlayerScrubRates.deltaMsForKeyRepeat(
                                    repeatCount = keyEvent.nativeKeyEvent.repeatCount,
                                    forward = false
                                )
                            )
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            onSeekPreview(
                                PlayerScrubRates.deltaMsForKeyRepeat(
                                    repeatCount = keyEvent.nativeKeyEvent.repeatCount,
                                    forward = true
                                )
                            )
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val barHeight = if (isFocused) 7.dp else 4.dp
        val barCorner = RoundedCornerShape(999.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(barCorner)
                .background(Color.White.copy(alpha = if (isFocused) 0.28f else 0.20f))
                .drawBehind {
                    val cornerPx = size.height / 2f
                    if (animatedBuffered > 0f) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.26f),
                            size = Size(size.width * animatedBuffered, size.height),
                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                        )
                    }
                    if (animatedProgress > 0f) {
                        drawRoundRect(
                            color = if (isFocused) Color.White else Color(0xE8ECEFF6),
                            size = Size(size.width * animatedProgress, size.height),
                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                        )
                    }
                    if (chapters.isNotEmpty() && duration > 0L) {
                        val markWidth = 2.dp.toPx()
                        chapters.forEach { chapter ->
                            val fraction = chapter.startMs.toFloat() / duration.toFloat()
                            if (fraction <= 0f || fraction >= 1f) return@forEach
                            drawRect(
                                color = Color.Black.copy(alpha = 0.55f),
                                topLeft = Offset(size.width * fraction - markWidth / 2f, 0f),
                                size = Size(markWidth, size.height)
                            )
                        }
                    }
                }
        )
    }
}

private fun Modifier.reportMinimalistRightEdge(
    key: String,
    edges: MutableMap<String, Float>,
    optimized: Boolean
): Modifier = if (optimized) {
    onPlaced { coordinates ->
        val right = coordinates.boundsInRoot().right
        val previous = edges[key]
        if (previous == null || abs(previous - right) > 1f) {
            edges[key] = right
        }
    }
} else {
    onGloballyPositioned { coordinates ->
        edges[key] = coordinates.boundsInRoot().right
    }
}

// =============================================================================
// 5. Minimalist Audio Drawer (Floating Right Glass Card)
// =============================================================================

@Composable
internal fun MinimalistAudioDrawer(
    visible: Boolean,
    tracks: List<TrackInfo>,
    selectedIndex: Int,
    audioDelayMs: Int,
    audioAmplificationDb: Int,
    isAmplificationAvailable: Boolean,
    centerMixLevelDb: Int,
    isCenterMixAvailable: Boolean,
    nightMode: NightMode,
    isNightModeAvailable: Boolean,
    persistAmplification: Boolean,
    onTrackSelected: (Int) -> Unit,
    onOpenAudioSyncBar: () -> Unit,
    onAmplificationChange: (Int) -> Unit,
    onCenterMixLevelChange: (Int) -> Unit,
    onNightModeChange: (NightMode) -> Unit,
    onPersistAmplificationChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onRegisterBackInterceptor: ((() -> Boolean)?) -> Unit,
    showOnlyPreferredLanguages: Boolean = false,
    preferredLanguages: List<String> = emptyList(),
    contentBrightness: Float = 1f,
    modifier: Modifier = Modifier
) {
    var showTuningView by remember(visible) { mutableStateOf(false) }
    var showAllTracksForSession by remember(visible) { mutableStateOf(false) }
    val hasTuningOptions = isAmplificationAvailable || isCenterMixAvailable || isNightModeAvailable
    val visibleTracks = remember(
        tracks,
        selectedIndex,
        showOnlyPreferredLanguages,
        preferredLanguages,
        showAllTracksForSession
    ) {
        if (showAllTracksForSession) {
            tracks
        } else {
            filterAudioTracksToPreferredLanguages(
                tracks = tracks,
                selectedIndex = selectedIndex,
                preferredLanguages = preferredLanguages,
                enabled = showOnlyPreferredLanguages
            )
        }
    }
    val hiddenTrackCount = (tracks.size - visibleTracks.size).coerceAtLeast(0)

    DisposableEffect(visible, showTuningView) {
        if (visible && showTuningView) {
            onRegisterBackInterceptor {
                showTuningView = false
                true
            }
        } else {
            onRegisterBackInterceptor(null)
        }
        onDispose { onRegisterBackInterceptor(null) }
    }

    val isRtl = isRtlLayout()
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            initialOffsetX = { (it / 3).let { offset -> if (isRtl) -offset else offset } }
        ) + fadeIn(animationSpec = tween(durationMillis = 180)),
        exit = slideOutHorizontally(
            animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
            targetOffsetX = { (it / 3).let { offset -> if (isRtl) -offset else offset } }
        ) + fadeOut(animationSpec = tween(durationMillis = 150)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .playerControlsBrightness(contentBrightness)
                .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) }
                .padding(end = 26.dp, top = 74.dp, bottom = 112.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                modifier = Modifier
                    .width(MinimalistDrawerWidth)
                    .heightIn(max = 460.dp)
                    .minimalistGlassSurface()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!showTuningView) {
                    MinimalistAudioTracksPage(
                        tracks = visibleTracks,
                        selectedIndex = selectedIndex,
                        hiddenTrackCount = hiddenTrackCount,
                        onShowAllTracks = { showAllTracksForSession = true },
                        audioDelayMs = audioDelayMs,
                        hasTuningOptions = hasTuningOptions,
                        audioAmplificationDb = audioAmplificationDb,
                        nightMode = nightMode,
                        onTrackSelected = onTrackSelected,
                        onOpenAudioSyncBar = onOpenAudioSyncBar,
                        onOpenTuning = { showTuningView = true }
                    )
                } else {
                    MinimalistAudioTuningPage(
                        audioAmplificationDb = audioAmplificationDb,
                        isAmplificationAvailable = isAmplificationAvailable,
                        centerMixLevelDb = centerMixLevelDb,
                        isCenterMixAvailable = isCenterMixAvailable,
                        nightMode = nightMode,
                        isNightModeAvailable = isNightModeAvailable,
                        persistAmplification = persistAmplification,
                        onAmplificationChange = onAmplificationChange,
                        onCenterMixLevelChange = onCenterMixLevelChange,
                        onNightModeChange = onNightModeChange,
                        onPersistAmplificationChange = onPersistAmplificationChange,
                        onBack = { showTuningView = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalistAudioTracksPage(
    tracks: List<TrackInfo>,
    selectedIndex: Int,
    hiddenTrackCount: Int,
    onShowAllTracks: () -> Unit,
    audioDelayMs: Int,
    hasTuningOptions: Boolean,
    audioAmplificationDb: Int,
    nightMode: NightMode,
    onTrackSelected: (Int) -> Unit,
    onOpenAudioSyncBar: () -> Unit,
    onOpenTuning: () -> Unit
) {
    val initialFocusRequester = remember { FocusRequester() }
    val syncFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(tracks, selectedIndex) {
        if (tracks.isNotEmpty()) {
            val idx = tracks.indexOfFirst { it.index == selectedIndex }.coerceAtLeast(0)
            listState.scrollToItem(idx)
            delay(80)
            runCatching { initialFocusRequester.requestFocus() }
        } else {
            delay(80)
            runCatching { syncFocusRequester.requestFocus() }
        }
    }

    Text(
        text = stringResource(R.string.player_minimalist_audio_tracks_header),
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp
        ),
        color = MinimalistTertiaryInk,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
    )

    DrawerHairlineDivider()

    if (tracks.isEmpty()) {
        Text(
            text = stringResource(R.string.audio_lang_default),
            style = MaterialTheme.typography.bodyMedium,
            color = MinimalistSecondaryInk,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 264.dp)
        ) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .dpadRepeatThrottle()
            ) {
                items(tracks, key = { it.index }) { track ->
                    val isSelected = track.index == selectedIndex
                    val isInitialFocus = isSelected || (selectedIndex < 0 && track == tracks.firstOrNull())
                    MinimalistDrawerRow(
                        title = formatMinimalistAudioPrimaryTitle(track),
                        subtitle = formatMinimalistAudioSubtitle(track),
                        isSelected = isSelected,
                        trailingText = null,
                        showChevron = false,
                        focusRequester = if (isInitialFocus) initialFocusRequester else null,
                        onClick = { onTrackSelected(track.index) }
                    )
                }
                if (hiddenTrackCount > 0) {
                    item(key = "show_all_audio_tracks") {
                        MinimalistDrawerRow(
                            title = stringResource(R.string.audio_show_all_tracks),
                            subtitle = null,
                            isSelected = false,
                            trailingText = "+$hiddenTrackCount",
                            trailingTextColor = MinimalistSecondaryInk,
                            showChevron = false,
                            onClick = onShowAllTracks
                        )
                    }
                }
            }
            MinimalistVerticalScrollTrack(
                listState = listState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(end = 3.dp, top = 6.dp, bottom = 6.dp)
            )
        }
    }

    DrawerHairlineDivider()

    Column(
        modifier = Modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        MinimalistDrawerRow(
            title = stringResource(R.string.player_minimalist_audio_sync),
            subtitle = null,
            isSelected = false,
            trailingText = formatMinimalistDelaySeconds(audioDelayMs, showSignForZero = true),
            trailingTextColor = if (audioDelayMs != 0) MinimalistAccentSky else MinimalistSecondaryInk,
            showChevron = true,
            focusRequester = if (tracks.isEmpty()) syncFocusRequester else null,
            onClick = onOpenAudioSyncBar
        )

        if (hasTuningOptions) {
            val tuningSummary = buildList {
                if (audioAmplificationDb != 0) add("+${audioAmplificationDb}dB")
                if (nightMode != NightMode.OFF) add(minimalistNightModeLabel(nightMode))
            }.joinToString(" • ").takeIf { it.isNotEmpty() }

            MinimalistDrawerRow(
                title = stringResource(R.string.player_minimalist_audio_tuning),
                subtitle = null,
                leadingIcon = Icons.Default.Tune,
                isSelected = false,
                trailingText = tuningSummary,
                showChevron = true,
                onClick = onOpenTuning
            )
        }
    }
}

@Composable
private fun MinimalistAudioTuningPage(
    audioAmplificationDb: Int,
    isAmplificationAvailable: Boolean,
    centerMixLevelDb: Int,
    isCenterMixAvailable: Boolean,
    nightMode: NightMode,
    isNightModeAvailable: Boolean,
    persistAmplification: Boolean,
    onAmplificationChange: (Int) -> Unit,
    onCenterMixLevelChange: (Int) -> Unit,
    onNightModeChange: (NightMode) -> Unit,
    onPersistAmplificationChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val backFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60)
        runCatching { backFocusRequester.requestFocus() }
    }

    MinimalistDrawerBackHeader(
        title = stringResource(R.string.player_minimalist_audio_tuning).uppercase(Locale.US),
        focusRequester = backFocusRequester,
        onBack = onBack
    )

    DrawerHairlineDivider()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 340.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isAmplificationAvailable) {
            MinimalistTuningStepperRow(
                title = stringResource(R.string.audio_mix_label),
                valueText = stringResource(R.string.audio_mix_value_db, audioAmplificationDb),
                canDecrease = audioAmplificationDb > AUDIO_AMPLIFICATION_MIN_DB,
                canIncrease = audioAmplificationDb < AUDIO_AMPLIFICATION_MAX_DB,
                onDecrease = { onAmplificationChange(audioAmplificationDb - 1) },
                onIncrease = { onAmplificationChange(audioAmplificationDb + 1) }
            )
        }

        if (isCenterMixAvailable) {
            MinimalistTuningStepperRow(
                title = stringResource(R.string.audio_center_mix_label),
                valueText = stringResource(R.string.audio_center_mix_value_db, centerMixLevelDb),
                canDecrease = centerMixLevelDb > CENTER_MIX_LEVEL_MIN_DB,
                canIncrease = centerMixLevelDb < CENTER_MIX_LEVEL_MAX_DB,
                onDecrease = { onCenterMixLevelChange(centerMixLevelDb - 1) },
                onIncrease = { onCenterMixLevelChange(centerMixLevelDb + 1) }
            )
        }

        if (isNightModeAvailable) {
            MinimalistDrawerRow(
                title = stringResource(R.string.audio_night_mode_value, minimalistNightModeLabel(nightMode)),
                subtitle = null,
                isSelected = nightMode != NightMode.OFF,
                trailingText = null,
                showChevron = true,
                onClick = {
                    val levels = NightMode.entries
                    onNightModeChange(levels[(levels.indexOf(nightMode) + 1) % levels.size])
                }
            )
        }

        MinimalistDrawerRow(
            title = if (persistAmplification) {
                stringResource(R.string.audio_mix_persist_on)
            } else {
                stringResource(R.string.audio_mix_persist_off)
            },
            subtitle = null,
            isSelected = persistAmplification,
            trailingText = null,
            showChevron = false,
            onClick = { onPersistAmplificationChange(!persistAmplification) }
        )
    }
}

@Composable
private fun MinimalistTuningStepperRow(
    title: String,
    valueText: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                color = MinimalistPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MinimalistAccentSky,
                maxLines = 1
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MinimalistMiniStepButton(
                    icon = Icons.Default.Remove,
                    contentDescription = stringResource(R.string.cd_decrease),
                    enabled = canDecrease,
                    onClick = onDecrease
                )
                MinimalistMiniStepButton(
                    icon = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_increase),
                    enabled = canIncrease,
                    onClick = onIncrease
                )
            }
        }
    }
}

@Composable
private fun MinimalistMiniStepButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Card(
        onClick = { if (enabled) onClick() },
        modifier = Modifier
            .size(32.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .focusProperties { canFocus = enabled },
        colors = CardDefaults.colors(
            containerColor = Color.White.copy(alpha = if (enabled) 0.12f else 0.04f),
            focusedContainerColor = MinimalistWhitePillFill
        ),
        shape = CardDefaults.shape(CircleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = if (enabled) 0.20f else 0.08f)),
                shape = CircleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = CircleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.05f, pressedScale = 0.96f)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = when {
                    !enabled -> Color.White.copy(alpha = 0.28f)
                    isFocused -> MinimalistDarkInk
                    else -> MinimalistPrimaryInk
                },
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun minimalistNightModeLabel(mode: NightMode): String = when (mode) {
    NightMode.OFF -> stringResource(R.string.audio_night_mode_off)
    NightMode.LIGHT -> stringResource(R.string.audio_night_mode_light)
    NightMode.MEDIUM -> stringResource(R.string.audio_night_mode_medium)
    NightMode.STRONG -> stringResource(R.string.audio_night_mode_strong)
}

// =============================================================================
// 6. Minimalist Two-Level Subtitle Drawer (Floating Right Glass Card)
//    Level 1: SUBTITLES (Off, Top Languages, More..., Manual Sync, Settings, Auto Sync)
//    Level 2a: < ALL LANGUAGES
//    Level 2b: < <LANGUAGE> SUBTITLES (tracks + thin vertical scroll indicator)
//    Level 2c: < SUBTITLE SETTINGS (Style 1 — Apple TV Glass Settings List)
// =============================================================================

private sealed interface MinimalistSubtitlePage {
    data object Root : MinimalistSubtitlePage
    data object AllLanguages : MinimalistSubtitlePage
    data object Settings : MinimalistSubtitlePage
    data class LanguageTracks(
        val languageKey: String,
        val languageLabel: String,
        val fromAllLanguages: Boolean
    ) : MinimalistSubtitlePage
}

@Composable
internal fun MinimalistSubtitleDrawer(
    visible: Boolean,
    internalTracks: List<TrackInfo>,
    selectedInternalIndex: Int,
    addonSubtitles: List<Subtitle>,
    selectedAddonSubtitle: Subtitle?,
    subtitleStyle: SubtitleStyleSettings,
    isEditingHdrStyle: Boolean,
    isStyleDisabledByLibass: Boolean,
    supportsAssStyleCustomization: Boolean,
    subtitleDelayMs: Int,
    installedSubtitleAddonOrder: List<String>,
    isLoadingAddons: Boolean,
    onInternalTrackSelected: (Int) -> Unit,
    onAddonSubtitleSelected: (Subtitle) -> Unit,
    onDisableSubtitles: () -> Unit,
    onOpenSubtitleSyncBar: () -> Unit,
    onStyleEvent: (PlayerEvent) -> Unit,
    onOpenAutoSyncPanel: () -> Unit,
    onDismiss: () -> Unit,
    onRegisterBackInterceptor: ((() -> Boolean)?) -> Unit,
    contentBrightness: Float = 1f,
    modifier: Modifier = Modifier
) {
    val autoSyncEnabled by AutoSyncPreferences.enabled.collectAsState()
    val noneLabel = stringResource(R.string.subtitle_none)
    val unknownLabel = stringResource(R.string.subtitle_language_unknown)
    val builtInLabel = stringResource(R.string.subtitle_built_in)
    val forcedLabel = stringResource(R.string.sub_forced_lang)

    var page by remember(visible) { mutableStateOf<MinimalistSubtitlePage>(MinimalistSubtitlePage.Root) }
    var focusSettingsRowOnRoot by remember(visible) { mutableStateOf(false) }

    val activeLanguageKey = remember(internalTracks, selectedInternalIndex, selectedAddonSubtitle) {
        selectedSubtitleLanguageKey(
            internalTracks = internalTracks,
            selectedInternalIndex = selectedInternalIndex,
            selectedAddonSubtitle = selectedAddonSubtitle
        )
    }
    val activeOptionId = remember(internalTracks, selectedInternalIndex, selectedAddonSubtitle) {
        selectedSubtitleOptionId(
            internalTracks = internalTracks,
            selectedInternalIndex = selectedInternalIndex,
            selectedAddonSubtitle = selectedAddonSubtitle
        )
    }
    val allLanguageItems = remember(
        internalTracks,
        addonSubtitles,
        subtitleStyle.preferredLanguage,
        subtitleStyle.secondaryPreferredLanguage,
        subtitleStyle.filtersToPreferredLanguages,
        activeLanguageKey,
        noneLabel,
        unknownLabel
    ) {
        buildSubtitleLanguageRailItems(
            internalTracks = internalTracks,
            addonSubtitles = addonSubtitles,
            preferredLanguage = subtitleStyle.preferredLanguage,
            secondaryPreferredLanguage = subtitleStyle.secondaryPreferredLanguage,
            showOnlyPreferredLanguages = subtitleStyle.filtersToPreferredLanguages,
            currentLanguageKey = activeLanguageKey,
            noneLabel = noneLabel,
            unknownLabel = unknownLabel
        ).filterNot { it.key == SubtitleOffLanguageKey }
    }

    // Keep Back navigation inside the drawer when in sub-levels
    DisposableEffect(visible, page) {
        if (visible && page !is MinimalistSubtitlePage.Root) {
            onRegisterBackInterceptor {
                val current = page
                focusSettingsRowOnRoot = current is MinimalistSubtitlePage.Settings
                page = when (current) {
                    is MinimalistSubtitlePage.LanguageTracks -> {
                        if (current.fromAllLanguages) MinimalistSubtitlePage.AllLanguages
                        else MinimalistSubtitlePage.Root
                    }
                    MinimalistSubtitlePage.AllLanguages -> MinimalistSubtitlePage.Root
                    MinimalistSubtitlePage.Settings -> MinimalistSubtitlePage.Root
                    MinimalistSubtitlePage.Root -> MinimalistSubtitlePage.Root
                }
                true
            }
        } else {
            onRegisterBackInterceptor(null)
        }
        onDispose { onRegisterBackInterceptor(null) }
    }

    val drawerWidth by animateDpAsState(
        targetValue = if (page is MinimalistSubtitlePage.Settings) 356.dp else MinimalistDrawerWidth,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "minimalistSubtitleDrawerWidth"
    )

    val isRtl = isRtlLayout()
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            initialOffsetX = { (it / 3).let { offset -> if (isRtl) -offset else offset } }
        ) + fadeIn(animationSpec = tween(durationMillis = 180)),
        exit = slideOutHorizontally(
            animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
            targetOffsetX = { (it / 3).let { offset -> if (isRtl) -offset else offset } }
        ) + fadeOut(animationSpec = tween(durationMillis = 150)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .playerControlsBrightness(contentBrightness)
                .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) }
                .padding(end = 26.dp, top = 74.dp, bottom = 112.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                modifier = Modifier
                    .width(drawerWidth)
                    .heightIn(max = 486.dp)
                    .minimalistGlassSurface()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (val currentPage = page) {
                    MinimalistSubtitlePage.Root -> {
                        MinimalistSubtitleRootPage(
                            languages = allLanguageItems,
                            activeLanguageKey = activeLanguageKey,
                            subtitleDelayMs = subtitleDelayMs,
                            isLoadingAddons = isLoadingAddons,
                            showAutoSync = autoSyncEnabled && selectedAddonSubtitle != null,
                            focusSettingsRowInitially = focusSettingsRowOnRoot,
                            onDisableSubtitles = onDisableSubtitles,
                            onSelectLanguage = { item ->
                                focusSettingsRowOnRoot = false
                                page = MinimalistSubtitlePage.LanguageTracks(
                                    languageKey = item.key,
                                    languageLabel = item.label,
                                    fromAllLanguages = false
                                )
                            },
                            onOpenMoreLanguages = {
                                focusSettingsRowOnRoot = false
                                page = MinimalistSubtitlePage.AllLanguages
                            },
                            onOpenSubtitleSyncBar = onOpenSubtitleSyncBar,
                            onOpenSubtitleSettings = {
                                page = MinimalistSubtitlePage.Settings
                            },
                            onOpenAutoSyncPanel = onOpenAutoSyncPanel
                        )
                    }

                    MinimalistSubtitlePage.AllLanguages -> {
                        MinimalistSubtitleAllLanguagesPage(
                            languages = allLanguageItems,
                            activeLanguageKey = activeLanguageKey,
                            onBack = {
                                focusSettingsRowOnRoot = false
                                page = MinimalistSubtitlePage.Root
                            },
                            onSelectLanguage = { item ->
                                page = MinimalistSubtitlePage.LanguageTracks(
                                    languageKey = item.key,
                                    languageLabel = item.label,
                                    fromAllLanguages = true
                                )
                            }
                        )
                    }

                    MinimalistSubtitlePage.Settings -> {
                        MinimalistSubtitleSettingsPage(
                            subtitleStyle = subtitleStyle,
                            isEditingHdrStyle = isEditingHdrStyle,
                            isStyleDisabledByLibass = isStyleDisabledByLibass,
                            supportsAssStyleCustomization = supportsAssStyleCustomization,
                            onStyleEvent = onStyleEvent,
                            onBack = {
                                focusSettingsRowOnRoot = true
                                page = MinimalistSubtitlePage.Root
                            }
                        )
                    }

                    is MinimalistSubtitlePage.LanguageTracks -> {
                        val tracksForLanguage = remember(
                            currentPage.languageKey,
                            internalTracks,
                            addonSubtitles,
                            installedSubtitleAddonOrder,
                            activeOptionId,
                            builtInLabel,
                            forcedLabel,
                            unknownLabel
                        ) {
                            buildSubtitleOptionRailItems(
                                selectedLanguageKey = currentPage.languageKey,
                                internalTracks = internalTracks,
                                addonSubtitles = addonSubtitles,
                                installedAddonOrder = installedSubtitleAddonOrder,
                                selectedOptionId = activeOptionId,
                                builtInLabel = builtInLabel,
                                forcedLabel = forcedLabel,
                                unknownLabel = unknownLabel
                            )
                        }

                        MinimalistSubtitleLanguageTracksPage(
                            languageLabel = currentPage.languageLabel,
                            options = tracksForLanguage,
                            onBack = {
                                focusSettingsRowOnRoot = false
                                page = if (currentPage.fromAllLanguages) {
                                    MinimalistSubtitlePage.AllLanguages
                                } else {
                                    MinimalistSubtitlePage.Root
                                }
                            },
                            onSelectOption = { option ->
                                when (option.kind) {
                                    SubtitleOptionKind.INTERNAL -> {
                                        option.internalTrackIndex?.let(onInternalTrackSelected)
                                    }
                                    SubtitleOptionKind.ADDON -> {
                                        option.addonSubtitle?.let(onAddonSubtitleSelected)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalistSubtitleRootPage(
    languages: List<SubtitleLanguageRailItem>,
    activeLanguageKey: String,
    subtitleDelayMs: Int,
    isLoadingAddons: Boolean,
    showAutoSync: Boolean,
    focusSettingsRowInitially: Boolean,
    onDisableSubtitles: () -> Unit,
    onSelectLanguage: (SubtitleLanguageRailItem) -> Unit,
    onOpenMoreLanguages: () -> Unit,
    onOpenSubtitleSyncBar: () -> Unit,
    onOpenSubtitleSettings: () -> Unit,
    onOpenAutoSyncPanel: () -> Unit
) {
    val initialFocusRequester = remember { FocusRequester() }
    val isOff = activeLanguageKey == SubtitleOffLanguageKey

    // Show top 3 languages (keeping active language visible if it would be beyond 3)
    val previewLanguages = remember(languages, activeLanguageKey) {
        if (languages.size <= 3) {
            languages
        } else {
            val topThree = languages.take(3)
            val activeItem = languages.firstOrNull { it.key == activeLanguageKey }
            if (activeItem != null && topThree.none { it.key == activeItem.key }) {
                listOf(activeItem) + languages.filterNot { it.key == activeItem.key }.take(2)
            } else {
                topThree
            }
        }
    }
    val hasMoreLanguages = languages.size > previewLanguages.size

    LaunchedEffect(Unit) {
        delay(80)
        runCatching { initialFocusRequester.requestFocus() }
    }

    Text(
        text = stringResource(R.string.player_minimalist_subtitles_header),
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp
        ),
        color = MinimalistTertiaryInk,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
    )

    DrawerHairlineDivider()

    Column(
        modifier = Modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Off
        MinimalistDrawerRow(
            title = stringResource(R.string.player_minimalist_subtitles_off),
            subtitle = null,
            isSelected = isOff,
            trailingText = null,
            showChevron = false,
            focusRequester = if (!focusSettingsRowInitially && (isOff || previewLanguages.isEmpty())) {
                initialFocusRequester
            } else {
                null
            },
            onClick = onDisableSubtitles
        )

        // Top grouped languages
        previewLanguages.forEach { item ->
            val isLangActive = item.key == activeLanguageKey
            MinimalistDrawerRow(
                title = item.label,
                subtitle = null,
                isSelected = isLangActive,
                trailingText = null,
                showChevron = true,
                focusRequester = if (!focusSettingsRowInitially && !isOff && isLangActive) {
                    initialFocusRequester
                } else {
                    null
                },
                onClick = { onSelectLanguage(item) }
            )
        }

        // More...
        if (hasMoreLanguages) {
            MinimalistDrawerRow(
                title = stringResource(R.string.player_minimalist_subtitles_more),
                subtitle = null,
                isSelected = false,
                trailingText = null,
                showChevron = true,
                onClick = onOpenMoreLanguages
            )
        }

        if (isLoadingAddons) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(modifier = Modifier.size(16.dp))
            }
        }
    }

    DrawerHairlineDivider()

    Column(
        modifier = Modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        MinimalistDrawerRow(
            title = stringResource(R.string.player_minimalist_manual_sync),
            subtitle = if (subtitleDelayMs == 0) {
                stringResource(R.string.player_minimalist_manual_sync_hint)
            } else {
                null
            },
            isSelected = false,
            trailingText = if (subtitleDelayMs != 0) {
                formatMinimalistDelaySeconds(subtitleDelayMs, showSignForZero = true)
            } else {
                null
            },
            trailingTextColor = MinimalistAccentSky,
            showChevron = true,
            onClick = onOpenSubtitleSyncBar
        )

        MinimalistDrawerRow(
            title = stringResource(R.string.player_minimalist_subtitle_settings),
            subtitle = null,
            leadingIcon = Icons.Default.Settings,
            isSelected = false,
            trailingText = null,
            showChevron = true,
            focusRequester = if (focusSettingsRowInitially) initialFocusRequester else null,
            onClick = onOpenSubtitleSettings
        )

        if (showAutoSync) {
            MinimalistDrawerRow(
                title = stringResource(R.string.player_minimalist_auto_sync),
                subtitle = null,
                leadingIcon = Icons.Default.Sync,
                isSelected = false,
                trailingText = null,
                showChevron = true,
                onClick = onOpenAutoSyncPanel
            )
        }
    }
}

@Composable
private fun MinimalistSubtitleSettingsPage(
    subtitleStyle: SubtitleStyleSettings,
    isEditingHdrStyle: Boolean,
    isStyleDisabledByLibass: Boolean,
    supportsAssStyleCustomization: Boolean,
    onStyleEvent: (PlayerEvent) -> Unit,
    onBack: () -> Unit
) {
    val initialFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    val dispatchStyleEvent: (PlayerEvent) -> Unit = { event ->
        if (!isStyleDisabledByLibass) {
            onStyleEvent(event)
        }
    }
    val restrictedRowModifier = if (isStyleDisabledByLibass) {
        Modifier
            .alpha(0.35f)
            .focusGroup()
            .focusProperties {
                canFocus = false
                onEnter = { cancelFocusChange() }
            }
    } else {
        Modifier
    }
    val currentAlphaPercent = (Color(subtitleStyle.textColor).alpha * 100f).roundToInt().coerceIn(0, 100)

    LaunchedEffect(Unit) {
        delay(80)
        runCatching { initialFocusRequester.requestFocus() }
    }

    MinimalistDrawerBackHeader(
        title = stringResource(R.string.player_minimalist_subtitle_settings_header),
        onBack = onBack
    )

    DrawerHairlineDivider()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 398.dp)
    ) {
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(start = 10.dp, end = 14.dp, top = 2.dp, bottom = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .dpadRepeatThrottle()
        ) {
            item(key = "prefer_addon_subtitles") {
                MinimalistSubtitleSwitchRow(
                    title = stringResource(R.string.sub_prefer_addon_subtitles),
                    checked = subtitleStyle.preferAddonSubtitles,
                    onToggle = {
                        onStyleEvent(PlayerEvent.OnSetSubtitlePreferAddonSubtitles(!subtitleStyle.preferAddonSubtitles))
                    }
                )
            }

            if (supportsAssStyleCustomization) {
                item(key = "customize_ass") {
                    MinimalistSubtitleSwitchRow(
                        title = stringResource(R.string.subtitle_style_customize_ass),
                        checked = subtitleStyle.customizeAss,
                        onToggle = {
                            onStyleEvent(PlayerEvent.OnSetSubtitleCustomizeAss(!subtitleStyle.customizeAss))
                        }
                    )
                }
            }

            item(key = "font_size") {
                MinimalistSubtitleStepperRow(
                    title = stringResource(R.string.subtitle_style_font_size),
                    valueText = "${subtitleStyle.size}%",
                    decreaseFocusRequester = initialFocusRequester,
                    onDecrease = { onStyleEvent(PlayerEvent.OnSetSubtitleSize(subtitleStyle.size - 10)) },
                    onIncrease = { onStyleEvent(PlayerEvent.OnSetSubtitleSize(subtitleStyle.size + 10)) }
                )
            }

            item(key = "bold") {
                MinimalistSubtitleSwitchRow(
                    title = stringResource(R.string.subtitle_style_bold),
                    checked = subtitleStyle.bold,
                    modifier = restrictedRowModifier,
                    onToggle = {
                        dispatchStyleEvent(PlayerEvent.OnSetSubtitleBold(!subtitleStyle.bold))
                    }
                )
            }

            item(key = "divider_color") {
                MinimalistSettingsInnerDivider()
            }

            item(key = "text_color") {
                MinimalistSubtitleColorRow(
                    title = if (isEditingHdrStyle) {
                        stringResource(R.string.subtitle_style_text_color_hdr)
                    } else {
                        stringResource(R.string.subtitle_style_text_color)
                    },
                    colors = SubtitleTextColorPresets,
                    selectedColorArgb = Color(subtitleStyle.textColor).copy(alpha = 1f).toArgb(),
                    inlineSwatches = false,
                    modifier = restrictedRowModifier,
                    onSelectColor = { color ->
                        val currentAlpha = Color(subtitleStyle.textColor).alpha
                        dispatchStyleEvent(
                            PlayerEvent.OnSetSubtitleTextColor(color.copy(alpha = currentAlpha).toArgb())
                        )
                    }
                )
            }

            item(key = "text_opacity") {
                MinimalistSubtitleStepperRow(
                    title = if (isEditingHdrStyle) {
                        stringResource(R.string.subtitle_style_text_opacity_hdr)
                    } else {
                        stringResource(R.string.subtitle_style_text_opacity)
                    },
                    valueText = "$currentAlphaPercent%",
                    modifier = restrictedRowModifier,
                    onDecrease = {
                        val newAlpha = (currentAlphaPercent - 10).coerceAtLeast(0) / 100f
                        dispatchStyleEvent(
                            PlayerEvent.OnSetSubtitleTextColor(
                                Color(subtitleStyle.textColor).copy(alpha = newAlpha).toArgb()
                            )
                        )
                    },
                    onIncrease = {
                        val newAlpha = (currentAlphaPercent + 10).coerceAtMost(100) / 100f
                        dispatchStyleEvent(
                            PlayerEvent.OnSetSubtitleTextColor(
                                Color(subtitleStyle.textColor).copy(alpha = newAlpha).toArgb()
                            )
                        )
                    }
                )
            }

            if (isEditingHdrStyle) {
                item(key = "hdr_brightness") {
                    MinimalistSubtitleStepperRow(
                        title = stringResource(R.string.subtitle_style_brightness_hdr),
                        valueText = "${subtitleStyle.hdrBrightness}%",
                        modifier = restrictedRowModifier,
                        onDecrease = {
                            dispatchStyleEvent(
                                PlayerEvent.OnSetSubtitleHdrBrightness(subtitleStyle.hdrBrightness - 10)
                            )
                        },
                        onIncrease = {
                            dispatchStyleEvent(
                                PlayerEvent.OnSetSubtitleHdrBrightness(subtitleStyle.hdrBrightness + 10)
                            )
                        }
                    )
                }
            }

            item(key = "divider_outline") {
                MinimalistSettingsInnerDivider()
            }

            item(key = "outline_enabled") {
                MinimalistSubtitleSwitchRow(
                    title = stringResource(R.string.subtitle_style_outline),
                    checked = subtitleStyle.outlineEnabled,
                    modifier = restrictedRowModifier,
                    onToggle = {
                        dispatchStyleEvent(
                            PlayerEvent.OnSetSubtitleOutlineEnabled(!subtitleStyle.outlineEnabled)
                        )
                    }
                )
            }

            item(key = "outline_color") {
                MinimalistSubtitleColorRow(
                    title = stringResource(R.string.player_minimalist_subtitle_outline_color),
                    colors = SubtitleOutlineColorPresets,
                    selectedColorArgb = subtitleStyle.outlineColor,
                    swatchAlpha = if (subtitleStyle.outlineEnabled) 1f else 0.42f,
                    inlineSwatches = true,
                    modifier = restrictedRowModifier,
                    onSelectColor = { color ->
                        if (!subtitleStyle.outlineEnabled) {
                            dispatchStyleEvent(PlayerEvent.OnSetSubtitleOutlineEnabled(true))
                        }
                        dispatchStyleEvent(PlayerEvent.OnSetSubtitleOutlineColor(color.toArgb()))
                    }
                )
            }

            item(key = "divider_position") {
                MinimalistSettingsInnerDivider()
            }

            item(key = "bottom_offset") {
                MinimalistSubtitleStepperRow(
                    title = stringResource(R.string.subtitle_style_bottom_offset),
                    valueText = subtitleStyle.verticalOffset.toString(),
                    modifier = restrictedRowModifier,
                    onDecrease = {
                        dispatchStyleEvent(
                            PlayerEvent.OnSetSubtitleVerticalOffset(subtitleStyle.verticalOffset - 5)
                        )
                    },
                    onIncrease = {
                        dispatchStyleEvent(
                            PlayerEvent.OnSetSubtitleVerticalOffset(subtitleStyle.verticalOffset + 5)
                        )
                    }
                )
            }

            item(key = "reset_defaults") {
                Spacer(modifier = Modifier.height(4.dp))
                MinimalistSubtitleResetButton(
                    modifier = restrictedRowModifier,
                    onClick = { dispatchStyleEvent(PlayerEvent.OnResetSubtitleDefaults) }
                )
            }
        }

        MinimalistVerticalScrollTrack(
            listState = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(end = 4.dp, top = 6.dp, bottom = 6.dp)
        )
    }
}

@Composable
private fun MinimalistSettingsInnerDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 3.dp)
            .height(1.dp)
            .background(MinimalistDividerColor)
    )
}

@Composable
private fun MinimalistSubtitleStepperRow(
    title: String,
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decreaseFocusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    var hasRowFocus by remember { mutableStateOf(false) }
    val rowShape = RoundedCornerShape(11.dp)
    val rowBg by animateColorAsState(
        targetValue = if (hasRowFocus) Color.White.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(durationMillis = 120),
        label = "subtitleStepperRowBg"
    )
    val rowBorder by animateColorAsState(
        targetValue = if (hasRowFocus) Color.White.copy(alpha = 0.24f) else Color.Transparent,
        animationSpec = tween(durationMillis = 120),
        label = "subtitleStepperRowBorder"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(rowBg)
            .border(width = 1.dp, color = rowBorder, shape = rowShape)
            .onFocusChanged { hasRowFocus = it.hasFocus }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.5.sp,
                fontWeight = if (hasRowFocus) FontWeight.Medium else FontWeight.Normal
            ),
            color = MinimalistPrimaryInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinimalistSettingsStepButton(
                    icon = Icons.Default.Remove,
                    contentDescription = stringResource(R.string.cd_decrease),
                    focusRequester = decreaseFocusRequester,
                    onClick = onDecrease
                )
                Text(
                    text = valueText.keepLtr(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (hasRowFocus) MinimalistAccentSky else MinimalistPrimaryInk,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.widthIn(min = 42.dp)
                )
                MinimalistSettingsStepButton(
                    icon = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_increase),
                    onClick = onIncrease
                )
            }
        }
    }
}

@Composable
private fun MinimalistSettingsStepButton(
    icon: ImageVector,
    contentDescription: String,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Card(
        onClick = onClick,
        modifier = Modifier
            .size(28.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
        colors = CardDefaults.colors(
            containerColor = Color.White.copy(alpha = 0.13f),
            focusedContainerColor = MinimalistWhitePillFill
        ),
        shape = CardDefaults.shape(CircleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                shape = CircleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = CircleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.08f, pressedScale = 0.95f)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) MinimalistDarkInk else MinimalistPrimaryInk,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun MinimalistSubtitleSwitchRow(
    title: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rowShape = RoundedCornerShape(11.dp)
    val trackColor by animateColorAsState(
        targetValue = if (checked) Color(0xFF34C759) else Color.White.copy(alpha = 0.22f),
        animationSpec = tween(durationMillis = 150),
        label = "subtitleSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 2.dp,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "subtitleSwitchThumb"
    )

    Card(
        onClick = onToggle,
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                role = Role.Switch
                contentDescription = title
                toggleableState = ToggleableState(checked)
            },
        colors = CardDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = MinimalistFocusedFill
        ),
        shape = CardDefaults.shape(rowShape),
        border = CardDefaults.border(
            border = Border(border = BorderStroke(1.dp, Color.Transparent), shape = rowShape),
            focusedBorder = Border(border = BorderStroke(1.dp, MinimalistFocusedBorder), shape = rowShape)
        ),
        scale = CardDefaults.scale(focusedScale = 1f, pressedScale = 0.99f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                color = MinimalistPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(24.dp)
                        .clip(CircleShape)
                        .background(trackColor)
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = if (checked) 0.30f else 0.16f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(x = thumbOffset.roundToPx(), y = 0) }
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalistSubtitleColorRow(
    title: String,
    colors: List<Color>,
    selectedColorArgb: Int,
    inlineSwatches: Boolean,
    swatchAlpha: Float = 1f,
    onSelectColor: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    var hasRowFocus by remember { mutableStateOf(false) }
    val rowShape = RoundedCornerShape(11.dp)
    val rowBg by animateColorAsState(
        targetValue = if (hasRowFocus) Color.White.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(durationMillis = 120),
        label = "subtitleColorRowBg"
    )
    val rowBorder by animateColorAsState(
        targetValue = if (hasRowFocus) Color.White.copy(alpha = 0.24f) else Color.Transparent,
        animationSpec = tween(durationMillis = 120),
        label = "subtitleColorRowBorder"
    )

    if (inlineSwatches) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(rowBg)
                .border(width = 1.dp, color = rowBorder, shape = rowShape)
                .onFocusChanged { hasRowFocus = it.hasFocus }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = if (hasRowFocus) FontWeight.Medium else FontWeight.Normal
                ),
                color = MinimalistPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                colors.forEach { color ->
                    MinimalistSubtitleColorDot(
                        color = color,
                        swatchAlpha = swatchAlpha,
                        isSelected = color.copy(alpha = 1f).toArgb() == (selectedColorArgb or 0xFF000000.toInt()),
                        onClick = { onSelectColor(color) }
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(rowBg)
                .border(width = 1.dp, color = rowBorder, shape = rowShape)
                .onFocusChanged { hasRowFocus = it.hasFocus }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = if (hasRowFocus) FontWeight.Medium else FontWeight.Normal
                ),
                color = MinimalistPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                colors.forEach { color ->
                    MinimalistSubtitleColorDot(
                        color = color,
                        swatchAlpha = swatchAlpha,
                        isSelected = color.copy(alpha = 1f).toArgb() == (selectedColorArgb or 0xFF000000.toInt()),
                        onClick = { onSelectColor(color) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalistSubtitleColorDot(
    color: Color,
    swatchAlpha: Float,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val checkTint = if (color.luminance() > 0.55f) MinimalistDarkInk else Color.White

    Card(
        onClick = onClick,
        modifier = Modifier
            .size(26.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .semantics {
                role = Role.RadioButton
                selected = isSelected
            },
        colors = CardDefaults.colors(
            containerColor = color.copy(alpha = swatchAlpha),
            focusedContainerColor = color.copy(alpha = swatchAlpha)
        ),
        shape = CardDefaults.shape(CircleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MinimalistAccentSky else Color.White.copy(alpha = 0.34f)
                ),
                shape = CircleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(2.5.dp, Color.White),
                shape = CircleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.16f, pressedScale = 0.96f)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = checkTint.copy(alpha = if (isFocused) 1f else 0.92f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun MinimalistSubtitleResetButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .semantics { role = Role.Button },
        colors = CardDefaults.colors(
            containerColor = Color.White.copy(alpha = 0.08f),
            focusedContainerColor = MinimalistFocusedFill
        ),
        shape = CardDefaults.shape(shape),
        border = CardDefaults.border(
            border = Border(border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), shape = shape),
            focusedBorder = Border(border = BorderStroke(1.5.dp, MinimalistFocusedBorder), shape = shape)
        ),
        scale = CardDefaults.scale(focusedScale = 1f, pressedScale = 0.99f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.player_minimalist_subtitle_reset_defaults),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MinimalistSecondaryInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MinimalistSubtitleAllLanguagesPage(
    languages: List<SubtitleLanguageRailItem>,
    activeLanguageKey: String,
    onBack: () -> Unit,
    onSelectLanguage: (SubtitleLanguageRailItem) -> Unit
) {
    val initialFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(languages, activeLanguageKey) {
        val activeIdx = languages.indexOfFirst { it.key == activeLanguageKey }.coerceAtLeast(0)
        listState.scrollToItem(activeIdx)
        delay(80)
        runCatching { initialFocusRequester.requestFocus() }
    }

    MinimalistDrawerBackHeader(
        title = stringResource(R.string.player_minimalist_subtitles_all_languages),
        onBack = onBack
    )

    DrawerHairlineDivider()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp)
    ) {
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .dpadRepeatThrottle()
        ) {
            items(languages, key = { it.key }) { item ->
                val isLangActive = item.key == activeLanguageKey
                val isInitial = isLangActive || (activeLanguageKey == SubtitleOffLanguageKey && item == languages.firstOrNull())
                MinimalistDrawerRow(
                    title = item.label,
                    subtitle = null,
                    isSelected = isLangActive,
                    trailingText = item.count.toString(),
                    showChevron = true,
                    focusRequester = if (isInitial) initialFocusRequester else null,
                    onClick = { onSelectLanguage(item) }
                )
            }
        }
        MinimalistVerticalScrollTrack(
            listState = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(end = 3.dp, top = 6.dp, bottom = 6.dp)
        )
    }
}

@Composable
private fun MinimalistSubtitleLanguageTracksPage(
    languageLabel: String,
    options: List<SubtitleOptionRailItem>,
    onBack: () -> Unit,
    onSelectOption: (SubtitleOptionRailItem) -> Unit
) {
    val initialFocusRequester = remember { FocusRequester() }
    val backFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(options) {
        if (options.isNotEmpty()) {
            val idx = options.indexOfFirst { it.isSelected }.coerceAtLeast(0)
            listState.scrollToItem(idx)
            delay(80)
            runCatching { initialFocusRequester.requestFocus() }
        } else {
            delay(80)
            runCatching { backFocusRequester.requestFocus() }
        }
    }

    MinimalistDrawerBackHeader(
        title = stringResource(
            R.string.player_minimalist_subtitles_language_header,
            languageLabel.uppercase(Locale.getDefault())
        ),
        focusRequester = if (options.isEmpty()) backFocusRequester else null,
        onBack = onBack
    )

    DrawerHairlineDivider()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 368.dp)
    ) {
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(start = 8.dp, end = 12.dp, top = 2.dp, bottom = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .dpadRepeatThrottle()
        ) {
            items(options, key = { it.id }) { option ->
                val isInitial = option.isSelected || (options.none { it.isSelected } && option == options.firstOrNull())
                val subtitleLine = listOfNotNull(
                    option.sourceLabel.takeIf { it.isNotBlank() },
                    option.formatBadge?.takeIf { it.isNotBlank() },
                    option.meta?.takeIf { it.isNotBlank() && it != option.title }
                ).distinct().joinToString(" • ").takeIf { it.isNotEmpty() }

                MinimalistDrawerRow(
                    title = option.title,
                    subtitle = subtitleLine,
                    titleMaxLines = 2,
                    isSelected = option.isSelected,
                    trailingText = null,
                    showChevron = false,
                    focusRequester = if (isInitial) initialFocusRequester else null,
                    onClick = { onSelectOption(option) }
                )
            }
        }
        MinimalistVerticalScrollTrack(
            listState = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(end = 4.dp, top = 6.dp, bottom = 6.dp)
        )
    }
}

// =============================================================================
// Shared Drawer Building Blocks
// =============================================================================

@Composable
private fun DrawerHairlineDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(1.dp)
            .background(MinimalistDividerColor)
    )
}

@Composable
private fun MinimalistDrawerBackHeader(
    title: String,
    focusRequester: FocusRequester? = null,
    onBack: () -> Unit
) {
    Card(
        onClick = onBack,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
        colors = CardDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = MinimalistFocusedFill
        ),
        shape = CardDefaults.shape(RoundedCornerShape(10.dp)),
        border = CardDefaults.border(
            border = Border(border = BorderStroke(1.dp, Color.Transparent), shape = RoundedCornerShape(10.dp)),
            focusedBorder = Border(border = BorderStroke(1.dp, MinimalistFocusedBorder), shape = RoundedCornerShape(10.dp))
        ),
        scale = CardDefaults.scale(focusedScale = 1f, pressedScale = 0.99f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_back),
                tint = MinimalistSecondaryInk,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.0.sp
                ),
                color = MinimalistSecondaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MinimalistDrawerRow(
    title: String,
    subtitle: String?,
    isSelected: Boolean,
    trailingText: String?,
    showChevron: Boolean,
    leadingIcon: ImageVector? = null,
    titleMaxLines: Int = 1,
    trailingTextColor: Color = MinimalistSecondaryInk,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val rowShape = RoundedCornerShape(11.dp)
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                role = Role.Button
                selected = isSelected
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
        colors = CardDefaults.colors(
            containerColor = if (isSelected) MinimalistSelectedFill else Color.Transparent,
            focusedContainerColor = MinimalistFocusedFill
        ),
        shape = CardDefaults.shape(rowShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) Color.White.copy(alpha = 0.14f) else Color.Transparent
                ),
                shape = rowShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.dp, MinimalistFocusedBorder),
                shape = rowShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1f, pressedScale = 0.99f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MinimalistSecondaryInk,
                    modifier = Modifier.size(17.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = MinimalistPrimaryInk,
                    maxLines = titleMaxLines,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MinimalistTertiaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = trailingTextColor,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (isSelected && !showChevron) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MinimalistPrimaryInk,
                    modifier = Modifier.size(16.dp)
                )
            } else if (showChevron) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MinimalistPrimaryInk,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MinimalistTertiaryInk,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

/**
 * Thin Apple TV-style vertical scroll thumb drawn along the right edge of scrollable lists.
 */
@Composable
private fun MinimalistVerticalScrollTrack(
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val layoutInfo = listState.layoutInfo
    val totalItems = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo
    if (totalItems <= visibleItems.size || visibleItems.isEmpty()) return

    val firstIndex = visibleItems.first().index.toFloat()
    val thumbFraction = (visibleItems.size.toFloat() / totalItems.toFloat()).coerceIn(0.14f, 0.85f)
    val maxScrollIndex = (totalItems - visibleItems.size).coerceAtLeast(1).toFloat()
    val progressFraction = (firstIndex / maxScrollIndex).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .width(3.dp)
            .drawBehind {
                val trackCorner = size.width / 2f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.14f),
                    cornerRadius = CornerRadius(trackCorner, trackCorner)
                )
                val thumbHeight = size.height * thumbFraction
                val thumbTop = (size.height - thumbHeight) * progressFraction
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(0f, thumbTop),
                    size = Size(size.width, thumbHeight),
                    cornerRadius = CornerRadius(trackCorner, trackCorner)
                )
            }
    )
}

// =============================================================================
// 7. Minimalist Pause Overlay (Style 1 — Clean Atmospheric Scrim + Cast Chips)
// =============================================================================

@Composable
internal fun MinimalistPauseOverlay(
    visible: Boolean,
    onClose: () -> Unit,
    title: String,
    logo: String?,
    episodeTitle: String?,
    season: Int?,
    episode: Int?,
    year: String?,
    type: String?,
    description: String?,
    cast: List<MetaCastMember>,
    viewModel: PlayerViewModel,
    playbackSpeed: Float,
    hideCast: Boolean = false,
    showClock: Boolean = true,
    contentBrightness: Float = 1f,
    modifier: Modifier = Modifier
) {
    var selectedCastMember by remember { mutableStateOf<MetaCastMember?>(null) }
    var castRevealedForPause by remember { mutableStateOf(false) }

    LaunchedEffect(visible, hideCast) {
        if (!visible) {
            selectedCastMember = null
            castRevealedForPause = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(260)),
        exit = fadeOut(animationSpec = tween(200)),
        modifier = modifier
    ) {
        val timeline by viewModel.playbackTimeline.collectAsState()
        val runtimeLabel = remember(timeline.duration) {
            formatMinimalistRuntimeMinutes(timeline.duration)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .playerControlsBrightness(contentBrightness)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onClose() })
                }
        ) {
            // Atmospheric bottom gradient scrim (upper frame stays crisp and open)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.22f),
                            0.35f to Color.Black.copy(alpha = 0.14f),
                            0.62f to Color.Black.copy(alpha = 0.58f),
                            1.0f to Color.Black.copy(alpha = 0.92f)
                        )
                    )
            )

            // Top-right clock capsule
            if (showClock) {
                MinimalistClockOverlayHost(
                    viewModel = viewModel,
                    playbackSpeed = playbackSpeed,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 24.dp, end = 28.dp)
                )
            }

            // Bottom-left metadata or Cast Bio view
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 48.dp, end = 48.dp, top = 40.dp, bottom = 42.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                val member = selectedCastMember
                if (member != null) {
                    MinimalistPauseCastDetail(
                        member = member,
                        onBack = { selectedCastMember = null }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.72f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MinimalistLogoOrTitle(
                            logoUrl = logo,
                            title = title,
                            maxLogoHeight = 82.dp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val isSeries = type.equals("series", ignoreCase = true) ||
                            type.equals("tv", ignoreCase = true) ||
                            (season != null && episode != null)
                        val context = LocalContext.current
                        val localizedEpisode = episodeTitle
                            ?.takeIf { it.isNotBlank() }
                            ?.localizeEpisodeTitle(context)

                        if (isSeries && season != null && episode != null) {
                            val headerLine = if (localizedEpisode != null) {
                                "S$season:E$episode • $localizedEpisode"
                            } else {
                                "S$season:E$episode"
                            }
                            Text(
                                text = headerLine,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MinimalistPrimaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else if (!localizedEpisode.isNullOrBlank()) {
                            Text(
                                text = localizedEpisode,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MinimalistPrimaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val metaLine = listOfNotNull(
                            year?.takeIf { it.isNotBlank() },
                            runtimeLabel
                        ).joinToString(" • ")
                        if (metaLine.isNotEmpty()) {
                            Text(
                                text = metaLine,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                                color = MinimalistTertiaryInk,
                                maxLines = 1
                            )
                        }

                        if (!description.isNullOrBlank()) {
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    textDirection = description.contentTextDirection()
                                ),
                                color = MinimalistSecondaryInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (cast.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.player_minimalist_cast_label),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MinimalistPrimaryInk.copy(alpha = 0.9f)
                            )

                            if (hideCast && !castRevealedForPause) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.cast_hidden_spoiler),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MinimalistSecondaryInk
                                    )
                                    MinimalistCastChip(
                                        label = stringResource(R.string.action_show_cast),
                                        onClick = { castRevealedForPause = true }
                                    )
                                }
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(cast.take(8)) { castMember ->
                                        MinimalistCastChip(
                                            label = castMember.name,
                                            onClick = { selectedCastMember = castMember }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalistCastChip(
    label: String,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = Modifier.onFocusChanged { isFocused = it.isFocused },
        colors = CardDefaults.colors(
            containerColor = Color(0x9E1C212E),
            focusedContainerColor = MinimalistWhitePillFill
        ),
        shape = CardDefaults.shape(MinimalistCapsuleShape),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                shape = MinimalistCapsuleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = MinimalistCapsuleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.04f, pressedScale = 0.97f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            color = if (isFocused) MinimalistDarkInk else MinimalistPrimaryInk,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun MinimalistPauseCastDetail(
    member: MetaCastMember,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(0.75f),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onBack)
                .semantics { role = Role.Button },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = MinimalistSecondaryInk,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.pause_back_to_details),
                style = MaterialTheme.typography.bodyMedium,
                color = MinimalistSecondaryInk
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (!member.photo.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(member.photo)
                        .crossfade(true)
                        .build(),
                    contentDescription = member.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 128.dp, height = 188.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MinimalistPrimaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!member.character.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.pause_as_character, member.character),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MinimalistSecondaryInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// =============================================================================
// Compose Previews (for visual verification in Android Studio)
// =============================================================================

@Preview(showBackground = true, backgroundColor = 0xFF101824, widthDp = 760, heightDp = 120)
@Composable
private fun TopSyncDelayCapsuleSubtitlePreview() {
    NuvioTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF101824)),
            contentAlignment = Alignment.Center
        ) {
            TopSyncDelayCapsule(
                mode = TopSyncMode.SUBTITLE,
                delayMs = -200,
                minDelayMs = SUBTITLE_DELAY_MIN_MS,
                maxDelayMs = SUBTITLE_DELAY_MAX_MS,
                stepMs = SUBTITLE_DELAY_STEP_MS,
                onAdjustDelay = {},
                onResetDelay = {},
                onOpenSyncByLine = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 760, heightDp = 120)
@Composable
private fun TopSyncDelayCapsuleAudioPreview() {
    NuvioTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            TopSyncDelayCapsule(
                mode = TopSyncMode.AUDIO,
                delayMs = 150,
                minDelayMs = AUDIO_DELAY_MIN_MS,
                maxDelayMs = AUDIO_DELAY_MAX_MS,
                stepMs = AUDIO_DELAY_STEP_MS,
                onAdjustDelay = {},
                onResetDelay = {},
                onOpenSyncByLine = null,
                onDismiss = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF101824, widthDp = 420, heightDp = 100)
@Composable
private fun MinimalistClockCapsulePreview() {
    NuvioTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF101824)),
            contentAlignment = Alignment.Center
        ) {
            MinimalistClockCapsule(
                currentTimeText = "10:03 AM",
                endTimeText = "10:16 AM"
            )
        }
    }
}

// =============================================================================
// 10. Minimalist Floating Next Episode Capsule (Style 2 — Ultra-Minimalist Pill)
// =============================================================================

@Composable
internal fun MinimalistPostPlayOverlay(
    mode: PostPlayMode?,
    controlsVisible: Boolean,
    nextEpisodeFocusRequester: FocusRequester,
    progressBarFocusRequester: FocusRequester?,
    leftFocusRequester: FocusRequester?,
    onPlayNext: () -> Unit,
    onContinueStillWatching: () -> Unit,
    onDismissStillWatching: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slideRtl = isRtlLayout()
    val transition = updateTransition(targetState = mode, label = "MinimalistPostPlayMode")

    transition.AnimatedVisibility(
        visible = { it != null },
        enter = slideInHorizontally(
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
            initialOffsetX = { (it / 2).towardEnd(slideRtl) }
        ) + fadeIn(animationSpec = tween(durationMillis = 200)),
        exit = slideOutHorizontally(
            animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
            targetOffsetX = { (it / 2).towardEnd(slideRtl) }
        ) + fadeOut(animationSpec = tween(durationMillis = 150)),
        modifier = modifier
    ) {
        transition.AnimatedContent(
            transitionSpec = {
                fadeIn(animationSpec = tween(NuvioMotion.tokens.durations.fast)) togetherWith
                    fadeOut(animationSpec = tween(120))
            },
            contentKey = { it?.let { current -> current::class } }
        ) { current ->
            when (current) {
                is PostPlayMode.AutoPlay -> MinimalistAutoPlayCapsule(
                    mode = current,
                    controlsVisible = controlsVisible,
                    nextEpisodeFocusRequester = nextEpisodeFocusRequester,
                    progressBarFocusRequester = progressBarFocusRequester,
                    leftFocusRequester = leftFocusRequester,
                    onPlayNext = onPlayNext
                )
                is PostPlayMode.StillWatching -> MinimalistStillWatchingCapsule(
                    mode = current,
                    onContinue = onContinueStillWatching,
                    onDismiss = onDismissStillWatching
                )
                null -> Unit
            }
        }
    }
}

@Composable
private fun MinimalistAutoPlayCapsule(
    mode: PostPlayMode.AutoPlay,
    controlsVisible: Boolean,
    nextEpisodeFocusRequester: FocusRequester,
    progressBarFocusRequester: FocusRequester?,
    leftFocusRequester: FocusRequester?,
    onPlayNext: () -> Unit
) {
    val context = LocalContext.current
    val nextEpisode = mode.nextEpisode
    val isPlayable = nextEpisode.hasAired

    var placedFocused by remember(nextEpisode.videoId, controlsVisible) { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    var maxCountdownSec by remember(nextEpisode.videoId) { mutableIntStateOf(0) }
    val countdownSec = mode.countdownSec
    if (countdownSec != null && countdownSec > maxCountdownSec) {
        maxCountdownSec = countdownSec
    }

    val episodeCode = if (nextEpisode.isOtherType) {
        null
    } else {
        stringResource(R.string.season_episode_format, nextEpisode.season, nextEpisode.episode)
    }
    val episodeTitle = remember(context, nextEpisode.title) {
        nextEpisode.title.localizeEpisodeTitle(context)
    }
    val upNextLabel = stringResource(R.string.player_minimalist_up_next)

    Card(
        onClick = { if (isPlayable) onPlayNext() },
        shape = CardDefaults.shape(MinimalistCapsuleShape),
        colors = CardDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = Color.Transparent
        ),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, MinimalistGlassBorder),
                shape = MinimalistCapsuleShape
            ),
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.62f)),
                shape = MinimalistCapsuleShape
            )
        ),
        scale = CardDefaults.scale(focusedScale = 1.02f, pressedScale = 0.99f),
        modifier = Modifier
            .widthIn(min = 248.dp, max = 432.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .focusRequester(nextEpisodeFocusRequester)
            .onPlaced {
                if (!controlsVisible && !placedFocused) {
                    placedFocused = true
                    runCatching { nextEpisodeFocusRequester.requestFocus() }
                }
            }
            .then(
                if (progressBarFocusRequester != null || leftFocusRequester != null) {
                    Modifier.focusProperties {
                        progressBarFocusRequester?.let { down = it }
                        leftFocusRequester?.let { left = it }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier
                .clip(MinimalistCapsuleShape)
                .background(MinimalistCapsuleBrush)
                .drawWithContent {
                    drawContent()
                    val inset = 22.dp.toPx().coerceAtMost(size.width * 0.2f)
                    drawLine(
                        color = MinimalistGlassTopHighlight,
                        start = Offset(x = inset, y = 1.dp.toPx()),
                        end = Offset(x = size.width - inset, y = 1.dp.toPx()),
                        strokeWidth = 0.75.dp.toPx()
                    )
                }
                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MinimalistPlayCountdownBadge(
                isPlayable = isPlayable,
                isSearching = mode.searching,
                countdownSec = countdownSec,
                maxCountdownSec = maxCountdownSec
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val eyebrowPrefix = listOfNotNull(
                        upNextLabel,
                        episodeCode
                    ).joinToString(" · ")
                    Text(
                        text = eyebrowPrefix,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        ),
                        color = MinimalistTertiaryInk,
                        maxLines = 1,
                        softWrap = false
                    )
                    when {
                        !isPlayable && !nextEpisode.unairedMessage.isNullOrBlank() -> {
                            Text(
                                text = "· ${nextEpisode.unairedMessage}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MinimalistSecondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        mode.searching -> {
                            Text(
                                text = "· ${stringResource(R.string.next_episode_finding_source)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MinimalistAccentSky,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        countdownSec != null -> {
                            Text(
                                text = "· ${countdownSec}s".keepLtr(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MinimalistAccentSky,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Text(
                    text = episodeTitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MinimalistPrimaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(MinimalistCapsuleShape)
                    .background(
                        when {
                            !isPlayable -> Color.White.copy(alpha = 0.08f)
                            isFocused -> Color.White.copy(alpha = 0.22f)
                            else -> Color.White.copy(alpha = 0.13f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(
                            alpha = when {
                                !isPlayable -> 0.12f
                                isFocused -> 0.42f
                                else -> 0.22f
                            }
                        ),
                        shape = MinimalistCapsuleShape
                    )
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPlayable) {
                        stringResource(R.string.player_minimalist_play_now)
                    } else {
                        stringResource(R.string.next_episode_unaired)
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isPlayable) MinimalistPrimaryInk else MinimalistTertiaryInk,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun MinimalistPlayCountdownBadge(
    isPlayable: Boolean,
    isSearching: Boolean,
    countdownSec: Int?,
    maxCountdownSec: Int
) {
    val targetFraction = when {
        countdownSec != null && maxCountdownSec > 0 ->
            (countdownSec.toFloat() / maxCountdownSec.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 320, easing = LinearEasing),
        label = "minimalistNextEpisodeRing"
    )
    val spinTransition = rememberInfiniteTransition(label = "minimalistNextEpisodeSearchSpin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "minimalistNextEpisodeSpinAngle"
    )

    Box(
        modifier = Modifier.size(38.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.2.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = Color.White.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx)
            )

            when {
                isSearching -> {
                    drawArc(
                        color = MinimalistAccentSky,
                        startAngle = spinAngle - 90f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
                countdownSec != null && maxCountdownSec > 0 -> {
                    drawArc(
                        color = MinimalistAccentSky,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    if (isPlayable) MinimalistWhitePillFill else Color.White.copy(alpha = 0.14f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = if (isPlayable) MinimalistDarkInk else MinimalistTertiaryInk,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun MinimalistStillWatchingCapsule(
    mode: PostPlayMode.StillWatching,
    onContinue: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val continueFocusRequester = remember { FocusRequester() }
    val exitFocusRequester = remember { FocusRequester() }
    var continueFocused by remember { mutableStateOf(false) }
    var exitButtonFocused by remember { mutableStateOf(false) }

    val nextEpisode = mode.nextEpisode
    val episodeCode = if (nextEpisode.isOtherType) {
        null
    } else {
        stringResource(R.string.season_episode_format, nextEpisode.season, nextEpisode.episode)
    }
    val localizedTitle = remember(context, nextEpisode.title) {
        nextEpisode.title.localizeEpisodeTitle(context)
    }
    val episodeLine = if (episodeCode != null) "$episodeCode · $localizedTitle" else localizedTitle
    val isRtl = isRtlLayout()

    Row(
        modifier = Modifier
            .widthIn(min = 260.dp, max = 448.dp)
            .minimalistGlassSurface(shape = MinimalistCapsuleShape, brush = MinimalistCapsuleBrush)
            .padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = stringResource(R.string.player_minimalist_still_watching_short),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    ),
                    color = MinimalistTertiaryInk,
                    maxLines = 1,
                    softWrap = false
                )
                mode.countdownSec?.let { seconds ->
                    Text(
                        text = "· ${seconds}s".keepLtr(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MinimalistAccentSky,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Text(
                text = episodeLine,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MinimalistPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Card(
            onClick = onContinue,
            shape = CardDefaults.shape(MinimalistCapsuleShape),
            colors = CardDefaults.colors(
                containerColor = MinimalistWhitePillFill,
                focusedContainerColor = Color.White
            ),
            border = CardDefaults.border(
                border = Border(border = BorderStroke(1.dp, Color.Transparent), shape = MinimalistCapsuleShape),
                focusedBorder = Border(border = BorderStroke(2.dp, MinimalistAccentSky), shape = MinimalistCapsuleShape)
            ),
            scale = CardDefaults.scale(focusedScale = 1.05f, pressedScale = 0.97f),
            modifier = Modifier
                .focusRequester(continueFocusRequester)
                .onPlaced {
                    if (!continueFocused) {
                        continueFocused = true
                        runCatching { continueFocusRequester.requestFocus() }
                    }
                }
                .focusProperties {
                    if (isRtl) left = exitFocusRequester else right = exitFocusRequester
                    if (isRtl) right = Cancel else left = Cancel
                }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MinimalistDarkInk,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = stringResource(R.string.player_minimalist_continue_action),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MinimalistDarkInk,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Card(
            onClick = onDismiss,
            shape = CardDefaults.shape(CircleShape),
            colors = CardDefaults.colors(
                containerColor = Color.White.copy(alpha = 0.10f),
                focusedContainerColor = MinimalistWhitePillFill
            ),
            border = CardDefaults.border(
                border = Border(border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)), shape = CircleShape),
                focusedBorder = Border(border = BorderStroke(1.5.dp, Color.White), shape = CircleShape)
            ),
            scale = CardDefaults.scale(focusedScale = 1.08f, pressedScale = 0.96f),
            modifier = Modifier
                .size(32.dp)
                .onFocusChanged { exitButtonFocused = it.isFocused }
                .focusRequester(exitFocusRequester)
                .focusProperties {
                    if (isRtl) right = continueFocusRequester else left = continueFocusRequester
                    if (isRtl) left = Cancel else right = Cancel
                }
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.still_watching_exit),
                    tint = if (exitButtonFocused) MinimalistDarkInk else MinimalistSecondaryInk,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
