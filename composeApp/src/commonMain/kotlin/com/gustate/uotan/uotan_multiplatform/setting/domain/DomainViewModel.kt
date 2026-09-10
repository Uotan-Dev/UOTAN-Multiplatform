package com.gustate.uotan.uotan_multiplatform.setting.domain

import androidx.lifecycle.ViewModel
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingStorage
import com.gustate.uotan.uotan_multiplatform.setting.model.SettingKey
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 域名页本地状态；默认域名始终保留，可随时关闭自定义恢复。 */
data class DomainUiState(
    val customEnabled: Boolean = false,
    val customDomain: String = "",
    val validationError: String? = null,
)

/** 管理跨平台域名偏好，并立即同步 Utils 的统一 API/网页地址来源。 */
class DomainViewModel(
    private val storage: SettingStorage = SettingStorage(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        DomainUiState(
            customEnabled = storage.getBoolean(
                key = SettingKey.DOMAIN_CUSTOM_ENABLED,
                defaultValue = false,
            ),
            customDomain = storage.getString(
                key = SettingKey.DOMAIN_CUSTOM_VALUE,
                defaultValue = "",
            ),
        ),
    )
    val uiState = _uiState.asStateFlow()

    init {
        applyCurrentDomain()
    }

    /** 启停自定义域名；没有有效自定义值时保持默认域名。 */
    fun setCustomEnabled(enabled: Boolean) {
        storage.saveBoolean(key = SettingKey.DOMAIN_CUSTOM_ENABLED, value = enabled)
        _uiState.update { it.copy(customEnabled = enabled, validationError = null) }
        applyCurrentDomain()
    }

    /** 只接受 http/https 站点根地址，去除尾部斜线后持久化。 */
    fun saveCustomDomain(input: String): Boolean {
        val normalized = input.trim().trimEnd('/')
        if (!isValidDomain(normalized)) {
            _uiState.update { it.copy(validationError = "请输入完整的 http:// 或 https:// 地址") }
            return false
        }
        storage.saveString(key = SettingKey.DOMAIN_CUSTOM_VALUE, value = normalized)
        _uiState.update { it.copy(customDomain = normalized, validationError = null) }
        applyCurrentDomain()
        return true
    }

    /** 根据开关和有效值切换统一根地址；关闭时恢复官方域名。 */
    private fun applyCurrentDomain() {
        val state = _uiState.value
        Utils.baseUrl = if (state.customEnabled && isValidDomain(state.customDomain)) {
            state.customDomain
        } else {
            DEFAULT_BASE_URL
        }
    }
}

/** 避免路径、查询和空主机混入站点根地址。 */
private fun isValidDomain(value: String): Boolean {
    val remainder = when {
        value.startsWith("https://") -> value.removePrefix("https://")
        value.startsWith("http://") -> value.removePrefix("http://")
        else -> return false
    }
    return remainder.isNotBlank() && '/' !in remainder && '?' !in remainder && '#' !in remainder
}

private const val DEFAULT_BASE_URL = "https://www.uotan.cn"

/** 应用启动时恢复域名偏好，确保首次请求前 Utils 已使用正确根地址。 */
fun restoreConfiguredDomain(storage: SettingStorage = SettingStorage()) {
    val customEnabled = storage.getBoolean(
        key = SettingKey.DOMAIN_CUSTOM_ENABLED,
        defaultValue = false,
    )
    val customDomain = storage.getString(
        key = SettingKey.DOMAIN_CUSTOM_VALUE,
        defaultValue = "",
    ).trim().trimEnd('/')
    Utils.baseUrl = if (customEnabled && isValidDomain(customDomain)) {
        customDomain
    } else {
        DEFAULT_BASE_URL
    }
}
