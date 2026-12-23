package com.smartfinance.planner.data.updater

import android.app.DownloadManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import javax.inject.Inject
import java.net.HttpURLConnection
import java.net.URL
import com.smartfinance.planner.BuildConfig
import com.smartfinance.planner.domain.updater.ReleaseInfo
import com.smartfinance.planner.domain.updater.isNewerVersion
import com.smartfinance.planner.domain.updater.sha256Hex
import com.smartfinance.planner.domain.updater.verifySha256
import java.io.File

/** Outcome of an update check. */
sealed class UpdateCheckResult {
    data class UpToDate(val currentVersionName: String) : UpdateCheckResult()
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckResult()
    data class Failed(val reason: String) : UpdateCheckResult()
}

/**
 * Fetches the newest release metadata (versionCode/versionName/apkUrl/sha256/notes).
 *
 * Two sources are supported:
 *  1. A `version.json` manifest (preferred because it carries the APK sha256):
 *     { "versionCode":Int, "versionName":String, "apkUrl":String, "sha256":String, "notes":String }
 *     URL is configurable via BuildConfig.UPDATE_MANIFEST_URL (empty = disabled).
 *  2. GitHub Releases API fallback (versionCode/name/apkUrl parsed from the tag and
 *     APK asset). NOTE: the GitHub API does not expose the APK sha256, so install
 *     verification requires the checksum from a manifest (or a sidecar sha256.txt).
 */
interface UpdateSource {
    fun fetch(): UpdateCheckResult
}

class GithubApiUpdateSource(private val currentVersionCode: Int) : UpdateSource {
    override fun fetch(): UpdateCheckResult {
        return try {
            val json = GithubReleaseSource.fetchLatest()
                ?: return UpdateCheckResult.Failed("could not reach release server (offline?)")
            val release = GithubReleaseSource.parseReleaseJson(json, currentVersionCode)
                ?: return UpdateCheckResult.Failed("could not parse release metadata")
            if (!isNewerVersion(currentVersionCode, release)) {
                UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
            } else {
                UpdateCheckResult.UpdateAvailable(release)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Failed(e.message ?: "network error")
        }
    }
}

class ManifestUpdateSource(private val manifestUrl: String) : UpdateSource {
    override fun fetch(): UpdateCheckResult {
        return try {
            val json = fetchText(manifestUrl)
                ?: return UpdateCheckResult.Failed("could not reach update manifest")
            val release = parseManifestJson(json)
                ?: return UpdateCheckResult.Failed("could not parse update manifest")
            if (!isNewerVersion(BuildConfig.VERSION_CODE, release)) {
                UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
            } else {
                UpdateCheckResult.UpdateAvailable(release)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Failed(e.message ?: "network error")
        }
    }

    private fun parseManifestJson(json: String): ReleaseInfo? {
        return try {
            val m = com.google.gson.JsonParser.parseString(json).asJsonObject
            val code = m.get("versionCode")?.asInt ?: return null
            val name = m.get("versionName")?.asString ?: return null
            val url = m.get("apkUrl")?.asString ?: return null
            val sha = m.get("sha256")?.asString?.trim().orEmpty()
            val notes = m.get("notes")?.asString.orEmpty()
            if (code <= 0 || url.isBlank()) return null
            ReleaseInfo(versionCode = code, versionName = name, apkUrl = url, sha256 = sha, notes = notes)
        } catch (_: Exception) {
            null
        }
    }
}

private fun fetchText(url: String, timeoutMs: Int = 8000): String? = try {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.requestMethod = "GET"
    conn.connectTimeout = timeoutMs
    conn.readTimeout = timeoutMs
    conn.setRequestProperty("User-Agent", "SmartFinancePlanner")
    val text = if (conn.responseCode in 200..299) conn.inputStream.use { it.bufferedReader().use { r -> r.readText() } } else null
    conn.disconnect()
    text
} catch (_: Exception) {
    null
}

/**
 * Orchestrates: check -> download (DownloadManager) -> verify SHA-256 -> install prompt.
 * The APK is never installed without a matching sha256 when one is published; a
 * blind install is refused. No secrets are embedded.
 */
class UpdateChecker @Inject constructor(@ApplicationContext private val context: Context, private val source: UpdateSource) {

    fun check(): UpdateCheckResult = source.fetch()

    /**
     * Downloads [release], verifies its SHA-256 (must be present and match),
     * and returns the local APK. Throws IllegalStateException on any failure.
     */
    fun downloadAndVerify(release: ReleaseInfo): File {
        require(release.sha256.isNotBlank()) { "refusing to install without a published sha256" }
        val ctx = context.applicationContext
        val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val targetName = "SmartFinancePlanner-update.apk"

        val request = DownloadManager.Request(Uri.parse(release.apkUrl)).apply {
            setTitle("SmartFinancePlanner ${release.versionName}")
            setDescription("Downloading update")
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, targetName)
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        }
        val id = dm.enqueue(request)

        awaitCompletion(dm, id)
        val apk = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), targetName)
        if (!apk.exists() || apk.length() == 0L) {
            throw IllegalStateException("downloaded APK not found")
        }
        val actual = sha256Hex(apk.readBytes())
        if (!verifySha256(release.sha256, actual)) {
            apk.delete()
            throw IllegalStateException("SHA-256 mismatch; refusing to install")
        }
        return apk
    }

    private fun awaitCompletion(dm: DownloadManager, id: Long) {
        // Poll the download row via ContentResolver for a reliable terminal status.
        val uri = Uri.parse("content://downloads/all_downloads/$id")
        val deadline2 = System.currentTimeMillis() + 180_000L
        while (System.currentTimeMillis() < deadline2) {
            val c = context.contentResolver.query(
                uri,
                arrayOf(DownloadManager.COLUMN_STATUS),
                null, null, null
            )
            var status = -1
            if (c != null) {
                c.use {
                    if (it.moveToFirst()) status = it.getInt(0)
                }
            }
            if (status == DownloadManager.STATUS_SUCCESSFUL) return
            if (status == DownloadManager.STATUS_FAILED) throw IllegalStateException("download failed")
            Thread.sleep(1000)
        }
        throw IllegalStateException("download timed out")
    }

    /** Launches the system installer for [apk] via a FileProvider content:// URI. */
    fun launchInstaller(apk: File) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(intent) }
    }
}
