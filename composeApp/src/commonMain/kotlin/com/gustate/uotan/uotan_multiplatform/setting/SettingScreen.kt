package com.gustate.uotan.uotan_multiplatform.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.RichOption
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import com.gustate.uotan.uotan_multiplatform.utils.systemTopInsetDp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.logout
import uotan_multiplatform.composeapp.generated.resources.settings

/** 设置根页沿用 ThemeScreen 的折叠顶栏与 Option 分组，并补齐账户状态和退出闭环。 */
@Composable
fun SettingScreen(
    navController: NavController,
    viewModel: SettingViewModel = viewModel { SettingViewModel() },
) {
    val state by viewModel.uiState.collectAsState()
    val screenShadingContext = rememberShadingContext()
    val topBarState = rememberTopBarState()
    var showLogoutConfirm by remember { mutableStateOf(value = false) }

    LaunchedEffect(key1 = viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SettingEffect.LoggedOut -> {
                    navController.navigate(route = NavDestination.Login.route) {
                        popUpTo(route = NavDestination.Settings.route) { inclusive = true }
                    }
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(color = uotanColors.background)
            .shadingSource(
                context = screenShadingContext,
            ),
    ) {
        val wide = maxWidth >= 720.dp
        val grouped = SettingType.groupedSettings.values.toList()
        val contentShadingContext = rememberShadingContext()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .overScrollVertical()
                .nestedScroll(
                    connection = topBarState
                        .nestedScrollConnection
                )
                .shadingSource(
                    context = contentShadingContext
                ),
            contentPadding = PaddingValues(
                top = topBarState.appBarHeight+ systemTopInsetDp(),
                bottom = 24.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "account") {
                OptionGroup(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                    title = "账户",
                    content = listOf(
                        { _ ->
                            RichOption(
                                title = state.profile?.username ?: if (state.userId == null) {
                                    "未登录"
                                } else {
                                    "账户 #${state.userId}"
                                },
                                description = state.profile?.email,
                                rightText = if (state.isCheckingAccount) "同步中" else null,
                                enabled = !state.isCheckingAccount,
                                isNavigation = true,
                                onClick = {
                                    navController.navigate(
                                        route = if (state.userId == null) {
                                            NavDestination.Login.route
                                        } else {
                                            NavDestination.Setting(SettingType.USER.route)
                                        },
                                    )
                                },
                            )
                        },
                    ),
                )
            }
            // 原逻辑逐组纵向渲染；宽屏追加双栏，但分组和入口顺序保持不变。
            if (wide) {
                items(count = (grouped.size + 1) / 2, key = { "row-$it" }) { row ->
                    Row(
                        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(space = 0.dp),
                    ) {
                        SettingGroup(
                            modifier = Modifier.weight(weight = 1f),
                            entries = grouped[row * 2],
                            navController = navController,
                        )
                        val second = grouped.getOrNull(row * 2 + 1)
                        if (second != null) {
                            SettingGroup(
                                modifier = Modifier.weight(weight = 1f),
                                entries = second,
                                navController = navController,
                            )
                        } else {
                            Box(modifier = Modifier.weight(weight = 1f))
                        }
                    }
                }
            } else {
                grouped.forEachIndexed { index, entries ->
                    item(key = "group-$index") {
                        SettingGroup(
                            modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                            entries = entries,
                            navController = navController,
                        )
                    }
                }
            }
            if (state.userId != null) {
                item(key = "logout") {
                    OptionGroup(
                        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                        content = listOf(
                            { _ ->
                                RichOption(
                                    title = stringResource(resource = Res.string.logout),
                                    description = "移除当前设备上的登录令牌与缓存资料",
                                    enabled = !state.isLoggingOut,
                                    isImportant = true,
                                    onClick = { showLogoutConfirm = true },
                                )
                            },
                        ),
                    )
                }
            }
            if (state.isLoggingOut) {
                item(key = "logging-out") {
                    Row(
                        modifier = Modifier.padding(all = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator()
                        Text(text = "正在退出", color = uotanColors.onBackgroundSecondary)
                    }
                }
            }
            item(key = "navigation-inset") {
                Box(modifier = Modifier.navigationBarsPadding())
            }
        }

        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = stringResource(resource = Res.string.settings),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navController.popBackStack() },
        )
    }

    if (showLogoutConfirm) {
        BaseDialog(
            title = "退出登录",
            description = "确认从当前设备退出此账户吗？",
            buttons = listOf(
                DialogButtonConfig(text = "取消", onClick = { showLogoutConfirm = false }),
                DialogButtonConfig(
                    text = "退出",
                    onClick = {
                        showLogoutConfirm = false
                        viewModel.logout()
                    },
                ),
            ),
            shadingContext = screenShadingContext,
            onDismissRequest = { showLogoutConfirm = false },
        )
    }
}

/** 将 SettingType 中保留的旧入口统一渲染为 OptionGroup。 */
@Composable
private fun SettingGroup(
    modifier: Modifier,
    entries: List<SettingType>,
    navController: NavController,
) {
    OptionGroup(
        modifier = modifier,
        content = entries.map { entry ->
            { _ ->
                RichOption(
                    painter = painterResource(resource = entry.icon),
                    title = stringResource(resource = entry.title),
                    isNavigation = true,
                    onClick = {
                        navController.navigate(route = NavDestination.Setting(entry.route))
                    },
                )
            }
        },
    )
}
