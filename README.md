# CS-360 Mobile Architecture and Programming

**Darius Tatum** · Southern New Hampshire University

Portfolio repository for CS-360: Mobile Architecture and Programming. The centerpiece project is **Warehouse Inventory** (Option 1), an offline Android app built in Java for small warehouse teams to track floor stock on a phone or tablet.

## Files

| File | What it is |
|---|---|
| `DariusTatum_Option1_InventoryApp.zip` | Project Three Android Studio project archive containing the finalized UI layouts from Project Two, SQLite persistence, runtime `SEND_SMS` alerts, and instrumented tests. |
| `DariusTatum_Option1_InventoryApp_LaunchPlan.docx` | Project Three App Launch Plan covering the Play Store listing, icon direction, Android version compatibility (`minSdk 24` to `targetSdk 37`), minimal permissions, and monetization plan. |
| `DariusTatumOption1InventoryApp/` | Unzipped Android Studio project source (Java activities, SQLite helper, RecyclerView adapter, XML layouts, and tests) for browsing directly on GitHub. |

## Reflection

**Briefly summarize the requirements and goals of the app you developed. What user needs was this app designed to address?**
I built Warehouse Inventory (Option 1), an offline Android app for small warehouse teams and shift workers who need a fast way to track floor stock without paper sheets or spreadsheets. The core requirements were local user login and account creation, a persistent SQLite database that starts as an empty shell, full create, read, update, and delete support in a grid view, and optional runtime SMS alerts when stock drops to zero. It addresses the need for quick, reliable stock counts on a phone or floor tablet even when there is no internet connection or cellular plan.

**What screens and features were necessary to support user needs and produce a user-centered UI for the app? How did your UI designs keep users in mind? Why were your designs successful?**
The app uses four focused screens: `LoginActivity` for signing in or registering a staff account, `InventoryActivity` for the 2-column stock grid, `ItemDetailActivity` for adding or editing an item's name, count, and aisle notes, and `SmsPermissionsActivity` for managing the supervisor phone number and `SEND_SMS` access. I kept floor workers in mind by putting large `+` and `-` buttons right on each card, adding a delete confirmation dialog to prevent accidental taps, and switching zero-stock cards to high-contrast red alert styling so shortages stand out at a glance. The layout worked well because common shift tasks like adjusting a count take one tap, and the empty-state prompt guides a brand-new user instead of leaving a blank screen.

**How did you approach the process of coding your app? What techniques or strategies did you use? How could those techniques or strategies be applied in the future?**
I built the UI screens first and then wired in persistence and permissions one layer at a time so each piece could be verified before moving on. To keep the code readable and easy to maintain, I isolated all SQLite queries and SHA-256 password hashing inside `InventoryDatabaseHelper`, kept all permission checks and `SmsManager` logic inside `SmsAlertHelper`, and routed card button clicks from `InventoryAdapter` back to `InventoryActivity` through a callback interface so database writes stay in one place. Splitting data, helper logic, and UI like this makes future projects much easier to debug, test, or swap from local SQLite to a remote backend later without rewriting every screen.

**How did you test to ensure your code was functional? Why is this process important, and what did it reveal?**
I combined automated JUnit and AndroidX instrumented tests in `InventoryDatabaseTest` with hands-on walkthroughs on an Android 16 (API 36) emulator. The instrumented tests checked that a fresh database starts empty, case-insensitive duplicate usernames are rejected, inventory CRUD survives closing and reopening SQLite, and the supervisor phone setting persists in `SharedPreferences`. Running the full UI flow on the emulator mattered just as much because it exposed two real edge-to-edge display issues that the layout preview missed: light status bar icons faded into the light background, and the `SMS ALERTS` menu text looked too dark on the navy toolbar. Catching those on a live emulator let me fix both with `windowLightStatusBar="true"` and a dark toolbar theme overlay before packaging the app.

**Consider the full app design and development process from initial planning to finalization. Where did you have to innovate to overcome a challenge?**
The trickiest balance was supporting `SEND_SMS` alerts across Android versions from `minSdk 24` up to `targetSdk 37` without breaking the app on Wi-Fi tablets or when a user taps Deny. Android 12 (API 31) deprecated `SmsManager.getDefault()`, and devices without cellular hardware can throw errors if telephony is assumed. I handled this inside `SmsAlertHelper` by checking `Build.VERSION.SDK_INT` to pick the right `SmsManager` lookup, marking `android.hardware.telephony` as `required="false"` in `AndroidManifest.xml`, sanitizing formatted phone numbers, and wrapping the send call so any denial or missing radio falls back cleanly to an in-app toast notice while login and stock tracking keep working.

**In what specific component of your mobile app were you particularly successful in demonstrating your knowledge, skills, and experience?**
The strongest part of the build is how `InventoryDatabaseHelper`, `InventoryAdapter`, and `InventoryActivity` work together as a clean data flow. `InventoryDatabaseHelper` enforces `COLLATE NOCASE` unique usernames, hashes passwords with SHA-256 instead of saving plain text, clamps negative counts, and uses try-with-resources cursors so resources do not leak. On the UI side, `InventoryAdapter` uses `getBindingAdapterPosition()` so card actions stay accurate after inserts or deletes, and `InventoryActivity` updates SQLite before refreshing the card or firing a zero-stock alert. Together, those classes show practical Android architecture, defensive coding, and persistence working smoothly end to end.

## Built With

- Java 11 and Android SDK (`minSdk 24`, `targetSdk 37`, `compileSdk 37`)
- SQLite (`SQLiteOpenHelper`) and `SharedPreferences`
- AndroidX `AppCompat`, `ConstraintLayout`, `RecyclerView`, and Material Components
- JUnit 4 and AndroidX instrumented tests
