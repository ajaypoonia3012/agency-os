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
   - `:core:common` - Common utilities, flows, and use-case patterns.
