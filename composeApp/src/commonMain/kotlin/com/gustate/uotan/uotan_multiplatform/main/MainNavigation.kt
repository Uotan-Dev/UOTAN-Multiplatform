package com.gustate.uotan.uotan_multiplatform.main

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.home
import uotan_multiplatform.composeapp.generated.resources.me
import uotan_multiplatform.composeapp.generated.resources.message
import uotan_multiplatform.composeapp.generated.resources.nav_ic_home
import uotan_multiplatform.composeapp.generated.resources.nav_ic_message
import uotan_multiplatform.composeapp.generated.resources.nav_ic_me
import uotan_multiplatform.composeapp.generated.resources.nav_ic_res
import uotan_multiplatform.composeapp.generated.resources.nav_ic_section
import uotan_multiplatform.composeapp.generated.resources.resource
import uotan_multiplatform.composeapp.generated.resources.section

enum class MainNavigation(
    val label: StringResource,
    val icon: DrawableResource
) {
    HOME(
        label = Res.string.home,
        icon = Res.drawable.nav_ic_home
    ),
    SECTION(
        label = Res.string.section,
        icon = Res.drawable.nav_ic_section
    ),
    MESSAGE(
        label = Res.string.message,
        icon = Res.drawable.nav_ic_message
    ),
    RES(
        label = Res.string.resource,
        icon = Res.drawable.nav_ic_res
    ),
    ME(
        label = Res.string.me,
        icon = Res.drawable.nav_ic_me
    )
}