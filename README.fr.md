[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Différence avec les autres branches : cette branche est la branche communautaire CPF, construite avec Gradle. Android, Desktop, JS et Wasm utilisent les artefacts amont, les cibles Native et les métadonnées communes utilisent les artefacts CPF, et HarmonyOS est pris en charge. La branche template n'a pas HarmonyOS; la branche kotlinToolchain utilise Kotlin Toolchain au lieu de Gradle.

Ce projet Kotlin Multiplatform + Compose Multiplatform couvre Android, iOS, HarmonyOS, Web (JS/Wasm), Desktop (JVM) et un serveur Ktor.

Les versions principales sont Kotlin `2.2.21-1.2.0`, Compose Multiplatform `1.9.2-1.2.0`, Material3 `1.9.2-1.2.0`, Ktor `3.2.3` et AGP `8.11.1`; Android utilise les SDK compile/target `37` et min `24`.

## Modules

- [`app/iosApp`](./app/iosApp/iosApp) contient l'application iOS SwiftUI qui charge l'UI commune via `Shared.framework`.
- [`app/shared`](./app/shared/src) contient l'UI Compose, la logique commune et les déclarations expect/actual.
- [`app/harmonyApp`](./app/harmonyApp) contient l'application HarmonyOS ArkTS + C++ N-API et le projet Hvigor.
- [`core`](./core/src) contient la logique Kotlin commune sans Compose.
- [`server`](./server/src/main/kotlin) contient le serveur Ktor.
- [`app/androidApp`](./app/androidApp) et [`app/desktopApp`](./app/desktopApp) sont les applications conteneurs Android et Desktop.
- [`app/webApp`](./app/webApp) contient les entrées Web JS/Wasm.

## Exécution

Utilisez `./gradlew` sous Linux/macOS et `gradlew.bat` sous Windows.

- Android : `./gradlew :app:androidApp:assembleDebug`
- Desktop : `./gradlew :app:desktopApp:run`
- Rechargement à chaud Desktop : `./gradlew :app:desktopApp:hotRun --auto`
- Serveur : `./gradlew :server:run`
- Web Wasm : `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS : `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS : ouvrez `app/iosApp` dans Xcode.

## Tests

- Android : `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM : `./gradlew :app:shared:jvmTest`
- Serveur : `./gradlew :server:test`
- Web Wasm : `./gradlew :app:shared:wasmJsTest`
- Web JS : `./gradlew :app:shared:jsTest`
- iOS : `./gradlew :app:shared:iosSimulatorArm64Test`

Exécutez une classe de test JVM avec :

```bash
./gradlew :app:shared:jvmTest --tests "com.ctaiot.cmp.SharedLogicDesktopTest"
```

## HarmonyOS

La compilation HarmonyOS comporte deux étapes : Gradle publie les binaires du module partagé; Hvigor construit le HAP depuis `app/harmonyApp/entry`.

Publiez les binaires Debug ou Release avec :

```bash
./gradlew :app:shared:publishDebugBinariesToHarmonyApp
./gradlew :app:shared:publishReleaseBinariesToHarmonyApp
```

Ces tâches publient dans `app/harmonyApp` par défaut. Utilisez `-PharmonyAppPath=...` pour choisir un autre projet conteneur. Les binaires, en-têtes ABI et ressources Compose générés ne doivent pas être modifiés ni committés.

Ouvrez `app/harmonyApp` dans DevEco Studio, installez les dépendances OHPM et exécutez le module `entry`. La configuration a été vérifiée avec DevEco Studio `26.0.0.865` et HarmonyOS SDK API 26. Le bundleName est `com.ctaiot.cmp` et l'entrée est `EntryAbility`.

Guides d'environnement :

- [`docs/build_win.md`](./docs/build_win.md)
- [`docs/build_mac.md`](./docs/build_mac.md)
- [`docs/build_linux.md`](./docs/build_linux.md)
- [`docs/build_harmony.md`](./docs/build_harmony.md)

## Correspondance des dépendances

Le fichier `build.gradle.kts` à la racine associe les versions CPF aux versions amont pour Android/JVM/JS/Wasm : Compose `1.9.2-1.2.0` vers `1.9.2`, Lifecycle `2.9.4-1.2.0` vers `2.9.4`, Coroutines `1.10.2-1.0.0` vers `1.10.2`, Kotlin `2.2.21-1.2.0` vers `2.2.21`. Les cibles Native et les métadonnées communes conservent les artefacts CPF.

Consultez [AGENTS.md](./AGENTS.md) pour les conventions du dépôt.