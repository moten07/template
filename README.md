[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

当前与其他分支的差别：这是 Gradle 分支，使用 Gradle Wrapper 构建；kotlinToolchain 分支改用 Kotlin Toolchain 的 `./kotlin`；cpf 分支使用 CPF 制品并支持 HarmonyOS。

这是一个 Kotlin Multiplatform + Compose Multiplatform 工程，目标平台包括 Android、iOS、Web（JS/Wasm）、Desktop（JVM）和 Ktor Server。

包名根为 `com.example.template`。核心版本为 Kotlin `2.5.0`、Compose Multiplatform `1.13.0`、Material3 `1.13.0`、Ktor `3.6.2`、AGP `9.4.0`；Android SDK 为 compile/target 37、min 24。

## 模块

- [`app/iosApp`](./app/iosApp) 包含 iOS Swift/UIKit 入口；共享 UI 由 Compose 生成，iOS 工程需要在 Xcode 中运行。
- [`app/shared`](./app/shared/src) 包含公共 Compose UI 与应用逻辑。`commonMain` 面向所有平台，`androidMain`、`iosMain`、`jvmMain`、`jsMain` 和 `wasmJsMain` 用于平台专属代码。
- [`core`](./core/src) 包含跨平台纯 Kotlin 业务逻辑，主要源码位于 `commonMain`。
- [`server`](./server/src/main/kotlin) 包含 Ktor 服务端应用。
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
- iOS：在 Xcode 中打开 [`app/iosApp`](./app/iosApp)

Wasm 开发产物可通过以下任务生成：

```bash
./gradlew :app:webApp:wasmJsBrowserDevelopmentExecutableDistribution
```

产物位于 `app/webApp/build/dist/wasmJs/developmentExecutable`。

## 运行测试

- Android：`./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM：`./gradlew :app:shared:jvmTest`
- Server：`./gradlew :server:test`
- Web Wasm：`./gradlew :app:shared:wasmJsTest`
- Web JS：`./gradlew :app:shared:jsTest`
- iOS：`./gradlew :app:shared:iosSimulatorArm64Test`

运行单个 JVM 测试类或方法：

```bash
./gradlew :app:shared:jvmTest --tests "com.example.template.MyTest"
./gradlew :server:test --tests "com.example.template.MyServerTest"
```

## 构建说明

Gradle Wrapper 版本为 `9.9.3`。Gradle Daemon JVM 使用 JDK `25`，配置位于 `gradle/gradle-daemon-jvm.properties`。不要手动修改该生成文件；更新版本时使用 `./gradlew updateDaemonJvm`。

`local.properties` 保存本机 Android SDK 路径，已被 Git 忽略，不要提交。

更多内容见 [AGENTS.md](./AGENTS.md)、[Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/get-started.html)、[Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform) 和 [Kotlin/Wasm](https://kotl.in/wasm/)。