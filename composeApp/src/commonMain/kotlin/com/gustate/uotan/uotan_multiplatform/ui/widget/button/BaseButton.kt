package com.gustate.uotan.uotan_multiplatform.ui.widget.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.lerp
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.glass.InteractiveHighlight
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

/**
 * 基础按钮样式
 * UOTAN (Gurtal) 中基础按钮容器仅为模糊材料与容器的提供者
 * 他自身内部没有提供任何标准化的 UI 限制
 * 注意: UOTAN (Gurtal) 的按钮颜色系统高度依赖 hazeBlur
 * 此处我们不适用 Material Design 3 的 ButtonColors
 * 采用自行实现的主题模糊效果, 按压时为水波纹, 禁用会修改透明度
 * @param modifier [Modifier] 样式
 * @param themeType 主题类型 默认为 null 即跟随全局
 * @param backdrop 用于 AndroidLiquidGlass(Backdrop) 的背景纹理采样与状态
 *                 适用于 iOS 主题液态玻璃效果的实现
 * @param hazeState 用于 hazeBlur 的背景纹理采样与状态
 *                  适用模糊效果的实现
 * @param onClick 按钮点击时的回调函数
 * @param content 内部内容的 Composable 回调
 */
@Composable
fun BaseButton(
    modifier: Modifier = Modifier,
    themeType: ThemeType? = null,
    backdrop: Backdrop? = null,
    hazeState: HazeState? = null,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val theme = themeType ?: uotanThemes.themeType
    when (theme) {
        ThemeType.Uotan -> UotanBaseButton(
            modifier = modifier,
            onClick = onClick,
            content = content
        )
        ThemeType.Ios -> IosBaseButton(
            modifier = modifier,
            backdrop = backdrop,
            onClick = onClick,
            content = content
        )
        ThemeType.Material -> MaterialBaseButton(
            modifier = modifier,
            onClick = onClick,
            content = content
        )
    }
}

@Composable
private fun UotanBaseButton(
    modifier: Modifier,
    backdrop: Backdrop? = null,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clickable(
                enabled = true,
                onClick = onClick
            ),
        content = content
    )
}

@Preview
@Composable
private fun IosBaseButtonPreview() {
    IosBaseButton(
        modifier = Modifier,
        backdrop = rememberLayerBackdrop(),
        enabled = true,
        onClick = {

        }
    ) {
        Spacer(
            modifier = Modifier
                .height(height = 32.dp)
                .width(width = 99.dp)
        )
    }
}

@Composable
private fun IosBaseButton(
    modifier: Modifier,
    backdrop: Backdrop?,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(key1 = animationScope) {
        InteractiveHighlight(
            animationScope = animationScope
        )
    }
    if (backdrop != null) {
        Box(
            modifier = modifier
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { ContinuousRoundedRectangle(size = 99.dp) },
                    effects = {
                        vibrancy()
                        blur(radius = 2f.dp.toPx())
                        lens(
                            refractionHeight = 12f.dp.toPx(),
                            refractionAmount = 24f.dp.toPx()
                        )
                    },
                    layerBlock = if (enabled) {
                        {
                            val width = size.width
                            val height = size.height

                            val progress = interactiveHighlight.pressProgress
                            val scale = lerp(
                                start = 1f,
                                stop = 1f + 4f.dp.toPx() / size.height,
                                fraction = progress
                            )

                            val maxOffset = size.minDimension
                            val initialDerivative = 0.05f
                            val offset = interactiveHighlight.offset
                            translationX = maxOffset * tanh(x = initialDerivative * offset.x / maxOffset)
                            translationY = maxOffset * tanh(x = initialDerivative * offset.y / maxOffset)

                            val maxDragScale = 4f.dp.toPx() / size.height
                            val offsetAngle = atan2(offset.y, offset.x)
                            scaleX =
                                scale +
                                        maxDragScale * abs(x = cos(x = offsetAngle) * offset.x / size.maxDimension) *
                                        (width / height).fastCoerceAtMost(maximumValue = 1f)
                            scaleY =
                                scale +
                                        maxDragScale * abs(x = sin(x = offsetAngle) * offset.y / size.maxDimension) *
                                        (height / width).fastCoerceAtMost(maximumValue = 1f)
                        }
                    } else {
                        null
                    }
                )
                .clickable(
                    enabled = true,
                    onClick = onClick
                ),
            content = content
        )
    }
}

@Composable
private fun MaterialBaseButton(
    modifier: Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clickable(
                enabled = true,
                onClick = onClick
            ),
        content = content
    )
}