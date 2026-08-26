package com.gustate.uotan.uotan_multiplatform.utils.net

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

actual object UserCookieStore {

    private val storageDir = File(
        System.getProperty("user.home"),
        ".uotan/cookies"
    ).apply { mkdirs() }
    private val keyFile = File(
        storageDir,
        "master.key"
    )
    private val masterKey: SecretKeySpec by lazy {
        if (!keyFile.exists()) {
            val keyGen = javax.crypto.KeyGenerator.getInstance("AES")
            keyGen.init(256, SecureRandom())
            val key = keyGen.generateKey()
            Files.write(keyFile.toPath(), key.encoded)
            SecretKeySpec(key.encoded, "AES")
        } else {
            SecretKeySpec(Files.readAllBytes(keyFile.toPath()), "AES")
        }
    }

    actual suspend fun loadCookies(userId: UserId): CookieJar {
        val file = File(storageDir, "cookies_$userId.dat")
        if (!file.exists()) return CookieJar()

        try {
            val data = Files.readAllBytes(file.toPath())
            if (data.size < 12) return CookieJar()

            val iv = data.copyOfRange(0, 12)
            val ciphertext = data.copyOfRange(12, data.size)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE, masterKey,
                GCMParameterSpec(128, iv)
            )
            val jsonBytes = cipher.doFinal(ciphertext)
            return json.decodeFromString<CookieJar>(String(jsonBytes))
        } catch (e: Exception) {
            // 解密或解析失败时返回空 CookieJar
            return CookieJar()
        }
    }

    actual suspend fun saveCookies(userId: UserId, jar: CookieJar) {
        try {
            val jsonBytes = json.encodeToString(jar).toByteArray()
            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, masterKey, GCMParameterSpec(128, iv))
            val ciphertext = cipher.doFinal(jsonBytes)
            val data = iv + ciphertext
            val file = File(storageDir, "cookies_$userId.dat")
            Files.write(
                file.toPath(),
                data,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
            )
        } catch (e: Exception) {
            // 加密或保存失败时记录日志
            e.printStackTrace()
        }
    }

    actual suspend fun removeUser(userId: UserId) {
        File(storageDir, "cookies_$userId.dat").delete()
    }

    actual suspend fun listUsers(): List<UserId> {
        return storageDir.listFiles()
            ?.filter { it.name.startsWith("cookies_") && it.name.endsWith(".dat") }
            ?.mapNotNull {
                try {
                    it.name.removePrefix("cookies_").removeSuffix(".dat").toInt()
                } catch (e: NumberFormatException) {
                    null
                }
            }
            ?: emptyList()
    }
}