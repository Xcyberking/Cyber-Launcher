package com.cyberos.launcher.core.apps

import android.app.ActivityOptions
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.cyberos.launcher.core.db.AppOverrideEntity
import com.cyberos.launcher.core.db.CyberLauncherDatabase
import com.cyberos.launcher.core.model.AppCategory
import com.cyberos.launcher.core.model.AppInfo
import com.cyberos.launcher.core.model.AppShortcutInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class AppRepository(
    private val context: Context,
    private val database: CyberLauncherDatabase = CyberLauncherDatabase.getInstance(context)
) {
    private val packageManager: PackageManager = context.packageManager
    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    suspend fun refreshApps() = withContext(Dispatchers.IO) {
        val overrides = database.appOverrideDao().getAll().associateBy { it.componentKey }
        val loaded = queryLaunchableApps(overrides)
        _apps.value = loaded
    }

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    private fun queryLaunchableApps(overrides: Map<String, AppOverrideEntity>): List<AppInfo> {
        val selfPkg = context.packageName
        val results = mutableListOf<AppInfo>()

        val userHandle = Process.myUserHandle()
        val launcherActivities = runCatching {
            launcherApps?.getActivityList(null, userHandle)
        }.getOrNull()

        if (!launcherActivities.isNullOrEmpty()) {
            for (info in launcherActivities) {
                val pkg = info.componentName.packageName
                val cls = info.componentName.className
                if (pkg == selfPkg && cls.endsWith("HomeActivity")) continue

                val key = "$pkg/$cls"
                val ov = overrides[key]
                val appFlags = info.applicationInfo.flags
                val isSystem = (appFlags and ApplicationInfo.FLAG_SYSTEM) != 0
                val label = info.label?.toString().orEmpty().ifBlank { pkg }
                val category = classifyApp(pkg, label, info.applicationInfo.category, isSystem)
                val icon = runCatching { info.getBadgedIcon(0) }.getOrNull()

                results.add(
                    AppInfo(
                        packageName = pkg,
                        activityName = cls,
                        label = label,
                        customLabel = ov?.customLabel,
                        icon = icon,
                        category = category,
                        customCategory = ov?.customCategory,
                        isSystemApp = isSystem,
                        isHidden = ov?.isHidden ?: false,
                        isPrivate = ov?.isPrivate ?: false,
                        launchCount = ov?.launchCount ?: 0,
                        lastLaunchedAt = ov?.lastLaunchedAt ?: 0L,
                        firstInstallTime = info.firstInstallTime
                    )
                )
            }
        } else {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(intent, 0)
            }
            for (ri in resolved) {
                val pkg = ri.activityInfo.packageName
                val cls = ri.activityInfo.name
                if (pkg == selfPkg && cls.endsWith("HomeActivity")) continue

                val key = "$pkg/$cls"
                val ov = overrides[key]
                val appInfo = ri.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val label = runCatching { ri.loadLabel(packageManager).toString() }.getOrDefault(pkg)
                val category = classifyApp(pkg, label, appInfo.category, isSystem)
                val icon = runCatching { ri.loadIcon(packageManager) }.getOrNull()

                results.add(
                    AppInfo(
                        packageName = pkg,
                        activityName = cls,
                        label = label,
                        customLabel = ov?.customLabel,
                        icon = icon,
                        category = category,
                        customCategory = ov?.customCategory,
                        isSystemApp = isSystem,
                        isHidden = ov?.isHidden ?: false,
                        isPrivate = ov?.isPrivate ?: false,
                        launchCount = ov?.launchCount ?: 0,
                        lastLaunchedAt = ov?.lastLaunchedAt ?: 0L
                    )
                )
            }
        }

        return results.sortedBy { it.displayLabel.lowercase() }
    }

    suspend fun launchApp(
        app: AppInfo,
        animateOpen: Boolean = true
    ): Boolean {
        val component = ComponentName(app.packageName, app.activityName)
        val launched = runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setComponent(component)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            val options = if (animateOpen) {
                ActivityOptions.makeCustomAnimation(
                    context,
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
                ).toBundle()
            } else {
                null
            }
            context.startActivity(intent, options)
            true
        }.getOrElse {
            runCatching {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }

        if (launched) {
            recordLaunch(app.componentKey)
        }
        return launched
    }

    suspend fun launchPackage(packageName: String): Boolean {
        val match = _apps.value.firstOrNull { it.packageName == packageName }
        if (match != null) return launchApp(match)
        return runCatching {
            val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private suspend fun recordLaunch(componentKey: String) = withContext(Dispatchers.IO) {
        val dao = database.appOverrideDao()
        val existing = dao.getByKey(componentKey) ?: AppOverrideEntity(componentKey = componentKey)
        dao.upsert(
            existing.copy(
                launchCount = existing.launchCount + 1,
                lastLaunchedAt = System.currentTimeMillis()
            )
        )
        _apps.value = _apps.value.map {
            if (it.componentKey == componentKey) {
                it.copy(
                    launchCount = existing.launchCount + 1,
                    lastLaunchedAt = System.currentTimeMillis()
                )
            } else {
                it
            }
        }
    }

    fun getAppShortcuts(app: AppInfo): List<AppShortcutInfo> {
        val la = launcherApps ?: return emptyList()
        return runCatching {
            if (!la.hasShortcutHostPermission()) return emptyList()
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(app.packageName)
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
            }
            val shortcuts = la.getShortcuts(query, Process.myUserHandle()).orEmpty()
            shortcuts.take(5).map { si ->
                AppShortcutInfo(
                    id = si.id,
                    packageName = si.`package`,
                    shortLabel = si.shortLabel?.toString().orEmpty(),
                    longLabel = si.longLabel?.toString() ?: si.shortLabel?.toString().orEmpty(),
                    icon = runCatching { la.getShortcutIconDrawable(si, 0) }.getOrNull()
                )
            }
        }.getOrDefault(emptyList())
    }

    fun launchShortcut(shortcut: AppShortcutInfo): Boolean {
        val la = launcherApps ?: return false
        return runCatching {
            la.startShortcut(shortcut.packageName, shortcut.id, null, null, Process.myUserHandle())
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    suspend fun updateOverride(
        componentKey: String,
        transform: (AppOverrideEntity) -> AppOverrideEntity
    ) = withContext(Dispatchers.IO) {
        val dao = database.appOverrideDao()
        val current = dao.getByKey(componentKey) ?: AppOverrideEntity(componentKey = componentKey)
        val updated = transform(current)
        dao.upsert(updated)
        refreshApps()
    }

    companion object {
        fun classifyApp(
            packageName: String,
            label: String,
            androidCategory: Int,
            isSystemApp: Boolean
        ): AppCategory {
            val pkg = packageName.lowercase()
            val name = label.lowercase()

            when (androidCategory) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.PHOTOGRAPHY
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
            }

            return when {
                pkg.contains("whatsapp") || pkg.contains("telegram") || pkg.contains("signal") ||
                    pkg.contains("dialer") || pkg.contains("messaging") || pkg.contains("mms") ||
                    pkg.contains("phone") || pkg.contains("discord") || name.contains("messages") ||
                    name.contains("phone") || name.contains("contacts") -> AppCategory.COMMUNICATION

                pkg.contains("instagram") || pkg.contains("facebook") || pkg.contains("twitter") ||
                    pkg.contains("snapchat") || pkg.contains("reddit") || pkg.contains("threads") ||
                    pkg.contains("linkedin") || pkg.contains("pinterest") -> AppCategory.SOCIAL

                pkg.contains("youtube") || pkg.contains("spotify") || pkg.contains("netflix") ||
                    pkg.contains("vlc") || pkg.contains("music") || pkg.contains("podcast") ||
                    pkg.contains("hotstar") || pkg.contains("primevideo") || pkg.contains("player") -> AppCategory.MEDIA

                pkg.contains("camera") || pkg.contains("gallery") || pkg.contains("photos") ||
                    pkg.contains("lightroom") || pkg.contains("snapseed") -> AppCategory.PHOTOGRAPHY

                pkg.contains("game") || pkg.contains("pubg") || pkg.contains("minecraft") ||
                    pkg.contains("supercell") || pkg.contains("roblox") || pkg.contains("chess") -> AppCategory.GAMES

                pkg.contains("docs") || pkg.contains("sheets") || pkg.contains("notion") ||
                    pkg.contains("drive") || pkg.contains("mail") || pkg.contains("gmail") ||
                    pkg.contains("calendar") || pkg.contains("notes") || pkg.contains("keep") ||
                    pkg.contains("office") || pkg.contains("outlook") -> AppCategory.PRODUCTIVITY

                pkg.contains("pay") || pkg.contains("bank") || pkg.contains("phonepe") ||
                    pkg.contains("paytm") || pkg.contains("wallet") || pkg.contains("finance") -> AppCategory.FINANCE

                pkg.contains("amazon") || pkg.contains("flipkart") || pkg.contains("shop") ||
                    pkg.contains("myntra") || pkg.contains("ebay") || pkg.contains("meesho") -> AppCategory.SHOPPING

                pkg.contains("calculator") || pkg.contains("clock") || pkg.contains("files") ||
                    pkg.contains("browser") || pkg.contains("chrome") || pkg.contains("maps") ||
                    pkg.contains("termux") || pkg.contains("compass") || pkg.contains("recorder") -> AppCategory.TOOLS

                isSystemApp || pkg.contains("settings") -> AppCategory.SYSTEM
                else -> AppCategory.OTHER
            }
        }
    }
}
