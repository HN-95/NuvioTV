package com.nuvio.tv.ui.screens.detail

import com.nuvio.tv.domain.model.ContentType
import com.nuvio.tv.domain.model.Meta
import com.nuvio.tv.domain.model.PosterShape
import com.nuvio.tv.domain.model.Video
import com.nuvio.tv.domain.model.WatchProgress
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CastVisibilityTest {

    private fun testMeta(
        type: ContentType = ContentType.MOVIE,
        videos: List<Video> = emptyList()
    ): Meta = Meta(
        id = "tt1234567",
        type = type,
        name = "Test Title",
        poster = null,
        posterShape = PosterShape.POSTER,
        background = null,
        logo = null,
        description = null,
        releaseInfo = null,
        imdbRating = null,
        genres = emptyList(),
        runtime = null,
        director = emptyList(),
        cast = emptyList(),
        videos = videos,
        country = null,
        awards = null,
        language = null,
        links = emptyList()
    )

    private fun episode(
        season: Int,
        episode: Int,
        available: Boolean? = true,
        released: String? = "2020-01-01"
    ): Video = Video(
        id = "s${season}e${episode}",
        title = "Episode $episode",
        released = released,
        thumbnail = null,
        season = season,
        episode = episode,
        overview = null,
        available = available
    )

    private fun completedProgress(season: Int, episode: Int): WatchProgress = WatchProgress(
        contentId = "tt1234567",
        contentType = "series",
        name = "Test Title",
        poster = null,
        backdrop = null,
        logo = null,
        videoId = "s${season}e${episode}",
        season = season,
        episode = episode,
        episodeTitle = "Episode $episode",
        position = 950L,
        duration = 1000L,
        lastWatched = 1L
    )

    @Test
    fun `shouldHideCast hides only when toggle enabled, title unwatched, and not revealed`() {
        assertTrue(shouldHideCast(hideUnwatchedCast = true, isTitleWatched = false, isCastRevealed = false))
        assertFalse(shouldHideCast(hideUnwatchedCast = false, isTitleWatched = false, isCastRevealed = false))
        assertFalse(shouldHideCast(hideUnwatchedCast = true, isTitleWatched = true, isCastRevealed = false))
        assertFalse(shouldHideCast(hideUnwatchedCast = true, isTitleWatched = false, isCastRevealed = true))
    }

    @Test
    fun `movie watched state follows isMovieWatched flag`() {
        val movie = testMeta(type = ContentType.MOVIE)

        assertFalse(
            isTitleFullyWatched(
                meta = movie,
                isMovieWatched = false,
                watchedEpisodes = emptySet(),
                episodeProgressMap = emptyMap()
            )
        )
        assertTrue(
            isTitleFullyWatched(
                meta = movie,
                isMovieWatched = true,
                watchedEpisodes = emptySet(),
                episodeProgressMap = emptyMap()
            )
        )
    }

    @Test
    fun `series is watched only when all watchable episodes are watched or completed`() {
        val series = testMeta(
            type = ContentType.SERIES,
            videos = listOf(
                episode(season = 0, episode = 1), // special, ignored
                episode(season = 1, episode = 1),
                episode(season = 1, episode = 2),
                episode(season = 2, episode = 1, available = false) // unavailable future season, ignored
            )
        )

        assertFalse(
            isTitleFullyWatched(
                meta = series,
                isMovieWatched = false,
                watchedEpisodes = setOf(1 to 1),
                episodeProgressMap = emptyMap()
            )
        )

        assertTrue(
            isTitleFullyWatched(
                meta = series,
                isMovieWatched = false,
                watchedEpisodes = setOf(1 to 1),
                episodeProgressMap = mapOf((1 to 2) to completedProgress(1, 2))
            )
        )
    }

    @Test
    fun `series marked watched via badge shows cast even before episode list matches`() {
        val series = testMeta(
            type = ContentType.SERIES,
            videos = listOf(
                episode(season = 1, episode = 1),
                episode(season = 1, episode = 2)
            )
        )

        assertTrue(
            isTitleFullyWatched(
                meta = series,
                isMovieWatched = false,
                watchedEpisodes = emptySet(),
                episodeProgressMap = emptyMap(),
                isSeriesWatched = true
            )
        )
    }

    @Test
    fun `series ignores unannounced TBA episodes without release date when other episodes have dates`() {
        val series = testMeta(
            type = ContentType.SERIES,
            videos = listOf(
                episode(season = 1, episode = 1, released = "2020-01-01"),
                episode(season = 1, episode = 2, released = "2020-01-08"),
                episode(season = 2, episode = 1, available = null, released = null)
            )
        )

        assertTrue(
            isTitleFullyWatched(
                meta = series,
                isMovieWatched = false,
                watchedEpisodes = setOf(1 to 1, 1 to 2),
                episodeProgressMap = emptyMap()
            )
        )
    }

    @Test
    fun `series with no episodes falls back to single-item watched state`() {
        val emptySeries = testMeta(type = ContentType.SERIES, videos = emptyList())

        assertFalse(
            isTitleFullyWatched(
                meta = emptySeries,
                isMovieWatched = false,
                watchedEpisodes = emptySet(),
                episodeProgressMap = emptyMap()
            )
        )
        assertTrue(
            isTitleFullyWatched(
                meta = emptySeries,
                isMovieWatched = true,
                watchedEpisodes = emptySet(),
                episodeProgressMap = emptyMap()
            )
        )
    }
}
