package com.nuvio.tv.domain.model

enum class DetailMediaBadgeStyle {
    OUTLINED,
    PREMIUM_MARKS,
    FROSTED_GLASS,
    UNIFIED_CAPSULE
}

enum class DetailMediaBadgePosition {
    TOP_DIRECTOR,
    BOTTOM_METADATA
}

enum class DetailAudioCapabilityMode {
    HARDWARE_OUTPUT,
    HARDWARE_AND_SOFTWARE
}

enum class DetailResolutionBadge(
    val compactLabel: String,
    val expandedLabel: String
) {
    UHD_4K("4K", "4K UHD"),
    QHD_1440P("1440p", "1440p"),
    FHD_1080P("FHD", "1080p FHD"),
    HD_720P("720p", "720p"),
    SD("SD", "SD")
}

enum class DetailDynamicRangeBadge(
    val shortLabel: String,
    val fullLabel: String
) {
    DOLBY_VISION("VISION", "Dolby Vision"),
    HDR10_PLUS("HDR10+", "HDR10+"),
    HDR10("HDR10", "HDR10"),
    HLG("HLG", "HLG"),
    SDR("SDR", "SDR")
}

enum class DetailAudioCodecBadge(
    val label: String,
    val usesDolbyMark: Boolean = false
) {
    ATMOS("ATMOS", usesDolbyMark = true),
    DTS_X("DTS:X"),
    TRUEHD("TRUEHD"),
    DTS_HD_MA("DTS-HD MA"),
    DTS_HD("DTS-HD"),
    EAC3("EAC3"),
    DTS("DTS"),
    AC3("AC3"),
    FLAC("FLAC"),
    PCM("PCM"),
    OPUS("OPUS"),
    AAC("AAC")
}

data class DetailAudioFormatBadge(
    val codec: DetailAudioCodecBadge? = null,
    val channels: String? = null
) {
    val label: String
        get() = when {
            codec != null && !channels.isNullOrBlank() -> "${codec.label} - $channels"
            codec != null -> codec.label
            !channels.isNullOrBlank() -> channels
            else -> ""
        }

    val usesDolbyMark: Boolean
        get() = codec?.usesDolbyMark == true
}

data class DetailMediaFormatBadges(
    val resolution: DetailResolutionBadge? = null,
    val dynamicRange: DetailDynamicRangeBadge? = null,
    val audio: DetailAudioFormatBadge? = null
) {
    val isNotEmpty: Boolean
        get() = resolution != null || dynamicRange != null || audio != null
}
