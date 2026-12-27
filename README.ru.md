[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Отличие от других веток: это ветка Kotlin Toolchain, сборка выполняется через `project.yaml`, `module.yaml` и `./kotlin`. Ветка Gradle использует Gradle Wrapper, а ветка cpf использует Gradle с CPF-артефактами и поддерживает HarmonyOS.

Это проект Kotlin Multiplatform + Compose Multiplatform для Android, iOS, Web (JS/Wasm), Desktop (JVM) и сервера Ktor.

Основные версии: Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0`, Ktor `3.6.2`; Android использует compile/target SDK `37` и min SDK `24`. Пространство имён: `com.example.template`.

## Модули

- [`app/iosApp`](./app/iosApp/src) содержит iOS-приложение; Xcode-проект находится в `app/iosApp/module.xcodeproj`.
- [`app/shared`](./app/shared/src) содержит общий Compose UI и общую логику. Общий исходный код находится в `src`, платформенный — в `src@<platform>`.
- [`app/webUi`](./app/webUi) содержит общий UI JS/Wasm и шрифты.
- [`app/webApp`](./app/webApp) — точка входа Wasm; [`app/webAppJs`](./app/webAppJs) — точка входа JS.
- [`core`](./core/src) содержит общую Kotlin-бизнеслогику.
- [`server`](./server) содержит сервер Ktor.
- [`app/androidApp`](./app/androidApp) и [`app/desktopApp`](./app/desktopApp) являются оболочками Android и Desktop.

## Запуск приложений

В Linux/macOS используйте `./kotlin`, в Windows — `kotlin.bat`.

- Подписанный Android AAB: `./kotlin package -m androidApp`
- Desktop: `./kotlin run -m desktopApp`
- Горячая перезагрузка Desktop: `./kotlin run -m desktopApp --compose-hot-reload`
- Сервер: `./kotlin run -m server`
- Web Wasm: `./kotlin run -m webApp`
- Web JS: `./kotlin build -m webAppJs`, затем откройте `.mjs` из `app/webAppJs/build/tasks/`
- iOS: откройте `app/iosApp/module.xcodeproj` в Xcode или выполните `./kotlin run -m iosApp`

Просмотр модулей и зависимостей:

```bash
./kotlin show modules
./kotlin show dependencies
```

## Тесты

- Все тесты: `./kotlin test`
- Модуль shared: `./kotlin test -m shared`
- Модуль server: `./kotlin test -m server`
- Тесты и проверки: `./kotlin check`

## Сведения о сборке

Конфигурация находится в `project.yaml`, файлах `module.yaml`, корневом `libs.versions.toml` и `common.module-template.yaml`.

Compose-ресурсы находятся в `app/shared/composeResources` и `app/webUi/composeResources`. Подпись Android использует `app/androidApp/keystore.properties` и `release.keystore`; не добавляйте эти локальные файлы в Git.

Дополнительные сведения: [AGENTS.md](./AGENTS.md), [Kotlin Toolchain](https://kotlin-toolchain.org/dev/).