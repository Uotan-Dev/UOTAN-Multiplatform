package com.gustate.uotan.uotan_multiplatform.setting.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.user.model.AccountSettingsUpdate
import com.gustate.uotan.uotan_multiplatform.user.model.ProfileUpdate
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.Menu
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.MenuOption
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.RichOption
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack

/** 编辑资料和账户偏好；沿用 ThemeScreen 的顶栏、分组与既有 Option 组件。 */
@Composable
fun AccountScreen(
    navBackStack: UotanNavBackStack,
    viewModel: AccountViewModel = viewModel { AccountViewModel() },
) {
    val state by viewModel.uiState.collectAsState()
    val topBarState = rememberTopBarState()
    val screenShadingContext = rememberShadingContext()
    var editor by remember { mutableStateOf<AccountEditor?>(value = null) }

    LaunchedEffect(key1 = viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AccountEffect.Saved -> SnackbarManager.show(message = "资料已保存")
                AccountEffect.LoginRequired -> {
                    SnackbarManager.show(message = "请先登录")
                    navBackStack.addSingleTop(destination = UotanNavDestination.Login)
                }
                is AccountEffect.Failed -> SnackbarManager.show(message = effect.message)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = uotanColors.background)
            .shadingSource(
                context = screenShadingContext
            )
    ) {
        val contentShadingContext = rememberShadingContext()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .shadingSource(
                    context = contentShadingContext
                ),
            contentPadding = PaddingValues(top = scrollableHeight, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "identity") {
                OptionGroup(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                    title = "身份",
                    content = listOf(
                        { _ ->
                            RichOption(
                                title = state.profile?.username ?: "—",
                                description = state.profile?.email?.takeIf(String::isNotBlank),
                                rightText = state.profile?.userId?.let { "#$it" },
                                enabled = false,
                                onClick = {},
                            )
                        },
                    ),
                )
            }
            item(key = "profile") {
                val profile = state.profile
                OptionGroup(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                    title = "个人资料",
                    content = listOf(
                        profileOption("自定义头衔", profile?.userTitle.orEmpty()) {
                            editor = AccountEditor.CustomTitle(profile?.userTitle.orEmpty())
                        },
                        profileOption("所在地", profile?.location.orEmpty()) {
                            editor = AccountEditor.Location(profile?.location.orEmpty())
                        },
                        profileOption("个人网站", profile?.website.orEmpty()) {
                            editor = AccountEditor.Website(profile?.website.orEmpty())
                        },
                        profileOption("关于我", profile?.about.orEmpty()) {
                            editor = AccountEditor.About(profile?.about.orEmpty())
                        },
                        profileOption("个性签名", profile?.signature.orEmpty()) {
                            editor = AccountEditor.Signature(profile?.signature.orEmpty())
                        },
                        profileOption(
                            "生日",
                            profile?.birthday?.let { birthday ->
                                listOf(birthday.year, birthday.month, birthday.day)
                                    .filterNotNull().joinToString(separator = "-")
                            }.orEmpty(),
                        ) {
                            editor = AccountEditor.Birthday(
                                day = profile?.birthday?.day?.takeIf { it > 0 }?.toString().orEmpty(),
                                month = profile?.birthday?.month?.takeIf { it > 0 }?.toString().orEmpty(),
                                year = profile?.birthday?.year?.takeIf { it > 0 }?.toString().orEmpty(),
                            )
                        },
                    ),
                )
            }
            item(key = "preferences") {
                val profile = state.profile
                val privacyChoices = listOf(
                    Menu(title = "所有人"),
                    Menu(title = "会员"),
                    Menu(title = "关注的人"),
                    Menu(title = "无人"),
                )
                OptionGroup(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                    title = "账户偏好",
                    content = listOf(
                        profileOption("时区", profile?.timezone.orEmpty()) {
                            editor = AccountEditor.Timezone(profile?.timezone.orEmpty())
                        },
                        profileOption("语言 ID", profile?.languageId?.toString().orEmpty()) {
                            editor = AccountEditor.Language(profile?.languageId?.toString().orEmpty())
                        },
                        { _ ->
                            MenuOption(
                                title = "谁可以查看个人资料",
                                enabled = profile?.privacy != null && !state.isSaving,
                                selectedMenuIndex = privacyIndex(
                                    profile?.privacy?.allowViewProfile,
                                ),
                                menus = privacyChoices,
                                onMenuIndexChanged = { index ->
                                    viewModel.saveSettings(
                                        AccountSettingsUpdate(
                                            allowViewProfile = privacyValue(index),
                                        ),
                                    )
                                },
                            )
                        },
                        { _ ->
                            MenuOption(
                                title = "谁可以查看身份信息",
                                enabled = profile?.privacy != null && !state.isSaving,
                                selectedMenuIndex = privacyIndex(
                                    profile?.privacy?.allowViewIdentities,
                                ),
                                menus = privacyChoices,
                                onMenuIndexChanged = { index ->
                                    viewModel.saveSettings(
                                        AccountSettingsUpdate(
                                            allowViewIdentities = privacyValue(index),
                                        ),
                                    )
                                },
                            )
                        },
                    ),
                )
            }
            if (state.isLoading || state.isSaving) {
                item(key = "loading") {
                    Row(
                        modifier = Modifier.padding(all = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = if (state.isSaving) "正在保存" else "正在同步账户资料",
                            color = uotanColors.onBackgroundSecondary,
                        )
                    }
                }
            }
            state.error?.let { error ->
                item(key = "error") {
                    RichOption(
                        modifier = Modifier.widthIn(max = 936.dp).fillMaxWidth(),
                        title = "同步失败，点击重试",
                        description = error,
                        isNavigation = true,
                        onClick = viewModel::refresh,
                    )
                }
            }
        }

        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = "账户与资料",
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }

    editor?.let { value ->
        AccountEditorDialog(
            editor = value,
            shadingContext = screenShadingContext,
            enabled = !state.isSaving,
            onDismiss = { editor = null },
            onSave = { updated ->
                when (updated) {
                    is AccountEditor.Location -> viewModel.saveProfile(
                        ProfileUpdate(location = updated.value),
                    )
                    is AccountEditor.Website -> viewModel.saveProfile(
                        ProfileUpdate(website = updated.value),
                    )
                    is AccountEditor.About -> viewModel.saveProfile(
                        ProfileUpdate(about = updated.value),
                    )
                    is AccountEditor.Signature -> viewModel.saveProfile(
                        ProfileUpdate(signature = updated.value),
                    )
                    is AccountEditor.CustomTitle -> viewModel.saveProfile(
                        ProfileUpdate(customTitle = updated.value),
                    )
                    is AccountEditor.Birthday -> viewModel.saveProfile(
                        ProfileUpdate(
                            birthday = accountBirthday(
                                day = updated.day,
                                month = updated.month,
                                year = updated.year,
                            ),
                        ),
                    )
                    is AccountEditor.Timezone -> viewModel.saveSettings(
                        AccountSettingsUpdate(timezone = updated.value),
                    )
                    is AccountEditor.Language -> updated.value.toIntOrNull()?.let {
                        viewModel.saveSettings(AccountSettingsUpdate(languageId = it))
                    }
                }
                editor = null
            },
        )
    }
}

/** 将一个资料字段包装成 RichOption，保留旧 ProfileActivity 逐项编辑的原意。 */
private fun profileOption(
    title: String,
    value: String,
    onClick: () -> Unit,
): @Composable (androidx.compose.ui.graphics.Shape) -> Unit = {
    RichOption(
        title = title,
        rightText = value.takeIf(String::isNotBlank) ?: "未填写",
        isNavigation = true,
        onClick = onClick,
    )
}

/** 资料编辑弹窗复用 Input 与 BaseDialog，不引入另一套表单组件风格。 */
@Composable
private fun AccountEditorDialog(
    editor: AccountEditor,
    shadingContext: ShadingContext,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (AccountEditor) -> Unit,
) {
    var current by remember(editor) { mutableStateOf(editor) }
    val canSave = when (val value = current) {
        is AccountEditor.Birthday -> accountBirthday(value.day, value.month, value.year) != null
        is AccountEditor.Language -> value.value.toIntOrNull() != null
        else -> true
    }
    BaseDialog(
        title = editor.title,
        description = editor.description,
        buttons = listOf(
            DialogButtonConfig(text = "取消", onClick = onDismiss),
            DialogButtonConfig(
                text = "保存",
                onClick = { if (enabled && canSave) onSave(current) },
            ),
        ),
        shadingContext = shadingContext,
        onDismissRequest = onDismiss,
    ) {
        when (val value = current) {
            is AccountEditor.Birthday -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            ) {
                EditorInput(
                    modifier = Modifier.weight(weight = 1f),
                    value = value.year,
                    hint = "年",
                    onValueChange = { current = value.copy(year = it) },
                )
                EditorInput(
                    modifier = Modifier.weight(weight = 1f),
                    value = value.month,
                    hint = "月",
                    onValueChange = { current = value.copy(month = it) },
                )
                EditorInput(
                    modifier = Modifier.weight(weight = 1f),
                    value = value.day,
                    hint = "日",
                    onValueChange = { current = value.copy(day = it) },
                )
            }
            else -> EditorInput(
                modifier = Modifier.fillMaxWidth(),
                value = current.text,
                hint = editor.title,
                onValueChange = { current = current.withText(it) },
            )
        }
    }
}

/** 编辑弹窗中的单行输入。 */
@Composable
private fun EditorInput(
    modifier: Modifier,
    value: String,
    hint: String,
    onValueChange: (String) -> Unit,
) {
    Input(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        hint = hint,
    )
}

/** 账户字段编辑类型，避免以字符串键猜测提交目标。 */
private sealed interface AccountEditor {
    val title: String
    val description: String?
        get() = null
    val text: String
        get() = ""
    fun withText(value: String): AccountEditor = this

    data class Location(val value: String) : AccountEditor {
        override val title = "所在地"
        override val text = value
        override fun withText(value: String) = copy(value = value)
    }
    data class Website(val value: String) : AccountEditor {
        override val title = "个人网站"
        override val text = value
        override fun withText(value: String) = copy(value = value)
    }
    data class About(val value: String) : AccountEditor {
        override val title = "关于我"
        override val text = value
        override fun withText(value: String) = copy(value = value)
    }
    data class Signature(val value: String) : AccountEditor {
        override val title = "个性签名"
        override val text = value
        override fun withText(value: String) = copy(value = value)
    }
    data class CustomTitle(val value: String) : AccountEditor {
        override val title = "自定义头衔"
        override val text = value
        override fun withText(value: String) = copy(value = value)
    }
    data class Birthday(
        val day: String,
        val month: String,
        val year: String,
    ) : AccountEditor {
        override val title = "生日"
        override val description = "日和月为必填项"
    }
    data class Timezone(val value: String) : AccountEditor {
        override val title = "时区"
        override val text = value
        override fun withText(value: String) = copy(value = value)
    }
    data class Language(val value: String) : AccountEditor {
        override val title = "语言 ID"
        override val description = "填写站点提供的语言编号"
        override val text = value
        override fun withText(value: String) = copy(value = value)
    }
}

/** XF UserPrivacy 已核实的四种合法值。 */
private fun privacyValue(index: Int): String =
    listOf("everyone", "members", "followed", "none").getOrElse(index) { "none" }

/** 将服务端隐私值映射到既有 MenuOption 选项。 */
private fun privacyIndex(value: String?): Int =
    listOf("everyone", "members", "followed", "none").indexOf(value).coerceAtLeast(0)
