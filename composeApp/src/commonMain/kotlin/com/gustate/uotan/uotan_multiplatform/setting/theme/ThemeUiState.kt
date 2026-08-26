package com.gustate.uotan.uotan_multiplatform.setting.theme

import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType

data class ThemeUiState(
    val themeType: ThemeType = ThemeType.Uotan,
    val dynamicColor: Boolean = false
)