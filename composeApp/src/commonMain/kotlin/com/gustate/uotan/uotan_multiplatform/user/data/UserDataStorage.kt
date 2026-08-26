package com.gustate.uotan.uotan_multiplatform.user.data

import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId

expect class UserDataStorage() {
    suspend fun saveMineData(userId: UserId, mine: Mine)
    suspend fun getMineData(userId: UserId): Mine?
    suspend fun clearMineData(userId: UserId)
    suspend fun clearAllMineData()
}