package com.cyberos.launcher

import android.app.Application
import com.cyberos.launcher.core.apps.AppRepository
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.device.DeviceMetricsProvider
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import com.cyberos.launcher.icons.IconPackManager
import com.cyberos.launcher.widgets.CyberAppWidgetController

class CyberLauncherApp : Application() {

    lateinit var database: CyberLauncherDatabase
        private set
    lateinit var preferences: LauncherPreferencesRepository
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var widgetController: CyberAppWidgetController
        private set
    lateinit var iconPackManager: IconPackManager
        private set
    lateinit var deviceMetricsProvider: DeviceMetricsProvider
        private set

    override fun onCreate() {
        super.onCreate()
        database = CyberLauncherDatabase.getInstance(this)
        preferences = LauncherPreferencesRepository.getInstance(this)
        appRepository = AppRepository(this, database)
        widgetController = CyberAppWidgetController(this)
        iconPackManager = IconPackManager(this)
        deviceMetricsProvider = DeviceMetricsProvider(this)

        // Install safe crash guard logging instead of silent swallowing
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            android.util.Log.e("CyberLauncher", "Uncaught exception on ${thread.name}", throwable)
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
