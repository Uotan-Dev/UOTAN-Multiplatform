# UOTAN-Multiplatform Dialog 与错误呈现架构

> 本文记录 UOTAN-Multiplatform 当前 Dialog/Haze 配置问题，并给出页面弹窗、全局错误与 `UiState` 的职责划分建议。

## 1. Haze Dialog 的正确层级

### 1.1 目标

需要实现三层视觉关系：

1. 页面作为最底层背景；
2. Dialog 或 BottomSheet 主体模糊页面；
3. Dialog 顶栏同时模糊页面背景和 Dialog 主体内容。

推荐只使用一个共享的 `HazeState`，通过 `zIndex` 表达来源层级：

```text
页面背景            hazeSource(zIndex = 0f)
    ↓
Dialog/Sheet 主体   hazeSource(zIndex = 1f) + hazeBlur(Sources)
    ↓
Dialog 顶栏         hazeSource(zIndex = 2f) + hazeBlur(Sources)
```

Haze 2.0 允许同一节点既消费较低来源，又成为更高效果的来源：

```kotlin
Modifier
    .hazeSource(state = hazeState, zIndex = 1f)
    .hazeBlur(
        input = HazeInput.Sources(state = hazeState),
        style = uotanBlurStyles.sheetBlurStyle()
    )
```

默认的 `Behind` 选择只消费更低层的 Source，因此不会递归捕获自己。

### 1.2 页面只注册一次基础 Source

当前 `NavigateHost.kt` 中，`NavHost` 和传给页面的 `pageModifier` 都注册了同一个 `hazeState`，会形成范围近似的重复 Source。

推荐只保留一处基础 Source，并显式指定 `zIndex = 0f`：

```kotlin
val pageModifier = Modifier
    .fillMaxSize()
    .background(uotanColors.background)
    .statusBarsPadding()

NavHost(
    navController = navController,
    startDestination = startDestination.route,
    modifier = Modifier
        .fillMaxSize()
        .background(uotanColors.background)
        .hazeSource(
            state = hazeState,
            zIndex = 0f
        )
) {
    // destinations
}
```

不要让 `NavHost` 和页面根节点重复捕获相同内容。

### 1.3 Dialog/Sheet 主体与顶栏

```kotlin
Box(
    modifier = Modifier
        .fillMaxSize()
        .clip(
            ContinuousRoundedRectangle(
                topStart = 36.dp,
                topEnd = 36.dp
            )
        )
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .hazeSource(
                state = hazeState,
                zIndex = 1f
            )
            .hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = uotanBlurStyles.sheetBlurStyle()
            ),
        contentPadding = PaddingValues(top = 81.6.dp)
    ) {
        // Dialog content
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .hazeSource(
                state = hazeState,
                zIndex = 2f
            )
            .hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = uotanBlurStyles.topBarBlurStyle()
            )
    ) {
        // Dialog top bar
    }
}
```

顶栏与主体必须是重叠的兄弟层，而不是把两个 `hazeBlur` 简单嵌套起来。

### 1.4 当前实现中需要修正的细节

- 项目依赖是 Haze `2.0.0-beta01`，此前参考的文档是 `2.0.0-beta02`，版本应先统一。
- `TfaProviderDialog` 应根据 `showProviderDialog` 决定是否进入组合，而不是始终创建 `ModalBottomSheet`。
- 不应把整个 Dialog 的 `modifier` 重复传给每个 `RichOption`。
- `HomePage.kt` 创建了 `sheetHazeState`，但顶栏仍消费外部 `hazeState`；两个状态没有构成预期的捕获链。
- `BaseDialog` 当前只包含一个模糊卡片层，只能模糊页面。如果还需要内部顶栏模糊 Dialog 内容，就要将主体与顶栏拆成两个重叠层。

---

## 2. 所有 Dialog 都应该放进页面 `UiState` 吗？

不应该。

问题不在于 `UiState` 字段数量本身，而在于状态的**归属和语义**。将每个弹窗都写成：

```kotlin
val showXxxDialog: Boolean
val errorDialog: ErrorDialogState?
val showConfirmDialog: Boolean
val showProviderDialog: Boolean
```

短期直接，长期会出现：

- 页面状态被大量临时 UI 开关淹没；
- 通用错误弹窗在每个页面重复实现；
- ViewModel 开始直接描述具体控件，而不是描述业务状态；
- 相互排斥的多个 Boolean 可能同时为 `true`；
- 页面切换后，一次性弹窗可能重复出现或残留；
- 每个 ViewModel 都需要重复写显示、关闭和清理逻辑。

但这不意味着 Dialog 一律不能属于 `UiState`。判断标准应是：

> 这个 Dialog 是页面业务状态的可视化，还是一次性的 UI 呈现请求？

## 3. 四类 UI 情况应分开处理

### 3.1 页面业务弹窗：属于页面状态

如果弹窗本身代表当前业务流程的一部分，应由页面状态持有。

例如：

- 两步验证方式选择；
- 发帖前选择版块；
- 编辑资料中的头像裁剪；
- 删除帖子前，页面必须等待用户确认；
- 表单中存在未保存修改，离开前需要确认。

这里推荐用一个互斥的密封类型，而不是多个 Boolean：

```kotlin
sealed interface LoginOverlay {
    data object ProviderPicker : LoginOverlay
    data class ConfirmAccountSwitch(
        val accountName: String
    ) : LoginOverlay
}

data class LoginUiState(
    val loading: Boolean = false,
    val twoFactor: TwoFactorInfo? = null,
    val tfaProvider: String? = null,
    val overlay: LoginOverlay? = null
)
```

它表达的是“登录页面当前处于哪一种覆盖层状态”，而不只是“某个控件是否显示”。

优点：

- 弹窗与业务状态一致；
- 不会出现多个 Boolean 同时为 `true`；
- 重组和配置变化后仍可恢复；
- ViewModel 测试可以直接断言业务状态。

### 3.2 页面内容错误：仍属于页面状态，但不一定是 Dialog

例如：

- 首页首次加载失败；
- 帖子详情不存在；
- 评论列表加载失败；
- 表单字段格式错误；
- 登录密码错误。

这些错误影响页面内容或用户当前操作，应成为页面可渲染状态：

```kotlin
sealed interface ContentState<out T> {
    data object Loading : ContentState<Nothing>
    data class Success<T>(val data: T) : ContentState<T>
    data class Failure(
        val message: UiText,
        val retryable: Boolean
    ) : ContentState<Nothing>
}
```

但“属于 UiState”不等于“必须弹 Dialog”：

- 字段错误：输入框下方内联显示；
- 首屏加载失败：页面错误态 + 重试按钮；
- 分页失败：列表底部错误项；
- 用户可继续操作的短暂失败：Snackbar；
- 必须阻止流程且需要确认：Dialog。

错误类型决定呈现方式，不应由“发生了异常”直接推导为 Dialog。

### 3.3 通用、短暂的消息：交给 App 级消息 Host

例如：

- 网络暂时不可用；
- 复制成功；
- 点赞失败；
- 保存成功；
- 请求超时，但页面仍可继续操作。

这些不应污染每个页面的 `UiState`，可以由 App 根节点统一承载：

```kotlin
sealed interface UiMessage {
    data class Snackbar(
        val text: UiText,
        val action: UiText? = null
    ) : UiMessage

    data class Alert(
        val title: UiText,
        val message: UiText,
        val confirmText: UiText
    ) : UiMessage
}
```

```kotlin
interface UiMessageDispatcher {
    fun dispatch(message: UiMessage)
}
```

`App()` 中只放一个 `UiMessageHost`：

```kotlin
Box {
    NavigateHost(...)

    UiMessageHost(
        hostState = uiMessageHostState,
        hazeState = hazeState
    )
}
```

业务 ViewModel 只发送通用消息请求，不需要每个页面都复制一个 `errorDialog` 字段和 `BaseDialog`。

UOTAN 现有 `SnackbarManager` 已经是这一思路的雏形，可以扩展成统一的 `UiMessageHost`，但不建议让所有业务代码永久直接依赖一个全局单例。更稳妥的方向是通过接口注入 dispatcher，便于测试和替换。

### 3.4 App 级阻断错误：交给 App 状态或顶层协调器

例如：

- 登录会话失效，需要重新登录；
- App 版本过低，必须升级；
- 服务维护，主要功能不可使用；
- 用户被封禁；
- 全局数据损坏，需要重新初始化。

这些不是某个页面的错误，也不应由当前页面决定如何处理。应交给 App 级状态：

```kotlin
sealed interface AppOverlay {
    data object SessionExpired : AppOverlay
    data class ForceUpgrade(val url: String) : AppOverlay
    data class ServiceUnavailable(val message: UiText) : AppOverlay
}

data class AppUiState(
    val overlay: AppOverlay? = null
)
```

由根节点统一显示全局 Dialog、跳转登录页或阻止交互。

---

## 4. 推荐给 UOTAN 的分层

```text
Domain/Data
    │
    ├─ 可预期业务结果 ─────→ Screen UiState
    │                         ├─ inline error
    │                         ├─ content failure
    │                         └─ screen overlay
    │
    ├─ 短暂、通用反馈 ─────→ UiMessageDispatcher
    │                         ├─ Snackbar
    │                         └─ generic alert
    │
    └─ App 级阻断事件 ─────→ AppCoordinator / AppUiState
                              ├─ session expired
                              ├─ force upgrade
                              └─ service unavailable
```

对应关系：

| 情况 | 状态归属 | 推荐呈现 |
|---|---|---|
| 密码错误 | `LoginUiState` | 输入框内联错误 |
| 两步验证方式选择 | `LoginUiState.overlay` | 页面业务 Sheet |
| 登录接口超时 | `UiMessageDispatcher` 或登录页面错误态 | Snackbar；必要时重试 |
| 登录失败且必须阅读服务端说明 | 页面 overlay 或通用 Alert | Dialog |
| 复制成功 | `UiMessageDispatcher` | Snackbar/Toast |
| 首页首次加载失败 | `HomeUiState` | 整页错误态 |
| 分页加载失败 | 列表状态 | 列表底部重试 |
| Token 全局失效 | `AppUiState` | 全局提示并导航至登录 |
| 强制升级 | `AppUiState` | 不可取消的全局 Dialog/页面 |

## 5. 一次性 Effect 与状态的边界

UOTAN 当前已经有：

```kotlin
MutableStateFlow<LoginUiState>
MutableSharedFlow<LoginEffect>
```

这是可用的基础，但要避免把所有 Dialog 都改成裸 `SharedFlow` Effect。

### 适合 Effect 的内容

- 导航；
- 请求系统权限面板；
- 打开浏览器；
- 调用分享面板；
- 滚动、聚焦等命令式 UI 操作；
- 无需恢复、丢失也不会破坏业务一致性的短暂提示。

### 不适合仅用 Effect 的内容

- 用户必须作答的确认框；
- 丢失后业务流程无法继续的弹窗；
- 页面恢复后仍应显示的业务 Sheet；
- 表示“当前正在等待用户选择”的状态。

原因是无重放的 `SharedFlow` 在没有收集者时可能丢失事件。若用户旋转屏幕、切到后台或页面正好重建，关键 Dialog 请求可能消失。

因此推荐：

> 导航与外部动作使用 Effect；可恢复的业务覆盖层使用 State；通用短暂反馈使用 App 级消息 Host。

## 6. 全局 Dialog Host 是否可行？

可行，但只适合**通用 Alert**，不适合承包全部业务 Dialog。

可以提供类似以下 API：

```kotlin
interface AlertController {
    suspend fun show(request: AlertRequest): AlertResult
}
```

```kotlin
data class AlertRequest(
    val title: UiText,
    val message: UiText,
    val confirmText: UiText,
    val dismissText: UiText? = null
)
```

根节点串行消费请求并显示统一 `BaseDialog`。这种方式能避免每页重复 `errorDialog`，也适合需要等待确认结果的通用提醒。

但必须处理：

- 多个请求的排队策略；
- 页面销毁后未完成请求的取消；
- 导航后旧页面弹窗是否仍有效；
- App 进入后台时是否保留；
- 不要把 Composable、NavController 或任意回调塞进请求模型；
- 不要让网络层直接决定显示 Dialog。

所以建议采用混合方案：

```text
业务专属 Dialog  → 页面 UiState.overlay
通用 Alert       → App 级 AlertHost
普通错误反馈      → SnackbarHost
App 阻断错误      → AppUiState / AppCoordinator
```

## 7. 对当前登录代码的具体建议

当前 `LoginUiState`：

```kotlin
data class LoginUiState(
    val loading: Boolean = false,
    val twoFactor: TwoFactorInfo? = null,
    val tfaProvider: String? = null,
    val showProviderDialog: Boolean = false,
    val errorDialog: ErrorDialogState? = null
)
```

建议改为：

```kotlin
data class LoginUiState(
    val loading: Boolean = false,
    val accountError: UiText? = null,
    val passwordError: UiText? = null,
    val twoFactor: TwoFactorInfo? = null,
    val tfaProvider: String? = null,
    val overlay: LoginOverlay? = null
)

sealed interface LoginOverlay {
    data object ProviderPicker : LoginOverlay
}
```

处理原则：

- `ProviderPicker` 是登录业务流程的一部分，保留在页面状态中；
- 密码错误等可预期业务失败，改为表单内联错误；
- 网络异常等通用临时错误，发送到 `UiMessageDispatcher`；
- 服务端返回必须阅读且会阻断登录的说明，才使用通用 AlertHost 或页面专属 overlay；
- 登录成功导航继续使用 `LoginEffect`。

当前还有两个需要避免的问题：

1. `HandleLoginUiState()` 在 Composable 组合过程中直接调用 `SnackbarManager.show("加载中")`，重组可能重复发送消息；加载状态应直接渲染 Loading UI，或在 `LaunchedEffect` 中响应变化。
2. `errorDialog` 当前没有完整、明确的关闭后清理链路；如果保留状态型 Dialog，关闭操作必须将对应状态置空。

## 8. 最终原则

不要问“Dialog 要不要放进 `UiState`”，而应依次问：

1. 它是否代表页面当前业务状态？
2. 用户不处理它，业务能否继续？
3. 页面重建后，它是否仍应存在？
4. 它是否跨页面、属于整个 App？
5. 它是否只是一次短暂反馈？

然后按以下规则落位：

```text
需要恢复的页面业务状态      → Screen UiState
页面内容/表单错误            → Screen UiState，优先内联显示
短暂通用反馈                 → App-level Message Host
跨页面、阻断 App 的状态      → AppUiState / AppCoordinator
导航和系统命令               → Effect
```

`UiState` 肥大不是因为字段多，而是因为把不属于该页面、不同生命周期、不同语义的东西都放进了同一个数据类。真正的解决方案不是彻底抛弃状态，而是建立清晰的状态归属。
