[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Difference from the other branches: this is the CPF community branch, built with Gradle. Android, Desktop, JS, and Wasm use upstream artifacts, native and shared metadata use CPF artifacts, and HarmonyOS is also supported. The template branch lacks HarmonyOS; the kotlinToolchain branch uses the Kotlin Toolchain instead of Gradle.

This is a Kotlin Multiplatform + Compose Multiplatform project targeting Android, iOS, HarmonyOS, Web (JS/Wasm), Desktop (JVM), and a Ktor server.

Core versions are Kotlin `2.2.21-1.2.0`, Compose Multiplatform `1.9.2-1.2.0`, Material3 `1.9.2-1.2.0`, Ktor `3.2.3`, and AGP `8.11.1`; Android uses compile/target SDK `37` and min SDK `24`.

## Modules

- [`app/iosApp`](./app/iosApp/iosApp) contains the iOS SwiftUI shell, which loads shared UI through `Shared.framework`.
- [`app/shared`](./app/shared/src) contains shared Compose UI, application logic, and expect/actual declarations.
- [`app/harmonyApp`](./app/harmonyApp) contains the HarmonyOS ArkTS + C++ N-API shell and Hvigor project.
- [`core`](./core/src) contains shared pure Kotlin logic.
- [`server`](./server/src/main/kotlin) contains the Ktor server.
- [`app/androidApp`](./app/androidApp) and [`app/desktopApp`](./app/desktopApp) are the Android and Desktop shells.
- [`app/webApp`](./app/webApp) contains the JS/Wasm web entry points.

## Run the applications

Use `./gradlew` on Linux/macOS and `gradlew.bat` on Windows.

- Android: `./gradlew :app:androidApp:assembleDebug`
- Desktop: `./gradlew :app:desktopApp:run`
- Desktop hot reload: `./gradlew :app:desktopApp:hotRun --auto`
- Server: `./gradlew :server:run`
- Web Wasm: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS: `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS: open `app/iosApp` in Xcode.

## Run tests

- Android: `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM: `./gradlew :app:shared:jvmTest`
- Server: `./gradlew :server:test`
- Web Wasm: `./gradlew :app:shared:wasmJsTest`
- Web JS: `./gradlew :app:shared:jsTest`
- iOS: `./gradlew :app:shared:iosSimulatorArm64Test`

Run one JVM test class with:

```bash
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

## HarmonyOS

HarmonyOS builds use two stages: Gradle publishes the shared-module binaries; Hvigor builds the HAP from `app/harmonyApp/entry`.

Publish debug or release binaries with:

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
./gradlew :app:shared:publishReleaseBinariesToHarmonyApp
```

These tasks publish to `app/harmonyApp` by default. Use `-PharmonyAppPath=...` to select another shell project. Generated binaries, ABI headers, and Compose resources must not be edited or committed.

Open `app/harmonyApp` in DevEco Studio, install OHPM dependencies, and run the `entry` module. The setup has been verified with DevEco Studio `26.0.0.865` and HarmonyOS SDK API 26. The bundleName is `com.ctaiot.cmp`, and the entry ability is `EntryAbility`.

Build environment guides:

- [`docs/build_win.md`](./docs/build_win.md)
- [`docs/build_mac.md`](./docs/build_mac.md)
- [`docs/build_linux.md`](./docs/build_linux.md)
- [`docs/build_harmony.md`](./docs/build_harmony.md)

## Dependency mapping

The root `build.gradle.kts` maps CPF versions to upstream versions on Android/JVM/JS/Wasm: Compose `1.9.2-1.2.0` to `1.9.2`, Lifecycle `2.9.4-1.2.0` to `2.9.4`, Coroutines `1.10.2-1.0.0` to `1.10.2`, and Kotlin `2.2.21-1.2.0` to `2.2.21`. Native targets and shared metadata keep CPF artifacts.

See [AGENTS.md](./AGENTS.md) for repository conventions.