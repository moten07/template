[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Différence avec les autres branches : cette branche utilise Kotlin Toolchain avec `project.yaml`, `module.yaml` et la commande `./kotlin`. La branche Gradle utilise le Gradle Wrapper, tandis que la branche cpf utilise Gradle avec les artefacts CPF et prend en charge HarmonyOS.

Ce projet Kotlin Multiplatform + Compose Multiplatform couvre Android, iOS, Web (JS/Wasm), Desktop (JVM) et un serveur Ktor.

Les versions principales sont Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0` et Ktor `3.6.2`; Android utilise les SDK compile/target `37` et min `24`. Le namespace est `com.example.template`.

## Modules

- [`app/iosApp`](./app/iosApp/src) contient l'application iOS; le projet Xcode est `app/iosApp/module.xcodeproj`.
- [`app/shared`](./app/shared/src) contient l'UI Compose et la logique communes. Le code commun est sous `src`; le code de plateforme est sous `src@<platform>`.
- [`app/webUi`](./app/webUi) contient l'UI Web JS/Wasm commune et les polices.
- [`app/webApp`](./app/webApp) est l'entrée Wasm; [`app/webAppJs`](./app/webAppJs) est l'entrée JS.
- [`core`](./core/src) contient la logique Kotlin commune.
- [`server`](./server) contient le serveur Ktor.
- [`app/androidApp`](./app/androidApp) et [`app/desktopApp`](./app/desktopApp) sont les applications conteneurs Android et Desktop.

## Exécution

Utilisez `./kotlin` sous Linux/macOS et `kotlin.bat` sous Windows.

- Android AAB signé : `./kotlin package -m androidApp`
- Desktop : `./kotlin run -m desktopApp`
- Rechargement à chaud Desktop : `./kotlin run -m desktopApp --compose-hot-reload`
- Serveur : `./kotlin run -m server`
- Web Wasm : `./kotlin run -m webApp`
- Web JS : `./kotlin build -m webAppJs`, puis ouvrez le `.mjs` dans `app/webAppJs/build/tasks/`
- iOS : ouvrez `app/iosApp/module.xcodeproj` dans Xcode ou `./kotlin run -m iosApp`

Listez les modules et les dépendances :

```bash
./kotlin show modules
./kotlin show dependencies
```

## Tests

- Tous les tests : `./kotlin test`
- Module shared : `./kotlin test -m shared`
- Module server : `./kotlin test -m server`
- Tests et vérifications : `./kotlin check`

## Notes de compilation

La configuration est répartie entre `project.yaml`, les fichiers `module.yaml`, `libs.versions.toml` à la racine et `common.module-template.yaml`.

Les ressources Compose sont sous `app/shared/composeResources` et `app/webUi/composeResources`. La signature Android utilise `app/androidApp/keystore.properties` et `release.keystore`; ne commitez pas ces fichiers locaux.

Consultez [AGENTS.md](./AGENTS.md) et [Kotlin Toolchain](https://kotlin-toolchain.org/dev/) pour plus d'informations.