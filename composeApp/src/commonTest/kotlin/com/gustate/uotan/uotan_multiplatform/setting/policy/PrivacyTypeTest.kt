package com.gustate.uotan.uotan_multiplatform.setting.policy

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** 锁定七项旧协议路由与官方 HTTPS 安全边界。 */
class PrivacyTypeTest {
    @Test
    fun keepsAllLegacyPolicyRoutes() {
        assertEquals(expected = 4, actual = PrivacyType.rules.size)
        assertEquals(expected = 3, actual = PrivacyType.legalNotices.size)
        assertEquals(expected = PrivacyType.PRIVACY_POLICY, actual = PrivacyType.fromRoute("privacy_policy"))
        assertNull(actual = PrivacyType.fromRoute("unknown"))
    }

    @Test
    fun allDocumentsUseOfficialHttpsHost() {
        PrivacyType.entries.forEach { type ->
            assertTrue(type.url.startsWith("https://www.uotan.cn/help/"), type.url)
        }
    }
}
