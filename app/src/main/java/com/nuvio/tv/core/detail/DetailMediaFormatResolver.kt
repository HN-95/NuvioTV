package com.nuvio.tv.core.detail

import android.app.Activity
import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.AudioCapabilities
import com.nuvio.tv.core.debrid.DirectDebridStreamFilter
import com.nuvio.tv.domain.model.AddonStreams
import com.nuvio.tv.domain.model.DebridSettings
import com.nuvio.tv.domain.model.DebridStreamQuality
import com.nuvio.tv.domain.model.DebridStreamResolution
import com.nuvio.tv.domain.model.DetailAudioCapabilityMode
import com.nuvio.tv.domain.model.DetailAudioCodecBadge
import com.nuvio.tv.domain.model.DetailAudioFormatBadge
import com.nuvio.tv.domain.model.DetailDynamicRangeBadge
import com.nuvio.tv.domain.model.DetailMediaFormatBadges
import com.nuvio.tv.domain.model.DetailResolutionBadge
import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.domain.model.StreamDebridCacheState
import com.nuvio.tv.ui.screens.player.AudioOutputRouteDetector
import com.nuvio.tv.ui.screens.player.EffectiveHdrFormatResolver
import java.util.Locale

data class DeviceMediaCapabilities(
    val videoKnown: Boolean = false,
    val supportsDolbyVision: Boolean = false,
    val supportsHdr10Plus: Boolean = false,
    val supportsHdr10: Boolean = false,
    val supportsHlg: Boolean = false,
    val audioKnown: Boolean = false,
    val isBluetoothAudio: Boolean = false,
    val maxAudioChannels: Int = 2,
    val supportsAtmosEac3: Boolean = false,
    val supportsTrueHd: Boolean = false,
    val supportsDtsX: Boolean = false,
    val supportsDtsHd: Boolean = false,
    val supportsDts: Boolean = false,
    val supportsEac3: Boolean = false,
    val supportsAc3: Boolean = false
)

object DeviceMediaCapabilitiesReader {
    @OptIn(UnstableApi::class)
    fun read(context: Context, activity: Activity? = null): DeviceMediaCapabilities {
        val hdrCaps = runCatching {
            EffectiveHdrFormatResolver.readDisplayHdrCapabilities(context, activity)
        }.getOrNull()

        val isBluetooth = runCatching {
            AudioOutputRouteDetector.isBluetoothMediaOutput(context)
        }.getOrDefault(false)

        val audioCaps = runCatching {
            if (isBluetooth) {
                AudioOutputRouteDetector.bluetoothPcmOnlyCapabilities()
            } else {
                AudioCapabilities.getCapabilities(context, AudioAttributes.DEFAULT, null)
            }
        }.getOrNull()

        val supportsTrueHd = audioCaps?.supportsEncoding(C.ENCODING_DOLBY_TRUEHD) == true
        val supportsAtmosEac3 = audioCaps?.supportsEncoding(C.ENCODING_E_AC3_JOC) == true
        val supportsDtsX = audioCaps?.supportsEncoding(C.ENCODING_DTS_UHD_P2) == true
        val supportsDtsHd = audioCaps?.supportsEncoding(C.ENCODING_DTS_HD) == true
        val supportsDts = audioCaps?.supportsEncoding(C.ENCODING_DTS) == true || supportsDtsHd || supportsDtsX
        val supportsEac3 = audioCaps?.supportsEncoding(C.ENCODING_E_AC3) == true || supportsAtmosEac3
        val supportsAc3 = audioCaps?.supportsEncoding(C.ENCODING_AC3) == true

        return DeviceMediaCapabilities(
            videoKnown = hdrCaps?.known == true,
            supportsDolbyVision = hdrCaps?.supportsDolbyVision == true,
            supportsHdr10Plus = hdrCaps?.supportsHdr10Plus == true,
            supportsHdr10 = hdrCaps?.supportsHdr10 == true,
            supportsHlg = hdrCaps?.supportsHlg == true,
            audioKnown = audioCaps != null,
            isBluetoothAudio = isBluetooth,
            maxAudioChannels = audioCaps?.maxChannelCount?.coerceAtLeast(2) ?: 2,
            supportsAtmosEac3 = supportsAtmosEac3,
            supportsTrueHd = supportsTrueHd,
            supportsDtsX = supportsDtsX,
            supportsDtsHd = supportsDtsHd,
            supportsDts = supportsDts,
            supportsEac3 = supportsEac3,
            supportsAc3 = supportsAc3
        )
    }
}

object DetailMediaFormatResolver {

    private val defaultDebridSettings = DebridSettings()

    private val dolbyVisionRegex = Regex("(^|[^a-z0-9])(dv|dovi|dolby[ ._-]?vision)([^a-z0-9]|$)")
    private val hdr10PlusRegex = Regex("(^|[^a-z0-9])(hdr10\\+|hdr10plus|hdr10[ ._-]?plus)([^a-z0-9]|$)")
    private val hdr10Regex = Regex("(^|[^a-z0-9])(hdr10|hdr)([^a-z0-9+]|$)")
    private val hlgRegex = Regex("(^|[^a-z0-9])hlg([^a-z0-9]|$)")
    private val sdrRegex = Regex("(^|[^a-z0-9])sdr([^a-z0-9]|$)")

    private val atmosRegex = Regex("(^|[^a-z0-9])atmos([^a-z0-9]|$)")
    private val dtsXRegex = Regex("(^|[^a-z0-9])(dts[:._ -]?x|dtsx)([^a-z0-9]|$)")
    private val trueHdRegex = Regex("(^|[^a-z0-9])(true[ ._-]?hd|mlp)([^a-z0-9]|$)")
    private val dtsHdMaRegex = Regex("(^|[^a-z0-9])(dts[ ._-]?hd[ ._-]?ma|dtshd[ ._-]?ma|dts[ ._-]?hdma)([^a-z0-9]|$)")
    private val dtsHdRegex = Regex("(^|[^a-z0-9])(dts[ ._-]?hd|dtshd)([^a-z0-9]|$)")
    private val eac3Regex = Regex("(^|[^a-z0-9])(e[ ._-]?ac[ ._-]?3|ec[ ._-]?3|dd\\+|ddp|dolby[ ._-]?digital[ ._-]?plus)(?=[ ._-]?[0-9]|[^a-z0-9]|$)")
    private val dtsRegex = Regex("(^|[^a-z0-9])(dts[ ._-]?es|dtses|dts)(?=[ ._-]?[0-9]|[^a-z0-9]|$)")
    private val ac3Regex = Regex("(^|[^a-z0-9])(ac[ ._-]?3|dolby[ ._-]?digital|dd(?=[ ._-]?(?:5\\.1|2\\.0|5|2)|[^a-z0-9+]|$))")
    private val flacRegex = Regex("(^|[^a-z0-9])flac([^a-z0-9]|$)")
    private val pcmRegex = Regex("(^|[^a-z0-9])(lpcm|pcm)([^a-z0-9]|$)")
    private val opusRegex = Regex("(^|[^a-z0-9])opus([^a-z0-9]|$)")
    private val aacRegex = Regex("(^|[^a-z0-9])aac(?=[ ._-]?[0-9]|[^a-z0-9]|$)")

    private val ch71Regex = Regex("(?<![0-9])(7\\.1|8ch)(?![0-9])")
    private val ch61Regex = Regex("(?<![0-9])(6\\.1|7ch)(?![0-9])")
    private val ch51Regex = Regex("(?<![0-9])(5\\.1|6ch)(?![0-9])")
    private val ch20Regex = Regex("(?<![0-9])(2\\.0|2ch|stereo)(?![0-9a-z])")

    private val lowQualityRipTypes = setOf(
        DebridStreamQuality.CAM,
        DebridStreamQuality.TS,
        DebridStreamQuality.TC,
        DebridStreamQuality.SCR
    )

    private data class ParsedDynamicRange(
        val hasDv: Boolean,
        val hasHdr10Plus: Boolean,
        val hasHdr10: Boolean,
        val hasHlg: Boolean,
        val hasExplicitSdr: Boolean = false
    ) {
        val isSdrOnly: Boolean
            get() = !hasDv && !hasHdr10Plus && !hasHdr10 && !hasHlg
    }

    private data class ParsedAudioStream(
        val codecs: Set<DetailAudioCodecBadge>,
        val channelCount: Int?
    )

    fun resolve(
        addonStreams: List<AddonStreams>,
        capabilities: DeviceMediaCapabilities,
        matchTvVideoCapabilities: Boolean,
        matchDeviceAudioCapabilities: Boolean,
        audioCapabilityMode: DetailAudioCapabilityMode
    ): DetailMediaFormatBadges {
        val playable = addonStreams
            .asSequence()
            .flatMap { it.streams.asSequence() }
            .filter(::isPlayableStream)
            .toList()

        if (playable.isEmpty()) return DetailMediaFormatBadges()

        // Filter out CAM / TS / TC / SCR when real digital or disc releases exist.
        val withFacts = playable.map { stream ->
            stream to DirectDebridStreamFilter.facts(stream, defaultDebridSettings)
        }
        val cleanReleases = withFacts.filter { (_, facts) -> facts.quality !in lowQualityRipTypes }
        val qualityFiltered = cleanReleases.ifEmpty { withFacts }

        // Prefer instant/cached or direct playable streams over uncached torrents when available.
        val instantOrDirect = qualityFiltered.filter { (stream, _) -> isInstantOrDirect(stream) }
        val candidates = instantOrDirect.ifEmpty { qualityFiltered }

        val peakResolution = resolvePeakResolution(candidates)
        val peakDynamicRange = resolvePeakDynamicRange(
            candidates = candidates,
            peakResolution = peakResolution,
            capabilities = capabilities,
            matchTvVideoCapabilities = matchTvVideoCapabilities
        )
        val peakAudio = resolvePeakAudio(
            candidates = candidates,
            capabilities = capabilities,
            matchDeviceAudioCapabilities = matchDeviceAudioCapabilities,
            audioCapabilityMode = audioCapabilityMode
        )

        return DetailMediaFormatBadges(
            resolution = peakResolution,
            dynamicRange = peakDynamicRange,
            audio = peakAudio
        )
    }

    private fun isPlayableStream(stream: Stream): Boolean {
        return !stream.url.isNullOrBlank() ||
            !stream.infoHash.isNullOrBlank() ||
            stream.clientResolve != null
    }

    private fun isInstantOrDirect(stream: Stream): Boolean {
        if (DirectDebridStreamFilter.isInstantCandidate(stream)) return true
        if (stream.debridCacheStatus?.state == StreamDebridCacheState.CACHED) return true
        if (!stream.url.isNullOrBlank() && stream.infoHash.isNullOrBlank()) return true
        return false
    }

    private fun resolvePeakResolution(
        candidates: List<Pair<Stream, DirectDebridStreamFilter.StreamFacts>>
    ): DetailResolutionBadge? {
        return candidates
            .mapNotNull { (_, facts) -> mapResolution(facts.resolution) }
            .maxByOrNull { resolutionRank(it) }
    }

    private fun mapResolution(resolution: DebridStreamResolution): DetailResolutionBadge? =
        when (resolution) {
            DebridStreamResolution.P2160 -> DetailResolutionBadge.UHD_4K
            DebridStreamResolution.P1440 -> DetailResolutionBadge.QHD_1440P
            DebridStreamResolution.P1080 -> DetailResolutionBadge.FHD_1080P
            DebridStreamResolution.P720 -> DetailResolutionBadge.HD_720P
            DebridStreamResolution.P576,
            DebridStreamResolution.P480,
            DebridStreamResolution.P360 -> DetailResolutionBadge.SD
            DebridStreamResolution.UNKNOWN -> null
        }

    private fun resolutionRank(badge: DetailResolutionBadge): Int = when (badge) {
        DetailResolutionBadge.UHD_4K -> 5
        DetailResolutionBadge.QHD_1440P -> 4
        DetailResolutionBadge.FHD_1080P -> 3
        DetailResolutionBadge.HD_720P -> 2
        DetailResolutionBadge.SD -> 1
    }

    private fun resolvePeakDynamicRange(
        candidates: List<Pair<Stream, DirectDebridStreamFilter.StreamFacts>>,
        peakResolution: DetailResolutionBadge?,
        capabilities: DeviceMediaCapabilities,
        matchTvVideoCapabilities: Boolean
    ): DetailDynamicRangeBadge? {
        val parsedList = candidates.map { (stream, _) -> parseDynamicRange(stream) }
        val hasExplicitDynamicRange = parsedList.any { !it.isSdrOnly || it.hasExplicitSdr }
        if (!hasExplicitDynamicRange && peakResolution == null) {
            return null
        }

        val enforceTvCaps = matchTvVideoCapabilities && capabilities.videoKnown
        val resolved = parsedList.map { parsed ->
            if (enforceTvCaps) {
                resolveDynamicRangeForDisplay(parsed, capabilities)
            } else {
                resolveRawDynamicRange(parsed)
            }
        }
        return resolved.maxByOrNull { dynamicRangeRank(it) } ?: DetailDynamicRangeBadge.SDR
    }

    private fun parseDynamicRange(stream: Stream): ParsedDynamicRange {
        val parsedHdr = stream.clientResolve?.stream?.raw?.parsed?.hdr.orEmpty()
        val text = (parsedHdr + streamSearchText(stream)).joinToString(" ").lowercase(Locale.ROOT)
        val hasDv = dolbyVisionRegex.containsMatchIn(text)
        val hasHdr10Plus = hdr10PlusRegex.containsMatchIn(text)
        val hasHlg = hlgRegex.containsMatchIn(text)
        val hasHdr10 = hdr10Regex.containsMatchIn(text)
        val hasExplicitSdr = sdrRegex.containsMatchIn(text)
        return ParsedDynamicRange(
            hasDv = hasDv,
            hasHdr10Plus = hasHdr10Plus,
            hasHdr10 = hasHdr10,
            hasHlg = hasHlg,
            hasExplicitSdr = hasExplicitSdr
        )
    }

    private fun resolveRawDynamicRange(parsed: ParsedDynamicRange): DetailDynamicRangeBadge = when {
        parsed.hasDv -> DetailDynamicRangeBadge.DOLBY_VISION
        parsed.hasHdr10Plus -> DetailDynamicRangeBadge.HDR10_PLUS
        parsed.hasHdr10 -> DetailDynamicRangeBadge.HDR10
        parsed.hasHlg -> DetailDynamicRangeBadge.HLG
        else -> DetailDynamicRangeBadge.SDR
    }

    private fun resolveDynamicRangeForDisplay(
        parsed: ParsedDynamicRange,
        caps: DeviceMediaCapabilities
    ): DetailDynamicRangeBadge {
        if (parsed.isSdrOnly) return DetailDynamicRangeBadge.SDR

        if (parsed.hasDv && caps.supportsDolbyVision) {
            return DetailDynamicRangeBadge.DOLBY_VISION
        }
        if (parsed.hasHdr10Plus && caps.supportsHdr10Plus) {
            return DetailDynamicRangeBadge.HDR10_PLUS
        }
        // HDR10+ carries a backwards-compatible HDR10 base layer; DV hybrids also carry HDR10.
        if ((parsed.hasHdr10Plus || parsed.hasHdr10) && (caps.supportsHdr10 || caps.supportsHdr10Plus)) {
            return DetailDynamicRangeBadge.HDR10
        }
        if (parsed.hasHlg && caps.supportsHlg) {
            return DetailDynamicRangeBadge.HLG
        }
        return DetailDynamicRangeBadge.SDR
    }

    private fun dynamicRangeRank(badge: DetailDynamicRangeBadge): Int = when (badge) {
        DetailDynamicRangeBadge.DOLBY_VISION -> 5
        DetailDynamicRangeBadge.HDR10_PLUS -> 4
        DetailDynamicRangeBadge.HDR10 -> 3
        DetailDynamicRangeBadge.HLG -> 2
        DetailDynamicRangeBadge.SDR -> 1
    }

    private fun resolvePeakAudio(
        candidates: List<Pair<Stream, DirectDebridStreamFilter.StreamFacts>>,
        capabilities: DeviceMediaCapabilities,
        matchDeviceAudioCapabilities: Boolean,
        audioCapabilityMode: DetailAudioCapabilityMode
    ): DetailAudioFormatBadge? {
        val enforceAudioCaps = matchDeviceAudioCapabilities && capabilities.audioKnown
        val resolvedBadges = candidates.mapNotNull { (stream, _) ->
            val parsed = parseAudio(stream)
            if (parsed.codecs.isEmpty() && parsed.channelCount == null) return@mapNotNull null

            val effectiveCodec = if (enforceAudioCaps) {
                resolveAudioCodecForDevice(parsed.codecs, capabilities, audioCapabilityMode)
            } else {
                parsed.codecs.maxByOrNull { audioCodecRank(it) }
            }

            val effectiveChannels = when {
                parsed.channelCount == null -> null
                enforceAudioCaps -> minOf(parsed.channelCount, capabilities.maxAudioChannels.coerceAtLeast(2))
                else -> parsed.channelCount
            }

            if (effectiveCodec == null && effectiveChannels == null) {
                null
            } else {
                DetailAudioFormatBadge(
                    codec = effectiveCodec,
                    channels = effectiveChannels?.let(::formatChannelCount)
                )
            }
        }

        return resolvedBadges.maxWithOrNull(
            compareBy<DetailAudioFormatBadge>(
                { it.codec?.let(::audioCodecRank) ?: 0 },
                { channelRank(it.channels) }
            )
        )
    }

    private fun parseAudio(stream: Stream): ParsedAudioStream {
        val parsed = stream.clientResolve?.stream?.raw?.parsed
        val text = (parsed?.audio.orEmpty() + parsed?.channels.orEmpty() + streamSearchText(stream))
            .joinToString(" ")
            .lowercase(Locale.ROOT)

        val codecs = linkedSetOf<DetailAudioCodecBadge>()
        if (atmosRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.ATMOS
        if (dtsXRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.DTS_X
        if (trueHdRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.TRUEHD
        if (dtsHdMaRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.DTS_HD_MA
        if (dtsHdRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.DTS_HD
        if (eac3Regex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.EAC3
        if (dtsRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.DTS
        if (ac3Regex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.AC3
        if (flacRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.FLAC
        if (pcmRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.PCM
        if (opusRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.OPUS
        if (aacRegex.containsMatchIn(text)) codecs += DetailAudioCodecBadge.AAC

        val channelCount = when {
            ch71Regex.containsMatchIn(text) -> 8
            ch61Regex.containsMatchIn(text) -> 7
            ch51Regex.containsMatchIn(text) -> 6
            ch20Regex.containsMatchIn(text) -> 2
            else -> null
        }

        return ParsedAudioStream(codecs = codecs, channelCount = channelCount)
    }

    private fun resolveAudioCodecForDevice(
        streamCodecs: Set<DetailAudioCodecBadge>,
        caps: DeviceMediaCapabilities,
        mode: DetailAudioCapabilityMode
    ): DetailAudioCodecBadge? {
        if (streamCodecs.isEmpty()) return null

        val ordered = streamCodecs.sortedByDescending { audioCodecRank(it) }
        val hasTrueHd = DetailAudioCodecBadge.TRUEHD in streamCodecs
        val hasEac3 = DetailAudioCodecBadge.EAC3 in streamCodecs

        for (codec in ordered) {
            val supported = isCodecSupported(
                codec = codec,
                hasTrueHdBed = hasTrueHd,
                hasEac3Bed = hasEac3,
                caps = caps,
                mode = mode
            )
            if (supported) return codec

            // Realistic codec core/bed fallbacks when object or lossless extension isn't supported.
            val fallback = fallbackCodecFor(
                codec = codec,
                hasTrueHdBed = hasTrueHd,
                hasEac3Bed = hasEac3,
                caps = caps,
                mode = mode
            )
            if (fallback != null) return fallback
        }

        // Software decode to PCM is always playable on Android TV when passthrough isn't supported.
        return if (caps.isBluetoothAudio || mode == DetailAudioCapabilityMode.HARDWARE_OUTPUT) {
            DetailAudioCodecBadge.PCM
        } else {
            ordered.firstOrNull()
        }
    }

    private fun isCodecSupported(
        codec: DetailAudioCodecBadge,
        hasTrueHdBed: Boolean,
        hasEac3Bed: Boolean,
        caps: DeviceMediaCapabilities,
        mode: DetailAudioCapabilityMode
    ): Boolean {
        val allowSoftwareSurround = mode == DetailAudioCapabilityMode.HARDWARE_AND_SOFTWARE
        return when (codec) {
            DetailAudioCodecBadge.ATMOS -> {
                if (caps.isBluetoothAudio) return false
                when {
                    hasTrueHdBed && !hasEac3Bed -> caps.supportsTrueHd
                    hasEac3Bed && !hasTrueHdBed -> caps.supportsAtmosEac3
                    else -> caps.supportsAtmosEac3 || caps.supportsTrueHd
                }
            }
            DetailAudioCodecBadge.DTS_X -> !caps.isBluetoothAudio && caps.supportsDtsX
            DetailAudioCodecBadge.TRUEHD -> allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsTrueHd)
            DetailAudioCodecBadge.DTS_HD_MA,
            DetailAudioCodecBadge.DTS_HD -> allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsDtsHd)
            DetailAudioCodecBadge.EAC3 -> allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsEac3)
            DetailAudioCodecBadge.DTS -> allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsDts)
            DetailAudioCodecBadge.AC3 -> allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsAc3)
            DetailAudioCodecBadge.FLAC,
            DetailAudioCodecBadge.PCM,
            DetailAudioCodecBadge.OPUS,
            DetailAudioCodecBadge.AAC -> true
        }
    }

    private fun fallbackCodecFor(
        codec: DetailAudioCodecBadge,
        hasTrueHdBed: Boolean,
        hasEac3Bed: Boolean,
        caps: DeviceMediaCapabilities,
        mode: DetailAudioCapabilityMode
    ): DetailAudioCodecBadge? {
        val allowSoftwareSurround = mode == DetailAudioCapabilityMode.HARDWARE_AND_SOFTWARE
        return when (codec) {
            DetailAudioCodecBadge.ATMOS -> when {
                hasTrueHdBed && (allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsTrueHd)) ->
                    DetailAudioCodecBadge.TRUEHD
                hasEac3Bed && (allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsEac3)) ->
                    DetailAudioCodecBadge.EAC3
                !hasTrueHdBed && !hasEac3Bed && (allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsEac3)) ->
                    DetailAudioCodecBadge.EAC3
                else -> null
            }
            DetailAudioCodecBadge.DTS_X -> when {
                allowSoftwareSurround || (!caps.isBluetoothAudio && caps.supportsDtsHd) -> DetailAudioCodecBadge.DTS_HD_MA
                !caps.isBluetoothAudio && caps.supportsDts -> DetailAudioCodecBadge.DTS
                else -> null
            }
            DetailAudioCodecBadge.DTS_HD_MA,
            DetailAudioCodecBadge.DTS_HD -> when {
                !caps.isBluetoothAudio && caps.supportsDts -> DetailAudioCodecBadge.DTS
                else -> null
            }
            else -> null
        }
    }

    private fun audioCodecRank(codec: DetailAudioCodecBadge): Int = when (codec) {
        DetailAudioCodecBadge.ATMOS -> 12
        DetailAudioCodecBadge.DTS_X -> 11
        DetailAudioCodecBadge.TRUEHD -> 10
        DetailAudioCodecBadge.DTS_HD_MA -> 9
        DetailAudioCodecBadge.DTS_HD -> 8
        DetailAudioCodecBadge.EAC3 -> 7
        DetailAudioCodecBadge.DTS -> 6
        DetailAudioCodecBadge.AC3 -> 5
        DetailAudioCodecBadge.FLAC -> 4
        DetailAudioCodecBadge.PCM -> 3
        DetailAudioCodecBadge.OPUS -> 2
        DetailAudioCodecBadge.AAC -> 1
    }

    private fun formatChannelCount(count: Int): String = when {
        count >= 8 -> "7.1"
        count == 7 -> "6.1"
        count >= 6 -> "5.1"
        else -> "2.0"
    }

    private fun channelRank(channels: String?): Int = when (channels) {
        "7.1" -> 4
        "6.1" -> 3
        "5.1" -> 2
        "2.0" -> 1
        else -> 0
    }

    private fun streamSearchText(stream: Stream): List<String> {
        val resolve = stream.clientResolve
        val raw = resolve?.stream?.raw
        return listOfNotNull(
            stream.name,
            stream.title,
            stream.description,
            stream.quality,
            resolve?.torrentName,
            resolve?.filename,
            raw?.torrentName,
            raw?.filename,
            stream.debridCacheStatus?.cachedName
        )
    }
}
