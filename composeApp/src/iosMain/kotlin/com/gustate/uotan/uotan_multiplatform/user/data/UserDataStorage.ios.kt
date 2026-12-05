package com.gustate.uotan.uotan_multiplatform.user.data

import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import platform.Foundation.NSUserDefaults

/**
 * iOS 平台下的用户个人资料缓存存储实现
 * 使用独立 Suite 的 NSUserDefaults 持久化 [Mine] 序列化数据, 与 SettingStorage 保持隔离
 */
actual class UserDataStorage actual constructor() {

    /**
     * 保存指定用户的个人资料缓存
     * @param userId 用户 ID
     * @param mine 用户个人资料模型 [Mine]
     * @see UserId
     * @see Mine
     */
    actual suspend fun saveMineData(userId: UserId, mine: Mine) {
        storageMutex.withLock {
            val key = mineDataKey(userId = userId)
            val jsonString = ApiJson.encodeToString(mine)
            userDataPrefs.setObject(value = jsonString, forKey = key)
            userDataPrefs.synchronize()
        }
    }

    /**
     * 读取指定用户的个人资料缓存
     * @param userId 用户 ID
     * @return 缓存的 [Mine] 对象, 未找到或反序列化失败时返回 null
     * @see UserId
     * @see Mine
     */
    actual suspend fun getMineData(userId: UserId): Mine? =
        storageMutex.withLock {
            val key = mineDataKey(userId = userId)
            val jsonString = userDataPrefs.stringForKey(defaultName = key) ?: return@withLock null
            try {
                ApiJson.decodeFromString<Mine>(jsonString)
            } catch (_: Exception) {
                null
            }
        }

    /**
     * 清除指定用户的个人资料缓存
     * @param userId 用户 ID
     * @see UserId
     */
    actual suspend fun clearMineData(userId: UserId) {
        storageMutex.withLock {
            userDataPrefs.removeObjectForKey(defaultName = mineDataKey(userId = userId))
            userDataPrefs.synchronize()
        }
    }

    /**
     * 清除所有用户的个人资料缓存
     */
    actual suspend fun clearAllMineData() {
        storageMutex.withLock {
            val keysToRemove = userDataPrefs
                .dictionaryRepresentation()
                .keys
                .filterIsInstance<String>()
                .filter { it.startsWith(KEY_MINE_DATA_PREFIX) }

            keysToRemove.forEach { key ->
                userDataPrefs.removeObjectForKey(defaultName = key)
            }
            userDataPrefs.synchronize()
        }
    }

    /**
     * 生成指定用户的资料缓存键名
     * @param userId 用户 ID
     * @return 存储键名
     */
    private fun mineDataKey(userId: UserId): String =
        "$KEY_MINE_DATA_PREFIX$userId"

    private companion object {
        // 独立 NSUserDefaults Suite 名称, 避免与 SettingStorage 的 standardUserDefaults 混用
        private const val PREFS_SUITE_NAME = "com.gustate.uotan.uotan_multiplatform.user_data"
        private const val KEY_MINE_DATA_PREFIX = "mine_data_"

        // 共享存储实例与互斥锁, 保证多实例并发读写一致
        private val userDataPrefs: NSUserDefaults by lazy {
            NSUserDefaults(suiteName = PREFS_SUITE_NAME)
        }
        private val storageMutex = Mutex()
    }
}
