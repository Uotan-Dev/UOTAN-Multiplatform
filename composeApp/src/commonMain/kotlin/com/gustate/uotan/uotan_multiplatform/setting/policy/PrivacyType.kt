package com.gustate.uotan.uotan_multiplatform.setting.policy

import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.authorization_agreement
import uotan_multiplatform.composeapp.generated.resources.cookie_terms_of_use
import uotan_multiplatform.composeapp.generated.resources.disclaimers
import uotan_multiplatform.composeapp.generated.resources.points_rule
import uotan_multiplatform.composeapp.generated.resources.privacy_policy
import uotan_multiplatform.composeapp.generated.resources.service_agreement
import uotan_multiplatform.composeapp.generated.resources.user_agreement

@Serializable
enum class PrivacyType(val titleRes: StringResource) {

    POINTS_RULE(titleRes = Res.string.points_rule),

    USER_AGREEMENT(titleRes = Res.string.user_agreement),

    SERVICE_AGREEMENT(titleRes = Res.string.service_agreement),

    AUTHORIZATION_AGREEMENT(titleRes = Res.string.authorization_agreement),

    PRIVACY_POLICY(titleRes = Res.string.privacy_policy),

    DISCLAIMERS(titleRes = Res.string.disclaimers),

    COOKIE_TERMS(titleRes = Res.string.cookie_terms_of_use);

    companion object {

        val rules = listOf(
            POINTS_RULE,
            USER_AGREEMENT,
            SERVICE_AGREEMENT,
            AUTHORIZATION_AGREEMENT
        )

        val legalNotices = listOf(
            PRIVACY_POLICY,
            DISCLAIMERS,
            COOKIE_TERMS
        )

    }
}
