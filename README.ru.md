[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Отличие от других веток: это ветка Gradle, сборка выполняется через Gradle Wrapper. Ветка kotlinToolchain использует Kotlin Toolchain и `./kotlin`, а ветка cpf использует CPF-артефакты и поддерживает HarmonyOS.

Это проект Kotlin Multiplatform + Compose Multiplatform для Android, iOS, Web (JS/Wasm), Desktop (JVM) и сервера Ktor.

Корневое пространство имён: `com.example.template`. Основные версии: Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0`, Ktor `3.6.2`, AGP `9.4.0`; Android использует compile/target SDK `37` и min SDK `24`.

## Модули

- [`app/iosApp`](./app/iosApp) содержит точку входа Swift/UIKit для iOS; открывайте проект в Xcode.
- [`app/shared`](./app/shared/src) содержит общий Compose UI и общую логику приложения. `commonMain` общая для всех платформ, остальные папки содержат платформенный код.
- [`core`](./core/src) содержит общую Kotlin-бизнеслогику, в основном в `commonMain`.
- [`server`](./server/src/main/kotlin) содержит серверное приложение Ktor.
- [`app/androidApp`](./app/androidApp) и [`app/desktopApp`](./app/desktopApp) являются оболочками Android и Desktop.
- [`app/webApp`](./app/webApp) содержит точки входа для JS/Wasm.

## Запуск приложений

В Linux/macOS используйте `./gradlew`, в Windows — `gradlew.bat`.

- Android: `./gradlew :app:androidApp:assembleDebug`
- Desktop: `./gradlew :app:desktopApp:run`
- Горячая перезагрузка Desktop: `./gradlew :app:desktopApp:hotRun --auto`
- Сервер: `./gradlew :server:run`
- Web Wasm: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS: `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS: откройте [`app/iosApp`](./app/iosApp) в Xcode.

Создание артефактов разработки Wasm:

```bash
./gradlew :app:webApp:wasmJsBrowserDevelopmentExecutableDistribution
```

Артефакты находятся в `app/webApp/build/dist/wasmJs/developmentExecutable`.

## Тесты

- Android: `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM: `./gradlew :app:shared:jvmTest`
- Сервер: `./gradlew :server:test`
- Web Wasm: `./gradlew :app:shared:wasmJsTest`
- Web JS: `./gradlew :app:shared:jsTest`
- iOS: `./gradlew :app:shared:iosSimulatorArm64Test`

Запуск одного JVM-теста через `--tests`:

```bash
./gradlew :app:shared:jvmTest --tests "com.example.template.MyTest"
./gradlew :server:test --tests "com.example.template.MyServerTest"
```

## Сведения о сборке

Версия Gradle Wrapper — `9.9.3`. Демон Gradle использует JDK `25` через `gradle/gradle-daemon-jvm.properties`; обновляйте файл командой `./gradlew updateDaemonJvm`, а не вручную.

`local.properties` содержит локальный путь Android SDK и исключён из Git; не добавляйте его в репозиторий.

Дополнительные сведения: [AGENTS.md](./AGENTS.md), [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/get-started.html), [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform), [Kotlin/Wasm](https://kotl.in/wasm/).