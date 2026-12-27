[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Diferencia respecto a las otras ramas: esta es la rama comunitaria CPF y usa Gradle. Android, Desktop, JS y Wasm usan artefactos upstream, los objetivos Native y los metadatos compartidos usan artefactos CPF, y también admite HarmonyOS. La rama template no admite HarmonyOS; la rama kotlinToolchain usa Kotlin Toolchain en lugar de Gradle.

Este es un proyecto Kotlin Multiplatform + Compose Multiplatform dirigido a Android, iOS, HarmonyOS, Web (JS/Wasm), Desktop (JVM) y un servidor Ktor.

Las versiones principales son Kotlin `2.2.21-1.2.0`, Compose Multiplatform `1.9.2-1.2.0`, Material3 `1.9.2-1.2.0`, Ktor `3.2.3` y AGP `8.11.1`; Android usa compile/target SDK `37` y min SDK `24`.

## Módulos

- [`app/iosApp`](./app/iosApp/iosApp) contiene la aplicación iOS SwiftUI que carga la UI compartida mediante `Shared.framework`.
- [`app/shared`](./app/shared/src) contiene la UI Compose compartida, la lógica y las declaraciones expect/actual.
- [`app/harmonyApp`](./app/harmonyApp) contiene la aplicación HarmonyOS ArkTS + C++ N-API y el proyecto Hvigor.
- [`core`](./core/src) contiene lógica Kotlin pura compartida sin Compose.
- [`server`](./server/src/main/kotlin) contiene el servidor Ktor.
- [`app/androidApp`](./app/androidApp) y [`app/desktopApp`](./app/desktopApp) son las aplicaciones contenedoras de Android y Desktop.
- [`app/webApp`](./app/webApp) contiene los puntos de entrada Web JS/Wasm.

## Ejecutar las aplicaciones

Usa `./gradlew` en Linux/macOS y `gradlew.bat` en Windows.

- Android: `./gradlew :app:androidApp:assembleDebug`
- Desktop: `./gradlew :app:desktopApp:run`
- Recarga en caliente de Desktop: `./gradlew :app:desktopApp:hotRun --auto`
- Servidor: `./gradlew :server:run`
- Web Wasm: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS: `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS: abre `app/iosApp` en Xcode.

## Ejecutar pruebas

- Android: `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM: `./gradlew :app:shared:jvmTest`
- Servidor: `./gradlew :server:test`
- Web Wasm: `./gradlew :app:shared:wasmJsTest`
- Web JS: `./gradlew :app:shared:jsTest`
- iOS: `./gradlew :app:shared:iosSimulatorArm64Test`

Ejecuta una clase de prueba JVM con:

```bash
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

## HarmonyOS

La compilación HarmonyOS consta de dos etapas: Gradle publica los binarios del módulo compartido y Hvigor crea el HAP desde `app/harmonyApp/entry`.

Publica binarios Debug o Release con:

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
./gradlew :app:shared:publishReleaseBinariesToHarmonyApp
```

Estas tareas usan `app/harmonyApp` de forma predeterminada. Usa `-PharmonyAppPath=...` para seleccionar otro proyecto contenedor. Los binarios, cabeceras ABI y recursos Compose generados no deben modificarse ni confirmarse en Git.

Abre `app/harmonyApp` en DevEco Studio, instala las dependencias OHPM y ejecuta el módulo `entry`. La configuración se verificó con DevEco Studio `26.0.0.865` y HarmonyOS SDK API 26. El bundleName es `com.ctaiot.cmp` y la entrada es `EntryAbility`.

Guías del entorno de compilación:

- [`docs/build_win.md`](./docs/build_win.md)
- [`docs/build_mac.md`](./docs/build_mac.md)
- [`docs/build_linux.md`](./docs/build_linux.md)
- [`docs/build_harmony.md`](./docs/build_harmony.md)

## Mapeo de dependencias

El `build.gradle.kts` raíz asigna las versiones CPF a versiones upstream en Android/JVM/JS/Wasm: Compose `1.9.2-1.2.0` a `1.9.2`, Lifecycle `2.9.4-1.2.0` a `2.9.4`, Coroutines `1.10.2-1.0.0` a `1.10.2` y Kotlin `2.2.21-1.2.0` a `2.2.21`. Los objetivos Native y los metadatos compartidos conservan los artefactos CPF.

Consulta [AGENTS.md](./AGENTS.md) para conocer las convenciones del repositorio.