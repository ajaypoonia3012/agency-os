# Multi-Platform Foundation & Architecture Roadmap

This document outlines the architectural enhancements introduced in **Phase 8A** to enable **Kotlin Multiplatform (KMP)** and **Compose Multiplatform** capabilities for future Desktop (Windows) and Web builds, while keeping the core Android application fully intact and functional.

---

## 1. Architectural Strategy

To prepare for multi-platform support, we abstracted platform-specific hardware and framework dependencies (Android Context, Bluetooth, biometrics, SQLite Room Builder, native notifications, and local file storage) behind **pure Kotlin interfaces** inside the `:core` layers.

```
                    +------------------------------------+
                    |        Pure Use Cases & VMs        |
                    +-----------------+------------------+
                                      |
                                      v
                    +-----------------+------------------+
                    |    Platform Abstraction Interface  |
                    | (PlatformPrinter, PlatformFile,..) |
                    +-----------------+------------------+
                                      |
                 +--------------------+--------------------+
                 |                                         |
                 v                                         v
    +------------+------------+               +------------+------------+
    |   Android Implementation |               |   Desktop Implementation|
    | (AndroidPlatformPrinter)|               | (DesktopPlatformPrinter)|
    +-------------------------+               +-------------------------+
```

---

## 2. Abstraction Registry & Module Responsibilities

The following platform services are fully abstracted:

| Service / Interface | Module | Responsibility | Android Implementation |
|---|---|---|---|
| `PreferenceRepository` | `:core:preferences` | Key-value settings DataStore manager | `PreferenceManager` (Android DataStore) |
| `PlatformFileManager` | `:core:files` | Path resolver, writer, reader, ZIP creator | `FileManager` (Android Internal Storage) |
| `PlatformPrinter` | `:core:common` | Paired Bluetooth devices scanning, SPP socket writing | `AndroidPlatformPrinter` (Android Bluetooth SPP) |
| `PlatformNotificationHandler` | `:core:common` | System bar alerts, task & payment reminders | `AndroidNotificationHandler` (Android NotificationManager) |
| `PlatformDatabaseFactory` | `:core:database` | Relational SQLite Room Database builder | `AndroidDatabaseFactory` (Android Room Database) |
| `PlatformBiometricAuthenticator` | `:core:security` | TouchID / FaceID security access check | `AndroidBiometricAuthenticator` (Android BiometricPrompt) |

---

## 3. Future Integration Roadmap

```mermaid
graph TD
    A[Phase 8A: Platform Abstraction Complete] --> B[Phase 8B: Desktop Module Setup]
    A --> C[Phase 8C: Web Module Setup]
    
    B --> B1[Implement DesktopPlatformPrinter via Java Bluetooth]
    B --> B2[Implement DesktopDatabaseFactory via SQLite JDBC Driver]
    B --> B3[Implement DesktopNotificationHandler via System Tray API]
    
    C --> C1[Implement WebDatabaseFactory via SQL.js or WASM Room]
    C --> C2[Implement WebNotificationHandler via Web Notifications API]
    C --> C3[Implement WebPlatformPrinter via Web Bluetooth API]
```

### A. Windows Desktop Module (`:desktop`)
1. **Database Access:** Create `DesktopDatabaseFactory` that resolves a local file path (`%APPDATA%/AgencyOS/agency_os.db`) using the Room driver for JDBC/Desktop.
2. **File Storage:** Create `DesktopPlatformFileManager` that maps directory types to native OS system locations (`%USERPROFILE%/Documents/AgencyOS/Designs`).
3. **Printing:** Create `DesktopPlatformPrinter` adapting print streams to local Bluetooth serial ports or system print queues.
4. **Security:** Implement `DesktopBiometricAuthenticator` defaulting to Windows Hello APIs or PIN codes validation.

### B. Web App Module (`:web`)
1. **Database Access:** Implement Web driver utilizing Room on WASM/SQL.js persisting to Web SQL or Origin Private File System.
2. **Printing:** Use Web Bluetooth API to pair and print receipts on local thermal printers.
3. **Notifications:** Forward to Web Notification API.

---

## 4. Gradle & Dependency Graph Upgrades
For full multiplatform activation, we can transition the target build files:
- From: `id("com.android.library")`
- To: `kotlin("multiplatform")`

And declare targets inside the kotlin block:
```kotlin
kotlin {
    androidTarget()
    jvm("desktop")
    wasmJs("web")
    
    sourceSets {
        val commonMain by getting {
            dependencies {
                // Shared KMP dependencies (Room, DataStore, Coroutines)
            }
        }
        val androidMain by getting
        val desktopMain by getting
    }
}
```
All feature modules can remain shared JVM/Android components.
