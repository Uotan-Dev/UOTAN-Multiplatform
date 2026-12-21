package com.gustate.uotan.uotan_multiplatform.setting.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.getAppBuildInfo
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.OptionGroup
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.RichOption
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.about
import uotan_multiplatform.composeapp.generated.resources.app_name
import uotan_multiplatform.composeapp.generated.resources.core_describe_hy
import uotan_multiplatform.composeapp.generated.resources.core_describe_lemo
import uotan_multiplatform.composeapp.generated.resources.core_describe_ln
import uotan_multiplatform.composeapp.generated.resources.core_describe_mhym
import uotan_multiplatform.composeapp.generated.resources.core_describe_mjw
import uotan_multiplatform.composeapp.generated.resources.core_describe_xh
import uotan_multiplatform.composeapp.generated.resources.core_describe_yuzh
import uotan_multiplatform.composeapp.generated.resources.core_describe_zach
import uotan_multiplatform.composeapp.generated.resources.core_hy
import uotan_multiplatform.composeapp.generated.resources.core_lemo
import uotan_multiplatform.composeapp.generated.resources.core_ln
import uotan_multiplatform.composeapp.generated.resources.core_mhym
import uotan_multiplatform.composeapp.generated.resources.core_mjw
import uotan_multiplatform.composeapp.generated.resources.core_team
import uotan_multiplatform.composeapp.generated.resources.core_xh
import uotan_multiplatform.composeapp.generated.resources.core_yuzh
import uotan_multiplatform.composeapp.generated.resources.core_zach
import uotan_multiplatform.composeapp.generated.resources.github_name
import uotan_multiplatform.composeapp.generated.resources.official_website
import uotan_multiplatform.composeapp.generated.resources.open_source_address
import uotan_multiplatform.composeapp.generated.resources.open_source_address_link
import uotan_multiplatform.composeapp.generated.resources.special_thanks
import uotan_multiplatform.composeapp.generated.resources.thanks_describe_gustate
import uotan_multiplatform.composeapp.generated.resources.thanks_describe_rayzggz
import uotan_multiplatform.composeapp.generated.resources.thanks_gustate
import uotan_multiplatform.composeapp.generated.resources.thanks_rayzggz
import uotan_multiplatform.composeapp.generated.resources.uotan_describe
import uotan_multiplatform.composeapp.generated.resources.uotan_whole_logo
import uotan_multiplatform.composeapp.generated.resources.version_code
import uotan_multiplatform.composeapp.generated.resources.version_name

/** 旧 AboutActivity 的版本、官网、团队、鸣谢与开源入口迁移为共享 Compose 页面。 */
@Composable
fun AboutScreen(
    navBackStack: UotanNavBackStack
) {
    val topBarState = rememberTopBarState()
    val buildInfo = getAppBuildInfo()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = uotanColors.background),
    ) {
        val contentShadingContext = rememberShadingContext()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .shadingSource(
                    context = contentShadingContext
                ),
            contentPadding = PaddingValues(
                top = scrollableHeight,
                bottom = 32.dp,
            ),
            horizontalAlignment = Alignment
                .CenterHorizontally,
        ) {
            item(key = "brand") {
                Column(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(space = 12.dp),
                ) {
                    Image(
                        painter = painterResource(resource = Res.drawable.uotan_whole_logo),
                        contentDescription = stringResource(resource = Res.string.app_name),
                        modifier = Modifier.height(height = 32.dp),
                    )
                    buildInfo.versionName?.let { version ->
                        Text(text = version, color = uotanColors.onBackgroundSecondary)
                    }
                }
            }
            item(key = "info") {
                AboutInfo(buildInfo.versionName, buildInfo.versionCode)
            }
            item(key = "description") {
                Card(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(horizontal = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = uotanColors.card),
                    shape = ContinuousRoundedRectangle(size = 18.dp),
                ) {
                    Text(
                        text = stringResource(resource = Res.string.uotan_describe),
                        modifier = Modifier.padding(all = 16.dp),
                        color = uotanColors.onCardPrimary,
                        lineHeight = 24.sp,
                    )
                }
            }
            item(key = "team") {
                AboutPeopleGroup(
                    title = stringResource(resource = Res.string.core_team),
                    people = listOf(
                        AboutPerson(Res.string.core_mhym, Res.string.core_describe_mhym, "/members/2/"),
                        AboutPerson(Res.string.core_ln, Res.string.core_describe_ln, "/members/47/"),
                        AboutPerson(Res.string.core_mjw, Res.string.core_describe_mjw, "/members/256/"),
                        AboutPerson(Res.string.core_yuzh, Res.string.core_describe_yuzh, "/members/yuzh.2414/"),
                        AboutPerson(Res.string.core_lemo, Res.string.core_describe_lemo, "/members/lemo.1042/"),
                        AboutPerson(Res.string.core_xh, Res.string.core_describe_xh, "/members/779/"),
                        AboutPerson(Res.string.core_zach, Res.string.core_describe_zach, "/members/zach.1219/"),
                        AboutPerson(Res.string.core_hy, Res.string.core_describe_hy, "/members/haoyang.2377/"),
                    ),
                )
            }
            item(key = "thanks") {
                AboutPeopleGroup(
                    title = stringResource(resource = Res.string.special_thanks),
                    people = listOf(
                        AboutPerson(
                            Res.string.thanks_rayzggz,
                            Res.string.thanks_describe_rayzggz,
                            "/pages/about/",
                        ),
                        AboutPerson(
                            Res.string.thanks_gustate,
                            Res.string.thanks_describe_gustate,
                            "/members/3059/",
                        ),
                    ),
                )
            }
            item(key = "source") {
                OptionGroup(
                    modifier = Modifier.widthIn(max = 960.dp),
                    title = stringResource(resource = Res.string.open_source_address),
                    content = listOf { _ ->
                        RichOption(
                            title = stringResource(resource = Res.string.github_name),
                            description = stringResource(resource = Res.string.open_source_address_link),
                            isNavigation = true,
                            onClick = {
                                openUrl(url = "https://github.com/Uotan-Dev/UOTAN-for-Android/")
                            },
                        )
                    },
                )
            }
        }

        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = stringResource(resource = Res.string.about),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }
}

/** 版本名与构建号只在平台元数据存在时展示，避免任何硬编码占位值。 */
@Composable
private fun AboutInfo(versionName: String?, versionCode: String?) {
    val versionNameTitle = stringResource(resource = Res.string.version_name)
    val versionCodeTitle = stringResource(resource = Res.string.version_code)
    val websiteTitle = stringResource(resource = Res.string.official_website)
    val appName = stringResource(resource = Res.string.app_name)
    val rows = mutableListOf<Triple<String, String, Boolean>>()
    versionName?.let { rows += Triple(versionNameTitle, it, false) }
    versionCode?.let { rows += Triple(versionCodeTitle, it, false) }
    rows += Triple(websiteTitle, appName, true)
    OptionGroup(
        modifier = Modifier.widthIn(max = 960.dp),
        content = rows.map { (title, detail, isWebsite) ->
            { _ ->
                RichOption(
                    title = title,
                    rightText = detail,
                    isNavigation = isWebsite,
                    onClick = {
                        if (isWebsite) openUrl(url = "${Utils.baseUrl}/")
                    },
                )
            }
        },
    )
}

/** 团队与鸣谢沿用现有 OptionGroup/RichOption，成员点击打开旧页面对应地址。 */
@Composable
private fun AboutPeopleGroup(title: String, people: List<AboutPerson>) {
    OptionGroup(
        modifier = Modifier.widthIn(max = 960.dp),
        title = title,
        content = people.map { person ->
            { _ ->
                RichOption(
                    title = stringResource(resource = person.name),
                    description = stringResource(resource = person.description),
                    isNavigation = true,
                    onClick = { openUrl(url = "${Utils.baseUrl}${person.path}") },
                )
            }
        },
    )
}

/** 旧页面已核实的成员名称、职责和站内地址。 */
private data class AboutPerson(
    val name: org.jetbrains.compose.resources.StringResource,
    val description: org.jetbrains.compose.resources.StringResource,
    val path: String,
)
