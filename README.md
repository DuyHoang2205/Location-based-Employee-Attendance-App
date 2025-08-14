# Project Structure
###### Here is the Prject Structure for our Assignment. I haven't include the Admin Features though.

```
app/
├── data/
│   ├── local/                      # Room database (offline) (Not Done!)
│   │    ├── AttendanceDao.kt
│   │    ├── AttendanceEntity.kt
│   │    └── AppDatabase.kt
│   ├── remote/                     # Firebase Firestore API calls (Not Done!)
│   │    ├── FirebaseService.kt
│   │    └── AuthService.kt
│   ├── repository/
│   │    └── AuthRepository.kt
│   └── model/                      # Shared models between layers(We add more later)
│        ├── Attendance.kt
│        └── User.kt 
│
├── domain/                         # Business logic(We can also add business logic in viewModel)
│    ├── usecase/
│    │    ├── CheckInUseCase.kt
│    │    ├── GetAttendanceHistoryUseCase.kt
│    │    └── SyncOfflineDataUseCase.kt
│       
├── ui/
│    ├── navigation/                # Navigation folder
│    │    ├── NavGraph.kt            # Defines navigation graph
│    │    └── Routes.kt              # Sealed class or constants for routes
│    │
│    ├── auth/                       # Login/Register screen
│    │    ├── LoginScreen.kt
│    │    ├── SignupScreen.kt
│    │    └── AuthViewModel.kt
│    ├── home/                       # Show HomeScreen after login or Dashboard
│    │    ├── HomeScreen.kt
│    │    └── HomeViewModel.kt
│    ├── attendance/                 # Check-in/out + history (Add more screens Accordingly)
│    │    ├── AttendanceScreen.kt
│    │    ├── AttendanceViewModel.kt
│    │    └── components/            # Reusable Compose UI
│    └── theme/                      # Colors, typography, styles
│         ├── Color.kt
│         ├── Theme.kt
│         └── Type.kt
│
├── utils/                           # Helper classes (In case needed)
│    ├── LocationUtils.kt
│    |── DateTimeFormat.kt
│    
│    
│
├── di/                              # Dependency injection (Hilt)
│    └── AppModule.kt
│
├── MainActivity.kt                  # Hosts NavHostController
├── MyApplication.kt                 # Application class
└── build.gradle
```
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
# Dependencies
 * What I haven't add!

**UI dependencies**
 - Please add UI or Compose dependencies(I haven't added any yet)
 
 ## Backend Dependencies
    - Firebase Firestore ✔️
    - Firebase Authentication ✔️
    - Hilt for Dependency Injection ✔️
    - Room for local database ✔️
---
>I will add more Exaplanation later. :+1:

>If you have any questions, please feel free to ask.

>If you want to contribute, please feel free to do so. :metal:
