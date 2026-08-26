package com.gustate.uotan.uotan_multiplatform.startup.login

enum class LoginRoute(
    val route: String
) {

    NORMAL(
        route = "normal"
    ),
    TWO_STEP(
        route = "two_step"
    ),
    QQ(
        route = "qq"
    ),
    WEIBO(
        route = "weibo"
    ),
    XIAOMI(
        route = "xiaomi"
    );

    companion object {
        fun fromRoute(route: String): LoginRoute? {
            return entries.find { it.route == route }
        }
    }

}