[English](README.en.md) | [中文](README.md)

当前与其他分支的差别：这是 CPF 社区版分支，使用 Gradle 构建，Android、Desktop、JS/Wasm 使用上游制品，Native 与共享元数据使用 CPF 制品，并额外支持 HarmonyOS；template 分支不支持 HarmonyOS，kotlinToolchain 分支改用 Kotlin Toolchain。

这是一个面向 Android、iOS、HarmonyOS、Web（JS/Wasm）、Desktop（JVM）和 Ktor Server 的 Kotlin Multiplatform + Compose Multiplatform 工程。

核心版本为 Kotlin `2.2.21-1.2.0`、Compose Multiplatform `1.9.2-1.2.0`、Material3 `1.9.2-1.2.0`、Ktor `3.2.3`、AGP `8.11.1`；Android SDK 为 compile/target 37、min 24。

## 模块

- [`app/iosApp`](./app/iosApp/iosApp) 包含 iOS SwiftUI壳，通过 Shared.framework 调用共享 UI。
- [`app/shared`](./app/shared/src) 包含公共 Compose UI、公共逻辑与 expect/actual。
- [`app/harmonyApp`](./app/harmonyApp) 包含 HarmonyOS ArkTS + C++ N-API 壳及 Hvigor 工程。
- [`core`](./core/src) 包含跨平台纯 Kotlin 逻辑。
- [`server`](./server/src/main/kotlin) 包含 Ktor Server。
- [`app/androidApp`](./app/androidApp) 和 [`app/desktopApp`](./app/desktopApp) 分别是 Android 与 Desktop 壳工程。
- [`app/webApp`](./app/webApp) 包含 JS/Wasm Web 入口。

## 运行应用

Linux/macOS 使用 `./gradlew`，Windows 使用 `gradlew.bat`。

- Android：`./gradlew :app:androidApp:assembleDebug`
- Desktop 标准运行：`./gradlew :app:desktopApp:run`
- Desktop 热重载：`./gradlew :app:desktopApp:hotRun --auto`
- Server：`./gradlew :server:run`
- Web Wasm：`./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS：`./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS：在 Xcode 中打开 `app/iosApp`

## 运行测试

- Android：`./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM：`./gradlew :app:shared:jvmTest`
- Server：`./gradlew :server:test`
- Web Wasm：`./gradlew :app:shared:wasmJsTest`
- Web JS：`./gradlew :app:shared:jsTest`
- iOS：`./gradlew :app:shared:iosSimulatorArm64Test`

运行单个 JVM 测试类：

```bash
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

## HarmonyOS

HarmonyOS 构建分两段：Gradle 发布共享模块产物，Hvigor 构建 HAP。

发布调试或正式二进制：

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
./gradlew :app:shared:publishReleaseBinariesToHarmonyApp
```

两个任务默认写入 `app/harmonyApp`，可用 `-PharmonyAppPath=...` 指定壳工程路径。产物包括共享库、ABI 公共头和 Compose 资源；这些目录均为生成产物，不要手动修改。

使用 DevEco Studio 打开 `app/harmonyApp`，安装 OHPM 依赖并运行 `entry` 模块。已使用 DevEco Studio `26.0.0.865` 和 HarmonyOS SDK API 26 验证；壳工程 bundleName 为 `com.ctaiot.cmp`，入口为 `EntryAbility`。

详细的 Windows、macOS、Linux 和 HarmonyOS 环境步骤见：

- [`docs/build_win.md`](./docs/build_win.md)
- [`docs/build_mac.md`](./docs/build_mac.md)
- [`docs/build_linux.md`](./docs/build_linux.md)
- [`docs/build_harmony.md`](./docs/build_harmony.md)

## 依赖说明

根目录 `build.gradle.kts` 会将 Android/JVM/JS/Wasm 平台的 CPF 版本映射为对应上游制品：Compose 由 `1.9.2-1.2.0` 映射为 `1.9.2`，Lifecycle 由 `2.9.4-1.2.0` 映射为 `2.9.4`，Coroutines 由 `1.10.2-1.0.0` 映射为 `1.10.2`，Kotlin 由 `2.2.21-1.2.0` 映射为 `2.2.21`。Native 与共享元数据保留 CPF 制品。

更多内容见 [AGENTS.md](./AGENTS.md)。