package com.nuvio.tv.ui.screens.search

import androidx.compose.runtime.Immutable
import com.nuvio.tv.domain.model.Addon
import com.nuvio.tv.domain.model.CatalogRow
import com.nuvio.tv.domain.model.DiscoverLocation
import com.nuvio.tv.domain.model.MetaPreview

internal const val MIN_SEARCH_QUERY_LENGTH = 2

internal fun submittedSearchQuery(rawQuery: String): String =
    rawQuery.trim().takeIf { it.length >= MIN_SEARCH_QUERY_LENGTH }.orEmpty()

internal fun shouldShowDiscoverInSearch(
    discoverLocation: DiscoverLocation,
    query: String,
    submittedQuery: String
): Boolean =
    discoverLocation == DiscoverLocation.IN_SEARCH &&
        query.trim().length < MIN_SEARCH_QUERY_LENGTH &&
        submittedQuery.isBlank()

enum class SearchAddonContentType(val storageKey: String) {
    MOVIES("movies"),
    SERIES("series")
}

internal fun searchAddonKey(addonId: String, addonBaseUrl: String): String =
    "${addonId.trim()}|${addonBaseUrl.trim().trimEnd('/')}"

internal fun searchAddonToggleKey(addonKey: String, contentType: SearchAddonContentType): String =
    "$addonKey|${contentType.storageKey}"

@Immutable
data class SearchableAddonFilter(
    val addonKey: String,
    val addonId: String,
    val addonName: String,
    val addonBaseUrl: String,
    val supportsMovies: Boolean,
    val supportsSeries: Boolean,
    val moviesEnabled: Boolean,
    val seriesEnabled: Boolean
) {
    val supportedToggleCount: Int
        get() = (if (supportsMovies) 1 else 0) + (if (supportsSeries) 1 else 0)

    val enabledToggleCount: Int
        get() = (if (supportsMovies && moviesEnabled) 1 else 0) +
            (if (supportsSeries && seriesEnabled) 1 else 0)
}

@Immutable
data class SearchUiState(
    val query: String = "",
    val submittedQuery: String = "",
    val isSearching: Boolean = false,
    val error: String? = null,
    val catalogRows: List<CatalogRow> = emptyList(),
    val installedAddons: List<Addon> = emptyList(),
    val searchableAddons: List<SearchableAddonFilter> = emptyList(),
    val discoverLocation: DiscoverLocation = DiscoverLocation.IN_SEARCH,
    val discoverInitialized: Boolean = false,
    val discoverLoading: Boolean = false,
    val discoverLoadingMore: Boolean = false,
    val discoverCatalogs: List<DiscoverCatalog> = emptyList(),
    val selectedDiscoverType: String = "movie",
    val selectedDiscoverCatalogKey: String? = null,
    val selectedDiscoverGenre: String? = null,
    val discoverResults: List<MetaPreview> = emptyList(),
    val pendingDiscoverResults: List<MetaPreview> = emptyList(),
    val discoverHasMore: Boolean = true,
    val discoverNextSkip: Int = 0,
    val posterLabelsEnabled: Boolean = true,
    val catalogAddonNameEnabled: Boolean = true,
    val catalogTypeSuffixEnabled: Boolean = true,
    val posterCardWidthDp: Int = 126,
    val posterCardHeightDp: Int = 189,
    val posterCardCornerRadiusDp: Int = 12,
    val recentSearches: List<String> = emptyList(),
    val suggestions: List<String> = emptyList()
) {
    val totalSearchAddonToggles: Int
        get() = searchableAddons.sumOf { it.supportedToggleCount }

    val enabledSearchAddonToggles: Int
        get() = searchableAddons.sumOf { it.enabledToggleCount }

    val hasDisabledSearchAddons: Boolean
        get() = enabledSearchAddonToggles < totalSearchAddonToggles
}

@Immutable
data class DiscoverCatalog(
    val key: String,
    val addonId: String,
    val addonName: String,
    val addonBaseUrl: String,
    val catalogId: String,
    val catalogName: String,
    val type: String,
    val genres: List<String>,
    val supportsSkip: Boolean,
    val skipStep: Int
)
