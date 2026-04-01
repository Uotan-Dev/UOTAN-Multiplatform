import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val appVersionCode = 2000
val appVersionName = "2.00.0"

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm()

    sourceSets {
        androidMain.dependencies {
            implementation(libs.ui.tooling.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.androidx.datastore.core)
            implementation(libs.androidx.datastore.preferences)
        }
        commonMain.dependencies {
            // JetBrains/compose-multiplatform Apache-2.0 https://github.com/JetBrains/compose-multiplatform/
            implementation(libs.runtime)
            implementation(libs.foundation)
            implementation(libs.material3)
            implementation(libs.ui)
            implementation(libs.components.resources)
            implementation(libs.ui.tooling.preview)
            implementation(libs.navigation.compose)
            // AndroidX/Lifecycle Apache 2.0 https://developer.android.com/jetpack/androidx/releases/lifecycle
            implementation(libs.androidx.lifecycle.viewmodelCompose)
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
            // chrisbanes/haze Apache-2.0 https://github.com/chrisbanes/haze
            implementation(libs.haze)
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
        }
        commonTest.dependencies {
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

android {
    namespace = "com.gustate.uotan.uotan_multiplatform"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.gustate.uotan.uotan_multiplatform"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

compose.desktop {
    application {
        mainClass = "com.gustate.uotan.uotan_multiplatform.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.gustate.uotan.uotan_multiplatform"
            packageVersion = appVersionName
        }
    }
}
