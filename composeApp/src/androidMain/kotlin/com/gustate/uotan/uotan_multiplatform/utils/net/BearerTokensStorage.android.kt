package com.gustate.uotan.uotan_multiplatform.utils.net

import android.content.Context
import android.content.SharedPreferences
import io.ktor.client.plugins.auth.providers.BearerTokens
import androidx.core.content.edit
import com.gustate.uotan.uotan_multiplatform.utils.PlatformContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Android 平台下的 Bearer Token 存储实现
 */
actual object BearerTokensStorage {

    // 本地 Prefs 文件名开头
    const val PREFS_START_NAME = "tokens_"
    // Token 表列名
    const val PREFS_ACCESS_TOKEN = "access_token"
    const val PREFS_REFRESH_TOKEN = "refresh_token"
    const val PREFS_USER_ID_LIST = "user_ids"
    const val PREFS_CURRENT_USER_ID = "current_user_id"

    // 该类依赖安卓 Context
    private val context = PlatformContext.context
    // 保护已登录的用户 ID 表的互斥锁
    private val userIdsPrefsMutex = Mutex()

    /**
     * 获取指定用户的 Token
     * @param userId 用户 ID
     * @return BearerTokens 对象
     * @see UserId 用户 ID 的类型别名
     * @see BearerTokens Bearer Token 对象
     */
    actual suspend fun getUserTokens(userId: UserId): BearerTokens? {
        val prefs = getTokensPrefs(userId = userId)
        val accessToken = prefs.getString(PREFS_ACCESS_TOKEN, null)
        val refreshToken = prefs.getString(PREFS_REFRESH_TOKEN, null)
        return if (accessToken != null && refreshToken != null) {
            BearerTokens(accessToken, refreshToken)
        } else {
            null
        }
    }

    /**
     * 保存指定用户的 Token
     * @param userId 用户 ID
     * @param bearerTokens Bearer Token 对象
     */
    actual suspend fun putUserTokens(
        userId: UserId,
        bearerTokens: BearerTokens
    ) {
        // 更新用户 Tokens
        val prefs = getTokensPrefs(userId = userId)
        prefs.edit {
            putString(PREFS_ACCESS_TOKEN, bearerTokens.accessToken)
            putString(PREFS_REFRESH_TOKEN, bearerTokens.refreshToken)
        }

        // 更新用户列表
        userIdsPrefsMutex.withLock {
            val prefs = getUserIdListPrefs()
            val currentIds = prefs
                .getString(PREFS_USER_ID_LIST, "")
                ?: ""
            val idsSet = currentIds
                .split(",")
                .filter { it.isNotEmpty() }
                .toMutableSet()
            if (idsSet.add(userId.toString())) {
                prefs.edit {
                    remove(PREFS_CURRENT_USER_ID)
                    putString(
                        PREFS_USER_ID_LIST,
                        idsSet.joinToString(",")
                    )
                    putString(
                        PREFS_CURRENT_USER_ID,
                        userId.toString()
                    )
                }
            }
        }
    }

    /**
     * 删除指定用户的 Token
     * @param userId 用户 ID
     */
    actual suspend fun removeUserTokens(userId: UserId) {
        // 清空指定用户 Token
        val prefs = getTokensPrefs(userId = userId)
        prefs.edit { clear() }

        // 从用户列表中移除指定用户
        userIdsPrefsMutex.withLock {
            val prefs = getUserIdListPrefs()
            val currentIds = prefs
                .getString(PREFS_USER_ID_LIST, "")
                ?: ""
            val idsSet = currentIds
                .split(",")
                .filter { it.isNotEmpty() }
                .toMutableSet()
            if (idsSet.remove(userId.toString())) {
                prefs.edit {
                    remove(PREFS_CURRENT_USER_ID)
                    putString(
                        PREFS_USER_ID_LIST,
                        idsSet.joinToString(",")
                    )
                }
            }
        }
    }

    /**
     * 获取所有用户的 Token
     * @return [List] Token 列表
     * @see UserId 用户 ID 的类型别名
     * @see BearerTokens Bearer Token 对象
     */
    actual suspend fun getAllTokens(): List<Map<UserId, BearerTokens>> {
        // 读取用户 ID 列表
        val prefs = getUserIdListPrefs()
        val idsString = prefs
            .getString(PREFS_USER_ID_LIST, "")
            ?: ""
        val userIds = idsString
            .split(",")
            .filter { it.isNotEmpty() }
            .map { it.toInt() }
        // 整合并返回
        return userIds.mapNotNull { userId ->
            val tokens = getUserTokens(userId)
            tokens?.let { mapOf(userId to it) }
        }
    }

    /**
     * 获取当前用户 ID
     * @return UserId 用户 ID 的类型别名
     * @see UserId 用户 ID 的类型别名
     */
    actual suspend fun getCurrentUserId(): UserId? =
        getUserIdListPrefs().getString(PREFS_CURRENT_USER_ID, null)?.toInt()

    /**
     * 设置当前用户 ID
     * @param userId 用户 ID
     * @see UserId 用户 ID 的类型别名
     */
    actual suspend fun setCurrentUserId(userId: UserId) {
        getUserIdListPrefs().edit {
            remove(PREFS_CURRENT_USER_ID)
            putString(
                PREFS_CURRENT_USER_ID,
                userId.toString()
            )
        }
    }

    /**
     * 通过用户 ID 取 Tokens Prefs 对象
     * @param userId 用户 ID
     * @return SharedPreferences 对象
     * @see UserId 用户 ID 的类型别名
     */
    private fun getTokensPrefs(userId: UserId): SharedPreferences {
        return context.getSharedPreferences(
            "$PREFS_START_NAME$userId",
            Context.MODE_PRIVATE
        )
    }

    /**
     * 取登录用户 ID 列表 Prefs 对象
     * @return SharedPreferences 对象
     */
    private fun getUserIdListPrefs(): SharedPreferences {
        return context.getSharedPreferences(
            PREFS_USER_ID_LIST,
            Context.MODE_PRIVATE
        )
    }

}