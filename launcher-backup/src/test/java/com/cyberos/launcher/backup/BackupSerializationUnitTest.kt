package com.cyberos.launcher.backup

import com.cyberos.launcher.core.db.FolderEntity
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.model.LauncherSettings
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupSerializationUnitTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun backupPayload_roundTripSerialization() {
        val original = CyberBackupPayload(
            version = 1,
            exportedAt = 123456789L,
            settings = LauncherSettings(gridColumns = 5, gridRows = 7, accentHex = "#38BDF8"),
            homeItems = listOf(
                HomeItemEntity(id = 1, page = 0, cellX = 0, cellY = 0, itemType = "APP", packageName = "com.example.app")
            ),
            folders = listOf(
                FolderEntity(id = 10, title = "Cyber", memberKeysJson = "[\"com.a/Main\"]")
            )
        )
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<CyberBackupPayload>(encoded)

        assertEquals(original.version, decoded.version)
        assertEquals(5, decoded.settings.gridColumns)
        assertEquals("#38BDF8", decoded.settings.accentHex)
        assertEquals(1, decoded.homeItems.size)
        assertEquals("Cyber", decoded.folders.first().title)
    }
}
