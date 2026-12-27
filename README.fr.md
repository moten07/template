[English](README.en.md) | [中文](README.md) | [Français](README.fr.md) | [Русский](README.ru.md) | [Español](README.es.md)

Différence avec les autres branches : cette branche utilise Gradle avec le Gradle Wrapper. La branche kotlinToolchain utilise Kotlin Toolchain avec `./kotlin`, tandis que la branche cpf utilise les artefacts CPF et prend en charge HarmonyOS.

Ce projet Kotlin Multiplatform + Compose Multiplatform couvre Android, iOS, Web (JS/Wasm), Desktop (JVM) et un serveur Ktor.

Le namespace des packages est `com.example.template`. Les versions principales sont Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, Material3 `1.13.0`, Ktor `3.6.2` et AGP `9.4.0`; Android utilise les SDK compile/target `37` et min `24`.

## Modules

- [`app/iosApp`](./app/iosApp) contient l'entrée Swift/UIKit iOS; ouvrez-la dans Xcode.
- [`app/shared`](./app/shared/src) contient l'UI Compose et la logique communes. `commonMain` est partagé; les dossiers de plateforme contiennent le code spécifique.
- [`core`](./core/src) contient la logique métier Kotlin commune, principalement dans `commonMain`.
- [`server`](./server/src/main/kotlin) contient l'application serveur Ktor.
- [`app/androidApp`](./app/androidApp) et [`app/desktopApp`](./app/desktopApp) sont les applications Android et Desktop.
- [`app/webApp`](./app/webApp) contient les entrées Web JS/Wasm.

## Exécution

Utilisez `./gradlew` sous Linux/macOS et `gradlew.bat` sous Windows.

- Android : `./gradlew :app:androidApp:assembleDebug`
- Desktop : `./gradlew :app:desktopApp:run`
- Rechargement à chaud Desktop : `./gradlew :app:desktopApp:hotRun --auto`
- Serveur : `./gradlew :server:run`
- Web Wasm : `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web JS : `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS : ouvrez [`app/iosApp`](./app/iosApp) dans Xcode.

Générez les artefacts Wasm de développement avec :

```bash
./gradlew :app:webApp:wasmJsBrowserDevelopmentExecutableDistribution
```

Les artefacts sont écrits dans `app/webApp/build/dist/wasmJs/developmentExecutable`.

## Tests

- Android : `./gradlew :app:shared:testAndroidHostTest`
- Desktop/JVM : `./gradlew :app:shared:jvmTest`
- Serveur : `./gradlew :server:test`
- Web Wasm : `./gradlew :app:shared:wasmJsTest`
- Web JS : `./gradlew :app:shared:jsTest`
- iOS : `./gradlew :app:shared:iosSimulatorArm64Test`

Pour exécuter une classe ou méthode JVM précise :

```bash
./gradlew :app:shared:jvmTest --tests "com.example.template.MyTest"
./gradlew :server:test --tests "com.example.template.MyServerTest"
```

## Notes de compilation

Le Gradle Wrapper est en version `9.9.3`. Le daemon Gradle utilise JDK `25` via `gradle/gradle-daemon-jvm.properties`; utilisez `./gradlew updateDaemonJvm` au lieu de modifier directement ce fichier généré.

`local.properties` contient le chemin SDK Android local et est ignoré par Git; ne le commitez pas.

Consultez [AGENTS.md](./AGENTS.md), [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/get-started.html), [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform) et [Kotlin/Wasm](https://kotl.in/wasm/) pour plus d'informations.