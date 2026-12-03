# GymApp Android

Android application for managing workouts and user profiles, developed in Kotlin.

## Features

- **Authentication:** Login and registration screens connected to a local SQLite database using Jetpack Room.
- **Camera Support:** Ability to capture profile photos directly from the device camera during registration.
- **Workouts Screen:** List of workouts with level filters and completion status toggles.
- **User Profile:** View and update user information.

## Screenshots

| Login Screen | Registration Screen | Workouts Screen |
| :---: | :---: | :---: |
| ![Login](Foto-readme/foto_login.png) | ![Registration](Foto-readme/foto_registro.png) | ![Workouts](Foto-readme/workauts.png) |

## Tech Stack

- Language: Kotlin
- UI: XML, ConstraintLayout, Material Components
- Database: Android Jetpack Room
- Concurrency: Kotlin Coroutines

## Setup

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle and run the app on an emulator or a physical device.
