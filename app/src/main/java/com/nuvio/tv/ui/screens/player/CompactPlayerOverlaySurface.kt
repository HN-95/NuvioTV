@file:OptIn(ExperimentalTvMaterial3Api::class)

package com.nuvio.tv.ui.screens.player

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.util.isRtlLayout

internal val CompactOverlayPanelShape = RoundedCornerShape(14.dp)
internal val CompactQuickOverlayWidth = 316.dp
internal val CompactSidePanelWidth = 368.dp
internal val CompactOverlayEdgePadding = 14.dp

private val CompactGlassBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xBD141720),
        Color(0xD0090B10)
    )
)
private val CompactGlassBorderColor = Color(0x2BFFFFFF)
private val CompactGlassTopHighlightColor = Color(0x28FFFFFF)

internal fun Modifier.compactGlassPanel(
    shape: Shape = CompactOverlayPanelShape
): Modifier = this
    .clip(shape)
    .background(CompactGlassBackgroundBrush)
    .border(width = 1.dp, color = CompactGlassBorderColor, shape = shape)
    .drawWithContent {
        drawContent()
        drawLine(
            color = CompactGlassTopHighlightColor,
            start = Offset(x = 14.dp.toPx(), y = 1.dp.toPx()),
            end = Offset(x = size.width - 14.dp.toPx(), y = 1.dp.toPx()),
            strokeWidth = 0.75.dp.toPx()
        )
    }

/**
 * Translucent, scrim-free floating host anchored to the end edge of the player screen.
 */
@Composable
internal fun CompactOverlaySlideHost(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    captureKeys: Boolean = false,
    dismissOnBackgroundClick: Boolean = false,
    contentBrightness: Float = 1f,
    contentAlignment: Alignment = Alignment.CenterEnd,
    content: @Composable BoxScope.() -> Unit
) {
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
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(visible, captureKeys) {
            if (visible && captureKeys) {
                runCatching { focusRequester.requestFocus() }
            }
        }

        Box(
            contentAlignment = contentAlignment,
            modifier = Modifier
                .fillMaxSize()
                .playerControlsBrightness(contentBrightness)
                .then(
                    if (dismissOnBackgroundClick) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures(onTap = { onDismiss() })
                        }
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (captureKeys) {
                        Modifier
                            .focusRequester(focusRequester)
                            .onKeyEvent { event ->
                                if (event.nativeKeyEvent.action != KeyEvent.ACTION_DOWN) {
                                    return@onKeyEvent false
                                }
                                when (event.nativeKeyEvent.keyCode) {
                                    KeyEvent.KEYCODE_BACK,
                                    KeyEvent.KEYCODE_ESCAPE -> {
                                        onDismiss()
                                        true
                                    }

                                    else -> false
                                }
                            }
                            .focusable()
                    } else {
                        Modifier
                    }
                )
                .padding(CompactOverlayEdgePadding),
            content = content
        )
    }
}

internal data class CompactOverlayTab(
    val id: String,
    val label: String,
    val focusRequester: FocusRequester
)

@Composable
internal fun CompactOverlayTabBar(
    tabs: List<CompactOverlayTab>,
    selectedTabId: String,
    onSelectTab: (String) -> Unit,
    downFocusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = tab.id == selectedTabId
            val leftRequester = tabs.getOrNull(index - 1)?.focusRequester
            val rightRequester = tabs.getOrNull(index + 1)?.focusRequester
            Card(
                onClick = { onSelectTab(tab.id) },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(tab.focusRequester)
                    .focusProperties {
                        if (leftRequester != null) start = leftRequester
                        if (rightRequester != null) end = rightRequester
                        if (downFocusRequester != null) down = downFocusRequester
                    },
                colors = CardDefaults.colors(
                    containerColor = if (isSelected) Color.White.copy(alpha = 0.92f) else Color.Transparent,
                    focusedContainerColor = if (isSelected) Color.White else Color.White.copy(alpha = 0.16f)
                ),
                shape = CardDefaults.shape(RoundedCornerShape(7.dp)),
                border = CardDefaults.border(
                    border = Border(
                        border = BorderStroke(1.dp, Color.Transparent),
                        shape = RoundedCornerShape(7.dp)
                    ),
                    focusedBorder = Border(
                        border = NuvioTheme.focusRing.border(1.5.dp),
                        shape = RoundedCornerShape(7.dp)
                    )
                ),
                scale = CardDefaults.scale(focusedScale = 1f, pressedScale = 1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFF0C0E14) else Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
