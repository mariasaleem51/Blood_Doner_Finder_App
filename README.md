# 🩸 BloodLink – Save Lives (Blood Donor Finder App)

**BloodLink** is a complete, modern Android application built in **Java** and **XML** designed to connect blood donors with individuals in urgent need of blood transfusion. It features dual database capabilities with local **SQLite** offline persistence and online **Firebase Realtime Database** synchronization.

---

## 🌟 Key Features

* **🔐 User Authentication**: Secure Register & Login with SHA-256 password hashing and session management (`SharedPreferences`).
* **🏠 Dashboard & Shortcuts**: Instant access to search donors, donor registration, post blood requests, blood group filter shortcuts (A+, A-, B+, B-, AB+, AB-, O+, O-), and recent requests.
* **🔎 Search Donors**: Filter blood donors by **Blood Group** and search by **City** with clean RecyclerView card layouts and empty states.
* **📝 Become a Donor**: Register or update donor details (Age, Blood group, Contact, City, Address, and Availability status).
* **📞 One-Touch Calling**: Directly place phone calls to blood donors using implicit Android Intents (`ACTION_DIAL`).
* **🆘 Blood Requests**: Post urgent blood requests with patient details, hospital name, city, units required, contact info, and emergency details.
* **📋 View & Manage Requests**: View active blood requests, update request status to `FULFILLED`, or delete requests with confirmation dialogs.
* **👤 User Profile**: Manage account details, donor profile status, personal blood requests, and secure logout.
* **💾 Dual Database Engine**: 
  - **SQLite Database**: Full offline capabilities for university demo & offline environments.
  - **Firebase Realtime Database**: Real-time cloud sync for users, donors, and blood requests.

---

## 🛠️ Tech Stack

* **Language**: Java
* **UI Layouts**: XML (Material Design 3 Components)
* **Local Database**: SQLite (`SQLiteOpenHelper`)
* **Cloud Database**: Firebase Realtime Database
* **Architecture**: View Binding + MVC Activity Pattern
* **Minimum SDK**: API 24 (Android 7.0)
* **Target SDK**: API 36

---

## 📁 Project Structure

```text
com.example.blooddonerfinderapp
 ├── activities
 │    ├── SplashActivity.java           # Screen 1: Splash screen & session check
 │    ├── LoginActivity.java            # Screen 2: User authentication
 │    ├── RegisterActivity.java         # Screen 3: User account creation
 │    ├── HomeActivity.java             # Screen 4: Home Dashboard & shortcuts
 │    ├── DonorRegistrationActivity.java# Screen 5: Donor registration & profile update
 │    ├── SearchDonorsActivity.java     # Screen 6: Search & filter donors
 │    ├── DonorDetailsActivity.java    # Screen 7: Comprehensive donor details & dialer
 │    ├── BloodRequestActivity.java     # Screen 8: Post emergency blood request form
 │    ├── BloodRequestsListActivity.java# Screen 9: RecyclerView list of all blood requests
 │    └── UserProfileActivity.java      # Screen 10: User profile, my requests, & logout
 ├── adapters
 │    ├── DonorAdapter.java             # RecyclerView Adapter for Donor Cards
 │    └── BloodRequestAdapter.java      # RecyclerView Adapter for Blood Requests
 ├── database
 │    ├── DatabaseHelper.java           # SQLiteOpenHelper for offline persistence
 │    └── FirebaseHelper.java           # Firebase Realtime Database integration helper
 ├── models
 │    ├── User.java                     # User Model
 │    ├── Donor.java                    # Donor Model
 │    └── BloodRequest.java             # Blood Request Model
 └── utils
      ├── SecurityUtils.java            # SHA-256 Password Hashing
      ├── SessionManager.java           # SharedPreferences Login Session Manager
      └── ValidationUtils.java          # Email, Phone, Age & Text Input Validators
```

---

## 🚀 Setup & Execution Instructions

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/mariasaleem51/Blood_Doner_Finder_App.git
   ```

2. **Open in Android Studio**:
   - Open Android Studio.
   - Select **Open an Existing Project** and navigate to `blooddonerfinderapp2`.

3. **Firebase Realtime Database Configuration**:
   - `google-services.json` is located in the `app/` root directory.
   - Database URL is configured: `https://bloodlink-f592e-default-rtdb.firebaseio.com`.

4. **Build & Run**:
   - Connect your Android device or start an emulator.
   - Click **Run (`Shift + F10`)** or execute `./gradlew assembleDebug`.

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
