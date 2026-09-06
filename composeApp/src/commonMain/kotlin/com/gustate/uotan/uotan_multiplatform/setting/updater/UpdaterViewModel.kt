package com.gustate.uotan.uotan_multiplatform.setting.updater

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.AppBuildInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 更新页单向状态；元数据加载、版本比较和错误均由 ViewModel 管理。 */
data class UpdaterUiState(
    val isLoading: Boolean = false,
    val currentVersionName: String? = null,
    val currentVersionCode: Long? = null,
    val metadata: UpdateMetadata? = null,
    val hasNewVersion: Boolean = false,
    val error: String? = null,
)

/** 将平台构建元数据与远端 update.json 合并为可渲染状态。 */
class UpdaterViewModel(
    private val buildInfo: AppBuildInfo,
    private val repository: UpdateRepository = UpdateRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        UpdaterUiState(
            currentVersionName = buildInfo.versionName,
            currentVersionCode = buildInfo.versionCode?.toLongOrNull(),
        ),
    )
    val uiState = _uiState.asStateFlow()

    init {
        refresh()
    }

    /** 防止重复检查；版本号缺失时仍展示元数据，但不误报存在新版本。 */
    fun refresh() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.fetchMetadata() }
                .onSuccess { metadata ->
                    val currentCode = buildInfo.versionCode?.toLongOrNull()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            metadata = metadata,
                            hasNewVersion = currentCode != null && currentCode < metadata.latestVersionCode,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Unable to check for updates",
                        )
                    }
                }
        }
    }
}
