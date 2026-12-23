package com.smartfinance.planner.domain.updater

/**
 * Latest-release metadata as fetched from GitHub Releases (or a version.json
 * manifest). Contains no secrets — only public download URLs and a checksum.
 */
data class ReleaseInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val sha256: String, // lowercase hex sha256 of the APK
    val notes: String = ""
)

/** Outcome of comparing the installed version with the available release. */
sealed interface UpdateState {
    /** Up to date; no action needed. */
    data object UpToDate : UpdateState

    /** A newer release is available. */
    data class Available(val release: ReleaseInfo) : UpdateState

    /** Could not check (offline/error). [message] is safe to show to the user. */
    data class CheckFailed(val message: String) : UpdateState
}

/**
 * Compares semantic-ish version codes. Higher code = newer. Pure and testable.
 */
fun isNewerVersion(currentCode: Int, release: ReleaseInfo): Boolean =
    release.versionCode > currentCode
