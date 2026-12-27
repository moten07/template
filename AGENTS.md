当前与其他分支的差别：这是 Kotlin Toolchain 分支，使用 `project.yaml`、`module.yaml` 和根目录 `./kotlin` 编排构建；不使用 Gradle Wrapper，也不包含 CPF 定制制品和 HarmonyOS 支持。template 分支使用 Gradle；cpf 分支使用 Gradle 与 CPF 制品，并支持 HarmonyOS。

# AGENTS.md

本文件为此仓库的代理提供构建和源码约定。

## 项目概况

这是一个 Kotlin Multiplatform + Compose Multiplatform 工程，共享一套 UI，面向 Android、iOS、Web（JS/Wasm）、Desktop（JVM）和 Ktor Server。

当前分支使用 Kotlin Toolchain（`project.yaml`、`module.yaml`、根目录 `./kotlin`）；仓库中没有 Gradle Wrapper 和 Gradle 构建脚本。

关键版本与配置：

- Kotlin `2.5.0`，Compose Multiplatform `1.13.0`，Material3 `1.13.0`，Ktor `3.6.2`
- Android `compileSdk` / `targetSdk` 为 `37`，`minSdk` 为 `24`
- 依赖坐标集中在根目录 `libs.versions.toml`
- Kotlin 版本、Compose 版本和腾讯 Maven 镜像集中在 `common.module-template.yaml`
- 包名根为 `com.example.template`

所有构建、运行、测试和打包都通过根目录 `./kotlin` 执行，不使用 npm、Make 或 Cargo 脑外脚本。

## 模块布局

```text
template/
├── core/            # kmp/lib；纯公共业务逻辑，无 Compose UI
├── app/
│   ├── shared/      # kmp/lib；Compose UI 与公共应用逻辑；导出 core
│   ├── androidApp/  # android/app；Android 壳
│   ├── desktopApp/  # jvm/app；JVM Desktop 壳
│   ├── webUi/       # kmp/lib；JS/Wasm 公共 Web UI 与字体资源
│   ├── webApp/      # wasm-js/app；Wasm Web 入口
│   ├── webAppJs/    # js/app；JS Web 入口
│   └── iosApp/      # ios/app；Swift 与 Xcode 工程入口
└── server/          # jvm/app；Ktor JVM Server；导出 core
```

依赖方向：`server -> core`、`app.shared -> core`、Android/Desktop 壳 -> `app.shared`、Web 入口 -> `app.webUi -> app.shared`、iOS 壳 -> `app.shared`。不要引入循环依赖；`core` 保持无 Compose。

## 源码约定

- `core/src` 存放跨平台公共逻辑；平台代码按需放入 `src@android`、`src@ios`、`src@jvm`、`src@js` 或 `src@wasmJs`。
- `app/shared/src` 和 `src@<platform>` 采用同一平台分目录约定；测试放入对应 `test` 或 `test@<platform>`。
- JVM 模块 `server` 与 `desktopApp` 使用 `layout: maven-like`。
- Compose 资源位于 `app/shared/composeResources` 和 `app/webUi/composeResources`；不要手动修改生成结果。
- `module.yaml` 中的值按字面处理，不使用 `${...}` 插值；模块名称来自目录名称。

## 常用命令

Linux/macOS 使用 `./kotlin`，Windows 使用 `kotlin.bat`。

```bash
# 查看模块与依赖
./kotlin show modules
./kotlin show dependencies

# 构建与运行
./kotlin build
./kotlin run -m desktopApp
./kotlin run -m desktopApp --compose-hot-reload
./kotlin run -m server
./kotlin run -m webApp
./kotlin build -m webAppJs

# 打包
./kotlin package -m desktopApp
./kotlin package -m androidApp

# iOS
./kotlin run -m iosApp

# 测试与检查
./kotlin test
./kotlin test -m shared
./kotlin test -m server
./kotlin check
```

`app/iosApp/module.xcodeproj` 可直接在 Xcode 中打开。Wasm 产物与 JS `.mjs` 位于各模块的 `build/tasks/`，具体路径以命令输出为准。

## 构建与发布

- `.github/workflows/Android.yml`、`desktop.yml`、`iOS.yml` 是可复用构建。
- `ReleaseUploads.yml` 在 `v*` 标签触发，发布 Android AAB 和 Desktop 可执行 JAR。
- Android 签名依赖仓库 Secrets：`ANDROID_KEY_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。
- 签名在 `app/androidApp/keystore.properties` 和 `release.keystore` 中配置；本地生成后不要提交。
- iOS 构建依赖 Xcode；发布依赖证书和 App Store 上传 Secrets。

## 维护约定

- 修改依赖坐标时同步检查根目录 `libs.versions.toml` 与受影响模块的 `module.yaml`。
- 修改 Kotlin/Compose 全局版本或仓库配置时更新 `common.module-template.yaml`。
- Android 签名配置仅从本地或 CI 注入，不提交密钥材料。
- 捆绑的代理技能位于 `.agents/skills/`，需要匹配任务时使用相应 skill 工具加载。

## 参考

根目录 `README.md` 是面向用户的中文入口；英文、法文、俄文、西班牙文入口分别为 `README.en.md`、`README.fr.md`、`README.ru.md`、`README.es.md`。