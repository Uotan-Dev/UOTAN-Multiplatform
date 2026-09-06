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

/** 设置项及其稳定路由；[available] 表示目标页已经完成真实闭环。 */
enum class SettingType(
    val route: String,
    val group: Int,
    val icon: DrawableResource,
    val title: StringResource,
    val available: Boolean,
) {
    ABOUT(
        route = "about",
        group = 0,
        icon = Res.drawable.setting_icon_about,
        title = Res.string.about,
        available = true,
    ),
    UPDATER(
        route = "updater",
        group = 0,
        icon = Res.drawable.setting_icon_updater,
        title = Res.string.updater,
        available = true,
    ),
    THEME(
        route = "theme",
        group = 1,
        icon = Res.drawable.setting_icon_theme,
        title = Res.string.theme,
        available = true,
    ),
    USER(
        route = "user",
        group = 2,
        icon = Res.drawable.setting_icon_service,
        title = Res.string.user_settings,
        available = false,
    ),
    DOMAIN(
        route = "domain",
        group = 2,
        icon = Res.drawable.setting_icon_domain,
        title = Res.string.domain_name_and_proxy,
        available = false,
    ),
    PRIVACY(
        route = "privacy",
        group = 3,
        icon = Res.drawable.setting_icon_privacy,
        title = Res.string.user_agreement_policy,
        available = true,
    ),
    ;

    companion object {
        /** 未知或尚未闭环的设置路由均不进入页面分发。 */
        fun fromAvailableRoute(route: String): SettingType? = entries.find { it.route == route && it.available }

        /** 根页只按旧版顺序呈现可用入口，避免用空点击或假功能凑数。 */
        val availableGroupedSettings: Map<Int, List<SettingType>> = entries
            .filter(SettingType::available)
            .groupBy(SettingType::group)
    }
}
