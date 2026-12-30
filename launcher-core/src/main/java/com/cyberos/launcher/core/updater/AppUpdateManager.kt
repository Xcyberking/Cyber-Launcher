package com.cyberos.launcher.core.updater

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class GithubReleaseAsset(
    val name: String = "",
    val size: Long = 0L,
    @SerialName("browser_download_url") val downloadUrl: String = ""
)

@Serializable
data class GithubReleaseInfo(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GithubReleaseAsset> = emptyList()
)

data class AppUpdateInfo(
    val latestVersion: String,
    val currentVersion: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val releasePageUrl: String,
    val isUpdateAvailable: Boolean
)

/**
 * Official in-app updater using GitHub Releases API (no third-party tracking servers or keys).
 * Downloads the latest signed release APK and launches Android's official package installer.
 */
object AppUpdateManager {

    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Xcyberking/Cyber-Launcher/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun checkForUpdate(currentVersionName: String): Result<AppUpdateInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "CyberOSLauncher/$currentVersionName")
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("GitHub returned HTTP $code")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val release = json.decodeFromString<GithubReleaseInfo>(body)
                    val cleanLatest = release.tagName.trim().removePrefix("v").removePrefix("V")
                    val cleanCurrent = currentVersionName.trim().removePrefix("v").removePrefix("V").substringBefore("-")
                    val apkAsset = release.assets.firstOrNull {
                        it.name.contains("release", ignoreCase = true) && it.name.endsWith(".apk", ignoreCase = true)
                    } ?: release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }

                    AppUpdateInfo(
                        latestVersion = cleanLatest,
                        currentVersion = cleanCurrent,
                        releaseNotes = release.body.ifBlank { "Bug fixes and improvements." },
                        apkDownloadUrl = apkAsset?.downloadUrl.orEmpty(),
                        apkSizeBytes = apkAsset?.size ?: 0L,
                        releasePageUrl = release.htmlUrl,
                        isUpdateAvailable = apkAsset != null && isNewerVersion(cleanLatest, cleanCurrent)
                    )
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        versionName: String,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "updates").apply {
                mkdirs()
                listFiles()?.forEach { old -> if (old.name.endsWith(".apk")) old.delete() }
            }
            val outFile = File(dir, "cyber-os-launcher-v$versionName.apk")
            val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "CyberOSLauncher/$versionName")
            }
            try {
                val total = conn.contentLengthLong
                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)
                conn.inputStream.use { input ->
                    outFile.outputStream().use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (total > 0L) {
                                onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                onProgress(1f)
                outFile
            } finally {
                conn.disconnect()
            }
        }
    }

    fun installApk(context: Context, apkFile: File): Result<Unit> = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            error("Please allow 'Install unknown apps' for CYBER OS, then tap Update again.")
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        val lParts = latest.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val cParts = current.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
