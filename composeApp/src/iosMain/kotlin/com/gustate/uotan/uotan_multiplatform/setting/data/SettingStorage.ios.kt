package com.gustate.uotan.uotan_multiplatform.setting.data

import platform.Foundation.NSUserDefaults

actual class SettingStorage {
    private val userDefaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    actual fun saveInt(key: String, value: Int) {
        userDefaults.setInteger(value = value.toLong(), forKey = key)
        userDefaults.synchronize()
    }

    actual fun getInt(key: String, defaultValue: Int): Int {
        return if (userDefaults.objectForKey(defaultName = key) != null) {
            userDefaults.integerForKey(defaultName = key).toInt()
        } else {
            defaultValue
        }
    }

    actual fun saveString(key: String, value: String) {
        userDefaults.setObject(value = value, key)
        userDefaults.synchronize()
    }

    actual fun getString(key: String, defaultValue: String): String {
        return userDefaults.stringForKey(defaultName = key) ?: defaultValue
    }

    actual fun saveBoolean(key: String, value: Boolean) {
        userDefaults.setBool(value = value, forKey = key)
        userDefaults.synchronize()
    }

    actual fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return if (userDefaults.objectForKey(defaultName = key) != null) {
            userDefaults.boolForKey(defaultName = key)
        } else {
            defaultValue
        }
    }

    actual fun remove(key: String) {
        userDefaults.removeObjectForKey(defaultName = key)
        userDefaults.synchronize()
    }

    actual fun clear() {
        userDefaults.dictionaryRepresentation().keys.forEach { key ->
            if (key is String) {
                userDefaults.removeObjectForKey(defaultName = key)
            }
        }
        userDefaults.synchronize()
    }
}