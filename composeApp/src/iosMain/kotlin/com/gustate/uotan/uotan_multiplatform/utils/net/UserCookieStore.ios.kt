package com.gustate.uotan.uotan_multiplatform.utils.net

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.NSData
import platform.Foundation.NSMutableDictionary
import platform.Foundation.NSUTF8StringEncoding
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData

actual object UserCookieStore {

    private const val SERVICE = "uotan.cookies"

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun loadCookies(userId: UserId): CookieJar =
        withContext(context = Dispatchers.IO){
            return@withContext TODO("")
//            val query = NSMutableDictionary().apply {
//                setValue(kSecClassGenericPassword, kSecClass)
//                setValue(userId, kSecAttrAccount)
//                setValue(SERVICE, kSecAttrService)
//                setValue(kCFBooleanTrue, kSecReturnData)
//                setValue(kSecMatchLimitOne, kSecMatchLimit)
//            }
//            var result: CPointer<*>? = null
//            val status = SecItemCopyMatching(query, result.ptr)
//            if (status == errSecSuccess && result != null) {
//                val data = result.reinterpret<NSData>()
//                val str = NSString.create(data!!.toNSData(), NSUTF8StringEncoding) as String
//                json.decodeFromString<CookieJar>(str)
//            } else {
//                CookieJar()
//            }
        }

    actual suspend fun saveCookies(
        userId: UserId,
        jar: CookieJar
    ) {
    }

    actual suspend fun removeUser(userId: UserId) {
    }

    actual suspend fun listUsers(): List<UserId> {
        TODO("Not yet implemented")
    }
}