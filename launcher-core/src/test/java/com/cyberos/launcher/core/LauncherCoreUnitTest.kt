package com.cyberos.launcher.core

import com.cyberos.launcher.core.apps.AppRepository
import com.cyberos.launcher.core.device.DeviceMetricsProvider
import com.cyberos.launcher.core.model.AppCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherCoreUnitTest {

    @Test
    fun classifyApp_detectsCommunication() {
        val cat = AppRepository.classifyApp("com.whatsapp", "WhatsApp", -1, false)
        assertEquals(AppCategory.COMMUNICATION, cat)
    }

    @Test
    fun classifyApp_detectsMedia() {
        val cat = AppRepository.classifyApp("com.spotify.music", "Spotify", -1, false)
        assertEquals(AppCategory.MEDIA, cat)
    }

    @Test
    fun classifyApp_detectsTools() {
        val cat = AppRepository.classifyApp("com.google.android.calculator", "Calculator", -1, false)
        assertEquals(AppCategory.TOOLS, cat)
    }

    @Test
    fun formatBytes_formatsGigabytesAndMegabytes() {
        assertEquals("4.0 GB", DeviceMetricsProvider.formatBytes(4L * 1024L * 1024L * 1024L))
        assertEquals("512 MB", DeviceMetricsProvider.formatBytes(512L * 1024L * 1024L))
    }

    @Test
    fun formatUptime_formatsCorrectly() {
        assertEquals("45m", DeviceMetricsProvider.formatUptime(45L * 60_000L))
        assertEquals("2h 15m", DeviceMetricsProvider.formatUptime((2L * 60L + 15L) * 60_000L))
        assertEquals("1d 3h", DeviceMetricsProvider.formatUptime((27L * 60L) * 60_000L))
    }
}
