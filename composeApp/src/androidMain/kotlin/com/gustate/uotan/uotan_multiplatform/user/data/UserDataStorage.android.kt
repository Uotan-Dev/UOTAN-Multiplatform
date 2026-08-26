package com.gustate.uotan.uotan_multiplatform.user.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.utils.PlatformContext
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

// 扩展属性创建DataStore
private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_data_store")

actual class UserDataStorage actual constructor() {
    private val context: Context = getAndroidContext()
    private val json = Json { ignoreUnknownKeys = true }

    private fun getAndroidContext(): Context {
        return PlatformContext.context
    }

    actual suspend fun saveMineData(userId: UserId, mine: Mine) {
        val dataStore = context.userDataStore
        val key = stringPreferencesKey("mine_data_$userId")
        val jsonString = json.encodeToString(mine)

        dataStore.edit { preferences ->
            preferences[key] = jsonString
        }
    }

    actual suspend fun getMineData(userId: UserId): Mine? {
        return try {
            val dataStore = context.userDataStore
            val key = stringPreferencesKey("mine_data_$userId")

            val jsonString = dataStore.data
                .map { preferences -> preferences[key] }
                .first()

            jsonString?.let { json.decodeFromString<Mine>(it) }
        } catch (e: Exception) {
            null
        }
    }

    actual suspend fun clearMineData(userId: UserId) {
        val dataStore = context.userDataStore
        val key = stringPreferencesKey("mine_data_$userId")

        dataStore.edit { preferences ->
            preferences.remove(key)
        }
    }

    actual suspend fun clearAllMineData() {
        val dataStore = context.userDataStore

        dataStore.edit { preferences ->
            // 移除所有以"mine_data_"开头的key
            preferences.asMap().keys.forEach { prefKey ->
                if (prefKey.name.startsWith("mine_data_")) {
                    preferences.remove(prefKey)
                }
            }
        }
    }
}