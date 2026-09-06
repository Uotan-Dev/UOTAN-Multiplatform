# UotanExtra UI/UX 迁移：资源页阶段

## 范围与保护

- 基线：`c31c332`；开始时 Windows 工作区干净。
- 实施位置：`D:\Development\Multiplatform\UOTAN-Multiplatform`，模型 `mjw/gpt-6-astra`。
- 仅填充原为空的 `main/ui/page/ResourcePage.kt`；原 MainScreen 已调用它，无需导航接线。
- 已有文件另外仅增加 `composeApp/build.gradle.kts` 四行依赖、`gradle/libs.versions.toml` 四行依赖声明。
- 首页、导航、主题、认证、网络基础层、全部既有 UI 组件保持原样。没有替换整个工作区，没有 push。
- 新增函数均有 KDoc；不新增任何文字自定义组件，只在页面组合 Material 组件和 uotanColors。

## 只读参考与有意差异

旧项目固定引用：
https://github.com/Uotan-Dev/UOTAN-for-Android/blob/39a4eb7b1d7d240ae88bd29e6fc610ad482a5802/app/src/main/java/com/uotan/forum/resource/ui/ResFragment.kt

通过 web_fetch 核对的旧版行为：推荐资源横向列表、最新/分类资源纵向列表、分类底部弹层，点击资源进入 ResourceActivity。此阶段复用前三者的信息结构，但使用本地 Compose/Material 库与主题，不迁移 Android View、抓页解析、旧式列表累加。

- 分类使用服务端平铺分页顺序，保留 parentId，不全量抓取后构树。
- 刷新通过库 Button/TextButton 触发 Paging refresh；不自制手势组件。
- 暂不提供资源点击跳转：内容文档没有资源详情/回复/下载接口，不伪装可用、不擅自打开网页顶替原生详情。

## API 与 Paging 3 证据

后端契约：`D:\Development\Web\xenforo\UOTAN\addons\UotanExtra\docs\content-api.md`，并只读核对 ContentService::resourceTypes 的 categoryId/parentId/title/description/types。

- `GET /api/app-threads/resources?sort=recommend|latest&page=...&per_page=20`。
- 分类筛选添加 `category_id`，通过 flatMapLatest 取消旧流并创建新 Pager。
- `GET /api/app-threads/resource-types?page=...&per_page=20`，只在打开弹层时订阅。
- `content/model/ContentPage.kt`：分页、资源、分类的序列化契约。
- `content/net/ResourceRepository.kt`：两个 Pager 工厂，复用 KtorClient 与项目 API 根路径；错误不当作空成功，不显示原始服务器正文。
- `content/paging/ContentPagingSource.kt`：getRefreshKey、LoadResult.Error、取消传播、服务端分页一致性检查。
- 固定 per_page 与 initialLoadSize=20，prefetchDistance=5、maxSize=100；没有可变页码状态、列表拼接或全量遍历。PagingSource 的相邻页 key 算术是 Paging 3 协议，不是 ViewModel 手写分页。
- `content/ResourceViewModel.kt`：三个 PagingData 流 cachedIn(viewModelScope)。
- `ResourcePage.kt`：三个 collectAsLazyPagingItems；每个列表均显示 refresh/append Loading、Error/retry、空状态并提供 refresh。
- Google Maven 的 3.5.1 module 元数据已核对，paging-common 与 paging-compose 均提供 Android、desktop、iosArm64、iosSimulatorArm64，因此直接放 commonMain，不用旧 CashApp alpha 适配层，也没有改 Kotlin/Compose/AGP 版本。
  - https://dl.google.com/dl/android/maven2/androidx/paging/paging-common/3.5.1/paging-common-3.5.1.module
  - https://dl.google.com/dl/android/maven2/androidx/paging/paging-compose/3.5.1/paging-compose-3.5.1.module

## 构建与测试（2026-09-06）

1. WSL wrapper 首次下载 Gradle 很慢；发现 Windows 现成 Gradle/JBR/SDK 后终止该下载进程，改用 Windows 原生 wrapper。没有修改 wrapper 或 SDK 路径。
2. JBR 21 构建 assembleDebug 失败：该运行时缺少 jlink.exe。使用机器现有 `C:\Users\MengM\.jdks\openjdk-25.0.1`，仅在该命令进程设置 JAVA_HOME。
3. `gradlew.bat :composeApp:jvmTest :composeApp:compileAndroidMain --no-configuration-cache --console=plain`：Android common/Main 编译成功；JVM 编译失败，故 commonTest 尚未执行。
4. JVM 既有阻塞，相关文件相对基线 diff 为空：
   - `src/jvmMain/java/.../utils/net/BearerTokensStorage.jvm.kt` 缺 getCurrentUserId/setCurrentUserId actual。
   - `src/jvmMain/kotlin/.../utils/net/UserCookieStore.jvm.kt` 存在无对应 expect 的 actual、未解析 json。
   - 以上属于受保护网络基础层，没有修复或隐藏这些错误。
5. 完整 JDK 下 `gradlew.bat :androidApp:assembleDebug --no-configuration-cache --console=plain` **BUILD SUCCESSFUL，59 tasks，2m 6s**。
6. 新增 `commonTest/.../content/ContentPagingSourceTest.kt` 六项测试：固定页大小/首尾页、空页、refresh/append 失败重试与取消、refresh key、矛盾分页、错误响应。**已编写，未运行，不宣称通过。**
7. 没有设备 UI 验收、没有生产 GET/写操作或账号测试；真实接口可用性不在本阶段证明范围。

运行日志位于本机 `/tmp/uotan-stage1-build.log`、`/tmp/uotan-stage1-compile.log`、`/tmp/uotan-stage1-android.log`。
APK：`androidApp/build/outputs/apk/debug/androidApp-debug.apk`。

## 约束审计

- 新增生产代码与 ResourcePage 对 `Jsoup|JSoup|AndroidView|page\+\+|CurrentPage\+\+|fun .*Text` grep 无命中。
- 没有新增 Ksoup/JSoup 使用、AndroidView 或文字组件，也没有新增假数据；测试夹具仅在 commonTest。
- 原受保护首页内仍有注释掉的旧式分页与既有 Ksoup 引用：不删除、不启用，不能宣称全仓库已完成分页迁移。
- ResourcePage 保持原 CRLF；用 `git -c core.whitespace=cr-at-eol diff --check` 检查，避免为消除 CRLF 提示格式化既有文件。

## TODO / 下一阶段边界

- 先授权并解决 JVM 基线存储层问题，再运行 commonTest；不因迁移擅自改保护代码。
- 首页最新/推荐、首页板块弹层、板块树/板块主题、用户主题列表：下一阶段均使用 Paging 3，必须先说明受保护文件的最小接线点，不能启用原注释旧分页。
- 本人/他人资料、帖子创建/删除等独立功能尚未迁移，不把此阶段称为全量完成。
- 帖子正文/回复、资源详情/回复/下载需要明确 UotanExtra 契约；缺接口不抓网页、不造数据。
- 旧版分类层级分组、资源图片/封面与详情卡片、富文本特殊表现：如现有库/组件无法实现，仅记录 TODO，不写自定义文字组件或 AndroidView。
- 分类切换后滚动位置、快速连续筛选、窄屏/大屏、主题/无障碍、登录切换后的内容权限隔离、refresh/prepend/append 设备交互需真实 UI 验收。
