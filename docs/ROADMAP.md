# Development Roadmap

AgencyOS will be built incrementally through 7 structured phases. Each phase represents a group of interrelated features that build upon the previous ones.

## Phase 1: Architecture & Foundation (Current)
*Target: Base Project Construction*
- [x] Establish multi-module structure with Version Catalog.
- [x] Initialize Git configuration and documentation.
- [ ] Implement `:core:common` utilities.
- [ ] Implement `:core:security` cryptographic utilities.
- [ ] Implement `:core:ui` styling frameworks.
- [ ] Implement `:core:database` Room layer.

## Phase 2: Authentication & Company Engine
*Target: Session Management & Dynamic Branding*
- [ ] Implement `:features:auth` module (PIN, Biometric login).
- [ ] Define role hierarchies and check mechanisms.
- [ ] Implement `:features:company` settings panel.
- [ ] Hook up database profile changes to Compose themes.

## Phase 3: Client CRM & Timeline
*Target: Contacts, Leads, and Engagement Logging*
- [ ] Lead capture form.
- [ ] Client details view.
- [ ] Notes and follow-ups scheduler.
- [ ] Combined client timeline activities feed.

## Phase 4: Advanced Project Workspace Architecture
*Target: Templating, Time Tracking, Financials, and File Managers*
- [x] Reusable project template blueprints and instantiation.
- [x] Task timer controls and timesheet logging.
- [x] Financial tracking (profit, margins, tax, discounts, budget remaining).
- [x] Task predecessor dependency linkages.
- [x] Extensible workflow rules engine.
- [x] Master and custom credential types.
- [x] Strongly typed EventBus and Notification listeners.

## Phase 5: Invoice Engine & Transactions
*Target: Quotations, Bills, Tax, and PDF Generation*
- [ ] Line item calculator with discount coupons and GST.
- [ ] Invoice/receipt generator engine.
- [ ] Digital signature capture.
- [ ] System print framework (A4 PDF) & Sharing via WhatsApp.

## Phase 6: OCR, Thermal Printing & Vault
*Target: Physical Integrations & Secure Key Storage*
- [ ] Secure credentials vault.
- [ ] ESC/POS Bluetooth Thermal Printing utility.
- [ ] Google ML Kit business card scanner OCR.
- [ ] Backup/Restore utility (JSON / compressed file format).

## Phase 7: Analytics, Multi-Language & Polish
*Target: Global Settings & Verification*
- [ ] Dashboard summaries and performance charts.
- [ ] Multi-language localization engine.
- [ ] Complete app integration and testing.
