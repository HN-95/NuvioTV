package com.nuvio.tv.ui.screens.player

import android.media.MediaFormat
import androidx.media3.common.C
import androidx.media3.common.ColorInfo
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import com.nuvio.tv.core.player.HevcHdr10PlusStripper
import java.nio.ByteBuffer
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

    @Test
    fun `DV MKV rewritten to HEVC without container ColorInfo resolves to HDR via blSignalCompatibilityId`() {
        val dv81Stripped = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = null,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = true,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                dvBlSignalCompatibilityId = 1,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        val dv7Stripped = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = null,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = true,
                dvConversionOccurred = false,
                dvSourceProfile = null,
                dvBlSignalCompatibilityId = 6,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR, dv81Stripped)
        assertEquals(EffectiveHdrFormat.HDR, dv7Stripped)
    }

    @Test
    fun `DV 8_4 HLG and DV 8_2 SDR stripped to HEVC resolve via blSignalCompatibilityId`() {
        val dv84 = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = null,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = true,
                dvConversionOccurred = false,
                dvSourceProfile = 8,
                dvBlSignalCompatibilityId = 4,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        val dv82 = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = samsungNonDvHdr10PlusDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = null,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = false,
                dvStrippedToBaseLayer = true,
                dvConversionOccurred = false,
                dvSourceProfile = 8,
                dvBlSignalCompatibilityId = 2,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HLG, dv84)
        assertNull(dv82)
    }

    @Test
    fun `DV track rewritten to HEVC mime on DV TV never reports Dolby Vision even if dvStripped flag is false`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = fullHdrDisplay,
                videoMimeType = MimeTypes.VIDEO_H265,
                videoCodecs = "hvc1.2.4.L153.B0",
                colorTransfer = C.COLOR_TRANSFER_ST2084,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = null,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = true,
                dvSourceProfile = 7,
                dvBlSignalCompatibilityId = 6,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.HDR, result)
    }

    @Test
    fun `DV Profile 8_1 on DV TV with unknown aliased decoder resolves to Dolby Vision`() {
        val result = EffectiveHdrFormatResolver.resolveExoPlayer(
            ExoPlayerHdrInput(
                displayCaps = fullHdrDisplay,
                videoMimeType = MimeTypes.VIDEO_DOLBY_VISION,
                videoCodecs = "dvhe.08.06",
                colorTransfer = null,
                isSoftwareDecoder = false,
                decoderSupportsDolbyVision = null,
                dvStrippedToBaseLayer = false,
                dvConversionOccurred = false,
                dvSourceProfile = 8,
                dvBlSignalCompatibilityId = 1,
                hdr10PlusBitstreamDetected = false,
                stripHdr10PlusSei = false
            )
        )
        assertEquals(EffectiveHdrFormat.DOLBY_VISION, result)
    }

    @Test
    fun `inferDecoderDolbyVisionSupportFromName distinguishes DV, HEVC, and opaque OEM decoder names`() {
        assertEquals(true, EffectiveHdrFormatResolver.inferDecoderDolbyVisionSupportFromName("c2.amlogic.dolby_vision.decoder"))
        assertEquals(true, EffectiveHdrFormatResolver.inferDecoderDolbyVisionSupportFromName("omx.mtk.video.decoder.dv"))
        assertEquals(true, EffectiveHdrFormatResolver.inferDecoderDolbyVisionSupportFromName("c2.realtek.dovi.decoder.secure"))
        assertEquals(false, EffectiveHdrFormatResolver.inferDecoderDolbyVisionSupportFromName("c2.amlogic.hevc.decoder"))
        assertEquals(false, EffectiveHdrFormatResolver.inferDecoderDolbyVisionSupportFromName("omx.qcom.video.decoder.hevc"))
        assertEquals(false, EffectiveHdrFormatResolver.inferDecoderDolbyVisionSupportFromName("c2.android.av1.decoder"))
        assertNull(EffectiveHdrFormatResolver.inferDecoderDolbyVisionSupportFromName("c2.vendor.custom.video.decoder"))
    }

    @Test
    fun `Format effectiveColorTransfer falls back to PQ when hdrStaticInfo is present without colorTransfer`() {
        val withStaticHdr = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_H265)
            .setColorInfo(
                ColorInfo.Builder()
                    .setColorSpace(C.COLOR_SPACE_BT2020)
                    .setHdrStaticInfo(ByteArray(25) { 1 })
                    .build()
            )
            .build()
        val sdrWithoutStaticHdr = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_H265)
            .setColorInfo(
                ColorInfo.Builder()
                    .setColorSpace(C.COLOR_SPACE_BT709)
                    .setColorTransfer(C.COLOR_TRANSFER_SDR)
                    .build()
            )
            .build()
        val unknownWithoutColorInfo = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_H265)
            .build()

        assertEquals(C.COLOR_TRANSFER_ST2084, withStaticHdr.effectiveColorTransfer())
        assertEquals(C.COLOR_TRANSFER_SDR, sdrWithoutStaticHdr.effectiveColorTransfer())
        assertNull(unknownWithoutColorInfo.effectiveColorTransfer())
    }

    @Test
    fun `Format effectiveColorTransfer parses AV1 and VP9 codec string transfer characteristics`() {
        val av1Pq = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_AV1)
            .setCodecs("av01.0.12M.10.0.110.09.16.09.0")
            .build()
        val av1Hlg = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_AV1)
            .setCodecs("av01.0.12M.10.0.110.09.18.09.0")
            .build()
        val av1Sdr = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_AV1)
            .setCodecs("av01.0.08M.08.0.110.01.01.01.0")
            .build()
        val vp9Pq = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_VP9)
            .setCodecs("vp09.02.51.10.01.09.16.09.00")
            .build()
        val vp9Hlg = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_VP9)
            .setCodecs("vp09.02.51.10.01.09.18.09.00")
            .build()
        val vp9Sdr = Format.Builder()
            .setSampleMimeType(MimeTypes.VIDEO_VP9)
            .setCodecs("vp09.00.41.08.01.01.01.01.00")
            .build()

        assertEquals(C.COLOR_TRANSFER_ST2084, av1Pq.effectiveColorTransfer())
        assertTrue(av1Pq.isHdrVideoFormat())
        assertEquals(C.COLOR_TRANSFER_HLG, av1Hlg.effectiveColorTransfer())
        assertTrue(av1Hlg.isHdrVideoFormat())
        assertEquals(C.COLOR_TRANSFER_SDR, av1Sdr.effectiveColorTransfer())
        assertFalse(av1Sdr.isHdrVideoFormat())

        assertEquals(C.COLOR_TRANSFER_ST2084, vp9Pq.effectiveColorTransfer())
        assertTrue(vp9Pq.isHdrVideoFormat())
        assertEquals(C.COLOR_TRANSFER_HLG, vp9Hlg.effectiveColorTransfer())
        assertTrue(vp9Hlg.isHdrVideoFormat())
        assertEquals(C.COLOR_TRANSFER_SDR, vp9Sdr.effectiveColorTransfer())
        assertFalse(vp9Sdr.isHdrVideoFormat())
    }

    @Test
    fun `DecoderOutputHdrMetadata and MediaFormat transfer helpers detect HDR without false positives`() {
        assertEquals(C.COLOR_TRANSFER_ST2084, mapMediaFormatColorTransfer(MediaFormat.COLOR_TRANSFER_ST2084))
        assertEquals(C.COLOR_TRANSFER_HLG, mapMediaFormatColorTransfer(MediaFormat.COLOR_TRANSFER_HLG))
        assertEquals(C.COLOR_TRANSFER_SDR, mapMediaFormatColorTransfer(MediaFormat.COLOR_TRANSFER_SDR_VIDEO))
        assertNull(mapMediaFormatColorTransfer(0))

        val pqMeta = DecoderOutputHdrMetadata(colorTransfer = C.COLOR_TRANSFER_ST2084)
        assertTrue(pqMeta.isHdr)
        assertEquals(C.COLOR_TRANSFER_ST2084, pqMeta.effectiveColorTransfer)

        val hlgMeta = DecoderOutputHdrMetadata(colorTransfer = C.COLOR_TRANSFER_HLG)
        assertTrue(hlgMeta.isHdr)
        assertEquals(C.COLOR_TRANSFER_HLG, hlgMeta.effectiveColorTransfer)

        val staticInfoOnlyMeta = DecoderOutputHdrMetadata(hasHdrStaticInfo = true)
        assertTrue(staticInfoOnlyMeta.isHdr)
        assertEquals(C.COLOR_TRANSFER_ST2084, staticInfoOnlyMeta.effectiveColorTransfer)

        val hdr10PlusMeta = DecoderOutputHdrMetadata(hasHdr10PlusInfo = true)
        assertTrue(hdr10PlusMeta.isHdr)
        assertEquals(C.COLOR_TRANSFER_ST2084, hdr10PlusMeta.effectiveColorTransfer)

        val sdrMeta = DecoderOutputHdrMetadata(colorTransfer = C.COLOR_TRANSFER_SDR)
        assertFalse(sdrMeta.isHdr)
        assertEquals(C.COLOR_TRANSFER_SDR, sdrMeta.effectiveColorTransfer)

        val emptyMeta = DecoderOutputHdrMetadata()
        assertFalse(emptyMeta.isHdr)
        assertNull(emptyMeta.effectiveColorTransfer)

        // Read-only ByteBuffer check must ignore all-zero buffers and preserve buffer position.
        val zeroBuf = ByteBuffer.wrap(ByteArray(25))
        assertFalse(hasNonZeroBytes(zeroBuf))
        assertEquals(0, zeroBuf.position())

        val hdrBuf = ByteBuffer.wrap(byteArrayOf(0, 0, 1, 0))
        hdrBuf.position(1)
        assertTrue(hasNonZeroBytes(hdrBuf))
        assertEquals(1, hdrBuf.position())
    }
}
