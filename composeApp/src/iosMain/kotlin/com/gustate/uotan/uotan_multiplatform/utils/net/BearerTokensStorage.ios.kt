package com.gustate.uotan.uotan_multiplatform.utils.net

import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlin.concurrent.Volatile
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import platform.Foundation.NSUserDefaults

/**
 * iOS Token 底层键值存储接口, 可由 Swift 侧接入系统 Keychain 实现
 */
interface IosTokenKeyValueStore {

    /**
     * 读取指定键对应的字符串值
     * @param key 存储键名
     * @return 对应的字符串值, 不存在时返回 null
     */
    fun getString(key: String): String?

    /**
     * 写入或更新指定键的字符串值
     * @param key 存储键名
     * @param value 待保存的字符串值
     */
    fun putString(key: String, value: String)

    /**
     * 删除指定键对应的数据
     * @param key 存储键名
     */
    fun remove(key: String)
}

/**
 * iOS 平台下的 Bearer Token 存储实现
 * 优先使用 Swift 侧通过 [installStore] 注入的系统 Keychain 存储, 未注入时自动回退到独立 Suite 的 NSUserDefaults
 */
actual object BearerTokensStorage {

    // 兜底独立 NSUserDefaults Suite 名称
    private const val PREFS_SUITE_NAME = "com.gustate.uotan.uotan_multiplatform.bearer_tokens"
    // Token 键名前缀与字段名
    private const val KEY_TOKENS_PREFIX = "tokens_"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_USER_ID_LIST = "user_ids"
    private const val KEY_CURRENT_USER_ID = "current_user_id"

    // 兜底存储实例, 同时用于旧版本 NSUserDefaults 数据迁移
    private val fallbackStore = NsUserDefaultsTokenStore()

    // 当前生效的底层键值存储, 应用启动时由 Swift 侧注入 Keychain 实现
    @Volatile
    private var store: IosTokenKeyValueStore = fallbackStore

    // 保护 Token 与已登录用户列表读写一致性的互斥锁
    private val storageMutex = Mutex()

    /**
     * 注入自定义底层键值存储实现 (如 Swift 侧 Keychain 桥接)
     * 应在应用启动进入 Compose UI 之前调用, 若检测到旧的 NSUserDefaults 兜底数据会自动迁移并清理
     * @param customStore 自定义 [IosTokenKeyValueStore] 实现
     * @see IosTokenKeyValueStore
     */
    fun installStore(customStore: IosTokenKeyValueStore) {
        if (customStore === store) return
        migrateLegacyDefaultsIfNeeded(targetStore = customStore)
        store = customStore
    }

    /**
     * 获取指定用户的 Token
     * @param userId 用户 ID
     * @return [BearerTokens] 对象, 未找到或不完整时返回 null
     * @see UserId
     * @see BearerTokens
     */
    actual suspend fun getUserTokens(userId: UserId): BearerTokens? =
        storageMutex.withLock {
            readUserTokensLocked(userId = userId)
        }

    /**
     * 保存指定用户的 Token
     * @param userId 用户 ID
     * @param bearerTokens [BearerTokens] 对象
     * @see UserId
     * @see BearerTokens
     */
    actual suspend fun putUserTokens(
        userId: UserId,
        bearerTokens: BearerTokens
    ) {
        storageMutex.withLock {
            val activeStore = store
            // 写入当前用户的 Access Token 与 Refresh Token
            activeStore.putString(
                key = accessTokenKey(userId = userId),
                value = bearerTokens.accessToken
            )
            val refreshToken = bearerTokens.refreshToken
            if (refreshToken != null) {
                activeStore.putString(
                    key = refreshTokenKey(userId = userId),
                    value = refreshToken
                )
            } else {
                activeStore.remove(key = refreshTokenKey(userId = userId))
            }

            // 维护已登录用户 ID 列表, 首次写入新用户时同步更新当前用户 ID
            val idsSet = readUserIdsLocked(activeStore = activeStore)
            if (idsSet.add(userId)) {
                activeStore.putString(
                    key = KEY_USER_ID_LIST,
                    value = idsSet.joinToString(separator = ",")
                )
                activeStore.putString(
                    key = KEY_CURRENT_USER_ID,
                    value = userId.toString()
                )
            }
        }
    }

    /**
     * 删除指定用户的 Token
     * @param userId 用户 ID
     * @see UserId
     */
    actual suspend fun removeUserTokens(userId: UserId) {
        storageMutex.withLock {
            val activeStore = store
            // 移除指定用户的 Access Token 与 Refresh Token
            activeStore.remove(key = accessTokenKey(userId = userId))
            activeStore.remove(key = refreshTokenKey(userId = userId))

            // 从已登录用户列表中移除该用户
            val idsSet = readUserIdsLocked(activeStore = activeStore)
            if (idsSet.remove(userId)) {
                if (idsSet.isEmpty()) {
                    activeStore.remove(key = KEY_USER_ID_LIST)
                } else {
                    activeStore.putString(
                        key = KEY_USER_ID_LIST,
                        value = idsSet.joinToString(separator = ",")
                    )
                }
            }

            // 若被删除的是当前活跃用户, 清空当前用户 ID
            if (readCurrentUserIdLocked(activeStore = activeStore) == userId) {
                activeStore.remove(key = KEY_CURRENT_USER_ID)
            }
        }
    }

    /**
     * 获取所有用户的 Token
     * @return [List] 用户 ID 与 [BearerTokens] 的映射列表
     * @see UserId
     * @see BearerTokens
     */
    actual suspend fun getAllTokens(): List<Map<UserId, BearerTokens>> =
        storageMutex.withLock {
            val activeStore = store
            readUserIdsLocked(activeStore = activeStore).mapNotNull { userId ->
                val tokens = readUserTokensLocked(
                    activeStore = activeStore,
                    userId = userId
                )
                tokens?.let { mapOf(userId to it) }
            }
        }

    /**
     * 获取当前用户 ID
     * @return 当前活跃的 [UserId], 未登录时返回 null
     * @see UserId
     */
    actual suspend fun getCurrentUserId(): UserId? =
        storageMutex.withLock {
            readCurrentUserIdLocked(activeStore = store)
        }

    /**
     * 设置当前用户 ID
     * @param userId 用户 ID
     * @see UserId
     */
    actual suspend fun setCurrentUserId(userId: UserId) {
        storageMutex.withLock {
            store.putString(
                key = KEY_CURRENT_USER_ID,
                value = userId.toString()
            )
        }
    }

    /**
     * 将旧版 NSUserDefaults 兜底存储中的 Token 平滑迁移到新注入的存储并清理旧值
     * @param targetStore 新注入的目标 [IosTokenKeyValueStore] 实现
     */
    private fun migrateLegacyDefaultsIfNeeded(targetStore: IosTokenKeyValueStore) {
        val legacyUserIdsRaw = fallbackStore.getString(key = KEY_USER_ID_LIST)
        val legacyCurrentUserId = fallbackStore.getString(key = KEY_CURRENT_USER_ID)
        if (legacyUserIdsRaw == null && legacyCurrentUserId == null) {
            return
        }

        // 收集所有可能需要迁移或清理的用户 ID
        val legacyUserIds = parseUserIds(raw = legacyUserIdsRaw.orEmpty())
        legacyCurrentUserId?.toIntOrNull()?.let { legacyUserIds.add(it) }

        // 仅在目标存储尚无登录记录时执行写入, 避免覆盖已有的 Keychain 数据
        val targetIsEmpty = targetStore.getString(key = KEY_USER_ID_LIST) == null &&
            targetStore.getString(key = KEY_CURRENT_USER_ID) == null
        if (targetIsEmpty) {
            legacyUserIds.forEach { userId ->
                fallbackStore.getString(key = accessTokenKey(userId = userId))?.let { token ->
                    targetStore.putString(key = accessTokenKey(userId = userId), value = token)
                }
                fallbackStore.getString(key = refreshTokenKey(userId = userId))?.let { token ->
                    targetStore.putString(key = refreshTokenKey(userId = userId), value = token)
                }
            }
            if (legacyUserIdsRaw != null) {
                targetStore.putString(key = KEY_USER_ID_LIST, value = legacyUserIdsRaw)
            }
            if (legacyCurrentUserId != null) {
                targetStore.putString(key = KEY_CURRENT_USER_ID, value = legacyCurrentUserId)
            }
        }

        // 清理旧 NSUserDefaults 中的明文 Token 与索引
        legacyUserIds.forEach { userId ->
            fallbackStore.remove(key = accessTokenKey(userId = userId))
            fallbackStore.remove(key = refreshTokenKey(userId = userId))
        }
        fallbackStore.remove(key = KEY_USER_ID_LIST)
        fallbackStore.remove(key = KEY_CURRENT_USER_ID)
    }

    /**
     * 在持有互斥锁的前提下读取指定用户的 Token
     * @param userId 用户 ID
     * @param activeStore 当前使用的底层键值存储
     * @return [BearerTokens] 对象, 缺失任意令牌时返回 null
     */
    private fun readUserTokensLocked(
        userId: UserId,
        activeStore: IosTokenKeyValueStore = store
    ): BearerTokens? {
        val accessToken = activeStore.getString(key = accessTokenKey(userId = userId))
        val refreshToken = activeStore.getString(key = refreshTokenKey(userId = userId))
        return if (accessToken != null && refreshToken != null) {
            BearerTokens(
                accessToken = accessToken,
                refreshToken = refreshToken
            )
        } else {
            null
        }
    }

    /**
     * 在持有互斥锁的前提下读取已保存的用户 ID 集合
     * @param activeStore 当前使用的底层键值存储
     * @return 保持写入顺序的 [LinkedHashSet] 用户 ID 集合
     */
    private fun readUserIdsLocked(activeStore: IosTokenKeyValueStore): LinkedHashSet<UserId> =
        parseUserIds(raw = activeStore.getString(key = KEY_USER_ID_LIST).orEmpty())

    /**
     * 解析逗号分隔的用户 ID 字符串
     * @param raw 逗号分隔的用户 ID 原始文本
     * @return 保持写入顺序的 [LinkedHashSet] 用户 ID 集合
     */
    private fun parseUserIds(raw: String): LinkedHashSet<UserId> =
        raw
            .split(",")
            .asSequence()
            .filter { it.isNotEmpty() }
            .mapNotNull { it.toIntOrNull() }
            .toCollection(LinkedHashSet())

    /**
     * 在持有互斥锁的前提下读取当前用户 ID
     * @param activeStore 当前使用的底层键值存储
     * @return 当前用户 ID, 未设置或非法时返回 null
     */
    private fun readCurrentUserIdLocked(activeStore: IosTokenKeyValueStore): UserId? =
        activeStore.getString(key = KEY_CURRENT_USER_ID)?.toIntOrNull()

    /**
     * 生成指定用户的 Access Token 存储键名
     * @param userId 用户 ID
     * @return 存储键名
     */
    private fun accessTokenKey(userId: UserId): String =
        "$KEY_TOKENS_PREFIX${userId}_$KEY_ACCESS_TOKEN"

    /**
     * 生成指定用户的 Refresh Token 存储键名
     * @param userId 用户 ID
     * @return 存储键名
     */
    private fun refreshTokenKey(userId: UserId): String =
        "$KEY_TOKENS_PREFIX${userId}_$KEY_REFRESH_TOKEN"

    /**
     * 基于独立 Suite NSUserDefaults 的默认兜底存储实现
     * 仅在未注入 Keychain 桥接时生效, 与 SettingStorage 的 standardUserDefaults 保持隔离
     */
    private class NsUserDefaultsTokenStore : IosTokenKeyValueStore {

        private val tokenPrefs: NSUserDefaults by lazy {
            NSUserDefaults(suiteName = PREFS_SUITE_NAME)
        }

        /**
         * 读取指定键对应的字符串值
         * @param key 存储键名
         * @return 对应的字符串值, 不存在时返回 null
         */
        override fun getString(key: String): String? =
            tokenPrefs.stringForKey(defaultName = key)

        /**
         * 写入或更新指定键的字符串值
         * @param key 存储键名
         * @param value 待保存的字符串值
         */
        override fun putString(key: String, value: String) {
            tokenPrefs.setObject(value = value, forKey = key)
            tokenPrefs.synchronize()
        }

        /**
         * 删除指定键对应的数据
         * @param key 存储键名
         */
        override fun remove(key: String) {
            tokenPrefs.removeObjectForKey(defaultName = key)
            tokenPrefs.synchronize()
        }
    }

}
