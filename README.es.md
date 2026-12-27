[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Diferencia respecto a las otras ramas: esta es la rama Gradle y usa el Gradle Wrapper. La rama kotlinToolchain usa Kotlin Toolchain con `./kotlin`, mientras que la rama cpf usa artefactos CPF y admite HarmonyOS.

Este es un proyecto Kotlin Multiplatform + Compose Multiplatform dirigido a Android, iOS, Web (JS/Wasm), Desktop (JVM) y un servidor Ktor.

El paquete raíz es `com.example.template`. Las versiones principales son Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0`, Ktor `3.6.2` y AGP `9.4.0`; Android usa compile/target SDK `37` y min SDK `24`.

## Módulos

- [`app/iosApp`](./app/iosApp) contiene el punto de entrada Swift/UIKit para iOS; ábrelo en Xcode.
- [`app/shared`](./app/shared/src) contiene la UI Compose y la lógica compartida. `commonMain` es común; las carpetas de plataforma contienen código específico.
- [`core`](./core/src) contiene la lógica de negocio Kotlin compartida, principalmente en `commonMain`.
- [`server`](./server/src/main/kotlin) contiene la aplicación de servidor Ktor.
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
- iOS: abre [`app/iosApp`](./app/iosApp) en Xcode.

Genera artefactos de desarrollo Wasm con:

```bash
./gradlew :app:webApp:wasmJsBrowserDevelopmentExecutableDistribution
```

Los artefactos se escriben en `app/webApp/build/dist/wasmJs/developmentExecutable`.

## Ejecutar pruebas

- Android: `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM: `./gradlew :app:shared:jvmTest`
- Servidor: `./gradlew :server:test`
- Web Wasm: `./gradlew :app:shared:wasmJsTest`
- Web JS: `./gradlew :app:shared:jsTest`
- iOS: `./gradlew :app:shared:iosSimulatorArm64Test`

Ejecuta una clase o método JVM específico con `--tests`:

```bash
./gradlew :app:shared:jvmTest --tests "com.example.template.MyTest"
./gradlew :server:test --tests "com.example.template.MyServerTest"
```

## Notas de compilación

El Gradle Wrapper es `9.9.3`. El daemon de Gradle usa JDK `25` mediante `gradle/gradle-daemon-jvm.properties`; usa `./gradlew updateDaemonJvm` en vez de editar el archivo generado.

`local.properties` contiene la ruta local del SDK de Android y está ignorado por Git; no lo confirmes en el repositorio.

Consulta [AGENTS.md](./AGENTS.md), [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/get-started.html), [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform) y [Kotlin/Wasm](https://kotl.in/wasm/) para obtener más información.