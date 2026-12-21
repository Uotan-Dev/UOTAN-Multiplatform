package com.gustate.uotan.uotan_multiplatform.setting.policy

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
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.RichOption
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.legal_notice
import uotan_multiplatform.composeapp.generated.resources.rules_protocols
import uotan_multiplatform.composeapp.generated.resources.user_agreement_policy

/** 迁移旧 AgreementPolicyActivity 的两组七项入口，详情统一进入类型安全路由。 */
@Composable
fun AgreementPolicyScreen(
    navBackStack: UotanNavBackStack
) {
    val topBarState = rememberTopBarState()
    Box(modifier = Modifier.fillMaxSize().background(color = uotanColors.background)) {
        val contentShadingContext = rememberShadingContext()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .shadingSource(
                    context = contentShadingContext
                ),
            contentPadding = PaddingValues(top = scrollableHeight, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "rules") {
                PolicyGroup(
                    title = stringResource(resource = Res.string.rules_protocols),
                    items = PrivacyType.rules,
                    navBackStack = navBackStack,
                )
            }
            item(key = "legal") {
                PolicyGroup(
                    title = stringResource(resource = Res.string.legal_notice),
                    items = PrivacyType.legalNotices,
                    navBackStack = navBackStack,
                )
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = stringResource(resource = Res.string.user_agreement_policy),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }
}

/** 协议分组复用现有设置选项组件并限制平板内容宽度 */
@Composable
private fun PolicyGroup(
    title: String,
    items: List<PrivacyType>,
    navBackStack: UotanNavBackStack,
) {
    OptionGroup(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
        title = title,
        content = items.map { type ->
            { _ ->
                RichOption(
                    title = stringResource(resource = type.titleRes),
                    isNavigation = true,
                    onClick = { navBackStack.addSingleTop(UotanNavDestination.Privacy(type = type)) },
                )
            }
        },
    )
}
