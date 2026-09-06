/*
 * Copyright 2023 The Android Open Source Project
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

package com.gustate.uotan.uotan_multiplatform.main

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationItemColors
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailColors
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailItemDefaults
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.collection.MutableVector
import androidx.compose.runtime.collection.mutableVectorOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirst
import androidx.window.core.layout.WindowSizeClass
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.NavigationBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.rail.NavigationRail as ThemedNavigationRail
import com.kyant.backdrop.Backdrop
import dev.chrisbanes.haze.HazeState
import kotlin.jvm.JvmInline

/** [NavigationSuiteScaffoldState] 声明了脚手架的导航组件可见性的状态 */
enum class NavigationSuiteScaffoldValue {
    /** 脚手架导航组件可见时的状态 */
    Visible,

    /** 脚手架导航组件隐藏时的状态 */
    Hidden,
}

/**
 * 一个可提级用于观察脚手架导航组件状态的对象
 * 允许控制导航组件的显示或隐藏
 *
 * @see rememberNavigationSuiteScaffoldState 来构建默认状态
 */
@Stable
interface NavigationSuiteScaffoldState {
    /** 布局直接使用的可见比例，避免显示状态与布局各执行一套动画 */
    val visibilityProgress: Float
        get() = if (currentValue == NavigationSuiteScaffoldValue.Visible) 1f else 0f

    /** 导航组件的状态当前是否处于动画过程中 */
    val isAnimating: Boolean

    /** 导航组件稍后会显示还是隐藏 */
    val targetValue: NavigationSuiteScaffoldValue

    /** 导航组件目前是显示还是隐藏 */
    val currentValue: NavigationSuiteScaffoldValue

    /** 通过动画隐藏导航组件并等待其完全收起后继续 */
    suspend fun hide()

    /** 通过动画显示导航组件并等待其完全展开后继续 */
    suspend fun show()

    /**
     * 若当前处于显示状态则通过动画隐藏导航组件并等待其完全收起后继续
     * 否则通过动画显示导航组件并等待其完全展开后继续
     */
    suspend fun toggle()

    /**
     * 不使用动画直接设置该状态并等待其完全结束后继续
     *
     * @param targetValue 要设置成的目标值
     */
    suspend fun snapTo(targetValue: NavigationSuiteScaffoldValue)
}

/** 创建并 [remember] 一个 [NavigationSuiteScaffoldState] */
@Composable
fun rememberNavigationSuiteScaffoldState(
    initialValue: NavigationSuiteScaffoldValue = NavigationSuiteScaffoldValue.Visible
): NavigationSuiteScaffoldState {
    return rememberSaveable(saver = NavigationSuiteScaffoldStateImpl.Saver()) {
        NavigationSuiteScaffoldStateImpl(initialValue = initialValue)
    }
}

/**
 * MainNavigationScaffold 会包裹传入的内容
 * 并根据当前的 [NavigationSuiteType] 在屏幕上放置相应的导航组件
 *
 * 导航组件可以通过 [NavigationSuiteScaffoldState] 进行动画式的显示或隐藏
 *
 * MainNavigationScaffold 还支持一个可选的主要操作可组合项 (如 FloatingActionButton)
 * 其展示方式也会根据当前的 [NavigationSuiteType] 自动调整
 *
 * @param navigationItems 要显示的导航项 (通常为一组 [NavigationSuiteItem])
 * @param modifier 应用于导航组件脚手架的 [Modifier]
 * @param navigationSuiteType 当前的 [NavigationSuiteType]
 *        默认值为 [NavigationSuiteScaffoldDefaults.navigationSuiteType]
 * @param navigationSuiteColors 用于确定导航组件容器颜色以及导航组件内部内容首选颜色
 * @param containerColor 导航套件脚手架的背景色 (包括传入的 [content] 可组合项)
 *        若希望无背景色，可使用 [Color.Transparent]
 * @param contentColor 在导航套件脚手架内部的 [content] 中用于文字与图标的首选颜色
 * @param state 此脚手架导航组件的 [NavigationSuiteScaffoldState]
 * @param navigationItemVerticalArrangement
 *        垂直导航组件（如 [NavigationSuiteType.WideNavigationRailCollapsed] 与
 *        [NavigationSuiteType.WideNavigationRailExpanded]）内部导航项的垂直排列方式
 *        推荐使用 [Arrangement.Top]、[Arrangement.Center] 或 [Arrangement.Bottom]
 *        默认值为 [Arrangement.Top]
 * @param primaryActionContent 可选的主要操作内容 在垂直导航组件中它会作为头部的一部分显示
 *        在水平导航组件中它会显示在导航组件上方
 * @param primaryActionContentHorizontalAlignment
 *        当主要操作内容与水平导航组件一起显示的水平对齐方式
 * @param content 屏幕的主体内容
 */
@Composable
fun MainNavigationScaffold(
    navigationItems: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationSuiteType: NavigationSuiteType =
        NavigationSuiteScaffoldDefaults.navigationSuiteType(WindowAdaptiveInfoDefault),
    navigationSuiteColors: NavigationSuiteColors = NavigationSuiteDefaults.colors(),
    containerColor: Color = NavigationSuiteScaffoldDefaults.containerColor,
    contentColor: Color = NavigationSuiteScaffoldDefaults.contentColor,
    state: NavigationSuiteScaffoldState = rememberNavigationSuiteScaffoldState(),
    navigationItemVerticalArrangement: Arrangement.Vertical =
        NavigationSuiteDefaults.verticalArrangement,
    primaryActionContent: @Composable (() -> Unit) = {},
    primaryActionContentHorizontalAlignment: Alignment.Horizontal =
        NavigationSuiteScaffoldDefaults.primaryActionContentAlignment,
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    hazeState: HazeState,
    tabsCount: Int,
    content: @Composable () -> Unit,
) {
    Surface(modifier = modifier, color = containerColor, contentColor = contentColor) {
        NavigationSuiteScaffoldLayout(
            navigationSuite = {
                NavigationSuite(
                    navigationSuiteType = navigationSuiteType,
                    colors = navigationSuiteColors,
                    primaryActionContent = primaryActionContent,
                    verticalArrangement = navigationItemVerticalArrangement,
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = onTabSelected,
                    backdrop = backdrop,
                    hazeState = hazeState,
                    tabsCount = tabsCount,
                    content = navigationItems
                )
            },
            navigationSuiteType = navigationSuiteType,
            state = state,
            primaryActionContent = primaryActionContent,
            primaryActionContentHorizontalAlignment = primaryActionContentHorizontalAlignment,
            content = {
                Box(
                    modifier = Modifier
                        .navigationSuiteScaffoldConsumeWindowInsets(
                            navigationSuiteType = navigationSuiteType,
                            state = state
                        )
                ) {
                    content()
                }
            }
        )
    }
}

/**
 * Navigation Suite Scaffold 会包裹传入的内容
 * 并根据当前的 [NavigationSuiteType] 在屏幕上放置相应的导航组件
 *
 * 注意：推荐优先使用带有 navigationItems 参数、接受 [NavigationSuiteItem] 列表的
 * [NavigationSuiteScaffold] 重载，而不是当前这个版本
 *
 * 导航组件可以通过 [NavigationSuiteScaffoldState] 进行动画式的显示或隐藏
 *
 * @param navigationSuiteItems 要显示的导航项
 * @param modifier 应用于脚手架导航组件的 [Modifier]
 * @param layoutType 当前的 [NavigationSuiteType] 默认值为
 *                   [NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo]
 * @param navigationSuiteColors 用于确定导航组件容器颜色以及导航组件内部内容首选颜色的
 *                              [NavigationSuiteColors]
 * @param containerColor 导航套件脚手架的背景色(包括传入的 [content] Composable)
 *                       若希望无背景色，可使用 [Color.Transparent]
 * @param contentColor 在导航套件脚手架内部的 [content] 中用于文字与图标的首选颜色
 * @param state 此脚手架导航组件的 [NavigationSuiteScaffoldState]
 * @param content 屏幕的主体内容
 */
@Composable
fun NavigationSuiteScaffold(
    navigationSuiteItems: NavigationSuiteScope.() -> Unit,
    modifier: Modifier = Modifier,
    layoutType: NavigationSuiteType =
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(WindowAdaptiveInfoDefault),
    navigationSuiteColors: NavigationSuiteColors = NavigationSuiteDefaults.colors(),
    containerColor: Color = NavigationSuiteScaffoldDefaults.containerColor,
    contentColor: Color = NavigationSuiteScaffoldDefaults.contentColor,
    state: NavigationSuiteScaffoldState = rememberNavigationSuiteScaffoldState(),
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    hazeState: HazeState,
    tabsCount: Int,
    content: @Composable () -> Unit = {},
) {
    val itemProvider by rememberStateOfItems(content = navigationSuiteItems)
    MainNavigationScaffold(
        navigationItems = {
            itemProvider.itemList.forEach { item ->
                NavigationSuiteItem(
                    isNavigationSuite = true,
                    navigationSuiteType = layoutType,
                    selected = item.selected,
                    onClick = item.onClick,
                    icon = item.icon,
                    label = item.label,
                    modifier = item.modifier,
                    enabled = item.enabled,
                    badge = item.badge,
                    navigationItemColors = null,
                    navigationSuiteItemColors = item.colors,
                    interactionSource = item.interactionSource
                )
            }
        },
        modifier = modifier,
        navigationSuiteType = layoutType,
        navigationSuiteColors = navigationSuiteColors,
        containerColor = containerColor,
        contentColor = contentColor,
        state = state,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        backdrop = backdrop,
        hazeState = hazeState,
        tabsCount = tabsCount,
        content = content
    )
}

/**
 * 为 [NavigationSuiteScaffold] 的内容提供布局 此函数会包裹传入的 [content]
 * 并根据当前的 [NavigationSuiteType] 在屏幕上放置 [navigationSuite] 以及（若存在）
 * [primaryActionContent]
 *
 * 当你需要进行 [NavigationSuiteScaffold] 无法满足的自定义布局时，推荐使用此函数
 *
 * @param navigationSuite 要显示的导航组件，通常为 [NavigationSuite]
 * @param navigationSuiteType 当前的 [NavigationSuiteType]，通常为
 *                            [NavigationSuiteScaffoldDefaults.navigationSuiteType]
 * @param state 此导航套件脚手架布局的 [NavigationSuiteScaffoldState]
 * @param primaryActionContent 可选的主要操作内容通常为 FloatingActionButton
 *                             在垂直导航组件中它会作为头部的一部分显示 在水平导航组件中它会显示在导航组件上方
 * @param primaryActionContentHorizontalAlignment 当主要操作内容与水平导航组件一起显示时其水平对齐方式
 * @param content 你的屏幕内容
 */
@Composable
fun NavigationSuiteScaffoldLayout(
    navigationSuite: @Composable () -> Unit,
    navigationSuiteType: NavigationSuiteType,
    state: NavigationSuiteScaffoldState = rememberNavigationSuiteScaffoldState(),
    primaryActionContent: @Composable (() -> Unit) = {},
    primaryActionContentHorizontalAlignment: Alignment.Horizontal =
        NavigationSuiteScaffoldDefaults.primaryActionContentAlignment,
    content: @Composable () -> Unit,
) {
    val isNavigationBar = navigationSuiteType.isNavigationBar
    val hasNavigation = navigationSuiteType != NavigationSuiteType.None
    var navigationWidth by remember { mutableIntStateOf(value = 0) }
    var navigationHeight by remember { mutableIntStateOf(value = 0) }
    // 只改变主体的约束与位置，不重建 Pager、ViewModel 或页面的组合树。
    val navigationOffset by animateIntAsState(
        targetValue = if (hasNavigation && !isNavigationBar) navigationWidth else 0,
        animationSpec = spring(dampingRatio = 1f, stiffness = 700f),
        label = "NavigationStartOffset"
    )
    val bottomOffset by animateIntAsState(
        targetValue = if (hasNavigation && isNavigationBar) navigationHeight else 0,
        animationSpec = spring(dampingRatio = 1f, stiffness = 700f),
        label = "NavigationBottomOffset"
    )
    val navigationAlpha = remember { Animatable(initialValue = 1f) }
    LaunchedEffect(key1 = navigationSuiteType) {
        navigationAlpha.snapTo(targetValue = 0f)
        navigationAlpha.animateTo(targetValue = 1f, animationSpec = AnimationSpec)
    }

    Layout(
        modifier = Modifier.clipToBounds(),
        content = {
            Box(
                modifier = Modifier
                    .layoutId(layoutId = NavigationSuiteLayoutIdTag)
                    .onSizeChanged { size ->
                        if (isNavigationBar) navigationHeight = size.height
                        else if (hasNavigation) navigationWidth = size.width
                    }
                    .graphicsLayer { alpha = navigationAlpha.value }
            ) {
                if (hasNavigation) navigationSuite()
            }
            Box(modifier = Modifier.layoutId(layoutId = PrimaryActionContentLayoutIdTag)) {
                // 垂直导航的主要操作已放在 header，不重复组合或触发副作用。
                if (hasNavigation && isNavigationBar) primaryActionContent()
            }
            Box(
                modifier = Modifier
                    .layoutId(layoutId = ContentLayoutIdTag)
                    .windowInsetsPadding(
                        insets = WindowInsets.safeDrawing.only(
                            sides = if (isNavigationBar &&
                                (state.currentValue.isVisible || state.isAnimating))
                                WindowInsetsSides.Horizontal
                            else WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                        )
                    )
            ) {
                content()
            }
        }
    ) { measurables, constraints ->
        require(constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
            "NavigationSuiteScaffoldLayout requires bounded window constraints"
        }
        val layoutWidth = constraints.maxWidth
        val layoutHeight = constraints.maxHeight
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val navigationPlaceable = measurables
            .fastFirst { it.layoutId == NavigationSuiteLayoutIdTag }
            .measure(constraints = looseConstraints)
        val primaryActionPlaceable = measurables
            .fastFirst { it.layoutId == PrimaryActionContentLayoutIdTag }
            .measure(constraints = looseConstraints)
        val progress = state.visibilityProgress.coerceIn(minimumValue = 0f, maximumValue = 1f)
        val start = (navigationOffset * progress).toInt().coerceIn(0, layoutWidth)
        val bottom = (bottomOffset * progress).toInt().coerceIn(0, layoutHeight)
        val contentPlaceable = measurables
            .fastFirst { it.layoutId == ContentLayoutIdTag }
            .measure(
                constraints = constraints.copy(
                    minWidth = layoutWidth - start,
                    maxWidth = layoutWidth - start,
                    minHeight = layoutHeight - bottom,
                    maxHeight = layoutHeight - bottom
                )
            )
        layout(width = layoutWidth, height = layoutHeight) {
            contentPlaceable.placeRelative(x = start, y = 0)
            if (hasNavigation && progress > 0f) {
                navigationPlaceable.placeRelative(
                    x = if (isNavigationBar) 0 else
                        ((progress - 1f) * navigationPlaceable.width).toInt(),
                    y = if (isNavigationBar) layoutHeight -
                        (navigationPlaceable.height * progress).toInt() else 0
                )
                if (isNavigationBar) {
                    val positionX = when (primaryActionContentHorizontalAlignment) {
                        Alignment.Start -> PrimaryActionContentPadding.roundToPx()
                        Alignment.CenterHorizontally ->
                            (layoutWidth - primaryActionPlaceable.width) / 2
                        else -> layoutWidth - primaryActionPlaceable.width -
                            PrimaryActionContentPadding.roundToPx()
                    }
                    primaryActionPlaceable.placeRelative(
                        x = positionX.coerceAtLeast(minimumValue = 0),
                        y = (layoutHeight - bottom - primaryActionPlaceable.height -
                            PrimaryActionContentPadding.roundToPx()).coerceAtLeast(minimumValue = 0)
                    )
                }
            }
        }
    }
}

/**
 * 根据当前布局选择主题导航容器，保持导航内容组合稳定。
 * 使用同一侧栏状态处理折叠与展开。
 *
 * For specifics about each navigation component, see [ShortNavigationBar], [WideNavigationRail],
 * [NavigationRail], and [PermanentDrawerSheet].
 *
 * @param navigationSuiteType the [NavigationSuiteType] of the associated [NavigationSuiteScaffold].
 *   Usually [NavigationSuiteScaffoldDefaults.navigationSuiteType]
 * @param modifier the [Modifier] to be applied to the navigation component
 * @param colors [NavigationSuiteColors] that will be used to determine the container (background)
 *   color of the navigation component and the preferred color for content inside the navigation
 *   component
 * @param verticalArrangement the vertical arrangement of the items inside vertical navigation
 *   components, such as the wide navigation rail. It's recommended to use [Arrangement.Top],
 *   [Arrangement.Center], or [Arrangement.Bottom].
 * @param primaryActionContent The optional primary action content of the navigation suite scaffold,
 *   if any. Typically a [androidx.compose.material3.FloatingActionButton]. It'll be displayed
 *   inside vertical navigation components as their header, and above horizontal navigation
 *   components.
 * @param content the content inside the current navigation component, typically
 *   [NavigationSuiteItem]s
 */
@Composable
fun NavigationSuite(
    navigationSuiteType: NavigationSuiteType,
    modifier: Modifier = Modifier,
    colors: NavigationSuiteColors = NavigationSuiteDefaults.colors(),
    verticalArrangement: Arrangement.Vertical = NavigationSuiteDefaults.verticalArrangement,
    primaryActionContent: @Composable (() -> Unit) = {},
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    hazeState: HazeState,
    tabsCount: Int,
    content: @Composable () -> Unit,
) {
    val latestContent by rememberUpdatedState(newValue = content)
    val movableContent = remember { movableContentOf { latestContent() } }
    when (navigationSuiteType) {
        NavigationSuiteType.ShortNavigationBarCompact -> {
            NavigationBar(
                modifier = modifier,
                selectedTabIndex = selectedTabIndex,
                onTabSelected = onTabSelected,
                backdrop = backdrop,
                hazeState = hazeState,
                tabsCount = tabsCount,
                content = movableContent
            )
            /**ShortNavigationBar(
                modifier = modifier,
                containerColor = colors.shortNavigationBarContainerColor,
                contentColor = colors.shortNavigationBarContentColor,
                content = movableContent,
            )*/
        }

        NavigationSuiteType.ShortNavigationBarMedium -> {
            NavigationBar(
                modifier = modifier,
                selectedTabIndex = selectedTabIndex,
                onTabSelected = onTabSelected,
                backdrop = backdrop,
                hazeState = hazeState,
                tabsCount = tabsCount,
                content = movableContent
            )
            /*ShortNavigationBar(
                modifier = modifier,
                containerColor = colors.shortNavigationBarContainerColor,
                contentColor = colors.shortNavigationBarContentColor,
                content = movableContent,
            )*/
        }

        NavigationSuiteType.WideNavigationRailCollapsed,
        NavigationSuiteType.WideNavigationRailExpanded -> {
            ThemedNavigationRail(
                modifier = modifier,
                expanded = navigationSuiteType == NavigationSuiteType.WideNavigationRailExpanded,
                primaryActionContent = primaryActionContent,
                verticalArrangement = verticalArrangement,
                backdrop = backdrop,
                content = movableContent
            )
        }
        // 注意  此函数不支持为 NavigationSuiteType.NavigationBar 类型提供 NavigationBar
        // 而是提供一个高度更高的 ShortNavigationBar  以在视觉上保持一致
        // 建议改用 NavigationSuiteType.ShortNavigationBarVerticalItems
        NavigationSuiteType.NavigationBar -> {
            ShortNavigationBar(
                modifier = modifier.heightIn(min = TallNavigationBarHeight),
                containerColor = colors.navigationBarContainerColor,
                contentColor = colors.navigationBarContentColor,
                content = movableContent,
            )
        }
        // 建议使用 NavigationSuiteType.WideNavigationRail
        // 而非 NavigationSuiteType.NavigationRail
        NavigationSuiteType.NavigationRail -> {
            NavigationRail(
                modifier = modifier,
                header = { primaryActionContent() },
                containerColor = colors.navigationRailContainerColor,
                contentColor = colors.navigationRailContentColor,
            ) {
                if (
                    verticalArrangement == Arrangement.Center ||
                    verticalArrangement == Arrangement.Bottom
                ) {
                    Spacer(Modifier.weight(1f))
                }
                movableContent()
                if (verticalArrangement == Arrangement.Center) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        // It's advised to to use NavigationSuiteType.WideNavigationRail instead of
        // NavigationSuiteType.NavigationDrawer.
        NavigationSuiteType.NavigationDrawer -> {
            PermanentDrawerSheet(
                modifier = modifier,
                drawerContainerColor = colors.navigationDrawerContainerColor,
                drawerContentColor = colors.navigationDrawerContentColor,
            ) {
                primaryActionContent()
                if (
                    verticalArrangement == Arrangement.Center ||
                    verticalArrangement == Arrangement.Bottom
                ) {
                    Spacer(Modifier.weight(1f))
                }
                movableContent()
                if (verticalArrangement == Arrangement.Center) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/*/**
 * The default Material navigation component according to the current [NavigationSuiteType] to be
 * used with the [NavigationSuiteScaffold].
 *
 * Note: It is recommended to use the [NavigationSuite] function with the navigationSuiteType param
 * and that accepts [NavigationSuiteItem]s instead of this one.
 *
 * For specifics about each navigation component, see [NavigationBar], [NavigationRail], and
 * [PermanentDrawerSheet].
 *
 * @param modifier the [Modifier] to be applied to the navigation component
 * @param layoutType the current [NavigationSuiteType] of the [NavigationSuiteScaffold]. Defaults to
 *   [NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo]
 * @param colors [NavigationSuiteColors] that will be used to determine the container (background)
 *   color of the navigation component and the preferred color for content inside the navigation
 *   component
 * @param content the content inside the current navigation component, typically
 *   [NavigationSuiteScope.item]s
 */
@Composable
fun NavigationSuite(
    modifier: Modifier = Modifier,
    layoutType: NavigationSuiteType =
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(WindowAdaptiveInfoDefault),
    colors: NavigationSuiteColors = NavigationSuiteDefaults.colors(),
    content: NavigationSuiteScope.() -> Unit,
) {
    val scope by rememberStateOfItems(content)
    // Define defaultItemColors here since we can't set NavigationSuiteDefaults.itemColors() as a
    // default for the colors param of the NavigationSuiteScope.item non-composable function.
    val defaultItemColors = NavigationSuiteDefaults.itemColors()

    when (layoutType) {
        NavigationSuiteType.NavigationBar -> {
            NavigationBar(
                modifier = modifier,
                containerColor = colors.navigationBarContainerColor,
                contentColor = colors.navigationBarContentColor,
            ) {
                scope.itemList.forEach {
                    NavigationBarItem(
                        modifier = it.modifier,
                        selected = it.selected,
                        onClick = it.onClick,
                        icon = { NavigationItemIcon(icon = it.icon, badge = it.badge) },
                        enabled = it.enabled,
                        label = it.label,
                        alwaysShowLabel = it.alwaysShowLabel,
                        colors =
                            it.colors?.navigationBarItemColors
                                ?: defaultItemColors.navigationBarItemColors,
                        interactionSource = it.interactionSource,
                    )
                }
            }
        }
        NavigationSuiteType.NavigationRail -> {
            NavigationRail(
                modifier = modifier,
                containerColor = colors.navigationRailContainerColor,
                contentColor = colors.navigationRailContentColor,
            ) {
                scope.itemList.forEach {
                    NavigationRailItem(
                        modifier = it.modifier,
                        selected = it.selected,
                        onClick = it.onClick,
                        icon = { NavigationItemIcon(icon = it.icon, badge = it.badge) },
                        enabled = it.enabled,
                        label = it.label,
                        alwaysShowLabel = it.alwaysShowLabel,
                        colors =
                            it.colors?.navigationRailItemColors
                                ?: defaultItemColors.navigationRailItemColors,
                        interactionSource = it.interactionSource,
                    )
                }
            }
        }
        NavigationSuiteType.NavigationDrawer -> {
            PermanentDrawerSheet(
                modifier = modifier,
                drawerContainerColor = colors.navigationDrawerContainerColor,
                drawerContentColor = colors.navigationDrawerContentColor,
            ) {
                scope.itemList.forEach {
                    NavigationDrawerItem(
                        modifier = it.modifier,
                        selected = it.selected,
                        onClick = it.onClick,
                        icon = it.icon,
                        badge = it.badge,
                        label = { it.label?.invoke() ?: Text("") },
                        colors =
                            it.colors?.navigationDrawerItemColors
                                ?: defaultItemColors.navigationDrawerItemColors,
                        interactionSource = it.interactionSource,
                    )
                }
            }
        }
        NavigationSuiteType.None -> {
            /* Do nothing. */
        }
        else -> {
            NavigationSuite(
                navigationSuiteType = layoutType,
                modifier = modifier,
                colors = colors,
            ) {
                scope.itemList.forEach {
                    NavigationSuiteItem(
                        isNavigationSuite = true,
                        navigationSuiteType = layoutType,
                        modifier = it.modifier,
                        selected = it.selected,
                        onClick = it.onClick,
                        icon = it.icon,
                        badge = it.badge,
                        enabled = it.enabled,
                        label = it.label,
                        navigationSuiteItemColors =
                            it.colors ?: NavigationSuiteDefaults.itemColors(),
                        navigationItemColors = null,
                        interactionSource = it.interactionSource,
                    )
                }
            }
        }
    }
}*/

/**
 * The default Material navigation item component according to the current [NavigationSuiteType] to
 * be used with the [NavigationSuite] that accepts this function.
 *
 * For specifics about each navigation component, see [ShortNavigationBarItem],
 * [WideNavigationRailItem], [NavigationRailItem], and [NavigationDrawerItem].
 *
 * @param selected whether this item is selected
 * @param onClick called when this item is clicked
 * @param icon icon for this item, typically an [Icon]
 * @param label the text label for this item
 * @param modifier the [Modifier] to be applied to this item
 * @param navigationSuiteType the current [NavigationSuiteType] of the associated [NavigationSuite].
 *   Defaults to [NavigationSuiteScaffoldDefaults.navigationSuiteType]
 * @param enabled controls the enabled state of this item. When `false`, this component will not
 *   respond to user input, and it will appear visually disabled and disabled to accessibility
 *   services. Note: as of now, for [NavigationDrawerItem], this is always `true`.
 * @param badge optional badge to show on this item
 * @param colors [NavigationItemColors] that will be used to resolve the colors used for this item
 *   in different states. If null, a default Material colors for each specific item will be used.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting [Interaction]s for this item. You can use this to change the item's appearance or
 *   preview the item in different states. Note that if `null` is provided, interactions will still
 *   happen internally.
 */
@Composable
fun NavigationSuiteItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable (() -> Unit)?,
    modifier: Modifier = Modifier,
    navigationSuiteType: NavigationSuiteType =
        NavigationSuiteScaffoldDefaults.navigationSuiteType(WindowAdaptiveInfoDefault),
    enabled: Boolean = true,
    badge: @Composable (() -> Unit)? = null,
    colors: NavigationItemColors? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    NavigationSuiteItem(
        isNavigationSuite = false,
        navigationSuiteType = navigationSuiteType,
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = label,
        modifier = modifier,
        enabled = enabled,
        badge = badge,
        navigationItemColors = colors,
        navigationSuiteItemColors = null,
        interactionSource = interactionSource,
    )
}

/** 按布局类型创建导航项，并传递选中、禁用和交互状态 */
@Composable
private fun NavigationSuiteItem(
    isNavigationSuite: Boolean,
    navigationSuiteType: NavigationSuiteType,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable (() -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
    badge: @Composable (() -> Unit)?,
    navigationItemColors: NavigationItemColors?,
    navigationSuiteItemColors: NavigationSuiteItemColors?,
    interactionSource: MutableInteractionSource?,
) {
    when (navigationSuiteType) {
        NavigationSuiteType.ShortNavigationBarCompact,
        NavigationSuiteType.ShortNavigationBarMedium -> {
            val iconPosition =
                if (navigationSuiteType == NavigationSuiteType.ShortNavigationBarCompact) {
                    NavigationItemIconPosition.Top
                } else {
                    NavigationItemIconPosition.Start
                }
            ShortNavigationBarItem(
                selected = selected,
                onClick = onClick,
                icon = { NavigationItemIcon(icon = icon, badge = badge) },
                label = label,
                modifier = modifier,
                enabled = enabled,
                iconPosition = iconPosition,
                colors = navigationItemColors ?: ShortNavigationBarItemDefaults.colors(),
                interactionSource = interactionSource,
            )
        }
        NavigationSuiteType.WideNavigationRailCollapsed,
        NavigationSuiteType.WideNavigationRailExpanded -> {
            WideNavigationRailItem(
                railExpanded =
                    navigationSuiteType == NavigationSuiteType.WideNavigationRailExpanded,
                selected = selected,
                onClick = onClick,
                icon = { NavigationItemIcon(icon = icon, badge = badge) },
                label = label,
                modifier = modifier,
                enabled = enabled,
                colors = navigationItemColors ?: WideNavigationRailItemDefaults.colors(),
                interactionSource = interactionSource,
            )
        }
        // Note: This function does not support providing a NavigationBarItem for the
        // NavigationSuiteType.NavigationBar type due to the NavigationBarItem being limited to
        // RowScope. Instead we provide ShortNavigationBarItem with a top padding so that it is
        // visually the same.
        // It's advised to to use NavigationSuiteType.ShortNavigationBarVerticalItems instead.
        NavigationSuiteType.NavigationBar -> {
            val defaultColors =
                navigationSuiteItemColors?.navigationBarItemColors
                    ?: NavigationBarItemDefaults.colors()
            val actualColors =
                if ((!isNavigationSuite && navigationItemColors == null) || isNavigationSuite) {
                    ShortNavigationBarItemDefaults.colors(
                        selectedIconColor = defaultColors.selectedIconColor,
                        selectedTextColor = defaultColors.selectedTextColor,
                        selectedIndicatorColor = defaultColors.selectedIndicatorColor,
                        unselectedIconColor = defaultColors.unselectedIconColor,
                        unselectedTextColor = defaultColors.unselectedTextColor,
                        disabledIconColor = defaultColors.disabledIconColor,
                        disabledTextColor = defaultColors.disabledTextColor,
                    )
                } else {
                    navigationItemColors!!
                }

            ShortNavigationBarItem(
                selected = selected,
                onClick = onClick,
                icon = { NavigationItemIcon(icon = icon, badge = badge) },
                label = label,
                modifier = modifier.padding(top = 8.dp),
                enabled = enabled,
                colors = actualColors,
                interactionSource = interactionSource,
            )
        }
        // It's advised to to use NavigationSuiteType.WideNavigationRail instead of
        // NavigationSuiteType.NavigationRail.
        NavigationSuiteType.NavigationRail -> {
            val actualColors =
                if (isNavigationSuite) {
                    navigationSuiteItemColors?.navigationRailItemColors
                        ?: NavigationRailItemDefaults.colors()
                } else {
                    if (navigationItemColors != null) {
                        NavigationRailItemDefaults.colors(
                            selectedIconColor = navigationItemColors.selectedIconColor,
                            selectedTextColor = navigationItemColors.selectedTextColor,
                            indicatorColor = navigationItemColors.selectedIndicatorColor,
                            unselectedIconColor = navigationItemColors.unselectedIconColor,
                            unselectedTextColor = navigationItemColors.unselectedTextColor,
                            disabledIconColor = navigationItemColors.disabledIconColor,
                            disabledTextColor = navigationItemColors.disabledTextColor,
                        )
                    } else {
                        NavigationSuiteDefaults.itemColors().navigationRailItemColors
                    }
                }
            NavigationRailItem(
                selected = selected,
                onClick = onClick,
                icon = { NavigationItemIcon(icon = icon, badge = badge) },
                label = label,
                modifier = modifier,
                enabled = enabled,
                colors = actualColors,
                interactionSource = interactionSource,
            )
        }
        // It's advised to to use NavigationSuiteType.WideNavigationRail instead of
        // NavigationSuiteType.NavigationDrawer.
        NavigationSuiteType.NavigationDrawer -> {
            val actualColors =
                if (isNavigationSuite) {
                    navigationSuiteItemColors?.navigationDrawerItemColors
                        ?: NavigationDrawerItemDefaults.colors()
                } else {
                    if (navigationItemColors != null) {
                        NavigationDrawerItemDefaults.colors(
                            selectedIconColor = navigationItemColors.selectedIconColor,
                            selectedTextColor = navigationItemColors.selectedTextColor,
                            unselectedIconColor = navigationItemColors.unselectedIconColor,
                            unselectedTextColor = navigationItemColors.unselectedTextColor,
                            selectedContainerColor = navigationItemColors.selectedIndicatorColor,
                        )
                    } else {
                        NavigationSuiteDefaults.itemColors().navigationDrawerItemColors
                    }
                }

            NavigationDrawerItem(
                modifier = modifier,
                selected = selected,
                onClick = onClick,
                icon = icon,
                badge = badge,
                label = { label?.invoke() ?: Text("") },
                colors = actualColors,
                interactionSource = interactionSource,
            )
        }
    }
}

/** The scope associated with the [NavigationSuiteScope]. */
sealed interface NavigationSuiteScope {

    /**
     * This function sets the parameters of the default Material navigation item to be used with the
     * Navigation Suite Scaffold. The item is called in [NavigationSuite], according to the current
     * [NavigationSuiteType].
     *
     * For specifics about each item component, see [NavigationBarItem], [NavigationRailItem], and
     * [NavigationDrawerItem].
     *
     * @param selected whether this item is selected
     * @param onClick called when this item is clicked
     * @param icon icon for this item, typically an [Icon]
     * @param modifier the [Modifier] to be applied to this item
     * @param enabled controls the enabled state of this item. When `false`, this component will not
     *   respond to user input, and it will appear visually disabled and disabled to accessibility
     *   services. Note: as of now, for [NavigationDrawerItem], this is always `true`.
     * @param label the text label for this item
     * @param alwaysShowLabel whether to always show the label for this item. If `false`, the label
     *   will only be shown when this item is selected. Note: for [NavigationDrawerItem] this is
     *   always `true`
     * @param badge optional badge to show on this item
     * @param colors [NavigationSuiteItemColors] that will be used to resolve the colors used for
     *   this item in different states. If null, [NavigationSuiteDefaults.itemColors] will be used.
     * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
     *   emitting [Interaction]s for this item. You can use this to change the item's appearance or
     *   preview the item in different states. Note that if `null` is provided, interactions will
     *   still happen internally.
     */
    fun item(
        selected: Boolean,
        onClick: () -> Unit,
        icon: @Composable () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        label: @Composable (() -> Unit)? = null,
        alwaysShowLabel: Boolean = true,
        badge: (@Composable () -> Unit)? = null,
        colors: NavigationSuiteItemColors? = null,
        interactionSource: MutableInteractionSource? = null,
    )
}

/**
 * Class that describes the different navigation suite types of the [NavigationSuiteScaffold].
 *
 * The [NavigationSuiteType] informs the [NavigationSuite] of what navigation component to expect.
 */
@JvmInline
value class NavigationSuiteType private constructor(private val description: String) {
    override fun toString(): String {
        return description
    }

    companion object {
        /**
         * A navigation suite type that instructs the [NavigationSuite] to expect a
         * [ShortNavigationBar] with vertical [ShortNavigationBarItem]s that will be displayed at
         * the bottom of the screen.
         *
         * @see [ShortNavigationBar]
         */
        val ShortNavigationBarCompact =
            NavigationSuiteType(description = "ShortNavigationBarCompact")

        /**
         * A navigation suite type that instructs the [NavigationSuite] to expect a
         * [ShortNavigationBar] with horizontal [ShortNavigationBarItem]s that will be displayed at
         * the bottom of the screen.
         *
         * @see [ShortNavigationBar]
         */
        val ShortNavigationBarMedium = NavigationSuiteType(description = "ShortNavigationBarMedium")

        /**
         * A navigation suite type that instructs the [NavigationSuite] to expect a collapsed
         * [WideNavigationRail] that will be displayed at the start of the screen.
         *
         * @see [WideNavigationRail]
         */
        val WideNavigationRailCollapsed =
            NavigationSuiteType(description = "WideNavigationRailCollapsed")

        /**
         * A navigation suite type that instructs the [NavigationSuite] to expect an expanded
         * [WideNavigationRail] that will be displayed at the start of the screen.
         *
         * @see [WideNavigationRail]
         */
        val WideNavigationRailExpanded =
            NavigationSuiteType(description = "WideNavigationRailExpanded")

        /**
         * A navigation suite type that instructs the [NavigationSuite] to expect a [NavigationBar]
         * that will be displayed at the bottom of the screen.
         *
         * Note: It's recommended to use [ShortNavigationBarCompact] instead of this layout type.
         *
         * @see [NavigationBar]
         */
        val NavigationBar = NavigationSuiteType(description = "NavigationBar")

        /**
         * A navigation suite type that instructs the [NavigationSuite] to expect a [NavigationRail]
         * that will be displayed at the start of the screen.
         *
         * Note: It's recommended to use [WideNavigationRailCollapsed] instead of this layout type.
         *
         * @see [NavigationRail]
         */
        val NavigationRail = NavigationSuiteType(description = "NavigationRail")

        /**
         * A navigation suite type that instructs the [NavigationSuite] to expect a
         * [PermanentDrawerSheet] that will be displayed at the start of the screen.
         *
         * Note: It's recommended to use [WideNavigationRailExpanded] instead of this layout type.
         *
         * @see [PermanentDrawerSheet]
         */
        val NavigationDrawer = NavigationSuiteType(description = "NavigationDrawer")

        /**
         * A navigation suite type that instructs the [NavigationSuite] to not display any
         * navigation components on the screen.
         *
         * Note: It's recommended to use [NavigationSuiteScaffoldState] instead of this layout type
         * and set the visibility of the navigation component to hidden.
         */
        val None = NavigationSuiteType(description = "None")
    }
}

/** Contains the default values used by the [NavigationSuiteScaffold]. */
object NavigationSuiteScaffoldDefaults {
    /**
     * Returns the recommended [NavigationSuiteType] according to the provided [WindowAdaptiveInfo],
     * following the Material specifications. Usually used with the [NavigationSuiteScaffold] and
     * related APIs.
     *
     * @param adaptiveInfo the provided [WindowAdaptiveInfo]
     * @see NavigationSuiteScaffold
     */
    fun navigationSuiteType(adaptiveInfo: WindowAdaptiveInfo): NavigationSuiteType {
        return with(receiver = adaptiveInfo) {
            when {
                !windowSizeClass.isWidthAtLeastBreakpoint(
                    widthDpBreakpoint = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
                ) -> NavigationSuiteType.ShortNavigationBarCompact
                windowPosture.isTabletop || !windowSizeClass.isHeightAtLeastBreakpoint(
                    heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND
                ) -> NavigationSuiteType.ShortNavigationBarMedium
                windowSizeClass.isWidthAtLeastBreakpoint(widthDpBreakpoint = 1200) ->
                    NavigationSuiteType.WideNavigationRailExpanded
                else -> NavigationSuiteType.WideNavigationRailCollapsed
            }
        }
    }

    /**
     * Returns the standard [NavigationSuiteType] according to the provided [WindowAdaptiveInfo].
     * Usually used with the [NavigationSuiteScaffold] and related APIs.
     *
     * Note: It's recommended to use [navigationSuiteType] instead of this function, as that one
     * offers extended and preferred types.
     *
     * @param adaptiveInfo the provided [WindowAdaptiveInfo]
     * @see NavigationSuiteScaffold
     * @see navigationSuiteType
     */
    fun calculateFromAdaptiveInfo(adaptiveInfo: WindowAdaptiveInfo): NavigationSuiteType {
        return navigationSuiteType(adaptiveInfo = adaptiveInfo)
    }

    /** Default container color for a navigation suite scaffold. */
    val containerColor: Color
        @Composable get() = MaterialTheme.colorScheme.background

    /** Default content color for a navigation suite scaffold. */
    val contentColor: Color
        @Composable get() = MaterialTheme.colorScheme.onBackground

    /** Default primary action content alignment for a navigation suite scaffold. */
    val primaryActionContentAlignment = Alignment.End
}

/** Contains the default values used by the [NavigationSuite]. */
object NavigationSuiteDefaults {
    /** Default items vertical arrangement for a navigation suite. */
    val verticalArrangement = Arrangement.Top

    /**
     * Creates a [NavigationSuiteColors] with the provided colors for the container color, according
     * to the Material specification.
     *
     * Use [Color.Transparent] for the navigation*ContainerColor to have no color. The
     * navigation*ContentColor will default to either the matching content color for
     * navigation*ContainerColor, or to the current [LocalContentColor] if navigation*ContainerColor
     * is not a color from the theme.
     *
     * @param shortNavigationBarContainerColor the container color for the [ShortNavigationBar]
     * @param shortNavigationBarContentColor the content color for the [ShortNavigationBar]
     * @param wideNavigationRailColors the [WideNavigationRailColors] for the [WideNavigationRail]
     * @param navigationBarContainerColor the default container color for the [NavigationBar]
     * @param navigationBarContentColor the default content color for the [NavigationBar]
     * @param navigationRailContainerColor the default container color for the [NavigationRail]
     * @param navigationRailContentColor the default content color for the [NavigationRail]
     * @param navigationDrawerContainerColor the default container color for the
     *   [PermanentDrawerSheet]
     * @param navigationDrawerContentColor the default content color for the [PermanentDrawerSheet]
     */
    @Composable
    fun colors(
        shortNavigationBarContentColor: Color = ShortNavigationBarDefaults.contentColor,
        shortNavigationBarContainerColor: Color = ShortNavigationBarDefaults.containerColor,
        wideNavigationRailColors: WideNavigationRailColors = WideNavigationRailDefaults.colors(),
        navigationBarContainerColor: Color = NavigationBarDefaults.containerColor,
        navigationBarContentColor: Color = contentColorFor(navigationBarContainerColor),
        navigationRailContainerColor: Color = NavigationRailDefaults.ContainerColor,
        navigationRailContentColor: Color = contentColorFor(navigationRailContainerColor),
        navigationDrawerContainerColor: Color =
            @Suppress("DEPRECATION") DrawerDefaults.containerColor,
        navigationDrawerContentColor: Color = contentColorFor(navigationDrawerContainerColor),
    ): NavigationSuiteColors =
        NavigationSuiteColors(
            navigationDrawerContentColor = navigationDrawerContentColor,
            shortNavigationBarContentColor = shortNavigationBarContentColor,
            shortNavigationBarContainerColor = shortNavigationBarContainerColor,
            wideNavigationRailColors = wideNavigationRailColors,
            navigationBarContainerColor = navigationBarContainerColor,
            navigationBarContentColor = navigationBarContentColor,
            navigationRailContainerColor = navigationRailContainerColor,
            navigationRailContentColor = navigationRailContentColor,
            navigationDrawerContainerColor = navigationDrawerContainerColor,
        )

    /**
     * Creates a [NavigationSuiteColors] with the provided colors for the container color, according
     * to the Material specification.
     *
     * Use [Color.Transparent] for the navigation*ContainerColor to have no color. The
     * navigation*ContentColor will default to either the matching content color for
     * navigation*ContainerColor, or to the current [LocalContentColor] if navigation*ContainerColor
     * is not a color from the theme.
     *
     * @param navigationBarContainerColor the default container color for the [NavigationBar]
     * @param navigationBarContentColor the default content color for the [NavigationBar]
     * @param navigationRailContainerColor the default container color for the [NavigationRail]
     * @param navigationRailContentColor the default content color for the [NavigationRail]
     * @param navigationDrawerContainerColor the default container color for the
     *   [PermanentDrawerSheet]
     * @param navigationDrawerContentColor the default content color for the [PermanentDrawerSheet]
     */
    @Deprecated(
        message =
            "Deprecated in favor of colors with shortNavigationBar*Color and " +
                    "wideNavigationRailColors parameters",
        level = DeprecationLevel.HIDDEN,
    )
    @Composable
    fun colors(
        navigationBarContainerColor: Color = NavigationBarDefaults.containerColor,
        navigationBarContentColor: Color = contentColorFor(navigationBarContainerColor),
        navigationRailContainerColor: Color = NavigationRailDefaults.ContainerColor,
        navigationRailContentColor: Color = contentColorFor(navigationRailContainerColor),
        navigationDrawerContainerColor: Color =
            @Suppress("DEPRECATION") DrawerDefaults.containerColor,
        navigationDrawerContentColor: Color = contentColorFor(navigationDrawerContainerColor),
    ): NavigationSuiteColors =
        NavigationSuiteColors(
            shortNavigationBarContainerColor = ShortNavigationBarDefaults.containerColor,
            shortNavigationBarContentColor = ShortNavigationBarDefaults.contentColor,
            wideNavigationRailColors = WideNavigationRailDefaults.colors(),
            navigationBarContainerColor = navigationBarContainerColor,
            navigationBarContentColor = navigationBarContentColor,
            navigationRailContainerColor = navigationRailContainerColor,
            navigationRailContentColor = navigationRailContentColor,
            navigationDrawerContainerColor = navigationDrawerContainerColor,
            navigationDrawerContentColor = navigationDrawerContentColor,
        )

    /**
     * Creates a [NavigationSuiteItemColors] with the provided colors for a
     * [NavigationSuiteScope.item].
     *
     * For specifics about each navigation item colors see [NavigationBarItemColors],
     * [NavigationRailItemColors], and [NavigationDrawerItemColors].
     *
     * @param navigationBarItemColors the [NavigationBarItemColors] associated with the
     *   [NavigationBarItem] of the [NavigationSuiteScope.item]
     * @param navigationRailItemColors the [NavigationRailItemColors] associated with the
     *   [NavigationRailItem] of the [NavigationSuiteScope.item]
     * @param navigationDrawerItemColors the [NavigationDrawerItemColors] associated with the
     *   [NavigationDrawerItem] of the [NavigationSuiteScope.item]
     */
    @Composable
    fun itemColors(
        navigationBarItemColors: NavigationBarItemColors = NavigationBarItemDefaults.colors(),
        navigationRailItemColors: NavigationRailItemColors = NavigationRailItemDefaults.colors(),
        navigationDrawerItemColors: NavigationDrawerItemColors =
            NavigationDrawerItemDefaults.colors(),
    ): NavigationSuiteItemColors =
        NavigationSuiteItemColors(
            navigationBarItemColors = navigationBarItemColors,
            navigationRailItemColors = navigationRailItemColors,
            navigationDrawerItemColors = navigationDrawerItemColors,
        )
}

/**
 * Represents the colors of a [NavigationSuite].
 *
 * For specifics about each navigation component colors see [NavigationBarDefaults],
 * [NavigationRailDefaults], and [DrawerDefaults].
 *
 * @param shortNavigationBarContainerColor the container color for the [ShortNavigationBar] of the
 *   [NavigationSuite]
 * @param shortNavigationBarContentColor the content color for the [ShortNavigationBar] of the
 *   [NavigationSuite]
 * @param wideNavigationRailColors the [WideNavigationRailColors] for the [WideNavigationRail] of
 *   the [NavigationSuite]
 * @param navigationBarContainerColor the container color for the [NavigationBar] of the
 *   [NavigationSuite]
 * @param navigationBarContentColor the content color for the [NavigationBar] of the
 *   [NavigationSuite]
 * @param navigationRailContainerColor the container color for the [NavigationRail] of the
 *   [NavigationSuite]
 * @param navigationRailContentColor the content color for the [NavigationRail] of the
 *   [NavigationSuite]
 * @param navigationDrawerContainerColor the container color for the [PermanentDrawerSheet] of the
 *   [NavigationSuite]
 * @param navigationDrawerContentColor the content color for the [PermanentDrawerSheet] of the
 *   [NavigationSuite]
 */
class NavigationSuiteColors
internal constructor(
    val shortNavigationBarContainerColor: Color,
    val shortNavigationBarContentColor: Color,
    val wideNavigationRailColors: WideNavigationRailColors,
    val navigationBarContainerColor: Color,
    val navigationBarContentColor: Color,
    val navigationRailContainerColor: Color,
    val navigationRailContentColor: Color,
    val navigationDrawerContainerColor: Color,
    val navigationDrawerContentColor: Color,
)

/**
 * Represents the colors of a [NavigationSuiteScope.item].
 *
 * For specifics about each navigation item colors see [NavigationBarItemColors],
 * [NavigationRailItemColors], and [NavigationDrawerItemColors].
 *
 * @param navigationBarItemColors the [NavigationBarItemColors] associated with the
 *   [NavigationBarItem] of the [NavigationSuiteScope.item]
 * @param navigationRailItemColors the [NavigationRailItemColors] associated with the
 *   [NavigationRailItem] of the [NavigationSuiteScope.item]
 * @param navigationDrawerItemColors the [NavigationDrawerItemColors] associated with the
 *   [NavigationDrawerItem] of the [NavigationSuiteScope.item]
 */
class NavigationSuiteItemColors(
    val navigationBarItemColors: NavigationBarItemColors,
    val navigationRailItemColors: NavigationRailItemColors,
    val navigationDrawerItemColors: NavigationDrawerItemColors,
)

internal val WindowAdaptiveInfoDefault
    @Composable get() = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)

internal val NavigationSuiteScaffoldValue.isVisible
    get() = this == NavigationSuiteScaffoldValue.Visible

internal class NavigationSuiteScaffoldStateImpl(var initialValue: NavigationSuiteScaffoldValue) :
    NavigationSuiteScaffoldState {
    private val internalValue: Float = if (initialValue.isVisible) Visible else Hidden
    private val internalState = Animatable(internalValue, Float.VectorConverter)
    private var settledValue by androidx.compose.runtime.mutableStateOf(value = initialValue)

    override val visibilityProgress: Float
        get() = internalState.value

    override val isAnimating: Boolean
        get() = internalState.isRunning

    override val targetValue: NavigationSuiteScaffoldValue
        get() =
            if (internalState.targetValue == Visible) {
                NavigationSuiteScaffoldValue.Visible
            } else {
                NavigationSuiteScaffoldValue.Hidden
            }

    override val currentValue: NavigationSuiteScaffoldValue
        get() = settledValue

    /** 完成收起动画后才更新已到达状态；被反向操作取消时保持上一终态 */
    override suspend fun hide() {
        internalState.animateTo(targetValue = Hidden, animationSpec = AnimationSpec)
        settledValue = NavigationSuiteScaffoldValue.Hidden
    }

    /** 完成展开动画后更新已到达状态 */
    override suspend fun show() {
        internalState.animateTo(targetValue = Visible, animationSpec = AnimationSpec)
        settledValue = NavigationSuiteScaffoldValue.Visible
    }

    /** 根据动画目标反向切换，快速连续调用不会误用上一终态 */
    override suspend fun toggle() {
        if (targetValue.isVisible) hide() else show()
    }

    /** 直接同步动画值与终态，不再额外触发布局动画 */
    override suspend fun snapTo(targetValue: NavigationSuiteScaffoldValue) {
        internalState.snapTo(targetValue = if (targetValue.isVisible) Visible else Hidden)
        settledValue = targetValue
    }

    companion object {
        private const val Hidden = 0f
        private const val Visible = 1f

        /** The default [Saver] implementation for [NavigationSuiteScaffoldState]. */
        fun Saver() =
            Saver<NavigationSuiteScaffoldState, String>(
                save = { it.targetValue.name },
                restore = { NavigationSuiteScaffoldStateImpl(NavigationSuiteScaffoldValue.valueOf(it)) },
            )
    }
}

/** 内容已被导航栏实际占位避让，向页面传递对应的已消费系统边距 */
@Composable
private fun Modifier.navigationSuiteScaffoldConsumeWindowInsets(
    navigationSuiteType: NavigationSuiteType,
    state: NavigationSuiteScaffoldState,
): Modifier =
    consumeWindowInsets(
        if (state.currentValue == NavigationSuiteScaffoldValue.Hidden && !state.isAnimating) {
            NoWindowInsets
        } else {
            when (navigationSuiteType) {
                NavigationSuiteType.ShortNavigationBarCompact,
                NavigationSuiteType.ShortNavigationBarMedium ->
                    ShortNavigationBarDefaults.windowInsets.only(WindowInsetsSides.Bottom)
                NavigationSuiteType.WideNavigationRailCollapsed,
                NavigationSuiteType.WideNavigationRailExpanded ->
                    WideNavigationRailDefaults.windowInsets.only(WindowInsetsSides.Start)
                NavigationSuiteType.NavigationBar ->
                    NavigationBarDefaults.windowInsets.only(WindowInsetsSides.Bottom)
                NavigationSuiteType.NavigationRail ->
                    NavigationRailDefaults.windowInsets.only(WindowInsetsSides.Start)
                NavigationSuiteType.NavigationDrawer ->
                    DrawerDefaults.windowInsets.only(WindowInsetsSides.Start)
                else -> NoWindowInsets
            }
        }
    )

private val NavigationSuiteType.isNavigationBar
    get() =
        this == NavigationSuiteType.ShortNavigationBarCompact ||
                this == NavigationSuiteType.ShortNavigationBarMedium ||
                this == NavigationSuiteType.NavigationBar

private interface NavigationSuiteItemProvider {
    val itemsCount: Int
    val itemList: MutableVector<NavigationSuiteItem>
}

private class NavigationSuiteItem(
    val selected: Boolean,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit,
    val modifier: Modifier,
    val enabled: Boolean,
    val label: @Composable (() -> Unit)?,
    val alwaysShowLabel: Boolean,
    val badge: (@Composable () -> Unit)?,
    val colors: NavigationSuiteItemColors?,
    val interactionSource: MutableInteractionSource?,
)

private class NavigationSuiteScopeImpl : NavigationSuiteScope, NavigationSuiteItemProvider {

    /** 将 DSL 项保存为稳定顺序的导航配置，供入口真正渲染 */
    override fun item(
        selected: Boolean,
        onClick: () -> Unit,
        icon: @Composable () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        label: @Composable (() -> Unit)?,
        alwaysShowLabel: Boolean,
        badge: (@Composable () -> Unit)?,
        colors: NavigationSuiteItemColors?,
        interactionSource: MutableInteractionSource?,
    ) {
        itemList.add(
            NavigationSuiteItem(
                selected = selected,
                onClick = onClick,
                icon = icon,
                modifier = modifier,
                enabled = enabled,
                label = label,
                alwaysShowLabel = alwaysShowLabel,
                badge = badge,
                colors = colors,
                interactionSource = interactionSource,
            )
        )
    }

    override val itemList: MutableVector<NavigationSuiteItem> = mutableVectorOf()

    override val itemsCount: Int
        get() = itemList.size
}

/** 读取最新 DSL 配置并在其依赖变化时重建导航项列表 */
@Composable
private fun rememberStateOfItems(
    content: NavigationSuiteScope.() -> Unit
): State<NavigationSuiteItemProvider> {
    val latestContent = rememberUpdatedState(content)
    return remember { derivedStateOf { NavigationSuiteScopeImpl().apply(latestContent.value) } }
}

/** 渲染导航项图标，可选地在图标右上角叠加角标 */
@Composable
private fun NavigationItemIcon(
    icon: @Composable () -> Unit,
    badge: (@Composable () -> Unit)? = null,
) {
    if (badge != null) {
        BadgedBox(badge = { badge.invoke() }) { icon() }
    } else {
        icon()
    }
}

private const val SpringDefaultSpatialDamping = 0.9f
private const val SpringDefaultSpatialStiffness = 700.0f
private const val NavigationSuiteLayoutIdTag = "navigationSuite"
private const val PrimaryActionContentLayoutIdTag = "primaryActionContent"
private const val ContentLayoutIdTag = "content"

private val TallNavigationBarHeight = 80.dp
private val PrimaryActionContentPadding = 16.dp
private val NoWindowInsets = WindowInsets(0, 0, 0, 0)
private val AnimationSpec: SpringSpec<Float> =
    spring(dampingRatio = SpringDefaultSpatialDamping, stiffness = SpringDefaultSpatialStiffness)


/*@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScaffold(
    topAppBar: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = WindowInsets
        .systemBars.union(insets = WindowInsets.displayCutout),
    content: @Composable (PaddingValues) -> Unit
) {

    val windowSizeClass = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true).windowSizeClass

    val safeInsets = remember(key1 = contentWindowInsets) {
        MutableWindowInsets(initialInsets = contentWindowInsets)
    }

    val contentPadding = remember {
        object : PaddingValues {
            var paddingHolder by mutableStateOf(value = PaddingValues(all = 0.dp))
            override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
                paddingHolder.calculateLeftPadding(layoutDirection = layoutDirection)
            override fun calculateTopPadding(): Dp = paddingHolder.calculateTopPadding()
            override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
                paddingHolder.calculateRightPadding(layoutDirection = layoutDirection)
            override fun calculateBottomPadding(): Dp = paddingHolder.calculateBottomPadding()
        }
    }


    val topAppBarContainer = remember(key1 = topAppBar) {
        @Composable
        {
            Box {
                topAppBar()
            }
        }
    }

    val contentContainer = remember(
        key1 = content,
        key2 = contentPadding
    ) {
        @Composable
        {
            Box {
                content(contentPadding)
            }
        }
    }

    SubcomposeLayout { constraints ->

        windowSizeClass.

        val layoutWidth = constraints.maxWidth
        val layoutHeight = constraints.maxHeight

        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        val topInset = safeInsets.getTop(
            density = this@SubcomposeLayout
        )
        val leftInset = safeInsets.getLeft(
            density = this@SubcomposeLayout,
            layoutDirection = layoutDirection
        )
        val rightInset = safeInsets.getRight(
            density = this@SubcomposeLayout,
            layoutDirection = layoutDirection
        )
        val bottomInset = safeInsets.getBottom(
            density = this@SubcomposeLayout
        )
        // 测量 TopAppBar
        val topAppBarPlaceable = subcompose(
            slotId = MainScaffoldContent.TopAppBar,
            content = topAppBarContainer
        ).first().measure(constraints = looseConstraints)
        val contentPlaceable =
            subcompose(
                slotId = MainScaffoldContent.MainContent,
                content = contentContainer
            )
                .first()
                .measure(looseConstraints)

        // Update the backing state for the content padding before subcomposing the body
        val insets = contentWindowInsets.asPaddingValues(density = this)
        contentPadding.paddingHolder =
            PaddingValues(
                top =
                    if (topAppBarPlaceable.width == 0 && topAppBarPlaceable.height == 0)
                        insets.calculateTopPadding()
                    else topAppBarPlaceable.height.toDp(),
                bottom =
                    if (isBottomBarEmpty) {
                        insets.calculateBottomPadding()
                    } else {
                        bottomBarPlaceable.height.toDp()
                    },
                start = insets.calculateStartPadding(layoutDirection),
                end = insets.calculateEndPadding(layoutDirection),
            )

        layout(
            width = layoutWidth,
            height = layoutHeight
        ) {
            // Placing to control drawing order to match default elevation of each placeable
            contentPlaceable.place(x = 0, y = 0)
            // 放置 TopAppBar
            topAppBarPlaceable.place(x = 0, y = 0)
        }

        constraints

    }
}

private enum class MainScaffoldContent {
    TopAppBar,
    MainContent,
}*/