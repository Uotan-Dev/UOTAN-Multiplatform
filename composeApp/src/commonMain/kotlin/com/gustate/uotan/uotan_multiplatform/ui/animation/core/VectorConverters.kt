package com.gustate.uotan.uotan_multiplatform.ui.animation.core

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType

/** 一种类型转换器, 可将 [TextUnit].Sp 转换为 [AnimationVector1D], 反之亦然 */
val TextUnit.Companion.VectorConverter: TwoWayConverter<TextUnit, AnimationVector1D>
    get() = SpToVector

/** 一种类型转换器, 可将 [TextUnit].Sp 转换为 [AnimationVector1D], 反之亦然 */
private val SpToVector: TwoWayConverter<TextUnit, AnimationVector1D> =
    TwoWayConverter(
        convertToVector = {
            AnimationVector1D(
                initVal = it.value
            )
        },
        convertFromVector = {
            TextUnit(
                value = it.value,
                type = TextUnitType.Sp
            )
        },
    )