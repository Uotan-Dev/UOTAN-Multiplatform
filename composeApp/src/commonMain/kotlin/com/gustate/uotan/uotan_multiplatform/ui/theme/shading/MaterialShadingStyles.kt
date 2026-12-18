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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.LiquidStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.Shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.capsule.ContinuousRoundedRectangle

/**
 * MD3E 主题 BlurStyle
 * 继承自 [BaseShadingStyles]
 * @see BaseShadingStyles
 * @see com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.ShadingStyles
 * @see dev.chrisbanes.haze.blur.HazeBlurStyle
 * @see com.gustate.uotan.uotan_multiplatform.ui.theme.UotanTheme
 */
class MaterialShadingStyles : BaseShadingStyles() {

    /**
     * 顶栏光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun topBarShading(
        context: ShadingContext,
        containerColor: Color
    ) = Shading.Blur(
        context = context,
        style = hazeStyle(
            blurRadius = 24.dp,
            containerColor = containerColor,
            lightAlpha = 0.84f,
            darkAlpha = 0.62f
        )
    )

    /**
     * 底栏光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun bottomBarShading(
        context: ShadingContext
    ) = Shading.Blur(
        context = context,
        style = hazeStyle(
            blurRadius = 24.dp,
            containerColor = uotanColors.card,
            lightAlpha = 0.84f,
            darkAlpha = 0.62f
        )
    )

    /**
     * 填充按钮光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun filledButtonShading(
        context: ShadingContext
    ) = Shading.Blur(
        context = context,
        style = hazeStyle(
            containerColor = uotanColors.filledButton,
            lightAlpha = 0.52f,
            darkAlpha = 0.48f
        )
    )

    /**
     * 卡片光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun cardShading(
        context: ShadingContext
    ) = Shading.Blur(
        context = context,
        style = hazeStyle(
            blurRadius = 18.dp,
            containerColor = uotanColors.card,
            lightAlpha = 0.92f,
            darkAlpha = 0.86f
        )
    )

    /**
     * 对话框光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun dialogShading(
        context: ShadingContext
    ) = Shading.Blur(
        context = context,
        style = hazeStyle(
            blurRadius = 18.dp,
            containerColor = uotanColors.card,
            lightAlpha = 0.92f,
            darkAlpha = 0.86f
        )
    )

    /**
     * Toast 光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun toastShading(
        context: ShadingContext
    ) = Shading.Blur(
        context = context,
        style = hazeStyle(
            blurRadius = 18.dp,
            containerColor = uotanColors.card,
            lightAlpha = 0.92f,
            darkAlpha = 0.86f
        )
    )

    /**
     * 表单光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun sheetShading(
        context: ShadingContext
    ) = Shading.Blur(
        context = context,
        style = hazeStyle(
            blurRadius = 48.dp,
            containerColor = uotanColors.background,
            lightAlpha = 0.42f,
            darkAlpha = 0.54f
        )
    )

    /**
     * Tab 按钮光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @param tint 着色
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    override fun tabActionShading(
        context: ShadingContext,
        tint: Color?
    ): Shading {
        val tint = tint ?: Color.Transparent
        return Shading.Normal(
            color = tint,
            shape = ContinuousRoundedRectangle(size = 99.dp),
            context = context
        )
    }

    /**
     * Tab 指示器光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    @ReadOnlyComposable
    override fun tabIndicatorShadingSelected(
        context: ShadingContext,
        tint: Color?
    ): Shading {
        val tint = tint ?: uotanColors.filledButton
        return Shading.Normal(
            color = tint,
            shape = ContinuousRoundedRectangle(size = 99.dp),
            context = context
        )
    }

    /**
     * Tab 指示器非选中光影样式的 MD3E 主题实现
     * @param context 采样上下文示例
     * @param tint 着色
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    @ReadOnlyComposable
    override fun tabIndicatorShadingUnselected(
        context: ShadingContext,
        tint: Color?
    ): Shading {
        val tint = tint ?: Color.Transparent
        return Shading.Normal(
            color = tint,
            shape = ContinuousRoundedRectangle(size = 99.dp),
            context = context
        )
    }

}