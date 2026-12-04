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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.gustate.uotan.uotan_multiplatform.ui.theme.isMaterialTheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import kotlin.math.max
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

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
    divider: @Composable () -> Unit = @Composable { HorizontalDivider() },
    minTabWidth: Dp = UotanTabRowDefaults.MinTabWidth,
    actionIcon: Painter? = null,
    actionIconDes: String? = null,
    actionIconSize: Dp = UotanTabRowDefaults.ActionIconSize,
    actionIconTint: Color = uotanColors.onFilledButton,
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
    actionIconSize: Dp,
    actionIconTint: Color,
    onActionClick: () -> Unit,
    tabs: @Composable () -> Unit
) {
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

        val scope = remember {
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

        BoxWithConstraints(
            contentAlignment = Alignment.BottomStart
        ) {
            // 在滚动容器外先取可视宽度
            val viewportWidth = if (constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else Constraints.Infinity

            val isMaterialTheme = isMaterialTheme
            // divider 理论上只有 Material 主题显示
            if (isMaterialTheme) divider()

            // 使用自定义 Layout 同时管理 Tab 和 Indicator
            Layout(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentSize(align = Alignment.CenterStart)
                    .horizontalScroll(state = scrollState)
                    .selectableGroup()
                    .clipToBounds(),
                contents = listOf(
                    tabs,
                    { scope.indicator() }
                )
            ) { (tabMeasurables, indicatorMeasurables), constraints ->
                /** 初始化布局参数 */
                val padding = edgePadding.roundToPx()
                val spacingPx = tabSpacing.roundToPx()
                val minTabWidthPx = minTabWidth.roundToPx()
                val tabCount = tabMeasurables.size
                // 获取所有 Tab 的最大固有高度 (保证所有 Tab 使用一致的高度)
                val layoutHeight = tabMeasurables
                    .fastFold(initial = 0) { curr, measurable ->
                        maxOf(
                            a = curr,
                            b = measurable.maxIntrinsicHeight(
                                width = Constraints.Infinity
                            )
                        )
                    }
                // 初始化 TabRow 的总宽度 (初始计算左右两侧的 EdgePadding)
                var layoutWidth = padding * 2
                // 创建 Tab 的测量约束
                val tabConstraints = constraints.copy(
                    // 每个 Tab 至少具有 minTabWidth 的宽度
                    minWidth = minTabWidthPx,
                    // 所有 Tab 使用相同且固定的高度
                    minHeight = layoutHeight,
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
                // TabRow 按自然宽度排列时所需的总宽度 包含左右边距和 Tab 间距
                val naturalTotal = padding * 2 + naturalWidths.sum() + spacingTotal
                // null 表示不填充 (视口宽度无界或自然宽度已超出可用空间)
                val fillWidths: IntArray? =
                    if (tabCount > 0 && viewportWidth != Constraints.Infinity && naturalTotal <= viewportWidth) {
                        // 扣除左右边距和 Tab 间距后 可分配给所有 Tab 的总宽度
                        val available = viewportWidth - padding * 2 - spacingTotal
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
                            constraints = Constraints.fixed(
                                width = fillWidths[index],
                                height = layoutHeight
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
                                // Indicator 最大宽度不能超过选中 Tab 的内容宽度
                                maxWidth = if (isMaterialTheme) {
                                    positions[selectedTabIndex]
                                        .contentWidth
                                        .roundToPx()
                                } else {
                                    positions[selectedTabIndex]
                                        .width
                                        .roundToPx()
                                },
                                // Indicator 高度可以自行决定 (不能超过 TabRow 高度)
                                minHeight = 0,
                                maxHeight = layoutHeight
                            )
                        )
                    }

                /** 最终布局 */
                // 创建具有完整 TabRow 宽度和高度的 Layout
                layout(
                    width = layoutWidth,
                    height = layoutHeight
                ) {
                    // 放置所有 Indicator
                    indicatorPlaceables.fastForEach {
                        // 计算 Indicator 在当前 Tab 内部的水平居中偏移
                        // Tab 的整体宽度减去 Indicator 宽度后取一半 (居中)
                        val relativeOffset = max(
                            a = 0,
                            b = (positions[selectedTabIndex].width.roundToPx() - it.width) / 2
                        )
                        // 放置 Indicator
                        it.placeRelative(
                            x = relativeOffset,
                            y = layoutHeight - it.height
                        )
                    }
                    // 放置所有 Tab
                    tabPlaceables.fastForEachIndexed { index, placeable ->
                        placeable.placeRelative(
                            // 直接使用前面计算好的 TabPosition.left
                            x = positions[index].left.roundToPx(),
                            // 靠左上角放置
                            y = 0
                        )
                    }
                    // 更新滚动状态
                    scrollableTabData.onLaidOut(
                        density = this@Layout,
                        edgeOffset = padding,
                        tabPositions = positions,
                        selectedTab = selectedTabIndex
                    )
                }
            }
            // 操作按钮 叠在 Tab 之上 不参与滚动
            if (actionIcon != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = UotanTabRowDefaults.EdgePadding)
                        .shading(
                            style = uotanShadingStyles
                                .tabActionShading(
                                    context = shadingContext
                                )
                        )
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

internal data class TabIndicatorModifier(
    val tabPositionsState: State<List<TabPosition>>,
    val selectedTabIndex: Int,
    val followContentSize: Boolean,
    val animationSpec: FiniteAnimationSpec<Dp>
) : ModifierNodeElement<TabIndicatorOffsetNode>() {

    override fun create(): TabIndicatorOffsetNode {
        return TabIndicatorOffsetNode(
            tabPositionsState = tabPositionsState,
            selectedTabIndex = selectedTabIndex,
            followContentSize = followContentSize,
            animationSpec = animationSpec
        )
    }

    override fun update(node: TabIndicatorOffsetNode) {
        node.tabPositionsState = tabPositionsState
        node.selectedTabIndex = selectedTabIndex
        node.followContentSize = followContentSize
        node.animationSpec = animationSpec
    }

    override fun InspectorInfo.inspectableProperties() {
    }
}

internal class TabIndicatorOffsetNode(
    var tabPositionsState: State<List<TabPosition>>,
    var selectedTabIndex: Int,
    var followContentSize: Boolean,
    var animationSpec: FiniteAnimationSpec<Dp>
) : Modifier.Node(), LayoutModifierNode {

    private var offsetAnimatable: Animatable<Dp, AnimationVector1D>? = null
    private var widthAnimatable: Animatable<Dp, AnimationVector1D>? = null
    private var initialOffset: Dp? = null
    private var initialWidth: Dp? = null

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        if (tabPositionsState.value.isEmpty()) {
            return layout(0, 0) {}
        }

        val currentTabWidth =
            if (followContentSize) {
                tabPositionsState.value[selectedTabIndex].contentWidth
            } else {
                tabPositionsState.value[selectedTabIndex].width
            }

        if (initialWidth != null) {
            val widthAnim =
                widthAnimatable
                    ?: Animatable(initialWidth!!, Dp.VectorConverter).also { widthAnimatable = it }

            if (currentTabWidth != widthAnim.targetValue) {
                coroutineScope.launch { widthAnim.animateTo(currentTabWidth, animationSpec) }
            }
        } else {
            initialWidth = currentTabWidth
        }

        val indicatorOffset = tabPositionsState.value[selectedTabIndex].left

        if (initialOffset != null) {
            val offsetAnim =
                offsetAnimatable
                    ?: Animatable(initialOffset!!, Dp.VectorConverter).also {
                        offsetAnimatable = it
                    }

            if (indicatorOffset != offsetAnim.targetValue) {
                coroutineScope.launch { offsetAnim.animateTo(indicatorOffset, animationSpec) }
            }
        } else {
            initialOffset = indicatorOffset
        }

        val offset =
            if (layoutDirection == LayoutDirection.Ltr) {
                offsetAnimatable?.value ?: indicatorOffset
            } else {
                -(offsetAnimatable?.value ?: indicatorOffset)
            }

        val width = widthAnimatable?.value ?: currentTabWidth

        val placeable =
            measurable.measure(
                constraints.copy(minWidth = width.roundToPx(), maxWidth = width.roundToPx())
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
     * 将 [scrollState] 平滑滚动到目标位置 使选中的选项卡尽可能居中显示
     * @param density 当前布局的密度信息 用于计算选项卡偏移量
     * @param edgeOffset 边缘偏移量 用于在计算选项卡滚动位置时预留两侧空间
     * @param tabPositions 所有选项卡的位置信息列表 用于定位目标选项卡
     * @param selectedTab 当前被选中的选项卡索引
     */
    fun onLaidOut(
        density: Density,
        edgeOffset: Int,
        tabPositions: List<TabPosition>,
        selectedTab: Int
    ) {
        if (this.selectedTab != selectedTab) {
            this.selectedTab = selectedTab
            tabPositions.getOrNull(selectedTab)?.let {
                val calculatedOffset = it.calculateTabOffset(
                    density = density,
                    edgeOffset = edgeOffset,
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
     * @param edgeOffset 边缘偏移量 用于在总宽度计算时预留两侧空间
     * @param tabPositions 所有选项卡的位置信息列表 用于获取最后一个选项卡的右边界以计算总宽度
     * @return 使该选项卡水平居中所需的滚动偏移量 (px) 已钳制在合法滚动范围内
     */
    private fun TabPosition.calculateTabOffset(
        density: Density,
        edgeOffset: Int,
        tabPositions: List<TabPosition>
    ): Int {
        with(receiver = density) {
            val totalTabRowWidth = tabPositions.last().right.roundToPx() + edgeOffset
            val visibleWidth = totalTabRowWidth - scrollState.maxValue
            val tabOffset = left.roundToPx()
            val scrollerCenter = visibleWidth / 2
            val tabWidth = width.roundToPx()
            val centeredTabOffset = tabOffset - (scrollerCenter - tabWidth / 2)
            val availableSpace = (totalTabRowWidth - visibleWidth).coerceAtLeast(0)
            return centeredTabOffset.coerceIn(0, availableSpace)
        }
    }
}