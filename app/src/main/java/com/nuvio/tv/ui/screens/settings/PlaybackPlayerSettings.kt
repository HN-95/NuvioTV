package com.nuvio.tv.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nuvio.tv.R
import com.nuvio.tv.data.local.AutoSkipSegmentType
import com.nuvio.tv.data.local.InternalPlayerEngine
import com.nuvio.tv.data.local.PlayerPreference
import com.nuvio.tv.data.local.PlayerSettings
import com.nuvio.tv.data.local.PlayerUiStyle

@Composable
internal fun PlaybackPlayerSection(
    settings: PlayerSettings,
    releaseDecoderOnBackground: Boolean,
    onUpdate: PlaybackSettingsUpdate,
    onOpenDialog: (PlaybackDialog) -> Unit
) {
    val usesExternalPlayer = settings.playerPreference == PlayerPreference.EXTERNAL

    SettingsActionRow(
        title = stringResource(R.string.playback_default_player),
        subtitle = null,
        value = playerPreferenceLabel(settings.playerPreference),
        onClick = { onOpenDialog(PlaybackDialog.PLAYER_PREFERENCE) }
    )
    SettingsActionRow(
        title = stringResource(R.string.playback_internal_player_engine),
        subtitle = null,
        value = internalEngineLabel(settings.internalPlayerEngine),
        enabled = !usesExternalPlayer,
        onClick = { onOpenDialog(PlaybackDialog.INTERNAL_ENGINE) }
    )
    // Excludes falling back to the next source: both react to the same failure. Only the switch
    // that is off is locked, so both stay reachable if both ended up on.
    val blockedBySourceFallback = settings.streamAutoPlayFallbackActive && !settings.autoSwitchInternalPlayerOnError
    SettingsToggleRow(
        title = stringResource(R.string.playback_auto_switch_internal_player_on_error),
        subtitle = stringResource(
            if (blockedBySourceFallback) {
                R.string.playback_auto_switch_internal_player_blocked_by_fallback
            } else {
                R.string.playback_auto_switch_internal_player_on_error_sub
            }
        ),
        checked = settings.autoSwitchInternalPlayerOnError,
        onToggle = { onUpdate { setAutoSwitchInternalPlayerOnError(!settings.autoSwitchInternalPlayerOnError) } },
        enabled = !usesExternalPlayer && !blockedBySourceFallback
    )
    if (!usesExternalPlayer) {
        SettingsToggleRow(
            title = stringResource(R.string.playback_release_decoder_on_background),
            subtitle = stringResource(R.string.playback_release_decoder_on_background_sub),
            checked = releaseDecoderOnBackground,
            onToggle = { onUpdate { setReleaseDecoderOnBackground(!releaseDecoderOnBackground) } }
        )
        SettingsToggleRow(
            title = stringResource(R.string.playback_performance_optimizations),
            subtitle = stringResource(R.string.playback_performance_optimizations_sub),
            checked = settings.playbackPerformanceOptimizationsEnabled,
            onToggle = {
                onUpdate {
                    setPlaybackPerformanceOptimizationsEnabled(!settings.playbackPerformanceOptimizationsEnabled)
                }
            }
        )
    }

    if (settings.playerPreference != PlayerPreference.INTERNAL) {
        SettingsSectionLabel(text = stringResource(R.string.playback_external_player_label))
        SettingsToggleRow(
            title = stringResource(R.string.playback_external_forward_subtitles),
            subtitle = stringResource(R.string.playback_external_forward_subtitles_sub),
            checked = settings.externalPlayerForwardSubtitles,
            onToggle = { onUpdate { setExternalPlayerForwardSubtitles(!settings.externalPlayerForwardSubtitles) } }
        )
        SettingsToggleRow(
            title = stringResource(R.string.playback_external_send_skip_segments),
            subtitle = stringResource(R.string.playback_external_send_skip_segments_sub),
            checked = settings.externalPlayerSendSkipSegments,
            onToggle = { onUpdate { setExternalPlayerSendSkipSegments(!settings.externalPlayerSendSkipSegments) } }
        )
    }
}

@Composable
internal fun PlaybackSkipSegmentsSection(
    settings: PlayerSettings,
    onUpdate: PlaybackSettingsUpdate
) {
    val internalPlayer = settings.playerPreference != PlayerPreference.EXTERNAL
    val autoSkipEnabled = internalPlayer && settings.skipIntroEnabled

    SettingsToggleRow(
        title = stringResource(R.string.playback_skip_intro),
        subtitle = stringResource(R.string.playback_skip_intro_sub),
        checked = settings.skipIntroEnabled,
        onToggle = { onUpdate { setSkipIntroEnabled(!settings.skipIntroEnabled) } },
        enabled = internalPlayer
    )

    if (settings.skipIntroEnabled) {
        SettingsSectionLabel(
            text = stringResource(R.string.playback_skip_buttons),
            description = stringResource(R.string.playback_skip_buttons_sub)
        )
        SkipButtonToggle(
            segment = AutoSkipSegmentType.INTRO,
            title = stringResource(R.string.skip_button_intro),
            subtitle = stringResource(R.string.skip_button_intro_sub),
            settings = settings,
            enabled = autoSkipEnabled,
            onUpdate = onUpdate
        )
        SkipButtonToggle(
            segment = AutoSkipSegmentType.RECAP,
            title = stringResource(R.string.skip_button_recap),
            subtitle = stringResource(R.string.skip_button_recap_sub),
            settings = settings,
            enabled = autoSkipEnabled,
            onUpdate = onUpdate
        )
        SkipButtonToggle(
            segment = AutoSkipSegmentType.OUTRO,
            title = stringResource(R.string.skip_button_outro),
            subtitle = stringResource(R.string.skip_button_outro_sub),
            settings = settings,
            enabled = autoSkipEnabled,
            onUpdate = onUpdate
        )
        SkipButtonToggle(
            segment = AutoSkipSegmentType.MOVIE_CREDITS,
            title = stringResource(R.string.skip_button_movie_credits),
            subtitle = stringResource(R.string.skip_button_movie_credits_sub),
            settings = settings,
            enabled = autoSkipEnabled,
            onUpdate = onUpdate
        )
    }

    SettingsSectionLabel(
        text = stringResource(R.string.playback_auto_skip_segments),
        description = stringResource(R.string.playback_auto_skip_segments_sub)
    )
    AutoSkipToggle(
        segment = AutoSkipSegmentType.INTRO,
        title = stringResource(R.string.auto_skip_intro),
        subtitle = stringResource(R.string.auto_skip_intro_sub),
        settings = settings,
        enabled = autoSkipEnabled,
        onUpdate = onUpdate
    )
    AutoSkipToggle(
        segment = AutoSkipSegmentType.RECAP,
        title = stringResource(R.string.auto_skip_recap),
        subtitle = stringResource(R.string.auto_skip_recap_sub),
        settings = settings,
        enabled = autoSkipEnabled,
        onUpdate = onUpdate
    )
    AutoSkipToggle(
        segment = AutoSkipSegmentType.OUTRO,
        title = stringResource(R.string.auto_skip_outro),
        subtitle = stringResource(R.string.auto_skip_outro_sub),
        settings = settings,
        enabled = autoSkipEnabled,
        onUpdate = onUpdate
    )
    AutoSkipToggle(
        segment = AutoSkipSegmentType.MOVIE_CREDITS,
        title = stringResource(R.string.auto_skip_movie_credits),
        subtitle = stringResource(R.string.auto_skip_movie_credits_sub),
        settings = settings,
        enabled = autoSkipEnabled,
        onUpdate = onUpdate
    )
}

@Composable
private fun SkipButtonToggle(
    segment: AutoSkipSegmentType,
    title: String,
    subtitle: String,
    settings: PlayerSettings,
    enabled: Boolean,
    onUpdate: PlaybackSettingsUpdate
) {
    val checked = segment in settings.skipButtonSegmentTypes
    SettingsToggleRow(
        title = title,
        subtitle = subtitle,
        checked = checked,
        onToggle = { onUpdate { setSkipButtonSegmentTypeEnabled(segment, !checked) } },
        enabled = enabled
    )
}

@Composable
private fun AutoSkipToggle(
    segment: AutoSkipSegmentType,
    title: String,
    subtitle: String,
    settings: PlayerSettings,
    enabled: Boolean,
    onUpdate: PlaybackSettingsUpdate
) {
    val checked = segment in settings.autoSkipSegmentTypes
    SettingsToggleRow(
        title = title,
        subtitle = subtitle,
        checked = checked,
        onToggle = { onUpdate { setAutoSkipSegmentTypeEnabled(segment, !checked) } },
        enabled = enabled
    )
}

@Composable
internal fun PlaybackPlayerInterfaceSection(
    settings: PlayerSettings,
    onUpdate: PlaybackSettingsUpdate,
    onOpenDialog: (PlaybackDialog) -> Unit
) {
    val internalPlayer = settings.playerPreference != PlayerPreference.EXTERNAL

    SettingsActionRow(
        title = stringResource(R.string.playback_player_ui_style),
        subtitle = stringResource(R.string.playback_player_ui_style_sub),
        value = playerUiStyleLabel(settings.playerUiStyle),
        enabled = internalPlayer,
        onClick = { onOpenDialog(PlaybackDialog.PLAYER_UI_STYLE) }
    )
    SettingsToggleRow(
        title = stringResource(R.string.playback_loading_overlay),
        subtitle = stringResource(R.string.playback_loading_overlay_sub),
        checked = settings.loadingOverlayEnabled,
        onToggle = { onUpdate { setLoadingOverlayEnabled(!settings.loadingOverlayEnabled) } },
        enabled = internalPlayer
    )
    SettingsToggleRow(
        title = stringResource(R.string.playback_show_loading_status),
        subtitle = stringResource(R.string.playback_show_loading_status_sub),
        checked = settings.showPlayerLoadingStatus,
        onToggle = { onUpdate { setShowPlayerLoadingStatus(!settings.showPlayerLoadingStatus) } }
    )
    SettingsToggleRow(
        title = stringResource(R.string.playback_pause_overlay),
        subtitle = stringResource(R.string.playback_pause_overlay_sub),
        checked = settings.pauseOverlayEnabled,
        onToggle = { onUpdate { setPauseOverlayEnabled(!settings.pauseOverlayEnabled) } },
        enabled = internalPlayer
    )
    SettingsToggleRow(
        title = stringResource(R.string.playback_osd_clock),
        subtitle = stringResource(R.string.playback_show_clock_sub),
        checked = settings.osdClockEnabled,
        onToggle = { onUpdate { setOsdClockEnabled(!settings.osdClockEnabled) } },
        enabled = internalPlayer
    )
    SettingsToggleRow(
        title = stringResource(R.string.playback_parental_guide),
        subtitle = stringResource(R.string.playback_parental_guide_sub),
        checked = settings.parentalGuideEnabled,
        onToggle = { onUpdate { setParentalGuideEnabled(!settings.parentalGuideEnabled) } },
        enabled = internalPlayer
    )
    // Chapters work on both engines.
    SettingsToggleRow(
        title = stringResource(R.string.playback_exo_chapters_title),
        subtitle = stringResource(R.string.playback_exo_chapters_sub),
        checked = settings.exoChaptersEnabled,
        onToggle = { onUpdate { setExoChaptersEnabled(!settings.exoChaptersEnabled) } },
        enabled = internalPlayer
    )
    SettingsToggleRow(
        title = stringResource(R.string.playback_chapter_title_title),
        subtitle = stringResource(R.string.playback_chapter_title_sub),
        checked = settings.chapterTitleEnabled,
        onToggle = { onUpdate { setChapterTitleEnabled(!settings.chapterTitleEnabled) } },
        enabled = internalPlayer && settings.exoChaptersEnabled
    )
}

@Composable
private fun playerPreferenceLabel(preference: PlayerPreference): String = when (preference) {
    PlayerPreference.INTERNAL -> stringResource(R.string.playback_player_internal)
    PlayerPreference.EXTERNAL -> stringResource(R.string.playback_player_external)
    PlayerPreference.ASK_EVERY_TIME -> stringResource(R.string.playback_player_ask)
}

@Composable
private fun internalEngineLabel(engine: InternalPlayerEngine): String = when (engine) {
    InternalPlayerEngine.EXOPLAYER -> stringResource(R.string.playback_engine_exoplayer)
    InternalPlayerEngine.MVP_PLAYER -> stringResource(R.string.playback_engine_mvplayer)
    InternalPlayerEngine.AUTO -> stringResource(R.string.playback_player_auto)
}

@Composable
internal fun PlayerPreferenceDialog(
    currentPreference: PlayerPreference,
    onPreferenceSelected: (PlayerPreference) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        SettingsPickerOption(PlayerPreference.INTERNAL, stringResource(R.string.playback_player_internal), stringResource(R.string.playback_player_internal_desc)),
        SettingsPickerOption(PlayerPreference.EXTERNAL, stringResource(R.string.playback_player_external), stringResource(R.string.playback_player_external_desc)),
        SettingsPickerOption(PlayerPreference.ASK_EVERY_TIME, stringResource(R.string.playback_player_ask), stringResource(R.string.playback_player_ask_desc))
    )

    SettingsSingleChoiceDialog(
        title = stringResource(R.string.playback_default_player),
        options = options,
        selectedValue = currentPreference,
        onOptionSelected = onPreferenceSelected,
        onDismiss = onDismiss,
        width = 420.dp,
        maxHeight = 320.dp
    )
}

@Composable
internal fun InternalPlayerEngineDialog(
    currentEngine: InternalPlayerEngine,
    onEngineSelected: (InternalPlayerEngine) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        SettingsPickerOption(
            InternalPlayerEngine.EXOPLAYER,
            stringResource(R.string.playback_engine_exoplayer),
            stringResource(R.string.playback_engine_exoplayer_desc)
        ),
        SettingsPickerOption(
            InternalPlayerEngine.MVP_PLAYER,
            stringResource(R.string.playback_engine_mvplayer),
            stringResource(R.string.playback_engine_mvplayer_desc)
        ),
        SettingsPickerOption(
            InternalPlayerEngine.AUTO,
            stringResource(R.string.playback_player_auto),
            stringResource(R.string.playback_player_auto_desc)
        )
    )

    SettingsSingleChoiceDialog(
        title = stringResource(R.string.playback_internal_player_engine),
        options = options,
        selectedValue = currentEngine,
        onOptionSelected = onEngineSelected,
        onDismiss = onDismiss,
        width = 420.dp,
        maxHeight = 320.dp
    )
}

@Composable
private fun playerUiStyleLabel(style: PlayerUiStyle): String = when (style) {
    PlayerUiStyle.OFFICIAL -> stringResource(R.string.playback_player_ui_style_official)
    PlayerUiStyle.COMPACT -> stringResource(R.string.playback_player_ui_style_compact)
    PlayerUiStyle.MINIMALIST -> stringResource(R.string.playback_player_ui_style_minimalist)
}

@Composable
internal fun PlayerUiStyleDialog(
    currentStyle: PlayerUiStyle,
    onStyleSelected: (PlayerUiStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        SettingsPickerOption(
            PlayerUiStyle.OFFICIAL,
            stringResource(R.string.playback_player_ui_style_official),
            stringResource(R.string.playback_player_ui_style_official_desc)
        ),
        SettingsPickerOption(
            PlayerUiStyle.COMPACT,
            stringResource(R.string.playback_player_ui_style_compact),
            stringResource(R.string.playback_player_ui_style_compact_desc)
        ),
        SettingsPickerOption(
            PlayerUiStyle.MINIMALIST,
            stringResource(R.string.playback_player_ui_style_minimalist),
            stringResource(R.string.playback_player_ui_style_minimalist_desc)
        )
    )

    SettingsSingleChoiceDialog(
        title = stringResource(R.string.playback_player_ui_style),
        options = options,
        selectedValue = currentStyle,
        onOptionSelected = onStyleSelected,
        onDismiss = onDismiss,
        width = 460.dp,
        maxHeight = 360.dp
    )
}
