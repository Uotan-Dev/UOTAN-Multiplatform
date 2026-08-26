package com.gustate.uotan.uotan_multiplatform

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.app_name
import uotan_multiplatform.composeapp.generated.resources.uotan_uo_square_logo

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = stringResource(resource = Res.string.app_name),
        icon = painterResource(resource = Res.drawable.uotan_uo_square_logo)
    ) {
        /*WindowStyle(
            isDarkTheme = isSystemInDarkTheme(),
            backdropType = WindowBackdrop.Mica,
            frameStyle = WindowFrameStyle(cornerPreference = WindowCornerPreference.ROUNDED),
        )*/
        App()
    }
}