[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Diferencia respecto a las otras ramas: esta es la rama Kotlin Toolchain y usa `project.yaml`, `module.yaml` y el comando `./kotlin`. La rama Gradle usa el Gradle Wrapper, mientras que la rama cpf usa Gradle con artefactos CPF y admite HarmonyOS.

Este es un proyecto Kotlin Multiplatform + Compose Multiplatform dirigido a Android, iOS, Web (JS/Wasm), Desktop (JVM) y un servidor Ktor.

Las versiones principales son Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0` y Ktor `3.6.2`; Android usa compile/target SDK `37` y min SDK `24`. El paquete raíz es `com.example.template`.

## Módulos

- [`app/iosApp`](./app/iosApp/src) contiene la aplicación iOS; el proyecto Xcode está en `app/iosApp/module.xcodeproj`.
- [`app/shared`](./app/shared/src) contiene la UI Compose y la lógica compartida. El código común está en `src`; el código de plataforma está en `src@<platform>`.
- [`app/webUi`](./app/webUi) contiene la UI Web común de JS/Wasm y los recursos de fuente.
- [`app/webApp`](./app/webApp) es la entrada Wasm; [`app/webAppJs`](./app/webAppJs) es la entrada JS.
- [`core`](./core/src) contiene la lógica de negocio Kotlin compartida.
- [`server`](./server) contiene el servidor Ktor.
- [`app/androidApp`](./app/androidApp) y [`app/desktopApp`](./app/desktopApp) son las aplicaciones contenedoras de Android y Desktop.

## Ejecutar las aplicaciones

Usa `./kotlin` en Linux/macOS y `kotlin.bat` en Windows.

- Android AAB firmado: `./kotlin package -m androidApp`
- Desktop: `./kotlin run -m desktopApp`
- Recarga en caliente de Desktop: `./kotlin run -m desktopApp --compose-hot-reload`
- Servidor: `./kotlin run -m server`
- Web Wasm: `./kotlin run -m webApp`
- Web JS: `./kotlin build -m webAppJs`, luego abre el `.mjs` generado en `app/webAppJs/build/tasks/`
- iOS: abre `app/iosApp/module.xcodeproj` en Xcode o ejecuta `./kotlin run -m iosApp`

Consulta módulos y dependencias:

```bash
./kotlin show modules
./kotlin show dependencies
```

## Ejecutar pruebas

- Todas las pruebas: `./kotlin test`
- Módulo shared: `./kotlin test -m shared`
- Módulo server: `./kotlin test -m server`
- Pruebas y comprobaciones: `./kotlin check`

## Notas de compilación

La configuración está en `project.yaml`, los archivos `module.yaml`, `libs.versions.toml` en la raíz y `common.module-template.yaml`.

Los recursos Compose están en `app/shared/composeResources` y `app/webUi/composeResources`. La firma Android usa `app/androidApp/keystore.properties` y `release.keystore`; no confirmes esos archivos locales en Git.

Consulta [AGENTS.md](./AGENTS.md) y [Kotlin Toolchain](https://kotlin-toolchain.org/dev/) para obtener más información.