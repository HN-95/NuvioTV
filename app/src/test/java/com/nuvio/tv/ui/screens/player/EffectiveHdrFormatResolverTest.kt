package com.nuvio.tv.ui.screens.player

import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import com.nuvio.tv.core.player.HevcHdr10PlusStripper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EffectiveHdrFormatResolverTest {

    private val fullHdrDisplay = DisplayHdrCapabilities(
        known = true,
        supportsDolbyVision = true,
        supportsHdr10Plus = true,
        supportsHdr10 = true,
        supportsHlg = true
    )

    private val samsungNonDvHdr10PlusDisplay = DisplayHdrCapabilities(
        known = true,
        supportsDolbyVision = false,
        supportsHdr10Plus = true,
        supportsHdr10 = true,
        supportsHlg = true
    )

    private val hdr10OnlyDisplay = DisplayHdrCapabilities(
        known = true,
        supportsDolbyVision = false,
        supportsHdr10Plus = false,
        supportsHdr10 = true,
        supportsHlg = false
    )

    private val sdrOnlyDisplay = DisplayHdrCapabilities(
        known = true,
        supportsDolbyVision = false,
        supportsHdr10Plus = false,
        supportsHdr10 = false,
        supportsHlg = false
    )

    @Test
    fun `hybrid DV plus HDR10+ on non-DV HDR10+ TV with stripped base layer resolves to HDR10+`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.08.06",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = true,
                dvConversionOccurred = false,
                dvSourceProfile = 8,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR10_PLUS, result)
    }

    @Test
    fun `hybrid DV plus HDR10+ on non-DV HDR10+ TV through DV decoder conservatively resolves to HDR`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.08.06",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = true,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = true,
                dvSourceProfile = 7,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR, result)
    }

    @Test
    fun `hybrid DV plus HDR10+ on DV TV with DV hardware decoder resolves to Dolby Vision`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = fullHdrDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.08.06",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = true,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = 8,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.DOLBY_VISION, result)
    }

    @Test
    fun `hybrid DV plus HDR10+ on DV TV when DV is stripped resolves to HDR10+`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = fullHdrDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.07.06",
                colorTransfer = null,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = true,
                dvConversionOccurred = false,
                dvSourceProfile = 7,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR10_PLUS, result)
    }

    @Test
    fun `hybrid DV plus HDR10+ on DV TV when decoder fell back to plain HEVC resolves to HDR10+`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = fullHdrDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.08.06",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = 8,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR10_PLUS, result)
    }

    @Test
    fun `plain HDR10+ on HDR10+ TV resolves to HDR10+`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR10_PLUS, result)
    }

    @Test
    fun `HDR10+ with stripHdr10PlusSei enabled resolves to HDR`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = true
            )
        )
        assertEquals(EffectiveHdrFormat.HDR, result)
    }

    @Test
    fun `HDR10+ stream on HDR10-only TV resolves to HDR`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = hdr10OnlyDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR, result)
    }

    @Test
    fun `HLG stream resolves to HLG only when display supports HLG`() {
        val supported = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L150.B0",
                colorTransfer = C.COLOR_TRANSFER_HLG,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        val unsupported = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = hdr10OnlyDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L150.B0",
                colorTransfer = C.COLOR_TRANSFER_HLG,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HLG, supported)
        assertNull(unsupported)
    }

    @Test
    fun `SDR stream on full HDR TV returns null`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = fullHdrDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.1.6.L120.90",
                colorTransfer = C.COLOR_TRANSFER_SDR,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        assertNull(result)
    }

    @Test
    fun `HDR stream on SDR-only TV returns null`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = sdrOnlyDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.08.06",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = true,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = 8,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertNull(result)
    }

    @Test
    fun `software decoder returns null even on HDR display`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = fullHdrDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = true,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                hdr10PlusBitstreamDetected = true,
                stripHdr10PlusSei = false
            )
        )
        assertNull(result)
    }

    @Test
    fun `unconverted DV5 on non-DV TV returns null`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.05.06",
                colorTransfer = null,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = true,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = 5,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        assertNull(result)
    }

    @Test
    fun `MPV returns null when target-colorspace-hint is not yes`() {
        val result = EffectiveHdrFormatResolver.resolveMpv(
            MpvHdrInput(
                displayCaps = fullHdrDisplay,
                targetColorspaceHint = "no",
                videoOutGamma = "pq"
            )
        )
        assertNull(result)
    }

    @Test
    fun `MPV returns HDR or HLG only when target-colorspace-hint is yes and output gamma matches`() {
        assertEquals(
            EffectiveHdrFormat.HDR,
            EffectiveHdrFormatResolver.resolveMpv(
                MpvHdrInput(fullHdrDisplay, "yes", "pq")
            )
        )
        assertEquals(
            EffectiveHdrFormat.HLG,
            EffectiveHdrFormatResolver.resolveMpv(
                MpvHdrInput(fullHdrDisplay, "yes", "hlg")
            )
        )
        assertNull(
            EffectiveHdrFormatResolver.resolveMpv(
                MpvHdrInput(fullHdrDisplay, "yes", "bt.1886")
            )
        )
    }

    @Test
    fun `HevcHdr10PlusStripper read-only sniff detects length-delimited and Annex-B HDR10+ SEI`() {
        // Prefix SEI NAL (type 39 -> first byte 0x4E, second byte 0x01)
        // Payload type 4, size 6, ITU-T T.35 HDR10+ signature (B5 00 3C 00 01 40) + stop bit 0x80
        val seiNal = byteArrayOf(
            0x4E, 0x01,
            0x04, 0x06,
            0xB5.toByte(), 0x00, 0x3C, 0x00, 0x01, 0x40,
            0x80.toByte()
        )
        val lengthDelimited = byteArrayOf(0x00, 0x00, 0x00, seiNal.size.toByte()) + seiNal
        val annexB = byteArrayOf(0x00, 0x00, 0x00, 0x01) + seiNal

        assertTrue(HevcHdr10PlusStripper.containsHdr10PlusLengthDelimited(lengthDelimited, lengthDelimited.size, 4))
        assertTrue(HevcHdr10PlusStripper.containsHdr10PlusAnnexB(annexB, annexB.size))

        // Non-HDR10+ SEI (different provider code 0x0031 instead of 0x003C)
        val otherSeiNal = byteArrayOf(
            0x4E, 0x01,
            0x04, 0x06,
            0xB5.toByte(), 0x00, 0x31, 0x00, 0x01, 0x40,
            0x80.toByte()
        )
        val otherLengthDelimited = byteArrayOf(0x00, 0x00, 0x00, otherSeiNal.size.toByte()) + otherSeiNal
        assertFalse(HevcHdr10PlusStripper.containsHdr10PlusLengthDelimited(otherLengthDelimited, otherLengthDelimited.size, 4))
    }
}
