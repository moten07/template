import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    jvm()
    js {
        browser()
        binaries.executable()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }
    // HarmonyOS 目标，产物为 libkn.so，由 app/harmonyApp 的 CMake 链接
    // ohosArm64 对应真机与 ARM 模拟器，ohosX64 对应 x86_64 模拟器
    listOf(ohosArm64(), ohosX64()).forEach { ohosTarget ->
        ohosTarget.binaries.sharedLib {
            baseName = "kn"
            export(libs.compose.multiplatform.export)
            linkerOpts("-lz")
            val rendererBackend = rootProject.findProperty("rendererBackend")?.toString() ?: "fusion-renderer"
            if (rendererBackend == "fusion-renderer") {
                linkerOpts(
                    "-lnative_drawing",
                    "-limage_source",
                    "-lpixelmap",
                    "-lpixelmap_ndk.z",
                    "-lnative_window",
                    "-lace_napi.z",
                    "-lhilog_ndk.z",
                    "-lhitrace_ndk.z",
                    "-luv",
                    "-lunwind",
                    "-licu"
                )
            }
        }
    }

    androidLibrary {
       namespace = "com.ctaiot.cmp.app.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            api(project(":core"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jsMain.dependencies {
            implementation(libs.wrappers.browser)
        }
        // HarmonyOS 共享依赖，ohosMain 由默认层级模板创建
        sourceSets.maybeCreate("ohosMain").dependencies {
            api(libs.compose.multiplatform.export)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

// HarmonyOS 壳工程目录，可用 -PharmonyAppPath=... 覆盖
val harmonyAppDir: File = run {
    val cliPath = project.findProperty("harmonyAppPath") as String?
    if (cliPath.isNullOrBlank()) rootProject.file("app/harmonyApp") else file(cliPath)
}

// 与 App.kt 中 import 的包名保持一致
val composeResourcePackage = "cmpofficial.app.shared.generated.resources"

// 把 libkn.so、libkn_api.h 与 Compose 资源发布到 HarmonyOS 壳工程
// konan target 名到 HarmonyOS ABI 目录名的映射
val ohosAbiDirs = mapOf("ohosArm64" to "arm64-v8a", "ohosX64" to "x86_64")

arrayOf("debug", "release").forEach { type ->
    val capitalized = type.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    tasks.register<Copy>("publish${capitalized}BinariesToHarmonyApp") {
        description = ""
        group = "harmony"
        dependsOn(ohosAbiDirs.keys.map { "link${capitalized}Shared${it.replaceFirstChar { c -> c.uppercase() }}" })
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        into(harmonyAppDir)
        ohosAbiDirs.forEach { (konanTarget, abi) ->
            from("build/bin/${konanTarget}/${type}Shared/libkn_api.h") {
                into("entry/src/main/cpp/include/${abi}/")
            }
            from("build/bin/${konanTarget}/${type}Shared/libkn.so") {
                into("entry/libs/${abi}/")
            }
        }
        from(layout.buildDirectory.dir("generated/compose/resourceGenerator/preparedResources/commonMain/composeResources")) {
            into("entry/src/main/resources/rawfile/composeResources/$composeResourcePackage/")
        }
    }
}
