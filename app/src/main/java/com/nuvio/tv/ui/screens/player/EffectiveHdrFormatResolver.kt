package com.nuvio.tv.ui.screens.player

import android.app.Activity
import android.content.Context
import android.hardware.display.DisplayManager
import android.media.MediaCodecList
import android.os.Build
import android.view.Display
import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import java.util.Locale

internal enum class EffectiveHdrFormat(val displayLabel: String) {
    DOLBY_VISION("Dolby Vision"),
    HDR10_PLUS("HDR10+"),
    HDR("HDR"),
    HLG("HLG")
}

internal data class DisplayHdrCapabilities(
    val known: Boolean,
    val supportsDolbyVision: Boolean,
    val supportsHdr10Plus: Boolean,
    val supportsHdr10: Boolean,
    val supportsHlg: Boolean
) {
    val supportsAnyHdr: Boolean
        get() = supportsDolbyVision || supportsHdr10Plus || supportsHdr10 || supportsHlg

    val supportsHdr10Family: Boolean
        get() = supportsHdr10 || supportsHdr10Plus
}

internal data class ExoPlayerHdrInput(
    val displayCaps: DisplayHdrCapabilities,
    val videoMimeType: String?,
    val videoCodecs: String?,
    val colorTransfer: Int?,
    val isSoftwareDecoder: Boolean,
    val decoderSupportsDolbyVision: Boolean?,
    val dvStrippedToBaseLayer: Boolean,
    val dvConversionOccurred: Boolean,
    val dvSourceProfile: Int?,
    val dvBlSignalCompatibilityId: Int? = null,
    val hdr10PlusBitstreamDetected: Boolean,
    val stripHdr10PlusSei: Boolean
)

internal data class MpvHdrInput(
    val displayCaps: DisplayHdrCapabilities,
    val targetColorspaceHint: String?,
    val videoOutGamma: String?
)

@UnstableApi
internal object EffectiveHdrFormatResolver {

    private val decoderDolbyVisionSupportMap: Map<String, Boolean> by lazy {
        runCatching {
            val map = HashMap<String, Boolean>()
            for (info in MediaCodecList(MediaCodecList.ALL_CODECS).codecInfos) {
                if (info.isEncoder) continue
                val supportsDv = info.supportedTypes.any { type ->
                    type.equals(MimeTypes.VIDEO_DOLBY_VISION, ignoreCase = true)
                }
                val nameKey = info.name.lowercase(Locale.ROOT)
                map[nameKey] = (map[nameKey] == true) || supportsDv
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val canonicalKey = info.canonicalName.lowercase(Locale.ROOT)
                    map[canonicalKey] = (map[canonicalKey] == true) || supportsDv
                }
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun decoderSupportsDolbyVision(decoderName: String?): Boolean? {
        val normalized = decoderName?.trim()?.lowercase(Locale.ROOT)?.takeIf { it.isNotEmpty() }
            ?: return null
        decoderDolbyVisionSupportMap[normalized]?.let { return it }
        return inferDecoderDolbyVisionSupportFromName(normalized)
    }

    internal fun inferDecoderDolbyVisionSupportFromName(normalizedName: String): Boolean? {
        if (normalizedName.contains("dolby") ||
            normalizedName.contains("dovi") ||
            normalizedName.contains("dvhe") ||
            normalizedName.contains("dvh1") ||
            normalizedName.contains(".dv.") ||
            normalizedName.endsWith(".dv")
        ) {
            return true
        }
        if (normalizedName.contains("hevc") ||
            normalizedName.contains("h265") ||
            normalizedName.contains("h.265") ||
            normalizedName.contains("av1") ||
            normalizedName.contains("av01") ||
            normalizedName.contains("avc") ||
            normalizedName.contains("h264") ||
            normalizedName.contains("vp9")
        ) {
            return false
        }
        return null
    }

    fun readDisplayHdrCapabilities(
        context: Context,
        activity: Activity?
    ): DisplayHdrCapabilities {
        val dm = runCatching { context.getSystemService(DisplayManager::class.java) }.getOrNull()
        val display = runCatching {
            val activityDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity?.display
            } else {
                @Suppress("DEPRECATION")
                activity?.window?.decorView?.display
            }
            activityDisplay ?: dm?.getDisplay(Display.DEFAULT_DISPLAY)
        }.getOrNull()

        val supportedTypes: Set<Int>? = runCatching {
            val rawTypes: IntArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                display?.mode?.supportedHdrTypes?.takeIf { it.isNotEmpty() }
                    ?: @Suppress("DEPRECATION") display?.hdrCapabilities?.supportedHdrTypes
            } else {
                @Suppress("DEPRECATION")
                display?.hdrCapabilities?.supportedHdrTypes
            }
            val mutable = rawTypes?.toMutableSet() ?: return@runCatching null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dm != null) {
                removeUserDisabledHdrTypesIfPresent(dm, mutable)
            }
            mutable.toSet()
        }.getOrNull()

        if (supportedTypes == null) {
            return DisplayHdrCapabilities(
                known = false,
                supportsDolbyVision = false,
                supportsHdr10Plus = false,
                supportsHdr10 = false,
                supportsHlg = false
            )
        }

        val supportsHdr10Plus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            supportedTypes.contains(Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS)
        } else {
            false
        }

        return DisplayHdrCapabilities(
            known = true,
            supportsDolbyVision = supportedTypes.contains(Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION),
            supportsHdr10Plus = supportsHdr10Plus,
            supportsHdr10 = supportedTypes.contains(Display.HdrCapabilities.HDR_TYPE_HDR10),
            supportsHlg = supportedTypes.contains(Display.HdrCapabilities.HDR_TYPE_HLG)
        )
    }

    private fun removeUserDisabledHdrTypesIfPresent(
        dm: DisplayManager,
        supported: MutableSet<Int>
    ) {
        runCatching {
            val allowedMethod = dm.javaClass.getMethod("areUserDisabledHdrTypesAllowed")
            val allowed = allowedMethod.invoke(dm) as? Boolean ?: return
            if (!allowed) {
                val disabledMethod = dm.javaClass.getMethod("getUserDisabledHdrTypes")
                val disabled = disabledMethod.invoke(dm) as? IntArray ?: return
                disabled.forEach { supported.remove(it) }
            }
        }
    }

    /**
     * Resolves the HDR format actually being output to the display during ExoPlayer playback.
     * Returns null for SDR, software-decoded fallback, unsupported display, or uncertain cases.
     */
    fun resolveExoPlayer(input: ExoPlayerHdrInput): EffectiveHdrFormat? {
        val caps = input.displayCaps
        if (!caps.known || !caps.supportsAnyHdr) return null
        if (input.isSoftwareDecoder) return null

        val isPlayingHevcMime =
            input.videoMimeType.equals(MimeTypes.VIDEO_H265, ignoreCase = true) &&
                !isDolbyVisionCodecString(input.videoCodecs)
        val isDolbyVisionTrack =
            input.videoMimeType.equals(MimeTypes.VIDEO_DOLBY_VISION, ignoreCase = true) ||
                (!isPlayingHevcMime && isDolbyVisionCodecString(input.videoCodecs))
        val dvProfile = input.dvSourceProfile ?: parseDvProfile(input.videoCodecs)

        val streamCarriesDv = !isPlayingHevcMime && (isDolbyVisionTrack || input.dvConversionOccurred)
        val dvDecoderActive = !input.dvStrippedToBaseLayer &&
            streamCarriesDv &&
            input.decoderSupportsDolbyVision == true

        // 1. Dolby Vision: requires a DV-capable display, DV not stripped, DV stream/conversion,
        //    and a non-fallback DV hardware decoder.
        if (caps.supportsDolbyVision &&
            !input.dvStrippedToBaseLayer &&
            streamCarriesDv &&
            input.decoderSupportsDolbyVision != false
        ) {
            return EffectiveHdrFormat.DOLBY_VISION
        }

        val hasExplicitPq = input.colorTransfer == C.COLOR_TRANSFER_ST2084
        val hasExplicitHlg = input.colorTransfer == C.COLOR_TRANSFER_HLG
        val hasExplicitSdr = input.colorTransfer == C.COLOR_TRANSFER_SDR
        val blCompatId = input.dvBlSignalCompatibilityId
        val hasBlPq = blCompatId == 1 || blCompatId == 6
        val hasBlHlg = blCompatId == 4
        val hasBlSdr = blCompatId == 2

        if (hasExplicitSdr || (!hasExplicitPq && !hasExplicitHlg && hasBlSdr)) return null

        // DV Profile 5 has no HDR10 base layer unless converted to DV8.1.
        val isUnconvertedDv5 = dvProfile == 5 &&
            !input.dvConversionOccurred &&
            !hasExplicitPq &&
            !hasExplicitHlg &&
            !hasBlPq &&
            !hasBlHlg
        if (isUnconvertedDv5) return null

        val hasHlgBaseLayer = hasExplicitHlg || (!hasExplicitPq && hasBlHlg)
        val hasPqBaseLayer = !hasHlgBaseLayer && (
            hasExplicitPq ||
                hasBlPq ||
                input.hdr10PlusBitstreamDetected ||
                input.dvConversionOccurred ||
                ((isDolbyVisionTrack || input.dvStrippedToBaseLayer) &&
                    (dvProfile == 7 || dvProfile == 8 || dvProfile == 10))
            )

        // 2. HDR10+: requires PQ base layer, bitstream HDR10+ metadata confirmed, not stripped,
        //    HDR10+ display support, and NOT routed through a DV decoder (which commonly discards
        //    or overrides HDR10+ SEI when outputting HDR10 on non-DV TVs).
        if (hasPqBaseLayer &&
            !dvDecoderActive &&
            !input.stripHdr10PlusSei &&
            input.hdr10PlusBitstreamDetected &&
            caps.supportsHdr10Plus
        ) {
            return EffectiveHdrFormat.HDR10_PLUS
        }

        // 3. Standard HDR (HDR10 / PQ).
        if (hasPqBaseLayer && caps.supportsHdr10Family) {
            return EffectiveHdrFormat.HDR
        }

        // 4. HLG.
        if (hasHlgBaseLayer && caps.supportsHlg) {
            return EffectiveHdrFormat.HLG
        }

        return null
    }

    /**
     * Resolves the HDR format actually being output by MPV.
     * MPV on Android with vo=gpu / opengl-es tone-maps HDR to SDR unless target-colorspace-hint=yes
     * is active and video-target-params/gamma outputs PQ or HLG.
     */
    fun resolveMpv(input: MpvHdrInput): EffectiveHdrFormat? {
        val caps = input.displayCaps
        if (!caps.known || !caps.supportsAnyHdr) return null
        if (!input.targetColorspaceHint.equals("yes", ignoreCase = true)) return null

        return when (input.videoOutGamma?.trim()?.lowercase(Locale.ROOT)) {
            "pq" -> if (caps.supportsHdr10Family) EffectiveHdrFormat.HDR else null
            "hlg" -> if (caps.supportsHlg) EffectiveHdrFormat.HLG else null
            else -> null
        }
    }

    internal fun isDolbyVisionCodecString(codecs: String?): Boolean {
        val lower = codecs?.trim()?.lowercase(Locale.ROOT) ?: return false
        return lower.startsWith("dvhe.") ||
            lower.startsWith("dvh1.") ||
            lower.startsWith("dvav.") ||
            lower.startsWith("dva1.") ||
            lower.startsWith("dav1.")
    }

    internal fun parseDvProfile(codecs: String?): Int? {
        val lower = codecs?.trim()?.lowercase(Locale.ROOT) ?: return null
        val parts = lower.split('.')
        if (parts.size < 2) return null
        val prefix = parts[0]
        if (prefix != "dvhe" && prefix != "dvh1" && prefix != "dvav" && prefix != "dva1" && prefix != "dav1") {
            return null
        }
        return parts[1].toIntOrNull()
    }
}
