# Changelog

All notable changes to the AgencyOS project will be documented in this file.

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
