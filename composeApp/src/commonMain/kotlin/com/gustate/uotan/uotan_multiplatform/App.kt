package com.gustate.uotan.uotan_multiplatform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingStorage
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.setting.domain.restoreConfiguredDomain
import com.gustate.uotan.uotan_multiplatform.ui.theme.UotanTheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.rootShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.toast.TextToast
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavigateHost
import com.gustate.uotan.uotan_multiplatform.utils.net.AuthSessionResolver
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient

@Composable
fun App() {

    // 设置管理
    SettingsManager.init(SettingStorage())
    // 原设置只恢复主题；追加恢复域名，确保网络请求共享同一站点根地址。
    remember { restoreConfiguredDomain() }

    val settingsManager = remember { SettingsManager.instance }
    val currentTheme by settingsManager.themeFlow.collectAsState()
    val currentMonet by settingsManager.monetFlow.collectAsState()

    UotanTheme(
        themeType = currentTheme,
        dynamicColorForce = currentMonet
    ) {

        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        // 启动前异步检测本地登录态, 解析完成前保持纯背景避免欢迎页闪烁
        var startDestination by remember { mutableStateOf<NavDestination?>(value = null) }

        LaunchedEffect(key1 = Unit) {
            val loggedInUserId = AuthSessionResolver.resolveLoggedInUserId()
            startDestination = if (loggedInUserId != null) {
                NavDestination.Home
            } else {
                NavDestination.Welcome
            }
        }

        LaunchedEffect(key1 = Unit) {
            SnackbarManager.messagesFlow().collect { msg ->
                val result = snackbarHostState.showSnackbar(
                    message = msg.message,
                    actionLabel = msg.action,
                    duration = msg.duration
                )
                if (result == SnackbarResult.ActionPerformed) {
                    msg.onAction?.invoke()
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val isLargeScreen = maxWidth >= 600.dp
            val resolvedStartDestination = startDestination
            if (resolvedStartDestination == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = uotanColors.background)
                )
            } else {
                NavigateHost(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadingSource(
                            context = rootShadingContext
                        ),
                    navController = navController,
                    startDestination = resolvedStartDestination,
                    settingsManager = settingsManager
                )
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(
                        alignment =
                            if (isLargeScreen) Alignment.BottomEnd
                            else Alignment.BottomCenter
                    )
            ) {
                TextToast(
                    message = snackbarHostState
                        .currentSnackbarData
                        ?.visuals
                        ?.message
                        ?: "",
                    isLargeScreen = isLargeScreen,
                    shadingContext = rootShadingContext
                )
            }
        }
    }
}