package com.gustate.uotan.uotan_multiplatform.utils.net

import io.ktor.client.plugins.auth.providers.BearerTokens

actual object BearerTokensStorage {
    actual suspend fun getUserTokens(userId: UserId): BearerTokens? {
        TODO("Not yet implemented")
    }

    actual suspend fun putUserTokens(
        userId: UserId,
        bearerTokens: BearerTokens
    ) {
    }

    actual suspend fun removeUserTokens(userId: UserId) {
    }

    actual suspend fun getAllTokens(): List<Map<UserId, BearerTokens>> {
        TODO("Not yet implemented")
    }
}