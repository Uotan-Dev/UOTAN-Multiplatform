package com.gustate.uotan.uotan_multiplatform.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.gustate.uotan.uotan_multiplatform.main.section.SectionNode
import com.gustate.uotan.uotan_multiplatform.resource.publish.rememberResourceFilePicker
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.back
import uotan_multiplatform.composeapp.generated.resources.cancel
import uotan_multiplatform.composeapp.generated.resources.edittext_hint_default
import uotan_multiplatform.composeapp.generated.resources.enter_title_hint
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.network_request_failed
import uotan_multiplatform.composeapp.generated.resources.post
import uotan_multiplatform.composeapp.generated.resources.published_successfully
import uotan_multiplatform.composeapp.generated.resources.retry
import uotan_multiplatform.composeapp.generated.resources.select_section

/** KMP 原生发布主题页：表单只发送意图，ViewModel 负责草稿、校验和真实 API 写操作。 */
@Composable
fun PostScreen(
    modifier: Modifier = Modifier,
    viewModel: PostViewModel,
    navBackStack: UotanNavBackStack
) {
    val state by viewModel.uiState.collectAsState()
    val nodes = viewModel.nodes.collectAsLazyPagingItems()
    val topBarState = rememberTopBarState()
    val screenShadingContext = rememberShadingContext()
    val successText = stringResource(resource = Res.string.published_successfully)
    val pickAttachment = rememberResourceFilePicker { upload -> upload?.let(viewModel::uploadAttachment) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PostEffect.Published -> {
                    SnackbarManager.show(
                        message = if (effect.state == "visible") successText else "$successText（等待审核）",
                    )
                    navBackStack.popBack()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = uotanColors.background)
            .shadingSource(context = screenShadingContext),
    ) {

        val contentShadingContext = rememberShadingContext()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .shadingSource(context = contentShadingContext),
            contentPadding = PaddingValues(
                start = 12.dp,
                top = scrollableHeight,
                end = 12.dp,
                bottom = 32.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "form") {
                PostForm(
                    state = state,
                    onTitleChange = viewModel::updateTitle,
                    onMessageChange = viewModel::updateMessage,
                    onInsertMarkup = viewModel::insertMarkup,
                    onSelectNode = viewModel::openNodeSelector,
                    onSelectPrefix = viewModel::selectPrefix,
                    onPickAttachment = pickAttachment,
                    onSubmit = viewModel::submit,
                )
            }
        }

        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = stringResource(resource = Res.string.post),
            expandHeight = scrollableHeight,
            onLeftIconClick = {
                navBackStack.popBack()
            },
        )
    }

    if (state.isNodeSelectorVisible) {
        BaseDialog(
            title = state.nodePath.lastOrNull()?.title
                ?: stringResource(resource = Res.string.select_section),
            buttons = listOf(
                DialogButtonConfig(
                    text = if (state.nodePath.isEmpty()) {
                        stringResource(resource = Res.string.cancel)
                    } else {
                        stringResource(resource = Res.string.back)
                    },
                    onClick = if (state.nodePath.isEmpty()) {
                        viewModel::closeNodeSelector
                    } else {
                        viewModel::navigateNodeUp
                    },
                ),
            ),
            shadingContext = screenShadingContext,
            onDismissRequest = viewModel::closeNodeSelector,
            forceVerticalButton = true,
        ) {
            NodePickerList(
                itemCount = nodes.itemCount,
                loadState = nodes.loadState.refresh,
                itemAt = { index -> nodes[index] },
                onSelect = viewModel::selectNode,
                onRetry = nodes::retry,
            )
        }
    }
}

/** 发布表单复用主题颜色与按钮，字段错误就地显示且提交中禁用重复操作。 */
@Composable
private fun PostForm(
    state: PostUiState,
    onTitleChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onInsertMarkup: (String, String) -> Unit,
    onSelectNode: () -> Unit,
    onSelectPrefix: (Long) -> Unit,
    onPickAttachment: () -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onSelectNode, enabled = !state.isSubmitting) {
                Text(
                    text = state.selectedNode?.title
                        ?: stringResource(resource = Res.string.select_section),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = onSubmit,
                enabled = !state.isSubmitting,
                colors = filledButtonColors(),
                shape = ContinuousRoundedRectangle(size = 18.dp),
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(size = 18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.size(size = 8.dp))
                    Text(text = stringResource(resource = Res.string.loading))
                } else {
                    Text(text = stringResource(resource = Res.string.post))
                }
            }
        }
        state.nodeError?.let { FieldError(text = it) }
        if (state.isLoadingConfig) {
            Text(text = "正在读取版块发布配置…", color = uotanColors.onCardSecondary)
        }
        if (state.prefixes.isNotEmpty()) {
            Text(text = if (state.prefixRequired) "主题前缀（必选）" else "主题前缀", color = uotanColors.onCardSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                state.prefixes.forEach { prefix ->
                    TextButton(onClick = { onSelectPrefix(prefix.prefixId) }, enabled = !state.isSubmitting) {
                        Text(text = if (state.selectedPrefixId == prefix.prefixId) "✓ ${prefix.title}" else prefix.title)
                    }
                }
            }
        }
        PostTextField(
            value = state.title,
            onValueChange = onTitleChange,
            hint = stringResource(resource = Res.string.enter_title_hint),
            enabled = !state.isSubmitting,
            minLines = 1,
            maxLines = 4,
            error = state.titleError,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space = 4.dp),
        ) {
            listOf(
                "加粗" to ("[B]" to "[/B]"),
                "斜体" to ("[I]" to "[/I]"),
                "链接" to ("[URL=https://]" to "[/URL]"),
                "图片" to ("[IMG]https://" to "[/IMG]"),
            ).forEach { (label, markup) ->
                TextButton(
                    onClick = { onInsertMarkup(markup.first, markup.second) },
                    enabled = !state.isSubmitting,
                ) { Text(text = label) }
            }
        }
        TextButton(
            onClick = onPickAttachment,
            enabled = state.selectedNode != null && !state.isUploading && !state.isSubmitting,
        ) {
            Text(text = if (state.isUploading) "附件上传中…" else "添加附件")
        }
        state.uploadedFiles.forEach { fileName ->
            Text(text = "附件：$fileName", color = uotanColors.onCardSecondary)
        }
        PostTextField(
            value = state.message,
            onValueChange = onMessageChange,
            hint = stringResource(resource = Res.string.edittext_hint_default),
            enabled = !state.isSubmitting,
            minLines = 12,
            maxLines = 30,
            error = state.messageError,
        )
        state.submitError?.let { error ->
            Card(
                colors = CardDefaults.cardColors(containerColor = uotanColors.card),
                shape = ContinuousRoundedRectangle(size = 18.dp),
            ) {
                Text(
                    text = error,
                    modifier = Modifier.fillMaxWidth().padding(all = 16.dp),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

/** 多行字段保留现有卡片配色，同时使用 Material 错误语义与辅助文本。 */
@Composable
private fun PostTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    enabled: Boolean,
    minLines: Int,
    maxLines: Int,
    error: String?,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        placeholder = { Text(text = hint) },
        supportingText = error?.let { message -> { FieldError(text = message) } },
        isError = error != null,
        minLines = minLines,
        maxLines = maxLines,
        shape = ContinuousRoundedRectangle(size = 18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = uotanColors.card,
            unfocusedContainerColor = uotanColors.card,
            disabledContainerColor = uotanColors.card,
            focusedTextColor = uotanColors.onCardPrimary,
            unfocusedTextColor = uotanColors.onCardPrimary,
            focusedPlaceholderColor = uotanColors.onCardSecondary,
            unfocusedPlaceholderColor = uotanColors.onCardSecondary,
        ),
    )
}

/** 版块选择内容保持在 Dialog 内部，节点数量与分页状态由 Paging 3 提供。 */
@Composable
private fun NodePickerList(
    itemCount: Int,
    loadState: LoadState,
    itemAt: (Int) -> SectionNode?,
    onSelect: (SectionNode) -> Unit,
    onRetry: () -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxWidth().height(height = 360.dp)) {
        when (loadState) {
            is LoadState.Loading -> item(key = "loading") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(all = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            is LoadState.Error -> item(key = "error") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(resource = Res.string.network_request_failed),
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(onClick = onRetry) {
                        Text(text = stringResource(resource = Res.string.retry))
                    }
                }
            }
            is LoadState.NotLoading -> if (itemCount == 0) {
                item(key = "empty") {
                    Text(
                        text = stringResource(resource = Res.string.select_section),
                        modifier = Modifier.padding(all = 24.dp),
                        color = uotanColors.onCardSecondary,
                    )
                }
            }
        }
        items(
            count = itemCount,
            key = { index -> itemAt(index)?.nodeId ?: "placeholder-$index" },
        ) { index ->
            itemAt(index)?.let { node ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            enabled = node.type.equals("Forum", ignoreCase = true) || node.childCount > 0,
                            onClick = { onSelect(node) },
                        )
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(weight = 1f)) {
                        Text(text = node.title, color = uotanColors.onCardPrimary)
                        node.description.takeIf(String::isNotBlank)?.let { description ->
                            Text(
                                text = description,
                                color = uotanColors.onCardSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (node.childCount > 0) {
                        Text(text = node.childCount.toString(), color = uotanColors.onCardSecondary)
                    }
                }
                HorizontalDivider(color = uotanColors.onCardSecondary.copy(alpha = 0.15f))
            }
        }
    }
}

/** 字段错误统一使用 Material 错误色。 */
@Composable
private fun FieldError(text: String) {
    Text(text = text, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
}
