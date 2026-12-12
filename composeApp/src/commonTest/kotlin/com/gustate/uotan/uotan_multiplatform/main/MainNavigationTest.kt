package com.gustate.uotan.uotan_multiplatform.main

import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.window.core.layout.WindowSizeClass
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteScaffoldDefaults
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteScaffoldStateImpl
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteScaffoldValue
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteType
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** 验证窗口断点与可恢复导航状态，不依赖登录服务或设备方向枚举 */
class MainNavigationTest {
    /** 紧凑宽度始终使用底栏，包括窄分屏窗口 */
    @Test
    fun compactWidthUsesBottomBar() {
        assertEquals(
            expected = NavigationSuiteType.ShortNavigationBarCompact,
            actual = layoutType(width = 0, height = 900)
        )
    }

    /** 手机横屏高度不足时保留底栏，避免五个侧栏项被裁切 */
    @Test
    fun compactHeightUsesBottomBar() {
        assertEquals(
            expected = NavigationSuiteType.ShortNavigationBarMedium,
            actual = layoutType(width = 840, height = 0)
        )
    }

    /** 平板中等窗口采用折叠侧栏，大窗口采用展开侧栏 */
    @Test
    fun sufficientSpaceUsesRail() {
        assertEquals(
            expected = NavigationSuiteType.WideNavigationRailCollapsed,
            actual = layoutType(width = 600, height = 480)
        )
        assertEquals(
            expected = NavigationSuiteType.WideNavigationRailExpanded,
            actual = layoutType(width = 1200, height = 900)
        )
    }

    /** 桌面折叠姿态优先于宽度，避免导航跨越铰链布局 */
    @Test
    fun tabletopUsesBottomBar() {
        assertEquals(
            expected = NavigationSuiteType.ShortNavigationBarMedium,
            actual = layoutType(width = 1200, height = 900, isTabletop = true)
        )
    }

    /** snapTo 必须同步比例、目标与终态，不留下额外布局动画 */
    @Test
    fun snapSynchronizesVisibility() = runBlocking {
        val state = NavigationSuiteScaffoldStateImpl(
            initialValue = NavigationSuiteScaffoldValue.Visible
        )
        state.snapTo(targetValue = NavigationSuiteScaffoldValue.Hidden)
        assertEquals(expected = 0f, actual = state.visibilityProgress)
        assertEquals(expected = NavigationSuiteScaffoldValue.Hidden, actual = state.currentValue)
        assertEquals(expected = state.currentValue, actual = state.targetValue)
        assertFalse(actual = state.isAnimating)
        state.snapTo(targetValue = NavigationSuiteScaffoldValue.Visible)
        assertEquals(expected = 1f, actual = state.visibilityProgress)
        assertEquals(expected = NavigationSuiteScaffoldValue.Visible, actual = state.currentValue)
        assertFalse(actual = state.isAnimating)
    }

    /** 用真实 WindowSizeClass 下界构造自适应输入，不将原始像素误当 dp */
    private fun layoutType(
        width: Int,
        height: Int,
        isTabletop: Boolean = false
    ): NavigationSuiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(
        adaptiveInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(minWidthDp = width, minHeightDp = height),
            windowPosture = Posture(isTabletop = isTabletop)
        )
    )
}
