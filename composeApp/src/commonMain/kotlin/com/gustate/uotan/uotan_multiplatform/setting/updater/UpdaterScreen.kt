package com.gustate.uotan.uotan_multiplatform.setting.updater

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.getAppBuildInfo
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.check_for_updates
import uotan_multiplatform.composeapp.generated.resources.current_version
import uotan_multiplatform.composeapp.generated.resources.discover_new_version
import uotan_multiplatform.composeapp.generated.resources.go_update
import uotan_multiplatform.composeapp.generated.resources.is_latest_version
import uotan_multiplatform.composeapp.generated.resources.latest_version
import uotan_multiplatform.composeapp.generated.resources.network_request_failed
import uotan_multiplatform.composeapp.generated.resources.release_date
import uotan_multiplatform.composeapp.generated.resources.retry
import uotan_multiplatform.composeapp.generated.resources.uotan_whole_logo
import uotan_multiplatform.composeapp.generated.resources.updater

/** 迁移旧 UpdaterActivity：展示真实构建版本、远端版本与更新日志，不在共享层下载 APK。 */
@Composable
fun UpdaterScreen(
    navBackStack: UotanNavBackStack,
    viewModel: UpdaterViewModel,
) {
    val state by viewModel.uiState.collectAsState()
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
            item(key = "summary") { UpdateSummary(state = state, onRefresh = viewModel::refresh) }
            state.metadata?.versions?.firstOrNull()?.let { latest ->
                item(key = "release") {
                    Text(
                        text = "${stringResource(Res.string.release_date)} · ${latest.releaseDate}",
                        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp),
                        color = uotanColors.onBackgroundSecondary,
                    )
                }
                items(items = latest.changelog, key = { it.category }) { log -> UpdateLogCard(log = log) }
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = stringResource(resource = Res.string.updater),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }
}

/** 版本摘要覆盖加载、失败、最新和可更新四种状态。 */
@Composable
private fun UpdateSummary(state: UpdaterUiState, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(horizontal = 12.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(resource = Res.drawable.uotan_whole_logo),
            contentDescription = null,
            modifier = Modifier.height(height = 32.dp),
        )
        Text(
            text = "${stringResource(Res.string.current_version)} · ${state.currentVersionName ?: "—"}",
            color = uotanColors.onBackgroundSecondary,
        )
        state.metadata?.let { metadata ->
            Text(
                text = "${stringResource(Res.string.latest_version)} · ${metadata.latestVersionName}",
                color = uotanColors.onBackgroundPrimary,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(
                    if (state.hasNewVersion) Res.string.discover_new_version else Res.string.is_latest_version,
                ),
                color = if (state.hasNewVersion) uotanColors.filledButton else uotanColors.onBackgroundSecondary,
            )
        }
        state.error?.let {
            Text(text = stringResource(Res.string.network_request_failed), color = MaterialTheme.colorScheme.error)
        }
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else if (state.hasNewVersion) {
            Button(
                onClick = { state.metadata?.downloadUrl?.let(::openUrl) },
                colors = filledButtonColors(),
                shape = ContinuousRoundedRectangle(size = 18.dp),
            ) { Text(text = stringResource(Res.string.go_update)) }
        } else {
            TextButton(onClick = onRefresh) {
                Text(text = stringResource(if (state.error == null) Res.string.check_for_updates else Res.string.retry))
            }
        }
    }
}

/** 更新日志按旧页面类别与正文分组，并适配宽屏最大内容宽度。 */
@Composable
private fun UpdateLogCard(log: UpdateLog) {
    Card(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        shape = ContinuousRoundedRectangle(size = 18.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = log.category, color = uotanColors.onCardPrimary, style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(color = uotanColors.onCardSecondary.copy(alpha = 0.15f))
            Text(text = log.description, color = uotanColors.onCardSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** 导航创建 ViewModel 时从平台包信息读取当前版本。 */
fun createUpdaterViewModel() = UpdaterViewModel(buildInfo = getAppBuildInfo())
