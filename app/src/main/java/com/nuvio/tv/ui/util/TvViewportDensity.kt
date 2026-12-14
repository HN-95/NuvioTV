package com.nuvio.tv.ui.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.util.DisplayMetrics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.window.DialogWindowProvider
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

internal const val TV_REFERENCE_WIDTH_DP = 960f
internal const val TV_REFERENCE_HEIGHT_DP = 540f
private const val MIN_TV_VIEWPORT_DENSITY = 0.5f
private const val DENSITY_EPSILON = 0.0005f

internal data class TvViewportMetrics(
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val smallestScreenWidthDp: Int,
    val densityDpi: Int
)

/**
 * Normalizes Compose [Density] when Android TV switches physical display resolution
 * (for example, 4K -> 1080p or 720p via `preferredDisplayModeId` resolution matching)
 * without updating `DisplayMetrics.density`.
 *
 * Standard Android TV layouts target a 960x540 dp viewport across 720p, 1080p, and 4K.
 * If a 4K UI (density 4.0) drops to a 1920x1080 window while density stays pinned at 4.0,
 * the logical viewport shrinks to 480x270 dp and fixed-width overlays overflow screen borders.
 * Scaling density down so the landscape viewport preserves at least 960x540 dp keeps every
 * overlay and dialog proportionally positioned while leaving normal 4K/1080p/720p setups untouched.
 */
internal fun resolveTvViewportDensity(
    systemDensity: Density,
    viewportWidthPx: Int,
    viewportHeightPx: Int,
    maxFontScale: Float = 1.15f
): Density {
    val clampedFontScale = systemDensity.fontScale.coerceAtMost(maxFontScale)
    if (viewportWidthPx <= 0 || viewportHeightPx <= 0 || systemDensity.density <= 0f) {
        return Density(density = systemDensity.density, fontScale = clampedFontScale)
    }
    // Only normalize landscape TV viewports; avoid distorting portrait phone/tablet layouts.
    if (viewportWidthPx <= viewportHeightPx) {
        return Density(density = systemDensity.density, fontScale = clampedFontScale)
    }
    val widthDensity = viewportWidthPx / TV_REFERENCE_WIDTH_DP
    val heightDensity = viewportHeightPx / TV_REFERENCE_HEIGHT_DP
    val targetDensity = minOf(systemDensity.density, widthDensity, heightDensity)
        .coerceAtLeast(MIN_TV_VIEWPORT_DENSITY)
    return Density(
        density = targetDensity,
        fontScale = clampedFontScale
    )
}

internal fun resolveTvViewportMetrics(
    systemDensity: Density,
    effectiveDensity: Density,
    viewportWidthPx: Int,
    viewportHeightPx: Int
): TvViewportMetrics? {
    if (viewportWidthPx <= 0 ||
        viewportHeightPx <= 0 ||
        effectiveDensity.density <= 0f ||
        abs(effectiveDensity.density - systemDensity.density) < DENSITY_EPSILON
    ) {
        return null
    }
    val screenWidthDp = (viewportWidthPx / effectiveDensity.density).roundToInt().coerceAtLeast(1)
    val screenHeightDp = (viewportHeightPx / effectiveDensity.density).roundToInt().coerceAtLeast(1)
    return TvViewportMetrics(
        screenWidthDp = screenWidthDp,
        screenHeightDp = screenHeightDp,
        smallestScreenWidthDp = min(screenWidthDp, screenHeightDp),
        densityDpi = (effectiveDensity.density * DisplayMetrics.DENSITY_DEFAULT).roundToInt()
    )
}

/**
 * Returns a [Configuration] consistent with [effectiveDensity] whenever viewport density
 * normalization is active, or [systemConfiguration] directly when no scaling was needed.
 */
internal fun resolveTvViewportConfiguration(
    systemConfiguration: Configuration,
    systemDensity: Density,
    effectiveDensity: Density,
    viewportWidthPx: Int,
    viewportHeightPx: Int
): Configuration {
    val metrics = resolveTvViewportMetrics(
        systemDensity = systemDensity,
        effectiveDensity = effectiveDensity,
        viewportWidthPx = viewportWidthPx,
        viewportHeightPx = viewportHeightPx
    ) ?: return systemConfiguration
    return Configuration(systemConfiguration).apply {
        this.screenWidthDp = metrics.screenWidthDp
        this.screenHeightDp = metrics.screenHeightDp
        this.smallestScreenWidthDp = metrics.smallestScreenWidthDp
        this.densityDpi = metrics.densityDpi
    }
}

/**
 * Mirrors the host [Activity] window's `preferredDisplayModeId` onto a Compose `Dialog` window
 * so opening in-player dialogs during resolution/frame-rate matched playback does not trigger
 * a display mode switch or mismatched dialog bounds.
 */
@Composable
internal fun SyncDialogDisplayMode() {
    val view = LocalView.current
    val context = LocalContext.current
    SideEffect {
        val hostModeId = context.findHostActivity()?.window?.attributes?.preferredDisplayModeId ?: 0
        if (hostModeId == 0) return@SideEffect
        val dialogWindow = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        val attrs = dialogWindow.attributes
        if (attrs.preferredDisplayModeId != hostModeId) {
            attrs.preferredDisplayModeId = hostModeId
            dialogWindow.attributes = attrs
        }
    }
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}
