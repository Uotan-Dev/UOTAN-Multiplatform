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
package com.gustate.uotan.uotan_multiplatform.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.BaseShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.ShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.IosShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.MaterialShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.UotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.ColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.rememberAnimatedColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanLightColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext

// 创建 CompositionLocal 用于提供自定义 ColorScheme
private val LocalUotanColors = staticCompositionLocalOf { uotanLightColorScheme() }
// 创建 CompositionLocal 用于提供主题配置
private val LocalUotanThemes = staticCompositionLocalOf { UotanThemeConfig() }
// 创建 CompositionLocal 用于提供自定义 BlurStyle
private val LocalUotanShadingStyles = staticCompositionLocalOf<BaseShadingStyles> { UotanShadingStyles() }
// 创建 CompositionLocal 用于提供应用程序界面的 ShadingContext
private val LocalRootShadingContext = staticCompositionLocalOf<ShadingContext?> { null }

/**
 * UOTAN Theme
 * @param themeType 强制设置主体类型
 * @param dynamicColorForce 强制设置莫奈取色
 * @param darkTheme 强制设置为深色模式
 * @param content Composable
 */
@Composable
fun UotanTheme(
    themeType: ThemeType = ThemeType.Uotan,
    dynamicColorForce: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colorScheme = rememberColorScheme(
        darkTheme = darkTheme,
        dynamicColorForce = dynamicColorForce
    )
    // 主题颜色应用动画
    val animatedColorScheme =
        rememberAnimatedColorScheme(target = colorScheme)
    val themeConfig = UotanThemeConfig(
        isDark = darkTheme,
        isDynamicColor = dynamicColorForce,
        themeType = themeType
    )
    val shadingStyles = when (themeType) {
        ThemeType.Uotan -> UotanShadingStyles()
        ThemeType.Material -> MaterialShadingStyles()
        ThemeType.Ios -> IosShadingStyles()
    }
    val shadingContext = rememberShadingContext()

    CompositionLocalProvider(
        LocalUotanColors provides animatedColorScheme,
        LocalUotanThemes provides themeConfig,
        LocalUotanShadingStyles provides shadingStyles,
        LocalRootShadingContext provides shadingContext
    ) {
        MaterialTheme(
            content = content
        )
    }
}

/**
 * 跨平台选择主题颜色
 * @param darkTheme 是否开启深色模式
 * @param dynamicColorForce 是否开启动态去色 (仅安卓)
 */
@Composable
expect fun rememberColorScheme(
    darkTheme: Boolean,
    dynamicColorForce: Boolean?
): ColorScheme

/**
 * 基础主题配置
 * @param isDark 是否启用深色模式
 * @param themeType 主体类型
 */
data class UotanThemeConfig(
    val isDark: Boolean = false,
    val isDynamicColor: Boolean = false,
    val themeType: ThemeType = ThemeType.Uotan
)

/**
 * 主题接口
 */
sealed interface ThemeType {

    // 主体代码
    val themeCode: Int
    val themeName: String

    // 主题实现
    object Uotan : ThemeType {
        override val themeCode = 0
        override val themeName = "Uotan"
    }
    object Material : ThemeType {
        override val themeCode = 1
        override val themeName = "Material"
    }
    object Ios : ThemeType {
        override val themeCode = 2
        override val themeName = "iOS"
    }

    /**
     * 从主题代码反序列化到主题
     */
    companion object {
        val entries = listOf(Uotan, Material, Ios)
        fun fromThemeCode(code: Int): ThemeType =
            when (code) {
                0 -> Uotan
                1 -> Material
                2 -> Ios
                else -> Uotan
            }
    }

}

// 供外部读取颜色值
val uotanColors: ColorScheme
    @Composable
    @ReadOnlyComposable
    get() = LocalUotanColors.current

// 供外部读取主题状态
val uotanThemes: UotanThemeConfig
    @Composable
    @ReadOnlyComposable
    get() = LocalUotanThemes.current

// 供外部读取模糊样式
val uotanShadingStyles: ShadingStyles
    @Composable
    @ReadOnlyComposable
    get() = LocalUotanShadingStyles.current

// 供外部读取的根采样上下文
val rootShadingContext: ShadingContext
    @Composable
    @ReadOnlyComposable
    get() = LocalRootShadingContext.current!!

// 供外部读取是否使用 Uotan 主题
val isUotanTheme: Boolean
    @Composable
    @ReadOnlyComposable
    get() = uotanThemes.themeType == ThemeType.Uotan

// 供外部读取是否使用 MD3E 主题
val isMaterialTheme: Boolean
    @Composable
    @ReadOnlyComposable
    get() = uotanThemes.themeType == ThemeType.Material

// 供外部读取是否使用 iOS 主题
val isIosTheme: Boolean
    @Composable
    @ReadOnlyComposable
    get() = uotanThemes.themeType == ThemeType.Ios