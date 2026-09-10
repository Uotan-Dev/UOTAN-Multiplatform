package com.gustate.uotan.uotan_multiplatform.resource.publish

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.resource.data.PublishResourceRequest
import com.gustate.uotan.uotan_multiplatform.resource.data.PublishResourceType
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceAttachmentConfig
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceFeatureRepository
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import com.gustate.uotan.uotan_multiplatform.resource.data.UploadedResourceAttachment
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 动态发布表单状态；类型选项与附件能力均在选定分类后由服务端返回。 */
data class ResourcePublishUiState(
    val categoryId: String = "",
    val title: String = "",
    val tagLine: String = "",
    val description: String = "",
    val versionString: String = "",
    val selectedType: PublishResourceType? = null,
    val config: ResourceAttachmentConfig? = null,
    val isLoadingConfig: Boolean = false,
    val configError: String? = null,
    val externalDownloadUrl: String = "",
    val externalPurchaseUrl: String = "",
    val price: String = "",
    val currency: String = "",
    val externalUrl: String = "",
    val supportUrl: String = "",
    val tags: String = "",
    val descriptionAttachmentKey: String = "",
    val descriptionFiles: List<UploadedResourceAttachment> = emptyList(),
    val versionAttachmentKey: String = "",
    val versionFiles: List<UploadedResourceAttachment> = emptyList(),
    val isUploading: Boolean = false,
    val uploadError: String? = null,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
)

sealed interface ResourcePublishEffect {
    data class Published(val resourceId: Long, val state: String) : ResourcePublishEffect
    data object RequireLogin : ResourcePublishEffect
}

/** 发布 ViewModel 负责真实分类能力、附件 Key 生命周期、校验和并发保护。 */
class ResourcePublishViewModel(
    private val repository: ResourceFeatureRepository = ResourceFeatureRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResourcePublishUiState())
    val uiState = _uiState.asStateFlow()
    private val _effects = Channel<ResourcePublishEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun updateCategoryId(value: String) = _uiState.update { it.copy(categoryId = value.filter(Char::isDigit), config = null, selectedType = null, configError = null) }
    fun updateTitle(value: String) = update { it.copy(title = value) }
    fun updateTagLine(value: String) = update { it.copy(tagLine = value) }
    fun updateDescription(value: String) = update { it.copy(description = value) }
    fun updateVersion(value: String) = update { it.copy(versionString = value) }
    fun updateExternalDownloadUrl(value: String) = update { it.copy(externalDownloadUrl = value) }
    fun updateExternalPurchaseUrl(value: String) = update { it.copy(externalPurchaseUrl = value) }
    fun updatePrice(value: String) = update { it.copy(price = value) }
    fun updateCurrency(value: String) = update { it.copy(currency = value) }
    fun updateExternalUrl(value: String) = update { it.copy(externalUrl = value) }
    fun updateSupportUrl(value: String) = update { it.copy(supportUrl = value) }
    fun updateTags(value: String) = update { it.copy(tags = value) }

    /** 分类 ID 明确后向服务端读取真实类型，不从列表类型或旧客户端猜测。 */
    fun loadCategoryConfig() {
        val categoryId = _uiState.value.categoryId.toLongOrNull()
        if (categoryId == null || _uiState.value.isLoadingConfig) {
            if (categoryId == null) _uiState.update { it.copy(configError = "请输入有效分类 ID") }
            return
        }
        viewModelScope.launch {
            if (currentUserId()?.let { it > 0 } != true) {
                _effects.send(ResourcePublishEffect.RequireLogin)
                return@launch
            }
            _uiState.update { it.copy(isLoadingConfig = true, configError = null) }
            runCatching { repository.attachmentConfig(categoryId) }
                .onSuccess { config ->
                    val types = config.allowedTypes.mapNotNull(PublishResourceType::fromApiValue)
                    _uiState.update { it.copy(config = config, selectedType = types.firstOrNull(), isLoadingConfig = false) }
                }
                .onFailure { error -> _uiState.update { it.copy(isLoadingConfig = false, configError = error.message ?: "分类配置加载失败") } }
        }
    }

    /** 只能选服务端 allowedTypes 中出现的类型，切换后清除无关字段错误。 */
    fun selectType(type: PublishResourceType) {
        if (_uiState.value.config?.allowedTypes?.contains(type.apiValue) == true) {
            _uiState.update { it.copy(selectedType = type, submitError = null) }
        }
    }

    /** 说明附件使用 resource_update 上下文，与版本文件 Key 严格分离。 */
    fun uploadDescriptionFile(upload: ResourceUpload) {
        val state = _uiState.value
        val categoryId = state.config?.categoryId ?: return
        if (state.isUploading || state.config.attachments.description.allowed.not()) return
        uploadFile(
            upload = upload,
            kind = "description",
            currentKey = state.descriptionAttachmentKey,
            onUploaded = { key, attachment ->
                _uiState.update {
                    it.copy(
                        descriptionAttachmentKey = key,
                        descriptionFiles = it.descriptionFiles + attachment,
                        isUploading = false,
                    )
                }
            },
        )
    }

    /** 首个本地文件创建 version Key，后续文件复用同一 Key 追加。 */
    fun uploadVersionFile(upload: ResourceUpload) {
        val state = _uiState.value
        val categoryId = state.config?.categoryId ?: return
        if (state.isUploading || state.config.attachments.version.allowed.not()) return
        uploadFile(
            upload = upload,
            kind = "version",
            currentKey = state.versionAttachmentKey,
            onUploaded = { key, attachment ->
                _uiState.update {
                    it.copy(
                        versionAttachmentKey = key,
                        versionFiles = it.versionFiles + attachment,
                        isUploading = false,
                    )
                }
            },
        )
    }

    /** 两类附件共享上传编排，但由 kind 和各自 Key 保持后端上下文隔离。 */
    private fun uploadFile(
        upload: ResourceUpload,
        kind: String,
        currentKey: String,
        onUploaded: (String, UploadedResourceAttachment) -> Unit,
    ) {
        val categoryId = _uiState.value.config?.categoryId ?: return
        _uiState.update { it.copy(isUploading = true, uploadError = null) }
        viewModelScope.launch {
            runCatching {
                if (currentKey.isBlank()) {
                    val key = repository.createAttachmentKey(categoryId, kind, upload)
                    key.attachmentId?.let {
                        key.attachmentKey to UploadedResourceAttachment(key.attachmentKey, it, upload.fileName, upload.bytes.size.toLong())
                    } ?: error("附件上传未返回 attachmentId")
                } else {
                    currentKey to repository.uploadAttachment(currentKey, upload)
                }
            }.onSuccess { (key, attachment) ->
                onUploaded(key, attachment)
            }.onFailure { error -> _uiState.update { it.copy(isUploading = false, uploadError = error.message ?: "附件上传失败") } }
        }
    }

    /** 校验动态条件后提交，isSubmitting 在协程启动前参与同步防重。 */
    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val categoryId = state.config?.categoryId
        val type = state.selectedType
        val error = when {
            categoryId == null -> "请先加载分类配置"
            type == null -> "此分类没有可发布的资源类型"
            state.title.isBlank() || state.tagLine.isBlank() || state.description.isBlank() -> "请填写标题、简介和说明"
            type == PublishResourceType.LOCAL_DOWNLOAD && state.versionAttachmentKey.isBlank() -> "本地下载资源必须上传文件"
            type == PublishResourceType.EXTERNAL_DOWNLOAD && !state.externalDownloadUrl.isHttpUrl() -> "请输入有效下载地址"
            type == PublishResourceType.EXTERNAL_PURCHASE && (!state.externalPurchaseUrl.isHttpUrl() || state.price.toDoubleOrNull() == null || state.price.toDouble() < 0 || state.currency.isBlank()) -> "请填写有效购买地址、非负价格和货币"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(submitError = error) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            runCatching {
                repository.publish(
                    PublishResourceRequest(
                        categoryId = checkNotNull(categoryId), title = state.title.trim(), tagLine = state.tagLine.trim(),
                        description = state.description.trim(), resourceType = checkNotNull(type).apiValue,
                        versionString = state.versionString.trim(), tags = state.tags.split(',').map(String::trim).filter(String::isNotEmpty),
                        externalUrl = state.externalUrl.trim(), supportUrl = state.supportUrl.trim(),
                        externalDownloadUrl = state.externalDownloadUrl.trim(), externalPurchaseUrl = state.externalPurchaseUrl.trim(),
                        price = state.price.toDoubleOrNull() ?: 0.0, currency = state.currency.trim(),
                        descriptionAttachmentKey = state.descriptionAttachmentKey,
                        versionAttachmentKey = state.versionAttachmentKey,
                    ),
                )
            }.onSuccess { result -> _effects.send(ResourcePublishEffect.Published(result.resource.resourceId, result.state)) }
                .onFailure { throwable -> _uiState.update { it.copy(isSubmitting = false, submitError = throwable.message ?: "资源发布失败") } }
        }
    }

    private fun update(transform: (ResourcePublishUiState) -> ResourcePublishUiState) = _uiState.update { transform(it).copy(submitError = null) }
    private fun String.isHttpUrl() = startsWith("https://", true) || startsWith("http://", true)
}
