package com.gustate.uotan.uotan_multiplatform.utils.net

import kotlinx.serialization.Serializable

@Serializable
data class CookieJar(
    val cookies: Map<String, List<CookieSerializer.StoredCookie>> = emptyMap()
)

typealias UserId = Int