package com.nuvio.tv.ui.screens.player

import com.nuvio.tv.domain.model.Subtitle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleRaceConditionUpgradeTest {

    @Test
    fun testSecondaryInternalMatchUpgradesToPrimaryAddonMatch() {
        val primaryTarget = "tr"
        val secondaryTarget = "en"

        // Currently selected language is "en" (secondary match from internal tracks)
        val currentSelectedLang = "en"
        val addonSubtitles = listOf(
            Subtitle(id = "sub-1", url = "http://example.com/tr.srt", lang = "tr", addonName = "OpenSubtitles", addonLogo = null)
        )

        val isPrimarySatisfied = currentSelectedLang != null &&
            PlayerSubtitleUtils.matchesLanguageCode(currentSelectedLang, primaryTarget)

        val hasBetterAddonMatch = !isPrimarySatisfied &&
            addonSubtitles.any { PlayerSubtitleUtils.matchesLanguageCode(it.lang, primaryTarget) }

        // Primary is NOT satisfied by "en", and "tr" addon subtitle exists => should upgrade!
        assertFalse(isPrimarySatisfied)
        assertTrue(hasBetterAddonMatch)
    }

    @Test
    fun testPrimaryInternalMatchDoesNotUpgradeToAddon() {
        val primaryTarget = "tr"

        // Currently selected language is already "tr" (primary match from internal tracks)
        val currentSelectedLang = "tr"
        val addonSubtitles = listOf(
            Subtitle(id = "sub-1", url = "http://example.com/tr.srt", lang = "tr", addonName = "OpenSubtitles", addonLogo = null)
        )

        val isPrimarySatisfied = currentSelectedLang != null &&
            PlayerSubtitleUtils.matchesLanguageCode(currentSelectedLang, primaryTarget)

        val hasBetterAddonMatch = !isPrimarySatisfied &&
            addonSubtitles.any { PlayerSubtitleUtils.matchesLanguageCode(it.lang, primaryTarget) }

        // Primary IS satisfied by "tr" internal track => should NOT upgrade or trigger re-select
        assertTrue(isPrimarySatisfied)
        assertFalse(hasBetterAddonMatch)
    }

    @Test
    fun testNoAddonMatchDoesNotTriggerUpgrade() {
        val primaryTarget = "tr"
        val currentSelectedLang = "en"

        // Addons only have "es" (neither primary nor secondary target match)
        val addonSubtitles = listOf(
            Subtitle(id = "sub-1", url = "http://example.com/es.srt", lang = "es", addonName = "OpenSubtitles", addonLogo = null)
        )

        val isPrimarySatisfied = currentSelectedLang != null &&
            PlayerSubtitleUtils.matchesLanguageCode(currentSelectedLang, primaryTarget)

        val hasBetterAddonMatch = !isPrimarySatisfied &&
            addonSubtitles.any { PlayerSubtitleUtils.matchesLanguageCode(it.lang, primaryTarget) }

        // Primary is not satisfied, but no better addon match exists => no upgrade
        assertFalse(isPrimarySatisfied)
        assertFalse(hasBetterAddonMatch)
    }

    @Test
    fun testPreferAddonSubtitlesUpgradesEvenWhenEmbeddedMatchesPrimary() {
        val addonSubtitles = listOf(
            Subtitle(id = "addon-en-1", url = "http://example.com/en1.srt", lang = "eng", addonName = "OpenSubtitles", addonLogo = null),
            Subtitle(id = "addon-en-2", url = "http://example.com/en2.srt", lang = "en", addonName = "SubDL", addonLogo = null)
        )

        // When preferAddonSubtitles is ON and an embedded primary track is currently selected,
        // should upgrade to the addon subtitle.
        assertTrue(
            shouldUpgradeAutoSelectedSubtitleToAddon(
                primaryTarget = "en",
                targets = listOf("en"),
                preferAddonSubtitles = true,
                useForcedSubtitles = false,
                forcedOnly = false,
                selectedAddonSubtitle = null,
                selectedInternalLanguage = "en",
                addonSubtitles = addonSubtitles,
                hasMatchingForcedAddon = false
            )
        )

        // Once an addon subtitle is already selected, do not re-trigger upgrade.
        assertFalse(
            shouldUpgradeAutoSelectedSubtitleToAddon(
                primaryTarget = "en",
                targets = listOf("en"),
                preferAddonSubtitles = true,
                useForcedSubtitles = false,
                forcedOnly = false,
                selectedAddonSubtitle = addonSubtitles.first(),
                selectedInternalLanguage = null,
                addonSubtitles = addonSubtitles,
                hasMatchingForcedAddon = false
            )
        )

        // When preferAddonSubtitles is OFF, embedded primary match does NOT upgrade to addon.
        assertFalse(
            shouldUpgradeAutoSelectedSubtitleToAddon(
                primaryTarget = "en",
                targets = listOf("en"),
                preferAddonSubtitles = false,
                useForcedSubtitles = false,
                forcedOnly = false,
                selectedAddonSubtitle = null,
                selectedInternalLanguage = "en",
                addonSubtitles = addonSubtitles,
                hasMatchingForcedAddon = false
            )
        )
    }

    @Test
    fun testFindPreferredAddonSubtitlePicksFirstMatchingAddonInTargetPriorityOrder() {
        val secondaryFirst = Subtitle(id = "addon-ar-1", url = "http://example.com/ar1.srt", lang = "ara", addonName = "OpenSubtitles", addonLogo = null)
        val primaryFirst = Subtitle(id = "addon-en-1", url = "http://example.com/en1.srt", lang = "eng", addonName = "OpenSubtitles", addonLogo = null)
        val primarySecond = Subtitle(id = "addon-en-2", url = "http://example.com/en2.srt", lang = "en", addonName = "SubDL", addonLogo = null)

        val picked = findPreferredAddonSubtitleForTargets(
            addonSubtitles = listOf(secondaryFirst, primaryFirst, primarySecond),
            targets = listOf("en", "ar"),
            useForcedSubtitles = false
        )
        org.junit.Assert.assertEquals("addon-en-1", picked?.id)

        val fallbackSecondary = findPreferredAddonSubtitleForTargets(
            addonSubtitles = listOf(secondaryFirst),
            targets = listOf("en", "ar"),
            useForcedSubtitles = false
        )
        org.junit.Assert.assertEquals("addon-ar-1", fallbackSecondary?.id)
    }

    @Test
    fun testPreferAddonSubtitlesUpgradesInForcedOnlyModeWhenForcedAddonExists() {
        assertTrue(
            shouldUpgradeAutoSelectedSubtitleToAddon(
                primaryTarget = "en",
                targets = listOf("en"),
                preferAddonSubtitles = true,
                useForcedSubtitles = true,
                forcedOnly = true,
                selectedAddonSubtitle = null,
                selectedInternalLanguage = "en",
                addonSubtitles = emptyList(),
                hasMatchingForcedAddon = true
            )
        )
        assertFalse(
            shouldUpgradeAutoSelectedSubtitleToAddon(
                primaryTarget = "en",
                targets = listOf("en"),
                preferAddonSubtitles = true,
                useForcedSubtitles = true,
                forcedOnly = true,
                selectedAddonSubtitle = null,
                selectedInternalLanguage = "en",
                addonSubtitles = emptyList(),
                hasMatchingForcedAddon = false
            )
        )
    }
}
