package com.gustate.uotan.uotan_multiplatform.setting.data

import java.io.File
import java.util.Properties

actual class SettingStorage {
    private val propertiesFile = File("app_settings.properties")
    private val properties = Properties()

    init {
        if (propertiesFile.exists()) {
            propertiesFile.inputStream().use { properties.load(it) }
        }
    }

    private fun saveProperties() {
        propertiesFile.outputStream().use { properties.store(it, null) }
    }

    actual fun saveInt(key: String, value: Int) {
        properties.setProperty(key, value.toString())
        saveProperties()
    }

    actual fun getInt(key: String, defaultValue: Int): Int {
        return properties.getProperty(key)?.toIntOrNull() ?: defaultValue
    }

    actual fun saveString(key: String, value: String) {
        properties.setProperty(key, value)
        saveProperties()
    }

    actual fun getString(key: String, defaultValue: String): String {
        return properties.getProperty(key, defaultValue)
    }

    actual fun saveBoolean(key: String, value: Boolean) {
        properties.setProperty(key, value.toString())
        saveProperties()
    }

    actual fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return properties.getProperty(key)?.toBooleanStrictOrNull() ?: defaultValue
    }

    actual fun remove(key: String) {
        properties.remove(key)
        saveProperties()
    }

    actual fun clear() {
        properties.clear()
        saveProperties()
    }
}