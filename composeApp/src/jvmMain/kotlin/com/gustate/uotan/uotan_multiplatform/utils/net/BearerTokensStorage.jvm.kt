package com.gustate.uotan.uotan_multiplatform.utils.net

import io.ktor.client.plugins.auth.providers.BearerTokens
import java.io.File
import java.util.Properties
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** JVM 平台使用用户目录下的 Properties 文件持久化账号 Token 与当前用户。 */
actual object BearerTokensStorage {
    private const val CURRENT_USER_ID = "current_user_id"
    private const val USER_IDS = "user_ids"
    private val mutex = Mutex()
    private val storageFile = File(System.getProperty("user.home"), ".uotan/tokens.properties")

    actual suspend fun getUserTokens(userId: UserId): BearerTokens? = mutex.withLock {
        val properties = loadProperties()
        val accessToken = properties.getProperty("$userId.access_token") ?: return@withLock null
        val refreshToken = properties.getProperty("$userId.refresh_token") ?: return@withLock null
        BearerTokens(accessToken = accessToken, refreshToken = refreshToken)
    }

    actual suspend fun putUserTokens(userId: UserId, bearerTokens: BearerTokens) = mutex.withLock {
        val properties = loadProperties()
        properties.setProperty("$userId.access_token", bearerTokens.accessToken)
        properties.setProperty("$userId.refresh_token", bearerTokens.refreshToken)
        properties.setProperty(
            USER_IDS,
            (readUserIds(properties) + userId).sorted().joinToString(separator = ","),
        )
        properties.setProperty(CURRENT_USER_ID, userId.toString())
        saveProperties(properties)
    }

    actual suspend fun removeUserTokens(userId: UserId) = mutex.withLock {
        val properties = loadProperties()
        properties.remove("$userId.access_token")
        properties.remove("$userId.refresh_token")
        val remainingIds = readUserIds(properties) - userId
        properties.setProperty(USER_IDS, remainingIds.sorted().joinToString(separator = ","))
        if (properties.getProperty(CURRENT_USER_ID)?.toIntOrNull() == userId) {
            remainingIds.firstOrNull()?.let { nextId ->
                properties.setProperty(CURRENT_USER_ID, nextId.toString())
            } ?: properties.remove(CURRENT_USER_ID)
        }
        saveProperties(properties)
    }

    actual suspend fun getAllTokens(): List<Map<UserId, BearerTokens>> = mutex.withLock {
        val properties = loadProperties()
        readUserIds(properties).mapNotNull { userId ->
            val accessToken = properties.getProperty("$userId.access_token") ?: return@mapNotNull null
            val refreshToken = properties.getProperty("$userId.refresh_token") ?: return@mapNotNull null
            mapOf(userId to BearerTokens(accessToken = accessToken, refreshToken = refreshToken))
        }
    }

    actual suspend fun getCurrentUserId(): UserId? = mutex.withLock {
        loadProperties().getProperty(CURRENT_USER_ID)?.toIntOrNull()
    }

    actual suspend fun setCurrentUserId(userId: UserId) = mutex.withLock {
        val properties = loadProperties()
        properties.setProperty(CURRENT_USER_ID, userId.toString())
        properties.setProperty(
            USER_IDS,
            (readUserIds(properties) + userId).sorted().joinToString(separator = ","),
        )
        saveProperties(properties)
    }

    private fun loadProperties(): Properties = Properties().apply {
        if (storageFile.exists()) {
            storageFile.inputStream().use(::load)
        }
    }

    private fun saveProperties(properties: Properties) {
        storageFile.parentFile?.mkdirs()
        storageFile.outputStream().use { output ->
            properties.store(output, null)
        }
    }

    private fun readUserIds(properties: Properties): Set<UserId> =
        properties.getProperty(USER_IDS).orEmpty()
            .split(',')
            .mapNotNull(String::toIntOrNull)
            .toSet()
}
