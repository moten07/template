# AGENTS.md

This file provides guidance to CodeBuddy Code when working with code in this repository.

## 项目概况

`Cmpofficial` 是一个 Kotlin Multiplatform + Compose Multiplatform 工程，共享一套 Compose UI，面向 Android、iOS、HarmonyOS、Web（JS/Wasm）、Desktop（JVM）以及 Ktor Server。Kotlin/Compose 使用 CPF 定制发行版（`2.2.21-1.2.0` / `1.9.2-1.2.0`），Android/Desktop/Web 消费上游制品，Native 与共享元数据消费 CPF 制品。

## 常用命令

在工程根目录执行，Windows 用 `gradlew.bat`，macOS 与 Linux 用 `./gradlew`。各平台的完整编译步骤与环境准备见：

- Windows：[docs/build_win.md](docs/build_win.md)
- macOS：[docs/build_mac.md](docs/build_mac.md)
- Linux：[docs/build_linux.md](docs/build_linux.md)
- HarmonyOS 电脑：[docs/build_harmony.md](docs/build_harmony.md)

```bash
# 构建 / 运行
./gradlew :app:androidApp:assembleDebug
./gradlew :app:desktopApp:run
./gradlew :app:desktopApp:hotRun --auto        # 热重载
./gradlew :server:run
./gradlew :app:webApp:wasmJsBrowserDevelopmentRun
./gradlew :app:webApp:jsBrowserDevelopmentRun

# 测试
./gradlew :app:shared:testAndroidHostTest
./gradlew :app:shared:jvmTest
./gradlew :app:shared:jsTest
./gradlew :app:shared:wasmJsTest
./gradlew :app:shared:iosSimulatorArm64Test
./gradlew :server:test

# 只跑单个测试类
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

HarmonyOS 构建分两段：第一段由 Gradle 编译 Kotlin/Native 并发布产物到壳工程，第二段由 Hvigor 构建 HAP。各平台的具体命令见上方文档。

## 架构

```
core/                纯 Kotlin 共享逻辑（GreetingUtil 等），无 Compose 依赖
app/shared/          Compose UI + expect/actual（App.kt 是唯一 UI 入口）
app/androidApp/      Activity 壳，调用 App()
app/desktopApp/      JVM 窗口壳，调用 App()
app/webApp/          ComposeViewport 壳，调用 App()
app/iosApp/          SwiftUI 壳，经 Shared.framework 调 MainViewController()
server/              Ktor + Netty，依赖 :core
app/harmonyApp/      ArkTS + C++ N-API 壳，加载 :app:shared 的 Compose 界面
```

`app/shared` 目标：`androidLibrary`、`jvm`、`js`、`wasmJs`、`iosArm64`、`iosSimulatorArm64`、`ohosArm64`、`ohosX64`。`App()` 在 `app/shared/src/commonMain/kotlin/com/ctaiot/cmp/App.kt`，所有平台壳都只负责承载它。

### HarmonyOS 桥接链路

1. `app/shared/src/ohosMain/.../MainArkUIViewController.kt` 用 `@CName("MainArkUIViewController")` 导出 C 符号，内部创建 `ComposeArkUIViewController`。
2. `entry/src/main/cpp/napi_init.cpp` 链接 `libkn.so`，在 `napi_init` 中调用 `androidx_compose_ui_arkui_init` 并注册 `MainArkUIViewController` 到模块 `entry`。
3. `entry/src/main/cpp/CMakeLists.txt` 按 `OHOS_ARCH`（由 OHOS 工具链注入）选择 `libs/<abi>/libkn.so`；文件缺失时直接 `FATAL_ERROR` 并提示先运行发布任务。`libkn` 以 IMPORTED SHARED 方式链接，同时链接 `compose::skikobridge` 与系统库。
4. `entry/src/main/ets/pages/Index.ets` 从 `@cpf-kmp-cmp/compose` 取 `Compose` 组件，把 `onPageShow` / `onPageHide` / `onBackPressed` 转发给 controller。

新增 ABI 需同步三处：`app/shared/build.gradle.kts` 的 `ohosAbiDirs` 与 target 列表、`entry/build-profile.json5` 的 `abiFilters`、`entry/libs/<abi>` 发布目录（CMake 侧自动跟随 `OHOS_ARCH`）。

### 依赖版本解析

根 `build.gradle.kts` 对 `androidJvm`、`jvm`、`js`、`wasm` 四类平台做版本重映射：把 CPF 的 `*-1.x.0` 版本改写为上游版本（compose material3 `1.9.2-1.2.0→1.9.0`，compose `→1.9.2`，lifecycle `→2.9.4`，coroutines `→1.10.2`，kotlin `→2.2.21`），其它平台保留 CPF 制品。升版或新增 CPF 依赖时必须同步维护这段映射，否则这些平台会解析不到制品。

CPF 仓库为私有 Nexus（`settings.gradle.kts`），仅按版本后缀 `-[0-9]+.[0-9]+.[0-9]+` 匹配。

## 约定与注意点

- `gradle.properties` 的 `rendererBackend` 决定 ohos 链接的系统库：`fusion-renderer`（当前默认）会追加 `native_drawing`、`pixelmap`、`hilog_ndk` 等；切到 `skia` 时不追加。
- `kotlin.native.cacheKind=none`，Native 编译不走缓存，改 ohos 代码后不要期待增量缓存。
- `entry/libs/<abi>/`、`entry/src/main/cpp/include/<abi>/`、`rawfile/composeResources/` 均为发布产物，已被 `.gitignore` 忽略，不要手改。
- `publish*BinariesToHarmonyApp` 的发布目标可用 `-PharmonyAppPath=...` 覆盖默认的 `app/harmonyApp`。
- 壳工程 bundleName 为 `com.ctaiot.cmp`，入口 `EntryAbility`，target/compatible SDK 为 `6.0.0(20)`；使用 DevEco Studio `26.0.0.865` 与 SDK API 26 验证。
- 测试源码位置：`commonTest`、`androidHostTest`、`jvmTest`、`webTest`（js/wasm 共用）、`iosTest`；鸿蒙侧有 `entry/src/test`（LocalUnit）与 `entry/src/ohosTest`（Hypium）。
- 格式：UTF-8、LF、4 空格缩进、最大行宽 100、文件末尾不留空行（`.editorconfig`）；构建脚本注释使用中文。
