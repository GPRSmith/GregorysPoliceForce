# Gregory's Police Force

[![CI](https://github.com/GPRSmith/GregorysPoliceForce/actions/workflows/ci.yml/badge.svg)](https://github.com/GPRSmith/GregorysPoliceForce/actions/workflows/ci.yml)

A small Android app, written in February 2023, that lists UK police forces from the public [data.police.uk](https://data.police.uk/) API. Tap a force to see its phone number, website, description and engagement channels.

<img src="docs/list.png" width="260" alt="List of UK police forces"> <img src="docs/detail.png" width="260" alt="Detail screen for Bedfordshire Police, with phone number, website and engagement links">

## Built with

- Kotlin and Jetpack Compose (Material), with Navigation Compose
- MVI-style state: the UI sends intents to a `ViewModel`, which exposes loading, success and error states
- Hilt for dependency injection
- Retrofit and kotlinx.serialization
- Coroutines

## Structure

| Package | Contents |
|---|---|
| `data` | API models, the Retrofit service and the repository |
| `di` | The Hilt application class and module |
| `ui` | Screens, shared components, theme, `PoliceViewModel`, and its state and intent classes |

## Tests

- **Unit tests** cover the repository and the `ViewModel`, using fakes and a test dispatcher.
- **Compose UI tests** cover navigation between the two screens, the populated list and the error state.

CI runs both on every pull request, with the UI tests on an emulator.

## Run it

Open the project in Android Studio and run it on a device or emulator with Android 12 (API 31) or later. No API key is needed. From the command line, use JDK 11:

```
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```
