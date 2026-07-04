# ShopNhanh E-Commerce Platform

Welcome to **ShopNhanh**, a complete native mobile e-commerce platform. This project consists of a high-performance RESTful API backend and a feature-rich, Material-Design-optimized Android client app.

---

## Project Structure

```text
├── AndroidStudioProjects (Root - Android Client)
│   ├── app/                      # Android Module (Java source code & XML layouts)
│   ├── gradle/                   # Dependency Version Catalog configs
│   ├── docs/                     # Design System & API Guides
│   └── build.gradle.kts          # Top-level Gradle build file
│
└── backend/                      # Node.js + Express.js API Server
    ├── src/                      # MVC source code (routes, controllers, models, config)
    ├── seed.sql                  # Vietnamese-localized product & category seed data
    └── database.sqlite           # SQLite Database file
```

---

## Section 1: Backend Setup & Execution

The backend server is built using **Node.js**, **Express.js**, and **SQLite**. It handles user authentication (via JWT), product listing, cart operations, checkout processing, and product reviews.

### Prerequisites
*   [Node.js](https://nodejs.org/) (v16.0.0 or higher recommended)
*   [npm](https://www.npmjs.com/) (Node Package Manager)
*   SQLite command line tools (Optional, for database inspection)

### 1. Installation
Navigate to your backend server directory and install the required npm dependencies:
```bash
cd /home/hans/Documents/Android/backend  # Replace with your actual path
npm install
```

### 2. Configuration
Create a `.env` file in the root of your backend directory (if not already present):
```env
PORT=3000
JWT_SECRET=75257075dcd49147cbba21d334568025
```

### 3. Database Initialization & Seeding
The backend is configured to **automatically create** the SQLite database file (`database.sqlite`) and its associated tables upon initial startup. 

To seed the database with Vietnamese-localized products, categories, and review data:
```bash
# Run this inside the backend folder to apply the seed script
sqlite3 database.sqlite < seed.sql
```

### 4. Running the Server
To start the development server with **nodemon** (auto-reloads on file changes):
```bash
npm run dev
```
For production startup:
```bash
npm start
```
The server will bind and listen on: `http://localhost:3000`.

---

## Section 2: Android Client Setup & Execution

The client application is built with native **Java**, **Retrofit 2** for REST APIs, **Glide** for image loading, and **Material Design 3**.

### Prerequisites
*   [Android Studio](https://developer.android.com/studio) (Ladybug or newer recommended)
*   JDK 11 or higher
*   Android SDK 34+ installed

### 1. Opening the Project
1. Open Android Studio.
2. Select **Open an Existing Project**.
3. Choose the root folder: `/home/hans/AndroidStudioProjects` (or your local directory).
4. Wait for Gradle sync to complete.

### 2. Configuring Server API URL
Open the class `ApiClient.java` located at:
`app/src/main/java/com/example/androidtest/api/ApiClient.java`

Configure the `BASE_URL` value depending on your test device:
```java
// If testing using Android Emulator
private static final String BASE_URL = "http://10.0.2.2:3000/api/";

// If testing on a physical Android device (device must be on the same Wi-Fi network)
private static final String BASE_URL = "http://<YOUR_LOCAL_IP_ADDRESS>:3000/api/";
```

### 3. Compiling and Running
*   **Via Android Studio UI**: Click the **Run** green arrow button at the top toolbar to build and deploy to your connected device/emulator.
*   **Via Command Line**:
    ```bash
    ./gradlew assembleDebug
    ```
    This compiles the application and generates the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Highlighted UX Features

Once running, you can explore the following custom-built UX workflows:
*   **Floating Navigation Pill**: High-contrast, rounded navigation panel built with glassmorphism effects and elevated drop shadows.
*   **Debounced Auto-Search**: Input searches on the Home Screen; query requests are automatically debounced (300ms delay) to limit redundant network traffic.
*   **Parallax Collapsing Toolbar**: The product detail image collapses smoothly into the action bar upon scrolling.
*   **Swipe-to-Delete Cart Items**: Drag items left in the shopping cart to delete them immediately with vibrant background transitions.
*   **Inline Post-Delivery Rating**: Prompts users to rate completed orders via simple, transparent Material Dialog ratings.
