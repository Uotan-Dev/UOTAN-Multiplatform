package com.gustate.uotan.uotan_multiplatform.setting.theme

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType

class ThemeViewModel(val manager: SettingsManager) : ViewModel() {

    private val _uiState = mutableStateOf(
        value = ThemeUiState(
            themeType = manager.theme,
            dynamicColor = manager.monet
        )
    )
    val uiState get() = _uiState

    fun updateTheme(themeType: ThemeType) {
        manager.theme = themeType
        _uiState.value = _uiState.value.copy(themeType = themeType)
    }

    fun updateDynamicColor(dynamicColor: Boolean) {
        manager.monet = dynamicColor
        _uiState.value = _uiState.value.copy(dynamicColor = dynamicColor)
    }

}