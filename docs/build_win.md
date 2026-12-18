# Windows 编译指南

Windows 上承担共享代码、Android、Desktop、Web、Server 的全部开发与测试，以及 HarmonyOS 二段式构建。iOS 在 WSL2 中走 xtool 路径，步骤与 Linux 相同，见 [build_linux.md](build_linux.md) 的 iOS 章节。

## 环境要求

- JDK：Gradle 构建使用项目自带的 Gradle wrapper；HarmonyOS 命令行工具 26.0.0 及以上推荐 JDK 21
- Android SDK：构建 Android 目标时必需
- DevEco Studio：HarmonyOS 第二段构建使用其自带的 ohpm 与 hvigor 工具链，当前验证版本为 `26.0.0.865`，SDK API 26
- WSL2 与 xtool：构建 iOS 时在 WSL2 内执行 Linux 流程

## Gradle 命令

在工程根目录用 `gradlew.bat`：

```bat
gradlew.bat :app:androidApp:assembleDebug
gradlew.bat :app:desktopApp:run
gradlew.bat :app:desktopApp:hotRun --auto        :: 热重载
gradlew.bat :server:run
gradlew.bat :app:webApp:wasmJsBrowserDevelopmentRun
gradlew.bat :app:webApp:jsBrowserDevelopmentRun
```

测试：

```bat
gradlew.bat :app:shared:testAndroidHostTest
gradlew.bat :app:shared:jvmTest
gradlew.bat :app:shared:jsTest
gradlew.bat :app:shared:wasmJsTest
gradlew.bat :app:shared:iosSimulatorArm64Test
gradlew.bat :server:test
```

只跑单个测试类：

```bat
gradlew.bat :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

## HarmonyOS 构建（两段式，顺序不可颠倒）

第一段：由 Gradle 编译 Kotlin/Native 并发布到壳工程。

```bat
gradlew.bat :app:shared:publishDebugBinariesToHarmonyApp
```

Release 对应 `publishReleaseBinariesToHarmonyApp`。该任务自动依赖 `linkDebugSharedOhosArm64` / `linkDebugSharedOhosX64`，把 `libkn.so`、`libkn_api.h` 按 ABI 拷到 `app/harmonyApp/entry/libs/<abi>/` 与 `entry/src/main/cpp/include/<abi>/`，并把 Compose 资源拷到 `entry/src/main/resources/rawfile/composeResources/`。Debug/Release 写同一目录，切换构建类型前必须重新发布。

第二段：用 DevEco Studio 自带的工具链构建 HAP，在 PowerShell 中进入 `app/harmonyApp` 执行：

```powershell
$devecoPath = "C:/Program Files/Huawei/DevEco Studio"
$env:JAVA_HOME = "$devecoPath/jbr"
$env:DEVECO_SDK_HOME = "$devecoPath/sdk"
$env:Path = "$devecoPath/jbr/bin;$devecoPath/tools/node;$devecoPath/tools/ohpm/bin;$env:Path"
& "$devecoPath/tools/ohpm/bin/ohpm.bat" install --all
& "$devecoPath/tools/node/node.exe" "$devecoPath/tools/hvigor/bin/hvigorw.js" --mode module -p module=entry@default -p product=default -p buildMode=debug assembleHap --no-daemon
```

未配置 `signingConfigs`，产物为 `entry/build/default/outputs/default/entry-default-unsigned.hap`，无法直接安装到设备。签名材料为 `.p12`、`.cer`、`.p7b`，签名工具在 `${devecoPath}/sdk/default/openharmony/toolchains/lib/hap-sign-tool.jar`。推送与启动使用 `${devecoPath}/sdk/default/openharmony/toolchains/hdc.exe`。

## iOS

Xcode 仅存在于 macOS，Windows 上通过 WSL2 使用 xtool 构建 iOS。SwiftPM 壳工程、Darwin SDK 准备、XCFramework 链接与 `xtool dev` 的步骤见 [build_linux.md](build_linux.md) 的 iOS 章节；XCFramework 链接需要在 macOS 环境完成，见 [build_mac.md](build_mac.md) 的 iOS 章节。
