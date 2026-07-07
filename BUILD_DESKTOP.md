# Building & Packaging the AgencyOS Windows Desktop App

This document outlines instructions to build, execute, debug, and bundle the **Compose Multiplatform Desktop** edition of AgencyOS.

---

## 1. Project Directory Structure

```
d:/agency-os/agency-os/
├── desktop/
│   ├── build.gradle.kts     # Desktop Compose Multiplatform Gradle config
│   └── src/jvmMain/
│       └── kotlin/
│           ├── com/example/agencyos/
│           │   ├── desktop/
│           │   │   ├── Main.kt                     # App Entry Point
│           │   │   ├── DesktopPlatformServices.kt  # JVM implementations
│           │   │   ├── DesktopRepositories.kt      # Local persistence layer
│           │   │   └── DesktopStringProvider.kt    # Dynamic language helper
│           │   └── R.kt                            # Android R.string stub mapping
│           └── androidx/compose/ui/res/
│               └── stringResource.kt               # Custom Compose Desktop stub
└── BUILD_DESKTOP.md         # This documentation file
```

---

## 2. Development & Run Instructions

To compile and launch the desktop application locally, execute:

```powershell
./gradlew :desktop:run
```

---

## 3. Package and Native Compilation Tasks

We configured the standard **Compose Desktop plugin** tasks within `:desktop:build.gradle.kts`. Use the following commands to produce native Windows components:

### A. Run in Development Mode
```powershell
./gradlew :desktop:run
```

### B. Compile JVM Jar File
```powershell
./gradlew :desktop:jar
```

### C. Create Native Windows Executable (.exe)
Generates the native executable distribution folder containing all DLLs and a launching `.exe`:
```powershell
./gradlew :desktop:createDistributable
```
*Output Path:* `desktop/build/compose/binaries/main/app`

### D. Create MSI Installer (.msi)
Bundles the executable into a setup MSI installer for easy installation:
```powershell
./gradlew :desktop:packageMsi
```
*Output Path:* `desktop/build/compose/binaries/main/msi`

### E. Create EXE Installer Setup (.exe)
Bundles the executable into a setup EXE installer:
```powershell
./gradlew :desktop:packageExe
```
*Output Path:* `desktop/build/compose/binaries/main/exe`
