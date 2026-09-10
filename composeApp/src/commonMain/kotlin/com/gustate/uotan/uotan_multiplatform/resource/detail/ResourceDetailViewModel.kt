package com.gustate.uotan.uotan_multiplatform.resource.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceDetail
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceFeatureRepository
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceReview
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** 资源详情、分页评论和评论表单的单向状态。 */
data class ResourceDetailUiState(
    val resource: ResourceDetail? = null,
    val reviews: List<ResourceReview> = emptyList(),
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val isLoadingMore: Boolean = false,
    val reviewsError: String? = null,
    val nextReviewPage: Int? = 1,
    val isLoggedIn: Boolean = false,
    val isReviewEditorVisible: Boolean = false,
    val reviewRating: Int = 5,
    val reviewMessage: String = "",
    val reviewAnonymous: Boolean = false,
    val isSubmittingReview: Boolean = false,
    val reviewSubmitError: String? = null,
)

/** 下载、购买与登录跳转作为一次性页面动作，不在 ViewModel 打开外部地址。 */
sealed interface ResourceDetailEffect {
    data class OpenUrl(val url: String) : ResourceDetailEffect
    data object RequireLogin : ResourceDetailEffect
    data class Message(val text: String) : ResourceDetailEffect
}

/** 资源详情业务：局部评论失败不清空已成功详情，重复请求由状态位保护。 */
class ResourceDetailViewModel(
    private val resourceId: Long,
    private val repository: ResourceFeatureRepository = ResourceFeatureRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResourceDetailUiState())
    val uiState = _uiState.asStateFlow()
    private val _effects = kotlinx.coroutines.channels.Channel<ResourceDetailEffect>(kotlinx.coroutines.channels.Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init { refresh() }

    /** 并行语义上独立的登录状态、详情和首屏评论由同一协程编排，失败边界分别落位。 */
    fun refresh() {
        if (_uiState.value.isLoading && _uiState.value.resource != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null, reviewsError = null) }
            val loggedIn = currentUserId()?.let { it > 0 } == true
            val detailResult = runCatching { repository.detail(resourceId) }
            if (detailResult.isFailure) {
                _uiState.update {
                    it.copy(isLoading = false, isLoggedIn = loggedIn, loadError = detailResult.exceptionOrNull()?.message ?: "资源加载失败")
                }
                return@launch
            }
            _uiState.update { it.copy(resource = detailResult.getOrThrow(), isLoggedIn = loggedIn, isLoading = false) }
            loadReviews(reset = true)
        }
    }

    /** 页码只在成功后推进；追加失败保留已有评论供重试。 */
    fun loadMoreReviews() = loadReviews(reset = false)

    private fun loadReviews(reset: Boolean) {
        val state = _uiState.value
        val page = if (reset) 1 else state.nextReviewPage ?: return
        if (state.isLoadingMore) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, reviewsError = null) }
            runCatching { repository.reviews(resourceId = resourceId, page = page) }
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            reviews = if (reset) result.reviews else (it.reviews + result.reviews).distinctBy(ResourceReview::reviewId),
                            isLoadingMore = false,
                            nextReviewPage = if (result.page.hasMore) page + 1 else null,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoadingMore = false, reviewsError = error.message ?: "评论加载失败") }
                }
        }
    }

    /** 权限由详情 DTO 决定；游客统一产生登录事件。 */
    fun openReviewEditor() {
        val state = _uiState.value
        when {
            !state.isLoggedIn -> viewModelScope.launch { _effects.send(ResourceDetailEffect.RequireLogin) }
            state.resource?.permissions?.canReview != true -> viewModelScope.launch { _effects.send(ResourceDetailEffect.Message("当前不能评论此资源")) }
            else -> _uiState.update { it.copy(isReviewEditorVisible = true, reviewSubmitError = null) }
        }
    }

    fun closeReviewEditor() = _uiState.update { it.copy(isReviewEditorVisible = false, reviewSubmitError = null) }
    fun updateReviewRating(value: Int) = _uiState.update { it.copy(reviewRating = value.coerceIn(1, 5), reviewSubmitError = null) }
    fun updateReviewMessage(value: String) = _uiState.update { it.copy(reviewMessage = value, reviewSubmitError = null) }
    fun updateReviewAnonymous(value: Boolean) = _uiState.update { it.copy(reviewAnonymous = value) }

    /** 评论提交使用即时快照并阻止重复点击，成功后将新评论插入首位。 */
    fun submitReview() {
        val state = _uiState.value
        if (state.isSubmittingReview) return
        if (state.reviewMessage.isBlank()) {
            _uiState.update { it.copy(reviewSubmitError = "请输入评论内容") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingReview = true, reviewSubmitError = null) }
            runCatching {
                repository.review(resourceId, state.reviewRating, state.reviewMessage.trim(), state.reviewAnonymous)
            }.onSuccess { review ->
                _uiState.update {
                    it.copy(
                        reviews = listOf(review) + it.reviews.filterNot { old -> old.reviewId == review.reviewId },
                        isSubmittingReview = false,
                        isReviewEditorVisible = false,
                        reviewMessage = "",
                    )
                }
            }.onFailure { error ->
                _uiState.update { it.copy(isSubmittingReview = false, reviewSubmitError = error.message ?: "评论发布失败") }
            }
        }
    }

    /** 根据后端受保护元数据选择外链、购买或 XFRM 原生下载入口。 */
    fun performPrimaryAction() {
        val resource = _uiState.value.resource ?: return
        viewModelScope.launch {
            if (!_uiState.value.isLoggedIn && !resource.permissions.canDownload) {
                _effects.send(ResourceDetailEffect.RequireLogin)
                return@launch
            }
            val target = resource.download?.externalUrl
                ?: resource.purchase?.externalUrl
                ?: resource.currentVersion?.versionId?.takeIf { resource.permissions.canDownload }?.let {
                    // XFRM ResourceItem::actionDownload 会重新定位当前版本并执行最终权限检查与下载记录。
                    "${resource.url.trimEnd('/')}/download"
                }
            if (target == null) _effects.send(ResourceDetailEffect.Message("当前资源没有可用下载或购买地址"))
            else _effects.send(ResourceDetailEffect.OpenUrl(target))
        }
    }
}
