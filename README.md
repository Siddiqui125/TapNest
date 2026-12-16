# TapNest

**Your smart home, one tap away.**

TapNest is an Android application concept that connects NFC tags with smart-home automations. The planned experience lets a user create an automation, associate it with an NFC tag, and trigger it with a tap.

## Project status

TapNest is in active development. The current branch establishes the Android application foundation and MVVM boundaries. NFC tag reading/writing and Google Home API integration are planned for subsequent phases and are not implemented yet.

## Development prerequisites

- Android Studio Ladybug (2024.2.1) or later.
- An Android 10+ phone with Google Play services for Google Home API development and testing.
- A Google Home developer account to download the Android SDK and configure OAuth consent.
- The Google Home APIs SDK is distributed separately by Google and is not yet a standard Maven dependency; it will be configured locally during the integration phase.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- Android NFC framework
- AndroidX Lifecycle and ViewModel
- Kotlin Coroutines and Flow
- Google Home APIs for Android (planned)

## Architecture

The app is organized around practical MVVM boundaries:

- **Presentation:** Compose screens, HomeViewModel, and immutable UI state.
- **Domain:** automation model and repository contract.
- **Data:** temporary in-memory repository, to be replaced by persistent and Google Home-backed implementations.
- **NFC platform:** Android NFC capability adapter, with tag reading and writing to follow.

## Current foundation

- Compose-based home screen.
- Lifecycle-aware ViewModel state collection.
- NFC hardware and enabled-state detection.
- Optional NFC hardware declaration, so non-NFC devices can still install the app.
- Automation repository abstraction and an explicit empty state.

## Planned milestones

- [x] Phase 1: Android and MVVM foundation
- [ ] Phase 2: NFC tag reading and writing
- [ ] Phase 3: Google Home API connection and automation management
- [ ] Phase 4: Tag-to-automation mapping and local persistence
- [ ] Phase 5: Unit, UI, and real-device testing
- [ ] Phase 6: Release preparation and demo

## Build

Open the project in Android Studio and sync Gradle. Use an NFC-capable Android device to validate hardware behavior once NFC scanning is implemented.

## Author

Umer Siddiqui
