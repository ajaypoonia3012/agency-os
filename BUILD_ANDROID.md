# Building and Packaging the AgencyOS Android App

This document details the build requirements, environment variables, commands, and installation processes for the Android target of AgencyOS.

---

## 1. Build Environment Specifications

| Component | Target Version / Level | Notes |
|---|---|---|
| **Android Studio** | Android Studio Koala (2024.1.1) / Ladybug (2024.2.1) | Recommended IDE |
| **JDK** | JDK 17 (Amazon Corretto or JetBrains Runtime) | Required for Gradle compile steps |
| **Gradle** | Version 8.5.2 | Build tool wrapper |
| **Compile SDK** | 34 | Android 14.0 |
| **Target SDK** | 34 | Android 14.0 |
| **Min SDK** | 26 | Android 8.0 (Oreo) |

---

## 2. Dependency Injection & Local Database Config
- **Dagger Hilt:** All platform abstractions (`PlatformFileManager`, `PlatformBiometricAuthenticator`, `PlatformPrinter`, `PlatformDatabaseFactory`, `PlatformNotificationHandler`) are bound to Android-specific implementations in their respective modules.
- **Room Database:** Utilizes Room 2.6.1 with automated SQLite table construction.

---

## 3. Build & Compilation Instructions

Open a terminal at the project root and execute the following commands:

### A. Clean Build Cache
```powershell
./gradlew clean
```

### B. Compile Android Sources
```powershell
./gradlew compileDebugKotlin
```

### C. Build Signed Debug APK
```powershell
./gradlew :app:assembleDebug
```

---

## 4. APK Output Location

Once compilation succeeds, the signed debug APK is generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 5. Installation Instructions

### A. Install via ADB (Command Line)
If you have a physical device or emulator connected with USB debugging enabled, run:
```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### B. Manual Installation (Sideloading)
1. Copy `app-debug.apk` to your phone's storage.
2. Open the file manager on your Android device and locate the APK.
3. Tap the file to install. If prompted, enable **"Install from Unknown Sources"** in settings.
