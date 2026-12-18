package com.gustate.uotan.uotan_multiplatform.ui.theme.shading

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.rootShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.LiquidStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.Shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.capsule.ContinuousRoundedRectangle

/**
 * iOS 主题 BlurStyle
 * 继承自 [BaseShadingStyles]
 * @see BaseShadingStyles
 * @see com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.ShadingStyles
 * @see dev.chrisbanes.haze.blur.HazeBlurStyle
 * @see com.gustate.uotan.uotan_multiplatform.ui.theme.UotanTheme
 */
class IosShadingStyles : BaseShadingStyles() {

    /**
     * 顶栏光影样式的 iOS 主题实现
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
            darkAlpha = 0.62f,
            progressive = hazeProgressive(
                isVertical = true,
                startIntensity = 1f,
                endIntensity = 0f
            )
        )
    )

    /**
     * 底栏光影样式的 iOS 主题实现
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
            darkAlpha = 0.62f,
            progressive = hazeProgressive(
                isVertical = true,
                startIntensity = 0f,
                endIntensity = 1f
            )
        )
    )

    /**
     * 填充按钮光影样式的 iOS 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun filledButtonShading(
        context: ShadingContext
    ): Shading {
        val tint = uotanColors.filledButton
        return Shading.Liquid(
            context = context,
            style = LiquidStyle(
                effects = {
                    vibrancy()
                    blur(radius = 2.dp.toPx())
                    lens(
                        refractionHeight = 12.dp.toPx(),
                        refractionAmount = 24.dp.toPx()
                    )
                },
                onDrawSurface = {
                    drawRect(
                        color = tint,
                        blendMode = BlendMode.Hue
                    )
                    drawRect(
                        color = tint.copy(
                            alpha = 0.75f
                        )
                    )
                }
            )
        )
    }

    /**
     * 卡片光影样式的 iOS 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun cardShading(
        context: ShadingContext
    ): Shading {
        val tint = uotanColors.card
        return Shading.Liquid(
            context = context,
            style = LiquidStyle(
                effects = {
                    vibrancy()
                    blur(radius = 2.dp.toPx())
                    lens(
                        refractionHeight = 12.dp.toPx(),
                        refractionAmount = 24.dp.toPx(),
                        depthEffect = true
                    )
                },
                onDrawSurface = {
                    drawRect(
                        color = tint.copy(
                            alpha = 0.15f
                        )
                    )
                }
            )
        )
    }

    /**
     * 对话框光影样式的 iOS 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun dialogShading(
        context: ShadingContext
    ): Shading {
        val isLightTheme = !isSystemInDarkTheme()
        val containerColor =
            if (isLightTheme) uotanColors.dialog.copy(alpha = 0.36f)
            else uotanColors.dialog.copy(alpha = 0.28f)
        return Shading.Liquid(
            context = context,
            style = LiquidStyle(
                effects = {
                    colorControls(
                        brightness = if (isLightTheme) 0.2f else 0f,
                        saturation = 1.5f
                    )
                    blur(
                        radius =
                            if (isLightTheme) 16f.dp.toPx()
                            else 8f.dp.toPx()
                    )
                    lens(
                        refractionHeight = 24f.dp.toPx(),
                        refractionAmount = 48f.dp.toPx(),
                        depthEffect = true
                    )
                },
                highlight = {
                    Highlight.Plain
                },
                onDrawSurface = {
                    drawRect(
                        color = Color(0XFFBFBFBF)
                            .copy(alpha = 0.1f)
                    )
                    drawRect(
                        color = containerColor
                    )
                }
            )
        )
    }

    /**
     * Toast 光影样式的 iOS 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun toastShading(
        context: ShadingContext
    ): Shading {
        val isLightTheme = !isSystemInDarkTheme()
        val containerColor =
            if (isLightTheme) uotanColors.dialog.copy(alpha = 0.6f)
            else uotanColors.dialog.copy(alpha = 0.4f)
        return Shading.Liquid(
            context = context,
            style = LiquidStyle(
                effects = {
                    colorControls(
                        brightness = if (isLightTheme) 0.2f else 0f,
                        saturation = 1.5f
                    )
                    blur(
                        radius =
                            if (isLightTheme) 16f.dp.toPx()
                            else 8f.dp.toPx()
                    )
                    lens(
                        refractionHeight = 24f.dp.toPx(),
                        refractionAmount = 48f.dp.toPx(),
                        depthEffect = true
                    )
                },
                highlight = {
                    Highlight.Plain
                },
                onDrawSurface = {
                    drawRect(
                        color = containerColor
                    )
                }
            )
        )
    }

    /**
     * 表单光影样式的 iOS 主题实现
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading 类
     */
    @Composable
    @ReadOnlyComposable
    override fun sheetShading(
        context: ShadingContext
    ): Shading {
        val isLightTheme = !isSystemInDarkTheme()
        val containerColor =
            if (isLightTheme) uotanColors.dialog.copy(alpha = 0.6f)
            else uotanColors.dialog.copy(alpha = 0.4f)
        return Shading.Liquid(
            context = context,
            style = LiquidStyle(
                effects = {
                    colorControls(
                        brightness = if (isLightTheme) 0.2f else 0f,
                        saturation = 1.5f
                    )
                    blur(
                        radius =
                            if (isLightTheme) 16f.dp.toPx()
                            else 8f.dp.toPx()
                    )
                    lens(
                        refractionHeight = 24f.dp.toPx(),
                        refractionAmount = 48f.dp.toPx(),
                        depthEffect = true
                    )
                },
                highlight = {
                    Highlight.Plain
                },
                onDrawSurface = {
                    drawRect(
                        color = containerColor
                    )
                }
            )
        )
    }

    /**
     * Tab 按钮光影样式的 iOS 主题实现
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
        val tint = tint ?: uotanColors.filledButton
        return Shading.Liquid(
            context = context,
            shape = ContinuousRoundedRectangle(size = 99.dp),
            style = LiquidStyle(
                effects = {
                    vibrancy()
                    blur(radius = 12.dp.toPx())
                    lens(
                        refractionHeight = 18.dp.toPx(),
                        refractionAmount = 36.dp.toPx()
                    )
                },
                highlight = {
                    Highlight.Plain
                },
                onDrawSurface = {
                    drawRect(
                        color = tint.copy(
                            alpha = 0.24f
                        ),
                        blendMode = BlendMode.Hue
                    )
                    drawRect(
                        color = tint.copy(
                            alpha = 0.36f
                        )
                    )
                }
            )
        )
    }

    /**
     * Tab 指示器选中光影样式的 iOS 主题实现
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
        return Shading.Liquid(
            context = context,
            shape = ContinuousRoundedRectangle(size = 99.dp),
            style = LiquidStyle(
                effects = {
                    vibrancy()
                    blur(radius = 12.dp.toPx())
                    lens(
                        refractionHeight = 18.dp.toPx(),
                        refractionAmount = 36.dp.toPx()
                    )
                },
                highlight = {
                    Highlight.Plain
                },
                onDrawSurface = {
                    drawRect(
                        color = tint.copy(
                            alpha = 0.24f
                        ),
                        blendMode = BlendMode.Hue
                    )
                    drawRect(
                        color = tint.copy(
                            alpha = 0.36f
                        )
                    )
                }
            )
        )
    }

    /**
     * Tab 指示器非选中光影样式的 iOS 主题实现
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
        val tint = tint ?: uotanColors.elevatedButton
        return Shading.Liquid(
            context = context,
            shape = ContinuousRoundedRectangle(size = 99.dp),
            style = LiquidStyle(
                effects = {
                    vibrancy()
                    blur(radius = 12.dp.toPx())
                    lens(
                        refractionHeight = 18.dp.toPx(),
                        refractionAmount = 36.dp.toPx()
                    )
                },
                highlight = {
                    Highlight.Plain
                },
                onDrawSurface = {
                    drawRect(
                        color = tint.copy(
                            alpha = 0.24f
                        ),
                        blendMode = BlendMode.Hue
                    )
                    drawRect(
                        color = tint.copy(
                            alpha = 0.36f
                        )
                    )
                }
            )
        )
    }

}
