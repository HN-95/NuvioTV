package com.nuvio.tv.ui.screens.search

import android.content.Context
import com.nuvio.tv.R
import com.nuvio.tv.core.network.NetworkResult
import com.nuvio.tv.data.local.LayoutPreferenceDataStore
import com.nuvio.tv.data.local.SearchHistoryDataStore
import com.nuvio.tv.data.local.WatchedSeriesStateHolder
import com.nuvio.tv.domain.model.Addon
import com.nuvio.tv.domain.model.CatalogDescriptor
import com.nuvio.tv.domain.model.CatalogExtra
import com.nuvio.tv.domain.model.CatalogRow
import com.nuvio.tv.domain.model.ContentType
import com.nuvio.tv.domain.model.DiscoverLocation
import com.nuvio.tv.domain.model.MetaPreview
import com.nuvio.tv.domain.model.PosterShape
import com.nuvio.tv.domain.repository.AddonRepository
import com.nuvio.tv.domain.repository.CatalogRepository
import com.nuvio.tv.domain.repository.WatchProgressRepository
import com.nuvio.tv.ui.components.posteroptions.PosterOptionsController
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchAddonFilterTest {

    private val mainDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `buildSearchableAddonFilters includes only addons eligible for movie or series search`() {
        val cinemeta = addon(
            id = "cinemeta",
            name = "Cinemeta",
            baseUrl = "https://cinemeta.test",
            catalogs = listOf(
                searchableCatalog(ContentType.MOVIE, "movie_search", "Movies Search"),
                searchableCatalog(ContentType.SERIES, "series_search", "Series Search")
            )
        )
        val betterPosters = addon(
            id = "betterposters",
            name = "BetterPosters",
            baseUrl = "https://betterposters.test",
            catalogs = listOf(
                searchableCatalog(ContentType.MOVIE, "bp_movies", "BetterPosters")
            )
        )
        val tvOnly = addon(
            id = "tvdb",
            name = "TV Shows",
            baseUrl = "https://tvdb.test",
            catalogs = listOf(
                searchableCatalog(ContentType.TV, "tv_search", "TV Search")
            )
        )
        val streamOnly = addon(
            id = "torrentio",
            name = "Torrentio",
            baseUrl = "https://torrentio.test",
            catalogs = emptyList()
        )
        val nonSearchableCatalog = addon(
            id = "popular_only",
            name = "Popular Only",
            baseUrl = "https://popular.test",
            catalogs = listOf(
                CatalogDescriptor(
                    type = ContentType.MOVIE,
                    id = "popular",
                    name = "Popular",
                    extra = listOf(CatalogExtra(name = "genre"))
                )
            )
        )
        val requiredExtraCatalog = addon(
            id = "needs_genre",
            name = "Mandatory Genre",
            baseUrl = "https://genre.test",
            catalogs = listOf(
                CatalogDescriptor(
                    type = ContentType.MOVIE,
                    id = "filtered",
                    name = "Filtered",
                    extra = listOf(
                        CatalogExtra(name = "search"),
                        CatalogExtra(name = "genre", isRequired = true)
                    )
                )
            )
        )
        val channelOnly = addon(
            id = "iptv",
            name = "Channels",
            baseUrl = "https://channels.test",
            catalogs = listOf(
                searchableCatalog(ContentType.CHANNEL, "ch_search", "Channel Search")
            )
        )

        val filters = buildSearchableAddonFilters(
            addons = listOf(
                cinemeta,
                betterPosters,
                tvOnly,
                streamOnly,
                nonSearchableCatalog,
                requiredExtraCatalog,
                channelOnly
            ),
            disabledToggleKeys = emptySet()
        )

        assertEquals(listOf("Cinemeta", "BetterPosters", "TV Shows"), filters.map { it.addonName })

        assertTrue(filters[0].supportsMovies)
        assertTrue(filters[0].supportsSeries)
        assertEquals(2, filters[0].supportedToggleCount)

        assertTrue(filters[1].supportsMovies)
        assertFalse(filters[1].supportsSeries)
        assertEquals(1, filters[1].supportedToggleCount)

        assertFalse(filters[2].supportsMovies)
        assertTrue(filters[2].supportsSeries)
        assertEquals(1, filters[2].supportedToggleCount)
    }

    @Test
    fun `toggling Movies vs Series filters only that addon and content type`() = runTest {
        val cinemeta = addon(
            id = "cinemeta",
            name = "Cinemeta",
            baseUrl = "https://cinemeta.test",
            catalogs = listOf(
                searchableCatalog(ContentType.MOVIE, "movie_search", "Movies Search"),
                searchableCatalog(ContentType.SERIES, "series_search", "Series Search")
            )
        )
        val betterPosters = addon(
            id = "betterposters",
            name = "BetterPosters",
            baseUrl = "https://betterposters.test",
            catalogs = listOf(
                searchableCatalog(ContentType.MOVIE, "bp_movies", "BetterPosters")
            )
        )

        val disabledFlow = MutableStateFlow<Set<String>>(emptySet())
        val history = mockk<SearchHistoryDataStore>(relaxed = true)
        every { history.recentSearches } returns flowOf(emptyList())
        every { history.disabledSearchAddonTypes } returns disabledFlow

        val catalogRepo = RecordingCatalogRepository()
        val viewModel = newViewModel(
            addons = listOf(cinemeta, betterPosters),
            catalogRepository = catalogRepo,
            history = history
        )

        viewModel.ensureSearchableAddonsLoaded()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.searchableAddons.size)
        assertEquals(3, viewModel.uiState.value.totalSearchAddonToggles)
        assertEquals(3, viewModel.uiState.value.enabledSearchAddonToggles)
        assertFalse(viewModel.uiState.value.hasDisabledSearchAddons)

        // Initial search queries all 3 catalogs (Cinemeta Movies, Cinemeta Series, BetterPosters Movies).
        viewModel.onEvent(SearchEvent.QueryChanged("interstellar"))
        viewModel.onEvent(SearchEvent.SubmitSearch)
        advanceUntilIdle()

        assertEquals(
            setOf("cinemeta:movie", "cinemeta:series", "betterposters:movie"),
            viewModel.uiState.value.catalogRows.map { "${it.addonId}:${it.apiType}" }.toSet()
        )

        // Disable BetterPosters Movies and Cinemeta Series; only Cinemeta Movies should remain.
        catalogRepo.requestedCatalogs.clear()
        val bpKey = searchAddonKey(betterPosters.id, betterPosters.baseUrl)
        val cinemetaKey = searchAddonKey(cinemeta.id, cinemeta.baseUrl)

        viewModel.onEvent(SearchEvent.ToggleSearchAddonType(bpKey, SearchAddonContentType.MOVIES))
        viewModel.onEvent(SearchEvent.ToggleSearchAddonType(cinemetaKey, SearchAddonContentType.SERIES))
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.enabledSearchAddonToggles)
        assertTrue(viewModel.uiState.value.hasDisabledSearchAddons)
        assertEquals(
            listOf("cinemeta:movie"),
            viewModel.uiState.value.catalogRows.map { "${it.addonId}:${it.apiType}" }
        )
        assertFalse(catalogRepo.requestedCatalogs.contains("betterposters:movie"))
        coVerify {
            history.setSearchAddonTypeEnabled(
                searchAddonToggleKey(bpKey, SearchAddonContentType.MOVIES),
                false
            )
            history.setSearchAddonTypeEnabled(
                searchAddonToggleKey(cinemetaKey, SearchAddonContentType.SERIES),
                false
            )
        }

        // Disabling the last remaining toggle shows the all-disabled error and clears rows.
        viewModel.onEvent(SearchEvent.ToggleSearchAddonType(cinemetaKey, SearchAddonContentType.MOVIES))
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.enabledSearchAddonToggles)
        assertTrue(viewModel.uiState.value.catalogRows.isEmpty())
        assertEquals("ALL_DISABLED", viewModel.uiState.value.error)

        // Enable All restores all 3 search catalogs.
        viewModel.onEvent(SearchEvent.EnableAllSearchAddons)
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.enabledSearchAddonToggles)
        assertFalse(viewModel.uiState.value.hasDisabledSearchAddons)
        assertEquals(
            setOf("cinemeta:movie", "cinemeta:series", "betterposters:movie"),
            viewModel.uiState.value.catalogRows.map { "${it.addonId}:${it.apiType}" }.toSet()
        )
        coVerify { history.enableAllSearchAddons() }
    }

    private fun newViewModel(
        addons: List<Addon>,
        catalogRepository: CatalogRepository,
        history: SearchHistoryDataStore
    ): SearchViewModel {
        val addonRepo = mockk<AddonRepository>()
        every { addonRepo.getInstalledAddons() } returns flowOf(addons)

        val layoutPreferences = mockk<LayoutPreferenceDataStore>()
        every { layoutPreferences.discoverLocation } returns flowOf(DiscoverLocation.OFF)
        every { layoutPreferences.posterCardWidthDp } returns flowOf(126)
        every { layoutPreferences.posterLabelsEnabled } returns flowOf(true)
        every { layoutPreferences.catalogAddonNameEnabled } returns flowOf(true)
        every { layoutPreferences.posterCardHeightDp } returns flowOf(189)
        every { layoutPreferences.posterCardCornerRadiusDp } returns flowOf(12)
        every { layoutPreferences.catalogTypeSuffixEnabled } returns flowOf(true)
        every { layoutPreferences.hideUnreleasedContent } returns flowOf(false)

        val watchProgress = mockk<WatchProgressRepository>()
        every { watchProgress.observeWatchedMovieIds() } returns flowOf(emptySet())

        val watchedSeries = mockk<WatchedSeriesStateHolder>()
        every { watchedSeries.fullyWatchedSeriesIds } returns MutableStateFlow(emptySet())

        val context = mockk<Context>(relaxed = true)
        every { context.getString(R.string.search_error_all_addons_disabled) } returns "ALL_DISABLED"
        every { context.getString(R.string.search_error_no_catalogs) } returns "NO_CATALOGS"

        return SearchViewModel(
            addonRepository = addonRepo,
            catalogRepository = catalogRepository,
            metaRepository = mockk(relaxed = true),
            discoverSelectionDataStore = mockk(relaxed = true),
            layoutPreferenceDataStore = layoutPreferences,
            searchHistoryDataStore = history,
            watchProgressRepository = watchProgress,
            watchedSeriesStateHolder = watchedSeries,
            posterOptions = mockk<PosterOptionsController>(relaxed = true),
            serverCatalog = mockk { every { searchAddons } returns flowOf(emptyList()) },
            context = context
        )
    }

    private class RecordingCatalogRepository : CatalogRepository {
        val requestedCatalogs = mutableListOf<String>()

        override fun getCatalog(
            addonBaseUrl: String,
            addonId: String,
            addonName: String,
            catalogId: String,
            catalogName: String,
            type: String,
            skip: Int,
            skipStep: Int,
            extraArgs: Map<String, String>,
            supportsSkip: Boolean,
            posterScreen: com.nuvio.tv.core.poster.CustomPosterScreen
        ): Flow<NetworkResult<CatalogRow>> = flow {
            requestedCatalogs += "$addonId:$type"
            val query = extraArgs["search"].orEmpty()
            emit(NetworkResult.Loading)
            emit(
                NetworkResult.Success(
                    CatalogRow(
                        addonId = addonId,
                        addonName = addonName,
                        addonBaseUrl = addonBaseUrl,
                        catalogId = catalogId,
                        catalogName = catalogName,
                        type = ContentType.fromString(type),
                        rawType = type,
                        items = listOf(
                            MetaPreview(
                                id = "$addonId:$type:$query",
                                type = ContentType.fromString(type),
                                rawType = type,
                                name = "$addonName $query",
                                poster = null,
                                posterShape = PosterShape.POSTER,
                                background = null,
                                logo = null,
                                description = null,
                                releaseInfo = "2014",
                                imdbRating = null,
                                genres = emptyList()
                            )
                        )
                    )
                )
            )
        }
    }

    private fun searchableCatalog(type: ContentType, id: String, name: String): CatalogDescriptor =
        CatalogDescriptor(
            type = type,
            id = id,
            name = name,
            extra = listOf(CatalogExtra(name = "search"))
        )

    private fun addon(
        id: String,
        name: String,
        baseUrl: String,
        catalogs: List<CatalogDescriptor>
    ): Addon = Addon(
        id = id,
        name = name,
        version = "1.0.0",
        description = null,
        logo = null,
        baseUrl = baseUrl,
        catalogs = catalogs,
        types = catalogs.map { it.type }.distinct(),
        resources = emptyList()
    )
}
