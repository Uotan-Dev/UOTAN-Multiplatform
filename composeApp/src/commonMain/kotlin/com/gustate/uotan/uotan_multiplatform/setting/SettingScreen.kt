package com.gustate.uotan.uotan_multiplatform.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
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

/**
 * 设置根页只展示已经闭环的真实页面。
 * 旧版用户资料与域名入口依赖尚未迁移的安全契约，因此在契约补齐前不暴露空路由。
 */
@Composable
fun SettingScreen(
    hazeState: HazeState,
    navController: NavController,
) {
    val topBarState = rememberTopBarState()
    Box(modifier = Modifier.fillMaxSize().background(color = uotanColors.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = scrollableHeight, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SettingType.availableGroupedSettings.forEach { (group, items) ->
                item(key = "setting-group-$group") {
                    OptionGroup(
                        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                        content = items.map { entry ->
                            { _ ->
                                RichOption(
                                    painter = painterResource(resource = entry.icon),
                                    title = stringResource(resource = entry.title),
                                    isNavigation = true,
                                    onClick = {
                                        navController.navigate(
                                            route = NavDestination.Setting(type = entry.route),
                                        )
                                    },
                                )
                            }
                        },
                    )
                }
            }
        }

        TopAppBar(
            hazeState = hazeState,
            topBarState = topBarState,
            title = stringResource(resource = Res.string.settings),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navController.popBackStack() },
        )
    }
}
