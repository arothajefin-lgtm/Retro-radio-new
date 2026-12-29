package com.example

import com.example.update.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun `normalizeVersion strips leading v prefix and whitespace`() {
        assertEquals("1.14", AppUpdateChecker.normalizeVersion("v1.14"))
        assertEquals("2.0.1", AppUpdateChecker.normalizeVersion(" V2.0.1 "))
        assertEquals("1.0", AppUpdateChecker.normalizeVersion("1.0"))
    }

    @Test
    fun `isNewerVersion compares semantic versions accurately`() {
        assertTrue(AppUpdateChecker.isNewerVersion("v1.14", "1.0"))
        assertTrue(AppUpdateChecker.isNewerVersion("v1.10.0", "1.2.9"))
        assertTrue(AppUpdateChecker.isNewerVersion("1.0.1", "1.0"))
        assertTrue(AppUpdateChecker.isNewerVersion("v2.0", "1.99.99"))
        assertTrue(AppUpdateChecker.isNewerVersion("1.2.0", "1.2.0-beta.1"))

        assertFalse(AppUpdateChecker.isNewerVersion("v1.0", "1.0"))
        assertFalse(AppUpdateChecker.isNewerVersion("v1.0.0", "1.0"))
        assertFalse(AppUpdateChecker.isNewerVersion("v0.9.9", "1.0"))
        assertFalse(AppUpdateChecker.isNewerVersion("v1.2.0-alpha", "1.2.0"))
        assertFalse(AppUpdateChecker.isNewerVersion("invalid", "1.0"))
    }

    @Test
    fun `isValidDownloadUrl restricts to HTTPS GitHub hosts`() {
        assertTrue(
            AppUpdateChecker.isValidDownloadUrl(
                "https://github.com/arothajefin-lgtm/Retro-radio-new/releases/download/v1.1/app-debug.apk"
            )
        )
        assertTrue(
            AppUpdateChecker.isValidDownloadUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/123/app.apk"
            )
        )
        assertFalse(
            AppUpdateChecker.isValidDownloadUrl(
                "http://github.com/arothajefin-lgtm/Retro-radio-new/releases/download/v1.1/app.apk"
            )
        )
        assertFalse(
            AppUpdateChecker.isValidDownloadUrl(
                "https://evil.example.com/app.apk"
            )
        )
    }

    @Test
    fun `sanitizeApkFileName removes path traversal characters`() {
        assertEquals(
            "RetroRadio-1.2.apk",
            AppUpdateChecker.sanitizeApkFileName("../../RetroRadio-1.2.apk", "1.2")
        )
        assertEquals(
            "app_release.apk",
            AppUpdateChecker.sanitizeApkFileName("app release.apk", "1.2")
        )
        assertEquals(
            "RetroRadio-1.2.apk",
            AppUpdateChecker.sanitizeApkFileName("../.apk", "1.2")
        )
    }
}
