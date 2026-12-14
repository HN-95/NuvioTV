package com.nuvio.tv.ui.util

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TvViewportDensityTest {

    @Test
    fun `4K native TV viewport keeps system density untouched`() {
        val system = Density(density = 4.0f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 3840,
            viewportHeightPx = 2160
        )

        assertEquals(4.0f, resolved.density, 0.0001f)
        assertEquals(1.0f, resolved.fontScale, 0.0001f)
        assertNull(resolveTvViewportMetrics(system, resolved, 3840, 2160))
    }

    @Test
    fun `4K TV switched to 1080p with stuck 4x density scales down to preserve 960x540dp`() {
        val system = Density(density = 4.0f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 1920,
            viewportHeightPx = 1080
        )

        assertEquals(2.0f, resolved.density, 0.0001f)
        assertEquals(960f, 1920f / resolved.density, 0.01f)
        assertEquals(540f, 1080f / resolved.density, 0.01f)

        val metrics = resolveTvViewportMetrics(system, resolved, 1920, 1080)
        assertNotNull(metrics)
        assertEquals(960, metrics!!.screenWidthDp)
        assertEquals(540, metrics.screenHeightDp)
        assertEquals(540, metrics.smallestScreenWidthDp)
        assertEquals(320, metrics.densityDpi)
    }

    @Test
    fun `4K TV switched to 720p with stuck 4x density scales down to preserve 960x540dp`() {
        val system = Density(density = 4.0f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 1280,
            viewportHeightPx = 720
        )

        assertEquals(1280f / 960f, resolved.density, 0.0001f)
        assertEquals(960f, 1280f / resolved.density, 0.01f)
        assertEquals(540f, 720f / resolved.density, 0.01f)

        val metrics = resolveTvViewportMetrics(system, resolved, 1280, 720)
        assertNotNull(metrics)
        assertEquals(960, metrics!!.screenWidthDp)
        assertEquals(540, metrics.screenHeightDp)
        assertEquals(213, metrics.densityDpi)
    }

    @Test
    fun `1080p TV switched to 720p with stuck 2x density scales down to preserve 960x540dp`() {
        val system = Density(density = 2.0f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 1280,
            viewportHeightPx = 720
        )

        assertEquals(1280f / 960f, resolved.density, 0.0001f)
    }

    @Test
    fun `1080p native TV viewport keeps 2x density untouched`() {
        val system = Density(density = 2.0f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 1920,
            viewportHeightPx = 1080
        )

        assertEquals(2.0f, resolved.density, 0.0001f)
        assertNull(resolveTvViewportMetrics(system, resolved, 1920, 1080))
    }

    @Test
    fun `720p native TV viewport with tvdpi keeps system density untouched`() {
        val system = Density(density = 1.33125f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 1280,
            viewportHeightPx = 720
        )

        assertEquals(1.33125f, resolved.density, 0.0001f)
        assertNull(resolveTvViewportMetrics(system, resolved, 1280, 720))
    }

    @Test
    fun `ultrawide landscape viewport keeps system density untouched`() {
        val system = Density(density = 2.0f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 2560,
            viewportHeightPx = 1080
        )

        assertEquals(2.0f, resolved.density, 0.0001f)
        assertNull(resolveTvViewportMetrics(system, resolved, 2560, 1080))
    }

    @Test
    fun `portrait viewport does not distort density`() {
        val system = Density(density = 3.0f, fontScale = 1.0f)
        val resolved = resolveTvViewportDensity(
            systemDensity = system,
            viewportWidthPx = 1080,
            viewportHeightPx = 2400
        )

        assertEquals(3.0f, resolved.density, 0.0001f)
        assertNull(resolveTvViewportMetrics(system, resolved, 1080, 2400))
    }

    @Test
    fun `fontScale is clamped in both normal and scaled viewports`() {
        val system = Density(density = 4.0f, fontScale = 1.5f)
        val normal = resolveTvViewportDensity(system, 3840, 2160, maxFontScale = 1.15f)
        val scaled = resolveTvViewportDensity(system, 1920, 1080, maxFontScale = 1.15f)

        assertEquals(4.0f, normal.density, 0.0001f)
        assertEquals(1.15f, normal.fontScale, 0.0001f)
        assertEquals(2.0f, scaled.density, 0.0001f)
        assertEquals(1.15f, scaled.fontScale, 0.0001f)
    }

    @Test
    fun `zero viewport dimensions fall back safely to system density`() {
        val system = Density(density = 4.0f, fontScale = 1.3f)
        val resolved = resolveTvViewportDensity(system, 0, 0, maxFontScale = 1.15f)

        assertEquals(4.0f, resolved.density, 0.0001f)
        assertEquals(1.15f, resolved.fontScale, 0.0001f)
        assertNull(resolveTvViewportMetrics(system, resolved, 0, 0))
    }

    @Test
    fun `density normalization is idempotent`() {
        val system = Density(density = 4.0f, fontScale = 1.0f)
        val first = resolveTvViewportDensity(system, 1920, 1080)
        val second = resolveTvViewportDensity(first, 1920, 1080)

        assertEquals(first, second)
    }
}
