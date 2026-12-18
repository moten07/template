这是一个面向 Android、iOS、HarmonyOS、Web、Desktop（JVM）和 Server 的 Kotlin Multiplatform 工程。

* [/app/iosApp](./app/iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/app/shared](./app/shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./app/shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./app/shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./app/shared/src/jvmMain/kotlin)
    folder is the appropriate location.

* [/app/harmonyApp](./app/harmonyApp) 是 HarmonyOS 应用工程，使用 ArkTS 和 C++ N-API 加载 `app/shared` 编译生成的 Compose 界面。

* [/core](./core/src) is for the code that will be shared between all targets in the project.
  The most important subfolder is [commonMain](./core/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/server](./server/src/main/kotlin) is for the Ktor server application.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :app:androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :app:desktopApp:hotRun --auto`
  - Standard run: `./gradlew :app:desktopApp:run`
- Server: `./gradlew :server:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

### HarmonyOS

HAP 构建已使用 DevEco Studio `26.0.0.865` 及其附带的 HarmonyOS SDK API 26 验证。工程的 targetSdkVersion 和 compatibleSdkVersion 为 API 20，鸿蒙应用目标为 `arm64-v8a`。Gradle daemon 使用 Amazon JDK 21，具体配置见 `gradle/gradle-daemon-jvm.properties`。

工程使用 CPF Kotlin `2.2.21-1.2.0`、Compose Multiplatform `1.9.2-1.2.0` 和对应的 `@cpf-kmp-cmp/compose`。Android、Desktop、JS 和 Wasm 的消费配置使用上游依赖；Native 目标与共享元数据使用 CPF 依赖。版本选择集中在根目录 `build.gradle.kts`。

在工程根目录执行：

```powershell
.\gradlew.bat :app:shared:publishDebugBinariesToHarmonyApp
```

该任务将 `libkn.so`、`libkn_api.h` 和处理完成的 Compose 资源发布到 `app/harmonyApp/entry`。Release 使用 `:app:shared:publishReleaseBinariesToHarmonyApp`。两个任务写入同一个宿主目录，生成 HAP 前需要发布对应构建类型的产物。

使用 DevEco Studio 打开 `app/harmonyApp`，安装 OHPM 依赖，选择 `entry` 模块进行编译。应用 bundleName 为 `com.ctaiot.cmp`，入口为 `EntryAbility`；运行前需要配置签名。

命令行构建时，在 `app/harmonyApp` 目录执行以下命令，并将 `$devecoPath` 设置为本机 DevEco Studio 的安装目录：

```powershell
$devecoPath = "C:/Program Files/Huawei/DevEco Studio"
$env:JAVA_HOME = "$devecoPath/jbr"
$env:DEVECO_SDK_HOME = "$devecoPath/sdk"
$env:Path = "$devecoPath/jbr/bin;$devecoPath/tools/node;$devecoPath/tools/ohpm/bin;$env:Path"
& "$devecoPath/tools/ohpm/bin/ohpm.bat" install --all
& "$devecoPath/tools/node/node.exe" "$devecoPath/tools/hvigor/bin/hvigorw.js" --mode module -p module=entry@default -p product=default -p buildMode=debug assembleHap --no-daemon
```

未配置 signingConfigs 时，产物为 `entry/build/default/outputs/default/entry-default-unsigned.hap`。配置签名并连接设备后，可以在 DevEco Studio 中运行 `entry` 模块。

`app/harmonyApp` 由 Hvigor 构建；Gradle 中的共享模块为 `:app:shared`。Android Studio 鸿蒙运行配置中的应用路径填写 `app/harmonyApp`，KMP 模块填写 `app:shared`，发布任务填写 `publishDebugBinariesToHarmonyApp` 或 `publishReleaseBinariesToHarmonyApp`。

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :app:shared:testAndroidHostTest`
- Desktop tests: `./gradlew :app:shared:jvmTest`
- Server tests: `./gradlew :server:test`
- Web tests:
  - Wasm target: `./gradlew :app:shared:wasmJsTest`
  - JS target: `./gradlew :app:shared:jsTest`
- iOS tests: `./gradlew :app:shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com.cn/en-us/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).