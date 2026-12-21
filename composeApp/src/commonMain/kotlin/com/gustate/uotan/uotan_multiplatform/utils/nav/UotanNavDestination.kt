package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.navigation3.runtime.NavKey
import com.gustate.uotan.uotan_multiplatform.setting.SettingType
import com.gustate.uotan.uotan_multiplatform.setting.policy.PrivacyType
import kotlinx.serialization.Serializable

@Serializable
sealed interface UotanNavDestination: NavKey {

    @Serializable
    data object Welcome: UotanNavDestination

    @Serializable
    data object Login: UotanNavDestination
    @Serializable
    data object QQLogin: UotanNavDestination
    @Serializable
    data object WeiboLogin: UotanNavDestination
    @Serializable
    data object XiaomiLogin: UotanNavDestination
    @Serializable
    data object LoginTwoStep: UotanNavDestination

    @Serializable
    data class Privacy(val type: PrivacyType): UotanNavDestination

    @Serializable
    data object Home: UotanNavDestination

    @Serializable
    data object Post: UotanNavDestination

    /** 资源详情使用类型安全 ID 参数，避免列表拼接字符串路由。 */
    @Serializable
    data class ResourceDetail(val resourceId: Long): UotanNavDestination

    /** 资源发布页为独立顶层目的地，由资源页登录入口接入。 */
    @Serializable
    data object ResourcePublish: UotanNavDestination

    @Serializable
    data object Search: UotanNavDestination

    @Serializable
    data object Messages: UotanNavDestination

    /** 社区主题详情由 UotanExtra 原生分页接口承接。 */
    @Serializable
    data class ThreadDetail(val threadId: Long): UotanNavDestination

    @Serializable
    data class SectionDetail(
        val nodeId: Long,
        val title: String
    ): UotanNavDestination

    @Serializable
    data object Admin: UotanNavDestination

    @Serializable
    data object Settings: UotanNavDestination

    @Serializable
    data class Setting(val type: SettingType): UotanNavDestination
}