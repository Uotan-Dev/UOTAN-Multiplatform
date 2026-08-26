package com.gustate.uotan.uotan_multiplatform.utils.net

import io.ktor.http.Cookie
import io.ktor.http.Url
import io.ktor.util.date.GMTDate
import kotlinx.serialization.Serializable

object CookieSerializer {

    @Serializable
    data class StoredCookie(
        val name: String,
        val value: String,
        val domain: String,
        val path: String = "/",
        val expires: Long? = null,
        val secure: Boolean = false,
        val httpOnly: Boolean = false
    )

    fun serialize(cookie: Cookie, requestUrl: Url): StoredCookie {
        return StoredCookie(
            name = cookie.name,
            value = cookie.value,
            domain = cookie.domain ?: requestUrl.host,
            path = cookie.path ?: "/",
            expires = cookie.expires?.timestamp,
            secure = cookie.secure,
            httpOnly = cookie.httpOnly
        )
    }

    fun deserialize(stored: StoredCookie): Cookie {
        return Cookie(
            name = stored.name,
            value = stored.value,
            domain = stored.domain,
            path = stored.path,
            expires = stored.expires?.let { GMTDate(timestamp = it) },
            secure = stored.secure,
            httpOnly = stored.httpOnly
        )
    }
}