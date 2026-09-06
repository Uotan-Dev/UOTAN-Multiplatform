package com.gustate.uotan.uotan_multiplatform.setting

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.about
import uotan_multiplatform.composeapp.generated.resources.domain_name_and_proxy
import uotan_multiplatform.composeapp.generated.resources.setting_icon_about
import uotan_multiplatform.composeapp.generated.resources.setting_icon_domain
import uotan_multiplatform.composeapp.generated.resources.setting_icon_privacy
import uotan_multiplatform.composeapp.generated.resources.setting_icon_service
import uotan_multiplatform.composeapp.generated.resources.setting_icon_theme
import uotan_multiplatform.composeapp.generated.resources.setting_icon_updater
import uotan_multiplatform.composeapp.generated.resources.theme
import uotan_multiplatform.composeapp.generated.resources.updater
import uotan_multiplatform.composeapp.generated.resources.user_agreement_policy
import uotan_multiplatform.composeapp.generated.resources.user_settings

enum class SettingType(
    val route: String,
    val group: Int,
    val groupTitle: String?,
    val icon: DrawableResource,
    val title: StringResource,
    val url: String
) {

    // 第一组设置项
    ABOUT(
        route = "about",
        group = 0,
        groupTitle = null,
        icon = Res.drawable.setting_icon_about,
        title = Res.string.about,
        url = "$route/about/"
    ),
    UPDATER(
        route = "updater",
        group = 0,
        groupTitle = null,
        icon = Res.drawable.setting_icon_updater,
        title = Res.string.updater,
        url = "$route/updater/"
    ),

    // 第二组设置项
    THEME(
        route = "theme",
        group = 1,
        groupTitle = null,
        icon = Res.drawable.setting_icon_theme,
        title = Res.string.theme,
        url = "$route/theme/"
    ),

    // 第三组设置项
    USER(
        route = "user",
        group = 2,
        groupTitle = null,
        icon = Res.drawable.setting_icon_service,
        title = Res.string.user_settings,
        url = "$route/user/"
    ),
    DOMAIN(
        route = "domain",
        group = 2,
        groupTitle = null,
        icon = Res.drawable.setting_icon_domain,
        title = Res.string.domain_name_and_proxy,
        url = "$route/domain/"
    ),

    // 第四组设置项
    PRIVACY(
        route = "privacy",
        group = 3,
        groupTitle = null,
        icon = Res.drawable.setting_icon_privacy,
        title = Res.string.user_agreement_policy,
        url = "$route/privacy/"
    );

    companion object {

        // 从 route 转换到 Type
        fun fromRoute(route: String) = entries.find { it.route == route }

        // 按分组获取
        val groupedSettings = entries.groupBy { it.group }.toMap()

    }

}

private const val route = "/setting"