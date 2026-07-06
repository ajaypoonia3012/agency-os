# AgencyOS

AgencyOS is a production-grade, offline-first business suite for Digital Agencies, designed for long-term maintainability, commercial readiness, and local performance.

The first deployed brand is **Jaipur Digital Agency**.

## Core Principles

- **Offline-First**: Standard operations require no network connectivity.
- **No Third-Party Hosting/Cloud Storage**: Database and state are fully local.
- **Clean Architecture & MVVM**: Strictly separated layers for presentation, domain, and data.
- **Room Database**: Local SQL relational store.
- **Future Cloud-Sync Ready**: Architected to enable sync in the future without rewriting core UI or business logic.

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose & Material 3
- **Dependency Injection**: Hilt
- **Local Storage**: Room Database & DataStore
- **Async Programming**: Coroutines & Flow
- **Security**: Android Keystore & AES Encryption
- **Utilities**: Android PDF APIs, Bluetooth printing, Google ML Kit (OCR)

## Project Structure

- `:app` - Application entry point, global navigation, and startup configurations.
- `:features` - High-level business features (each split into presentation, domain, data):
  - `:features:auth` - Multi-user role-based authentication.
  - `:features:company` - Multi-company profile management and branding engine.
  - `:features:client` - Client CRM, Lead management, and follow-ups.
  - `:features:project` - Project milestones, task boards, and contracts.
  - `:features:invoice` - Invoice/estimate engine, GST calculations, signatures, and printing.
- `:core` - Reusable shared components:
  - `:core:database` - Unified Room database instances, entities, and converters.
  - `:core:security` - Keystore integration, AES cryptographic helpers, PIN manager.
  - `:core:ui` - Dynamic branding theme values, typography, and reusable custom composables.
  - `:core:common` - UseCase templates, standard states, exceptions, and extensions.

## Documentation

Comprehensive design and specification logs are located in the `/docs` folder:
- [ARCHITECTURE.md](docs/ARCHITECTURE.md) - Clean architecture guidelines and dependency rules.
- [DATABASE.md](docs/DATABASE.md) - Entity Relationship details and Room configurations.
- [ROADMAP.md](docs/ROADMAP.md) - High-level phases and sprint schedules.
- [SRS.md](docs/SRS.md) - Software Requirements Specification.
