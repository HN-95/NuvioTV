package com.nuvio.tv.core.detail

import com.nuvio.tv.domain.model.AddonStreams
import com.nuvio.tv.domain.model.DetailAudioCapabilityMode
import com.nuvio.tv.domain.model.DetailAudioCodecBadge
import com.nuvio.tv.domain.model.DetailDynamicRangeBadge
import com.nuvio.tv.domain.model.DetailResolutionBadge
import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.domain.model.StreamDebridCacheState
import com.nuvio.tv.domain.model.StreamDebridCacheStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class DetailMediaFormatResolverTest {

    private val fullTvAndAvrCaps = DeviceMediaCapabilities(
        videoKnown = true,
        supportsDolbyVision = true,
        supportsHdr10Plus = true,
        supportsHdr10 = true,
        supportsHlg = true,
        audioKnown = true,
        isBluetoothAudio = false,
        maxAudioChannels = 8,
        supportsAtmosEac3 = true,
        supportsTrueHd = true,
        supportsDtsX = true,
        supportsDtsHd = true,
        supportsDts = true,
        supportsEac3 = true,
        supportsAc3 = true
    )

    private val samsungHdr10PlusAndSoundbarCaps = DeviceMediaCapabilities(
        videoKnown = true,
        supportsDolbyVision = false,
        supportsHdr10Plus = true,
        supportsHdr10 = true,
        supportsHlg = true,
        audioKnown = true,
        isBluetoothAudio = false,
        maxAudioChannels = 6,
        supportsAtmosEac3 = false,
        supportsTrueHd = false,
        supportsDtsX = false,
        supportsDtsHd = false,
        supportsDts = true,
        supportsEac3 = true,
        supportsAc3 = true
    )

    private val sdrTvAndBluetoothCaps = DeviceMediaCapabilities(
        videoKnown = true,
        supportsDolbyVision = false,
        supportsHdr10Plus = false,
        supportsHdr10 = false,
        supportsHlg = false,
        audioKnown = true,
        isBluetoothAudio = true,
        maxAudioChannels = 2
    )

    @Test
    fun `returns empty badges when no playable streams exist`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "Torrentio",
                addonLogo = null,
                streams = listOf(
                    stream(name = "4K DV Atmos", url = null, infoHash = null)
                )
            )
        )

        val result = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = fullTvAndAvrCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertFalse(result.isNotEmpty)
    }

    @Test
    fun `formats EAC3 5_1 without plus sign and picks peak 4K DV on capable TV`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "Torrentio",
                addonLogo = null,
                streams = listOf(
                    stream(name = "2160p WEB-DL DV DD+ 5.1", url = "https://cdn.example/1.mkv"),
                    stream(name = "1080p WEB-DL AAC 2.0", url = "https://cdn.example/2.mkv")
                )
            )
        )

        val result = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = fullTvAndAvrCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertEquals(DetailResolutionBadge.UHD_4K, result.resolution)
        assertEquals(DetailDynamicRangeBadge.DOLBY_VISION, result.dynamicRange)
        assertEquals(DetailAudioCodecBadge.EAC3, result.audio?.codec)
        assertEquals("5.1", result.audio?.channels)
        assertEquals("EAC3 - 5.1", result.audio?.label)
    }

    @Test
    fun `caps DV hybrid to HDR10_PLUS on Samsung non-DV TV and matches 5_1 soundbar audio`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "Comet",
                addonLogo = null,
                streams = listOf(
                    stream(
                        name = "Movie.2026.2160p.WEB-DL.DV.HDR10+.TrueHD.7.1.Atmos",
                        url = "https://cdn.example/remux.mkv"
                    ),
                    stream(
                        name = "Movie.2026.2160p.WEB-DL.HDR10+.DDP5.1.Atmos",
                        url = "https://cdn.example/webdl.mkv"
                    )
                )
            )
        )

        val hardwareOnly = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = samsungHdr10PlusAndSoundbarCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertEquals(DetailResolutionBadge.UHD_4K, hardwareOnly.resolution)
        assertEquals(DetailDynamicRangeBadge.HDR10_PLUS, hardwareOnly.dynamicRange)
        assertEquals("EAC3 - 5.1", hardwareOnly.audio?.label)

        val hardwareAndSoftware = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = samsungHdr10PlusAndSoundbarCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_AND_SOFTWARE
        )

        assertEquals(DetailDynamicRangeBadge.HDR10_PLUS, hardwareAndSoftware.dynamicRange)
        assertEquals("TRUEHD - 5.1", hardwareAndSoftware.audio?.label)
    }

    @Test
    fun `disabling TV video and audio capability matching shows raw peak stream formats`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "Comet",
                addonLogo = null,
                streams = listOf(
                    stream(
                        name = "Movie.2026.2160p.Remux.DV.TrueHD.7.1.Atmos",
                        url = "https://cdn.example/remux.mkv"
                    )
                )
            )
        )

        val result = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = sdrTvAndBluetoothCaps,
            matchTvVideoCapabilities = false,
            matchDeviceAudioCapabilities = false,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertEquals(DetailResolutionBadge.UHD_4K, result.resolution)
        assertEquals(DetailDynamicRangeBadge.DOLBY_VISION, result.dynamicRange)
        assertEquals("ATMOS - 7.1", result.audio?.label)
    }

    @Test
    fun `SDR-only TV and Bluetooth headphones cap dynamic range to SDR and audio to stereo`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "Comet",
                addonLogo = null,
                streams = listOf(
                    stream(
                        name = "Movie.2026.2160p.WEB-DL.DV.HDR10.EAC3.5.1",
                        url = "https://cdn.example/webdl.mkv"
                    )
                )
            )
        )

        val hardwareMode = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = sdrTvAndBluetoothCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertEquals(DetailDynamicRangeBadge.SDR, hardwareMode.dynamicRange)
        assertEquals("PCM - 2.0", hardwareMode.audio?.label)

        val hybridMode = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = sdrTvAndBluetoothCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_AND_SOFTWARE
        )

        assertEquals(DetailDynamicRangeBadge.SDR, hybridMode.dynamicRange)
        assertEquals("EAC3 - 2.0", hybridMode.audio?.label)
    }

    @Test
    fun `ignores CAM streams when clean releases exist and prefers cached over uncached`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "Torrentio",
                addonLogo = null,
                streams = listOf(
                    stream(
                        name = "Movie.2026.2160p.CAM.HDR.Atmos.7.1",
                        url = "https://cdn.example/cam.mkv"
                    ),
                    stream(
                        name = "Movie.2026.2160p.Remux.DV.TrueHD.7.1.Atmos",
                        url = null,
                        infoHash = "deadbeef123456"
                    ),
                    stream(
                        name = "Movie.2026.1080p.WEB-DL.AAC.2.0",
                        url = "https://cdn.example/cached.mkv",
                        cached = true
                    )
                )
            )
        )

        val result = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = fullTvAndAvrCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertEquals(DetailResolutionBadge.FHD_1080P, result.resolution)
        assertEquals(DetailDynamicRangeBadge.SDR, result.dynamicRange)
        assertEquals("AAC - 2.0", result.audio?.label)
    }

    @Test
    fun `parses DTS-HD MA and falls back to DTS core on DTS-only receiver`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "MediaFusion",
                addonLogo = null,
                streams = listOf(
                    stream(
                        name = "Movie.2026.1080p.BluRay.DTS-HD.MA.7.1",
                        url = "https://cdn.example/bluray.mkv"
                    )
                )
            )
        )

        val result = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = samsungHdr10PlusAndSoundbarCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertEquals(DetailResolutionBadge.FHD_1080P, result.resolution)
        assertEquals(DetailDynamicRangeBadge.SDR, result.dynamicRange)
        assertEquals("DTS - 5.1", result.audio?.label)
    }

    @Test
    fun `handles audio stream with codec only and no channel token`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "MediaFusion",
                addonLogo = null,
                streams = listOf(
                    stream(
                        name = "Movie.2026.1080p.WEB-DL.E-AC-3",
                        url = "https://cdn.example/webdl.mkv"
                    )
                )
            )
        )

        val result = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = fullTvAndAvrCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertEquals("EAC3", result.audio?.label)
        assertNull(result.audio?.channels)
    }

    @Test
    fun `1080p resolution badge uses FHD label`() {
        assertEquals("FHD", DetailResolutionBadge.FHD_1080P.compactLabel)
        assertEquals("1080p FHD", DetailResolutionBadge.FHD_1080P.expandedLabel)
    }

    @Test
    fun `ignores external redirect links and untagged streams without fabricating SDR badge`() {
        val addonStreams = listOf(
            AddonStreams(
                addonName = "WatchHub",
                addonLogo = null,
                streams = listOf(
                    stream(
                        name = "Watch on Netflix",
                        url = null,
                        externalUrl = "https://www.netflix.com/title/12345"
                    ),
                    stream(
                        name = "Server 1",
                        url = "https://cdn.example/untagged.mp4"
                    )
                )
            )
        )

        val result = DetailMediaFormatResolver.resolve(
            addonStreams = addonStreams,
            capabilities = fullTvAndAvrCaps,
            matchTvVideoCapabilities = true,
            matchDeviceAudioCapabilities = true,
            audioCapabilityMode = DetailAudioCapabilityMode.HARDWARE_OUTPUT
        )

        assertFalse(result.isNotEmpty)
        assertNull(result.resolution)
        assertNull(result.dynamicRange)
        assertNull(result.audio)
    }

    private fun stream(
        name: String,
        url: String?,
        infoHash: String? = null,
        externalUrl: String? = null,
        cached: Boolean = false
    ): Stream = Stream(
        name = name,
        title = name,
        description = null,
        url = url,
        ytId = null,
        infoHash = infoHash,
        fileIdx = null,
        externalUrl = externalUrl,
        behaviorHints = null,
        addonName = "TestAddon",
        addonLogo = null,
        debridCacheStatus = if (cached) {
            StreamDebridCacheStatus(
                providerId = "rd",
                providerName = "Real-Debrid",
                state = StreamDebridCacheState.CACHED
            )
        } else {
            null
        }
    )
}
