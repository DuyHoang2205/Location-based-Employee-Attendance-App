# Project Structure
###### Here is the Project Structure for our Assignment. I haven't include the Admin Features though.

```
app/
├── data/
│   ├── local/                      # Room database
│   │    ├── AttendanceDao.kt
│   │    ├── AttendanceEntity.kt
│   │    └── AppDatabase.kt
│   ├── remote/                     # Firebase services (WIP)
│   │    ├── FirebaseService.kt
│   │    └── AuthService.kt
│   ├── repository/
│   │    ├── AuthRepository.kt
│   │    ├── AttendanceRepository.kt
│   │    └── AttendanceRepositoryImpl.kt
│   └── model/
│        ├── Attendance.kt
│        └── User.kt 
│
├── domain/
│    ├── usecase/
│    │    ├── CheckInUseCase.kt
│    │    ├── GetAttendanceHistoryUseCase.kt
│    │    └── SyncOfflineDataUseCase.kt
│
├── ui/
│    ├── auth/
│    │    ├── LoginScreen.kt
│    │    ├── SignupScreen.kt
│    │    └── AuthViewModel.kt
│    ├── home/
│    │    └── HomeScreen.kt
│    ├── attendance/
│    │    ├── AttendanceScreen.kt
│    │    └── AttendanceViewModel.kt
│    ├── navigation/                # (WIP) NavGraph, Routes
│    └── theme/                     # Material3 theme setup
│
├── utils/                          # Helper classes
│    ├── LocationUtils.kt
│    └── DateTimeFormat.kt
│
├── di/                             # Dependency injection
│    ├── AppModule.kt
│    └── DatabaseModule.kt
│
├── MainActivity.kt
├── MyApplication.kt
└── build.gradle
```
---
# 🛠️ Tech Stack
- Language: Kotlin
- UI: Jetpack Compose + Material3
- Architecture: MVVM + Clean Architecture
- Database: Room (local persistence)
- Backend: Firebase Authentication (working), Firestore (planned)
- DI: Hilt
---
# ⚙️ Setup Instructions

1. Clone the repo:
```
git clone <repo-url>
```
2. Open in Android Studio (latest).
3. Add your google-services.json from Firebase Console → App Settings.
4. Run Gradle sync.
5. Launch the app on an emulator/real device.
6. Other: Coroutines, StateFlow for reactive UI
---
# Example Authentication is done for testing purposes
- AuthRepository.kt: Handles login, signup, and logout using FirebaseAuth.
- AuthViewModel.kt: Exposes authentication state and methods to the UI.
- LoginScreen.kt & SignUpScreen.kt: UI for authentication.
- HomeScreen.kt: UI shown after successful authentication.
- MainActivity.kt: Hosts the navigation between screens.

To use a ViewModel with Hilt in a Jetpack Compose UI, inject the ViewModel using the hiltViewModel() function. 
This ensures dependencies are provided automatically by Hilt.
```kotlin
@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel() // Hilt provides the ViewModel instance
) 
```
- hiltViewModel() retrieves the AuthViewModel with all dependencies injected.
- The UI observes state and calls functions on the ViewModel.
- No manual ViewModel creation or dependency wiring is needed. 
---
# 🧪 Testing

### Unit Testing
- Business logic such as validation and utils are covered with JUnit tests.
- Example: `AttendanceValidatorTest.kt` validates employee IDs, coordinates, and accuracy.

### UI Testing
As required, we implemented **Jetpack Compose UI tests** to verify core workflows:

1. **LoginScreenTest**
   - Enters invalid credentials (`invalid-email`, `12345`)
   - Presses Login
   - Verifies Firebase error message `"The email address is badly formatted."` is displayed.
   - ✅ Covers **form submission** and error feedback.

2. **SettingScreenTest**
   - Logs in with test account → opens burger menu → navigates to Settings
   - Edits Name & Email → presses Save
   - Verifies Snackbar `"Saved"` is shown
   - ✅ Covers **navigation flow** and updating profile data.

3. **AttendanceReportScreenTest** (Admin/HR role only)
   - Logs in as HR/Admin test account → navigates to Reports
   - Verifies that summary block (`Summary`, `Present:`, `Absent:`, `Late:`) is displayed
   - ✅ Covers **list rendering** and HR reporting flow.

📌 **Result:** The requirement (“At least 1 meaningful Compose UI test”) was exceeded — we delivered 3 complete UI tests covering **form submission, navigation flow, and list rendering.**

---

# Dependencies
 * What I haven't add!

**UI dependencies**
 - Please add UI or Compose dependencies(I haven't added any yet)

**Testing dependencies (added)**
 - `androidx.compose.ui:ui-test-junit4`
 - `androidx.compose.ui:ui-test-manifest`
 - `com.google.dagger:hilt-android-testing`
 - `com.google.dagger:hilt-android-compiler` (kapt for androidTest)
 
 ## Backend Dependencies
    - Firebase Firestore ✔️
    - Firebase Authentication ✔️
    - Hilt for Dependency Injection ✔️
    - Room for local database ✔️
---
👨‍💻 Contributors
- Hoang Nguyen Bao Duy - s3927196
- Yeir Thu Aung - S3912026
- Ton Dat Toan - S4070286
- Nguyen Thi Ngoan - S3912026
---
>I will add more Exaplanation later. :+1:

>If you have any questions, please feel free to ask.

>If you want to contribute, please feel free to do so. :metal:
