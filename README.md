# Awesome Notes 📝

[![Android](https://img.shields.io/badge/Android-13%20(API%2033%2B)-green.svg)](https://developer.android.com)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-blue.svg)](https://developer.android.com/jetpack/compose)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x%2F4.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue.svg)](https://www.postgresql.org)

**Awesome Notes** is a native Android application built as a technical challenge for Smith Micro Software (Braga, Portugal). 
It features a robust multi-modular architecture, modern Jetpack Compose UI with Material 3, and a custom-built Spring Boot REST API backend backed by PostgreSQL.

---

## 🏛️ Architecture & Tech Stack

### Android App
- **Architecture**: Clean Multi-Modular Architecture adhering to separation of concerns:
  - `:app` — Main entry point, Dependency Injection (Hilt), and Navigation 3 Root.
  - `:feature:auth` — User authentication, login, and registration screens & ViewModels.
  - `:feature:notes` — Notes list, note detail editing/creation, and deletion management.
  - `:core:network` — Retrofit API client, DTOs, repositories, and safe API call wrappers.
  - `:core:designsystem` — Shared Material 3 themes, custom buttons, text fields, and UI components.
  - `:core:localisation` — Localisation resource bundles (English & Portuguese).
- **UI Toolkit**: Jetpack Compose & Material 3 (with full Light and Dark theme support).
- **Navigation**: Jetpack Navigation 3 (`NavDisplay`, `NavKey`, `rememberNavBackStack`).
- **Dependency Injection**: Hilt (with Assisted Injection for ViewModels).
- **Asynchronous Operations**: Kotlin Coroutines & Flows (`StateFlow`, `Channel`).

### Backend (Option A: Custom Server)
- **Framework**: Spring Boot (Kotlin JVM 21) with Spring Security, Data JPA, and Flyway database migrations.
- **Database**: PostgreSQL (containerized via Docker Compose).

---

## 🚀 Getting Started & Running the Project

### 1. Run the Backend & Database (Single Command)
To run the Spring Boot backend and PostgreSQL database:

```bash
cd ../backend; docker compose up -d; .\gradlew.bat bootRun
```
*(On Windows PowerShell, use `.\gradlew.bat bootRun`)*

### 2. Run the Android App
Open the `android/` directory in Android Studio (or run via CLI), sync Gradle, and run the app on an Android 13+ (API 33+) emulator or physical device.

---

## 🧪 Testing

The project includes comprehensive test suites across both unit logic and UI interactions.

### Run ALL Tests (Unit & UI)
```bash
.\gradlew testDebugUnitTest connectedAndroidTest
```

### Run Unit Tests
```bash
cd android
./gradlew testDebugUnitTest
```
*(Tests ViewModels, Repositories, and business logic using JUnit & MockK).*

### Run Instrumented UI Tests (`AuthUiTest` & `NotesUiTest`)
*(Requires a connected device or running emulator)*
```bash
cd android
./gradlew connectedAndroidTest
```
*(Simulates user typing, button clicks, login flows, note creation, editing, deletion dialog confirmations, and offline/network error states).*

---

## ✨ Features Implemented

1. **Authentication**: User registration, secure login, and session logout.
2. **Notes Management**: Create, edit, and delete text notes with real-time feedback and validation.
3. **Location-Based Notes**: Attach current GPS location to notes with runtime permission handling.
4. **Robust UX States**: Every screen gracefully handles **Loading**, **Empty**, and **Error** (offline/bad connection) states.
5. **Configuration Changes & Process Death**: Fully supported via Jetpack `SavedStateHandle`.
6. **Multi-language Support**: Fully localized in English and Portuguese (`values` and `values-pt`).
7. **Custom Build Variants (`debugSlow`)**: Includes a dedicated `debugSlow` build variant (with app ID suffix `.slow` to run side-by-side with standard debug builds) for testing app performance under poor/slow network conditions.

---

## 🤖 AI Usage Disclosure
Please refer to [AI_USAGE.md](AI_USAGE.md) for full details on tools used (Android Studio Agent, ChatGPT, Claude Code), prompts, code adjustments, and developer oversight.
