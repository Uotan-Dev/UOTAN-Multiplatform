package com.gustate.uotan.uotan_multiplatform.utils.net

internal object DomainMatcher {

    /**
     * 根据 RFC 6265 检查 domain 匹配
     */
    fun matches(requestHost: String, cookieDomain: String?): Boolean {
        if (cookieDomain == null) return true

        val normalizedDomain = cookieDomain.removePrefix(".").lowercase()
        val normalizedHost = requestHost.lowercase()

        // 完全匹配
        if (normalizedHost == normalizedDomain) return true

        // 子域名匹配
        return normalizedHost.endsWith(".$normalizedDomain")
    }

    /**
     * 获取用于存储的 domain 键
     */
    fun getStorageDomain(cookieDomain: String?, requestHost: String): String {
        return cookieDomain?.removePrefix(".")?.lowercase()
            ?: requestHost.lowercase()
    }
}