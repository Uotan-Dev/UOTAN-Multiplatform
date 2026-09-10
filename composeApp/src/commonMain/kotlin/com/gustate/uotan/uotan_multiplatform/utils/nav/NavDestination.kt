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

    @Serializable
    object Search: NavDestination(route = "search")

    @Serializable
    data class SectionDetail(val nodeId: Long, val title: String): NavDestination(route = "section/{$nodeId}/{$title}")

    @Serializable
    object Admin: NavDestination(route = "admin")

    @Serializable
    object Settings: NavDestination(route = "settings")

    @Serializable
    data class Setting(val type: String): NavDestination(route = "setting/{$type}")
}