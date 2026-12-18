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
import com.gustate.uotan.uotan_multiplatform.ui.theme.UotanTheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.rootShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors

/**
 * BlurStyles 接口类
 * 定义了需要具体实现的 [Shading] 函数
 * @see Shading
 * @see UotanTheme
 */
interface ShadingStyles {

    /**
     * 顶栏光影样式空函数
     * @param context 采样上下文示例
     * @return [Shading] 样式实例
     * @see Shading
     */
    @Composable
    fun topBarShading(
        context: ShadingContext =
            rootShadingContext,
        containerColor: Color =
            uotanColors.background
    ): Shading

    /**
     * 底栏光影样式空函数
     * @param context 采样上下文示例
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun bottomBarShading(
        context: ShadingContext =
            rootShadingContext
    ): Shading

    /**
     * 填充按钮光影样式空函数
     * @param context 采样上下文示例
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun filledButtonShading(
        context: ShadingContext =
            rootShadingContext
    ): Shading

    /**
     * 卡片光影样式空函数
     * @param context 采样上下文示例
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun cardShading(
        context: ShadingContext =
            rootShadingContext
    ): Shading

    /**
     * 对话框光影样式空函数
     * @param context 采样上下文示例
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun dialogShading(
        context: ShadingContext =
            rootShadingContext
    ): Shading

    /**
     * Toast 光影样式空函数
     * @param context 采样上下文示例
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun toastShading(
        context: ShadingContext =
            rootShadingContext
    ): Shading

    /**
     * 表单光影样式空函数
     * @param context 采样上下文示例
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun sheetShading(
        context: ShadingContext =
            rootShadingContext
    ): Shading

    /**
     * Tab 按钮光影样式空函数
     * @param context 采样上下文示例
     * @param tint 着色
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun tabActionShading(
        context: ShadingContext =
            rootShadingContext,
        tint: Color? = null
    ): Shading

    /**
     * Tab 指示器选中光影样式空函数
     * @param context 采样上下文示例
     * @param tint 着色
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun tabIndicatorShadingSelected(
        context: ShadingContext =
            rootShadingContext,
        tint: Color? = null
    ): Shading

    /**
     * Tab 指示器非选中光影样式空函数
     * @param context 采样上下文示例
     * @param tint 着色
     * @return [Shading] 实例
     * @see Shading
     */
    @Composable
    fun tabIndicatorShadingUnselected(
        context: ShadingContext =
            rootShadingContext,
        tint: Color? = null
    ): Shading

}