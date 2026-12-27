当前与其他分支的差别：这是 CPF 社区版分支，使用 Gradle 构建，并额外支持 HarmonyOS；Android、Desktop、JS/Wasm 使用上游制品，Native 与共享元数据使用 CPF 制品。template 分支使用普通制品且不支持 HarmonyOS；kotlinToolchain 分支改用 Kotlin Toolchain，不使用 Gradle。

# AGENTS.md

本文件为此仓库的代理提供构建和源码约定。

## 项目概况

`Cmpofficial` 是一个 Kotlin Multiplatform + Compose Multiplatform 工程，共享一套 Compose UI，面向 Android、iOS、HarmonyOS、Web（JS/Wasm）、Desktop（JVM）和 Ktor Server。

关键版本与配置：

- Kotlin `2.2.21-1.2.0`，Compose Multiplatform `1.9.2-1.2.0`，Material3 `1.9.2-1.2.0`
- Lifecycle `2.9.4-1.2.0`，Coroutines `1.10.2-1.0.0`，Ktor `3.2.3`，AGP `8.11.1`
- Android `compileSdk` / `targetSdk` 为 `37`，`minSdk` 为 `24`
- Gradle Wrapper 为 `8.14.9`；Daemon JVM 为 `21`
- 根目录 `gradle/libs.versions.toml` 集中管理依赖版本
- CPF 制品仓库由 `settings.gradle.kts` 配置；仅匹配 `-[0-9]+.[0-9]+.[0-9]+` 形式的版本后缀

所有构建、运行、测试和打包都通过根目录 `./gradlew` 执行。各平台环境与完整步骤见 `docs/build_win.md`、`docs/build_mac.md`、`docs/build_linux.md` 和 `docs/build_harmony.md`。

## 模块布局

```text
Cmpofficial/
├── core/            # 纯公共 Kotlin 逻辑，无 Compose UI
├── app/
│   ├── shared/      # Compose UI、公共逻辑与 expect/actual
│   ├── androidApp/  # Android Activity 壳
│   ├── desktopApp/  # JVM Desktop 壳
│   ├── webApp/      # JS/Wasm Web 壳
│   ├── iosApp/      # SwiftUI 壳，通过 Shared.framework 调用共享 UI
│   └── harmonyApp/  # ArkTS + C++ N-API 壳及 Hvigor 工程
└── server/          # Ktor + Netty Server
```

依赖方向：`server -> core`、`app.shared -> core`，各平台壳依赖 `app.shared` 或加载其产物。不要引入循环依赖；`core` 保持无 Compose。

`app/shared` 支持 `androidLibrary`、`jvm`、`js`、`wasmJs`、`iosArm64`、`iosSimulatorArm64`、`ohosArm64` 和 `ohosX64`。

## 源码约定

- 公共源码位于 `app/shared/src/commonMain` 和 `core/src/commonMain`。
- 平台专属源码位于对应的 `androidMain`、`iosMain`、`jvmMain`、`jsMain`、`wasmJsMain` 或 `ohosMain`。
- 测试源码位于 `commonTest`、`androidHostTest`、`jvmTest`、`webTest`、`iosTest` 等源码集。
- 格式为 UTF-8、LF、4 空格缩进；构建脚本注释使用中文。
- Compose 资源与 N-API 发布产物不要手动修改。

## 常用命令

Windows 使用 `gradlew.bat`，Linux/macOS 使用 `./gradlew`。

```bash
# 构建或运行
./gradlew :app:androidApp:assembleDebug
./gradlew :app:desktopApp:run
./gradlew :app:desktopApp:hotRun --auto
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
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"

# 发布 HarmonyOS Debug 或 Release 二进制
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
./gradlew :app:shared:publishReleaseBinariesToHarmonyApp
```

发布任务可用 `-PharmonyAppPath=...` 指定壳工程路径，默认发布到 `app/harmonyApp`。

## HarmonyOS 构建

HarmonyOS 构建分两段：Gradle 编译共享模块并发布产物；Hvigor 使用 `app/harmonyApp/entry` 构建 HAP。

调试产物发布到以下路径：

- `libkn.so` 发布到 `app/harmonyApp/entry/libs/<ABI>/`
- `libkn_api.h` 发布到 `app/harmonyApp/entry/src/main/cpp/include/<ABI>/`
- Compose 资源发布到壳工程资源目录

壳工程 bundleName 为 `com.ctaiot.cmp`，入口为 `EntryAbility`，target/compatible SDK 为 `6.0.0(20)`。已使用 DevEco Studio `26.0.0.865` 和 HarmonyOS SDK API 26 验证。

桥接链路：

1. `MainArkUIViewController.kt` 导出 `MainArkUIViewController` C 符号并创建 Compose controller。
2. `napi_init.cpp` 初始化 ArkUI Compose，并向 `entry` 模块注册 controller。
3. `CMakeLists.txt` 按 `OHOS_ARCH` 选择 ABI 下的 `libkn.so`；产物缺失时直接报错。
4. `Index.ets` 加载 `@cpf-kmp-cmp/compose` 的 `Compose` 组件并转发页面生命周期和返回事件。

新增 ABI 时同步修改：`app/shared/build.gradle.kts` 的目标与 `ohosAbiDirs`、`entry/build-profile.json5` 的 `abiFilters`、`entry/libs/<ABI>/` 发布目录。

## 依赖版本解析

根目录 `build.gradle.kts` 对 Android/JVM/JS/Wasm 平台重映射 CPF 制品版本：

- Compose Material3 `1.9.2-1.2.0` 映射为 `1.9.0`
- Compose `1.9.2-1.2.0` 映射为 `1.9.2`
- Lifecycle `2.9.4-1.2.0` 映射为 `2.9.4`
- Coroutines `1.10.2-1.0.0` 映射为 `1.10.2`
- Kotlin `2.2.21-1.2.0` 映射为 `2.2.21`

Native 目标与共享元数据保留 CPF 制品。升级或新增 CPF 依赖时同步维护根目录映射，否则 Android、Desktop 或 Web 平台可能解析不到制品。

## 构建与发布注意点

- `gradle.properties` 的 `rendererBackend` 决定 HarmonyOS 链接库：`fusion-renderer` 为默认，附加绘图、像素图与日志库；`skia` 不附加这些库。
- `kotlin.native.cacheKind=none`；修改 HarmonyOS Native 代码后不要依赖增量缓存。
- `entry/libs/<ABI>/`、`entry/src/main/cpp/include/<ABI>/` 和 Compose 资源目录均为发布产物，不提交、不手动修改。
- Android 签名 Secret 与 iOS 发布 Secret 按 CI 配置注入。
- 捆绑的代理技能位于 `.agents/skills/`，需要匹配任务时使用相应 skill 工具加载。

## 参考

根目录 `README.md` 是面向用户的中文入口。当前只有中文 README；若新增英文、法文、俄文、西班牙文入口，应使用 `README.en.md`、`README.fr.md`、`README.ru.md`、`README.es.md`。