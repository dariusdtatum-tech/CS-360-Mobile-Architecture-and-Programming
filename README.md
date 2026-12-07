# CS-360 Mobile Architecture and Programming

**Darius Tatum** · Southern New Hampshire University

This repository holds my coursework portfolio for CS-360: Mobile Architecture and Programming. The main project is **Warehouse Inventory** (Option 1), an offline Android app built in Java for small warehouse teams to track floor stock on a phone or tablet.

## Repository Status

This repository is set up for Module 7 Portfolio Prep. In Module 8, I will upload the final Android Studio project files, launch plan documentation, and course reflection here.

## Application Overview

- **Local Authentication:** Staff sign in or register local accounts stored in SQLite (`users` table) with case-insensitive usernames and SHA-256 password hashing.
- **Persistent Inventory Grid:** Full create, read, update, and delete operations backed by SQLite (`inventory` table) and displayed in a 2-column `RecyclerView` grid with quick `+` and `-` quantity controls.
- **Zero-Stock Alerts:** Items at `0` switch to high-contrast alert cards. If the user grants runtime `SEND_SMS` permission, hitting zero stock texts the saved supervisor number via `SmsManager`. If denied or on a Wi-Fi tablet without cellular hardware, the app falls back to an in-app toast so all core features keep working.
- **Android Version Compatibility:** Targets `targetSdk 37` with `minSdk 24`, handling the Android 12 (`API 31`) `SmsManager` lookup change via `Build.VERSION.SDK_INT` and Android 16 edge-to-edge status bar and toolbar contrast.

## Built With

- Java 11 and Android SDK (`minSdk 24`, `targetSdk 37`, `compileSdk 37`)
- SQLite (`SQLiteOpenHelper`) and `SharedPreferences`
- AndroidX `AppCompat`, `ConstraintLayout`, `RecyclerView`, and Material Components
- JUnit 4 and AndroidX instrumented tests
