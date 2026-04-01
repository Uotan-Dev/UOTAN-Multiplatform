package com.gustate.uotan.uotan_multiplatform.setting.policy

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.fleeksoft.ksoup.Ksoup
import com.gustate.uotan.uotan_multiplatform.thread.content.UotanContent
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.TopAppBarFold
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.rememberFoldingTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

/**
 * 反正没几个人看, 写个什么注释啊啊啊啊!
 * 这个页面迟早得重构, 我说的
 */
@Composable
fun PrivacyPage(
    modifier: Modifier = Modifier,
    navController: NavController,
    privacyType: PrivacyType
) {
    var html by remember { mutableStateOf(value = "") }
    LaunchedEffect(key1 = privacyType.url) {
        html = convertToSpannable(privacyType.url)
    }
    val hazeState = rememberHazeState()
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val systemTopBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getTop(density).toDp()
    }
    val systemBottomBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getBottom(density).toDp()
    }
    val systemLeftBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getLeft(
            density = density,
            layoutDirection = layoutDirection
        ).toDp()
    }
    val systemRightBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getRight(
            density = density,
            layoutDirection = layoutDirection
        ).toDp()
    }
    val topBarState = rememberFoldingTopBarState()
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        UotanContent(
            modifier = Modifier
                .hazeSource(state = hazeState)
                .fillMaxSize()
                .nestedScroll(connection = topBarState.nestedScrollConnection),
            fontSize = 14.sp,
            htmlString = html,
            contentPadding = PaddingValues(
                top = scrollableHeight + systemTopBarHeight,
                bottom = systemBottomBarHeight,
                start = systemLeftBarHeight + 28.dp,
                end = systemRightBarHeight + 28.dp
            )
        )
        TopAppBarFold(
            hazeState = hazeState,
            title = stringResource(resource = privacyType.titleRes),
            expandHeight = scrollableHeight,
            toolbarOffsetPx = topBarState.toolbarOffsetPx,
            onLeftIconClick = { navController.popBackStack() }
        )
    }
}

private suspend fun convertToSpannable(
    url: String
): String = withContext(context = Dispatchers.IO) {
    val client = KtorClient()[Utils.userId]
    val response = client.get(urlString = "${Utils.baseUrl}$url")
    val document = Ksoup.parse(html = response.bodyAsText())
    val htmlContent = document
        .getElementsByClass(className = "block-body block-row")
        .first()
        ?.html()
        ?: ""
    return@withContext htmlContent
}