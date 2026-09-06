package com.gustate.uotan.uotan_multiplatform.startup

import com.gustate.uotan.uotan_multiplatform.setting.policy.PrivacyType
import com.gustate.uotan.uotan_multiplatform.startup.login.providerHintResource
import com.gustate.uotan.uotan_multiplatform.startup.welcome.welcomePolicyUrl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import uotan_multiplatform.composeapp.generated.resources.Res

/** 验证欢迎协议与两步提示只映射已有安全目标，不改变鉴权 provider。 */
class StartupUiContractTest {
    @Test
    fun welcomeAgreementUsesOfficialPolicyUrls() {
        assertEquals(PrivacyType.USER_AGREEMENT.url, welcomePolicyUrl(tag = "user"))
        assertEquals(PrivacyType.PRIVACY_POLICY.url, welcomePolicyUrl(tag = "privacy"))
        assertEquals(PrivacyType.DISCLAIMERS.url, welcomePolicyUrl(tag = "disclaimer"))
        assertNull(welcomePolicyUrl(tag = "unknown"))
    }

    @Test
    fun providerHintsCoverKnownAndUnknownTypes() {
        assertEquals(Res.string.two_step_hint_email, providerHintResource(provider = "email"))
        assertEquals(Res.string.two_step_hint_totp, providerHintResource(provider = "totp"))
        assertEquals(Res.string.two_step_hint_backup, providerHintResource(provider = "backup"))
        assertEquals(Res.string.two_step_verification, providerHintResource(provider = "other"))
    }
}
