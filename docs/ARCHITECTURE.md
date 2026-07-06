# Architectural Blueprint

AgencyOS is built using **Clean Architecture** combined with **MVVM (Model-View-ViewModel)**. This ensures that the business logic is entirely decoupled from Android framework elements, visual styling, and database libraries.

```
       +--------------------------------------------+
       |             Presentation Layer             |
       |  (Compose Screens, ViewModels, UI State)   |
       +---------------------+----------------------+
                             |
                             v
       +--------------------------------------------+
       |                Domain Layer                |
       |  (Use Cases, Domain Entities, Repo Specs)  |
       +---------------------+----------------------+
                             ^
                             |
       +---------------------+----------------------+
       |                 Data Layer                 |
       |  (Room Entities, DAOs, Repo Impls, DS)     |
       +--------------------------------------------+
```

## Layers

### 1. Presentation Layer
- **Jetpack Compose**: Declarative UI.
- **ViewModels**: Retain UI state and handle events using flows.
- **UI State**: Exposes immutable states (e.g. `UiState<T>`) representing Loading, Success, or Error.

### 2. Domain Layer
- **Use Cases**: Encapsulate single business transactions (e.g. `GenerateInvoiceUseCase`).
- **Domain Entities**: Plain Kotlin data classes containing business rules.
- **Repository Interfaces**: Define the contracts for data access.

### 3. Data Layer
- **Repository Implementations**: Coordinate Room, DataStore, and external APIs.
- **Data Transfer Objects (DTOs) & Room Entities**: Storage-specific models.
- **Mappers**: Transform data models into domain models and vice-versa.

## Module Guidelines

1. **Dependency Rules**: Feature modules must never depend directly on each other. If navigation or sharing is needed, it must go through `:app` or `:core:common`.
2. **Hilt Dependency Injection**: Each module must define its own Hilt Module to bind its dependencies (e.g., repository implementations to domain interfaces).
3. **Core Modules**: Contain foundation APIs that any feature can access.
   - `:core:database` - Persists relational data.
   - `:core:security` - Standard cryptographic operations.
   - `:core:ui` - Standard styling parameters and Branding Engine settings.
   - `:core:common` - Common utilities, flows, notification frameworks, and use-case patterns.

---

## 4. Upgraded Workspace Architectures (Phase 4 Upgrades)

### A. Project Template & Recurrence Engine
- Reusable blueprints (`ProjectTemplateEntity`, etc.) are mapped to instantiate project milestones and tasks automatically.
- Recurring projects (SEO, AMC) duplicate deliverables and reset timeline dates automatically based on interval calculations.

### B. Extensible Automation Rules
- The workflow rules engine maps trigger types (e.g., INVOICE_PAID) to evaluated conditions and subsequent system actions.

### C. Strongly Typed Event Bus
- Communication across layers uses concrete Kotlin `SystemEvent` subclasses instead of string literals.

### D. Time Logs & Predecessor Dependencies
- Tasks maintain estimate ranges, running timers, and predecessor-successor dependency blocks to flag blocks in operations.

---

## 5. Billing, Finance & Catalog Engine (Phase 5)

### A. Service & Package Engine
- Normalizes services (`ServiceEntity`, `ServiceCategoryEntity`) and bundle packages (`PackageEntity`, `PackageItemEntity`, `PackagePricingEntity`) to support repeatable agency sales.
- Automatically resolves package templates into line items to populate Quotations, Estimates, and Invoices.

### B. Core Billing & Ledger Engine
- Models invoicing, partial payment tracking, allocations, credit notes, receipts, and automatic sequence generation.
- Computes multi-level taxes (GST/SGST/IGST), flat/percentage discounts, and rounding formulas.

### C. POS Printing Engine
- Formats ESC/POS receipts (58mm/80mm) and generates templates ready for local thermal printers.

---

## 6. OCR, Thermal Printing & Vault (Phase 6)

### A. Secure Credentials Vault
- Encrypted password storage using `:core:security` AES cryptographic helper routines (CryptoEngine) to protect credentials (WordPress, FTP, hosting databases, etc.).
- Integrates a customizable password generator and strength check meter.

### B. Thermal Printing Integration
- Adapts local ESC/POS thermal printing layouts and writes to Bluetooth thermal receipt printers via Serial Port Profile (SPP) UUID streams.

### C. ML Kit OCR Card Scanning
- Utilizes Google ML Kit Text Recognition API to parse business cards and automatically extract name, email, website, and phone number fields to seed CRM leads.

### D. ZIP Database Backup & Restoration
- Employs ZIP file streams to compress, checkpoint, and copy database snapshots, with automated client, project, and invoice counts exported to backup metadata.

---

## 7. Analytics, Multi-Language & Polish (Phase 7)

### A. Main Navigation Shell Scaffold
- Orchestrates multi-module screens (CRM, Workspaces, Finance, Reports, Search, Settings) inside a single navigation frame with bottom navigation bars.
- Provides support for landscape and portrait orientation responsive rendering.

### B. Custom Canvas Charts
- Lightweight, zero-dependency bar, line, pie, and doughnut charts drawn directly via Compose `Canvas` drawing scope. Uses M3 dynamic themes.

### C. On-the-fly Multi-Language Context
- Intercepts selected local locale preferences (English/Hindi) and wraps active composables using a local locale configuration context provider (`LocalizedApp`). Updates strings instantly without app reboots.

### D. Multi-Table SQLite Global Search
- Runs parallel FTS-like search via a unified SQLite `UNION ALL` query executing on the Room database helper directly. Instantly scans clients, projects, tasks, invoices, payments, services, packages, and credentials.

### E. simulated Access-Control Permissions
- A permission checks validator maps simulated roles (Super Admin, Admin, Sales, Accounts, Project Manager) to feature authorization rules (CRM lead pipeline, Invoices ledger, Projects updates). Shows warnings and blocks view elements dynamically.

