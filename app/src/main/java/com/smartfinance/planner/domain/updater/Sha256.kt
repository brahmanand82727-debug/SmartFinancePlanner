package com.smartfinance.planner.domain.updater

import java.security.MessageDigest

/** Hex SHA-256 of [bytes]. Pure and unit-testable. */
fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
}

/**
 * Constant-time-ish comparison of two lowercase hex sha256 strings.
 * Returns true only when both normalize to the same 64-char lowercase hex.
 */
fun verifySha256(expectedHex: String, actualHex: String): Boolean {
    val a = expectedHex.trim().lowercase()
    val b = actualHex.trim().lowercase()
    if (a.length != 64 || b.length != 64) return false
    if (!a.all { it in '0'..'9' || it in 'a'..'f' } || !b.all { it in '0'..'9' || it in 'a'..'f' }) {
        return false
    }
    var diff = 0
    for (i in a.indices) diff = diff or (a[i].code xor b[i].code)
    return diff == 0
}
