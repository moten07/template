[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Отличие от других веток: это версия сообщества CPF, сборка выполняется через Gradle. Android, Desktop, JS и Wasm используют upstream-артефакты, Native и общие метаданные используют CPF-артефакты, а также поддерживается HarmonyOS. Ветка template не поддерживает HarmonyOS; ветка kotlinToolchain использует Kotlin Toolchain вместо Gradle.

Это проект Kotlin Multiplatform + Compose Multiplatform для Android, iOS, HarmonyOS, Web (JS/Wasm), Desktop (JVM) и сервера Ktor.

Основные версии: Kotlin `2.2.21-1.2.0`, Compose Multiplatform `1.9.2-1.2.0`, Material3 `1.9.2-1.2.0`, Ktor `3.2.3`, AGP `8.11.1`; Android использует compile/target SDK `37` и min SDK `24`.

## Модули

- [`app/iosApp`](./app/iosApp/iosApp) содержит оболочку iOS на SwiftUI и загружает общий UI через `Shared.framework`.
- [`app/shared`](./app/shared/src) содержит общий Compose UI, логику и объявления expect/actual.
- [`app/harmonyApp`](./app/harmonyApp) содержит оболочку HarmonyOS на ArkTS + C++ N-API и проект Hvigor.
- [`core`](./core/src) содержит общую чистую Kotlin-логику без Compose.
- [`server`](./server/src/main/kotlin) содержит сервер Ktor.
- [`app/androidApp`](./app/androidApp) и [`app/desktopApp`](./app/desktopApp) являются оболочками Android и Desktop.
- [`app/webApp`](./app/webApp) содержит точки входа JS/Wasm.

## Запуск приложений

В Linux/macOS используйте `./gradlew`, в Windows — `gradlew.bat`.

- Android: `./gradlew :app:androidApp:assembleDebug`
- Desktop: `./gradlew :app:desktopApp:run`
- Горячая перезагрузка Desktop: `./gradlew :app:desktopApp:hotRun --auto`
- Сервер: `./gradlew :server:run`
- Web Wasm: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS: `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS: откройте `app/iosApp` в Xcode.

## Тесты

- Android: `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM: `./gradlew :app:shared:jvmTest`
- Сервер: `./gradlew :server:test`
- Web Wasm: `./gradlew :app:shared:wasmJsTest`
- Web JS: `./gradlew :app:shared:jsTest`
- iOS: `./gradlew :app:shared:iosSimulatorArm64Test`

Запуск одного JVM-теста:

```bash
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

## HarmonyOS

Сборка HarmonyOS состоит из двух этапов: Gradle публикует бинарные файлы общего модуля, а Hvigor собирает HAP из `app/harmonyApp/entry`.

Публикация Debug или Release-бинарных файлов:

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
./gradlew :app:shared:publishReleaseBinariesToHarmonyApp
```

По умолчанию задачи публикуют файлы в `app/harmonyApp`. Параметр `-PharmonyAppPath=...` задаёт другой путь оболочки. Сгенерированные бинарные файлы, заголовки ABI и Compose-ресурсы нельзя вручную изменять или добавлять в Git.

Откройте `app/harmonyApp` в DevEco Studio, установите зависимости OHPM и запустите модуль `entry`. Конфигурация проверена с DevEco Studio `26.0.0.865` и HarmonyOS SDK API 26. bundleName: `com.ctaiot.cmp`, entry: `EntryAbility`.

Руководства по среде сборки:

- [`docs/build_win.md`](./docs/build_win.md)
- [`docs/build_mac.md`](./docs/build_mac.md)
- [`docs/build_linux.md`](./docs/build_linux.md)
- [`docs/build_harmony.md`](./docs/build_harmony.md)

## Соответствие зависимостей

Корневой `build.gradle.kts` сопоставляет CPF-версии с upstream-версиями для Android/JVM/JS/Wasm: Compose `1.9.2-1.2.0` в `1.9.2`, Lifecycle `2.9.4-1.2.0` в `2.9.4`, Coroutines `1.10.2-1.0.0` в `1.10.2`, Kotlin `2.2.21-1.2.0` в `2.2.21`. Native-цели и общие метаданные сохраняют CPF-артефакты.

Соглашения репозитория описаны в [AGENTS.md](./AGENTS.md).