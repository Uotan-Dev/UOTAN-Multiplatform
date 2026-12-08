package com.gustate.uotan.uotan_multiplatform.ui.widget.tabrow

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType.Ios
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType.Material
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType.Uotan
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.kyant.capsule.ContinuousRoundedRectangle

/**
 * [UotanTabRow] 常量对象
 * 定义了 [UotanTabRow] 的部分默认实现和值 便于在代码中统一使用和维护
 */
object UotanTabRowDefaults {

    /** [UotanTabRow] 的内容区域左右各预留的水平内边距 */
    val HorizontalTextPadding = 16.dp

    /** [UotanTabRow] 选项卡的默认间距 */
    val HorizontalTabSpacing = 6.dp

    /** [UotanTabRow] 选项卡的默认最小宽度 */
    val MinTabWidth = 24.dp

    /** [UotanTabRow] 距边缘的默认内边距 */
    val EdgePadding = 52.dp

    /** [UotanTabRow] 右侧操作按钮的直径 */
    val ActionButtonSize = 40.dp

    /** [UotanTabRow] 右侧操作按钮内部图标的默认尺寸 */
    val ActionIconSize = 20.dp

    /** [UotanTabRow] 默认容器背景颜色 */
    val primaryContainerColor: Color
        @Composable get() = uotanColors.background

    /** [UotanTabRow] 默认内容颜色 */
    val primaryContentColor: Color
        @Composable get() = uotanColors.onBackgroundPrimary

    /** [UotanTabRow] 默认容器选中颜色 */
    val selectedContainerColor: Color = Color.Transparent

    /** [UotanTabRow] 默认容器非选中颜色 */
    val unselectedContainerColor: Color
        @Composable get() = uotanColors.elevatedButton

    /** [UotanTabRow] 默认指示器选中颜色 */
    val selectedIndicatorColor: Color
        @Composable get() = uotanColors.filledButton

    /** [UotanTabRow] 默认指示器选中形状 */
    val selectedIndicatorShape =
        ContinuousRoundedRectangle(size = 99.dp)

    /** [UotanTabRow] 默认内容选中颜色 */
    val selectedContentColor: Color
        @Composable get() = uotanColors.onFilledButton

    /** [UotanTabRow] 默认内容非选中颜色 */
    val unselectedContentColor: Color
        @Composable get() = uotanColors.onFilledTonalButton

    /**
     * [UotanTabRow] 的指示器
     * 在 [Uotan] 时默认隐藏
     * 在 [Ios] 时作为胶囊完整填充于 [UotanTabRow] 选项卡之下
     * 在 [Material] 时定位于 [UotanTabRow] 底部分隔线之上
     * @param modifier 指示器的修饰符
     * @param width 指示器的宽度
     * @param height 指示器的高度
     * @param color 指示器的颜色
     * @param shape 指示器的形状
     */
    @Composable
    fun UotanIndicator(
        modifier: Modifier = Modifier,
        width: Dp = 24.dp,
        height: Dp = 60.dp,
        color: Color = selectedIndicatorColor,
        shape: Shape = selectedIndicatorShape,
        shadingContext: ShadingContext
    ) {
        Spacer(
            modifier = modifier
                .fillMaxSize()
                //.requiredHeight(height = height)
                //.requiredWidth(width = width)
                .shading(
                    style = uotanShadingStyles
                        .tabIndicatorShadingSelected(
                            context = shadingContext
                        )
                )
        )
    }
}