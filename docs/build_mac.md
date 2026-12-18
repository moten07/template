# macOS 编译指南

macOS 上承担全部平台的开发与构建，包括 iOS 原生构建、HarmonyOS 构建，以及供 Linux xtool 使用的 XCFramework 链接。

## 环境要求

- JDK：Gradle 构建使用项目自带的 Gradle wrapper；HarmonyOS 命令行工具 26.0.0 及以上推荐 JDK 21
- Xcode：iOS 应用构建与 XCFramework 链接必需
- Android SDK：构建 Android 目标时必需
- HarmonyOS 命令行工具 macOS 版：从华为开发者网站下载，SDK 已嵌入工具中

## Gradle 命令

在工程根目录执行：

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

## iOS

用 Xcode 打开 `app/iosApp` 运行，Kotlin 侧产物 `Shared.framework` 为静态库。当前 `app/shared/build.gradle.kts` 为每个 iOS target 各生成一个单架构 framework。

供 Linux xtool 使用的 XCFramework 需要引入 `org.jetbrains.kotlin.gradle.framework.XCFramework`，把 framework 加入其中：

```kotlin
val xcf = XCFramework("Shared")
listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
    iosTarget.binaries.framework {
        baseName = "Shared"
        isStatic = true
        xcf.add(this)
    }
}
```

然后在 Xcode 已安装的 macOS 环境执行：

```bash
./gradlew :app:shared:assembleSharedReleaseXCFramework
```

产物在 `app/shared/build/XCFrameworks/release/Shared.xcframework`，拷到 Linux xtool 壳工程的 Frameworks 目录后即可用 `xtool dev` 构建，步骤见 [build_linux.md](build_linux.md) 的 iOS 章节。

## HarmonyOS 构建（两段式，顺序不可颠倒）

第一段：由 Gradle 编译 Kotlin/Native 并发布到壳工程。

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
```

Release 对应 `publishReleaseBinariesToHarmonyApp`。该任务自动依赖 `linkDebugSharedOhosArm64` / `linkDebugSharedOhosX64`，把 `libkn.so`、`libkn_api.h` 按 ABI 拷到 `app/harmonyApp/entry/libs/<abi>/` 与 `entry/src/main/cpp/include/<abi>/`，并把 Compose 资源拷到 `entry/src/main/resources/rawfile/composeResources/`。Debug/Release 写同一目录，切换构建类型前必须重新发布。

第二段：用命令行工具构建 HAP。下载并解压 macOS 版命令行工具后配置环境变量，把解压父目录记为 `COMMANDLINE_TOOL_DIR`：

```bash
export COMMANDLINE_TOOL_DIR=/opt
export PATH=${COMMANDLINE_TOOL_DIR}/command-line-tools/bin:$PATH
export HDC_HOME=${COMMANDLINE_TOOL_DIR}/command-line-tools/sdk/default/openharmony/toolchains
export PATH=$PATH:$HDC_HOME
export NODE_HOME=${COMMANDLINE_TOOL_DIR}/command-line-tools/tool/node
export PATH=$NODE_HOME/bin:$PATH
export DEVECO_SDK_HOME=${COMMANDLINE_TOOL_DIR}/command-line-tools/sdk/default/openharmony
```

配置仓库地址：

```bash
npm config set registry https://repo.huaweicloud.com/repository/npm/
npm config set "@ohos:registry" https://repo.harmonyos.com/npm/
ohpm config set registry https://ohpm.openharmony.cn/ohpm/
ohpm config set strict_ssl false
```

在 `app/harmonyApp` 下构建：

```bash
cd app/harmonyApp
ohpm install --all
(cd entry && ohpm install --all)
hvigorw assembleHap --mode module -p module=entry@default -p product=default -p buildMode=debug --no-daemon
```

未配置 `signingConfigs`，产物为 `entry/build/default/outputs/default/entry-default-unsigned.hap`，无法直接安装到设备。签名材料为 `.p12`、`.cer`、`.p7b`，签名工具在 `${COMMANDLINE_TOOL_DIR}/command-line-tools/sdk/default/openharmony/toolchains/lib/hap-sign-tool.jar`。推送与启动：

```bash
hdc file send <签名后的 hap> data/local/tmp/app.hap
hdc shell bm install -p data/local/tmp/app.hap
hdc shell aa start -a EntryAbility -b com.ctaiot.cmp -m entry
```

DevEco Studio 的模拟器也可用，但不依赖它完成构建。
