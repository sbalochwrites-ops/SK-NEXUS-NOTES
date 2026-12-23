# SK Nexus Notes

> A native Android note-taking application built with **Kotlin**, **Jetpack Compose**, and **Room Database**, with Firebase Auth, Firestore sync, and AI assistance in the current code.

This is the recommended Android repository. The earlier [Nexus-Notes](https://github.com/sbalochwrites-ops/Nexus-Notes) repository is a private, older Android codebase (authorized access required), not a React/Next.js application.

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-indigo.svg)](https://m3.material.io)
[![Room](https://img.shields.io/badge/Database-Room%20SQLite-orange.svg)](https://developer.android.com/training/data-storage/room)

---

## 🚀 Key Features

* **⚡ Local Note Storage:** Notes are stored in Room (SQLite). Firebase authentication, cloud sync and AI features require their own configuration and connectivity.
* **🎙️ Voice-to-Text Dictation:** Built-in speech recognition for effortless, hands-free note dictation.
* **🏷️ Smart Categorization & Tags:** Organize thoughts with predefined categories (*Personal, Work, Ideas, Study, General*) and custom hashtag labels.
* **📌 Pinned Notes Priority:** Pin critical thoughts and tasks to keep them anchored at the top of your feed.
* **💾 Automatic Debounced Saving:** Debounced auto-save captures updates while typing; it does not guarantee recovery after a crash or destructive database migration.
* **📊 Real-time Stats:** Live word and character counting for structured drafting.
* **📦 JSON Backup & Export:** Export your entire notes collection to a JSON backup file on device storage via Android Storage Access Framework.
* **🎨 Material 3 Dark Aesthetic:** Elegant edge-to-edge dark UI with high-contrast accents and custom adaptive launcher icon.
* **🔍 Search & Dynamic Sort:** Fast multi-query search with sorting by Modified Date, Created Date, or Alphabetical title.

---

## 🛠️ Tech Stack & Architecture

* **Language:** [Kotlin 2.2.10](https://kotlinlang.org/)
* **Build:** Android Gradle Plugin 9.1.1 / Gradle 9.3.1
* **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material Design 3 (M3)
* **Architecture:** Model-View-ViewModel (MVVM) with Unidirectional Data Flow (UDF)
* **Local Persistence:** [AndroidX Room Database](https://developer.android.com/training/data-storage/room) (SQLite Engine + KSP)
* **Concurrency & Streams:** Kotlin Coroutines & `StateFlow` / `SharedFlow`
* **Dependency Injection:** Constructor Injection with Android ViewModel Factory
* **Testing:** Local JVM testing via [Robolectric](https://robolectric.org/) and [Roborazzi](https://github.com/takahirom/roborazzi)

---

## 📁 Project Structure

```
SK-NEXUS-NOTES/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── MainActivity.kt               # Edge-to-edge Compose host activity
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/                    # Room Database, DAO & Entity
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   ├── NoteDao.kt
│   │   │   │   │   │   └── NoteEntity.kt
│   │   │   │   │   └── repository/               # Data repository abstraction
│   │   │   │   │       └── NoteRepository.kt
│   │   │   │   └── ui/
│   │   │   │       ├── NoteViewModel.kt          # UI state management & business logic
│   │   │   │       ├── components/               # Modular Compose components
│   │   │   │       │   ├── AddEditNoteDialog.kt  # Full editor with voice transcription
│   │   │   │       │   ├── NoteCard.kt           # Note item card with pin/tags
│   │   │   │       │   ├── NexusHeader.kt        # App header & status indicator
│   │   │   │       │   ├── NexusBottomNavBar.kt  # Bottom navigation
│   │   │   │       │   ├── SearchBarComponent.kt # Filter and search bar
│   │   │   │       │   ├── CategoryFilterChips.kt
│   │   │   │       │   └── TagFilterChips.kt
│   │   │   │       ├── screens/                  # Main screens (Notes, Labels, Backup)
│   │   │   │       │   └── NotesScreen.kt
│   │   │   │       └── theme/                    # Material 3 colors, shapes & type
│   │   │   ├── res/                              # Adaptive icons, mipmaps, strings
│   │   │   └── AndroidManifest.xml
│   │   └── test/                                 # Unit, Robolectric and Firestore emulator tests
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml                        # Version catalog dependencies
├── settings.gradle.kts
├── build.gradle.kts
├── android.yml                               # Draft CI file (not an active workflow)
├── firebase.json                             # Local emulator configuration
├── firestore.rules
└── metadata.json
```

---

## 📦 Getting Started

### Prerequisites

* **Android Studio:** A version supporting AGP 9.1.1 (for example, Quail 1 or newer compatible version).
* **JDK:** 17 (recommended baseline for AGP 9.1.1).
* **Gradle:** 9.3.1 installed locally. The current checkout does not include a Gradle Wrapper.
* **Android SDK:** Platform 36.1 and Build Tools 36.0.0; target SDK 36, minimum SDK 24.
* See the [AGP compatibility table](https://developer.android.com/build/releases/agp-9-1-0-release-notes) and [SDK 36.1 setup guide](https://developer.android.com/about/versions/16/qpr2/setup-sdk).

### Building & Running

1. **Clone the primary repository:**
   ```bash
   git clone https://github.com/sbalochwrites-ops/SK-NEXUS-NOTES.git
   cd SK-NEXUS-NOTES
   ```

2. **Configure the SDK and Gradle:**
   - Open the repository root in Android Studio.
   - Install Android SDK Platform 36.1 and Build Tools 36.0.0 in SDK Manager.
   - Select JDK 17 and the local Gradle 9.3.1 installation; ensure the SDK location is configured (for example, via local.properties).

3. **Prepare a local debug signing key:**
   - The current Gradle configuration expects `debug.keystore` in the repository root. If no such file exists, generate a development-only key:
   ```bash
   keytool -genkeypair -keystore debug.keystore -storepass android \
     -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
     -validity 10000 -dname 'CN=Android Debug,O=Android,C=US'
   ```
   - Do not overwrite an existing key or use this debug key for a production release.

4. **Build the debug APK from the repository root:**
   ```bash
   gradle --version
   gradle :app:assembleDebug
   ```
   Expected APK: `app/build/outputs/apk/debug/app-debug.apk` if the build succeeds.
   These commands describe the intended local build; successful compilation has not yet been verified.

5. **Configure runtime features separately:**
   - Firebase Auth, Firestore and AI integration are present in the code. The Google Services plugin is configured to warn when `google-services.json` is missing.
   - A successful APK build alone does not prove that the app can launch or sign in. The current MainActivity configures App Check and reads Firebase Auth without an offline-only startup path; a fresh install without a valid default Firebase app may fail or remain gated at sign-in. Do not treat the missing-config warning as a runtime fallback.
   - A successful APK build alone does not prove that the app can sign in or run cloud/AI features. Use an authorized development Firebase configuration matching the application ID `com.aistudio.appbuilder.xudvwz` and verify that no production services are accessed during testing.
   - Do not commit private credentials, production signing keys or `.env`. No paid service is required just to attempt a local debug build. Do not invoke cloud or AI features during local build verification.

### Note data safety

The Room database remains version 4. Explicit 2→3 and 3→4 migrations preserve existing notes, recent searches, timestamps, IDs, and the AUTOINCREMENT sequence. Unsupported upgrades and downgrades fail rather than erase local data. Version 1 is absent from the repository history and is intentionally not guessed. Run `python3 tools/test_migration_sql.py` for synthetic SQLite checks; run `gradle :app:testDebugUnitTest --tests 'com.example.data.local.AppDatabaseMigrationTest'` for actual Room schema validation. Export a backup before device upgrade tests; no production release until verified.

### APK CI status

The draft `android.yml` is currently at the repository root, not under `.github/workflows/`. It also assumes an absent `android/` directory and Gradle Wrapper, uses JDK 11 and references the retired artifact upload v3 action. The workflow needs a separate repair and verified successful run before an APK can be considered CI-ready. A proposed first run should be manual-only, with JDK 17, Gradle 9.3.1, SDK 36.1 and a generated debug key; build from the root and validate the APK at `app/build/outputs/apk/debug/app-debug.apk`. Do not move the current push-triggered draft into the workflows directory unchanged.

## 🧪 Testing

Run the local unit and Robolectric tests selectively, without connecting to production services:

```bash
gradle :app:testDebugUnitTest --tests 'com.example.ExampleUnitTest' --tests 'com.example.ExampleRobolectricTest'
```

These suites cover note validation, pin ordering, backup round trips and recent searches/import. Firestore rule tests additionally require dedicated local Auth and Firestore emulators (ports 9099 and 8085, respectively); use only an isolated demo project. Do not run the full Firebase test suite against a production project.

Test and build success must be confirmed on a properly provisioned Android development environment.

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!
Feel free to open an issue or pull request on the [GitHub Issues](https://github.com/sbalochwrites-ops/SK-NEXUS-NOTES/issues) page.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/NewFeature`)
3. Commit your Changes (`git commit -m 'Add some NewFeature'`)
4. Push to the Branch (`git push origin feature/NewFeature`)
5. Open a Pull Request

---

## 📝 License

A license file is not present in the current checkout. Confirm licensing with the repository owner before redistribution.

---

**Developed with ❤️ by [sbalochwrites-ops](https://github.com/sbalochwrites-ops)**
