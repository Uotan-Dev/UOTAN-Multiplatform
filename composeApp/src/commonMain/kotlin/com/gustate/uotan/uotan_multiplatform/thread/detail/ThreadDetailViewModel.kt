package com.gustate.uotan.uotan_multiplatform.thread.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 主题详情状态持有者；分页、回复、点赞和上传互相隔离并保留已加载帖子。 */
class ThreadDetailViewModel(
    threadId: Long,
    private val repository: ThreadRepository = ThreadRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(ThreadDetailUiState(threadId = threadId))
    val uiState = _uiState.asStateFlow()
    private var nextPage = 1
    private val reacting = mutableSetOf<Long>()

    init { load(refresh = true) }

    fun onIntent(intent: ThreadDetailIntent) {
        when (intent) {
            ThreadDetailIntent.Retry -> load(refresh = _uiState.value.posts.isEmpty())
            ThreadDetailIntent.LoadMore -> load(refresh = false)
            is ThreadDetailIntent.UpdateReply -> _uiState.update { it.copy(reply = intent.value, error = null) }
            ThreadDetailIntent.Reply -> reply()
            is ThreadDetailIntent.Like -> react(intent.postId, intent.unlike)
            is ThreadDetailIntent.Upload -> upload(intent.upload)
        }
    }

    private fun load(refresh: Boolean) {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || (!refresh && !state.hasMore)) return
        val page = if (refresh) 1 else nextPage
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = refresh, isLoadingMore = !refresh, error = null) }
            runCatching {
                if (refresh) repository.detail(state.threadId, page) else repository.posts(state.threadId, page)
            }.fold(
                onSuccess = { data ->
                    nextPage = data.page.currentPage + 1
                    _uiState.update {
                        it.copy(
                            thread = data.thread,
                            posts = (if (refresh) data.posts else it.posts + data.posts)
                                .distinctBy(ThreadPost::postId)
                                .sortedBy(ThreadPost::position),
                            hasMore = data.page.hasMore,
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, isLoadingMore = false, error = error.displayMessage()) }
                },
            )
        }
    }

    private fun reply() {
        val state = _uiState.value
        val message = state.reply.trim()
        if (message.isEmpty() || state.isReplying) {
            if (message.isEmpty()) _uiState.update { it.copy(error = "回复内容不能为空") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isReplying = true, error = null) }
            runCatching { repository.reply(state.threadId, message, state.attachmentKey) }.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            thread = it.thread?.let { thread ->
                                if (data.state == "visible" && it.posts.none { post -> post.postId == data.post.postId }) {
                                    thread.copy(replyCount = thread.replyCount + 1)
                                } else {
                                    thread
                                }
                            },
                            posts = (it.posts + data.post)
                                .distinctBy(ThreadPost::postId)
                                .sortedBy(ThreadPost::position),
                            reply = "",
                            attachmentKey = "",
                            uploadedFiles = emptyList(),
                            isReplying = false,
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isReplying = false, error = error.displayMessage()) } },
            )
        }
    }

    private fun react(postId: Long, unlike: Boolean) {
        if (!reacting.add(postId)) return
        viewModelScope.launch {
            try {
                runCatching { repository.react(postId, unlike) }.fold(
                    onSuccess = { reaction ->
                        _uiState.update { state ->
                            state.copy(
                                posts = state.posts.map { post ->
                                    if (post.postId != reaction.postId) post else {
                                        val scoreDelta = when {
                                            reaction.liked && !post.isReactedTo -> 1
                                            !reaction.liked && post.isReactedTo -> -1
                                            else -> 0
                                        }
                                        post.copy(
                                            isReactedTo = reaction.liked,
                                            visitorReactionId = reaction.reactionId,
                                            reactionScore = (post.reactionScore + scoreDelta).coerceAtLeast(0),
                                        )
                                    }
                                },
                            )
                        }
                    },
                    onFailure = { error -> _uiState.update { it.copy(error = error.displayMessage()) } },
                )
            } finally {
                reacting.remove(postId)
            }
        }
    }

    private fun upload(upload: com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload) {
        val state = _uiState.value
        if (state.isUploading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, error = null) }
            runCatching {
                if (state.attachmentKey.isBlank()) repository.createReplyAttachmentKey(state.threadId, upload)
                else repository.uploadAttachment(state.attachmentKey, upload)
            }.fold(
                onSuccess = { result ->
                    when (result) {
                        is ThreadAttachmentKeyData -> _uiState.update {
                            it.copy(
                                attachmentKey = result.attachmentKey,
                                uploadedFiles = it.uploadedFiles + listOfNotNull(result.attachment?.filename),
                                isUploading = false,
                            )
                        }
                        is ThreadUploadData -> _uiState.update {
                            it.copy(uploadedFiles = it.uploadedFiles + result.attachment.filename, isUploading = false)
                        }
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isUploading = false, error = error.displayMessage()) } },
            )
        }
    }
}

private fun Throwable.displayMessage() = message?.takeIf(String::isNotBlank) ?: "网络请求失败"
