package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

@Stable
class TopBarState(
    density: Density,
    private val maxScrollableHeightDp: Dp,
    private val toolbarHeightDp: Dp,
    val toolbarOffsetPx: MutableFloatState
) {

    private var maxOffsetPx: Float by mutableStateOf(0f)
    var appBarHeight by mutableStateOf(116.dp)
        internal set

    init {
        // 初始化最大偏移量
        maxOffsetPx = with(receiver = density) {
            maxScrollableHeightDp.roundToPx().toFloat() - toolbarHeightDp.roundToPx().toFloat()
        }
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val delta = available.y
            val oldOffset = toolbarOffsetPx.floatValue
            val newOffset = (oldOffset + delta).coerceIn(-maxOffsetPx, 0f)
            toolbarOffsetPx.floatValue = newOffset
            // 返回实际消费量
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            // 吸附到最近的状态
            val target = if (-toolbarOffsetPx.floatValue > maxOffsetPx / 2) -maxOffsetPx else 0f
            Animatable(toolbarOffsetPx.floatValue).animateTo(
                target,
                spring(dampingRatio = 0.8f, stiffness = 300f)
            ) {
                toolbarOffsetPx.floatValue = value
            }
            return Velocity.Zero
        }
    }
}

@Composable
fun rememberTopBarState(
    maxScrollableHeightDp: Dp = scrollableHeight,
    toolbarHeightDp: Dp = 56.dp
): TopBarState {
    val density = LocalDensity.current
    val to = rememberSaveable { mutableFloatStateOf(value = 0f) }
    return remember {
        TopBarState(
            density = density,
            maxScrollableHeightDp = maxScrollableHeightDp,
            toolbarHeightDp = toolbarHeightDp,
            toolbarOffsetPx = to
        )
    }
}

val scrollableHeight = 116.dp