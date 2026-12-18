# HarmonyOS 电脑编译指南

HarmonyOS 电脑（鸿蒙电脑）指运行 HarmonyOS 的华为电脑，包括 HUAWEI MateBook Pro、MateBook Fold 非凡大师、MateBook 14 鸿蒙版、MateBook Pro S 等机型。系统要求 HarmonyOS 7.0.0.107 及以上，内存 16 GB 及以上，硬盘 100 GB 及以上。

本项目在鸿蒙电脑上的构建分为两部分：HarmonyOS HAP 构建由鸿蒙电脑版 DevEco Studio 或命令行工具完成；Gradle 各平台构建需要 JDK，在"融合开发引擎"提供的 openEuler Linux 环境中执行。

## 环境准备

### DevEco Studio 鸿蒙电脑版

在鸿蒙电脑的应用市场中进入"我的 → 应用尝鲜"，选择"DevEco Studio"安装。当前为公测版本，提供代码编辑、编译构建、运行调试与多设备预览能力。鸿蒙电脑本身即运行环境，无需安装模拟器，调试窗口可切换手机、平板、折叠屏等产品形态。

DevEco CLI 与 DevEco Code 通过 npm 安装：

```bash
npm install -g @deveco/deveco-cli
npm install -g @deveco/deveco-code
```

鸿蒙电脑版 DevEco CLI 仅提供尝鲜版，命令为 `devecocli`。

### 融合开发引擎

鸿蒙电脑原生环境没有标准 JDK，Gradle 构建需要在 Linux 环境中执行。从应用市场安装"融合开发引擎"，一键启动后进入 openEuler Linux shell。工程目录放在与鸿蒙原生环境共享的文件夹中，两个环境通过共享文件夹交换数据。

在融合开发引擎中安装 JDK 21，并确认 `java -version` 可用。后续 Gradle 命令均在该 Linux shell 中执行。

### 鸿蒙命令行工具（可选）

命令行工具可从华为开发者网站下载 HarmonyOS 电脑版 `commandline-tools-harmonyos-xxx.tar.gz`。解压后在鸿蒙电脑的 shell（配置文件为 `~/.zshrc`）中配置：

```bash
export COMMAND_LINE_TOOL_PATH=<解压路径>/command-line-tools
export PATH=$COMMAND_LINE_TOOL_PATH/bin:$COMMAND_LINE_TOOL_PATH/node/bin:$PATH
npm config set prefix /storage/Users/currentUser/npm
export PATH=/storage/Users/currentUser/npm/bin:$PATH
```

`source ~/.zshrc` 后执行 `node -v`、`hvigorw -v`、`ohpm -v` 确认可用。若已安装 DevEco Studio，Node 路径为 `/data/service/hnp/hmos-clt.org/hmos-clt_x.x.x/node/bin`，`x.x.x` 按实际版本号替换。

配置仓库地址：

```bash
npm config set registry https://repo.huaweicloud.com/repository/npm/
npm config set "@ohos:registry" https://repo.harmonyos.com/npm/
ohpm config set registry https://ohpm.openharmony.cn/ohpm/
ohpm config set strict_ssl false
```

## HarmonyOS 构建（两段式，顺序不可颠倒）

### 第一段：Gradle 发布产物

在融合开发引擎的 Linux shell 中，从工程根目录执行：

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
```

Release 对应 `publishReleaseBinariesToHarmonyApp`。该任务自动依赖 `linkDebugSharedOhosArm64` / `linkDebugSharedOhosX64`，把 `libkn.so`、`libkn_api.h` 按 ABI 拷到 `app/harmonyApp/entry/libs/<abi>/` 与 `entry/src/main/cpp/include/<abi>/`，并把 Compose 资源拷到 `entry/src/main/resources/rawfile/composeResources/`。Debug/Release 写同一目录，切换构建类型前必须重新发布。

### 第二段：构建 HAP

在鸿蒙电脑的 shell 或融合开发引擎中进入 `app/harmonyApp` 执行：

```bash
cd app/harmonyApp
ohpm install --all
(cd entry && ohpm install --all)
hvigorw assembleHap --mode module -p module=entry@default -p product=default -p buildMode=debug --no-daemon
```

也可以在鸿蒙电脑版 DevEco Studio 中打开 `app/harmonyApp`，用图形界面完成构建、运行与调试。

产物为 `entry/build/default/outputs/default/entry-default-unsigned.hap`。安装到真机需要签名，签名材料为 `.p12`、`.cer`、`.p7b`，签名工具在 `${COMMAND_LINE_TOOL_PATH}/sdk/default/openharmony/toolchains/lib/hap-sign-tool.jar`。推送与启动：

```bash
hdc file send <签名后的 hap> data/local/tmp/app.hap
hdc shell bm install -p data/local/tmp/app.hap
hdc shell aa start -a EntryAbility -b com.ctaiot.cmp -m entry
```

## 其他平台的 Gradle 构建

Android、Desktop、Web、Server 的构建与测试在融合开发引擎的 Linux shell 中执行，命令与 [build_linux.md](build_linux.md) 的"公共 Gradle 命令"一致。Android 目标需要 Android SDK，配置到该 Linux 环境中。

## iOS

鸿蒙电脑上没有 Xcode，iOS 构建放到 macOS 或标准 Linux 环境：XCFramework 的生成见 [build_mac.md](build_mac.md) 的 iOS 章节，xtool 构建 SwiftPM 壳工程见 [build_linux.md](build_linux.md) 的 iOS 章节。

## 说明

- 鸿蒙电脑版 DevEco Studio、DevEco Code、DevEco CLI 当前处于公测阶段，界面与命令可能调整，以应用市场内的版本与华为开发者官网文档为准。
- 融合开发引擎内置 openEuler，暂不支持更换为其他 Linux 发行版。
- 工程路径的每一级目录不能以 `.` 开头，避免构建时模块代码和配置文件被当作资源打包。
