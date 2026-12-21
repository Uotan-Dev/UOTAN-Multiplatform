package com.gustate.uotan.uotan_multiplatform.setting.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.Menu
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.MenuOption
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.SwitchOption
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.dynamic_color_theme
import uotan_multiplatform.composeapp.generated.resources.theme

/** 三主题与动态取色设置；保留原 Option 逻辑并补齐统一背景和返回行为。 */
@Composable
fun ThemeScreen(
    settingsManager: SettingsManager,
    navBackStack: UotanNavBackStack
) {
    val scrollState = rememberScrollState()
    val topBarState = rememberTopBarState()
    val viewModel = viewModel { ThemeViewModel(settingsManager) }
    val state = viewModel.uiState.value
    val menuThemeList = ThemeType.entries.map { Menu(title = it.themeName) }

    Box(modifier = Modifier.fillMaxSize().background(color = uotanColors.background)) {
        val contentShadingContext = rememberShadingContext()
        Column(
            modifier = Modifier.fillMaxSize()
                .overScrollVertical()
                .nestedScroll(connection = topBarState.nestedScrollConnection)
                .verticalScroll(
                    state = scrollState,
                    flingBehavior = rememberOverscrollFlingBehavior { scrollState },
                )
                .shadingSource(
                    context = contentShadingContext
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(
                modifier = Modifier.statusBarsPadding().height(height = topBarState.appBarHeight),
            )
            // 原页面的主题菜单与动态色开关保持同组，仅补宽屏内容上限。
            OptionGroup(
                modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                content = listOf(
                    { _ ->
                        MenuOption(
                            title = stringResource(resource = Res.string.theme),
                            selectedMenuIndex = state.themeType.themeCode,
                            menus = menuThemeList,
                            onMenuIndexChanged = { index ->
                                viewModel.updateTheme(themeType = ThemeType.fromThemeCode(index))
                            },
                        )
                    },
                    { _ ->
                        SwitchOption(
                            title = stringResource(resource = Res.string.dynamic_color_theme),
                            checked = state.dynamicColor,
                            onCheckedChange = viewModel::updateDynamicColor,
                        )
                    },
                ),
            )
        }

        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = stringResource(resource = Res.string.theme),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }
}
