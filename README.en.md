[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Difference from the other branches: this is the Kotlin Toolchain branch, built with `project.yaml`, `module.yaml`, and the checked-in `./kotlin` command. The Gradle branch uses Gradle Wrapper, while the cpf branch uses Gradle with CPF artifacts and supports HarmonyOS.

This is a Kotlin Multiplatform + Compose Multiplatform project targeting Android, iOS, Web (JS/Wasm), Desktop (JVM), and a Ktor server.

Core versions are Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0`, and Ktor `3.6.2`; Android uses compile/target SDK `37` and min SDK `24`. The namespace is `com.example.template`.

## Modules

- [`app/iosApp`](./app/iosApp/src) contains the iOS app; the Xcode project is `app/iosApp/module.xcodeproj`.
- [`app/shared`](./app/shared/src) contains shared Compose UI and application logic. Common source is under `src`; platform source is under `src@<platform>`.
- [`app/webUi`](./app/webUi) contains shared JS/Wasm web UI and font resources.
- [`app/webApp`](./app/webApp) is the Wasm entry; [`app/webAppJs`](./app/webAppJs) is the JS entry.
- [`core`](./core/src) contains shared Kotlin business logic.
- [`server`](./server) contains the Ktor server.
- [`app/androidApp`](./app/androidApp) and [`app/desktopApp`](./app/desktopApp) are the Android and Desktop shells.

## Run the applications

Use `./kotlin` on Linux/macOS and `kotlin.bat` on Windows.

- Android signed release AAB: `./kotlin package -m androidApp`
- Desktop: `./kotlin run -m desktopApp`
- Desktop hot reload: `./kotlin run -m desktopApp --compose-hot-reload`
- Server: `./kotlin run -m server`
- Web Wasm: `./kotlin run -m webApp`
- Web JS: `./kotlin build -m webAppJs`, then open the generated `.mjs` under `app/webAppJs/build/tasks/`
- iOS: open `app/iosApp/module.xcodeproj` in Xcode or run `./kotlin run -m iosApp`

List modules and dependencies:

```bash
./kotlin show modules
./kotlin show dependencies
```

## Run tests

- All tests: `./kotlin test`
- shared module: `./kotlin test -m shared`
- server module: `./kotlin test -m server`
- Tests and checks together: `./kotlin check`

## Build notes

Build configuration is in `project.yaml`, module `module.yaml` files, root `libs.versions.toml`, and `common.module-template.yaml`.

Compose resources are under `app/shared/composeResources` and `app/webUi/composeResources`. Android signing uses `app/androidApp/keystore.properties` and `release.keystore`; do not commit those local files.

See [AGENTS.md](./AGENTS.md) and [Kotlin Toolchain](https://kotlin-toolchain.org/dev/) for more information.