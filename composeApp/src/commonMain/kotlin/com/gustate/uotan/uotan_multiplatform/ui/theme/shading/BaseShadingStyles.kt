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
package com.gustate.uotan.uotan_multiplatform.ui.theme.shading

import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.Shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.ShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect

/**
 * Blur 样式基类
 * 继承自 [ShadingStyles]
 * @see ShadingStyles
 * @see Shading
 */
abstract class BaseShadingStyles : ShadingStyles {

    /**
     * 生成 [HazeBlurStyle] 的方法
     * 提供默认参数, 方便各个组件调用
     * @param blurRadius 模糊半径
     * @param containerColor 模糊内容色
     * @param lightAlpha 浅色模式透明度
     * @param darkAlpha 深色模式透明度
     * @param progressive 渐进模糊实例
     * @return [HazeBlurStyle] 实例
     * @see Shading
     * @see HazeBlurStyle
     */
    @Composable
    @ReadOnlyComposable
    protected fun hazeStyle(
        blurRadius: Dp = 24.dp,
        containerColor: Color =
            uotanColors.background,
        lightAlpha: Float= 0.36f,
        darkAlpha: Float = 0.48f,
        forceDarkMode: Boolean = false,
        progressive: HazeProgressive.LinearGradient? = null
    ): HazeBlurStyle {
        val dark = forceDarkMode || isSystemInDarkTheme()
        val colorEffects = if (containerColor.alpha > 0) {
            listOf(
                HazeColorEffect.tint(
                    color = containerColor.copy(
                        alpha = if (dark) darkAlpha else lightAlpha
                    )
                )
            )
        } else emptyList()
        return HazeBlurStyle(
            block = {
                blurRadius(radius = blurRadius)
                backgroundColor(color = containerColor)
                colorEffects(effects = colorEffects)
                progressive?.let { progressive(it) }
            }
        )
    }

    /**
     * 生成 [HazeProgressive.LinearGradient] 的基础方法
     * 提供默认参数, 方便各个组件调用
     * @param isVertical 是否垂直渐变
     * @param easing 渐变缓动函数
     * @param startPosition 渐变起始位置
     * @param startIntensity 渐变起始强度
     * @param endX 渐变结束位置
     * @param endIntensity 渐变结束强度
     * @return [HazeProgressive.LinearGradient] 实例
     * @see HazeProgressive.LinearGradient
     * @see ShadingStyles
     */
    @Composable
    @ReadOnlyComposable
    protected fun hazeProgressive(
        isVertical: Boolean,
        easing: Easing = EaseIn,
        startPosition: Float = 0f,
        startIntensity: Float = 1f,
        endX: Float = Float.POSITIVE_INFINITY,
        endIntensity: Float = 0f
    ): HazeProgressive.LinearGradient {
        return if (isVertical) {
            HazeProgressive.verticalGradient(
                easing = easing,
                startY = startPosition,
                startIntensity = startIntensity,
                endY = endX,
                endIntensity = endIntensity
            )
        } else {
            HazeProgressive.horizontalGradient(
                easing = easing,
                startX = startPosition,
                startIntensity = startIntensity,
                endX = endX,
                endIntensity = endIntensity
            )
        }
    }
}
