package com.gustate.uotan.uotan_multiplatform.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.gustate.uotan.uotan_multiplatform.main.section.SectionNode
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 发布页业务状态；网络、草稿和一次性导航均不由 Composable 直接执行。 */
@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModel(
    private val repository: PostRepository = PostRepository(),
    private val draftStorage: PostDraftStorage = PostDraftStorage(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
    nodePager: PostNodePager = PostNodePager { parentId -> repository.nodes(parentId).flow },
) : ViewModel() {
    private val restoredDraft = draftStorage.load()
    private val restoredNode = restoredDraft.nodeId?.let { nodeId ->
        SectionNode(
            nodeId = nodeId,
            parentId = 0,
            title = restoredDraft.nodeTitle.orEmpty(),
            description = "",
            type = restoredDraft.nodeType.orEmpty(),
            displayOrder = 0,
            childCount = 0,
        )
    }
    private val _uiState = MutableStateFlow(
        value = PostUiState(
            title = restoredDraft.title,
            message = restoredDraft.message,
            selectedNode = restoredNode,
        ),
    )
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<PostEffect>(capacity = Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        restoredNode?.let { loadPrefixes(it.nodeId) }
    }

    /** 当前目录变化时取消旧层请求，并以 Paging 3 读取新层。 */
    val nodes = uiState.flatMapLatest { state ->
        nodePager.nodes(parentId = state.nodePath.lastOrNull()?.nodeId ?: 0L)
    }.cachedIn(scope = viewModelScope)

    /** 更新标题并清除对应字段错误，同时保存草稿。 */
    fun updateTitle(title: String) = updateDraft { state ->
        state.copy(title = title, titleError = null, submitError = null)
    }

    /** 更新正文并清除对应字段错误，同时保存草稿。 */
    fun updateMessage(message: String) = updateDraft { state ->
        state.copy(message = message, messageError = null, submitError = null)
    }

    /** 插入 XenForo 已支持的基础 BBCode；不声明后端未提供的附件上传能力。 */
    fun insertMarkup(opening: String, closing: String) = updateDraft { state ->
        val separator = if (state.message.isBlank() || state.message.endsWith('\n')) "" else "\n"
        state.copy(
            message = state.message + separator + opening + closing,
            messageError = null,
            submitError = null,
        )
    }

    /** 打开版块选择器；每次打开从根层开始，避免遗留深层路径造成困惑。 */
    fun openNodeSelector() {
        _uiState.update { state ->
            state.copy(isNodeSelectorVisible = true, nodePath = emptyList(), nodeError = null)
        }
    }

    /** 关闭选择器但保留当前已选版块。 */
    fun closeNodeSelector() {
        _uiState.update { state -> state.copy(isNodeSelectorVisible = false, nodePath = emptyList()) }
    }

    /** 分类节点只进入下一层；论坛节点才可作为真实 nodeId 被选择。 */
    fun selectNode(node: SectionNode) {
        if (node.type.equals(other = "Forum", ignoreCase = true)) {
            updateDraft { state ->
                state.copy(
                    selectedNode = node,
                    isNodeSelectorVisible = false,
                    nodePath = emptyList(),
                    prefixes = emptyList(),
                    selectedPrefixId = 0,
                    attachmentKey = "",
                    uploadedFiles = emptyList(),
                    nodeError = null,
                    submitError = null,
                )
            }
            loadPrefixes(node.nodeId)
        } else if (node.childCount > 0) {
            _uiState.update { state -> state.copy(nodePath = state.nodePath + node) }
        }
    }

    fun selectPrefix(prefixId: Long) {
        _uiState.update { it.copy(selectedPrefixId = prefixId, submitError = null) }
    }

    /** 上传首文件时创建 node_id 精确上下文 Key，后续文件复用同一 Key。 */
    fun uploadAttachment(upload: ResourceUpload) {
        val state = _uiState.value
        val nodeId = state.selectedNode?.nodeId ?: return
        if (state.isUploading) return
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            if (userId == null) {
                _uiState.update { it.copy(submitError = "请先登录后上传附件") }
                return@launch
            }
            _uiState.update { it.copy(isUploading = true, submitError = null) }
            runCatching {
                if (state.attachmentKey.isBlank()) repository.createAttachmentKey(userId, nodeId, upload)
                else repository.uploadAttachment(userId, state.attachmentKey, upload)
            }.fold(
                onSuccess = { result ->
                    when (result) {
                        is PostAttachmentKeyData -> _uiState.update { it.copy(attachmentKey = result.attachmentKey, uploadedFiles = it.uploadedFiles + listOfNotNull(result.attachment?.filename), isUploading = false) }
                        is PostAttachmentData -> _uiState.update { it.copy(uploadedFiles = it.uploadedFiles + result.attachment.filename, isUploading = false) }
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isUploading = false, submitError = error.message ?: "附件上传失败") } },
            )
        }
    }

    /** 返回上一级节点目录；根层返回由页面关闭弹层处理。 */
    fun navigateNodeUp() {
        _uiState.update { state -> state.copy(nodePath = state.nodePath.dropLast(n = 1)) }
    }

    /** 校验旧版最小长度语义后提交；服务端字段错误与网络失败留在表单内。 */
    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting || state.isUploading || state.isLoadingConfig) return
        val titleError = if (state.title.trim().length <= MIN_CONTENT_LENGTH) "标题至少需要 6 个字符" else null
        val messageError = if (state.message.trim().length <= MIN_CONTENT_LENGTH) "正文至少需要 6 个字符" else null
        val nodeError = when {
            state.selectedNode == null -> "请选择版块"
            state.prefixRequired && state.selectedPrefixId == 0L -> "该版块要求选择主题前缀"
            else -> null
        }
        if (titleError != null || messageError != null || nodeError != null) {
            _uiState.update {
                it.copy(titleError = titleError, messageError = messageError, nodeError = nodeError)
            }
            return
        }

        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            if (userId == null) {
                _uiState.update { it.copy(submitError = "请先登录后再发布") }
                return@launch
            }
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            runCatching {
                repository.createThread(
                    userId = userId,
                    nodeId = checkNotNull(state.selectedNode).nodeId,
                    title = state.title.trim(),
                    message = state.message.trim(),
                    prefixId = state.selectedPrefixId,
                    attachmentKey = state.attachmentKey,
                )
            }.onSuccess { result ->
                draftStorage.clear()
                _uiState.update { PostUiState() }
                _effects.send(PostEffect.Published(result.thread.url, result.state))
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitError = error.message ?: "网络请求失败，请稍后重试",
                    )
                }
            }
        }
    }

    private fun loadPrefixes(nodeId: Long) {
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 } ?: return@launch
            _uiState.update { it.copy(isLoadingConfig = true, submitError = null) }
            runCatching { repository.prefixes(userId, nodeId) }.fold(
                onSuccess = { data ->
                    _uiState.update { state ->
                        if (state.selectedNode?.nodeId != nodeId) state else {
                            val prefixes = data.prefixes.filter(ThreadPrefix::isUsable)
                            state.copy(
                                prefixes = prefixes,
                                selectedPrefixId = data.defaultPrefixId.takeIf { id -> prefixes.any { it.prefixId == id } } ?: 0,
                                prefixRequired = data.required,
                                isLoadingConfig = false,
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update { state ->
                        if (state.selectedNode?.nodeId != nodeId) state else {
                            state.copy(isLoadingConfig = false, submitError = error.message ?: "前缀加载失败")
                        }
                    }
                },
            )
        }
    }

    /** 将可恢复字段写入现有跨平台本地存储。 */
    private fun updateDraft(transform: (PostUiState) -> PostUiState) {
        _uiState.update(transform)
        val state = _uiState.value
        draftStorage.save(
            PostDraft(
                title = state.title,
                message = state.message,
                nodeId = state.selectedNode?.nodeId,
                nodeTitle = state.selectedNode?.title,
                nodeType = state.selectedNode?.type,
            ),
        )
    }

    private companion object {
        const val MIN_CONTENT_LENGTH = 5
    }
}
