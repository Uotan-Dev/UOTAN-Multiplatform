package com.gustate.uotan.uotan_multiplatform.setting.policy

import org.jetbrains.compose.resources.StringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.authorization_agreement
import uotan_multiplatform.composeapp.generated.resources.cookie_terms_of_use
import uotan_multiplatform.composeapp.generated.resources.disclaimers
import uotan_multiplatform.composeapp.generated.resources.points_rule
import uotan_multiplatform.composeapp.generated.resources.privacy_policy
import uotan_multiplatform.composeapp.generated.resources.service_agreement
import uotan_multiplatform.composeapp.generated.resources.user_agreement

enum class PrivacyType(
    val route: String,
    val titleRes: StringResource,
    val url: String
) {

    POINTS_RULE(
        route = "points_rule",
        titleRes = Res.string.points_rule,
        url = "/help/jfgz/"
    ),
    USER_AGREEMENT(
        route = "user_agreement",
        titleRes = Res.string.user_agreement,
        url = "/help/yhgy/"
    ),
    SERVICE_AGREEMENT(
        route = "service_agreement",
        titleRes = Res.string.service_agreement,
        url = "/help/terms/"
    ),
    AUTHORIZATION_AGREEMENT(
        route = "authorization_agreement",
        titleRes = Res.string.authorization_agreement,
        url = "/help/sqxy/"
    ),
    PRIVACY_POLICY(
        route = "privacy_policy",
        titleRes = Res.string.privacy_policy,
        url = "/help/privacy-policy/"
    ),
    DISCLAIMERS(
        route = "disclaimers",
        titleRes = Res.string.disclaimers,
        url = "/help/mzsm/"
    ),
    COOKIE_TERMS(
        route = "cookie_terms_of_use",
        titleRes = Res.string.cookie_terms_of_use,
        url = "/help/cookies/"
    );

    companion object {
        fun fromRoute(route: String): PrivacyType? {
            return entries.find { it.route == route }
        }
    }

}