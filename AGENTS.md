当前与其他分支的差别：这是 Gradle 分支，使用 Gradle Wrapper、Gradle/Kotlin 插件构建；不使用 Kotlin Toolchain，也不包含 CPF 定制制品和 HarmonyOS 支持。kotlinToolchain 分支改用 ./kotlin；cpf 分支使用 Gradle 与 CPF 制品，并支持 HarmonyOS。

## 项目概况

这是一个 Kotlin Multiplatform + Compose Multiplatform 工程，共享一套 UI，面向 Android、iOS、Web（JS/Wasm）、Desktop（JVM）和 Ktor Server。

包名根为 `com.example.template`。依赖版本以 `gradle/libs.versions.toml` 为准：

- Kotlin `2.5.0`，Compose Multiplatform `1.13.0`，Material3 `1.13.0`，Ktor `3.6.2`，AGP `9.4.0`
- Android `compileSdk` / `targetSdk` 为 `37`，`minSdk` 为 `24`
- Gradle Wrapper 为 `9.9.3`（`gradle/wrapper/gradle-wrapper.properties`）
- Gradle Daemon JVM 为 `25`（`gradle/gradle-daemon-jvm.properties`）
- 仓库可通过腾讯 Maven 镜像解析 Google 制品，详见 `settings.gradle.kts`

所有构建、运行、测试和打包都通过根目录 `./gradlew` 执行；仓库中没有 Make、npm 或 Cargo 脑外脚本。

## 模块布局

```text
template/
├── core/            # 纯 KMP 公共逻辑，无 Compose UI
├── app/
│   ├── shared/      # Compose UI 与公共应用逻辑；依赖 core
│   ├── androidApp/  # Android 壳；依赖 app.shared
│   ├── desktopApp/  # JVM Desktop 壳；依赖 app.shared
│   ├── webApp/      # JS/Wasm Web 壳；依赖 app.shared
│   └── iosApp/      # Swift/UIKit 壳；在 Xcode 中构建
└── server/          # Ktor JVM Server；依赖 core
```

依赖方向：`server -> core`、`app.shared -> core`、Android/Desktop/Web 壳 -> `app.shared`。不要引入循环依赖；`core` 保持无 Compose，以便服务端复用。

## 源码约定

- `core/src/commonMain` 存放跨平台业务逻辑；平台代码按需放入 `androidMain`、`iosMain`、`jvmMain`、`jsMain` 或 `wasmJsMain`。
- `app/shared/src` 包含 `commonMain`、各平台源码集及对应测试源码集。
- 平台无关的 Compose 与应用逻辑放入 `commonMain`；仅平台专属 API 放入目标源码集。
- Compose 资源位于 `app/shared/src/commonMain/composeResources`；生成文件位于构建目录，不要手动修改。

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

# iOS 使用 Xcode 打开 app/iosApp

# 测试
./gradlew :app:shared:testAndroidHostTest
./gradlew :app:shared:jvmTest
./gradlew :app:shared:wasmJsTest
./gradlew :app:shared:jsTest
./gradlew :app:shared:iosSimulatorArm64Test
./gradlew :server:test

# 单个 JVM 测试类或方法
./gradlew :app:shared:jvmTest --tests "com.example.template.MyTest"
./gradlew :server:test --tests "com.example.template.MyServerTest"
```

## 构建与发布

- `.github/workflows/Android.yml`、`desktop.yml`、`iOS.yml` 是可复用构建。
- `ReleaseUploads.yml` 在 `v*` 标签触发，上传 Android APK 和 Desktop AppImage。
- Android 签名依赖仓库 Secrets：`ANDROID_KEY_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。
- iOS 构建与发布依赖证书和 App Store 上传 Secrets。
- `local.properties` 保存本机 Android SDK 路径，已忽略，不要提交。
- 不手动修改 `gradle/gradle-daemon-jvm.properties`；使用 `./gradlew updateDaemonJvm` 更新。

## 维护约定

- `settings.gradle.kts` 使用类型安全项目访问器；模块间引用使用 `projects.<path>`。
- Gradle 配置缓存和构建缓存已启用；修改 Gradle 配置后应禁用或清理缓存进行验证。
- 修改依赖版本时同步更新 `gradle/libs.versions.toml` 与受影响的构建脚本。
- 捆绑的代理技能位于 `.agents/skills/`，需要匹配任务时使用相应 skill 工具加载。

## 参考

根目录 `README.md` 是面向用户的中文入口；英文、法文、俄文、西班牙文入口分别为 `README.en.md`、`README.fr.md`、`README.ru.md`、`README.es.md`。