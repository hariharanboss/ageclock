package com.example.ageinmotionv2.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.ageinmotionv2.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val title: String,
    val releaseNotes: String,
    val apkUrl: String,
    val apkName: String,
    val apkSizeBytes: Long,
    val expectedSha256: String?,
    val htmlUrl: String
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(val bytesRead: Long, val totalBytes: Long) : DownloadState
    data object Verifying : DownloadState
    data class ReadyToInstall(val apkFile: File) : DownloadState
    data class Failed(val message: String) : DownloadState
}

/**
 * Checks GitHub Releases for newer AgeClock APKs, downloads with progress & SHA-256 verification,
 * and hands the verified APK to Android's package installer for in-place updates.
 */
object GitHubUpdater {

    const val WEBSITE_URL = "https://hariharanboss.github.io/ageclock/"

    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/hariharanboss/ageclock/releases/latest"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val MAX_REDIRECTS = 5

    /**
     * Parses semantic numeric parts from a tag/version string (e.g. "v2.4.6" -> [2, 4, 6]).
     */
    fun parseVersionParts(version: String): List<Int> {
        val cleaned = version.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        if (cleaned.isBlank()) return emptyList()
        return cleaned.split(".").map { segment ->
            segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    /**
     * Returns true if [remoteTag] represents a strictly newer version than [currentVersion].
     */
    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseVersionParts(remoteTag)
        val currentParts = parseVersionParts(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

        val count = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until count) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    /**
     * Extracts [AppReleaseInfo] from a GitHub Releases API JSON payload.
     */
    fun parseLatestReleaseJson(jsonText: String): AppReleaseInfo? {
        val root = JSONObject(jsonText)
        if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) {
            return null
        }

        val tagName = root.optString("tag_name", "").trim()
        if (tagName.isBlank()) return null

        val assets = root.optJSONArray("assets") ?: return null
        var apkAsset: JSONObject? = null
        for (i in 0 until assets.length()) {
            val item = assets.optJSONObject(i) ?: continue
            val name = item.optString("name", "")
            if (name.endsWith(".apk", ignoreCase = true)) {
                apkAsset = item
                break
            }
        }
        if (apkAsset == null) return null

        val apkUrl = apkAsset.optString("browser_download_url", "").trim()
        val apkName = apkAsset.optString("name", "AgeClock-update.apk").trim()
        if (apkUrl.isBlank()) return null

        val rawDigest = apkAsset.optString("digest", "").trim()
        val sha256 = if (rawDigest.startsWith("sha256:", ignoreCase = true)) {
            rawDigest.substringAfter(":").lowercase().takeIf { it.length == 64 }
        } else {
            null
        }

        return AppReleaseInfo(
            tagName = tagName,
            versionName = tagName.removePrefix("v").removePrefix("V"),
            title = root.optString("name", tagName).ifBlank { tagName },
            releaseNotes = root.optString("body", "").trim(),
            apkUrl = apkUrl,
            apkName = apkName,
            apkSizeBytes = apkAsset.optLong("size", 0L),
            expectedSha256 = sha256,
            htmlUrl = root.optString("html_url", "https://github.com/hariharanboss/ageclock/releases/latest")
        )
    }

    suspend fun checkForUpdate(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(LATEST_RELEASE_API)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "AgeClock-Android/$currentVersion")
            }

            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error(
                    if (code == 403 || code == 429) {
                        "GitHub rate limit reached. Try again later."
                    } else {
                        "Update check failed (HTTP $code)."
                    }
                )
            }

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val release = parseLatestReleaseJson(body)
                ?: return@withContext UpdateCheckResult.Error("No release APK found.")

            if (isNewerVersion(release.tagName, currentVersion)) {
                UpdateCheckResult.UpdateAvailable(release)
            } else {
                UpdateCheckResult.UpToDate(currentVersion)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage ?: "Network error while checking updates.")
        } finally {
            conn?.disconnect()
        }
    }

    fun downloadApk(
        context: Context,
        release: AppReleaseInfo
    ): Flow<DownloadState> = flow {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean previous cached update APKs
        updatesDir.listFiles()?.forEach { it.delete() }

        val targetFile = File(updatesDir, release.apkName)
        val tempFile = File(updatesDir, "${release.apkName}.part")

        var conn: HttpURLConnection? = null
        try {
            emit(DownloadState.Downloading(0L, release.apkSizeBytes))
            conn = openWithRedirects(release.apkUrl)

            val code = conn.responseCode
            if (code !in 200..299) {
                emit(DownloadState.Failed("Download failed (HTTP $code)."))
                return@flow
            }

            val totalBytes = conn.contentLengthLong.takeIf { it > 0 } ?: release.apkSizeBytes
            var downloaded = 0L
            var lastEmitBytes = 0L

            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (downloaded - lastEmitBytes >= 64 * 1024 || downloaded == totalBytes) {
                            lastEmitBytes = downloaded
                            emit(DownloadState.Downloading(downloaded, totalBytes))
                        }
                    }
                    output.flush()
                }
            }

            emit(DownloadState.Verifying)
            val expectedSha = release.expectedSha256
            if (expectedSha != null) {
                val actualSha = computeSha256(tempFile)
                if (!actualSha.equals(expectedSha, ignoreCase = true)) {
                    tempFile.delete()
                    emit(DownloadState.Failed("APK integrity check (SHA-256) failed."))
                    return@flow
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            emit(DownloadState.ReadyToInstall(targetFile))
        } catch (e: Exception) {
            tempFile.delete()
            emit(DownloadState.Failed(e.localizedMessage ?: "Download failed."))
        } finally {
            conn?.disconnect()
        }
    }.flowOn(Dispatchers.IO)

    private fun openWithRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "AgeClock-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirect missing Location header.")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK.")
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { fis ->
            val buf = ByteArray(16 * 1024)
            while (true) {
                val read = fis.read(buf)
                if (read == -1) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
