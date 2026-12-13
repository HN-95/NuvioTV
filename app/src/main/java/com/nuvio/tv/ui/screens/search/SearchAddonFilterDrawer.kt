@file:OptIn(ExperimentalTvMaterial3Api::class)

package com.nuvio.tv.ui.screens.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.nuvio.tv.R
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.util.dpadRepeatThrottle
import com.nuvio.tv.ui.util.isRtlLayout

private val DrawerShape = RoundedCornerShape(18.dp)
private val DrawerWidth = 372.dp
private val DrawerGlassBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xEB181B22),
        Color(0xF212151B),
        Color(0xF50E1015)
    )
)
private val DrawerGlassBorder = Color(0x36FFFFFF)
private val DrawerTopHighlight = Color(0x30FFFFFF)
private val DrawerDividerColor = Color(0x22FFFFFF)
private val DrawerCardFill = Color(0x0DFFFFFF)
private val DrawerCardBorder = Color(0x18FFFFFF)
private val DrawerPrimaryInk = Color(0xFFF6F8FC)
private val DrawerSecondaryInk = Color(0xB8E6EBF5)
private val DrawerTertiaryInk = Color(0x88D0D8E8)

private fun Modifier.searchGlassSurface(
    shape: Shape = DrawerShape
): Modifier = this
    .clip(shape)
    .background(DrawerGlassBrush)
    .border(width = 1.dp, color = DrawerGlassBorder, shape = shape)
    .drawWithContent {
        drawContent()
        val inset = 16.dp.toPx().coerceAtMost(size.width * 0.25f)
        drawLine(
            color = DrawerTopHighlight,
            start = Offset(x = inset, y = 1.dp.toPx()),
            end = Offset(x = size.width - inset, y = 1.dp.toPx()),
            strokeWidth = 0.75.dp.toPx()
        )
    }

@Composable
internal fun SearchAddonsFilterButton(
    enabledCount: Int,
    totalCount: Int,
    hasDisabledAddons: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(NuvioTheme.radii.md)
    val accentColor = NuvioTheme.colors.FocusRing
    val borderColor = when {
        isFocused -> accentColor
        hasDisabledAddons -> accentColor.copy(alpha = 0.55f)
        else -> NuvioTheme.colors.Border
    }
    val containerColor = when {
        isFocused -> NuvioTheme.colors.FocusBackground
        hasDisabledAddons -> accentColor.copy(alpha = 0.12f)
        else -> NuvioTheme.colors.BackgroundCard
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .height(NuvioTheme.spacing.huge)
            .focusRequester(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = if (isFocused) NuvioTheme.spacing.xxs else NuvioTheme.spacing.hairline,
                color = borderColor,
                shape = shape
            ),
        colors = ButtonDefaults.colors(
            containerColor = containerColor,
            contentColor = NuvioTheme.colors.TextPrimary,
            focusedContainerColor = NuvioTheme.colors.FocusBackground,
            focusedContentColor = NuvioTheme.colors.TextPrimary
        ),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        shape = ButtonDefaults.shape(shape),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = stringResource(R.string.cd_search_addons_filter),
                tint = if (hasDisabledAddons || isFocused) accentColor else NuvioTheme.colors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.search_addons_button),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = NuvioTheme.colors.TextPrimary,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (hasDisabledAddons) {
                            accentColor.copy(alpha = 0.22f)
                        } else {
                            Color(0x1CFFFFFF)
                        }
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$enabledCount/$totalCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (hasDisabledAddons) accentColor else NuvioTheme.colors.TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun SearchAddonFilterDrawer(
    visible: Boolean,
    searchableAddons: List<SearchableAddonFilter>,
    enabledToggleCount: Int,
    totalToggleCount: Int,
    hasDisabledAddons: Boolean,
    onToggleAddonType: (addonKey: String, contentType: SearchAddonContentType) -> Unit,
    onEnableAll: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRtl = isRtlLayout()
    val accentColor = NuvioTheme.colors.FocusRing
    val listState = rememberLazyListState()
    val firstItemFocusRequester = remember { FocusRequester() }
    val enableAllFocusRequester = remember { FocusRequester() }
    val doneFocusRequester = remember { FocusRequester() }

    LaunchedEffect(visible, searchableAddons.isNotEmpty()) {
        if (!visible) return@LaunchedEffect
        repeat(2) { withFrameNanos { } }
        val target = if (searchableAddons.isNotEmpty()) firstItemFocusRequester else doneFocusRequester
        runCatching { target.requestFocus() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle right-weighted scrim so live results stay visible on the left while toggling.
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(180))
        ) {
            val scrimColors = if (isRtl) {
                listOf(Color(0xCC000000), Color(0x9E000000), Color(0x28000000))
            } else {
                listOf(Color(0x28000000), Color(0x9E000000), Color(0xCC000000))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(scrimColors))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                animationSpec = tween(220),
                initialOffsetX = { width -> if (isRtl) -width else width }
            ) + fadeIn(animationSpec = tween(180)),
            exit = slideOutHorizontally(
                animationSpec = tween(180),
                targetOffsetX = { width -> if (isRtl) -width else width }
            ) + fadeOut(animationSpec = tween(150)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = 18.dp, end = 18.dp, bottom = 18.dp)
        ) {
            val focusManager = LocalFocusManager.current
            Column(
                modifier = Modifier
                    .width(DrawerWidth)
                    .fillMaxHeight()
                    .searchGlassSurface()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
                    .focusProperties {
                        onExit = { cancelFocusChange() }
                    }
                    .onKeyEvent { keyEvent ->
                        if (keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
                        // Explicitly perform Compose focus traversal inside the drawer and
                        // consume the directional key so DPAD_LEFT/UP/DOWN never bubble to
                        // MainActivity's sidebar or floating pill handler.
                        val direction = when (keyEvent.key) {
                            Key.DirectionLeft -> FocusDirection.Left
                            Key.DirectionRight -> FocusDirection.Right
                            Key.DirectionUp -> FocusDirection.Up
                            Key.DirectionDown -> FocusDirection.Down
                            else -> return@onKeyEvent false
                        }
                        focusManager.moveFocus(direction)
                        true
                    }
                    .focusGroup()
                    .dpadRepeatThrottle()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.search_addons_drawer_title).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = DrawerSecondaryInk
                    )
                    Text(
                        text = stringResource(
                            R.string.search_addons_active_count,
                            enabledToggleCount,
                            totalToggleCount
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasDisabledAddons) accentColor else DrawerSecondaryInk
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.search_addons_drawer_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = DrawerTertiaryInk
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DrawerDividerColor)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Addons list
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    itemsIndexed(
                        items = searchableAddons,
                        key = { _, addon -> addon.addonKey }
                    ) { index, addon ->
                        SearchAddonCard(
                            addon = addon,
                            accentColor = accentColor,
                            isFirstItem = index == 0,
                            firstItemFocusRequester = firstItemFocusRequester,
                            isRtl = isRtl,
                            onToggle = { contentType ->
                                onToggleAddonType(addon.addonKey, contentType)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DrawerDividerColor)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Footer actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.search_addons_saved_per_profile),
                        style = MaterialTheme.typography.labelSmall,
                        color = DrawerTertiaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasDisabledAddons) {
                            DrawerFooterButton(
                                label = stringResource(R.string.search_addons_enable_all),
                                accentColor = accentColor,
                                isPrimary = false,
                                focusRequester = enableAllFocusRequester,
                                startBlock = true,
                                endBlock = false,
                                isRtl = isRtl,
                                onClick = {
                                    // Keep focus trapped inside the drawer before this button disappears.
                                    runCatching { doneFocusRequester.requestFocus() }
                                    onEnableAll()
                                }
                            )
                        }
                        DrawerFooterButton(
                            label = stringResource(R.string.search_addons_done),
                            accentColor = accentColor,
                            isPrimary = true,
                            focusRequester = doneFocusRequester,
                            startBlock = !hasDisabledAddons,
                            endBlock = true,
                            isRtl = isRtl,
                            onClick = onDismiss
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchAddonCard(
    addon: SearchableAddonFilter,
    accentColor: Color,
    isFirstItem: Boolean,
    firstItemFocusRequester: FocusRequester,
    isRtl: Boolean,
    onToggle: (SearchAddonContentType) -> Unit
) {
    val moviesFocusRequester = remember(addon.addonKey) { FocusRequester() }
    val seriesFocusRequester = remember(addon.addonKey) { FocusRequester() }
    val allDisabled = addon.enabledToggleCount == 0
    val singleTypeHint = when {
        addon.supportsMovies && !addon.supportsSeries -> stringResource(R.string.search_addons_movies_only)
        !addon.supportsMovies && addon.supportsSeries -> stringResource(R.string.search_addons_series_only)
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DrawerCardFill)
            .border(width = 1.dp, color = DrawerCardBorder, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = addon.addonName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (allDisabled) DrawerTertiaryInk else DrawerPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (singleTypeHint != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = singleTypeHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = DrawerTertiaryInk,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (addon.supportsMovies) {
                val requester = if (isFirstItem) firstItemFocusRequester else moviesFocusRequester
                AddonContentTypeToggle(
                    label = stringResource(R.string.search_addons_toggle_movies),
                    checked = addon.moviesEnabled,
                    accentColor = accentColor,
                    focusRequester = requester,
                    leftTarget = if (isRtl) {
                        if (addon.supportsSeries) seriesFocusRequester else FocusRequester.Cancel
                    } else {
                        FocusRequester.Cancel
                    },
                    rightTarget = if (isRtl) {
                        FocusRequester.Cancel
                    } else {
                        if (addon.supportsSeries) seriesFocusRequester else FocusRequester.Cancel
                    },
                    upTarget = if (isFirstItem) FocusRequester.Cancel else FocusRequester.Default,
                    onClick = { onToggle(SearchAddonContentType.MOVIES) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (addon.supportsSeries) {
                val requester = if (isFirstItem && !addon.supportsMovies) {
                    firstItemFocusRequester
                } else {
                    seriesFocusRequester
                }
                val moviesTarget = if (isFirstItem) firstItemFocusRequester else moviesFocusRequester
                AddonContentTypeToggle(
                    label = stringResource(R.string.search_addons_toggle_series),
                    checked = addon.seriesEnabled,
                    accentColor = accentColor,
                    focusRequester = requester,
                    leftTarget = if (isRtl) {
                        FocusRequester.Cancel
                    } else {
                        if (addon.supportsMovies) moviesTarget else FocusRequester.Cancel
                    },
                    rightTarget = if (isRtl) {
                        if (addon.supportsMovies) moviesTarget else FocusRequester.Cancel
                    } else {
                        FocusRequester.Cancel
                    },
                    upTarget = if (isFirstItem) FocusRequester.Cancel else FocusRequester.Default,
                    onClick = { onToggle(SearchAddonContentType.SERIES) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AddonContentTypeToggle(
    label: String,
    checked: Boolean,
    accentColor: Color,
    focusRequester: FocusRequester,
    leftTarget: FocusRequester,
    rightTarget: FocusRequester,
    upTarget: FocusRequester = FocusRequester.Default,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(9.dp)
    val containerColor = when {
        isFocused -> Color(0x2EFFFFFF)
        checked -> accentColor.copy(alpha = 0.14f)
        else -> Color(0x0AFFFFFF)
    }
    val borderColor = when {
        isFocused -> accentColor
        checked -> accentColor.copy(alpha = 0.42f)
        else -> Color(0x24FFFFFF)
    }
    val borderWidth = if (isFocused) 1.75.dp else 1.dp

    Button(
        onClick = onClick,
        modifier = modifier
            .height(38.dp)
            .focusRequester(focusRequester)
            .focusProperties {
                left = leftTarget
                right = rightTarget
                up = upTarget
            }
            .onFocusChanged { isFocused = it.isFocused }
            .border(width = borderWidth, color = borderColor, shape = shape)
            .semantics {
                role = Role.Checkbox
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            },
        colors = ButtonDefaults.colors(
            containerColor = containerColor,
            contentColor = if (checked || isFocused) DrawerPrimaryInk else DrawerTertiaryInk,
            focusedContainerColor = Color(0x2EFFFFFF),
            focusedContentColor = DrawerPrimaryInk
        ),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        shape = ButtonDefaults.shape(shape),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (checked) accentColor else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (checked) accentColor else Color(0x55FFFFFF),
                        shape = RoundedCornerShape(5.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFF0E1015),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                color = if (checked || isFocused) DrawerPrimaryInk else DrawerTertiaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DrawerFooterButton(
    label: String,
    accentColor: Color,
    isPrimary: Boolean,
    focusRequester: FocusRequester,
    startBlock: Boolean,
    endBlock: Boolean,
    isRtl: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(9.dp)
    val bgColor = when {
        isFocused && isPrimary -> accentColor
        isFocused -> Color(0x30FFFFFF)
        isPrimary -> Color(0x24FFFFFF)
        else -> Color(0x14FFFFFF)
    }
    val textColor = when {
        isFocused && isPrimary -> Color(0xFF0E1015)
        else -> DrawerPrimaryInk
    }

    Button(
        onClick = onClick,
        modifier = Modifier
            .height(36.dp)
            .focusRequester(focusRequester)
            .focusProperties {
                down = FocusRequester.Cancel
                if (startBlock) {
                    if (isRtl) right = FocusRequester.Cancel else left = FocusRequester.Cancel
                }
                if (endBlock) {
                    if (isRtl) left = FocusRequester.Cancel else right = FocusRequester.Cancel
                }
            }
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = if (isFocused) 1.75.dp else 1.dp,
                color = if (isFocused) accentColor else Color(0x26FFFFFF),
                shape = shape
            ),
        colors = ButtonDefaults.colors(
            containerColor = bgColor,
            contentColor = textColor,
            focusedContainerColor = bgColor,
            focusedContentColor = textColor
        ),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        shape = ButtonDefaults.shape(shape),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}
