/**
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.kyant.backdrop.drawBackdrop
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * 组件背景样式密闭类
 * 当前已经实现雾蒙模糊效果与液态玻璃效果
 * 只负责描述「用哪种视觉 + 采样哪片背景」，不持有 Modifier 扩展
 */
sealed interface Shading {

    /**
     * 雾蒙模糊效果
     * 数据由 [HazeBlurStyle] 提供
     * @property style [HazeBlurStyle] 样式实例
     * @property shape [Shape] 形状
     * @property context [ShadingContext] 上下文实例
     */
    data class Blur(
        val style: HazeBlurStyle,
        val shape: Shape? = null,
        val context: ShadingContext
    ) : Shading

    /**
     * 液态玻璃效果
     * 数据由 [LiquidStyle] 提供
     * @property style [LiquidStyle] 样式实例
     * @property shape [Shape] 形状
     * @property context [ShadingContext] 上下文实例
     */
    data class Liquid(
        val style: LiquidStyle,
        val shape: Shape? = null,
        val context: ShadingContext
    ) : Shading

    /**
     * 纯色填充效果
     * 数据由具体参数提供
     * @property color [Color] 颜色
     * @property shape [Shape] 形状
     * @property context [ShadingContext] 上下文实例
     */
    data class Normal(
        val color: Color,
        val shape: Shape? = null,
        val context: ShadingContext
    ): Shading

}

/**
 * 把 [style] 应用为当前 Modifier 链上的背景光影
 * @param style 由 [ShadingStyles] 提供的样式实例，作为普通参数传入
 * @param shape 形状，仅 [Shading.Liquid] 消费；[Shading.Blur] 沿用调用方的 clip
 * @return [Modifier] 修饰符
 */
@Composable
fun Modifier.shading(
    style: Shading,
    shape: Shape? = null,
    alpha: Float = 1f
): Modifier = when (style) {
    is Shading.Blur -> this
        .clip(
            shape = shape
                ?: style.shape
                ?: RectangleShape
        )
        .hazeBlur(
            input = HazeInput.Sources(
                state = style.context.hazeState
            ),
            style = style
                .style
                .then {
                    alpha(alpha = alpha)
                }
        )

    is Shading.Liquid -> this
        .clip(
            shape = shape
                ?: style.shape
                ?: RectangleShape
        )
        .drawBackdrop(
            backdrop = style.context.backdrop,
            shape = {
                shape
                    ?: style.shape
                    ?: RectangleShape
            },
            effects = style.style.effects,
            highlight = style.style.highlight,
            onDrawSurface = style.style.onDrawSurface
        )
        .alpha(alpha = alpha)

    is Shading.Normal -> this
        .clip(
            shape = shape
                ?: style.shape
                ?: RectangleShape
        )
        .background(color =  style.color)
        .alpha(alpha = alpha)
}