package com.gustate.uotan.uotan_multiplatform.setting

import kotlinx.serialization.Serializable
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

@Serializable
enum class SettingType(
    val group: Int,
    val groupTitle: String?,
    val icon: DrawableResource,
    val title: StringResource,
) {

    // 第一组设置项
    ABOUT(
        group = 0,
        groupTitle = null,
        icon = Res.drawable.setting_icon_about,
        title = Res.string.about
    ),
    UPDATER(
        group = 0,
        groupTitle = null,
        icon = Res.drawable.setting_icon_updater,
        title = Res.string.updater
    ),

    // 第二组设置项
    THEME(
        group = 1,
        groupTitle = null,
        icon = Res.drawable.setting_icon_theme,
        title = Res.string.theme
    ),

    // 第三组设置项
    USER(
        group = 2,
        groupTitle = null,
        icon = Res.drawable.setting_icon_service,
        title = Res.string.user_settings
    ),
    DOMAIN(
        group = 2,
        groupTitle = null,
        icon = Res.drawable.setting_icon_domain,
        title = Res.string.domain_name_and_proxy
    ),

    // 第四组设置项
    PRIVACY(
        group = 3,
        groupTitle = null,
        icon = Res.drawable.setting_icon_privacy,
        title = Res.string.user_agreement_policy
    );

    companion object {

        // 按分组获取
        val groupedSettings = entries.groupBy { it.group }.toMap()

    }

}