package com.nuvio.tv.ui.screens.player

import com.nuvio.tv.data.local.AudioLanguageOption
import com.nuvio.tv.data.local.PlayerSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioPreferredLanguageFilterTest {

    private val sampleTracks = listOf(
        TrackInfo(index = 0, name = "English 5.1", language = "en"),
        TrackInfo(index = 1, name = "Arabic", language = "ar"),
        TrackInfo(index = 2, name = "French", language = "fr"),
        TrackInfo(index = 3, name = "Japanese", language = "ja")
    )

    @Test
    fun `settings do not filter when preferred is default and secondary is unset`() {
        val settings = PlayerSettings(
            preferredAudioLanguage = AudioLanguageOption.DEFAULT,
            secondaryPreferredAudioLanguage = null,
            audioShowOnlyPreferredLanguages = true
        )

        assertFalse(settings.hasPreferredAudioLanguage)
        assertFalse(settings.filtersAudioToPreferredLanguages)
    }

    @Test
    fun `settings filter when secondary language is set even if primary is default`() {
        val settings = PlayerSettings(
            preferredAudioLanguage = AudioLanguageOption.DEFAULT,
            secondaryPreferredAudioLanguage = "ar",
            audioShowOnlyPreferredLanguages = true
        )

        assertTrue(settings.hasPreferredAudioLanguage)
        assertTrue(settings.filtersAudioToPreferredLanguages)
    }

    @Test
    fun `settings filter for device original or explicit language only when toggle is on`() {
        assertTrue(
            PlayerSettings(
                preferredAudioLanguage = AudioLanguageOption.DEVICE,
                audioShowOnlyPreferredLanguages = true
            ).filtersAudioToPreferredLanguages
        )
        assertTrue(
            PlayerSettings(
                preferredAudioLanguage = AudioLanguageOption.ORIGINAL,
                audioShowOnlyPreferredLanguages = true
            ).filtersAudioToPreferredLanguages
        )
        assertFalse(
            PlayerSettings(
                preferredAudioLanguage = "en",
                audioShowOnlyPreferredLanguages = false
            ).filtersAudioToPreferredLanguages
        )
    }

    @Test
    fun `disabled filter returns all tracks`() {
        val result = filterAudioTracksToPreferredLanguages(
            tracks = sampleTracks,
            selectedIndex = 0,
            preferredLanguages = listOf("en"),
            enabled = false
        )

        assertEquals(sampleTracks, result)
    }

    @Test
    fun `empty preferred languages returns all tracks`() {
        val result = filterAudioTracksToPreferredLanguages(
            tracks = sampleTracks,
            selectedIndex = 0,
            preferredLanguages = emptyList(),
            enabled = true
        )

        assertEquals(sampleTracks, result)
    }

    @Test
    fun `filters to primary and secondary languages preserving order`() {
        val result = filterAudioTracksToPreferredLanguages(
            tracks = sampleTracks,
            selectedIndex = 0,
            preferredLanguages = listOf("en", "ar"),
            enabled = true
        )

        assertEquals(listOf(0, 1), result.map { it.index })
    }

    @Test
    fun `keeps currently selected non matching track visible`() {
        val result = filterAudioTracksToPreferredLanguages(
            tracks = sampleTracks,
            selectedIndex = 2,
            preferredLanguages = listOf("en"),
            enabled = true
        )

        assertEquals(listOf(0, 2), result.map { it.index })
    }

    @Test
    fun `falls back to all tracks when zero tracks match preferred languages`() {
        val untaggedTracks = listOf(
            TrackInfo(index = 0, name = "Track 1", language = "und", isSelected = true),
            TrackInfo(index = 1, name = "Track 2", language = null)
        )

        val result = filterAudioTracksToPreferredLanguages(
            tracks = untaggedTracks,
            selectedIndex = 0,
            preferredLanguages = listOf("en", "ar"),
            enabled = true
        )

        assertEquals(untaggedTracks, result)
    }

    @Test
    fun `matches language name in track title when language tag is missing`() {
        val tracks = listOf(
            TrackInfo(index = 0, name = "English Atmos", language = null),
            TrackInfo(index = 1, name = "German Stereo", language = null)
        )

        val result = filterAudioTracksToPreferredLanguages(
            tracks = tracks,
            selectedIndex = 0,
            preferredLanguages = listOf("en"),
            enabled = true
        )

        assertEquals(listOf(0), result.map { it.index })
    }
}
