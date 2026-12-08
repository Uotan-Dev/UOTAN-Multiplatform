/**
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.ui.widget.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.kyant.capsule.ContinuousRoundedRectangle

/**
 * Uotan 统一光影底部弹窗容器
 * 复用两步验证选择弹窗的圆角、高光描边、毛玻璃/液态玻璃背景与顶部吸顶模糊标题栏视觉规范
 * 支持通过 [stickyHeaderContent] 在标题栏下方固定常驻区, 并通过 [overlay] 渲染跨层级浮层 (如拖拽镜像与粒子特效)
 * @param onDismissRequest 弹窗关闭回调
 * @param shadingContext 宿主页面的光影采样上下文, 用于渲染弹窗本体 [uotanShadingStyles.sheetShading]
 * @param title 弹窗顶部居中标题
 * @param modifier 作用于 [ModalBottomSheet] 的修饰符
 * @param sheetState Material 3 底部弹窗状态
 * @param sheetGesturesEnabled 是否允许手势拖拽关闭弹窗 (内部元素拖拽时可临时关闭)
 * @param heightFraction 弹窗内容区域占视口高度的比例
 * @param headerTrailing 标题栏右侧可选操作区
 * @param stickyHeaderContent 标题栏下方的吸顶常驻区, 与标题栏共享顶部模糊背板
 * @param overlay 覆盖在整个弹窗最顶层的浮层插槽, 接收弹窗根容器的 [LayoutCoordinates]
 * @param content 主体内容插槽, 接收内部 [ShadingContext] (供滚动内容挂 shadingSource) 与动态测量的顶栏总高度 [Dp]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UotanModalBottomSheet(
    onDismissRequest: () -> Unit,
    shadingContext: ShadingContext,
    title: String,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    sheetGesturesEnabled: Boolean = true,
    heightFraction: Float = 0.86f,
    headerTrailing: (@Composable BoxScope.() -> Unit)? = null,
    stickyHeaderContent: (@Composable ColumnScope.() -> Unit)? = null,
    overlay: @Composable BoxScope.(rootCoordinates: LayoutCoordinates?) -> Unit = {},
    content: @Composable BoxScope.(contentShadingContext: ShadingContext, topPadding: Dp) -> Unit
) {
    val sheetShape = remember {
        ContinuousRoundedRectangle(topStart = 36.dp, topEnd = 36.dp)
    }
    val isDark = uotanThemes.isDark
    val sheetOutline = remember(key1 = isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.22f else 0.42f),
                Color.White.copy(alpha = if (isDark) 0.08f else 0.14f),
                Color.Transparent
            )
        )
    }

    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        sheetGesturesEnabled = sheetGesturesEnabled,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = if (isDark) 0.34f else 0.24f),
        dragHandle = null,
        contentWindowInsets = { WindowInsets(left = 0.dp, top = 0.dp, right = 0.dp, bottom = 0.dp) }
    ) {
        val density = LocalDensity.current
        val contentShadingContext = rememberShadingContext()
        var headerHeightPx by remember { mutableIntStateOf(value = 0) }
        var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(value = null) }
        val headerHeightDp = with(receiver = density) {
            if (headerHeightPx > 0) headerHeightPx.toDp() else 82.dp
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction = heightFraction)
                .onGloballyPositioned { rootCoordinates = it }
                .clip(shape = sheetShape)
                .shading(
                    style = uotanShadingStyles.sheetShading(
                        context = shadingContext
                    ),
                    shape = sheetShape
                )
                .border(
                    width = if (isDark) 1.dp else 2.dp,
                    brush = sheetOutline,
                    shape = sheetShape
                )
        ) {
            // 主体内容层 (置于吸顶头下方, 滚动时从顶栏背后滑过以呈现毛玻璃模糊)
            content(contentShadingContext, headerHeightDp)

            // 顶部拖拽指示条 + 标题栏 + 可选吸顶常驻区
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { size -> headerHeightPx = size.height }
                    .shading(
                        style = uotanShadingStyles.topBarShading(
                            context = contentShadingContext
                        ),
                        shape = sheetShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 9.dp)
                        .align(alignment = Alignment.CenterHorizontally)
                        .size(width = 68.dp, height = 3.6.dp)
                        .background(
                            color = uotanColors.onCardSecondary.copy(alpha = 0.16f),
                            shape = ContinuousRoundedRectangle(size = 99.dp)
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height = 56.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        modifier = Modifier.align(alignment = Alignment.Center),
                        text = title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = uotanColors.onBackgroundPrimary
                    )
                    headerTrailing?.invoke(this)
                }
                stickyHeaderContent?.invoke(this)
            }

            // 最顶层浮层 (不遮挡正常点击, 用于承载跨区域拖拽镜像与粒子碎裂动画)
            overlay(rootCoordinates)
        }
    }
}
