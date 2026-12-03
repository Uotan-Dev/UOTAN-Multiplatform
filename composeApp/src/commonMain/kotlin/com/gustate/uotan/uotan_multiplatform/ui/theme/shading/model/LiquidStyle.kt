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

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight

/**
 * 液态玻璃的样式数据描述
 * @property effects 在采样到的背景上施加折射/振感/模糊, 是「玻璃本体」的视觉
 *                   属于 [BackdropEffectScope] 只允许叠加库提供的 effect
 * @property onDrawSurface 玻璃本体渲染完之后，在最上层补画「表面着色」
 *                         属于普通 [DrawScope], 可以 drawRect / 上 tint
 *                         是「玻璃上那层颜色」.
 */
data class LiquidStyle(
    val effects: BackdropEffectScope.() -> Unit,
    val highlight: (() -> Highlight?)? = { Highlight.Default },
    val onDrawSurface: DrawScope.() -> Unit
) {

    companion object {
        /**
         * 内置基准玻璃效果
         * 模糊半径为 8dp
         * 折射高度为 24dp
         * 折射量为 24dp
         * @return [LiquidStyle] 实例
         */
        @Composable
        fun classic(): LiquidStyle {
            val color = uotanColors.card.copy(alpha = 0.5f)
            return LiquidStyle(
                effects = {
                    vibrancy()
                    blur(radius = 8f.dp.toPx())
                    lens(
                        refractionHeight = 24f.dp.toPx(),
                        refractionAmount = 24f.dp.toPx()
                    )
                },
                onDrawSurface = {
                    drawRect(color = color)
                }
            )
        }

        /**
         * 控制中心风格的默认玻璃效果
         * 由官方 ControlCenter 示例的 effects 与 onDrawSurface 提取而来
         * effects 仅含 vibrancy + 带深度感知的 lens 折射, 不叠加模糊
         * onDrawSurface 盖一层指定容器色
         * @param containerColor 表面着色色值, 默认半透明黑 (0x05000000)
         * @return [LiquidStyle] 实例
         */
        @Composable
        fun glass(
            containerColor: Color = Color.Black.copy(alpha = 0.05f)
        ): LiquidStyle = LiquidStyle(
            effects = {
                vibrancy()
                lens(
                    refractionHeight = 24f.dp.toPx(),
                    refractionAmount = 48f.dp.toPx(),
                    depthEffect = true
                )
            },
            onDrawSurface = {
                drawRect(color = containerColor)
            }
        )
    }

}