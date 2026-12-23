package com.smartfinance.planner.domain.updater

import com.smartfinance.planner.data.updater.GithubReleaseSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateLogicTest {

    // ---- version comparison ----

    @Test
    fun `newer version code returns true`() {
        assertTrue(isNewerVersion(1, ReleaseInfo(2, "2.0", "url", "sha")))
    }

    @Test
    fun `equal version code is not newer`() {
        assertFalse(isNewerVersion(3, ReleaseInfo(3, "3.0", "url", "sha")))
    }

    @Test
    fun `older version code returns false`() {
        assertFalse(isNewerVersion(5, ReleaseInfo(4, "4.0", "url", "sha")))
    }

    // ---- sha256 hex ----

    @Test
    fun `sha256Hex of empty bytes is the known vector`() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            sha256Hex(ByteArray(0))
        )
    }

    @Test
    fun `sha256Hex of single byte is deterministic lowercase hex`() {
        val h = sha256Hex(byteArrayOf(0x61)) // "a"
        assertEquals(64, h.length)
        assertEquals("ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb", h)
    }

    // ---- sha256 verification ----

    @Test
    fun `verifySha256 accepts matching lowercase hex`() {
        val h = sha256Hex("hello".toByteArray())
        assertTrue(verifySha256(h, h))
    }

    @Test
    fun `verifySha256 accepts uppercase expected checksum`() {
        val h = sha256Hex("hello".toByteArray())
        assertTrue(verifySha256(h.uppercase(), h))
    }

    @Test
    fun `verifySha256 trims whitespace`() {
        val h = sha256Hex("hello".toByteArray())
        assertTrue(verifySha256("  $h  ", h))
    }

    @Test
    fun `verifySha256 rejects mismatch`() {
        assertFalse(verifySha256(sha256Hex("hello".toByteArray()), sha256Hex("world".toByteArray())))
    }

    @Test
    fun `verifySha256 rejects wrong length`() {
        assertFalse(verifySha256("abcd", sha256Hex("hello".toByteArray())))
    }

    @Test
    fun `verifySha256 rejects non-hex characters`() {
        val h = sha256Hex("hello".toByteArray())
        assertFalse(verifySha256("z".repeat(64), h))
        assertFalse(verifySha256(h, "g".repeat(64)))
    }

    @Test
    fun `verifySha256 rejects empty checksum`() {
        assertFalse(verifySha256("", sha256Hex("hello".toByteArray())))
    }

    // ---- github release JSON parsing (pure) ----

    private val sampleJson = """
    {
      "tag_name": "v1.2.3",
      "name": "1.2.3",
      "body": "What's new",
      "assets": [
        { "name": "app-debug.apk", "browser_download_url": "https://example.com/app-debug.apk" }
      ]
    }
    """.trimIndent()

    @Test
    fun `parseReleaseJson derives versionCode and picks apk asset`() {
        val release = GithubReleaseSource.parseReleaseJson(sampleJson, fallbackVersionCode = 1)
            ?: error("expected a parsed release")
        assertEquals(10203, release.versionCode) // 1*10000 + 2*100 + 3
        assertEquals("1.2.3", release.versionName)
        assertEquals("https://example.com/app-debug.apk", release.apkUrl)
        assertTrue(release.sha256.isEmpty()) // checksum is out-of-band
    }

    @Test
    fun `parseReleaseJson handles tag without v prefix`() {
        val json = sampleJson.replace("\"v1.2.3\"", "\"1.2.3\"")
        val release = GithubReleaseSource.parseReleaseJson(json, fallbackVersionCode = 1)
        assertNotNull(release)
        assertEquals(10203, release!!.versionCode)
    }

    @Test
    fun `parseReleaseJson returns null when no apk asset`() {
        val json = """{"tag_name":"v1.0.0","assets":[{"name":"README.md","browser_download_url":"https://x"}]}"""
        assertNull(GithubReleaseSource.parseReleaseJson(json, fallbackVersionCode = 1))
    }

    @Test
    fun `parseReleaseJson returns null on malformed json`() {
        assertNull(GithubReleaseSource.parseReleaseJson("{not json", fallbackVersionCode = 1))
    }

    @Test
    fun `parseReleaseJson returns null for unparseable tag`() {
        val json = """{"tag_name":"release","assets":[{"name":"app-debug.apk","browser_download_url":"https://x/y.apk"}]}"""
        assertNull(GithubReleaseSource.parseReleaseJson(json, fallbackVersionCode = 1))
    }
}
