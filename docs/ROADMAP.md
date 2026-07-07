# Development Roadmap

AgencyOS will be built incrementally through 7 structured phases. Each phase represents a group of interrelated features that build upon the previous ones.

## Phase 1: Architecture & Foundation (Completed)
*Target: Base Project Construction*
- [x] Establish multi-module structure with Version Catalog.
- [x] Initialize Git configuration and documentation.
- [x] Implement `:core:common` utilities.
- [x] Implement `:core:security` cryptographic utilities.
- [x] Implement `:core:ui` styling frameworks.
- [x] Implement `:core:database` Room layer.

## Phase 2: Authentication & Company Engine (Completed)
*Target: Session Management & Dynamic Branding*
- [x] Implement `:features:auth` module (PIN, Biometric login).
- [x] Define role hierarchies and check mechanisms.
- [x] Implement `:features:company` settings panel.
- [x] Hook up database profile changes to Compose themes.

## Phase 3: Client CRM & Timeline (Completed)
*Target: Contacts, Leads, and Engagement Logging*
- [x] Lead capture form.
- [x] Client details view.
- [x] Notes and follow-ups scheduler.
- [x] Combined client timeline activities feed.

## Phase 4: Advanced Project Workspace Architecture (Completed)
*Target: Templating, Time Tracking, Financials, and File Managers*
- [x] Reusable project template blueprints and instantiation.
- [x] Task timer controls and timesheet logging.
- [x] Financial tracking (profit, margins, tax, discounts, budget remaining).
- [x] Task predecessor dependency linkages.
- [x] Extensible workflow rules engine.
- [x] Master and custom credential types.
- [x] Strongly typed EventBus and Notification listeners.

## Phase 5: Invoice Engine, Service Package & Catalog (Completed)
*Target: Quotations, Invoices, Service Catalogs, and Thermal Receipts*
- [x] Master service category catalog and seeded categories.
- [x] Bundle package pricing template catalog engine.
- [x] Line item billing calculator (GST/SGST/IGST tax, item & invoice discounts).
- [x] Quotation pitch engine with auto-approved project workspace workflow prompt.
- [x] Document sequence numbers generator and invoice/receipt layout records.
- [x] Partial payment allocations ledger postings.
- [x] ESC/POS 58mm/80mm print template formats.

## Phase 6: OCR, Thermal Printing & Vault (Completed)
*Target: Physical Integrations & Secure Key Storage*
- [x] Secure credentials vault.
- [x] ESC/POS Bluetooth Thermal Printing utility.
- [x] Google ML Kit business card scanner OCR.
- [x] Backup/Restore utility (JSON / compressed file format).

## Phase 7: Analytics, Multi-Language & Polish (Completed)
*Target: Global Settings & Verification*
- [x] Dashboard summaries and performance charts (custom Canvas Line, Bar, Pie, Doughnut charts).
- [x] Multi-language localization engine (English / Hindi dynamic configurations context).
- [x] Complete app integration, navigation, global search, and role simulations.

## Phase 8A: Multi-Platform Foundation (Completed)
*Target: Decoupling Frameworks & KMP/Compose Preparations*
- [x] Abstract Android-specific storage (`PlatformFileManager`).
- [x] Abstract biometric credentials verification (`PlatformBiometricAuthenticator`).
- [x] Abstract Bluetooth printing stream sockets (`PlatformPrinter`).
- [x] Abstract SQLite Room database constructors (`PlatformDatabaseFactory`).
- [x] Abstract native system notifications manager (`PlatformNotificationHandler`).
- [x] Create multi-platform migration blueprints and roadmap (`docs/MULTIPLATFORM.md`).

## Phase 8B: Windows Desktop Application (Completed)
*Target: native Windows Executable Delivery*
- [x] Add Compose Multiplatform `:desktop` module configured with Kotlin JVM.
- [x] Implement JVM-native `DesktopPlatformServices` for files, preferences, printing, notifications, and biometrics.
- [x] Implement high-fidelity local `DesktopRepositories` persisting database models completely offline.
- [x] Integrate standard Material 3 visual screens, use cases, and ViewModels.
- [x] Define stubs for Android resources (`R.string`) and screen orientation helpers to compile cleanly.
- [x] Set up Gradle tasks for creating native `.exe` distributables and `.msi` installers.
- [x] Add detailed packaging documentation in `BUILD_DESKTOP.md`.

## Phase 7.1: Android Production Validation (Completed)
*Target: Android App Stabilization & Build*
- [x] Verify Hilt platform abstract bindings compile cleanly.
- [x] Audit database schemas and entities.
- [x] Formulate complete Android setup instructions in `BUILD_ANDROID.md`.
- [x] Ensure signed debug APK builds successfully.

## Phase 7.2: Restore Android Build (Completed)
*Target: Hilt Circular Decoupling & Compilation Restoration*
- [x] Resolve `AndroidPlatformPrinter` constructor dependency failure by breaking the `:core:common` <-> `:core:preferences` circular module dependencies path.
- [x] Relocate `AndroidPlatformPrinter` to `:features:vault` (which depends on both core modules).
- [x] Bind `PlatformPrinter` inside `VaultModule` instead of `CommonModule`.
