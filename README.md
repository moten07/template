[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

当前与其他分支的差别：这是 Kotlin Toolchain 分支，使用 `project.yaml`、`module.yaml` 和根目录 `./kotlin` 构建，不使用 Gradle；template 分支使用 Gradle Wrapper，cpf 分支使用 Gradle 与 CPF 制品并支持 HarmonyOS。

这是一个 Kotlin Multiplatform + Compose Multiplatform 工程，目标平台包括 Android、iOS、Web（JS/Wasm）、Desktop（JVM）和 Ktor Server。

核心版本为 Kotlin `2.5.0`、Compose Multiplatform `1.13.0`、Material3 `1.13.0`、Ktor `3.6.2`；Android SDK 为 compile/target 37、min 24。包名根为 `com.example.template`。

## 模块

- [`app/iosApp`](./app/iosApp/src) 包含 iOS Swift入口，Xcode 工程为 `app/iosApp/module.xcodeproj`。
- [`app/shared`](./app/shared/src) 包含公共 Compose UI 与应用逻辑；公共源码位于 `src`，平台源码位于 `src@<platform>`。
- [`app/webUi`](./app/webUi) 包含 JS/Wasm 公共 Web UI 与字体资源。
- [`app/webApp`](./app/webApp) 是 Wasm Web 入口；[`app/webAppJs`](./app/webAppJs) 是 JS Web 入口。
- [`core`](./core/src) 包含跨平台纯 Kotlin 业务逻辑。
- [`server`](./server) 包含 Ktor 服务端应用。
- [`app/androidApp`](./app/androidApp) 和 [`app/desktopApp`](./app/desktopApp) 分别是 Android 与 Desktop 壳工程。

## 运行应用

Linux/macOS 使用 `./kotlin`，Windows 使用 `kotlin.bat`。

- Android 签名 Release AAB：`./kotlin package -m androidApp`
- Desktop 标准运行：`./kotlin run -m desktopApp`
- Desktop 热重载：`./kotlin run -m desktopApp --compose-hot-reload`
- Server：`./kotlin run -m server`
- Web Wasm：`./kotlin run -m webApp`
- Web JS：`./kotlin build -m webAppJs`，然后打开 `app/webAppJs/build/tasks/` 中生成的 `.mjs`
- iOS：在 Xcode 中打开 `app/iosApp/module.xcodeproj`，或执行 `./kotlin run -m iosApp`

查看模块与依赖：

```bash
./kotlin show modules
./kotlin show dependencies
```

## 运行测试

- 全部测试：`./kotlin test`
- shared 模块：`./kotlin test -m shared`
- server 模块：`./kotlin test -m server`
- 所有测试与检查：`./kotlin check`

## 构建说明

构建配置集中在 `project.yaml`、各模块的 `module.yaml`、根目录 `libs.versions.toml` 和 `common.module-template.yaml`。

Compose 资源位于 `app/shared/composeResources` 与 `app/webUi/composeResources`。Android 签名使用 `app/androidApp/keystore.properties` 和 `release.keystore`，这两个本地文件不要提交。

更多内容见 [AGENTS.md](./AGENTS.md) 和 [Kotlin Toolchain](https://kotlin-toolchain.org/dev/)。