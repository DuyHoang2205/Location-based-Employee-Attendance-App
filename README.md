# Project Structure
###### Here is the Project Structure for our Assignment. I haven't include the Admin Features though.

```
app/
├── src/
│   ├── main/java/com/phuonghai/jscattendanceapp
│   │   ├── MyApplication.kt
│   │   ├── MainActivity.kt
│   │   │
│   │   ├── ui/
│   │   │   ├── navigation/         # Drawer, Scaffold, Screens, Role
│   │   │   ├── theme/              # Material3 theme, gradients
│   │   │   ├── component/
│   │   │   │   └── employee/screen/ # Profile, Settings
│   │   │   └── screen/
│   │   │       ├── auth/           # Login, Signup, AuthViewModel
│   │   │       ├── attendance/     # AttendanceScreen, AttendanceViewModel
│   │   │       ├── faceid/         # FaceAttendanceScreen, CameraPreview, RegisterFaceScreen, FaceAuthViewModel
│   │   │       │                    
│   │   │       └── hr/             # HRDashboard, Reports
│   │   │
│   │   ├── data/
│   │   │   ├── local/              # Room (AttendanceDao, Entity, DB)
│   │   │   ├── remote/             # Firebase services (Auth, Firestore)
│   │   │   ├── repository/         # Repository interfaces & impl
│   │   │   └── model/              # Attendance, User
│   │   │
│   │   ├── domain/
│   │   │   └── usecase/            # CheckIn, GetHistory, SyncOffline
│   │   │
│   │   ├── di/                     # Hilt DI modules
│   │   └── utils/                  # Location, DateTime, Attendance utils
│   │
│   ├── androidTest/                # Compose UI Tests
│   │   ├── CustomTestRunner.kt
│   │   ├── ui/screen/auth/LoginScreenTest.kt
│   │   ├── ui/screen/settings/SettingScreenTest.kt
│   │   └── ui/screen/report/AttendanceReportScreenTest.kt
│   │
│   └── test/                       # Unit Tests
│       ├── SyncRetryTest.kt
│       ├── utils/AttendanceUtilsTest.kt
│       ├── utils/AttendanceValidatorTest.kt
│       └── model/AttendanceRecordTest.kt
│
└── build.gradle

```
---
# 🔑 Features
- Authentication: Email/Password via Firebase
- Face Recognition Login: Register and log in with personal face embedding
- Attendance Logging: Auto check-in/out based on geofence
- Profile & Settings: Update user details, theme, preferences
- Offline Sync: Room DB + Firestore merge
- HR Reports: Attendance summaries (Present/Absent/Late)
- Dark/Light Theme with gradient header auto-adapt
- Unit & UI Testing integrated
---
# 🛠️ Tech Stack
- Language: Kotlin
- UI: Jetpack Compose + Material3
- Architecture: MVVM + Clean Architecture
- Database: Room (local persistence)
- Backend: Firebase Authentication (working), Firestore (planned)
- AI/ML: Face Recognition (custom embeddings, Firestore storage)
- Model: MobileFaceNet
- DI: Hilt
- Asynchronous: Coroutines + StateFlow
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
6. App requires camera permission for Face ID login
7. Other: Coroutines, StateFlow for reactive UI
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

# 📦 Dependencies
 **Core**
- `androidx.core:core-ktx`
- `androidx.lifecycle:lifecycle-runtime-ktx`
- `androidx.activity:activity-compose`
- `androidx.navigation:navigation-compose`
- `androidx.hilt:hilt-navigation-compose`
- `androidx.room:room-runtime + room-ktx + room-compiler (kapt)`

**Compose**
- `androidx.compose.ui:ui`
- `androidx.compose.material3:material3`
- `androidx.compose.foundation:foundation`
- `androidx.compose.ui:ui-tooling-preview`
- `androidx.compose.ui:ui-tooling`

**Firebase**
- `com.google.firebase:firebase-auth`
- `com.google.firebase:firebase-firestore`
- `com.google.firebase:firebase-storage`

**Hilt**
- `com.google.dagger:hilt-android`
- `com.google.dagger:hilt-compiler (kapt)`

**ML & Camera**
- `androidx.camera:camera-core`
- `androidx.camera:camera-lifecycle`
- `androidx.camera:camera-view`
- `androidx.camera:camera-camera2`

**Testing**
- `junit:junit`
- `androidx.test.ext:junit`
- `androidx.test.espresso:espresso-core`
- `androidx.compose.ui:ui-test-junit4`
- `androidx.compose.ui:ui-test-manifest`
- `com.google.dagger:hilt-android-testing`
- `com.google.dagger:hilt-android-compiler (androidTest kapt)`


**Testing dependencies (added)**
 - `androidx.compose.ui:ui-test-junit4`
 - `androidx.compose.ui:ui-test-manifest`
 - `com.google.dagger:hilt-android-testing`
 - `com.google.dagger:hilt-android-compiler (kapt for androidTest)`
 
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
