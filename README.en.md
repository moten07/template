[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Difference from the other branches: this is the Gradle branch, built with the Gradle Wrapper. The kotlinToolchain branch uses the Kotlin Toolchain `./kotlin` command, while the cpf branch uses CPF artifacts and supports HarmonyOS.

This is a Kotlin Multiplatform + Compose Multiplatform project targeting Android, iOS, Web (JS/Wasm), Desktop (JVM), and a Ktor server.

The package namespace is `com.example.template`. Core versions are Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0`, Ktor `3.6.2`, and AGP `9.4.0`; Android uses compile/target SDK `37` and min SDK `24`.

## Modules

- [`app/iosApp`](./app/iosApp) contains the iOS Swift/UIKit entry point; open it in Xcode.
- [`app/shared`](./app/shared/src) contains shared Compose UI and application logic. `commonMain` is common to all targets; platform folders contain target-specific code.
- [`core`](./core/src) contains shared Kotlin business logic, mainly under `commonMain`.
- [`server`](./server/src/main/kotlin) contains the Ktor server.
- [`app/androidApp`](./app/androidApp) and [`app/desktopApp`](./app/desktopApp) are the Android and Desktop application shells.
- [`app/webApp`](./app/webApp) contains the JS/Wasm web entry points.

## Run the applications

Use `./gradlew` on Linux/macOS and `gradlew.bat` on Windows.

- Android: `./gradlew :app:androidApp:assembleDebug`
- Desktop: `./gradlew :app:desktopApp:run`
- Desktop hot reload: `./gradlew :app:desktopApp:hotRun --auto`
- Server: `./gradlew :server:run`
- Web Wasm: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS: `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS: open [`app/iosApp`](./app/iosApp) in Xcode.

Generate Wasm development artifacts with:

```bash
./gradlew :app:webApp:wasmJsBrowserDevelopmentExecutableDistribution
```

Artifacts are written to `app/webApp/build/dist/wasmJs/developmentExecutable`.

## Run tests

- Android: `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM: `./gradlew :app:shared:jvmTest`
- Server: `./gradlew :server:test`
- Web Wasm: `./gradlew :app:shared:wasmJsTest`
- Web JS: `./gradlew :app:shared:jsTest`
- iOS: `./gradlew :app:shared:iosSimulatorArm64Test`

Run one JVM test class or method with `--tests`:

```bash
./gradlew :app:shared:jvmTest --tests "com.example.template.MyTest"
./gradlew :server:test --tests "com.example.template.MyServerTest"
```

## Build notes

The Gradle Wrapper is `9.9.3`. The Gradle daemon uses JDK `25` through `gradle/gradle-daemon-jvm.properties`; update it with `./gradlew updateDaemonJvm` instead of editing the generated file.

`local.properties` contains the local Android SDK path and is ignored by Git; do not commit it.

See [AGENTS.md](./AGENTS.md), [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/get-started.html), [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform), and [Kotlin/Wasm](https://kotl.in/wasm/) for more information.