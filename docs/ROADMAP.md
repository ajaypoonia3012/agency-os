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
