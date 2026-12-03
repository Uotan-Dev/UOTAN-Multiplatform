package com.gustate.uotan.uotan_multiplatform.setting.policy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.open_official_document
import uotan_multiplatform.composeapp.generated.resources.policy_browser_description

/** 协议详情不抓取网页或解析 HTML，明确交由系统浏览器打开官方 HTTPS 原文。 */
@Composable
fun PrivacyPage(
    navController: NavController,
    privacyType: PrivacyType,
) {
    val topBarState = rememberTopBarState()
    Box(modifier = Modifier.fillMaxSize().background(color = uotanColors.background)) {
        val contentShadingContext = rememberShadingContext()
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .shadingSource(
                    context = contentShadingContext
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = uotanColors.card),
                shape = ContinuousRoundedRectangle(size = 18.dp),
            ) {
                Text(
                    text = stringResource(resource = Res.string.policy_browser_description),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    color = uotanColors.onCardSecondary,
                )
            }
            Button(
                onClick = { openUrl(url = privacyType.url) },
                colors = filledButtonColors(),
                shape = ContinuousRoundedRectangle(size = 18.dp),
            ) {
                Text(text = stringResource(resource = Res.string.open_official_document))
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = stringResource(resource = privacyType.titleRes),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navController.popBackStack() },
        )
    }
}
