package com.nuvio.tv.ui.screens.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MinimalistPlayerUiTest {

    @Test
    fun `formatMinimalistDelaySeconds formats zero, tenths, and hundredths`() {
        assertEquals("+0.0s", formatMinimalistDelaySeconds(0))
        assertEquals("0.0s", formatMinimalistDelaySeconds(0, showSignForZero = false))
        assertEquals("+0.5s", formatMinimalistDelaySeconds(500))
        assertEquals("-0.2s", formatMinimalistDelaySeconds(-200))
        assertEquals("+0.15s", formatMinimalistDelaySeconds(150))
        assertEquals("-1.25s", formatMinimalistDelaySeconds(-1250))
    }

    @Test
    fun `formatMinimalistAudioSubtitle formats codec, channels, and Atmos metadata`() {
        val atmosTrueHd = TrackInfo(
            index = 0,
            name = "English (Dolby Atmos)",
            language = "en",
            codec = "audio/true-hd",
            channelCount = 8
        )
        assertEquals("Dolby Atmos • TrueHD 7.1", formatMinimalistAudioSubtitle(atmosTrueHd))

        val eac3 = TrackInfo(
            index = 1,
            name = "Spanish",
            language = "es",
            codec = "audio/eac3",
            channelCount = 6
        )
        assertEquals("EAC3 5.1", formatMinimalistAudioSubtitle(eac3))

        val stereoAac = TrackInfo(
            index = 2,
            name = "French",
            language = "fr",
            codec = "mp4a-latm",
            channelCount = 2
        )
        assertEquals("AAC 2.0", formatMinimalistAudioSubtitle(stereoAac))
    }

    @Test
    fun `formatMinimalistAudioPrimaryTitle combines language and track label without duplication`() {
        val original = TrackInfo(index = 0, name = "Original", language = "en")
        assertEquals("English • Original", formatMinimalistAudioPrimaryTitle(original))

        val alreadyPrefixed = TrackInfo(index = 1, name = "English (Commentary)", language = "en")
        assertEquals("English (Commentary)", formatMinimalistAudioPrimaryTitle(alreadyPrefixed))

        val sameAsLang = TrackInfo(index = 2, name = "Spanish", language = "es")
        assertEquals("Spanish", formatMinimalistAudioPrimaryTitle(sameAsLang))

        val unknownLang = TrackInfo(index = 3, name = "Track 1", language = "und")
        assertEquals("Track 1", formatMinimalistAudioPrimaryTitle(unknownLang))
    }

    @Test
    fun `buildMinimalistFormatBadges combines 4K HDR, Dolby Vision, and Atmos cleanly`() {
        val display4k = DisplayModeInfo(
            width = 3840,
            height = 2160,
            refreshRate = 23.976f,
            hdrFormat = "HDR"
        )
        val atmosTrack = TrackInfo(
            index = 0,
            name = "English Atmos",
            language = "en",
            codec = "audio/true-hd",
            channelCount = 8
        )
        assertEquals(
            listOf("4K", "Dolby Vision", "Dolby Atmos"),
            buildMinimalistFormatBadges(
                displayModeInfo = display4k,
                hdrBadgeFormat = EffectiveHdrFormat.DOLBY_VISION,
                selectedAudioTrack = atmosTrack
            )
        )
        assertEquals(
            listOf("4K HDR", "EAC3 5.1"),
            buildMinimalistFormatBadges(
                displayModeInfo = display4k,
                hdrBadgeFormat = EffectiveHdrFormat.HDR,
                selectedAudioTrack = TrackInfo(
                    index = 1,
                    name = "English",
                    language = "en",
                    codec = "audio/eac3",
                    channelCount = 6
                )
            )
        )
    }

    @Test
    fun `formatMinimalistRuntimeMinutes formats minutes and hours`() {
        assertNull(formatMinimalistRuntimeMinutes(0L))
        assertEquals("24 min", formatMinimalistRuntimeMinutes(24 * 60_000L))
        assertEquals("2h", formatMinimalistRuntimeMinutes(120 * 60_000L))
        assertEquals("2h 15m", formatMinimalistRuntimeMinutes(135 * 60_000L))
    }
}
