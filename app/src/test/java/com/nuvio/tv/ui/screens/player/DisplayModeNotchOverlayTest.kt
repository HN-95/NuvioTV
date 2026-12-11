package com.nuvio.tv.ui.screens.player

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayModeNotchOverlayTest {

    @Test
    fun `formatResolutionTier maps standard and cropped cinema resolutions to tier labels`() {
        assertEquals("8K", formatResolutionTier(7680, 4320))
        assertEquals("4K", formatResolutionTier(3840, 2160))
        assertEquals("4K", formatResolutionTier(3840, 1600))
        assertEquals("2K", formatResolutionTier(2560, 1440))
        assertEquals("FHD", formatResolutionTier(1920, 1080))
        assertEquals("FHD", formatResolutionTier(1920, 800))
        assertEquals("HD", formatResolutionTier(1280, 720))
        assertEquals("HD", formatResolutionTier(1280, 534))
        assertEquals("SD", formatResolutionTier(720, 480))
    }

    @Test
    fun `formatNotchHz formats whole and fractional refresh rates with Hz suffix`() {
        assertEquals("60 Hz", formatNotchHz(60.0f))
        assertEquals("24 Hz", formatNotchHz(24.0f))
        assertEquals("23.976 Hz", formatNotchHz(23.976f))
        assertEquals("59.940 Hz", formatNotchHz(59.94f))
        assertEquals("120 Hz", formatNotchHz(119.999f))
    }
}
