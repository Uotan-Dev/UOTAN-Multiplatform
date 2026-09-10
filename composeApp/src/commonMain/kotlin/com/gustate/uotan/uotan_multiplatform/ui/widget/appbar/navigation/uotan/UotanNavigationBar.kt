package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.uotan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanBlurStyles
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur

@Composable
fun UotanNavigationBar(
    modifier: Modifier = Modifier,
    hazeState: HazeState,
    paddingValues: PaddingValues,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .hazeBlur(
                input = HazeInput.Sources(state = hazeState),
                style = uotanBlurStyles.bottomBarBlurStyle()
            )
    ) {
        Layout(
            modifier = Modifier
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    bottom = paddingValues.calculateBottomPadding()
                )
                .fillMaxWidth()
                .height(height = 65.dp),
            content = content
        ) { measurables, constraints ->
            // 取屏幕宽高
            val layoutWidth = constraints.maxWidth
            val layoutHeight = constraints.maxHeight
            // 自由约束
            val count = measurables.size
            if (count == 0) {
                // 原实现先调用 layout 再无值返回，Kotlin 会将该分支推断为 Unit；直接返回 MeasureResult。
                return@Layout layout(width = layoutWidth, height = layoutHeight) {}
            }
            val itemWidth = layoutWidth / count
            val itemsPlaceable = measurables.map {
                it.measure(
                    Constraints.fixed(
                        width = itemWidth,
                        height = layoutHeight
                    )
                )
            }
            layout(width = layoutWidth, height = layoutHeight) {
                itemsPlaceable.forEachIndexed { index, placeable ->
                    placeable.place(
                        x = index * itemWidth,
                        y = 0
                    )
                }
            }
        }
    }
}