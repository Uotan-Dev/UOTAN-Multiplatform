package com.gustate.uotan.uotan_multiplatform.resource.publish

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.resource.data.PublishResourceType
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.gustate.uotan.uotan_multiplatform.utils.nav.navigateAndPopUpTo
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import com.kyant.capsule.ContinuousRoundedRectangle

/** 资源发布页：按分类配置动态展示类型字段与本地附件入口。 */
@Composable
fun ResourcePublishScreen(
    modifier: Modifier = Modifier,
    viewModel: ResourcePublishViewModel,
    navBackStack: UotanNavBackStack
) {
    val state by viewModel.uiState.collectAsState()
    val topBarState = rememberTopBarState()
    val pickVersionFile = rememberResourceFilePicker { upload -> upload?.let(viewModel::uploadVersionFile) }
    val pickDescriptionFile = rememberResourceFilePicker { upload -> upload?.let(viewModel::uploadDescriptionFile) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ResourcePublishEffect.RequireLogin -> navBackStack.addSingleTop(UotanNavDestination.Login)
                is ResourcePublishEffect.Published -> {
                    SnackbarManager.show(if (effect.state == "visible") "资源发布成功" else "资源已提交，等待审核")
                    navBackStack.navigateAndPopUpTo(
                        destination = UotanNavDestination.ResourceDetail(effect.resourceId),
                        popUpTo = UotanNavDestination.ResourcePublish,
                        inclusive = true
                    )
                }
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = uotanColors.background
            )
    ) {
        val contentShadingContext = rememberShadingContext()
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .shadingSource(context = contentShadingContext),
        ) {
            val wide = maxWidth >= 840.dp
            LazyColumn(
                modifier = Modifier.fillMaxSize().imePadding(),
                contentPadding = PaddingValues(start = 16.dp, top = scrollableHeight + 12.dp, end = 16.dp, bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item("form") {
                    if (wide) {
                        Row(modifier = Modifier.widthIn(max = 1180.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) { BasicFields(state, viewModel) }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                DynamicFields(state, viewModel, pickVersionFile, pickDescriptionFile)
                            }
                        }
                    } else {
                        Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            BasicFields(state, viewModel)
                            DynamicFields(state, viewModel, pickVersionFile, pickDescriptionFile)
                        }
                    }
                }
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = "发布资源",
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }
}

/** 公共必填和说明字段始终显示，分类配置是动态表单前置条件。 */
@Composable
private fun BasicFields(state: ResourcePublishUiState, viewModel: ResourcePublishViewModel) = PublishCard {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        PublishField(state.categoryId, viewModel::updateCategoryId, "分类 ID", Modifier.weight(1f), KeyboardType.Number)
        Spacer(Modifier.size(8.dp))
        Button(onClick = viewModel::loadCategoryConfig, enabled = !state.isLoadingConfig) {
            if (state.isLoadingConfig) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("读取配置")
        }
    }
    state.configError?.let { ErrorText(it) }
    PublishField(state.title, viewModel::updateTitle, "标题")
    PublishField(state.tagLine, viewModel::updateTagLine, "一句话简介")
    PublishField(state.description, viewModel::updateDescription, "详细说明", minLines = 8)
    PublishField(state.versionString, viewModel::updateVersion, "版本号（可选）")
    PublishField(state.tags, viewModel::updateTags, "标签，使用英文逗号分隔（可选）")
}

/** 资源类型只渲染后端 allowedTypes；类型切换以动画平滑改变尺寸。 */
@Composable
private fun DynamicFields(
    state: ResourcePublishUiState,
    viewModel: ResourcePublishViewModel,
    pickVersionFile: () -> Unit,
    pickDescriptionFile: () -> Unit,
) = PublishCard {
    Text("资源类型", style = MaterialTheme.typography.titleMedium, color = uotanColors.onCardPrimary)
    val allowed = state.config?.allowedTypes.orEmpty().mapNotNull(PublishResourceType::fromApiValue)
    if (state.config != null && allowed.isEmpty()) Text("此分类没有可发布类型", color = uotanColors.onCardSecondary)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        allowed.forEach { type -> TextButton(onClick = { viewModel.selectType(type) }) { Text(if (state.selectedType == type) "● ${type.label()}" else type.label()) } }
    }
    Column(modifier = Modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when (state.selectedType) {
            PublishResourceType.LOCAL_DOWNLOAD -> {
                Button(onClick = pickVersionFile, enabled = state.config?.attachments?.version?.allowed == true && !state.isUploading) {
                    Text(if (state.isUploading) "上传中" else "选择并上传文件")
                }
                state.versionFiles.forEach { Text("${it.fileName ?: "附件"} · ${it.fileSize ?: 0} B", color = uotanColors.onCardSecondary) }
                state.uploadError?.let { ErrorText(it) }
            }
            PublishResourceType.EXTERNAL_DOWNLOAD -> PublishField(state.externalDownloadUrl, viewModel::updateExternalDownloadUrl, "HTTP(S) 下载地址")
            PublishResourceType.EXTERNAL_PURCHASE -> {
                PublishField(state.externalPurchaseUrl, viewModel::updateExternalPurchaseUrl, "HTTP(S) 购买地址")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PublishField(state.price, viewModel::updatePrice, "价格", Modifier.weight(1f), KeyboardType.Decimal)
                    PublishField(state.currency, viewModel::updateCurrency, "货币", Modifier.weight(1f))
                }
            }
            PublishResourceType.FILELESS -> Text("此类型不需要文件或下载地址", color = uotanColors.onCardSecondary)
            null -> Text("请先读取分类配置", color = uotanColors.onCardSecondary)
        }
    }
    if (state.config?.attachments?.description?.allowed == true) {
        Button(onClick = pickDescriptionFile, enabled = !state.isUploading) {
            Text(if (state.isUploading) "上传中" else "添加说明附件")
        }
        state.descriptionFiles.forEach {
            Text("说明附件：${it.fileName ?: "附件"}", color = uotanColors.onCardSecondary)
        }
    }
    PublishField(state.externalUrl, viewModel::updateExternalUrl, "项目主页（可选）")
    PublishField(state.supportUrl, viewModel::updateSupportUrl, "支持页面（可选）")
    state.submitError?.let { ErrorText(it) }
    Button(onClick = viewModel::submit, enabled = !state.isSubmitting && !state.isUploading, modifier = Modifier.fillMaxWidth(), colors = filledButtonColors()) {
        if (state.isSubmitting) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.size(8.dp)); Text("发布中") } else Text("发布资源")
    }
}

@Composable
private fun PublishField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier.fillMaxWidth(), keyboardType: KeyboardType = KeyboardType.Text, minLines: Int = 1) {
    OutlinedTextField(value, onValueChange, modifier, label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = keyboardType), minLines = minLines)
}

@Composable
private fun PublishCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) = Card(modifier = Modifier.fillMaxWidth().animateContentSize(), colors = CardDefaults.cardColors(containerColor = uotanColors.card), shape = ContinuousRoundedRectangle(18.dp)) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
private fun ErrorText(text: String) = Text(text, color = MaterialTheme.colorScheme.error)
private fun PublishResourceType.label() = when (this) {
    PublishResourceType.LOCAL_DOWNLOAD -> "本地文件"
    PublishResourceType.EXTERNAL_DOWNLOAD -> "外链下载"
    PublishResourceType.EXTERNAL_PURCHASE -> "外部购买"
    PublishResourceType.FILELESS -> "无文件"
}
