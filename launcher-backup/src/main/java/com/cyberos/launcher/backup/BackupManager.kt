package com.cyberos.launcher.backup

import android.content.Context
import android.net.Uri
import com.cyberos.launcher.core.db.AppOverrideEntity
import com.cyberos.launcher.core.db.CustomCategoryEntity
import com.cyberos.launcher.core.db.CustomThemeEntity
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.db.FolderEntity
import com.cyberos.launcher.core.db.HomeItemEntity
import com.cyberos.launcher.core.db.PinnedShortcutEntity
import com.cyberos.launcher.core.db.QuickNoteEntity
import com.cyberos.launcher.core.model.LauncherSettings
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class CyberBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val appName: String = "CYBER OS LAUNCHER",
    val settings: LauncherSettings = LauncherSettings(),
    val homeItems: List<HomeItemEntity> = emptyList(),
    val folders: List<FolderEntity> = emptyList(),
    val appOverrides: List<AppOverrideEntity> = emptyList(),
    val customCategories: List<CustomCategoryEntity> = emptyList(),
    val customThemes: List<CustomThemeEntity> = emptyList(),
    val quickNotes: List<QuickNoteEntity> = emptyList(),
    val pinnedShortcuts: List<PinnedShortcutEntity> = emptyList()
)

class BackupManager(
    private val context: Context,
    private val database: CyberLauncherDatabase = CyberLauncherDatabase.getInstance(context),
    private val prefs: LauncherPreferencesRepository = LauncherPreferencesRepository.getInstance(context)
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    suspend fun createBackupPayload(): CyberBackupPayload = withContext(Dispatchers.IO) {
        val settings = prefs.getSettings()
        val items = database.homeItemDao().getAll()
        val folders = database.folderDao().getAll()
        // Never export private app flags as credentials; keep only non-sensitive launcher labels/categories/hidden states
        val overrides = database.appOverrideDao().getAll()
        val categories = database.customCategoryDao().getAll()
        val themes = database.customThemeDao().getAll()
        val notes = database.quickNoteDao().getAll()
        val shortcuts = database.pinnedShortcutDao().getAll()

        CyberBackupPayload(
            version = 2,
            exportedAt = System.currentTimeMillis(),
            settings = settings,
            homeItems = items,
            folders = folders,
            appOverrides = overrides,
            customCategories = categories,
            customThemes = themes,
            quickNotes = notes,
            pinnedShortcuts = shortcuts
        )
    }

    suspend fun exportToJson(): String = json.encodeToString(createBackupPayload())

    suspend fun exportToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = exportToJson()
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(raw.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Could not open destination file for writing")
            raw.length
        }
    }

    suspend fun importFromUri(uri: Uri): Result<CyberBackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Could not open backup file for reading")
            importFromJson(raw).getOrThrow()
        }
    }

    suspend fun importFromJson(rawJson: String): Result<CyberBackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = parsePayload(rawJson)
            require(payload.version >= 1) { "Unsupported backup version" }

            database.homeItemDao().deleteAll()
            database.folderDao().deleteAll()
            database.appOverrideDao().deleteAll()
            database.customCategoryDao().deleteAll()
            database.customThemeDao().deleteAll()
            database.quickNoteDao().deleteAll()
            database.pinnedShortcutDao().deleteAll()

            if (payload.folders.isNotEmpty()) database.folderDao().insertAll(payload.folders)
            if (payload.pinnedShortcuts.isNotEmpty()) database.pinnedShortcutDao().insertAll(payload.pinnedShortcuts)
            if (payload.homeItems.isNotEmpty()) database.homeItemDao().insertAll(payload.homeItems)
            if (payload.appOverrides.isNotEmpty()) database.appOverrideDao().upsertAll(payload.appOverrides)
            if (payload.customCategories.isNotEmpty()) database.customCategoryDao().insertAll(payload.customCategories)
            if (payload.customThemes.isNotEmpty()) database.customThemeDao().upsertAll(payload.customThemes)
            if (payload.quickNotes.isNotEmpty()) database.quickNoteDao().insertAll(payload.quickNotes)
            prefs.replaceSettings(payload.settings.copy(initialLayoutSeeded = true))
            payload
        }
    }

    suspend fun restoreDefaults() = withContext(Dispatchers.IO) {
        database.homeItemDao().deleteAll()
        database.folderDao().deleteAll()
        database.appOverrideDao().deleteAll()
        database.customCategoryDao().deleteAll()
        database.customThemeDao().deleteAll()
        database.quickNoteDao().deleteAll()
        prefs.resetToDefaults()
    }

    fun encodePayload(payload: CyberBackupPayload): String = json.encodeToString(payload)

    fun parsePayload(rawJson: String): CyberBackupPayload = json.decodeFromString(rawJson)
}
