package com.gustate.uotan.uotan_multiplatform.ui.widget.tabrow

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.capsule.ContinuousRoundedRectangle

/**
 * 等宽胶囊标签容器。
 *
 * 空标签时保持为合法的零尺寸布局；非空时先按 intrinsic width 计算所需宽度，再在父约束内
 * 平均分配，避免从外部示例遗留主题或组件依赖。
 */
@Composable
fun CapsuleTabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    indicator: @Composable (tabPositions: List<TabPosition>) -> Unit = { positions ->
        positions.getOrNull(selectedTabIndex)?.let { position ->
            CapsuleTabRowDefaults.Indicator(
                modifier = Modifier.capsuleIndicatorOffset(currentTabPosition = position),
            )
        }
    },
    tabs: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.selectableGroup(),
        shape = ContinuousRoundedRectangle(size = 26.dp),
        color = uotanColors.card.copy(alpha = 0.7f),
    ) {
        SubcomposeLayout { constraints ->
            val tabMeasurables = subcompose(slotId = TabSlot.Tabs, content = tabs)
            if (tabMeasurables.isEmpty()) {
                // 原实现先调用 layout 再返回 Unit，导致 measurePolicy 分支类型不一致；直接返回 MeasureResult。
                return@SubcomposeLayout layout(width = constraints.minWidth, height = constraints.minHeight) {}
            }

            val requestedWidth = tabMeasurables
                .maxOf { measurable -> measurable.minIntrinsicWidth(height = Constraints.Infinity) }
                .toLong() * tabMeasurables.size
            val rowWidth = requestedWidth
                .coerceAtMost(constraints.maxWidth.toLong())
                .coerceAtLeast(constraints.minWidth.toLong())
                .toInt()
            val tabWidth = (rowWidth / tabMeasurables.size).coerceAtLeast(1)
            val rowHeight = tabMeasurables.maxOf { measurable ->
                measurable.maxIntrinsicHeight(width = tabWidth)
            }.coerceIn(constraints.minHeight, constraints.maxHeight)
            val tabPlaceables = tabMeasurables.map { measurable ->
                measurable.measure(
                    constraints = Constraints.fixed(width = tabWidth, height = rowHeight),
                )
            }
            val positions = List(size = tabPlaceables.size) { index ->
                TabPosition(left = tabWidth.toDp() * index, width = tabWidth.toDp())
            }
            val indicatorPlaceables = subcompose(slotId = TabSlot.Indicator) {
                indicator(positions)
            }.map { measurable ->
                measurable.measure(constraints = Constraints.fixed(width = rowWidth, height = rowHeight))
            }

            layout(width = rowWidth, height = rowHeight) {
                indicatorPlaceables.forEach { placeable -> placeable.placeRelative(x = 0, y = 0) }
                tabPlaceables.forEachIndexed { index, placeable ->
                    placeable.placeRelative(x = index * tabWidth, y = 0)
                }
            }
        }
    }
}

@Immutable
data class TabPosition internal constructor(val left: Dp, val width: Dp) {
    val right: Dp get() = left + width
}

object CapsuleTabRowDefaults {
    @Composable
    fun Indicator(
        modifier: Modifier = Modifier,
        color: Color = uotanColors.filledButton,
    ) {
        Box(modifier = modifier.fillMaxSize().background(color = color))
    }
}

@Composable
private fun Modifier.capsuleIndicatorOffset(currentTabPosition: TabPosition): Modifier {
    val width by animateDpAsState(
        targetValue = currentTabPosition.width,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
    )
    val offset by animateDpAsState(
        targetValue = currentTabPosition.left,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
    )
    return offset(x = offset).width(width = width)
}

private enum class TabSlot {
    Tabs,
    Indicator,
}
