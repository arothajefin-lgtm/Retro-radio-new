package com.example.update

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.example.BuildConfig
import com.example.data.RadioApiClient
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File

@JsonClass(generateAdapter = true)
data class GitHubAssetDto(
    @Json(name = "name") val name: String = "",
    @Json(name = "browser_download_url") val browserDownloadUrl: String = ""
)

@JsonClass(generateAdapter = true)
data class GitHubReleaseDto(
    @Json(name = "tag_name") val tagName: String = "",
    @Json(name = "draft") val draft: Boolean = false,
    @Json(name = "prerelease") val prerelease: Boolean = false,
    @Json(name = "assets") val assets: List<GitHubAssetDto> = emptyList()
)

data class AvailableUpdate(
    val versionName: String,
    val downloadUrl: String,
    val fileName: String
)

sealed interface DownloadStartResult {
    data class Started(val downloadId: Long) : DownloadStartResult
    data object NeedsInstallPermission : DownloadStartResult
    data class Failed(val reason: String) : DownloadStartResult
}

object AppUpdateChecker {
    private const val TAG = "AppUpdateChecker"
    const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/arothajefin-lgtm/Retro-radio-new/releases/latest"

    private val ALLOWED_HOSTS = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    private val releaseAdapter by lazy {
        RadioApiClient.moshi.adapter(GitHubReleaseDto::class.java)
    }

    suspend fun checkForUpdate(
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): AvailableUpdate? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(LATEST_RELEASE_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "RetroRadioAndroid/$currentVersionName")
                .build()

            RadioApiClient.okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "GitHub release check failed with HTTP ${response.code}")
                    return@withContext null
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return@withContext null

                val release = releaseAdapter.fromJson(body) ?: return@withContext null
                if (release.draft || release.prerelease) return@withContext null

                val latestClean = normalizeVersion(release.tagName)
                if (!isNewerVersion(latestClean, currentVersionName)) {
                    return@withContext null
                }

                val apkAsset = release.assets.firstOrNull { asset ->
                    asset.name.endsWith(".apk", ignoreCase = true) &&
                        isValidDownloadUrl(asset.browserDownloadUrl)
                } ?: return@withContext null

                val safeFileName = sanitizeApkFileName(apkAsset.name, latestClean)
                AvailableUpdate(
                    versionName = latestClean,
                    downloadUrl = apkAsset.browserDownloadUrl.trim(),
                    fileName = safeFileName
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to check for updates: ${e.message}")
            null
        }
    }

    fun normalizeVersion(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V").trim()
    }

    fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latest = parseSemVer(latestTag) ?: return false
        val current = parseSemVer(currentVersion) ?: return false

        val maxLen = maxOf(latest.parts.size, current.parts.size)
        for (i in 0 until maxLen) {
            val l = latest.parts.getOrElse(i) { 0 }
            val c = current.parts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }

        // If numeric parts match, a stable release is newer than a pre-release
        if (latest.isPreRelease != current.isPreRelease) {
            return !latest.isPreRelease
        }
        return false
    }

    private data class ParsedSemVer(
        val parts: List<Int>,
        val isPreRelease: Boolean
    )

    private fun parseSemVer(raw: String): ParsedSemVer? {
        val cleaned = normalizeVersion(raw)
        if (cleaned.isEmpty()) return null

        val withoutBuild = cleaned.substringBefore('+')
        val core = withoutBuild.substringBefore('-')
        val isPreRelease = withoutBuild.contains('-')

        val rawSegments = core.split('.')
        if (rawSegments.isEmpty()) return null

        val numbers = mutableListOf<Int>()
        for (segment in rawSegments) {
            val value = segment.toIntOrNull() ?: return null
            if (value < 0) return null
            numbers.add(value)
        }
        return ParsedSemVer(parts = numbers, isPreRelease = isPreRelease)
    }

    fun isValidDownloadUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return false
        val parsed = runCatching { java.net.URI(trimmed) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase() ?: return false
        val host = parsed.host?.lowercase() ?: return false
        if (scheme != "https") return false
        return host in ALLOWED_HOSTS
    }

    fun sanitizeApkFileName(rawName: String, fallbackVersion: String): String {
        val base = rawName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .removeSuffix(".apk")
            .removeSuffix(".APK")
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('.', '_', ' ')

        val fallback = "RetroRadio-${fallbackVersion.replace(Regex("[^A-Za-z0-9._-]"), "_")}.apk"
        return if (base.isBlank()) fallback else "$base.apk"
    }
}

class AppUpdateInstaller(private val context: Context) {
    private val appContext = context.applicationContext
    private var activeDownloadId: Long = -1L
    private var activeFileName: String? = null
    private var isReceiverRegistered: Boolean = false

    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(recvContext: Context, intent: Intent) {
            if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
            val completedId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            if (completedId == -1L || completedId != activeDownloadId) return

            val fileName = activeFileName
            activeDownloadId = -1L
            activeFileName = null

            val downloadManager =
                appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return

            if (isDownloadSuccessful(downloadManager, completedId)) {
                promptInstallApk(downloadManager, completedId, fileName)
            } else {
                Log.w(TAG, "Update download $completedId did not complete successfully")
            }
        }
    }

    fun registerReceiver() {
        if (isReceiverRegistered) return
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        ContextCompat.registerReceiver(
            appContext,
            downloadReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        isReceiverRegistered = true
    }

    fun unregisterReceiver() {
        if (!isReceiverRegistered) return
        runCatching { appContext.unregisterReceiver(downloadReceiver) }
        isReceiverRegistered = false
    }

    fun startDownload(update: AvailableUpdate): DownloadStartResult {
        if (!AppUpdateChecker.isValidDownloadUrl(update.downloadUrl)) {
            return DownloadStartResult.Failed("Invalid download URL")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !appContext.packageManager.canRequestPackageInstalls()
        ) {
            return DownloadStartResult.NeedsInstallPermission
        }

        val downloadManager =
            appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                ?: return DownloadStartResult.Failed("DownloadManager unavailable")

        return try {
            val safeName = AppUpdateChecker.sanitizeApkFileName(update.fileName, update.versionName)
            val request = DownloadManager.Request(update.downloadUrl.toUri())
                .setTitle(safeName)
                .setDescription("Downloading Retro Radio v${update.versionName}...")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)

            registerReceiver()
            val id = downloadManager.enqueue(request)
            activeDownloadId = id
            activeFileName = safeName
            DownloadStartResult.Started(id)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start update download: ${e.message}")
            DownloadStartResult.Failed(e.message ?: "Download failed")
        }
    }

    fun createUnknownSourcesSettingsIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            "package:${appContext.packageName}".toUri()
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun isDownloadSuccessful(downloadManager: DownloadManager, downloadId: Long): Boolean {
        val query = DownloadManager.Query().setFilterById(downloadId)
        return runCatching {
            downloadManager.query(query)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    statusIdx >= 0 && cursor.getInt(statusIdx) == DownloadManager.STATUS_SUCCESSFUL
                } else {
                    false
                }
            } ?: false
        }.getOrDefault(false)
    }

    private fun promptInstallApk(
        downloadManager: DownloadManager,
        downloadId: Long,
        fileName: String?
    ) {
        val apkUri = resolveApkUri(downloadManager, downloadId, fileName) ?: run {
            Log.w(TAG, "Unable to resolve downloaded APK URI")
            return
        }

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        runCatching {
            appContext.startActivity(installIntent)
        }.onFailure { err ->
            Log.w(TAG, "Could not launch package installer: ${err.message}")
        }
    }

    private fun resolveApkUri(
        downloadManager: DownloadManager,
        downloadId: Long,
        fileName: String?
    ): Uri? {
        if (!fileName.isNullOrBlank()) {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val candidateFile = File(downloadsDir, fileName)
            val isInsideDownloads = runCatching {
                candidateFile.canonicalPath.startsWith(downloadsDir.canonicalPath + File.separator)
            }.getOrDefault(false)

            if (isInsideDownloads && candidateFile.exists() && candidateFile.canRead()) {
                return runCatching {
                    FileProvider.getUriForFile(
                        appContext,
                        "${appContext.packageName}.fileprovider",
                        candidateFile
                    )
                }.getOrNull()
            }
        }

        return runCatching {
            downloadManager.getUriForDownloadedFile(downloadId)
        }.getOrNull()
    }

    companion object {
        private const val TAG = "AppUpdateInstaller"
    }
}
