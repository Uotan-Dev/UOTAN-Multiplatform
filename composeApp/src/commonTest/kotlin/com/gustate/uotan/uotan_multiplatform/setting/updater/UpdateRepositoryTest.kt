package com.gustate.uotan.uotan_multiplatform.setting.updater

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** 锁定旧项目真实 update.json 字段与下载地址安全边界。 */
class UpdateRepositoryTest {
    @Test
    fun parsesRealMetadataContract() = runTest {
        val metadata = UpdateRepository(request = { fixture }).fetchMetadata()
        assertEquals(expected = 1041L, actual = metadata.latestVersionCode)
        assertEquals(expected = "1.0.4.1 Beta", actual = metadata.latestVersionName)
        assertEquals(expected = "界面", actual = metadata.versions.single().changelog.single().category)
    }

    @Test
    fun acceptsOnlyProjectGithubHttpsRelease() {
        assertTrue(
            isSafeDownloadUrl(
                "https://github.com/Uotan-Dev/UOTAN-for-Android/releases/download/v1/app.apk",
            ),
        )
        assertFalse(isSafeDownloadUrl("http://github.com/Uotan-Dev/UOTAN-for-Android/releases/download/v1/app.apk"))
        assertFalse(isSafeDownloadUrl("https://example.com/app.apk"))
        assertFalse(isSafeDownloadUrl("https://github.com.evil.example/Uotan-Dev/UOTAN-for-Android/releases/download/v1/app.apk"))
    }

    @Test
    fun rejectsUnsafeDownloadFromMetadata() = runTest {
        assertFailsWith<IllegalArgumentException> {
            UpdateRepository(request = { fixture.replace("https://github.com/", "http://example.com/") })
                .fetchMetadata()
        }
    }

    private companion object {
        val fixture = """
            {
              "latest_version_name":"1.0.4.1 Beta",
              "latest_version_code":1041,
              "latest_version_download_url":"https://github.com/Uotan-Dev/UOTAN-for-Android/releases/download/v1.0.4.1/app-release.apk",
              "version_channel":"Beta",
              "versions":[{"version_name":"1.0.4.1","version_code":1041,"update_date":"2026-04-03","update_log":[{"type":"界面","content":"优化界面"}]}],
              "min_support_version":1004,
              "force_update_versions":[1002]
            }
        """.trimIndent()
    }
}
