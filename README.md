# 🩸 Blood Donor Finder App

An Android application designed to connect blood donors with individuals in urgent need of blood. The application provides an easy-to-use platform to search for nearby donors by blood group and location, post blood requests, and manage donor profiles.

---

## 🌟 Key Features

* **🔐 User Authentication**: Secure Login & Registration with password hashing.
* **🏠 Interactive Dashboard**: Quick access to donor search, request creation, and recent activity.
* **🔎 Donor Search**: Filter blood donors by **Blood Group** and **Location/City**.
* **📝 Donor Registration**: Register as a blood donor by providing blood group, location, contact details, and availability.
* **🆘 Blood Requests**: Post urgent blood requests with details (patient name, blood group, hospital, location, contact).
* **📋 View & Manage Requests**: View all active blood requests in real-time.
* **👤 User Profile Management**: Edit profile details, view donation status, and manage personal requests.
* **💾 Local SQLite Database**: Reliable offline storage for users, donors, and blood request data.

---

## 🛠️ Tech Stack & Tools

* **Language**: Java
* **UI Design**: XML, Material Design Components
* **Database**: SQLite (`SQLiteOpenHelper`)
* **Architecture Pattern**: MVC / Activity-based with View Binding
* **Min SDK**: 24 (Android 7.0)
* **Target SDK**: 34+

---

## 📁 Project Structure

```text
com.example.blooddonerfinderapp
 ├── activities
 │    ├── SplashActivity.java          # App Splash Screen
 │    ├── LoginActivity.java           # Login Screen
 │    ├── RegisterActivity.java        # Registration Screen
 │    ├── HomeActivity.java            # Main Dashboard
 │    ├── DonorRegistrationActivity.java # Become a Donor
 │    ├── SearchDonorsActivity.java    # Search Donors by Blood Group/Location
 │    ├── DonorDetailsActivity.java   # Detailed Donor View
 │    ├── RequestBloodActivity.java    # Create Blood Request
 │    ├── BloodRequestsActivity.java   # View All Blood Requests
 │    └── ProfileActivity.java         # User Profile Screen
 ├── adapters
 │    ├── DonorAdapter.java            # RecyclerView Adapter for Donors
 │    └── BloodRequestAdapter.java     # RecyclerView Adapter for Requests
 ├── database
 │    └── DatabaseHelper.java          # SQLite Helper for Database Operations
 ├── models
 │    ├── User.java                    # User Model
 │    ├── Donor.java                   # Donor Model
 │    └── BloodRequest.java            # Blood Request Model
 └── utils
      ├── SecurityUtils.java           # Password Encryption/Hashing
      ├── SessionManager.java          # User Session Management
      └── ValidationUtils.java         # Input Validation Helpers
```

---

## 🚀 Getting Started

### Prerequisites

* Android Studio Ladybug (2024.2.1) or newer
* JDK 17 or higher
* Android SDK 34
* Android Device / Emulator running Android 7.0 (API level 24) or higher

### Installation

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/YOUR_USERNAME/blood-donor-finder-app.git
   ```

2. **Open in Android Studio**:
   - Launch Android Studio.
   - Click **Open** and select the cloned project folder.

3. **Build & Run**:
   - Let Gradle sync completely.
   - Click **Run** (`Shift + F10`) to launch the app on your connected device or emulator.

---

## 🤝 Contributing

Contributions are welcome! If you have any suggestions, bug fixes, or improvements:
1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git checkout -b feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the `LICENSE` file for details.
