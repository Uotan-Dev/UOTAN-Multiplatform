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

    /** 分发详情页交互意图，并将网络动作交给对应的协程处理函数。 */
    fun onIntent(intent: ThreadDetailIntent) {
        when (intent) {
            ThreadDetailIntent.Retry -> load(refresh = _uiState.value.posts.isEmpty())
            ThreadDetailIntent.LoadMore -> load(refresh = false)
            is ThreadDetailIntent.UpdateReply -> _uiState.update { it.copy(reply = intent.value, error = null) }
            ThreadDetailIntent.Reply -> reply()
            is ThreadDetailIntent.Like -> react(intent.postId, intent.unlike)
            ThreadDetailIntent.ToggleBookmark -> toggleBookmark()
            is ThreadDetailIntent.TogglePostBookmark -> togglePostBookmark(intent.postId)
            ThreadDetailIntent.ToggleAuthorFollow -> toggleAuthorFollow()
            is ThreadDetailIntent.Report -> report(intent.postId, intent.message)
            is ThreadDetailIntent.Upload -> upload(intent.upload)
        }
    }

    /** 加载主题首屏或下一页回复，刷新时替换已有列表。 */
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
                            isBookmarked = data.thread.isBookmarked,
                            isAuthorFollowed = data.thread.authorFollowed,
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

    /** 切换主题首帖的收藏状态。 */
    private fun toggleBookmark() {
        val state = _uiState.value
        val firstPost = state.posts.minByOrNull(ThreadPost::position) ?: return
        if (state.isUpdatingBookmark) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingBookmark = true, error = null) }
            runCatching {
                repository.bookmark(firstPost.postId, remove = state.isBookmarked)
            }.fold(
                onSuccess = { result ->
                    _uiState.update {
                        it.copy(
                            isBookmarked = result.bookmarked,
                            thread = it.thread?.copy(isBookmarked = result.bookmarked),
                            isUpdatingBookmark = false,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isUpdatingBookmark = false, error = error.displayMessage()) }
                },
            )
        }
    }

    /** 切换指定回复的收藏状态，并同步主题首帖状态。 */
    private fun togglePostBookmark(postId: Long) {
        val post = _uiState.value.posts.firstOrNull { it.postId == postId } ?: return
        if (postId in _uiState.value.bookmarkingPostIds) return
        _uiState.update { it.copy(bookmarkingPostIds = it.bookmarkingPostIds + postId, error = null) }
        viewModelScope.launch {
            runCatching { repository.bookmark(postId, remove = post.isBookmarked) }.fold(
                onSuccess = { result ->
                    _uiState.update { state ->
                        state.copy(
                            posts = state.posts.map {
                                if (it.postId == result.postId) it.copy(isBookmarked = result.bookmarked) else it
                            },
                            isBookmarked = if (state.posts.minByOrNull(ThreadPost::position)?.postId == result.postId) {
                                result.bookmarked
                            } else state.isBookmarked,
                            thread = if (state.posts.minByOrNull(ThreadPost::position)?.postId == result.postId) {
                                state.thread?.copy(isBookmarked = result.bookmarked)
                            } else state.thread,
                            bookmarkingPostIds = state.bookmarkingPostIds - postId,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            bookmarkingPostIds = it.bookmarkingPostIds - postId,
                            error = error.displayMessage(),
                        )
                    }
                },
            )
        }
    }

    /** 切换主题作者的关注状态。 */
    private fun toggleAuthorFollow() {
        val state = _uiState.value
        val authorId = state.thread?.userId ?: return
        if (state.isUpdatingFollow) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingFollow = true, error = null) }
            runCatching { repository.follow(authorId, follow = !state.isAuthorFollowed) }.fold(
                onSuccess = { result ->
                    _uiState.update {
                        it.copy(
                            isAuthorFollowed = result.following,
                            thread = it.thread?.copy(authorFollowed = result.following),
                            isUpdatingFollow = false,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isUpdatingFollow = false, error = error.displayMessage()) }
                },
            )
        }
    }

    /** 提交帖子举报并将服务端错误保留在详情状态中。 */
    private fun report(postId: Long, message: String) {
        if (message.isBlank() || _uiState.value.isReporting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isReporting = true, error = null) }
            runCatching { repository.report(postId, message.trim()) }.fold(
                onSuccess = {
                    _uiState.update { it.copy(isReporting = false, error = "举报已提交") }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isReporting = false, error = error.displayMessage()) }
                },
            )
        }
    }

    /** 提交当前回复草稿，并在成功后把新帖子插入列表。 */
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

    /** 切换指定帖子的点赞状态，避免同一帖子并发提交。 */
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

    /** 上传回复附件；首次上传创建 attachment key，后续上传复用该 key。 */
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

/** 将异常转换为可直接展示给用户的中文错误信息。 */
private fun Throwable.displayMessage() = message?.takeIf(String::isNotBlank) ?: "网络请求失败"
