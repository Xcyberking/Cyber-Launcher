package com.cyberos.launcher.core.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "home_items")
data class HomeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val page: Int,
    val cellX: Int,
    val cellY: Int,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val isInDock: Boolean = false,
    val itemType: String, // APP, FOLDER, BUILTIN_WIDGET, APP_WIDGET
    val packageName: String? = null,
    val activityName: String? = null,
    val folderId: Long? = null,
    val builtInWidgetType: String? = null,
    val appWidgetId: Int? = null,
    val widgetStyleJson: String? = null,
    val pinnedShortcutId: Long? = null
)

@Serializable
@Entity(tableName = "pinned_shortcuts")
data class PinnedShortcutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shortcutId: String,
    val packageName: String,
    val label: String,
    val intentUri: String = "",
    val iconPath: String = "",
    val isSystemShortcut: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val colorHex: String = "#2563EB",
    val memberKeysJson: String = "[]" // JSON array of "pkg/activity"
)

@Serializable
@Entity(tableName = "app_overrides")
data class AppOverrideEntity(
    @PrimaryKey val componentKey: String,
    val customLabel: String? = null,
    val customIconPath: String? = null,
    val customCategory: String? = null,
    val isHidden: Boolean = false,
    val isPrivate: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L
)

@Serializable
@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortOrder: Int = 0
)

@Serializable
@Entity(tableName = "custom_themes")
data class CustomThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val themeJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "wallpapers")
data class WallpaperEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String, // PROCEDURAL, GRADIENT, CUSTOM_PHOTO, LIVE
    val sourceUri: String,
    val primaryColorHex: String = "#2563EB",
    val secondaryColorHex: String = "#000000",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "quick_notes")
data class QuickNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val widgetItemId: Long = 0L,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface HomeItemDao {
    @Query("SELECT * FROM home_items ORDER BY isInDock DESC, page ASC, cellY ASC, cellX ASC")
    fun observeAll(): Flow<List<HomeItemEntity>>

    @Query("SELECT * FROM home_items ORDER BY isInDock DESC, page ASC, cellY ASC, cellX ASC")
    suspend fun getAll(): List<HomeItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: HomeItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HomeItemEntity>)

    @Update
    suspend fun update(item: HomeItemEntity)

    @Delete
    suspend fun delete(item: HomeItemEntity)

    @Query("DELETE FROM home_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM home_items")
    suspend fun deleteAll()
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY id ASC")
    fun observeAll(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders")
    suspend fun getAll(): List<FolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: FolderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(folders: List<FolderEntity>)

    @Update
    suspend fun update(folder: FolderEntity)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM folders")
    suspend fun deleteAll()
}

@Dao
interface AppOverrideDao {
    @Query("SELECT * FROM app_overrides")
    fun observeAll(): Flow<List<AppOverrideEntity>>

    @Query("SELECT * FROM app_overrides")
    suspend fun getAll(): List<AppOverrideEntity>

    @Query("SELECT * FROM app_overrides WHERE componentKey = :key LIMIT 1")
    suspend fun getByKey(key: String): AppOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(override: AppOverrideEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(overrides: List<AppOverrideEntity>)

    @Query("DELETE FROM app_overrides")
    suspend fun deleteAll()

    @Query("UPDATE app_overrides SET customIconPath = NULL")
    suspend fun clearAllCustomIcons()
}

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CustomCategoryEntity>>

    @Query("SELECT * FROM custom_categories")
    suspend fun getAll(): List<CustomCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CustomCategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CustomCategoryEntity>)

    @Query("DELETE FROM custom_categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM custom_categories")
    suspend fun deleteAll()
}

@Dao
interface CustomThemeDao {
    @Query("SELECT * FROM custom_themes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CustomThemeEntity>>

    @Query("SELECT * FROM custom_themes")
    suspend fun getAll(): List<CustomThemeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(theme: CustomThemeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(themes: List<CustomThemeEntity>)

    @Query("DELETE FROM custom_themes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM custom_themes")
    suspend fun deleteAll()
}

@Dao
interface WallpaperDao {
    @Query("SELECT * FROM wallpapers ORDER BY isFavorite DESC, createdAt DESC")
    fun observeAll(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers")
    suspend fun getAll(): List<WallpaperEntity>

    @Query("SELECT * FROM wallpapers WHERE isFavorite = 1")
    suspend fun getFavorites(): List<WallpaperEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wallpaper: WallpaperEntity)

    @Query("UPDATE wallpapers SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("DELETE FROM wallpapers WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM wallpapers")
    suspend fun deleteAll()
}

@Dao
interface QuickNoteDao {
    @Query("SELECT * FROM quick_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<QuickNoteEntity>>

    @Query("SELECT * FROM quick_notes WHERE widgetItemId = :widgetId ORDER BY updatedAt DESC LIMIT 5")
    fun observeForWidget(widgetId: Long): Flow<List<QuickNoteEntity>>

    @Query("SELECT * FROM quick_notes")
    suspend fun getAll(): List<QuickNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: QuickNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<QuickNoteEntity>)

    @Query("DELETE FROM quick_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM quick_notes")
    suspend fun deleteAll()
}

@Dao
interface PinnedShortcutDao {
    @Query("SELECT * FROM pinned_shortcuts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PinnedShortcutEntity>>

    @Query("SELECT * FROM pinned_shortcuts ORDER BY createdAt DESC")
    suspend fun getAll(): List<PinnedShortcutEntity>

    @Query("SELECT * FROM pinned_shortcuts WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PinnedShortcutEntity?

    @Query("SELECT * FROM pinned_shortcuts WHERE packageName = :pkg AND shortcutId = :scId LIMIT 1")
    suspend fun findByShortcutKey(pkg: String, scId: String): PinnedShortcutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(shortcut: PinnedShortcutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(shortcuts: List<PinnedShortcutEntity>)

    @Query("DELETE FROM pinned_shortcuts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM pinned_shortcuts")
    suspend fun deleteAll()
}

@Database(
    entities = [
        HomeItemEntity::class,
        FolderEntity::class,
        AppOverrideEntity::class,
        CustomCategoryEntity::class,
        CustomThemeEntity::class,
        WallpaperEntity::class,
        QuickNoteEntity::class,
        PinnedShortcutEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CyberLauncherDatabase : RoomDatabase() {
    abstract fun homeItemDao(): HomeItemDao
    abstract fun folderDao(): FolderDao
    abstract fun appOverrideDao(): AppOverrideDao
    abstract fun customCategoryDao(): CustomCategoryDao
    abstract fun customThemeDao(): CustomThemeDao
    abstract fun wallpaperDao(): WallpaperDao
    abstract fun quickNoteDao(): QuickNoteDao
    abstract fun pinnedShortcutDao(): PinnedShortcutDao

    companion object {
        @Volatile
        private var instance: CyberLauncherDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE home_items ADD COLUMN pinnedShortcutId INTEGER")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pinned_shortcuts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        shortcutId TEXT NOT NULL,
                        packageName TEXT NOT NULL,
                        label TEXT NOT NULL,
                        intentUri TEXT NOT NULL,
                        iconPath TEXT NOT NULL,
                        isSystemShortcut INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CyberLauncherDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CyberLauncherDatabase::class.java,
                    "cyber_os_launcher.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
