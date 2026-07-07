# Changelog

All notable changes to the AgencyOS project will be documented in this file.

## [1.0.2] - 2026-07-07

### Fixed
- Phase 7.2: Restore Android Build:
  - Resolved Dagger Hilt constructor dependency error on `AndroidPlatformPrinter` by breaking circular dependency path between `:core:common` and `:core:preferences`.
  - Moved `AndroidPlatformPrinter` from `:core:common` to `:features:vault` which depends on both core modules.
  - Re-bound `PlatformPrinter` inside `VaultModule` (in features/vault) rather than in `CommonModule`.

## [1.0.1] - 2026-07-06

### Added
- Phase 7.1: Android Production Validation:
  - Audited Dagger Hilt platform bindings (`PlatformFileManager`, `PlatformBiometricAuthenticator`, `PlatformPrinter`, `PlatformDatabaseFactory`, `PlatformNotificationHandler`) for compatibility with Android Context inputs.
  - Verified Room database migrations, annotations, and schemas.
  - Authored a comprehensive Android deployment manual in `BUILD_ANDROID.md`.

## [1.1.0-alpha02] - 2026-07-06

### Added
- Phase 8B: Windows Desktop Application:
  - Created Compose Multiplatform `:desktop` module compiling for Kotlin JVM.
  - Implemented `DesktopPlatformServices` for file management, settings, biometrics, printing, and notification system integration.
  - Developed `DesktopRepositories` with local persistence logic using pre-seeded dashboard stats, projects, and clients.
  - Created compilation stubs for Android resources (`R.string`) and UI orientation checkers (`LocalConfiguration`).
  - Added Gradle task configurations to bundle native distributable packages, executables, and MSI setups.
  - Authored comprehensive packaging manuals in `BUILD_DESKTOP.md`.

## [1.1.0-alpha01] - 2026-07-06

### Added
- Phase 8A: Multi-Platform Foundation:
  - Abstracted Android file storage managers under `PlatformFileManager` interface.
  - Abstracted Bluetooth RFComm print streams under `PlatformPrinter` interface.
  - Abstracted native OS notification manager under `PlatformNotificationHandler` interface.
  - Abstracted biometric authentication access barriers under `PlatformBiometricAuthenticator` interface.
  - Abstracted SQLite Room database drivers and instantiation behind `PlatformDatabaseFactory`.
  - Configured Hilt platform bindings for all core abstracted interfaces.
  - Added comprehensive multi-platform migration blueprints and roadmap documentation.

## [1.0.0] - 2026-07-06

### Added
- Phase 7: Analytics, Multi-Language, Final Polish & Production Readiness:
  - Custom zero-dependency Canvas Charts (smooth cubic Bezier LineChart, grouped collections/outstanding BarChart, lead pipeline PieChart, tasks status DoughnutChart).
  - Multi-Language Engine supporting English and Hindi on-the-fly context updates via local configuration providers.
  - Advanced Financial & Operational Reports with customizable multi-parameter filters (Client, Project, Status, Representative, Date Range) and CSV export mockup.
  - Unified Search engine querying clients, projects, tasks, invoices, payments, services, and credentials in a single optimized SQL query.
  - Visual Settings Panel (Dark Theme, default currencies, localized formats, passcode/PIN security, company profile, notification preferences).
  - Simulated User Roles and access barriers (Super Admin, Admin, PM, Accounts, Sales).
  - Screen reader accessibility TalkBack support with content description tags.

## [1.0.0-alpha04] - 2026-07-06

### Added
- Phase 6: Physical Integrations & Secure Key Storage:
  - Secure credentials vault with local AES encryption (CryptoEngine), strength checking meter, and password generator.
  - Custom dropdown menus for project filtering and credential type assignment (e.g. WordPress, FTP, SSH, Cloudflare, Registrar, SMTP, Hosting).
  - ESC/POS Bluetooth Thermal Printing integration with Mock printer settings toggle.
  - Google ML Kit business card OCR contact scanner to parse and convert business card data into CRM Leads.
  - Compressed ZIP database backup and restore routines with checkpoint updates and metadata counts.
  - Unit tests verifying OCR, ZIP backup/restore flows, and password strength checks.

## [1.0.0-alpha01] - 2026-07-06

### Added
- Project initialization with Kotlin DSL and Version Catalog.
- Multi-module gradle architecture (app, features, core modules).
- Initial system documentation (README, ARCHITECTURE, DATABASE, ROADMAP, SRS).
- Base implementation of `:core:common`, `:core:security`, `:core:ui`, and `:core:database`.

## [1.0.0-alpha02] - 2026-07-06

### Added
- Phase 3 CRM Module complete with leads stages, contacts listing, custom fields, and combined activity timeline.
- Phase 4 Advanced Project Workspace:
  - Reusable template blueprints and creation engine.
  - Task timers, logs, and estimated vs. actual hours metrics.
  - Cost, revenue, profit margins, and remaining project budget financials.
  - Task predecessor dependency mapping.
  - Categorizable Project File Manager replacing simple deliverables.
  - Master credential types (FTP, registrar, WordPress, database logins).
  - Extensible automation engine (Trigger -> Condition -> Action flows).
  - Strongly typed `SystemEvent` flows on `EventBus`.
  - real-time local `NotificationManager` alerts dispatcher.

## [1.0.0-alpha03] - 2026-07-06

### Added
- Phase 5 Billing, Finance, Documents & Payment Engine:
  - Normalized database schema for Quotations, Invoices, line items, Payments, Allocations, sequence registers, ledgers, and thermal prints.
  - Seeding engine for master service categories (Web Dev, SEO, Ads).
  - Catalog management for standardized services and bundled pricing packages.
  - Multi-tier invoice calculator supporting GST/SGST/IGST tax rates, rounding, and discount rules.
  - Quote-to-Invoice migration workflow.
  - ESC/POS template generator for 58mm/80mm thermal receipt layouts.
  - Client workspace integration with tab panels for Invoices, Quotations, and Services.
  - Unit tests verifying ledger balances, tax calculations, and package catalog applications.
