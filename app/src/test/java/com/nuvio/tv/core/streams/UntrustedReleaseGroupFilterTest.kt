package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.AddonStreams
import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.domain.model.StreamBehaviorHints
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class UntrustedReleaseGroupFilterTest {

    @Test
    fun `canonical list has expected exact count and no case-insensitive duplicates`() {
        val groups = UntrustedReleaseGroupFilter.UNTRUSTED_RELEASE_GROUPS
        assertEquals(111, groups.size)
        assertEquals(111, UntrustedReleaseGroupFilter.UNTRUSTED_RELEASE_GROUP_COUNT)

        val lowercased = groups.map { it.lowercase(Locale.ROOT) }
        assertEquals(groups.size, lowercased.toSet().size)
    }

    @Test
    fun `untrusted list has zero overlap with StreamRankingPresets trusted groups`() {
        val trustedGroups = StreamRankingPresets.profile(StreamRankingPreset.BEST_QUALITY)
            .rules
            .filter { it.action != StreamRankingAction.EXCLUDE && it.score > 0 }
            .flatMap { it.conditions }
            .filter { it.field == StreamRankingField.GROUP }
            .flatMap { it.value.split(',') }
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotEmpty() }
            .toSet()

        val untrusted = UntrustedReleaseGroupFilter.UNTRUSTED_RELEASE_GROUPS
            .map { it.lowercase(Locale.ROOT) }
            .toSet()

        val overlap = trustedGroups.intersect(untrusted)
        assertTrue("Expected zero overlap with trusted groups, found: $overlap", overlap.isEmpty())
    }

    @Test
    fun `excludes common micro-encode and video-altering release groups`() {
        val untrustedSamples = listOf(
            "Dune.Part.Two.2024.1080p.WEBRip.x264.AAC5.1-[YTS.MX].mp4" to "YTS",
            "Dune.Part.Two.2024.1080p.BluRay.x265-RARBG.mp4" to "RARBG",
            "Dune.Part.Two.2024.1080p.WEBRip.1400MB.DD5.1.x264-GalaxyRG[TGx].mkv" to "GalaxyRG",
            "Dune.Part.Two.2024.1080p.10bit.WEBRip.6CH.x265.HEVC-PSA.mkv" to "PSA",
            "Dune.Part.Two.2024.2160p.WEB-DL.DDP5.1.Atmos.DV.HDR.H.265-FGT.mkv" to "FGT",
            "Dune.Part.Two.2024.1080p.HDCAM.1XBET.mp4" to "1XBET",
            "Avatar.2009.2160p.UHD.BluRay.HDR.DV.TEKNO3D.mkv" to "TEKNO3D",
            "Oppenheimer.2023.1080p.BluRay.DDP5.1.x265-Tigole (QxR).mkv" to "QxR",
            "The.Last.of.Us.S01E01.1080p.x265-ELiTE-MeGusta.mkv" to "MeGusta",
            "[EMBER] Solo Leveling - S01E01 [1080p].mkv" to "EMBER",
            "[Judas] Attack on Titan - S04E01 [1080p][HEVC].mkv" to "Judas",
            "Fallout.S01E01.1080p.WEB.H264-BONE.mkv" to "BONE",
            "Shogun.S01E01.1080p.WEBRip.x265-LAMA.mkv" to "LAMA",
            "The.Batman.2022.1080p.BluRay.x265-VXT.mkv" to "VXT",
            "Inception.2010.1080p.BluRay.x264-YIFY.mp4" to "YIFY",
            "Movie.2024.1080p.WEB-DL.H264-ION265.mp4" to "ION10",
            "Movie.2024.1080p.WEBRip.x265-Pahe.in.mkv" to "Pahe",
            "Movie.2024.1080p.BluRay.x264-MkvCage.ws.mkv" to "MkvCage",
            "Movie.2024.1080p.KORSUB.HDRip.x264.mp4" to "KORSUB",
            "Movie.2024.1080p.BluRay.x265-SWTYBLZ.mkv" to "SWTYBLZ"
        )

        untrustedSamples.forEach { (filename, expectedCanonical) ->
            val stream = stream(filename = filename, title = filename)
            assertEquals(
                "Expected $filename to match $expectedCanonical",
                expectedCanonical,
                UntrustedReleaseGroupFilter.matchedCanonicalGroup(stream)
            )
            assertTrue("Expected $filename to be untrusted", UntrustedReleaseGroupFilter.isUntrusted(stream))
        }
    }

    @Test
    fun `keeps reputable release groups even when indexer line mentions TorrentGalaxy`() {
        val cleanStreams = listOf(
            stream(
                title = "Dune.Part.Two.2024.2160p.UHD.BluRay.REMUX.DV.HDR.TrueHD.7.1.Atmos-FraMeSToR\n👤 210 💾 74.2 GB ⚙️ TorrentGalaxy",
                filename = "Dune.Part.Two.2024.2160p.UHD.BluRay.REMUX.DV.HDR.TrueHD.7.1.Atmos-FraMeSToR.mkv"
            ),
            stream(
                title = "Severance.S02E01.2160p.ATVP.WEB-DL.DDP5.1.Atmos.DV.HDR.H.265-FLUX\n👤 450 💾 6.8 GB ⚙️ TorrentGalaxy",
                filename = "Severance.S02E01.2160p.ATVP.WEB-DL.DDP5.1.Atmos.DV.HDR.H.265-FLUX.mkv"
            ),
            stream(
                title = "Breaking.Bad.S01E01.1080p.BluRay.x264-CtrlHD\n👤 95 💾 4.2 GB ⚙️ 1337x",
                filename = "Breaking.Bad.S01E01.1080p.BluRay.x264-CtrlHD.mkv"
            ),
            stream(
                title = "[SubsPlease] Solo Leveling - 01 (1080p) [ABC12345].mkv",
                filename = "[SubsPlease] Solo Leveling - 01 (1080p) [ABC12345].mkv"
            )
        )

        cleanStreams.forEach { clean ->
            assertNull(
                "Expected clean stream to not match any untrusted group: ${clean.title}",
                UntrustedReleaseGroupFilter.matchedCanonicalGroup(clean)
            )
            assertFalse(UntrustedReleaseGroupFilter.isUntrusted(clean))
        }
    }

    @Test
    fun `does not false positive on bare movie titles containing group-like words`() {
        val trickyTitles = listOf(
            stream(title = "Kingdom of Heaven (2005)", name = "4K Direct Stream"),
            stream(title = "Ghosts", description = "Season 1 Episode 1"),
            stream(title = "Joy (2015)", name = "1080p Stream"),
            stream(title = "Silence (2016)", description = "HD Stream"),
            stream(title = "The Bone Collector (1999)", description = "BluRay Stream")
        )

        trickyTitles.forEach { s ->
            assertFalse("Unexpected false positive for ${s.title}", UntrustedReleaseGroupFilter.isUntrusted(s))
        }
    }

    @Test
    fun `detects explicit release group metadata markers`() {
        val explicit = stream(
            name = "Comet 1080p",
            description = "Dune Part Two\n💾 1.8 GB 🏷️ YTS"
        )
        assertEquals("YTS", UntrustedReleaseGroupFilter.matchedCanonicalGroup(explicit))
        assertTrue(UntrustedReleaseGroupFilter.isUntrusted(explicit))
    }

    @Test
    fun `filterGroups removes untrusted streams and omits now-empty addon groups`() {
        val clean = stream(filename = "Movie.2024.2160p.WEB-DL.H265-FLUX.mkv")
        val yts = stream(filename = "Movie.2024.1080p.WEBRip.x264-[YTS.MX].mp4")
        val psa = stream(filename = "Movie.2024.1080p.10bit.WEBRip.x265-PSA.mkv")

        val groups = listOf(
            AddonStreams(addonName = "MixedAddon", addonLogo = null, streams = listOf(yts, clean)),
            AddonStreams(addonName = "OnlyUntrustedAddon", addonLogo = null, streams = listOf(psa))
        )

        val filtered = UntrustedReleaseGroupFilter.filterGroups(groups)
        assertEquals(1, filtered.size)
        assertEquals("MixedAddon", filtered.first().addonName)
        assertEquals(listOf(clean), filtered.first().streams)
    }

    private fun stream(
        name: String? = "Torrentio",
        title: String? = null,
        description: String? = null,
        filename: String? = null
    ): Stream = Stream(
        name = name,
        title = title,
        description = description,
        url = "https://example.com/video.mkv",
        ytId = null,
        infoHash = null,
        fileIdx = null,
        externalUrl = null,
        behaviorHints = filename?.let {
            StreamBehaviorHints(
                notWebReady = null,
                bingeGroup = null,
                countryWhitelist = null,
                proxyHeaders = null,
                filename = it
            )
        },
        addonName = "Torrentio",
        addonLogo = null
    )
}
