package com.gustate.uotan.uotan_multiplatform.setting.theme

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gustate.uotan.uotan_multiplatform.setting.SettingType
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.UotanTheme
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.TopAppBarFold
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.rememberFoldingTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.weight.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.weight.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.ui.weight.option.Menu
import com.gustate.uotan.uotan_multiplatform.ui.weight.option.MenuOption
import com.gustate.uotan.uotan_multiplatform.ui.weight.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.weight.option.RichOption
import com.gustate.uotan.uotan_multiplatform.ui.weight.option.SwitchOption
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.dynamic_color_theme
import uotan_multiplatform.composeapp.generated.resources.settings
import uotan_multiplatform.composeapp.generated.resources.theme
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.listOf

@Composable
fun ThemeScreen(
    settingsManager: SettingsManager
) {

    val scrollState = rememberScrollState()
    val topBarState = rememberFoldingTopBarState()
    val hazeState = rememberHazeState()
    val viewModel = viewModel { ThemeViewModel(settingsManager) }

    val menuThemeList = mutableListOf<Menu>()
    ThemeType.entries.forEach {
        menuThemeList.add(
            Menu(title = it.themeName)
        )
    }

    Column(
        modifier = Modifier
            .hazeSource(state = hazeState)
            .fillMaxSize()
            .overScrollVertical()
            .nestedScroll(connection = topBarState.nestedScrollConnection)
            .verticalScroll(
                state = scrollState,
                flingBehavior = rememberOverscrollFlingBehavior { scrollState }
            ),
    ) {
        Spacer(
            modifier = Modifier
                .statusBarsPadding()
                .height(height = topBarState.appBarHeight)
        )
        OptionGroup(
            content = listOf(
                {
                    MenuOption(
                        title = stringResource(resource = Res.string.theme),
                        selectedMenuIndex = viewModel.uiState.value.themeType.themeCode,
                        menus = menuThemeList,
                        onMenuIndexChanged = { index ->
                            viewModel.updateTheme(themeType = ThemeType.fromThemeCode(index))
                        }
                    )
                },
                { shape ->
                    SwitchOption(
                        title = stringResource(resource = Res.string.dynamic_color_theme),
                        checked = viewModel.uiState.value.dynamicColor,
                        onCheckedChange = { viewModel.updateDynamicColor(it) }
                    )
                }
            )
        )
    }

    TopAppBarFold(
        hazeState = hazeState,
        title = stringResource(resource = Res.string.theme),
        expandHeight = scrollableHeight,
        toolbarOffsetPx = topBarState.toolbarOffsetPx,
        onLeftIconClick = {}
    )
}