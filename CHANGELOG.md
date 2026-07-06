# Changelog

All notable changes to the AgencyOS project will be documented in this file.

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
