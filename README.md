# TapNest

**Your smart home, one tap away.**

TapNest is an Android smart-home companion app that connects NFC tags with Google Home. The goal is simple: associate a physical NFC tag with a smart-home automation and make everyday interactions easier with a single tap.

## Features

### NFC integration

- Detects NFC hardware and checks whether NFC is enabled.
- Reads TapNest automation IDs from NFC tags.
- Writes automation IDs to compatible NFC tags.
- Uses a custom NDEF MIME record to identify TapNest tags.
- Validates automation IDs before writing.
- Handles unsupported tags, read errors, and write errors.

### Google Home integration

- Connects to Google Home using the official Google Home APIs for Android.
- Uses Google's permission flow to authorize access.
- Checks Google Home permission status.
- Retrieves the user's Google Home structures.
- Discovers rooms and devices.
- Displays device names, room assignments, and Matter device information when available.

### Android application

- Jetpack Compose interface.
- Material 3 components.
- Lifecycle-aware UI state.
- MVVM architecture.
- Kotlin Coroutines and Flow.

## Screenshots and demo

Screenshots and a demonstration video will be added as the application progresses.

## Technology stack

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Jetpack Compose | UI development |
| Material 3 | UI components and styling |
| Android NFC Framework | NFC tag reading and writing |
| Google Home APIs | Smart-home integration |
| AndroidX ViewModel | UI state management |
| Kotlin Coroutines | Asynchronous operations |
| StateFlow | Reactive UI state |
| Gradle | Build system |

## Architecture

TapNest follows the MVVM architecture.

```text
com.home.tapnest
│
├── data
│   └── repository
│       └── InMemoryAutomationRepository
│
├── domain
│   ├── model
│   │   └── Automation
│   └── repository
│       └── AutomationRepository
│
├── googlehome
│   └── GoogleHomeClientProvider
│
├── nfc
│   ├── AndroidNfcAvailability
│   ├── NdefTagCodec
│   ├── NfcReaderController
│   └── NfcTagData
│
└── ui
    └── home
        ├── HomeScreen
        └── HomeViewModel
```

**Presentation layer**
- Jetpack Compose screens.
- HomeViewModel.
- StateFlow-based UI state.

**Domain layer**
- Automation model.
- Automation repository contract.

**Data layer**
- In-memory automation repository.
- Designed for future persistent storage.

**Platform integration**
- Android NFC framework.
- Google Home API client.

## Current project status

| Feature | Status |
|---|---|
| Android project foundation | Complete |
| MVVM architecture | Complete |
| Jetpack Compose home screen | Complete |
| NFC hardware detection | Complete |
| NFC tag reading | Implemented and tested |
| NFC tag writing | Implemented and tested |
| Google Home authentication | Implemented and tested |
| Google Home structure discovery | Implemented |
| Room and device discovery | Implemented |
| Device-to-automation mapping | In progress |
| Persistent automation storage | Planned |
| Smart-home automation execution | Planned |
| Release preparation | Planned |

NFC functionality has been tested on a physical Samsung Galaxy A54. Google Home connection has been verified using a configured OAuth test user.

Device discovery is implemented in the application. Actual smart-home device control and automation execution still require further implementation and testing with compatible devices.

## Development requirements

- Android Studio.
- JDK 17.
- Android device with NFC for physical NFC testing.
- Google account for Google Home API authorization.
- Google Home APIs Android SDK.
- Google Cloud project with the required OAuth configuration.

### Google Home SDK setup

The project currently uses Google Home APIs Android SDK version `1.12.0`.

The SDK is configured through the local `google-home-sdk` repository directory.

The required dependencies are:

```kotlin
implementation("com.google.android.gms:play-services-home:17.12.0")
implementation("com.google.android.gms:play-services-home-types:17.12.0")
```

Google OAuth must be configured for the application's package name and signing certificate.

During OAuth testing, add authorized Google accounts as test users in Google Auth Platform.

## Build and run

Clone the repository:

```bash
git clone https://github.com/Siddiqui125/TapNest.git
```

Open the project in Android Studio and sync Gradle.

Build the debug application:

```bash
./gradlew :app:assembleDebug
```

Run the app on an Android device.

For NFC testing:
1. Enable NFC on the device.
2. Open TapNest.
3. Enter an automation ID.
4. Select **Write to NFC tag**.
5. Hold a compatible NFC tag near the phone.
6. Scan the tag again to verify its contents.

For Google Home testing:
1. Configure the Google OAuth client.
2. Add your Google account as an authorized test user.
3. Open TapNest.
4. Select **Connect to Google Home**.
5. Grant the requested permissions.
6. View the available home structure and discovered devices.

## Roadmap

- [x] Phase 1: Android application foundation and MVVM architecture.
- [x] Phase 2: NFC tag reading and writing.
- [x] Phase 3: Google Home connection and device discovery.
- [ ] Phase 4: Associate discovered devices with automations.
- [ ] Phase 5: Persist automation and NFC tag mappings.
- [ ] Phase 6: Implement and test supported automation execution.
- [ ] Phase 7: Final testing, documentation, and release preparation.

## Author

**Umer Siddiqui**

GitHub: [@Siddiqui125](https://github.com/Siddiqui125)