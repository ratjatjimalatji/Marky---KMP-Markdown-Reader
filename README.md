# Marky

A local-first Markdown notes app for iOS and Android phones, built with Kotlin Multiplatform and Compose Multiplatform.
See [AGENTS.md](./AGENTS.md) for the product summary, architecture rules and workflow.

## Modules

| Path | Purpose |
|---|---|
| [androidApp](./androidApp) | Thin Android shell (`MainActivity`, manifest) |
| [iosApp](./iosApp) | Xcode project; hosts the Compose UI from the `ComposeApp` framework |
| [composeApp](./composeApp) | Shared app: root composable, navigation and DI wiring |
| [build-logic](./build-logic) | Gradle convention plugins |
| [core](./core) | `domain`, `data`, `database`, `presentation`, `designsystem`, `markdown` |
| [feature](./feature) | `notes`, `editor`, `search`, `settings`, each split into `domain` / `data` / `presentation` |

## Building and testing

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open [iosApp](./iosApp) in Xcode and run, or use the `xcodebuild` command in AGENTS.md §7
- Unit tests (Android host + iOS simulator): `./gradlew testAndroidHostTest iosSimulatorArm64Test`
