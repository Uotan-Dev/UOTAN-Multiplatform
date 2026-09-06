package com.gustate.uotan.uotan_multiplatform.user.model

/** 个人页整体状态；缓存内容可与网络刷新状态同时存在。 */
data class MineUiState(
    val loginState: MineLoginState = MineLoginState.Checking,
    val profile: Mine? = null,
    val threads: List<MineThread> = emptyList(),
    val resourceCount: Int? = null,
    val clockInStats: ClockInStats? = null,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isClockingIn: Boolean = false,
    val hasMoreThreads: Boolean = false,
    val profileError: String? = null,
    val threadsError: String? = null,
    val clockInError: String? = null,
)

/** 将登录检查、未登录与已登录显式区分，避免启动阶段误闪游客页。 */
sealed interface MineLoginState {
    data object Checking : MineLoginState
    data object Guest : MineLoginState
    data class Authenticated(val userId: Int) : MineLoginState
}

/** 页面交互意图只描述用户动作，网络细节留在 ViewModel。 */
sealed interface MineIntent {
    data object Refresh : MineIntent
    data object Retry : MineIntent
    data object LoadMore : MineIntent
    data object ClockIn : MineIntent
}

/** 一次性反馈不放进持久 UiState，避免重组后重复提示。 */
sealed interface MineEffect {
    data object ClockInSucceeded : MineEffect
    data class ShowMessage(val message: String) : MineEffect
}
