package com.gustate.uotan.uotan_multiplatform.setting.domain

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.RichOption
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.SwitchOption
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import dev.chrisbanes.haze.HazeState

/** 域名设置页；保留旧页自定义域名意图，不迁移不安全的 SSL 校验禁用开关。 */
@Composable
fun DomainScreen(
    navBackStack: UotanNavBackStack,
    viewModel: DomainViewModel = viewModel { DomainViewModel() },
) {
    val state by viewModel.uiState.collectAsState()
    val topBarState = rememberTopBarState()
    val screenShadingContext = rememberShadingContext()
    var showEditor by remember { mutableStateOf(value = false) }
    var domainInput by remember(key1 = state.customDomain) {
        mutableStateOf(value = state.customDomain.ifBlank { Utils.baseUrl })
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = uotanColors.background)
            .shadingSource(
                context = screenShadingContext
            )
    ) {
        val contentShadingContext = rememberShadingContext()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .shadingSource(
                    context = contentShadingContext
                ),
            contentPadding = PaddingValues(
                top = scrollableHeight,
                bottom = 32.dp
            ),
        ) {
            item(key = "domain") {
                OptionGroup(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                    title = "访问地址",
                    content = listOf(
                        { _ ->
                            SwitchOption(
                                title = "使用自定义域名",
                                description = "关闭后恢复 UOTAN 官方域名",
                                checked = state.customEnabled,
                                onCheckedChange = viewModel::setCustomEnabled,
                            )
                        },
                        { _ ->
                            RichOption(
                                title = "域名自定义",
                                description = state.validationError,
                                rightText = state.customDomain.ifBlank { "https://www.uotan.cn" },
                                isNavigation = true,
                                onClick = { showEditor = true },
                            )
                        },
                    ),
                )
            }
            item(key = "notice") {
                Column(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "网页与 API 会共同使用此站点根地址。为保证账户安全，本版不提供关闭 SSL 证书校验的选项。",
                        color = uotanColors.onBackgroundSecondary,
                    )
                }
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = "域名与代理",
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }

    if (showEditor) {
        BaseDialog(
            title = "域名自定义",
            description = "请输入包含协议的站点根地址",
            buttons = listOf(
                DialogButtonConfig(text = "取消", onClick = { showEditor = false }),
                DialogButtonConfig(
                    text = "保存",
                    onClick = {
                        if (viewModel.saveCustomDomain(domainInput)) showEditor = false
                    },
                ),
            ),
            shadingContext = screenShadingContext,
            onDismissRequest = { showEditor = false },
        ) {
            Input(
                value = domainInput,
                onValueChange = { domainInput = it },
                modifier = Modifier.fillMaxWidth(),
                hint = "https://example.com",
            )
        }
    }
}
