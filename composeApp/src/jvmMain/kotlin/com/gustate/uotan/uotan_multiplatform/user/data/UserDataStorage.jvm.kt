package com.gustate.uotan.uotan_multiplatform.user.data

import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.serialization.json.Json
import java.io.File

actual class UserDataStorage actual constructor() {
    private val json = Json { ignoreUnknownKeys = true }
    private val storageDir = File(System.getProperty("user.home"), ".app_data_storage")

    init {
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }
    }

    private fun getStorageFile(userId: UserId): File {
        return File(storageDir, "mine_data_$userId.json")
    }

    actual suspend fun saveMineData(userId: UserId, mine: Mine) {
        try {
            val file = getStorageFile(userId)
            val jsonString = json.encodeToString(mine)
            file.writeText(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual suspend fun getMineData(userId: UserId): Mine? {
        return try {
            val file = getStorageFile(userId)
            if (file.exists()) {
                val jsonString = file.readText()
                json.decodeFromString<Mine>(jsonString)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    actual suspend fun clearMineData(userId: UserId) {
        try {
            getStorageFile(userId).delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual suspend fun clearAllMineData() {
        try {
            storageDir.listFiles()?.forEach { file ->
                if (file.name.startsWith("mine_data_")) {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}