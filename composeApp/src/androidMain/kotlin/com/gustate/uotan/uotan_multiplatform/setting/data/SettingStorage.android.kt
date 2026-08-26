package com.gustate.uotan.uotan_multiplatform.setting.data

import android.content.Context
import androidx.core.content.edit
import com.gustate.uotan.uotan_multiplatform.utils.PlatformContext
import kotlin.getValue

actual class SettingStorage {

    val context = PlatformContext.context

    private val sharedPreferences by lazy {
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    }

    actual fun saveInt(key: String, value: Int) {
        sharedPreferences.edit { putInt(key, value) }
    }

    actual fun getInt(key: String, defaultValue: Int): Int {
        return sharedPreferences.getInt(key, defaultValue)
    }

    actual fun saveString(key: String, value: String) {
        sharedPreferences.edit { putString(key, value) }
    }

    actual fun getString(key: String, defaultValue: String): String {
        return sharedPreferences.getString(key, defaultValue) ?: defaultValue
    }

    actual fun saveBoolean(key: String, value: Boolean) {
        sharedPreferences.edit { putBoolean(key, value) }
    }

    actual fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue)
    }

    actual fun remove(key: String) {
        sharedPreferences.edit { remove(key) }
    }

    actual fun clear() {
        sharedPreferences.edit { clear() }
    }
}