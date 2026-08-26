package com.gustate.uotan.uotan_multiplatform

sealed class AppModeState {
    object FirstInit: AppModeState()
    object LookFirst: AppModeState()
    object BasicMode: AppModeState()
    object FullMode: AppModeState()
}