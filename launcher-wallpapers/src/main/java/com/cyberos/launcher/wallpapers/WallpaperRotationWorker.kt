package com.cyberos.launcher.wallpapers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import java.util.concurrent.TimeUnit

class WallpaperRotationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = CyberLauncherDatabase.getInstance(applicationContext)
        val prefs = LauncherPreferencesRepository.getInstance(applicationContext).getSettings()
        if (!prefs.wallpaperAutoRotate) return Result.success()

        val repo = WallpaperRepository(applicationContext, db)
        repo.ensureDefaultsSeeded()
        val favorites = db.wallpaperDao().getFavorites()
        val pool = favorites.ifEmpty { db.wallpaperDao().getAll() }
        if (pool.isEmpty()) return Result.success()

        val index = ((System.currentTimeMillis() / 60_000L) % pool.size).toInt()
        val picked = pool[index]
        val applied = repo.applyEntity(
            entity = picked,
            target = WallpaperTarget.HOME,
            blurRadius = prefs.wallpaperBlurRadius,
            brightness = prefs.wallpaperBrightness
        )
        return if (applied.isSuccess) Result.success() else Result.retry()
    }

    companion object {
        private const val WORK_NAME = "cyber_os_wallpaper_rotation"

        fun schedule(context: Context, enabled: Boolean, intervalHours: Int) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork(WORK_NAME)
                return
            }
            val safeHours = intervalHours.coerceAtLeast(1).toLong()
            val request = PeriodicWorkRequestBuilder<WallpaperRotationWorker>(safeHours, TimeUnit.HOURS)
                .build()
            wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}
