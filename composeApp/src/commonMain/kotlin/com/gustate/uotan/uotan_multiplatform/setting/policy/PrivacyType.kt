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

private const val OFFICIAL_HELP_ROOT = "https://www.uotan.cn/help/"

/** 旧页面七类协议的稳定路由、标题和官方 HTTPS 原文地址。 */
enum class PrivacyType(
    val route: String,
    val titleRes: StringResource,
    val url: String,
) {
    POINTS_RULE("points_rule", Res.string.points_rule, "${OFFICIAL_HELP_ROOT}jfgz/"),
    USER_AGREEMENT("user_agreement", Res.string.user_agreement, "${OFFICIAL_HELP_ROOT}yhgy/"),
    SERVICE_AGREEMENT("service_agreement", Res.string.service_agreement, "${OFFICIAL_HELP_ROOT}terms/"),
    AUTHORIZATION_AGREEMENT(
        "authorization_agreement",
        Res.string.authorization_agreement,
        "${OFFICIAL_HELP_ROOT}sqxy/",
    ),
    PRIVACY_POLICY("privacy_policy", Res.string.privacy_policy, "${OFFICIAL_HELP_ROOT}privacy-policy/"),
    DISCLAIMERS("disclaimers", Res.string.disclaimers, "${OFFICIAL_HELP_ROOT}mzsm/"),
    COOKIE_TERMS("cookie_terms_of_use", Res.string.cookie_terms_of_use, "${OFFICIAL_HELP_ROOT}cookies/"),
    ;

    companion object {
        val rules = listOf(POINTS_RULE, USER_AGREEMENT, SERVICE_AGREEMENT, AUTHORIZATION_AGREEMENT)
        val legalNotices = listOf(PRIVACY_POLICY, DISCLAIMERS, COOKIE_TERMS)

        /** 对未知路由返回空值，防止错误协议类型被静默映射为其他页面。 */
        fun fromRoute(route: String): PrivacyType? = entries.find { it.route == route }
    }
}
