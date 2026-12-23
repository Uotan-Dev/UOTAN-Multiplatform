package com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 沉浸式阅读滚动状态机, 统一驱动顶栏主体收起、手机底栏隐藏与悬浮玻璃合并
 *
 * 触发判定遵循三条原则:
 * - 仅旁路观测底层列表真实消费的滚动量 (`onPostScroll` 的 `consumed.y`), 不抢占列表滑动手势
 * - 向下滚距累计达到一个视口高度 ([collapseThresholdPx]) 后切换至沉浸态 (`isImmersed = true`)
 * - 向上滚动且来源为手指主动拖动 (`NestedScrollSource.UserInput`) 超过极小防抖阈值 ([expandThresholdPx]) 时
 *     立即恢复展开, 过滤惯性尾帧与越界回弹 (`NestedScrollSource.SideEffect`) 造成的闪现误触
 *
 * @param initialCollapseThresholdPx 尚未完成首帧测量前的默认下滑触发阈值 (像素)
 * @param expandThresholdPx 向上轻划即触发恢复展开的防抖死区 (像素)
 */
@Stable
class ImmersiveScrollState(
    initialCollapseThresholdPx: Float,
    private val expandThresholdPx: Float
) {
    /** 当前是否处于沉浸态 (true 表示收起顶栏主体、隐藏手机端底栏并将双玻璃合并为紧凑图标胶囊) */
    var isImmersed by mutableStateOf(value = false)
        private set

    private var collapseThresholdPx: Float = initialCollapseThresholdPx
        .coerceAtLeast(minimumValue = 1f)
    private var downwardAccumulatedPx: Float = 0f
    private var upwardAccumulatedPx: Float = 0f

    /**
     * 同步滚动容器的实时视口高度, 使向下进入沉浸态的触发距离精准等于一屏高
     * @param heightPx 滚动视口当前高度 (像素)
     */
    fun updateViewportHeight(heightPx: Int) {
        if (heightPx > 0) {
            collapseThresholdPx = heightPx.toFloat()
        }
    }

    /** 主动恢复展开态并清零双向累计滚距 (切 Tab、切页或滚回列表顶部时调用) */
    fun expand() {
        isImmersed = false
        downwardAccumulatedPx = 0f
        upwardAccumulatedPx = 0f
    }

    /**
     * 供外层脚手架或列表挂载的嵌套滚动观测器
     * 始终返回 [Offset.Zero], 仅记录列表真实消费位移而不干扰原有滚动与越界回弹手感
     */
    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            val dy = consumed.y
            // 纯横向翻页或静止帧直接跳过
            if (dy == 0f) return Offset.Zero

            if (dy < 0f) {
                // 向下浏览更多内容 (手指上推, 列表内容上移 -> consumed.y < 0)
                upwardAccumulatedPx = 0f
                if (!isImmersed) {
                    downwardAccumulatedPx += -dy
                    if (downwardAccumulatedPx >= collapseThresholdPx) {
                        isImmersed = true
                        downwardAccumulatedPx = 0f
                    }
                }
            } else {
                // 向上回翻 (手指下拉, 列表内容下移 -> consumed.y > 0)
                // 仅认手指主动操作, 自动过滤 Fling 惯性尾帧与底部 Overscroll 回弹
                downwardAccumulatedPx = 0f
                if (isImmersed && source == NestedScrollSource.UserInput) {
                    upwardAccumulatedPx += dy
                    if (upwardAccumulatedPx >= expandThresholdPx) {
                        isImmersed = false
                        upwardAccumulatedPx = 0f
                    }
                }
            }
            return Offset.Zero
        }
    }
}

/**
 * 创建并记住可跨组件联动的 [ImmersiveScrollState]
 * @param defaultCollapseThreshold 视口尚未测量完成前的兜底下滑阈值, 测量后由 updateViewportHeight 覆盖为一屏高
 * @param expandThreshold 向上拖动触发恢复展开的防抖死区, 默认 4.dp 做到轻拨即开且防手抖误触
 * @return 可透传给全局导航与页面脚手架的 [ImmersiveScrollState]
 */
@Composable
fun rememberImmersiveScrollState(
    defaultCollapseThreshold: Dp = 82.dp,
    expandThreshold: Dp = 4.dp
): ImmersiveScrollState {
    val density = LocalDensity.current
    val defaultCollapsePx = with(receiver = density) { defaultCollapseThreshold.toPx() }
    val expandPx = with(receiver = density) { expandThreshold.toPx() }
    return remember(key1 = defaultCollapsePx, key2 = expandPx) {
        ImmersiveScrollState(
            initialCollapseThresholdPx = defaultCollapsePx,
            expandThresholdPx = expandPx
        )
    }
}

/** 全局沉浸滚动状态透传口, 方便页面内脚手架直接联动外层全局 `NavigationBar` */
val LocalImmersiveScrollState = compositionLocalOf<ImmersiveScrollState?> { null }
