package com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors

/**
 * UOTAN 页面级轻量毛玻璃脚手架
 *
 * 专门治好「硬编码 98.dp / 72.dp 避让」和「M3 Scaffold 默认 Surface 与双重 WindowInsets 互殴」两大顽疾:
 * - 内置 [ShadingContext] 并自动只给底层内容区挂 [shadingSource], 顶栏与底栏直接拿到现成上下文采样, 杜绝自己糊自己的套娃事故
 * - 通过 [SubcomposeLayout] 同帧测量 [topBar] 与 [bottomBar] 的实时高度, 即使顶栏在滚动折叠也不会出现 1 帧滞后跳变
 * - 采用 `maxOf` 合并 [outerContentPadding]、栏位实测高度与 [contentWindowInsets], 从根上消灭双倍状态栏或双倍底栏留白
 *
 * @param modifier 外部修饰符, 如含可折叠顶栏时可直接在此挂 `nestedScroll(topBarState.nestedScrollConnection)`
 * @param containerColor 页面底色, 默认取 [uotanColors] 背景色
 * @param outerContentPadding 外层容器 (如全局 [NavigationScaffold]) 传下来的避让内边距, 独立二级页留默认 0.dp 即可
 * @param contentWindowInsets 独立二级页的系统安全区避让, 嵌套在全局 [NavigationScaffold] 内时传全 0 的 `WindowInsets`
 * @param shadingContext 光影模糊采样上下文, 默认内部自动创建并向下分发
 * @param topBar 悬浮于内容区顶部的顶栏插槽 (如 `TopAppBar`、`HomeTopBar`)
 * @param bottomBar 悬浮于内容区底部的底栏插槽 (如 `HomeTaskBar`、回复输入框)
 * @param overlay 覆盖在顶栏与底栏之上的页面级浮层插槽 (如自定义抽屉、编辑弹窗)
 * @param content 底层主内容区, 接收合并后的实时 [PaddingValues] 直接塞给滚动容器的 `contentPadding`
 */
@Composable
fun UotanScaffold(
    modifier: Modifier = Modifier,
    containerColor: Color = uotanColors.background,
    outerContentPadding: PaddingValues = PaddingValues(all = 0.dp),
    contentWindowInsets: WindowInsets = WindowInsets.safeDrawing,
    shadingContext: ShadingContext = rememberShadingContext(),
    topBar: @Composable (ShadingContext) -> Unit = {},
    bottomBar: @Composable (ShadingContext) -> Unit = {},
    overlay: @Composable BoxScope.(ShadingContext) -> Unit = {},
    content: @Composable (contentPadding: PaddingValues) -> Unit
) {
    Box(
        modifier = modifier
            .background(color = containerColor)
    ) {
        SubcomposeLayout(
            modifier = Modifier.fillMaxSize()
        ) { constraints ->
            val looseConstraints = constraints.copy(
                minWidth = 0,
                minHeight = 0
            )
            // 先同帧量出顶栏与底栏真实占位高度, 再算出给底层列表用的干净 contentPadding
            val topBarPlaceables = subcompose(slotId = UotanScaffoldSlot.TopBar) {
                topBar(shadingContext)
            }.map { measurable ->
                measurable.measure(constraints = looseConstraints)
            }
            val topBarHeight = (topBarPlaceables.maxOfOrNull { it.height } ?: 0).toDp()

            val bottomBarPlaceables = subcompose(slotId = UotanScaffoldSlot.BottomBar) {
                bottomBar(shadingContext)
            }.map { measurable ->
                measurable.measure(constraints = looseConstraints)
            }
            val bottomBarHeight = (bottomBarPlaceables.maxOfOrNull { it.height } ?: 0).toDp()

            val insetPadding = contentWindowInsets.asPaddingValues(density = this)
            val mergedContentPadding = PaddingValues(
                start = maxOf(
                    a = outerContentPadding.calculateStartPadding(layoutDirection = layoutDirection),
                    b = insetPadding.calculateStartPadding(layoutDirection = layoutDirection)
                ),
                top = maxOf(
                    a = outerContentPadding.calculateTopPadding(),
                    b = maxOf(
                        a = topBarHeight,
                        b = insetPadding.calculateTopPadding()
                    )
                ),
                end = maxOf(
                    a = outerContentPadding.calculateEndPadding(layoutDirection = layoutDirection),
                    b = insetPadding.calculateEndPadding(layoutDirection = layoutDirection)
                ),
                bottom = maxOf(
                    a = outerContentPadding.calculateBottomPadding(),
                    b = maxOf(
                        a = bottomBarHeight,
                        b = insetPadding.calculateBottomPadding()
                    )
                )
            )

            // 仅把底层内容包进 shadingSource, 确保顶栏和底栏的毛玻璃/液态玻璃能正常穿透采样
            val contentPlaceables = subcompose(slotId = UotanScaffoldSlot.Content) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadingSource(context = shadingContext)
                ) {
                    content(mergedContentPadding)
                }
            }.map { measurable ->
                measurable.measure(constraints = constraints)
            }

            layout(
                width = constraints.maxWidth,
                height = constraints.maxHeight
            ) {
                contentPlaceables.forEach { placeable ->
                    placeable.placeRelative(x = 0, y = 0)
                }
                topBarPlaceables.forEach { placeable ->
                    placeable.placeRelative(x = 0, y = 0)
                }
                bottomBarPlaceables.forEach { placeable ->
                    val horizontalOffset = ((constraints.maxWidth - placeable.width) / 2)
                        .coerceAtLeast(minimumValue = 0)
                    placeable.placeRelative(
                        x = horizontalOffset,
                        y = constraints.maxHeight - placeable.height
                    )
                }
            }
        }

        overlay(shadingContext)
    }
}

/** [UotanScaffold] 内部 `SubcomposeLayout` 槽位标识 */
private enum class UotanScaffoldSlot {
    TopBar,
    BottomBar,
    Content
}
