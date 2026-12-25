package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.AddonStreams
import com.nuvio.tv.domain.model.Stream
import java.util.Locale

/**
 * Excludes stream links originating from untrusted release groups — specifically groups known for
 * altering the original video (watermarks, hardcoded ads/subtitles, fake HDR/DV/upscales,
 * re-tagging, or tampering) or heavily compressing/micro-encoding releases.
 *
 * The list is curated from TRaSH Guides LQ / Bad Dual lists and common micro-encode/tampering
 * groups seen across Stremio, debrid, and Usenet sources, while keeping all reputable release
 * groups untouched.
 */
object UntrustedReleaseGroupFilter {

    /**
     * Groups known for altering original video/audio (hardcoded betting watermarks/ads, hardcoded
     * subtitles, fake HDR/DV/upscales, re-tagging, or TRaSH Guides LQ tampering).
     */
    private val ALTERED_AND_LQ_GROUPS = listOf(
        "1XBET",
        "4K4U",
        "AROMA",
        "Bandi",
        "BiTOR",
        "C4K",
        "d3g",
        "DDR",
        "DepraveD",
        "FGT",
        "GPTHD",
        "HDHub4u",
        "HDMoviesHub",
        "HDSector",
        "HDTime",
        "iHYT",
        "JFF",
        "KORSUB",
        "MoviesMod",
        "PRODJi",
        "SANTi",
        "SLOT",
        "TEKNO3D",
        "Telly",
        "VeGamovies",
        "Will1869",
        "WorldFree4u"
    )

    /**
     * Groups known for heavy destructive compression / micro-encoding.
     */
    private val COMPRESSED_AND_MICRO_GROUPS = listOf(
        "aXXo",
        "AFG",
        "AN0NYM0US",
        "anoXmous",
        "ASW",
        "BONE",
        "BRSHNKV",
        "Cleo",
        "CM8",
        "dAV1nci",
        "DKB",
        "EDGE2020",
        "EMBER",
        "ETRG",
        "EVO",
        "EZTV",
        "FENiX",
        "FreetheFish",
        "GalaxyRG",
        "GalaxyTV",
        "Ganool",
        "GHOSTS",
        "HEVCBay",
        "ION10",
        "Joy",
        "Judas",
        "KiNGDOM",
        "LAMA",
        "MeGusta",
        "MgB",
        "mHD",
        "MINX",
        "MkvCage",
        "MKVHub",
        "MkvKing",
        "mSD",
        "NeoNoir",
        "nHD",
        "NhaNc3",
        "nSD",
        "OFT",
        "Pahe",
        "PSA",
        "QxR",
        "RARBG",
        "RBG",
        "RMTeam",
        "RZeroX",
        "ShAaNiG",
        "Silence",
        "STUTTERSHIT",
        "SWTYBLZ",
        "TAoE",
        "TGx",
        "Tigole",
        "TSP",
        "TSPxL",
        "UTR",
        "VPPV",
        "VXT",
        "Vyndros",
        "x0r",
        "YIFY",
        "YTS",
        "Zeus"
    )

    /**
     * Groups known for bad dual-audio / re-encoded foreign dubs (TRaSH Guides Bad Dual Groups).
     */
    private val BAD_DUAL_GROUPS = listOf(
        "alfaHD",
        "BAT",
        "BDP",
        "BTT",
        "C0P",
        "CrEwSaDe",
        "DTR",
        "HDMaNiAcS",
        "LAZY",
        "LCHD",
        "PbK",
        "PiR8",
        "RiPRG",
        "SPDVD",
        "SUNSCREEN",
        "UNiT3D",
        "W4F",
        "XLF",
        "ZMachine"
    )

    /** Canonical list of untrusted release groups (111 groups). */
    val UNTRUSTED_RELEASE_GROUPS: Set<String> = linkedSetOf<String>().apply {
        addAll(ALTERED_AND_LQ_GROUPS)
        addAll(COMPRESSED_AND_MICRO_GROUPS)
        addAll(BAD_DUAL_GROUPS)
    }

    /** Exact number of canonical untrusted release groups removed by this filter. */
    val UNTRUSTED_RELEASE_GROUP_COUNT: Int = UNTRUSTED_RELEASE_GROUPS.size

    private val CANONICAL_BY_KEY: Map<String, String> = UNTRUSTED_RELEASE_GROUPS.associateBy {
        normalizeGroupKey(it)
    }

    /** Common domain, codec, and branding aliases mapped to their canonical untrusted group. */
    private val ALIAS_TO_CANONICAL: Map<String, String> = mapOf(
        "yts.mx" to "YTS",
        "yts.lt" to "YTS",
        "yts.ag" to "YTS",
        "yts.am" to "YTS",
        "yts.rs" to "YTS",
        "yts.bz" to "YTS",
        "ytsmx" to "YTS",
        "ytslt" to "YTS",
        "ytsag" to "YTS",
        "ytsam" to "YTS",
        "galaxyrg265" to "GalaxyRG",
        "ion265" to "ION10",
        "torrentgalaxy" to "TGx",
        "tgx.rs" to "TGx",
        "tgx.bz" to "TGx",
        "rarbg.to" to "RARBG",
        "rarbg.com" to "RARBG",
        "bone-rg" to "BONE",
        "bonerg" to "BONE",
        "psarips" to "PSA",
        "psa-rips" to "PSA",
        "pahe.in" to "Pahe",
        "pahe.ph" to "Pahe",
        "pahe.li" to "Pahe",
        "pahe.me" to "Pahe",
        "mkvcage.ws" to "MkvCage",
        "mkvcage.com" to "MkvCage",
        "mkvking.com" to "MkvKing",
        "moviesmod.org" to "MoviesMod",
        "moviesmod.in" to "MoviesMod",
        "moviesmod.net" to "MoviesMod",
        "vegamovies.nl" to "VeGamovies",
        "hdhub4u.tv" to "HDHub4u",
        "1xbet.com" to "1XBET",
        "1xbet.in" to "1XBET",
        "worldfree4u.lol" to "WorldFree4u",
        "worldfree4u.trade" to "WorldFree4u",
        "joybell" to "Joy",
        "megusta.x265" to "MeGusta",
        "vyndros.x265" to "Vyndros",
        "qxr.x265" to "QxR",
        "tigole.x265" to "Tigole"
    ).mapKeys { normalizeGroupKey(it.key) }

    /**
     * Unambiguous group/domain tokens that are safe to match anywhere inside a release-name line
     * (never ordinary movie title words).
     */
    private val UNAMBIGUOUS_INLINE_SIGNATURES: List<Pair<Regex, String>> = listOf(
        "yts\\.mx" to "YTS",
        "yts\\.lt" to "YTS",
        "yts\\.ag" to "YTS",
        "yts\\.am" to "YTS",
        "yts\\.rs" to "YTS",
        "yts\\.bz" to "YTS",
        "ytsmx" to "YTS",
        "yify" to "YIFY",
        "1xbet(?:\\.com|\\.in)?" to "1XBET",
        "korsub" to "KORSUB",
        "tekno3d" to "TEKNO3D",
        "galaxyrg(?:265)?" to "GalaxyRG",
        "galaxytv" to "GalaxyTV",
        "mkvcage(?:\\.ws|\\.com)?" to "MkvCage",
        "mkvking(?:\\.com)?" to "MkvKing",
        "mkvhub" to "MKVHub",
        "hdhub4u(?:\\.tv)?" to "HDHub4u",
        "hdmovieshub" to "HDMoviesHub",
        "hdsector" to "HDSector",
        "moviesmod(?:\\.org|\\.in|\\.net)?" to "MoviesMod",
        "vegamovies(?:\\.nl)?" to "VeGamovies",
        "worldfree4u(?:\\.lol|\\.trade)?" to "WorldFree4u",
        "psarips" to "PSA",
        "psa-rips" to "PSA",
        "pahe\\.(?:in|ph|li|me)" to "Pahe",
        "shaanig" to "ShAaNiG",
        "anoxmous" to "anoXmous",
        "an0nym0us" to "AN0NYM0US",
        "stuttershit" to "STUTTERSHIT",
        "will1869" to "Will1869",
        "freethefish" to "FreetheFish",
        "dav1nci" to "dAV1nci",
        "edge2020" to "EDGE2020",
        "neonoir" to "NeoNoir",
        "swtyblz" to "SWTYBLZ",
        "megusta" to "MeGusta",
        "hevcbay" to "HEVCBay",
        "bone-rg" to "BONE",
        "ion10" to "ION10",
        "ion265" to "ION10",
        "rarbg(?:\\.to|\\.com)?" to "RARBG"
    ).map { (pattern, canonical) ->
        Regex("(?i)(?:^|[^a-z0-9])(?:$pattern)(?:$|[^a-z0-9])") to canonical
    }

    private val EXPLICIT_GROUP_MARKER = Regex(
        "(?i)(?:🏷️?|release\\s*group\\s*:|group\\s*:)\\s*([a-z0-9][a-z0-9._-]{0,31})"
    )
    private val RELEASE_LINE_SIGNAL = Regex(
        "(?i)(?:(?<![a-z0-9])(?:2160p|1080p|720p|576p|480p|4k|uhd|remux|blu[ ._-]?ray|bdrip|brrip|" +
            "web[ ._-]?dl|web[ ._-]?rip|hdrip|dvdrip|hdtv|hdcam|camrip|telesync|x264|x265|h[ ._-]?264|" +
            "h[ ._-]?265|hevc|av1|xvid|divx|aac|ac3|eac3|ddp|dts|truehd|atmos|10bit|10-bit|" +
            "s[0-9]{1,2}[ ._-]?e[0-9]{1,3})(?![a-z0-9])|\\.(?:mkv|mp4|avi|m2ts|ts|nzb)(?:$|[^a-z0-9]))"
    )
    private val TRACKER_ONLY_MARKERS = listOf("⚙️", "👤", "💾")
    private val VIDEO_EXTENSION = Regex("(?i)\\.(?:mkv|mp4|avi|m2ts|ts|nzb)$")
    private val LEADING_BRACKET_TAG = Regex("^\\[([^]]{1,32})]")
    private val TRAILING_ENCLOSED_TAG = Regex("\\s*[\\[(]([^\\])]{1,32})[\\])]\\s*$")

    fun resolveCanonicalGroup(candidate: String?): String? {
        val normalized = normalizeGroupKey(candidate ?: return null)
        if (normalized.isEmpty()) return null
        return CANONICAL_BY_KEY[normalized] ?: ALIAS_TO_CANONICAL[normalized]
    }

    fun matchedCanonicalGroup(stream: Stream): String? {
        // 1. Structured parsed group from client-side debrid/usenet resolution.
        resolveCanonicalGroup(stream.clientResolve?.stream?.raw?.parsed?.group)?.let { return it }

        // 2. Direct filenames (always release-structured).
        matchFromReleaseText(stream.behaviorHints?.filename, requireReleaseSignal = false)?.let { return it }
        matchFromReleaseText(stream.clientResolve?.filename, requireReleaseSignal = false)?.let { return it }

        // 3. Stream text fields, evaluated line-by-line so tracker/indexer icons (e.g. "⚙️ TorrentGalaxy")
        //    never trigger false positives on clean releases.
        val textFields = listOf(stream.title, stream.description, stream.name)
        for (field in textFields) {
            if (field.isNullOrBlank()) continue
            val lines = field.lineSequence()
            for (rawLine in lines) {
                val line = rawLine.trim()
                if (line.isEmpty()) continue

                // Explicit release group labels (e.g., "🏷️ YTS", "Group: GalaxyRG") are always trusted.
                EXPLICIT_GROUP_MARKER.findAll(line).forEach { match ->
                    resolveCanonicalGroup(match.groupValues[1])?.let { return it }
                }

                // Skip pure tracker/size/seeders metadata lines (e.g., "👤 140 💾 18 GB ⚙️ TorrentGalaxy")
                // unless the line itself looks like a release name.
                if (TRACKER_ONLY_MARKERS.any { line.contains(it) } && !RELEASE_LINE_SIGNAL.containsMatchIn(line)) {
                    continue
                }

                matchFromReleaseText(line, requireReleaseSignal = true)?.let { return it }
            }
        }
        return null
    }

    fun isUntrusted(stream: Stream): Boolean = matchedCanonicalGroup(stream) != null

    fun filterGroups(groups: List<AddonStreams>): List<AddonStreams> {
        if (groups.isEmpty()) return groups
        return groups.mapNotNull { group ->
            val kept = group.streams.filterNot(::isUntrusted)
            if (kept.isEmpty()) null else group.copy(streams = kept)
        }
    }

    private fun matchFromReleaseText(raw: String?, requireReleaseSignal: Boolean): String? {
        val text = raw?.trim()?.take(2048)?.takeIf { it.isNotEmpty() } ?: return null
        if (requireReleaseSignal && !RELEASE_LINE_SIGNAL.containsMatchIn(text)) {
            return null
        }

        // Direct trailing group parsed by ReleaseNameValues (handles repost suffixes & [TGx] stripping).
        resolveCanonicalGroup(ReleaseNameValues.releaseGroup(text))?.let { return it }

        // Strip file extension and inspect leading [GROUP] and trailing [GROUP]/(GROUP) tags.
        var working = VIDEO_EXTENSION.replace(text, "").trim()

        LEADING_BRACKET_TAG.find(working)?.groupValues?.getOrNull(1)?.let { tag ->
            resolveCanonicalGroup(tag)?.let { return it }
        }

        // Peel trailing enclosed tags like "[TGx]", "(QxR)", "[YTS.MX]" and also re-check the
        // preceding "-GROUP" (e.g. "...x265-Tigole (QxR)" -> checks QxR and Tigole).
        var peeled = 0
        while (peeled < 3) {
            val match = TRAILING_ENCLOSED_TAG.find(working) ?: break
            val inner = match.groupValues[1].trim()
            resolveCanonicalGroup(inner)?.let { return it }
            working = working.substring(0, match.range.first).trimEnd(' ', '-', '.', '_')
            resolveCanonicalGroup(ReleaseNameValues.releaseGroup(working))?.let { return it }
            peeled++
        }

        // Fallback: unambiguous inline domain/group signatures (e.g., YTS.MX, 1XBET, TEKNO3D, KORSUB).
        for ((regex, canonical) in UNAMBIGUOUS_INLINE_SIGNATURES) {
            if (regex.containsMatchIn(text)) {
                return canonical
            }
        }

        return null
    }

    private fun normalizeGroupKey(raw: String): String {
        return raw.trim()
            .trim('[', ']', '(', ')', '{', '}', '-', '_', '.', ' ')
            .lowercase(Locale.ROOT)
    }
}
