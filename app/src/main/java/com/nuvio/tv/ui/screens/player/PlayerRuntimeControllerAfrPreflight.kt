package com.nuvio.tv.ui.screens.player

import android.app.Activity
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.Display
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.nuvio.tv.core.player.DolbyVisionConversionStats
import com.nuvio.tv.core.player.DoviBridge
import com.nuvio.tv.core.player.FrameRateUtils
import com.nuvio.tv.core.player.Hdr10PlusDetectionStats
import com.nuvio.tv.data.local.Dv7HandlingMode
import com.nuvio.tv.data.local.FrameRateMatchingMode
import com.nuvio.tv.data.local.PlayerSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext

/**
 * AFR preflight probe budgets.
 *
 * Keep user-facing wait short. Cold debrid/CDN TTFB is handled by a tiny Range warmup
 * inside the OkHttp probe (not by inflating these ceilings). NextLib/extractor only use
 * whatever remains of the total deadline after OkHttp.
 */
internal const val AFR_PREFLIGHT_OKHTTP_TIMEOUT_MS = 15_000L
internal const val AFR_PREFLIGHT_NEXTLIB_TIMEOUT_MS = 10_000L
internal const val AFR_PREFLIGHT_FALLBACK_TIMEOUT_MS = 5_000L
internal const val AFR_PREFLIGHT_TOTAL_TIMEOUT_MS = 18_000L
/** Minimum remaining time to attempt NextLib / extractor after OkHttp. */
internal const val AFR_PREFLIGHT_MIN_STAGE_MS = 2_000L

/** A stream switch or a player release: a preflight still running for the old stream stands down. */
internal fun PlayerRuntimeController.cancelAfrPreflight() {
    afrPreflightGate.cancel()
    _uiState.update { it.copy(afrProbeRunning = false) }
}

internal suspend fun PlayerRuntimeController.runAfrPreflightIfEnabled(
    url: String,
    headers: Map<String, String>,
    frameRateMatchingMode: FrameRateMatchingMode,
    resolutionMatchingEnabled: Boolean,
    mimeType: String? = null,
    preflightToken: Long = afrPreflightGate.token()
) {
    fun isStale() = !afrPreflightGate.isCurrent(preflightToken)
    if (isStale()) return
    mpvDelayStartAfterAfrSwitch = false

    if (frameRateMatchingMode == FrameRateMatchingMode.OFF) {
        _uiState.update {
            it.clearFrameRateDetection().copy(afrProbeRunning = false)
        }
        return
    }

    val activity = currentHostActivity()
    if (activity == null) {
        Log.w(PlayerRuntimeController.TAG, "AFR preflight skipped: host activity unavailable")
        return
    }

    if (_uiState.value.afrProbeRunning || _uiState.value.detectedFrameRateSource != null) {
        Log.d(PlayerRuntimeController.TAG, "AFR preflight: already running or completed, skipping duplicate execution")
        return
    }

    _uiState.update {
        it.clearFrameRateDetection().copy(afrProbeRunning = true)
    }

    // Original stream headers (without Range) – used for NextLib bypass decision.
    // If these contain auth/custom headers, NextLib is skipped (MediaInfoBuilder cannot forward them).
    val streamHeaders = FrameRateUtils.streamHeadersForAfrProbe(headers)
    // Extractor fallback headers – add Connection: close for proper connection teardown.
    val probeHeaders = FrameRateUtils.extractorProbeHeaders(headers)
    val effectiveMimeType = mimeType ?: currentStreamMimeType
    val filename = currentFilename
    val deadlineElapsedRealtime = SystemClock.elapsedRealtime() + AFR_PREFLIGHT_TOTAL_TIMEOUT_MS

    fun remainingMs(): Long =
        (deadlineElapsedRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)

    try {
        val cached = FrameRateUtils.getCachedFrameRate(url, headers, filename)
        if (cached != null) {
            Log.d(PlayerRuntimeController.TAG, "AFR preflight: cache hit! Using cached FPS=${cached.snapped}")
            _uiState.update {
                it.copy(
                    detectedFrameRateRaw = cached.raw,
                    detectedFrameRate = cached.snapped,
                    detectedFrameRateSource = FrameRateSource.PROBE
                )
            }
            val prefer23976ProbeBias = cached.raw in 23.95f..23.999f
            val targetFrameRate = FrameRateUtils.refineFrameRateForDisplay(
                activity = activity,
                detectedFps = cached.snapped,
                prefer23976Near24 = prefer23976ProbeBias
            )
            val initialDisplayModeId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                withContext(Dispatchers.Main) {
                    activity.window?.decorView?.display?.mode?.modeId
                }
            } else {
                null
            }

            if (isStale()) return
            val result = FrameRateUtils.matchFrameRateAndWait(
                activity = activity,
                frameRate = targetFrameRate,
                videoWidth = cached.videoWidth,
                videoHeight = cached.videoHeight,
                resolutionMatchingEnabled = resolutionMatchingEnabled
            )
            if (isStale()) return

            if (result != null) {
                val switchedDisplayMode = initialDisplayModeId != null &&
                    initialDisplayModeId != result.appliedMode.modeId
                mpvDelayStartAfterAfrSwitch = switchedDisplayMode

                _uiState.update {
                    it.copy(
                        displayModeInfo = DisplayModeInfo(
                            width = result.appliedMode.physicalWidth,
                            height = result.appliedMode.physicalHeight,
                            refreshRate = result.appliedMode.refreshRate
                        ),
                        showDisplayModeInfo = true
                    )
                }
            }
            return
        }

        val okHttpBudget = minOf(AFR_PREFLIGHT_OKHTTP_TIMEOUT_MS, remainingMs())
        val okHttpDetection = if (okHttpBudget >= AFR_PREFLIGHT_MIN_STAGE_MS) {
            withTimeoutOrNull(okHttpBudget) {
                withContext(Dispatchers.IO) {
                    // Blocking OkHttp calls ignore coroutine cancellation; hand the probe a
                    // signal tied to this job so timeout/cancel actually stops the downloads.
                    val probeJob = coroutineContext[Job]
                    FrameRateUtils.detectFrameRateWithOkHttpProbe(
                        context = context,
                        sourceUrl = url,
                        headers = streamHeaders,
                        mimeType = effectiveMimeType,
                        filename = filename,
                        isCancelled = { probeJob?.isActive != true || isStale() }
                    )
                }
            }
        } else {
            null
        }

        if (isStale()) return
        val detection = if (okHttpDetection != null) {
            Log.d(PlayerRuntimeController.TAG, "AFR preflight: OkHttp probe succeeded! FPS=${okHttpDetection.snapped}")
            okHttpDetection
        } else {
            val nextLibBudget = minOf(AFR_PREFLIGHT_NEXTLIB_TIMEOUT_MS, remainingMs())
            val nextLibDetection = if (nextLibBudget >= AFR_PREFLIGHT_MIN_STAGE_MS) {
                withTimeoutOrNull(nextLibBudget) {
                    withContext(Dispatchers.IO) {
                        FrameRateUtils.detectFrameRateFromNextLib(
                            context = context,
                            sourceUrl = url,
                            headers = streamHeaders,
                            mimeType = effectiveMimeType,
                            filename = filename
                        )
                    }
                }
            } else {
                null
            }
            if (nextLibDetection != null) {
                nextLibDetection
            } else if (isStale()) {
                return
            } else {
                val fallbackBudget = minOf(AFR_PREFLIGHT_FALLBACK_TIMEOUT_MS, remainingMs())
                if (fallbackBudget < AFR_PREFLIGHT_MIN_STAGE_MS) {
                    Log.w(
                        PlayerRuntimeController.TAG,
                        "AFR preflight: no time left for extractor fallback (remaining=${remainingMs()}ms)"
                    )
                    null
                } else {
                    Log.w(
                        PlayerRuntimeController.TAG,
                        "AFR preflight NextLib probe failed/timed out; trying extractor fallback (${fallbackBudget}ms)"
                    )
                    withTimeoutOrNull(fallbackBudget) {
                        withContext(Dispatchers.IO) {
                            FrameRateUtils.detectFrameRateFromExtractor(
                                context = context,
                                sourceUrl = url,
                                headers = probeHeaders
                            )
                        }
                    }
                }
            }
        }

        if (detection == null) {
            Log.w(
                PlayerRuntimeController.TAG,
                "AFR preflight probe timed out/failed (OkHttp + NextLib + extractor fallback)"
            )
            return
        }

        FrameRateUtils.cacheFrameRate(url, headers, detection, currentFilename)
        if (isStale()) return

        _uiState.update {
            it.copy(
                detectedFrameRateRaw = detection.raw,
                detectedFrameRate = detection.snapped,
                detectedFrameRateSource = FrameRateSource.PROBE
            )
        }

        val prefer23976ProbeBias = detection.raw in 23.95f..23.999f
        val targetFrameRate = FrameRateUtils.refineFrameRateForDisplay(
            activity = activity,
            detectedFps = detection.snapped,
            prefer23976Near24 = prefer23976ProbeBias
        )
        val initialDisplayModeId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            withContext(Dispatchers.Main) {
                activity.window?.decorView?.display?.mode?.modeId
            }
        } else {
            null
        }

        if (isStale()) return
        val result = FrameRateUtils.matchFrameRateAndWait(
            activity = activity,
            frameRate = targetFrameRate,
            videoWidth = detection.videoWidth,
            videoHeight = detection.videoHeight,
            resolutionMatchingEnabled = resolutionMatchingEnabled
        )
        if (isStale()) return

        if (result != null) {
            val switchedDisplayMode = initialDisplayModeId != null &&
                initialDisplayModeId != result.appliedMode.modeId
            mpvDelayStartAfterAfrSwitch = switchedDisplayMode

            _uiState.update {
                it.copy(
                    displayModeInfo = DisplayModeInfo(
                        width = result.appliedMode.physicalWidth,
                        height = result.appliedMode.physicalHeight,
                        refreshRate = result.appliedMode.refreshRate
                    ),
                    showDisplayModeInfo = true
                )
            }
        }
    } finally {
        // A switch or release already cleared the flag and a newer preflight may own it now.
        if (!isStale()) {
            withContext(NonCancellable) {
                _uiState.update { it.copy(afrProbeRunning = false) }
            }
        }
    }
}

@UnstableApi
internal fun PlayerRuntimeController.maybeShowExoPlayerHdrFormatOverlay(
    player: ExoPlayer,
    playerSettings: PlayerSettings
) {
    if (!hdrFormatOverlayEnabled || !playerSettings.hdrFormatOverlayEnabled) return
    if (hdrFormatOverlayShownForCurrentStream) return
    hdrFormatOverlayShownForCurrentStream = true

    val activity = currentHostActivity()
    val displayCaps = EffectiveHdrFormatResolver.readDisplayHdrCapabilities(context, activity)
    val videoFormat = player.videoFormat
    val mimeType = videoFormat?.sampleMimeType ?: currentVideoTrackMimeType
    val codecs = videoFormat?.codecs ?: currentVideoTrackCodecs
    val colorTransfer = videoFormat?.colorInfo?.colorTransfer
        ?.takeIf { it != Format.NO_VALUE }
        ?: currentVideoTrackColorTransfer
    val decoderName = currentVideoDecoderName
    val isSwDecoder = decoderName != null &&
        isSoftwareVideoDecoderName(decoderName, softwareOnlyDecoderNames)
    val decoderSupportsDv = EffectiveHdrFormatResolver.decoderSupportsDolbyVision(decoderName)
    val dvStrippedToBaseLayer = isMapDv7ToHevcActiveForCurrentPlayback ||
        currentEffectiveDv7Mode == Dv7HandlingMode.HDR10_BASE_LAYER ||
        currentEffectiveDv7Mode == Dv7HandlingMode.STRIP_DV
    val dvConversionOccurred = DoviBridge.getConversionSuccessCount() > 0L ||
        DolbyVisionConversionStats.getCodecStringRewriteCount() > 0L
    val dvSourceProfile = DolbyVisionConversionStats.getLastSourceProfile()
    val hdr10PlusDetected = Hdr10PlusDetectionStats.isDetected()

    val resolved = EffectiveHdrFormatResolver.resolveExoPlayer(
        ExoPlayerHdrInput(
            displayCaps = displayCaps,
            videoMimeType = mimeType,
            videoCodecs = codecs,
            colorTransfer = colorTransfer,
            isSoftwareDecoder = isSwDecoder,
            decoderSupportsDolbyVision = decoderSupportsDv,
            dvStrippedToBaseLayer = dvStrippedToBaseLayer,
            dvConversionOccurred = dvConversionOccurred,
            dvSourceProfile = dvSourceProfile,
            hdr10PlusBitstreamDetected = hdr10PlusDetected,
            stripHdr10PlusSei = currentStripHdr10PlusSei
        )
    )
    Log.i(
        PlayerRuntimeController.TAG,
        "HDR_OVERLAY: engine=EXO resolved=${resolved?.displayLabel ?: "none"} " +
            "display(known=${displayCaps.known},dv=${displayCaps.supportsDolbyVision}," +
            "hdr10+=${displayCaps.supportsHdr10Plus},hdr10=${displayCaps.supportsHdr10},hlg=${displayCaps.supportsHlg}) " +
            "mime=$mimeType codecs=$codecs transfer=$colorTransfer " +
            "decoder=$decoderName sw=$isSwDecoder dvDec=$decoderSupportsDv " +
            "dvStrip=$dvStrippedToBaseLayer dvConv=$dvConversionOccurred " +
            "hdr10+Bits=$hdr10PlusDetected stripHdr10+=$currentStripHdr10PlusSei"
    )
    if (resolved == null) return
    publishHdrFormatToDisplayModeOverlay(resolved.displayLabel, activity)
}

@UnstableApi
internal fun PlayerRuntimeController.maybeShowMpvHdrFormatOverlay(view: NuvioMpvSurfaceView) {
    if (!hdrFormatOverlayEnabled) return
    if (hdrFormatOverlayShownForCurrentStream) return
    hdrFormatOverlayShownForCurrentStream = true

    val activity = currentHostActivity()
    val displayCaps = EffectiveHdrFormatResolver.readDisplayHdrCapabilities(context, activity)
    val (targetColorspaceHint, videoOutGamma) = view.readMpvHdrOutputState()
    val resolved = EffectiveHdrFormatResolver.resolveMpv(
        MpvHdrInput(
            displayCaps = displayCaps,
            targetColorspaceHint = targetColorspaceHint,
            videoOutGamma = videoOutGamma
        )
    )
    Log.i(
        PlayerRuntimeController.TAG,
        "HDR_OVERLAY: engine=MPV resolved=${resolved?.displayLabel ?: "none"} " +
            "targetColorspaceHint=$targetColorspaceHint videoOutGamma=$videoOutGamma"
    )
    if (resolved == null) return
    publishHdrFormatToDisplayModeOverlay(resolved.displayLabel, activity)
}

private fun PlayerRuntimeController.publishHdrFormatToDisplayModeOverlay(
    hdrLabel: String,
    activity: Activity?
) {
    val activeMode = readCurrentDisplayMode(activity)
    _uiState.update { state ->
        val existing = state.displayModeInfo
        val updatedInfo = when {
            state.showDisplayModeInfo && existing != null -> {
                existing.copy(hdrFormat = hdrLabel)
            }
            activeMode != null -> {
                DisplayModeInfo(
                    width = activeMode.physicalWidth,
                    height = activeMode.physicalHeight,
                    refreshRate = activeMode.refreshRate,
                    hdrFormat = hdrLabel
                )
            }
            existing != null -> {
                existing.copy(statusMessage = null, hdrFormat = hdrLabel)
            }
            else -> return@update state
        }
        state.copy(
            displayModeInfo = updatedInfo,
            showDisplayModeInfo = true
        )
    }
}

private fun PlayerRuntimeController.readCurrentDisplayMode(activity: Activity?): Display.Mode? {
    return runCatching {
        val display = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity?.display
        } else {
            @Suppress("DEPRECATION")
            activity?.window?.decorView?.display
        }) ?: context.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY)
        display?.mode
    }.getOrNull()
}
