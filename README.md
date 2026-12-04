# GymApp Android

Welcome to **GymApp**, the ultimate Android application designed for fitness enthusiasts, gym rats, and developers who love clean architecture combined with heavy lifting! 

Whether you are tracking your daily workouts, managing your profile, or inspecting SQLite databases under the hood, GymApp keeps your gains organized and your code robust.

---

##  Screens & Functionality

Here is a guided tour of every screen in the app, what it does, and how it helps you on your fitness journey.

### 1. Splash Screen (`LogoActivity`)
* **Functionality:** Welcomes the user with a custom frame-by-frame logo animation (`logo_animation.xml`) while asynchronously initializing the SQLite database (`AppDatabase`) and pre-populating default workouts and exercises.
* **Fun Fact:** Watching this animation for 2 seconds gives you the psychological equivalent of doing 5 push-ups.

---

### 2. Login Screen (`Login`)
* **Functionality:** Allows users to authenticate with their registered email and password. Features a "Remember Me" checkbox backed by `SharedPreferences` so you don't have to type your credentials after leg day exhaustion.
* **Example:**
  ![Login Screen](Foto-readme/login.png)
* **Fun Fact:** If you forget your password, the app won't judge you, but your trainer might. (Make sure to register first!).

---

### 3. Registration Screen (`Registro`)
* **Functionality:** New user sign-up screen collecting username, name, email, password, and birthdate. Includes **Camera integration** (`TakePicturePreview`) to snap your pre-workout selfie on the spot!
* **Example:**
  ![Registration Screen](Foto-readme/registro.png)
* **Fun Fact:** *“Without camera permission, you can continue without a photo... but are you even a gym bro if your profile picture isn't a mirror selfie?”*

---

### 4. Workouts Dashboard (`Workouts`)
* **Functionality:** The core hub displaying all available workout routines. Users can filter workouts by level (Beginner, Intermediate, Advanced, Spartan), toggle completion status, and navigate to routine details.
* **Example:**
  ![Workouts Screen](Foto-readme/workaut.png)
* **Fun Fact:** The workout list contains routines so intense that your phone battery drains faster during a HIIT session than during mobile gaming.

---

### 5. Exercise & Workout Details (`WorkoutDetail` & `ExerciseDetail`)
* **Functionality:** Provides a granular breakdown of each exercise within a workout (sets, reps, muscle groups, descriptions, and custom drawable illustrations/animations).
* **Example:**
  ![Exercise Detail](Foto-readme/ejercicio.png)
* **Fun Fact:** Reading the exercise description burns approximately 0.5 calories per minute.

---

### 6. User Profile & Settings (`Perfil`)
* **Functionality:** Displays user profile details, allows updating profile photos via camera or storage, switching app themes (Dark/Light mode via `AppCompatDelegate`), changing language preferences, and viewing personal fitness stats.
* **Example:**
  ![Profile & Theme](Foto-readme/perfil-tema.png)
* **Fun Fact:** Toggling Dark Mode instantly increases your gym intimidation factor by +15%.

---

## Developer Humour & Fun Facts ("Приколы")

- **The Eternal Gains DB Paradox:** Thanks to Android Jetpack Room, your bench press personal records and workout history persist safely in SQLite. Even if you quit the gym for 6 months in shame, your database will patiently remember every single missed squat.
- **Coroutines & Muscle Fatigue:** We use Kotlin Coroutines (`lifecycleScope`, `Dispatchers.IO`) so background database queries run smoother than your post-workout protein shake.
- **App Inspection Magic:** You can inspect the SQLite database live in Android Studio while testing — because true developers spot database bugs faster than drop sets.

---

## Technical Architecture & Tech Stack

GymApp is built following modern Android development standards:

- **Language:** 100% **Kotlin**
- **Architecture & UI:** Traditional View-based architecture using `ConstraintLayout`, `RecyclerView`, custom adapters (`ExerciseAdapter`, `WorkoutAdapter`), and Material Components.
- **Local Database:** **Android Jetpack Room** (Entities, DAOs, `AppDatabase` with pre-population transactions).
- **Asynchronous Operations:** **Kotlin Coroutines** for non-blocking UI threads and database input/output.
- **State Persistence:** `SharedPreferences` for session management and "Remember Me" functionality.
- **Hardware Integration:** `ActivityResultContracts.TakePicturePreview` and runtime permissions for device camera access.

### Database Inspection
Here is a peek at how the database entities and tables look under Android Studio's App Inspection tool:
![App Inspection](Foto-readme/App%20Inspection.png)

---

## Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://Name
   ```
2. **Open in Android Studio:**
   - Open Android Studio and select *Open an Existing Project*.
   - Navigate to the `RETO` directory of the cloned repository.
3. **Sync & Run:**
   - Wait for Gradle sync to complete.
   - Run the app on an emulator or a physical device (min SDK 24+).

---
*Built with heavy lifting, Kotlin, and lots of coffee ☕*
