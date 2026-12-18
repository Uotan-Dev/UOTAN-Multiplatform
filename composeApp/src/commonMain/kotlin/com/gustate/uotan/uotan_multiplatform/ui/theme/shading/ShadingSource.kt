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

import androidx.compose.ui.Modifier
import com.kyant.backdrop.backdrops.layerBackdrop
import dev.chrisbanes.haze.hazeSource

/**
 * 把 context 的采样源绑定到「背景内容」上, 声明「这块内容可被采样」
 * 同一 context 必须同时用于此 source 与消费侧的 style, 才能采同一片背景
 * 注意：Haze 与 Backdrop 的 source API 不同, 这里同时挂两个 source
 * 若只存在一种消费侧，可按需只挂一个以避免重复采样
 * @param context 采样上下文
 * @param zIndex 采样层级
 * @return [Modifier] 修饰符
 */
fun Modifier.shadingSource(
    context: ShadingContext,
    zIndex: Float = 0f
): Modifier = this
    .hazeSource(state = context.hazeState, zIndex = zIndex)
    .layerBackdrop(backdrop = context.backdrop)