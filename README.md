# HMMMM (`hmmmm-letmesee`)

A multiplatform word puzzle suite built with **Kotlin Multiplatform** and **Compose Multiplatform**, targeting Web (`wasmJs`), Desktop (Windows, macOS, Linux), Android, and iOS.

**Live Web App:** https://hmmmm-letmesee.pages.dev

## Features (`v1.1.0`)

- **Wordle Engine (`:core`):** Full official dictionary (`answers.txt` & `allowed_guesses.txt` compiled at build time), duplicate-letter accurate evaluation, Hard Mode constraint validation, and emoji share grid generator.
- **Cross-Platform UI (`:app:shared`):** Responsive layout for mobile and desktop viewports, sequential 3D tile-flip animations, Light/Dark mode, split **Games of HMMMM** and **Settings** drawers, visual **Share Result** card, and reusable **How to Play** guide modal (`?`).
- **Session & Settings Persistence:** Automatically saves active board progress, Hard Mode, and Light/Dark theme across reloads and restarts (`localStorage` on Web, `Preferences` on Desktop, `SharedPreferences` on Android, `NSUserDefaults` on iOS).
- **Keyboard Shortcuts:** Type directly on physical keyboards, press `Enter` to submit, `Backspace` to delete, and `Ctrl+Alt+N` to start a new game.

## Project Structure

- [`/core`](./core/src) — Platform-agnostic game engines, dictionary generator, evaluators, and reusable game guides (`commonMain`).
- [`/app/shared`](./app/shared/src) — Shared Compose Multiplatform UI, state controllers, theme palette, and `expect`/`actual` platform bridges (`PlatformStorage`).
- [`/app/webApp`](./app/webApp/src) — Web entry point (`wasmJs` primary target + `js` fallback), deployed automatically to Cloudflare Pages on pushes to `main`.
- [`/app/desktopApp`](./app/desktopApp/src) — Native JVM desktop window and installer packaging (`Dmg`, `Msi`, `Deb`).
- [`/app/androidApp`](./app/androidApp/src) — Android entry point (`MainActivity`).
- [`/app/iosApp`](./app/iosApp/iosApp) — Xcode / SwiftUI host wrapping `MainViewController`.
- [`/server`](./server/src/main/kotlin) — Ktor backend service (reserved for upcoming multiplayer/daily sync features).

## Build, Run & Test Commands

Use `./gradlew` on Linux/macOS/Git Bash or `.\gradlew.bat` on Windows PowerShell/CMD.

### Run Locally

- **Web (WasmJS — recommended):** `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- **Web (JS fallback):** `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- **Desktop (Win/Mac/Linux):** `./gradlew :app:desktopApp:run`
- **Desktop (Hot Reload):** `./gradlew :app:desktopApp:hotRun --auto`
- **Android (connected device/emulator):** `./gradlew :app:androidApp:installDebug`
- **iOS (macOS + Xcode):** Open [`/app/iosApp/iosApp.xcodeproj`](./app/iosApp/iosApp.xcodeproj) in Xcode and press **Run (`Cmd+R`)**
- **Server:** `./gradlew :server:run`

### Build Distributables

- **Web Production Bundle:** `./gradlew :app:webApp:wasmJsBrowserDistribution` (outputs to `app/webApp/build/dist/wasmJs/productionExecutable`)
- **Desktop Installer (`.msi` / `.dmg` / `.deb`):** `./gradlew :app:desktopApp:packageDistributionForCurrentOS` (outputs to `app/desktopApp/build/compose/binaries/main/`)
- **Android Debug APK:** `./gradlew :app:androidApp:assembleDebug` (outputs to `app/androidApp/build/outputs/apk/debug/`)

### Run Tests

- **Core Engine Unit Tests:** `./gradlew :core:jvmTest`
- **Desktop Shared Tests:** `./gradlew :app:shared:jvmTest`
- **Android Host Tests:** `./gradlew :app:shared:testAndroidHostTest`
- **Web Tests:** `./gradlew :app:shared:wasmJsTest`
- **Server Tests:** `./gradlew :server:test`