# Linux 编译指南

Linux 上承担共享代码、Android、Desktop、Web、Server 的全部开发与测试，以及 HarmonyOS 第一段发布和 iOS 构建。公共要求是 JDK 与项目自带的 Gradle wrapper；Android 部分另需 Android SDK。

## 公共 Gradle 命令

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
./gradlew :server:test

# 只跑单个测试类
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

`iosSimulatorArm64Test` 依赖 iOS 模拟器运行时，Linux 上无法执行，放到 macOS 环境运行。

## 一次性准备

HarmonyOS 命令行工具从华为开发者网站下载 Linux 版 `commandline-tools-linux-xxx.zip`，解压后把所在父目录记为 `COMMANDLINE_TOOL_DIR`：

```bash
export COMMANDLINE_TOOL_DIR=/opt
export PATH=${COMMANDLINE_TOOL_DIR}/command-line-tools/bin:$PATH
export HDC_HOME=${COMMANDLINE_TOOL_DIR}/command-line-tools/sdk/default/openharmony/toolchains
export PATH=$PATH:$HDC_HOME
export NODE_HOME=${COMMANDLINE_TOOL_DIR}/command-line-tools/tool/node
export PATH=$NODE_HOME/bin:$PATH
export DEVECO_SDK_HOME=${COMMANDLINE_TOOL_DIR}/command-line-tools/sdk/default/openharmony
```

26.0.0 及以上版本的命令行工具推荐 JDK 21，SDK 已嵌入命令行工具，无需单独下载。配置仓库地址：

```bash
npm config set registry https://repo.huaweicloud.com/repository/npm/
npm config set "@ohos:registry" https://repo.harmonyos.com/npm/
ohpm config set registry https://ohpm.openharmony.cn/ohpm/
ohpm config set strict_ssl false
```

工程路径的每一级目录不能以 `.` 开头，否则构建时模块代码和配置文件会被当作资源打包。Linux 文件系统大小写敏感，建议在 `app/harmonyApp/build-profile.json5` 的 `buildOption.strictMode` 中打开 `caseSensitiveCheck`。纹理压缩场景需要 `libgl1-mesa-dev`（Ubuntu/Debian）或 `mesa-libGL-devel`（CentOS/RHEL）。

## iOS：xtool

`app/iosApp` 当前是 Xcode 项目，xtool 只构建 SwiftPM 项目，需要另建 SwiftPM 壳工程承载现有 SwiftUI 源码：`Package.swift`、`xtool.yml`、`Sources/<TargetName>/`。`xtool.yml` 中填写自己 Apple 账号下的 `bundleID`。

Swift 工具链从 swift.org 的 Linux 安装页获取，版本按 xtool 安装指南选择。xtool 与 USB 桥接安装：

```bash
curl -fL "https://github.com/xtool-org/xtool/releases/latest/download/xtool-$(uname -m).AppImage" -o xtool
chmod +x xtool && sudo mv xtool /usr/local/bin/
sudo apt install -y usbmuxd
```

首次需要从 developer.apple.com 下载 `Xcode.xip`，用于提取 Darwin SDK：

```bash
xtool setup      # 登录 Apple 账号，并指定 Xcode.xip 路径
swift sdk list   # 确认列出 darwin
```

Kotlin 侧在 Linux 上编译 iOS 源码：

```bash
./gradlew :app:shared:compileKotlinIosArm64
```

framework 的链接需要 Apple SDK。当前 `app/shared/build.gradle.kts` 为每个 iOS target 生成单架构的静态 `Shared.framework`；xtool 路径需要 XCFramework，引入 `org.jetbrains.kotlin.gradle.framework.XCFramework`，把 framework 加入其中：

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

XCFramework 的链接在 macOS 环境完成，步骤见 [build_mac.md](build_mac.md) 的 iOS 章节。把生成的 `Shared.xcframework` 放到 SwiftPM 壳工程的 Frameworks 目录，与 Swift 源码保持同一个提交。构建、签名、安装到真机：

```bash
cd <SwiftPM 壳工程目录>
xtool dev
```

限制：Linux 上 xtool 不支持 asset catalogs、app intents、storyboards，现有 `Assets.xcassets` 需要改成直接的图片资源；没有模拟器，需要 iOS 17 及以上真机通过 USB 连接；免费 Apple 账号签名 7 天过期，重新执行 `xtool dev` 即可。

## HarmonyOS：命令行工具二段构建

第一段在 Linux 上由 Gradle 发布产物：

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
```

Release 对应 `publishReleaseBinariesToHarmonyApp`。该任务自动依赖 `linkDebugSharedOhosArm64` / `linkDebugSharedOhosX64`，把 `libkn.so`、`libkn_api.h` 按 ABI 拷到 `app/harmonyApp/entry/libs/<abi>/` 与 `entry/src/main/cpp/include/<abi>/`，并把 Compose 资源拷到 `entry/src/main/resources/rawfile/composeResources/`。Debug/Release 写同一目录，切换构建类型前必须重新发布。

第二段安装工程与模块依赖并构建 HAP：

```bash
cd app/harmonyApp
ohpm install --all
(cd entry && ohpm install --all)
hvigorw assembleHap --mode module -p module=entry@default -p product=default -p buildMode=debug --no-daemon
```

产物为 `entry/build/default/outputs/default/entry-default-unsigned.hap`。安装到真机需要签名，签名工具在 `${COMMANDLINE_TOOL_DIR}/command-line-tools/sdk/default/openharmony/toolchains/lib/hap-sign-tool.jar`，签名材料为 `.p12`、`.cer`、`.p7b`。推送与启动：

```bash
hdc file send <签名后的 hap> data/local/tmp/app.hap
hdc shell bm install -p data/local/tmp/app.hap
hdc shell aa start -a EntryAbility -b com.ctaiot.cmp -m entry
```

DevEco Studio 自带的模拟器在 Linux 上不可用，真机调试用工具链里的 `hdc`。
