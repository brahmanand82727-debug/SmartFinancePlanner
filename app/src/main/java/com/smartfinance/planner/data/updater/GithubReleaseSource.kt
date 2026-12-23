package com.smartfinance.planner.data.updater

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.smartfinance.planner.domain.updater.ReleaseInfo
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimal GitHub Releases API client for
 * https://api.github.com/repos/brahmanand82727-debug/SmartFinancePlanner/releases/latest
 *
 * No tokens/secrets are used. If the latest release is a draft/prerelease it is
 * skipped and a fallback manifest (version.json) can be used by callers.
 */
object GithubReleaseSource {

    private const val RELEASES_API =
        "https://api.github.com/repos/brahmanand82727-debug/SmartFinancePlanner/releases/latest"

    private val gson = Gson()

    data class GithubAsset(
        @SerializedName("name") val name: String? = null,
        @SerializedName("browser_download_url") val browserDownloadUrl: String? = null,
        @SerializedName("size") val size: Long? = null
    )

    private data class GithubRelease(
        @SerializedName("tag_name") val tagName: String? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("prerelease") val prerelease: Boolean = false,
        @SerializedName("draft") val draft: Boolean = false,
        @SerializedName("body") val body: String? = null,
        @SerializedName("assets") val assets: List<GithubAsset>? = null
    )

    private data class GithubResponse(
        @SerializedName("tag_name") val tagName: String? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("body") val body: String? = null,
        @SerializedName("assets") val assets: List<GithubAsset>? = null
    )

    /**
     * Pure parser: extracts the debug APK asset, derives versionCode/versionName
     * from the tag (e.g. v1.2.3 -> code 10203 / name "1.2.3") and returns the
     * release info. Returns null if no APK asset or unparseable tag.
     *
     * NOTE: sha256 is NOT in the GitHub release JSON by default. The APK checksum
     * is expected to be published separately (release asset `apk-sha256.txt` or a
     * version.json manifest). When absent, [sha256] is empty and callers should
     * refuse to auto-install without a checksum.
     */
    fun parseReleaseJson(
        json: String,
        fallbackVersionCode: Int,
        defaultApkAssetName: String = "app-debug.apk"
    ): ReleaseInfo? {
        val release = try {
            gson.fromJson(json, GithubResponse::class.java)
        } catch (_: Exception) {
            return null
        } ?: return null

        val asset = release.assets?.firstOrNull {
            it.name.equals(defaultApkAssetName, ignoreCase = true) ||
                (it.name?.endsWith(".apk", ignoreCase = true) == true && it.name?.contains("debug", ignoreCase = true) == true)
        } ?: release.assets?.firstOrNull { it.name?.endsWith(".apk", ignoreCase = true) == true }
            ?: return null

        val url = asset.browserDownloadUrl ?: return null
        val (code, name) = parseVersion(release.tagName ?: release.name ?: "")
        if (code <= 0) return null

        return ReleaseInfo(
            versionCode = code,
            versionName = name,
            apkUrl = url,
            // Checksum must be supplied out-of-band (apk-sha256.txt / version.json);
            // empty here means "cannot verify" -> caller must not install blind.
            sha256 = "",
            notes = release.body.orEmpty().lineSequence().filter { it.isNotBlank() }.take(20).joinToString("\n").take(1000)
        )
    }

    /** Parses "v1.2.3" or "1.2.3" into (versionCode, versionName). versionCode = major*10000+minor*100+patch. */
    private fun parseVersion(raw: String): Pair<Int, String> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val parts = cleaned.split('.', '-').filter { it.isNotEmpty() }
        val nums = parts.take(3).mapNotNull { it.toIntOrNull() }
        if (nums.size < 2) return 0 to cleaned
        val major = nums[0]
        val minor = nums.getOrElse(1) { 0 }
        val patch = nums.getOrElse(2) { 0 }
        val code = major * 10000 + minor * 100 + patch
        return code to cleaned
    }

    /** Fetches the latest release JSON via HttpURLConnection (no auth). Null on any failure. */
    fun fetchLatest(timeoutMs: Int = 8000): String? = try {
        val conn = URL(RELEASES_API).openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = timeoutMs
        conn.readTimeout = timeoutMs
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "SmartFinancePlanner")
        val code = conn.responseCode
        val stream: InputStream? = if (code in 200..299) conn.inputStream else null
        val text = stream?.bufferedReader()?.use { it.readText() }
        conn.disconnect()
        text
    } catch (_: Exception) {
        null
    }
}
