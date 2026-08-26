package com.gustate.uotan.uotan_multiplatform.setting.data

import com.gustate.uotan.uotan_multiplatform.setting.model.SettingKey
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager(private val storage: SettingStorage) {

    companion object SettingsManagerHolder {
        lateinit var instance: SettingsManager
            private set

        fun init(storage: SettingStorage) {
            if (!::instance.isInitialized) {
                instance = SettingsManager(storage)
            }
        }
    }

    private val _themeFlow = MutableStateFlow(value = theme)
    val themeFlow = _themeFlow.asStateFlow()
    private val _monetFlow = MutableStateFlow(value = monet)
    val monetFlow = _monetFlow.asStateFlow()

    var appMode: Int
        get() = storage.getInt(
            key = SettingKey.APP_MODE,
            defaultValue = SettingKey.AppMode.FIRST_INIT
        )
        set(value) = storage.saveInt(
            key = SettingKey.APP_MODE,
            value = value
        )

    var theme: ThemeType
        get() = ThemeType.fromThemeCode(
            code = storage.getInt(
                key = SettingKey.THEME,
                defaultValue = ThemeType.Uotan.themeCode
            )
        )
        set(value) {
            storage.saveInt(
                key = SettingKey.THEME,
                value = value.themeCode
            )
            _themeFlow.value = value
        }

    var monet: Boolean
        get() = storage.getBoolean(
            key = SettingKey.MONET,
            defaultValue = false
        )
        set(value) {
            storage.saveBoolean(
                key = SettingKey.MONET,
                value = value
            )
            _monetFlow.value = value
        }

    var darkMode: Int
        get() = storage.getInt(
            key = SettingKey.DARK_MODE,
            defaultValue = SettingKey.DarkMode.SYSTEM
        )
        set(value) = storage.saveInt(
            key = SettingKey.DARK_MODE,
            value = value
        )

    fun clearSettings() {
        storage.clear()
    }

}