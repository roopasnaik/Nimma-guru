## Nimma-Guru (Android)

Community Mentorship Platform that connects retired teachers/engineers/skilled elders (“Gurus”) with village students for mentorship and after-school learning.

### Tech
- **Kotlin**
- **XML layouts + Material Design 3**
- **MVVM + Clean Architecture-ish layering (ui / domain models / data repositories)**
- **Navigation Component (single-activity)**
- **ViewBinding**
- **Firebase Authentication + Firestore + Storage**
- **Coroutines**
- **RecyclerView + CardView**
- **Lottie animations**

---

## Setup (Android Studio)

### 1) Open the project
- Open Android Studio → **Open** → select the `Nimma-Guru` folder.

### 2) Firebase setup
This project is wired for Firebase but you must provide your own Firebase config.

- Create a Firebase project in Firebase Console.
- Add an Android app with package name:
  - `com.nimmaguru.app`
- Download `google-services.json` and place it here:
  - `app/google-services.json`

Enable in Firebase Console:
- **Authentication** → enable **Email/Password** and **Google**
- **Firestore Database**
- **Storage**

### 3) Google Sign-In
In Firebase Console → Authentication → Sign-in method → Google:
- Ensure SHA-1 is added for your debug keystore (Android Studio can show it).

Also update this string if needed:
- `app/src/main/res/values/strings.xml` → `default_web_client_id`
  - You can copy it from `google-services.json` (or Firebase Assistant).

### 4) Firestore data structure (suggested)

Collections:
- `users/{uid}`
  - `fullName` (string)
  - `email` (string)
  - `phone` (string)
  - `role` ("GURU" | "STUDENT")
  - `createdAt` (timestamp)

- `gurus/{uid}`
  - `fullName`, `age`, `villageName`, `skills` (array), `experience`, `availableTime`, `languages` (array), `bio`
  - `imageUrl` (string)
  - `rating` (number)
  - `updatedAt` (timestamp)

- `sessions/{sessionId}`
  - `studentId`, `guruId`, `subject`, `date`, `time`, `venue`, `notes`
  - `status` ("BOOKED" | "COMPLETED" | "CANCELLED")
  - `createdAt` (timestamp)

- `thankYouNotes/{noteId}`
  - `fromStudentId`, `toGuruId`, `message`
  - `createdAt` (timestamp)

### 5) Run
- Sync Gradle
- Run on an emulator/device (Android 8+ recommended).

---

## Notes
- `gradle/wrapper/gradle-wrapper.jar` is not committed by this generator. If Android Studio asks for it, use:
  - **File → Settings → Build Tools → Gradle** and re-sync, or
  - run Gradle wrapper generation from a local Gradle install.

