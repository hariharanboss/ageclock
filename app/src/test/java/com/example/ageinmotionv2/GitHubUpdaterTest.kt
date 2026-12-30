package com.example.ageinmotionv2

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.ageinmotionv2.ui.update.formatReleaseNotes
import com.example.ageinmotionv2.update.GitHubUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdaterTest {

    @Test
    fun parseVersionParts_stripsPrefixesAndSuffixes() {
        assertEquals(listOf(2, 4, 6), GitHubUpdater.parseVersionParts("v2.4.6"))
        assertEquals(listOf(2, 4, 6), GitHubUpdater.parseVersionParts("V2.4.6-beta.1"))
        assertEquals(listOf(3, 0, 1), GitHubUpdater.parseVersionParts(" 3.0.1+build42 "))
        assertEquals(emptyList<Int>(), GitHubUpdater.parseVersionParts(""))
    }

    @Test
    fun isNewerVersion_comparesSemverComponentsCorrectly() {
        assertTrue(GitHubUpdater.isNewerVersion("v2.4.10", "2.4.9"))
        assertTrue(GitHubUpdater.isNewerVersion("v2.4.7", "2.4.6"))
        assertTrue(GitHubUpdater.isNewerVersion("v2.5.0", "2.4.9"))
        assertTrue(GitHubUpdater.isNewerVersion("v3.0", "2.9.9"))
        assertTrue(GitHubUpdater.isNewerVersion("2.4.6.1", "2.4.6"))

        assertFalse(GitHubUpdater.isNewerVersion("v2.4.6", "2.4.6"))
        assertFalse(GitHubUpdater.isNewerVersion("v2.4.5", "2.4.6"))
        assertFalse(GitHubUpdater.isNewerVersion("v1.9.9", "2.0.0"))
        assertFalse(GitHubUpdater.isNewerVersion("", "2.4.6"))
    }

    @Test
    fun parseLatestReleaseJson_extractsApkAndSha256Digest() {
        val json = """
            {
              "tag_name": "v2.4.7",
              "name": "AgeClock v2.4.7",
              "draft": false,
              "prerelease": false,
              "html_url": "https://github.com/hariharanboss/ageclock/releases/tag/v2.4.7",
              "body": "- Added milestone sharing\n- Fixed widget tint",
              "assets": [
                {
                  "name": "checksums.txt",
                  "size": 128,
                  "browser_download_url": "https://example.com/checksums.txt"
                },
                {
                  "name": "AgeClock-v2.4.7.apk",
                  "size": 11612345,
                  "digest": "sha256:ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789",
                  "browser_download_url": "https://github.com/hariharanboss/ageclock/releases/download/v2.4.7/AgeClock-v2.4.7.apk"
                }
              ]
            }
        """.trimIndent()

        val release = GitHubUpdater.parseLatestReleaseJson(json)
        assertNotNull(release)
        assertEquals("v2.4.7", release!!.tagName)
        assertEquals("2.4.7", release.versionName)
        assertEquals("AgeClock v2.4.7", release.title)
        assertEquals("AgeClock-v2.4.7.apk", release.apkName)
        assertEquals(11612345L, release.apkSizeBytes)
        assertEquals(
            "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789",
            release.expectedSha256
        )
        assertEquals(
            "https://github.com/hariharanboss/ageclock/releases/download/v2.4.7/AgeClock-v2.4.7.apk",
            release.apkUrl
        )
    }

    @Test
    fun parseLatestReleaseJson_ignoresDraftsPrereleasesAndMissingApk() {
        val draftJson = """
            {
              "tag_name": "v2.4.7",
              "draft": true,
              "prerelease": false,
              "assets": [{"name": "AgeClock.apk", "browser_download_url": "https://example.com/a.apk"}]
            }
        """.trimIndent()
        assertNull(GitHubUpdater.parseLatestReleaseJson(draftJson))

        val preJson = """
            {
              "tag_name": "v2.4.7-rc1",
              "draft": false,
              "prerelease": true,
              "assets": [{"name": "AgeClock.apk", "browser_download_url": "https://example.com/a.apk"}]
            }
        """.trimIndent()
        assertNull(GitHubUpdater.parseLatestReleaseJson(preJson))

        val noApkJson = """
            {
              "tag_name": "v2.4.7",
              "draft": false,
              "prerelease": false,
              "assets": [{"name": "Source code.zip", "browser_download_url": "https://example.com/src.zip"}]
            }
        """.trimIndent()
        assertNull(GitHubUpdater.parseLatestReleaseJson(noApkJson))
    }

    @Test
    fun formatReleaseNotes_stripsMarkdownMarkersAndAppliesBoldAndCodeSpans() {
        val raw = """
            ## What's New in AgeClock v2.4.9

            - **Clean Release Notes:** Styled inline *updates* and `Check for updates`.
            - View [GitHub](https://github.com/hariharanboss/ageclock)
        """.trimIndent()

        val formatted = formatReleaseNotes(
            markdown = raw,
            headingColor = Color.White,
            emphasisColor = Color.White,
            codeColor = Color.LightGray,
            codeBackground = Color.DarkGray
        )
        val rendered = formatted.text

        assertFalse(rendered.contains("**"))
        assertFalse(rendered.contains("##"))
        assertFalse(rendered.contains("`"))
        assertFalse(rendered.contains("https://"))
        assertTrue(rendered.contains("What's New in AgeClock v2.4.9"))
        assertTrue(rendered.contains("• Clean Release Notes:"))
        assertTrue(rendered.contains("Check for updates"))
        assertTrue(rendered.contains("View GitHub"))

        assertTrue(formatted.spanStyles.any { it.item.fontWeight == FontWeight.SemiBold })
        assertTrue(formatted.spanStyles.any { it.item.fontFamily == FontFamily.Monospace })
    }
}
