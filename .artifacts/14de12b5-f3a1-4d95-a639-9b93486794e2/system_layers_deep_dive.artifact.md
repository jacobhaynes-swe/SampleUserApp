# Architectural Deep Dive: Data, Domain, & UI Layers

This document serves as a comprehensive structural guide for the **SampleUserApp** (and its future adaptation for **Orders & Voids**). It is designed to provide clear talking points for a Senior Android System Design interview.

---

## 1. Data Layer: The Engine
**Goal**: Manage the Single Source of Truth and coordinate between multiple "Realities" (Remote, Local, System).

### A. Data Sources
*   **Remote Source (Retrofit)**: Handles network communication with the backend API.
*   **Local Source (Room)**: Provides persistent, queryable storage and acts as the Single Source of Truth (SSOT).
*   **System Source (Connectivity Observer)**: Provides real-time device signals (Online/Offline status).

### B. Data Models (The Schema)
*   **Normalization**: Relational mapping using `@ForeignKey` and `@Relation` (e.g., `Order` -> `OrderItems`).
*   **Persistence Entities**: Classes specifically annotated for Room (e.g., `UserEntity`, `OrderEntity`).
*   **Data Transfer Objects (DTOs)**: JSON-serializable classes for network responses.

### C. Access (Repositories)
*   **Gateways**: `OrderRepository`, `UserRepository`. These implement Domain interfaces and orchestrate the flow between sources.
*   **Mappers**: Functions that bridge the gap between DTOs, Entities, and Domain Models (e.g., `toDomain()`, `toEntity()`).

### D. Orchestration
*   **Synchronization**: `RemoteMediator` for paging and `WorkManager` for reliable background sync.
*   **Conflict Resolution**: Policies for merging local "Pending" data with server updates (using `syncId` / UUIDs).
*   **Atomicity**: Using **Room Transactions** to ensure consistency across multiple tables (e.g., voiding an order and updating stock).

---

## 2. Domain Layer: The Brain
**Goal**: Pure, platform-agnostic business logic that defines the "rules of the game."

### A. Business Entities
*   **Pure Kotlin Models**: `Order`, `Customer`, `User`.
*   **Isolation**: No Room or Retrofit dependencies. These represent the core data that the whole app agrees on.

### B. Use Cases (Interactors)
*   **Task-Specific Logic**: `VoidOrderUseCase`, `GetPagedOrdersUseCase`.
*   **Screaming Architecture**: The package structure reveals exactly what the app does (e.g., "The app voids orders and manages users").
*   **Logic Guarding**: Use cases check connectivity and business rules before allowing an operation.

### C. Domain Contracts (Interfaces)
*   **Dependency Inversion**: `interface UserRepository`, `interface ConnectivityObserver`.
*   **Boundary Control**: The Domain layer dictates *what* it needs, and the Data/UI layers must follow its lead.

### D. Value Objects & Enums
*   **State Enums**: `UserSortOrder`, `OrderStatus`.
*   **Invariants**: Custom types that enforce business constraints (e.g., a `Email` type that validates its own format).

---

## 3. UI Layer: The Mirror
**Goal**: Consume reactive state and dispatch user intents using Unidirectional Data Flow (UDF).

### A. Screens & Views (Compose)
*   **Stateless Composables**: Components like `UsersListView` that just describe *how* to draw a given state.
*   **Declarative UI**: The UI is a pure function of the data: `UI = f(State)`.

### B. ViewModels
*   **State Management**: Converts cold Domain streams (Flows) into hot UI streams (`StateFlow`).
*   **Intent Handling**: Receives user clicks (e.g., "Tapped Void") and maps them to Domain Use Case calls.
*   **Thin ViewModels**: Delegating business logic to Use Cases keeps ViewModels under 200-300 lines.

### C. UI State Models
*   **View-Specific Models**: Data classes that hold *everything* the screen needs (e.g., `UsersListState` containing the list, loading flag, and current sort).
*   **Immutability**: Ensuring the UI state cannot be modified directly, preventing "Impossible UI" states.

### D. Navigation & Feedback
*   **UX Flow**: Managing transitions (List -> Detail) via sealed classes or a navigation engine.
*   **Presentation Logic**: Handling banners, spinners, and form validation messages that aren't strict "business rules."

---

## Summary for the "Orders" Pivot

When asked how this applies to **Orders**, you can summarize:
> *"I follow a Clean Architecture pattern. My **Domain Layer** defines the `VoidOrderUseCase` which enforces business rules (like 'no voids while offline'). My **Data Layer** orchestrates a **Single Source of Truth** using Room, ensuring that even if a network request fails, the local `OrderEntity` is marked as 'Pending Sync.' Finally, my **UI Layer** reactively mirrors the database state, automatically showing a '(Pending)' badge on the order until the server confirms the transaction."*
