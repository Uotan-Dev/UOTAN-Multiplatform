/*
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

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * UOTAN 自有的 Motion 弹簧常量族
 * 用于替代 Material3 内部 internal 的 MotionSchemeKeyTokens 避免直接依赖
 * androidx.compose.material3.tokens 包下的非公开 API 实现主题动画参数的完全自持
 * 物理参数对标 Material 的 standard motion scheme
 * spatial 位置 尺寸 形状 允许轻微过冲 dampingRatio = 0.9f
 * effects 颜色 透明度 临界阻尼 永不过冲 dampingRatio = 1f
 * @property dampingRatio 阻尼比 1f 为临界阻尼 越小回弹越明显
 * @property stiffness 刚度 N/m 越大收敛越快
 */
object UotanMotion {

    /** 空间类动画 快速档 */
    const val FastSpatialDamping = 0.9f
    const val FastSpatialStiffness = 1400.0f

    /** 空间类动画 默认档 */
    const val DefaultSpatialDamping = 0.9f
    const val DefaultSpatialStiffness = 700.0f

    /** 空间类动画 慢速档 */
    const val SlowSpatialDamping = 0.9f
    const val SlowSpatialStiffness = 300.0f

    /** 效果类动画 快速档 */
    const val FastEffectsDamping = 1.0f
    const val FastEffectsStiffness = 3800.0f

    /** 效果类动画 默认档 */
    const val DefaultEffectsDamping = 1.0f
    const val DefaultEffectsStiffness = 1600.0f

    /** 效果类动画 慢速档 */
    const val SlowEffectsDamping = 1.0f
    const val SlowEffectsStiffness = 800.0f

    /** 空间类 快速弹簧 */
    fun <T> fastSpatial(): SpringSpec<T> =
        spring(dampingRatio = FastSpatialDamping, stiffness = FastSpatialStiffness)

    /** 空间类 默认弹簧 */
    fun <T> defaultSpatial(): SpringSpec<T> =
        spring(dampingRatio = DefaultSpatialDamping, stiffness = DefaultSpatialStiffness)

    /** 空间类 慢速弹簧 */
    fun <T> slowSpatial(): SpringSpec<T> =
        spring(dampingRatio = SlowSpatialDamping, stiffness = SlowSpatialStiffness)

    /** 效果类 快速弹簧 */
    fun <T> fastEffects(): SpringSpec<T> =
        spring(dampingRatio = FastEffectsDamping, stiffness = FastEffectsStiffness)

    /** 效果类 默认弹簧 */
    fun <T> defaultEffects(): SpringSpec<T> =
        spring(dampingRatio = DefaultEffectsDamping, stiffness = DefaultEffectsStiffness)

    /** 效果类 慢速弹簧 */
    fun <T> slowEffects(): SpringSpec<T> =
        spring(dampingRatio = SlowEffectsDamping, stiffness = SlowEffectsStiffness)
}
