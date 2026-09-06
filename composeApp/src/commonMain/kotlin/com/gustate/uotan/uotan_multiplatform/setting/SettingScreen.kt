package com.gustate.uotan.uotan_multiplatform.setting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.RichOption
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.settings

@Composable
fun SettingScreen(
    hazeState: HazeState,
    navController: NavController
) {
    val topBarState = rememberTopBarState()
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Spacer(
            modifier = Modifier
                .statusBarsPadding()
                .height(height = scrollableHeight)
        )
        SettingType.groupedSettings.forEach { (_, items) ->
            OptionGroup(
                content = items.map { entry ->
                    { shape ->
                        RichOption(
                            painter = painterResource(entry.icon),
                            title = stringResource(entry.title),
                            isNavigation = true,
                            onClick = {
                                when (entry) {
                                    SettingType.ABOUT -> {
                                        navController.navigate(route = NavDestination.Setting(type = SettingType.ABOUT.route))
                                    }
                                    SettingType.THEME -> {
                                        navController.navigate(route = NavDestination.Setting(type = SettingType.THEME.route))
                                    }
                                    SettingType.UPDATER -> {
                                        navController.navigate(route = NavDestination.Setting(type = SettingType.UPDATER.route))
                                    }
                                    SettingType.PRIVACY -> {
                                        navController.navigate(route = NavDestination.Setting(type = SettingType.PRIVACY.route))
                                    }
                                    else -> {}
                                }
                            }
                        )
                    }
                }
            )
        }
    }

    TopAppBar(
        hazeState = hazeState,
        topBarState = topBarState,
        title = stringResource(resource = Res.string.settings),
        expandHeight = scrollableHeight,
        onLeftIconClick = {   }
    )
}