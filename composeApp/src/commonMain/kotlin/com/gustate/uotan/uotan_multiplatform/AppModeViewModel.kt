package com.gustate.uotan.uotan_multiplatform

import androidx.lifecycle.ViewModel
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingStorage
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.setting.model.SettingKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppModeViewModel: ViewModel() {

    private val settingsManager = SettingsManager(storage = SettingStorage())

    private val _uiState = MutableStateFlow(
        value = when(settingsManager.appMode) {
            SettingKey.AppMode.FIRST_INIT -> AppModeState.FirstInit
            SettingKey.AppMode.LOOK_FIRST -> AppModeState.LookFirst
            SettingKey.AppMode.BASIC_MODE -> AppModeState.BasicMode
            SettingKey.AppMode.FULL_MODE -> AppModeState.FullMode
            else -> AppModeState.FirstInit
        }
    )
    val uiState: StateFlow<AppModeState> = _uiState.asStateFlow()

    fun updateAppMode(appMode: Int) {
        settingsManager.appMode = appMode
        _uiState.value = when(appMode) {
            SettingKey.AppMode.FIRST_INIT -> AppModeState.FirstInit
            SettingKey.AppMode.LOOK_FIRST -> AppModeState.LookFirst
            SettingKey.AppMode.BASIC_MODE -> AppModeState.BasicMode
            SettingKey.AppMode.FULL_MODE -> AppModeState.FullMode
            else -> AppModeState.FirstInit
        }
    }

}