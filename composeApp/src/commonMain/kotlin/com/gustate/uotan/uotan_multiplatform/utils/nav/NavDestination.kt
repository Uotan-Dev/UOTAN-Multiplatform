package com.gustate.uotan.uotan_multiplatform.utils.nav

import kotlinx.serialization.Serializable

@Serializable
sealed class NavDestination(
    val route: String
) {
    @Serializable
    object Welcome: NavDestination(route = "welcome")

    @Serializable
    object Login: NavDestination(route = "login")
    @Serializable
    object QQLogin: NavDestination(route = "login/qq")
    @Serializable
    object WeiboLogin: NavDestination(route = "login/weibo")
    @Serializable
    object XiaomiLogin: NavDestination(route = "login/xiaomi")
    @Serializable
    object LoginTwoStep: NavDestination(route = "login/two_step")

    @Serializable
    data class Privacy(val type: String): NavDestination(route = "privacy/{$type}")

    @Serializable
    object Home: NavDestination(route = "home")

    @Serializable
    object Post: NavDestination(route = "post")

    /** 资源详情使用类型安全 ID 参数，避免列表拼接字符串路由。 */
    @Serializable
    data class ResourceDetail(val resourceId: Long): NavDestination(route = "resource/{$resourceId}")

    /** 资源发布页为独立顶层目的地，由资源页登录入口接入。 */
    @Serializable
    object ResourcePublish: NavDestination(route = "resource/publish")

    @Serializable
    object Search: NavDestination(route = "search")

    @Serializable
    object Messages: NavDestination(route = "messages")

    /** 社区主题详情由 UotanExtra 原生分页接口承接。 */
    @Serializable
    data class ThreadDetail(val threadId: Long): NavDestination(route = "thread/{$threadId}")

    @Serializable
    data class SectionDetail(val nodeId: Long, val title: String): NavDestination(route = "section/{$nodeId}/{$title}")

    @Serializable
    object Admin: NavDestination(route = "admin")

    @Serializable
    object Settings: NavDestination(route = "settings")

    @Serializable
    data class Setting(val type: String): NavDestination(route = "setting/{$type}")
}