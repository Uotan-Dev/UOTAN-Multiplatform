package com.gustate.uotan.uotan_multiplatform.user.data

import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults

actual class UserDataStorage actual constructor() {
    private val json = Json { ignoreUnknownKeys = true }

    private fun getUserDefaults(): NSUserDefaults {
        return NSUserDefaults.standardUserDefaults
    }

    actual fun saveMineData(userId: UserId, mine: Mine) {
        val prefs = getUserDefaults()
        val key = "mine_data_$userId"
        val jsonString = json.encodeToString(mine)
        prefs.setObject(jsonString, key)
    }

    actual fun getMineData(userId: UserId): Mine? {
        return try {
            val prefs = getUserDefaults()
            val key = "mine_data_$userId"
            val jsonString = prefs.stringForKey(key)
            jsonString?.let { json.decodeFromString<Mine>(it) }
        } catch (e: Exception) {
            null
        }
    }

    actual fun clearMineData(userId: UserId) {
        val prefs = getUserDefaults()
        val key = "mine_data_$userId"
        prefs.removeObjectForKey(key)
    }

    actual fun clearAllMineData() {
        val prefs = getUserDefaults()
        val allKeys = prefs.dictionaryRepresentation().keys

        // 使用Kotlin的filter和forEach
        val keysList = mutableListOf<String>()
        allKeys.forEach { key ->
            (key as? String)?.let { strKey ->
                if (strKey.startsWith("mine_data_")) {
                    keysList.add(strKey)
                }
            }
        }

        keysList.forEach { key ->
            prefs.removeObjectForKey(key)
        }
        prefs.synchronize()
    }
}