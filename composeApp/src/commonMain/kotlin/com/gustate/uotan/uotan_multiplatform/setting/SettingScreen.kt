package com.gustate.uotan.uotan_multiplatform.setting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.UotanTheme
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.TopAppBarFold
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.rememberFoldingTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.weight.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.weight.option.RichOption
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
    val topBarState = rememberFoldingTopBarState()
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
                                    SettingType.THEME -> {
                                        navController.navigate(route = NavDestination.Setting(type = SettingType.THEME.route))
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

    TopAppBarFold(
        hazeState = hazeState,
        title = stringResource(resource = Res.string.settings),
        expandHeight = scrollableHeight,
        toolbarOffsetPx = topBarState.toolbarOffsetPx,
        onLeftIconClick = {   }
    )
}