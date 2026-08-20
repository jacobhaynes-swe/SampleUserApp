# System Design: Order Management & Void System

This outline is designed for a Senior Android Developer interview, focusing on learning agility, architectural principles, and the "TV & Power Grid" analogy for system layers.

---

## 1. System Considerations (The "QE Perspective")
*Before choosing tech, I identified the high-level risks in the Clover prompt:*

*   **Scale**: "100s of orders" requires efficient list rendering and lazy loading (Pagination).
*   **Reliability**: "Viewable offline" requires a robust local caching strategy (SSOT).
*   **Consistency**: "Voiding" is a critical state change. We must ensure the local UI and remote server stay in sync without "ghost" orders or duplicate voids.
*   **Performance**: "Searchable and Sortable" must be fast. Heavy lifting (sorting/filtering) should happen in the database, not the UI thread.

---

## 2. High-Level Architecture (The "TV & Grid" Analogy)
*I follow a **Clean Architecture** pattern, using this analogy to explain the boundaries:*

*   **UI Layer (The TV)**: The visible interface. It shows the "content" (Data) and has a "remote control" (User Intents). It doesn't care how the show was produced or transmitted, as long as it gets a compatible signal from the outlet.
*   **Domain Layer (The Outlet)**: The standardized connection. It dictates the "plug shape" and the "voltage" rules. It protects the TV from power surges and ensures only safe, valid requests pass through to the grid.
*   **Data Layer (The Electricity)**: The infrastructure. It generates, stores, and transmits the power. Whether it's "Live Stream" (Network API) or "Recorded Content" (Local DB), it must deliver a consistent signal through the outlet.

---

## 3. Layer Responsibilities (Broad Overview)

### UI Layer 📺
*   **Consume Reactive State**: Subscribes to StateFlows and renders the orders and details using **Compose**.
*   **Dispatch User Intents**: Captures clicks and text entry and passes them to the ViewModel.
*   **UDF (Unidirectional Data Flow)**: Actions go "Up" to the logic; data flows "Down" to the screen.
*   **Manage View State**: Handles UI-only states like search bar visibility and loading spinners.

### Domain Layer 🔌
*   **Standardize Contracts**: Defines Repository and Utility interfaces. This ensures the system is modular and the infrastructure is swappable.
*   **Enforce Business Rules**: Houses Use Cases (Interactors) like `VoidOrderUseCase` to validate rules (e.g., "Cannot void while offline").
*   **Pure Business Entities**: Defines the core data models (`Order`, `OrderItem`) as pure Kotlin classes with no framework dependencies.

### Data Layer ⚡
*   **Manage Single Source of Truth (SSOT)**: Room acts as the local persistent cache. The rest of the app only reads from here.
*   **Orchestrate Synchronization**: Uses `RemoteMediator` to coordinate between the Network (Retrofit) and the Local DB (Room).
*   **Data Transformation**: Uses Mappers to convert raw network DTOs into clean Entities and Domain models.

---

## 4. Lessons Learned (The "Two-Week Learning Sprint")
*To prepare for this, I built a 'SampleUserApp' to break these patterns and see where they fail:*

*   **Solving the Identity Crisis**: I learned that even with `order_number: Int`, we need a client-side **Sync ID (UUID)** to act as a "Natural Key" for merging local placeholder records with official server records.
*   **Reactive vs. Pull Architecture**: I moved from manual "Pulling" to reactive **Flows**. This ensures the UI is always a 100% accurate reflection of the current database state.
*   **Database-Level Sorting**: I learned that sorting paged data in the UI is impossible. The logic must be pushed into the **Database** (`COLLATE NOCASE`) to ensure the list is accurate as you scroll.
*   **Resilient Offline UX**: I learned to never hide the UI during a sync error. The system must always display the cached data, providing a seamless "Offline-First" experience.

---

## Closing Statement (The Pivot)

> "In the last two weeks, I've used my background in Quality Engineering to stress-test these Android patterns. My design for the **Order System** isn't just about showing a list; it's about building a **consistent, offline-resilient sync engine** that protects the integrity of every transaction."
