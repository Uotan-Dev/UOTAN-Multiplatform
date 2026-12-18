import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val appVersionCode = 2000
val appVersionName = "2.00.0"

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    androidLibrary {
        namespace = "com.gustate.uotan.uotan_multiplatform"
        compileSdk = libs.versions.android.compileSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }

        androidResources {
            enable = true
        }
    }

    jvm()

    sourceSets {
        androidMain.dependencies {
            // 资源附件使用系统文档选择器，不申请宽泛存储权限。
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.androidx.datastore.core)
            implementation(libs.androidx.datastore.preferences)
            implementation(libs.ui.tooling.preview)
            implementation(libs.ui.tooling)
        }
        commonMain.dependencies {
            // AndroidX/Paging Apache-2.0：内容列表统一使用跨平台 Paging 3。
            implementation(libs.androidx.paging.common)
            implementation(libs.androidx.paging.compose)
            // JetBrains/compose-multiplatform Apache-2.0 https://github.com/JetBrains/compose-multiplatform/
            implementation(libs.runtime)
            implementation(libs.foundation)
            implementation(libs.material3)
            implementation(libs.adaptive)
            // TODO("下3个引用仅用作查看实现，记得删，记得删，记得删")
            implementation(libs.material3.adaptive.navigation.suite)
            implementation(libs.adaptive.layout)
            implementation(libs.adaptive.navigation3)
            implementation(libs.ui)
            implementation(libs.components.resources)
            implementation(libs.ui.tooling.preview)
            implementation(libs.navigation3.ui)
            // AndroidX/Lifecycle Apache 2.0 https://developer.android.com/jetpack/androidx/releases/lifecycle
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.viewmodelNavigation3)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            // Kotlin/kotlinx.serialization Apache-2.0 https://github.com/Kotlin/kotlinx.serialization
            implementation(libs.kotlinx.serialization.json)
            // Kotlin/kotlinx-datetime Apache-2.0 https://github.com/Kotlin/kotlinx-datetime
            implementation(libs.kotlinx.datetime)
            // cbeyls/htmlconverter Apache-2.0 https://github.com/cbeyls/HtmlConverterCompose
            implementation(libs.htmlconverter)
            // ktorio/ktor Apache-2.0 https://ktor.io/
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.auth)
            // chrisbanes/haze Apache-2.0 https://github.com/chrisbanes/haze
            implementation(libs.haze)
            implementation(libs.haze.blur)
            implementation(libs.haze.blur.materials)
            // xfqwdsj/capsule Apache-2.0 https://github.com/xfqwdsj/capsule
            implementation(libs.capsule)
            // fleeksoft/ksoup MIT https://github.com/fleeksoft/ksoup
            implementation(libs.ksoup)
            // coil-kt/coil Apache-2.0 https://github.com/coil-kt/coil
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            // Cormor/ComposeOverscroll GPL-3.0 https://github.com/Cormor/ComposeOverscroll
            // 仅作参考, 要再参考的代码上标注版权信息
            // Kyant0/AndroidLiquidGlass Apache-2.0 https://github.com/Kyant0/AndroidLiquidGlass
            implementation(libs.backdrop)
            // eygraber/compose-placeholder Apache-2.0 https://github.com/eygraber/compose-placeholder
            implementation(libs.compose.placeholder)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            // ktorio/ktor Apache-2.0 https://ktor.io/
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            // ktorio/ktor Apache-2.0 https://ktor.io/
            implementation(libs.ktor.client.darwin)
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

compose.desktop {
    application {
        mainClass = "com.gustate.uotan.uotan_multiplatform.MainKt"

        jvmArgs.addAll(listOf(
            "-XX:+UseG1GC",                    // 使用G1垃圾收集器
            "-XX:MaxGCPauseMillis=50",         // 限制GC暂停时间为50ms
            "-XX:+ParallelRefProcEnabled",     // 并行引用处理
            "-XX:InitialHeapSize=512m",        // 初始堆大小
            "-XX:MaxHeapSize=2g",              // 最大堆大小
            "-XX:StringTableSize=200000",      // 优化字符串表
            "-XX:+UseStringDeduplication"      // 启用字符串去重
        ))

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.gustate.uotan.uotan_multiplatform"
            packageVersion = appVersionName
        }
    }
}
