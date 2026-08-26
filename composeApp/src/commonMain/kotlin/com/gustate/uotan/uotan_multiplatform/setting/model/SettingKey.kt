package com.gustate.uotan.uotan_multiplatform.setting.model

object SettingKey {

    const val APP_MODE = "app_mode"
    object AppMode {
        const val FIRST_INIT = 0
        const val LOOK_FIRST = 1
        const val BASIC_MODE = 2
        const val FULL_MODE = 3
    }

    const val THEME = "theme"

    const val MONET = "monet"

    const val DARK_MODE = "dark_mode"
    object DarkMode {
        const val SYSTEM = 0
        const val ENABLE = 1
        const val DISABLE = 2
    }

}