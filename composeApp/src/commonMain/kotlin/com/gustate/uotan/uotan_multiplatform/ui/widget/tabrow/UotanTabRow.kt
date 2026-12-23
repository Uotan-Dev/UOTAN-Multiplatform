/*
 * Copyright 2022 The Android Open Source Project
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.ui.widget.tabrow

import androidx.collection.mutableIntListOf
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFold
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.util.fastMap
import androidx.compose.ui.util.fastMapIndexed
import com.gustate.uotan.uotan_multiplatform.ui.theme.UotanMotion
import com.gustate.uotan.uotan_multiplatform.ui.theme.isIosTheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.isMaterialTheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.Shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import kotlin.math.max
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Uotan 可滚动选项卡
 * 主选项卡置于内容区顶部 应用栏之下 用于展示主要内容目的地
 * 当选项卡无法在一屏内放下时应使用可滚动选项卡
 * 可滚动选项卡允许更长的文字标签和更多的选项卡数量 最适合触屏界面浏览
 * 可滚动选项卡行包含一行 Tab 并在当前选中选项卡下方展示指示器
 * 选项卡行将选项卡从起始边缘偏移放置 并允许滚动到屏幕外的选项卡
 * @param modifier 应用于此选项卡行的 [Modifier]
 * @param selectedTabIndex 当前选中选项卡的下标
 * @param scrollState 此选项卡行的 [ScrollState]
 * @param containerColor 此选项卡行背景使用的颜色 使用 [Color.Transparent] 表示无色
 * @param contentColor 选项卡行内内容的偏好颜色
 * @param edgePadding 可滚动选项卡行起始与结束边缘到内部选项卡之间的内边距
 * @param tabSpacing 选项卡与选项卡之间的间距
 * @param indicator 表示当前选中选项卡的指示器 默认使用 [UotanTabRowDefaults.UotanIndicator]
 *     并通过 tabIndicatorOffset 修饰符动画其位置
 * @param divider 展示于选项卡行底部的分隔线 用于分隔选项卡行与其下方内容
 * @param minTabWidth 无论内容大小 此选项卡行中 Tab 的最小宽度
 * @param actionIcon 右侧悬浮操作按钮的图标, 为 null 时不展示
 * @param actionIconDes 右侧悬浮操作按钮的无障碍描述
 * @param actionButtonSize 右侧悬浮操作按钮容器的直径
 * @param actionIconSize 右侧悬浮操作按钮内部图标的尺寸
 * @param actionIconTint 右侧悬浮操作按钮内部图标的着色
 * @param onActionClick 右侧悬浮操作按钮点击回调
 * @param tabs 选项卡行内部的选项卡 通常为多个 Tab
 */
@Composable
fun UotanTabRow(
    modifier: Modifier = Modifier,
    selectedTabIndex: Int,
    scrollState: ScrollState = rememberScrollState(),
    shadingContext: ShadingContext,
    containerColor: Color = UotanTabRowDefaults.primaryContainerColor,
    contentColor: Color = UotanTabRowDefaults.primaryContentColor,
    edgePadding: Dp = UotanTabRowDefaults.EdgePadding,
    tabSpacing: Dp = UotanTabRowDefaults.HorizontalTabSpacing,
    indicator: @Composable (TabIndicatorScope.() -> Unit)? = null,
    divider: @Composable () -> Unit = @Composable {
        HorizontalDivider(
            color = uotanColors.switchThumbUnchecked
        )
    },
    minTabWidth: Dp = UotanTabRowDefaults.MinTabWidth,
    actionIcon: Painter? = null,
    actionIconDes: String? = null,
    actionButtonSize: Dp = UotanTabRowDefaults.ActionButtonSize,
    actionIconSize: Dp = UotanTabRowDefaults.ActionIconSize,
    actionIconTint: Color = if (isIosTheme) uotanColors.onFilledButton else uotanColors.onBackgroundPrimary,
    onActionClick: (() -> Unit) = { },
    tabs: @Composable () -> Unit
) {
    UotanTabRowImpl(
        modifier = modifier,
        selectedTabIndex = selectedTabIndex,
        shadingContext = shadingContext,
        containerColor = containerColor,
        contentColor = contentColor,
        indicator = indicator ?: {
            UotanTabRowDefaults.UotanIndicator(
                modifier = Modifier.tabIndicatorOffset(
                    selectedTabIndex = selectedTabIndex,
                    matchContentSize = isMaterialTheme
                ),
                width = Dp.Unspecified,
                shadingContext = shadingContext
            )
        },
        actionIcon = actionIcon,
        actionIconDes = actionIconDes,
        actionButtonSize = actionButtonSize,
        actionIconSize = actionIconSize,
        actionIconTint = actionIconTint,
        onActionClick = onActionClick,
        edgePadding = edgePadding,
        tabSpacing = tabSpacing,
        minTabWidth = minTabWidth,
        divider = divider,
        tabs = tabs,
        scrollState = scrollState
    )
}

/**
 * 用于渲染选项卡指示器的 Composable 作用域
 * 可用于需要选项卡布局信息的更复杂指示器
 * @see UotanTabRowDefaults.UotanIndicator
 */
interface TabIndicatorScope {

    /**
     * 提供选项卡位置信息的布局修饰符
     * 可用于根据每个选项卡的尺寸 位置和内容大小来动画与布局指示器
     * @param measure 自定义测量函数
     */
    fun Modifier.tabIndicatorLayout(
        measure: MeasureScope.(Measurable, Constraints, List<TabPosition>) -> MeasureResult
    ): Modifier

    /**
     * 跟随默认偏移与动画的修饰符
     * @param selectedTabIndex 当前选中选项卡的下标
     * @param matchContentSize 是否让指示器宽度匹配选项卡内容大小
     */
    fun Modifier.tabIndicatorOffset(
        selectedTabIndex: Int,
        matchContentSize: Boolean = false
    ): Modifier
}

internal interface TabPositionsHolder {

    fun setTabPositions(positions: List<TabPosition>)

}

@Composable
private fun UotanTabRowImpl(
    modifier: Modifier,
    selectedTabIndex: Int,
    shadingContext: ShadingContext,
    containerColor: Color,
    contentColor: Color,
    edgePadding: Dp,
    tabSpacing: Dp,
    minTabWidth: Dp,
    scrollState: ScrollState,
    indicator: @Composable TabIndicatorScope.() -> Unit,
    divider: @Composable () -> Unit,
    actionIcon: Painter?,
    actionIconDes: String?,
    actionButtonSize: Dp,
    actionIconSize: Dp,
    actionIconTint: Color,
    onActionClick: () -> Unit,
    tabs: @Composable () -> Unit
) {
    val iosTheme = isIosTheme
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor
    ) {
        val coroutineScope = rememberCoroutineScope()
        val scrollAnimationSpec = UotanMotion.defaultSpatial<Float>()
        val tabIndicatorAnimationSpec: FiniteAnimationSpec<Dp> =
            UotanMotion.defaultSpatial()
        val scrollableTabData =
            remember(
                key1 = scrollState,
                key2 = coroutineScope
            ) {
                ScrollableTabData(
                    scrollState = scrollState,
                    coroutineScope = coroutineScope,
                    animationSpec = scrollAnimationSpec
                )
            }

        val indicatorState = remember { TabIndicatorState() }
        val scope = remember(key1 = indicatorState) {
            object : TabIndicatorScope, TabPositionsHolder {

                val tabPositions = mutableStateOf<(List<TabPosition>)>(value = listOf())

                override fun Modifier.tabIndicatorLayout(
                    measure:
                    MeasureScope.(Measurable, Constraints, List<TabPosition>) -> MeasureResult
                ): Modifier =
                    this.layout { measurable: Measurable, constraints: Constraints ->
                        measure(measurable, constraints, tabPositions.value)
                    }

                override fun Modifier.tabIndicatorOffset(
                    selectedTabIndex: Int,
                    matchContentSize: Boolean
                ): Modifier =
                    this.then(
                        other = TabIndicatorModifier(
                            tabPositionsState = tabPositions,
                            indicatorState = indicatorState,
                            selectedTabIndex = selectedTabIndex,
                            followContentSize = matchContentSize,
                            animationSpec = tabIndicatorAnimationSpec
                        )
                    )

                override fun setTabPositions(positions: List<TabPosition>) {
                    tabPositions.value = positions
                }
            }
        }

        val tabsBackdrop = rememberLayerBackdrop()
        val actionStyle = if (actionIcon != null) {
            uotanShadingStyles.tabActionShading(context = shadingContext)
        } else null
        val needsTabsBackdrop = actionStyle is Shading.Liquid

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            // 在滚动容器外先取可视宽度
            val viewportWidth = if (constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else Constraints.Infinity

            val isMaterialTheme = isMaterialTheme
            // divider 理论上只有 Material 主题显示
            if (isMaterialTheme) {
                Box(modifier = Modifier.align(Alignment.BottomStart)) {
                    divider()
                }
            }

            // 使用自定义 Layout 按三层管理未选中背景、飞行指示器与前景 Tab
            // 铺满可视宽度以允许 Tab 从右侧悬浮操作按钮下方滑过, 同时捕获图层供操作按钮模糊采样
            Layout(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (needsTabsBackdrop) {
                            Modifier.layerBackdrop(backdrop = tabsBackdrop)
                        } else Modifier
                    )
                    .wrapContentSize(align = Alignment.CenterStart)
                    .horizontalScroll(state = scrollState)
                    .selectableGroup()
                    .clipToBounds(),
                contents = listOf(
                    tabs,
                    { scope.indicator() },
                    {
                        UnselectedTabsBackgroundLayer(
                            tabPositions = scope.tabPositions.value,
                            indicatorState = indicatorState,
                            shadingContext = shadingContext
                        )
                    }
                )
            ) { [tabMeasurables, indicatorMeasurables, backgroundMeasurables], constraints ->
                /** 初始化布局参数 */
                val startPaddingPx = edgePadding.roundToPx()
                val spacingPx = tabSpacing.roundToPx()
                // 存在右侧操作按钮时自动预留尾部避让边距 (按钮直径 + 间距), 不截断横向滚动区域
                val actionReservePx = if (actionIcon != null) {
                    actionButtonSize.roundToPx() + spacingPx
                } else 0
                val endPaddingPx = startPaddingPx + actionReservePx
                val minTabWidthPx = minTabWidth.roundToPx()
                val tabCount = tabMeasurables.size
                // 获取所有 Tab 的最大固有高度 (保证所有 Tab 使用一致的高度)
                val tabMaxHeight = tabMeasurables
                    .fastFold(initial = 0) { curr, measurable ->
                        maxOf(
                            a = curr,
                            b = measurable.maxIntrinsicHeight(
                                width = Constraints.Infinity
                            )
                        )
                    }
                val actionHeightPx = if (actionIcon != null) {
                    actionButtonSize.roundToPx()
                } else 0
                val layoutHeight = maxOf(
                    a = tabMaxHeight,
                    b = actionHeightPx
                )
                // 初始化 TabRow 的总宽度 (包含左侧起始边距与右侧避让边距)
                var layoutWidth = startPaddingPx + endPaddingPx
                // 创建 Tab 的测量约束
                val tabConstraints = constraints.copy(
                    // 每个 Tab 至少具有 minTabWidth 的宽度
                    minWidth = minTabWidthPx,
                    // 所有 Tab 使用相同且固定的高度
                    minHeight = 0,
                    maxHeight = layoutHeight
                )

                /** 获取 Tab 内容的固有宽度 */
                // 此宽度主要用于计算 Indicator 的内容宽度
                val indicatorWidth = mutableIntListOf()
                // 保存每个 Tab 内容的最大固有宽度
                tabMeasurables.fastForEach {
                    indicatorWidth.add(
                        element = it.maxIntrinsicWidth(
                            height = Constraints.Infinity
                        )
                    )
                }

                /** 判断是否填满 未填满则计算填充后的宽度 */
                // 每个 Tab 的自然宽度 (不小于 minTabWidth)
                val naturalWidths = IntArray(size = tabCount) {
                    maxOf(
                        a = minTabWidthPx,
                        b = indicatorWidth[it]
                    )
                }
                // 所有 Tab 间距的总宽度
                val spacingTotal = spacingPx * (tabCount - 1).coerceAtLeast(minimumValue = 0)
                // TabRow 按自然宽度排列时所需的总宽度 包含左右边距 (含右侧按钮避让) 和 Tab 间距
                val naturalTotal = startPaddingPx + endPaddingPx + naturalWidths.sum() + spacingTotal
                // null 表示不填充 (视口宽度无界或自然宽度已超出可用空间)
                val fillWidths: IntArray? =
                    if (tabCount > 0 && viewportWidth != Constraints.Infinity &&
                        naturalTotal <= viewportWidth && iosTheme) {
                        // 扣除左右边距 (含右侧按钮避让) 和 Tab 间距后 可分配给所有 Tab 的总宽度
                        val available = viewportWidth - startPaddingPx - endPaddingPx - spacingTotal
                        val equal = available / tabCount
                        if (equal >= naturalWidths.max()) {
                            // 等宽分配后能够容纳最宽的 Tab，所有 Tab 完全等宽
                            // 除法产生的余数依次分配给前面的 Tab
                            val remainder = available % tabCount
                            IntArray(size = tabCount) { equal + if (it < remainder) 1 else 0 }
                        } else {
                            // 等宽分配无法容纳最宽的 Tab，保留各 Tab 的自然宽度
                            // 将剩余空间平均分配给所有 Tab，避免压缩原有内容宽度
                            val extra = available - naturalWidths.sum()
                            IntArray(size = tabCount) {
                                naturalWidths[it] + extra / tabCount + if (it < extra % tabCount) 1 else 0
                            }
                        }
                    } else null

                /** 测量所有 Tab */
                // 按照实际情况测量所有 Tab
                val tabPlaceables = tabMeasurables.fastMapIndexed { index, measurable ->
                    if (fillWidths != null) {
                        measurable.measure(
                            constraints = Constraints(
                                minWidth = fillWidths[index],
                                maxWidth = fillWidths[index],
                                minHeight = 0,
                                maxHeight = layoutHeight
                            )
                        )
                    } else {
                        measurable.measure(
                            constraints = tabConstraints
                        )
                    }
                }

                /** 计算每个 Tab 的位置与尺寸 */
                // 当前 Tab 的起始 x 坐标 (第一个 Tab 从 EdgePadding 之后开始)
                var left = edgePadding
                // 保存所有 Tab 的位置信息
                val positions = List(size = tabCount) { index ->
                    /** 当前 Tab 的实际宽度, 最小为 [minTabWidth] */
                    val tabWidth = maxOf(
                        a = minTabWidth,
                        b = tabPlaceables[index].width.toDp()
                    )
                    /**
                     * Tab 内容具有左右文字内边距
                     * [UotanTabRowDefaults.UotanIndicator] 不应该覆盖这些内边距
                     */
                    val indicatorHorizontalPaddingTotal =
                        if (isMaterialTheme) {
                            UotanTabRowDefaults.HorizontalTextPadding * 2
                        } else 0.dp
                    // 计算 Indicator 对应的实际内容宽度 (减去文字左右内边距, 并确保宽度不小于 0)
                    val contentWidth = maxOf(
                        a = indicatorWidth[index].toDp() - (indicatorHorizontalPaddingTotal),
                        b = 0.dp
                    )
                    // 创建当前 Tab 的位置信息
                    val tabPosition = TabPosition(
                        left = left,
                        width = tabWidth,
                        contentWidth = contentWidth
                    )
                    // 将当前 Tab 的宽度计入 TabRow 总宽度
                    layoutWidth += maxOf(a = minTabWidthPx, b = tabPlaceables[index].width)
                    // 把下一个 tab 的 x 坐标移动到当前 Tab 的右边界
                    left += tabWidth
                    // 只在相邻 Tab 之间添加间距 (最后一个 Tab 后面不需要额外的 Spacing)
                    if (index < tabCount - 1) {
                        // 将 Tab 间距计入 TabRow 总宽度
                        layoutWidth += spacingPx
                        // 将间距计入下一个 Tab 的起始坐标
                        left += tabSpacing
                    }
                    // 返回当前 Tab 的位置信息
                    tabPosition
                }
                // 将计算好的 Tab 位置信息提供给 Indicator
                scope.setTabPositions(positions)

                /** 测量 Indicator */
                val indicatorPlaceables =
                    indicatorMeasurables.fastMap {
                        it.measure(
                            constraints.copy(
                                // Indicator 允许根据自身内容决定实际宽度
                                minWidth = 0,
                                // Material 主题限制为内容宽度, 非 Material 主题允许按完整布局宽度平滑动画
                                maxWidth = if (isMaterialTheme) {
                                    positions
                                        .getOrNull(selectedTabIndex)
                                        ?.contentWidth
                                        ?.roundToPx()
                                        ?: 0
                                } else {
                                    layoutWidth
                                },
                                // Indicator 高度可以自行决定 (不能超过 TabRow 高度)
                                minHeight = 0,
                                maxHeight = if (isMaterialTheme) {
                                    3.dp.toPx().roundToInt()
                                } else layoutHeight
                            )
                        )
                    }

                /** 测量未选中独立胶囊背景层 */
                val backgroundPlaceables =
                    backgroundMeasurables.fastMap {
                        it.measure(
                            constraints = Constraints.fixed(
                                width = layoutWidth,
                                height = layoutHeight
                            )
                        )
                    }

                /** 最终布局 */
                // 创建具有完整 TabRow 宽度和高度的 Layout
                layout(
                    width = layoutWidth,
                    height = layoutHeight
                ) {
                    // Layer 1 (最底): 放置未选中胶囊背景层 (带实时 DstOut 镂空)
                    backgroundPlaceables.fastForEach {
                        it.placeRelative(
                            x = 0,
                            y = 0
                        )
                    }
                    // Layer 2 (中间): 放置所有 Indicator
                    indicatorPlaceables.fastForEach {
                        // Material 主题下指示器窄于 Tab 需水平居中, 非 Material 主题直接按动画坐标放置
                        val relativeOffset = if (isMaterialTheme) {
                            max(
                                a = 0,
                                b = ((positions.getOrNull(selectedTabIndex)?.width?.roundToPx() ?: 0) - it.width) / 2
                            )
                        } else 0
                        // 放置 Indicator
                        it.placeRelative(
                            x = relativeOffset,
                            y = layoutHeight - it.height
                        )
                    }
                    // Layer 3 (最顶): 放置所有 Tab
                    tabPlaceables.fastForEachIndexed { index, placeable ->
                        placeable.placeRelative(
                            // 直接使用前面计算好的 TabPosition.left
                            x = positions[index].left.roundToPx(),
                            // 垂直居中放置
                            y = (layoutHeight - placeable.height) / 2
                        )
                    }
                    // 更新滚动状态
                    scrollableTabData.onLaidOut(
                        density = this@Layout,
                        endEdgeOffset = endPaddingPx,
                        actionReservePx = actionReservePx,
                        tabPositions = positions,
                        selectedTab = selectedTabIndex
                    )
                }
            }
            // 操作按钮 叠在 Tab 右侧之上 不参与滚动
            if (actionIcon != null && actionStyle != null) {
                val actionShadingModifier = when (actionStyle) {
                    is Shading.Liquid -> {
                        val actionShape = actionStyle.shape ?: RectangleShape
                        Modifier
                            .clip(shape = actionShape)
                            .drawBackdrop(
                                // 合并页面背景与横向滚动的 Tab 图层, 使按钮同时折射模糊页面与下方滑过的 Tab
                                backdrop = rememberCombinedBackdrop(
                                    backdrop1 = shadingContext.backdrop,
                                    backdrop2 = tabsBackdrop
                                ),
                                shape = { actionShape },
                                effects = actionStyle.style.effects,
                                highlight = actionStyle.style.highlight,
                                onDrawSurface = actionStyle.style.onDrawSurface
                            )
                    }

                    else -> Modifier.shading(style = actionStyle)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = edgePadding)
                        .size(size = actionButtonSize)
                        .then(other = actionShadingModifier)
                        .clickable(onClick = onActionClick)
                ) {
                    Image(
                        modifier = Modifier
                            .size(size = actionIconSize)
                            .align(Alignment.Center),
                        painter = actionIcon,
                        contentDescription = actionIconDes,
                        colorFilter = ColorFilter.tint(
                            color = actionIconTint
                        )
                    )
                }
            }
        }
    }
}

/**
 * 绘制未选中选项卡的独立胶囊背景层, 并按飞行指示器当前所在区域做像素级镂空
 * 当主题未启用未选中胶囊背景 (如透明纯色) 时直接返回, 避免额外离屏合成开销
 * @param tabPositions 所有选项卡的位置信息列表
 * @param indicatorState 共享的指示器实时动画状态
 * @param shadingContext 当前光影采样上下文
 */
@Composable
private fun UnselectedTabsBackgroundLayer(
    tabPositions: List<TabPosition>,
    indicatorState: TabIndicatorState,
    shadingContext: ShadingContext
) {
    val unselectedStyle = uotanShadingStyles.tabIndicatorShadingUnselected(
        context = shadingContext
    )
    if (tabPositions.isEmpty() ||
        (unselectedStyle is Shading.Normal && unselectedStyle.color == Color.Transparent)
    ) {
        return
    }

    Layout(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                // 先绘制所有独立的未选中胶囊背景及其边框高光
                drawContent()

                // 读取飞行指示器实时坐标, 在离屏层中用 DstOut 精确挖空重叠区域
                val widthPx = (indicatorState.currentWidth?.toPx() ?: 0f).coerceAtLeast(0f)
                val leftDp = indicatorState.currentOffset ?: return@drawWithContent
                if (widthPx <= 0f || size.height <= 0f) return@drawWithContent

                val leftPx = if (layoutDirection == LayoutDirection.Ltr) {
                    leftDp.toPx()
                } else {
                    size.width - leftDp.toPx() - widthPx
                }

                val outline = UotanTabRowDefaults.selectedIndicatorShape.createOutline(
                    size = Size(width = widthPx, height = size.height),
                    layoutDirection = layoutDirection,
                    density = this
                )
                translate(left = leftPx, top = 0f) {
                    drawOutline(
                        outline = outline,
                        color = Color.Black,
                        blendMode = BlendMode.DstOut
                    )
                }
            },
        content = {
            tabPositions.forEach { position ->
                Spacer(
                    modifier = Modifier
                        .graphicsLayer {
                            // 重叠率极高或完全落位时平滑归零, 消除圆角边缘的亚像素抗锯齿残边
                            val indLeft = indicatorState.currentOffset?.toPx() ?: return@graphicsLayer
                            val indWidth = indicatorState.currentWidth?.toPx() ?: return@graphicsLayer
                            val tabLeft = position.left.toPx()
                            val tabWidth = position.width.toPx()
                            val overlapPx = (
                                minOf(tabLeft + tabWidth, indLeft + indWidth) -
                                    maxOf(tabLeft, indLeft)
                                ).coerceAtLeast(0f)
                            val overlap = if (tabWidth > 0f) overlapPx / tabWidth else 0f
                            alpha = if (overlap > 0.85f) {
                                ((1f - overlap) / 0.15f).coerceIn(0f, 1f)
                            } else 1f
                        }
                        .shading(style = unselectedStyle)
                )
            }
        }
    ) { measurables, constraints ->
        val placeables = measurables.fastMapIndexed { index, measurable ->
            val pos = tabPositions[index]
            measurable.measure(
                constraints = Constraints.fixed(
                    width = pos.width.roundToPx(),
                    height = constraints.maxHeight
                )
            )
        }
        layout(
            width = constraints.maxWidth,
            height = constraints.maxHeight
        ) {
            placeables.fastForEachIndexed { index, placeable ->
                placeable.placeRelative(
                    x = tabPositions[index].left.roundToPx(),
                    y = 0
                )
            }
        }
    }
}

/**
 * 共享选项卡指示器的实时动画状态
 * 将 [Animatable] 提升至此以便背景镂空层与指示器同帧读取, 避免动画期间触发重组
 */
internal class TabIndicatorState {

    var offsetAnimatable by mutableStateOf<Animatable<Dp, AnimationVector1D>?>(value = null)
    var widthAnimatable by mutableStateOf<Animatable<Dp, AnimationVector1D>?>(value = null)
    var initialOffset by mutableStateOf<Dp?>(value = null)
    var initialWidth by mutableStateOf<Dp?>(value = null)

    /** 当前指示器左偏移 */
    val currentOffset: Dp?
        get() = offsetAnimatable?.value ?: initialOffset

    /** 当前指示器宽度 */
    val currentWidth: Dp?
        get() = widthAnimatable?.value ?: initialWidth
}

internal data class TabIndicatorModifier(
    val tabPositionsState: State<List<TabPosition>>,
    val indicatorState: TabIndicatorState,
    val selectedTabIndex: Int,
    val followContentSize: Boolean,
    val animationSpec: FiniteAnimationSpec<Dp>
) : ModifierNodeElement<TabIndicatorOffsetNode>() {

    override fun create(): TabIndicatorOffsetNode {
        return TabIndicatorOffsetNode(
            tabPositionsState = tabPositionsState,
            indicatorState = indicatorState,
            selectedTabIndex = selectedTabIndex,
            followContentSize = followContentSize,
            animationSpec = animationSpec
        )
    }

    override fun update(node: TabIndicatorOffsetNode) {
        node.tabPositionsState = tabPositionsState
        node.indicatorState = indicatorState
        node.selectedTabIndex = selectedTabIndex
        node.followContentSize = followContentSize
        node.animationSpec = animationSpec
    }

    override fun InspectorInfo.inspectableProperties() {
    }
}

internal class TabIndicatorOffsetNode(
    var tabPositionsState: State<List<TabPosition>>,
    var indicatorState: TabIndicatorState,
    var selectedTabIndex: Int,
    var followContentSize: Boolean,
    var animationSpec: FiniteAnimationSpec<Dp>
) : Modifier.Node(), LayoutModifierNode {

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val currentPosition = tabPositionsState.value.getOrNull(selectedTabIndex)
            ?: return layout(0, 0) {}

        val currentTabWidth =
            if (followContentSize) {
                currentPosition.contentWidth
            } else {
                currentPosition.width
            }

        val initialWidth = indicatorState.initialWidth
        if (initialWidth != null) {
            val widthAnim =
                indicatorState.widthAnimatable
                    ?: Animatable(initialWidth, Dp.VectorConverter).also {
                        indicatorState.widthAnimatable = it
                    }

            if (currentTabWidth != widthAnim.targetValue) {
                coroutineScope.launch { widthAnim.animateTo(currentTabWidth, animationSpec) }
            }
        } else {
            indicatorState.initialWidth = currentTabWidth
        }

        val indicatorOffset = currentPosition.left

        val initialOffset = indicatorState.initialOffset
        if (initialOffset != null) {
            val offsetAnim =
                indicatorState.offsetAnimatable
                    ?: Animatable(initialOffset, Dp.VectorConverter).also {
                        indicatorState.offsetAnimatable = it
                    }

            if (indicatorOffset != offsetAnim.targetValue) {
                coroutineScope.launch { offsetAnim.animateTo(indicatorOffset, animationSpec) }
            }
        } else {
            indicatorState.initialOffset = indicatorOffset
        }

        val offset =
            if (layoutDirection == LayoutDirection.Ltr) {
                indicatorState.offsetAnimatable?.value ?: indicatorOffset
            } else {
                -(indicatorState.offsetAnimatable?.value ?: indicatorOffset)
            }

        val widthPx = (indicatorState.widthAnimatable?.value ?: currentTabWidth)
            .roundToPx()
            .coerceAtLeast(0)

        val placeable =
            measurable.measure(
                constraints.copy(minWidth = widthPx, maxWidth = widthPx)
            )

        return layout(placeable.width, placeable.height) { placeable.place(offset.roundToPx(), 0) }
    }
}

/**
 * 描述选项卡在屏幕上的位置信息的数据类 用于计算选中指示器的放置位置
 * 该实例由 [UotanTabRow] 在布局过程中通过 [SubcomposeLayout] 或测量阶段创建
 * 通常应被视为不可变快照 [right] 由 [left] 与 [width] 推导得出
 * 因此构造函数中只接收 [left] [width] 与 [contentWidth]
 * @property left 选项卡左边缘相对于 [UotanTabRow] 起点的 x 坐标
 * @property width 选项卡的宽度
 * @property contentWidth 选项卡的内容宽度 最小应为 24.dp
 */
@Immutable
class TabPosition internal constructor(val left: Dp, val width: Dp, val contentWidth: Dp) {

    /** 选项卡右边缘相对于 [UotanTabRow] 起点的 x 坐标 */
    val right: Dp
        get() = left + width

    /**
     * 判断两个 [TabPosition] 是否相等
     * 仅当 [left] [width] 与 [contentWidth] 三者均相等时返回 true
     * [right] 为推导属性 不参与比较
     * @param other 与之比较的对象
     * @return 若为相同位置信息则返回 true 否则返回 false
     */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TabPosition) return false

        if (left != other.left) return false
        if (width != other.width) return false
        if (contentWidth != other.contentWidth) return false

        return true
    }

    /**
     * 计算哈希值 与 [equals] 保持一致
     * 基于 [left] [width] 与 [contentWidth] 组合生成
     * @return 该 [TabPosition] 的哈希值
     */
    override fun hashCode(): Int {
        var result = left.hashCode()
        result = 31 * result + width.hashCode()
        result = 31 * result + contentWidth.hashCode()
        return result
    }

    /**
     * 返回便于调试的字符串表示 包含 [left] [right] [width] 与 [contentWidth]
     * @return 该 [TabPosition] 的字符串描述
     */
    override fun toString(): String {
        return "TabPosition(" +
                "left=$left, " +
                "right=$right, " +
                "width=$width, " +
                "contentWidth=$contentWidth" +
                ")"
    }
}

/**
 * 用于保存 [UotanTabRow] 所需状态的类
 * @property scrollState 滚动的状态
 * @property coroutineScope 协程运行的作用域
 * @property animationSpec 动画的实现
 */
private class ScrollableTabData(
    private val scrollState: ScrollState,
    private val coroutineScope: CoroutineScope,
    private val animationSpec: FiniteAnimationSpec<Float>
) {

    private var selectedTab: Int? = null

    /**
     * 在布局完成后调用 用于在选中选项卡发生变化时平滑滚动到目标选项卡
     * 当 [selectedTab] 与上一次记录的选中项不同时会更新内部选中状态
     * 并根据目标选项卡在 [tabPositions] 中的位置计算滚动偏移量
     * 若当前滚动位置与计算出的偏移量不一致 则通过 [coroutineScope] 启动动画
     * 将 [scrollState] 平滑滚动到目标位置 使选中的选项卡在可视无遮挡区域内尽可能居中显示
     * @param density 当前布局的密度信息 用于计算选项卡偏移量
     * @param endEdgeOffset 右侧总边缘偏移量 (含右侧操作按钮预留宽度)
     * @param actionReservePx 右侧操作按钮占用的避让宽度 (px)
     * @param tabPositions 所有选项卡的位置信息列表 用于定位目标选项卡
     * @param selectedTab 当前被选中的选项卡索引
     */
    fun onLaidOut(
        density: Density,
        endEdgeOffset: Int,
        actionReservePx: Int,
        tabPositions: List<TabPosition>,
        selectedTab: Int
    ) {
        if (this.selectedTab != selectedTab) {
            this.selectedTab = selectedTab
            tabPositions.getOrNull(selectedTab)?.let {
                val calculatedOffset = it.calculateTabOffset(
                    density = density,
                    endEdgeOffset = endEdgeOffset,
                    actionReservePx = actionReservePx,
                    tabPositions = tabPositions
                )
                if (scrollState.value != calculatedOffset) {
                    coroutineScope.launch {
                        scrollState.animateScrollTo(
                            value = calculatedOffset,
                            animationSpec = animationSpec
                        )
                    }
                }
            }
        }
    }

    /**
     * 计算将当前选项卡 (接收者 [TabPosition]) 水平居中所需的滚动偏移量
     * @param density 当前布局的密度信息 用于将像素值转换为实际像素 [Density.roundToPx]
     * @param endEdgeOffset 右侧总边缘偏移量 用于准确还原 TabRow 总宽度
     * @param actionReservePx 右侧操作按钮占用的避让宽度 用于在无遮挡区域内居中定位
     * @param tabPositions 所有选项卡的位置信息列表 用于获取最后一个选项卡的右边界以计算总宽度
     * @return 使该选项卡水平居中所需的滚动偏移量 (px) 已钳制在合法滚动范围内
     */
    private fun TabPosition.calculateTabOffset(
        density: Density,
        endEdgeOffset: Int,
        actionReservePx: Int,
        tabPositions: List<TabPosition>
    ): Int {
        with(receiver = density) {
            val totalTabRowWidth = tabPositions.last().right.roundToPx() + endEdgeOffset
            val visibleWidth = totalTabRowWidth - scrollState.maxValue
            val unobstructedWidth = (visibleWidth - actionReservePx).coerceAtLeast(0)
            val tabOffset = left.roundToPx()
            val scrollerCenter = unobstructedWidth / 2
            val tabWidth = width.roundToPx()
            val centeredTabOffset = tabOffset - (scrollerCenter - tabWidth / 2)
            val availableSpace = (totalTabRowWidth - visibleWidth).coerceAtLeast(0)
            return centeredTabOffset.coerceIn(0, availableSpace)
        }
    }
}