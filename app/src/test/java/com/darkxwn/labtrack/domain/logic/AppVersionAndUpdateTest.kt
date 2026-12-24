package com.darkxwn.labtrack.domain.logic

import com.darkxwn.labtrack.domain.update.ApkAssetInfo
import com.darkxwn.labtrack.domain.update.AppReleaseInfo
import com.darkxwn.labtrack.domain.update.AppVersion
import com.darkxwn.labtrack.domain.update.ReleaseSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionAndUpdateTest {

    @Test
    fun comparesSemverAndPreReleases() {
        val v010 = AppVersion.parse("v0.1.0")!!
        val v020Pre = AppVersion.parse("v0.2.0-pre.1")!!
        val v020 = AppVersion.parse("0.2.0")!!

        assertTrue(v020Pre > v010)
        assertTrue(v020 > v020Pre)
        assertTrue(v020Pre.isPreRelease)
    }

    @Test
    fun filtersNewerReleasesByChannel() {
        val current = AppVersion.parse("0.1.0")!!
        val asset = ApkAssetInfo("labtrack-universal.apk", "https://example.com/app.apk", 1024L)
        val releases = listOf(
            AppReleaseInfo("v0.1.0", AppVersion.parse("0.1.0")!!, false, "", "", asset),
            AppReleaseInfo("v0.2.0-pre.1", AppVersion.parse("0.2.0-pre.1")!!, true, "", "", asset),
            AppReleaseInfo("v0.1.5", AppVersion.parse("0.1.5")!!, false, "", "", asset)
        )
        val stableOnly = ReleaseSelector.filterNewerReleases(releases, current, includePreReleases = false)
        assertEquals(listOf("v0.1.5"), stableOnly.map { it.tagName })

        val withPre = ReleaseSelector.filterNewerReleases(releases, current, includePreReleases = true)
        assertEquals(listOf("v0.2.0-pre.1", "v0.1.5"), withPre.map { it.tagName })
    }

    @Test
    fun selectsMatchingAbiApkOrUniversal() {
        val assets = listOf(
            ApkAssetInfo("labtrack-armeabi-v7a.apk", "u1", 100),
            ApkAssetInfo("labtrack-arm64-v8a.apk", "u2", 100),
            ApkAssetInfo("labtrack-universal.apk", "u3", 100)
        )
        assertEquals("labtrack-arm64-v8a.apk", ReleaseSelector.selectApkAsset(assets, arrayOf("arm64-v8a"))?.name)
        assertEquals("labtrack-universal.apk", ReleaseSelector.selectApkAsset(assets, arrayOf("mips"))?.name)
    }
}
