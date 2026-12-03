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
import androidx.compose.runtime.remember
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

/**
 * 稳定创建并同时持有一份采样上下文 ([HazeState] + [LayerBackdrop])
 * 重组时复用同一份采样对象, 不重复创建采样源
 * 注意: 本函数只负责「创建并持有」采样源, 不会开始采样
 * 需要采样时，布局应在背景内容上绑定 source
 * 消费侧再把同一个 context 实例传给 style
 * 这是显式使用 Shading Context 的一种方式
 * @param hazeState 散射模糊采样状态, 默认用 [rememberHazeState] 创建
 * @param backdrop 液态玻璃采样源, 默认用 [rememberLayerBackdrop] 创建
 * @return 持有采样源的 [ShadingContext], 重组时复用同一实例
 */
@Composable
fun rememberShadingContext(
    hazeState: HazeState = rememberHazeState(),
    backdrop: LayerBackdrop? = null,
): ShadingContext {
    val color = uotanColors.background
    val finalBackdrop = backdrop
        ?: rememberLayerBackdrop {
            drawRect(color)
            drawContent()
        }
    return remember(
        key1 = hazeState,
        key2 = backdrop
    ) {
        ShadingContext(
            hazeState = hazeState,
            backdrop = finalBackdrop
        )
    }
}

/**
 * 采样上下文数据类
 * @property hazeState Haze 模糊的背景采样
 * @property backdrop Liquid Glass 的背景采样
 */
data class ShadingContext(
    val hazeState: HazeState,
    val backdrop: LayerBackdrop
)
