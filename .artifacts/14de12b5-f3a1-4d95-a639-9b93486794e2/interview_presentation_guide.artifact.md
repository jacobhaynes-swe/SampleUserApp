# Interview Presentation Guide: SampleUserApp Architecture

This guide summarizes the core architectural decisions and system design patterns implemented in the SampleUserApp, specifically tailored for a senior-level interview.

---

## 1. Data Layer: The Single Source of Truth (SSOT)

**Key Strategy**: The UI only observes the **Room Database**. It never interacts with the Network directly.

### Talking Points:
*   **Offline Reliability**: By using Room as the SSOT, the app remains fully functional in Airplane Mode using cached data.
*   **Reactive UI**: We use **Flows** to push data from Room to the UI. When the database updates (via a sync or manual add), the UI re-renders automatically without manual "pulling."
*   **Scale (Paging 3)**: To handle 150+ users, we use **Paging 3 with RemoteMediator**. This lazily loads data from the API into Room as the user scrolls, keeping memory usage low.

---

## 2. Distributed Systems: Solving the Identity Crisis

**Key Strategy**: Using a client-generated **`syncId` (UUID)** to resolve server-assigned **Int IDs**.

### Talking Points:
*   **The Problem**: If the server assigns a permanent ID after a sync, the local database ends up with a "Duplicate" (one local record with a temp ID, one server record with a real ID).
*   **The Solution**: We generate a unique `syncId` String on the device immediately. During sync, the repository uses this `syncId` as a **Natural Key** to find and replace the local placeholder with the server's official record.
*   **Idempotency**: Sending the same `syncId` multiple times prevents the server from creating duplicate users if a network request is retried.

---

## 3. Domain Layer: The Business Brain

**Key Strategy**: Isolating **Business Rules** from **Infrastructure** (Database/Network).

### Talking Points:
*   **Use Cases**: Tasks like `VoidOrderUseCase` encapsulate specific rules (e.g., "No voiding while offline"). This keeps ViewModels thin and logic centralized.
*   **Dependency Inversion**: We define **Interfaces** (like `ConnectivityObserver`) in the Domain. The Android-specific implementation lives in the Data layer. This makes the logic 100% testable with pure Kotlin unit tests.
*   **Screaming Architecture**: The project structure is organized by business intent, making it clear exactly what tasks the system supports (Voids, Syncs, Paging).

---

## 4. Performance: Scalable Sorting & Searching

**Key Strategy**: Offloading heavy computation to the **Source** (Database or API).

### Talking Points:
*   **Database Sorting**: We perform sorting in SQLite using `COLLATE NOCASE`. This ensures "aaaa" appears at the top regardless of capitalization and keeps the UI thread free.
*   **Remote Sorting**: When the user toggles a sort, we pass that parameter to the API. This ensures the *entire* 150-user dataset is sorted before we receive the first page.

---

## Senior Summary (The "Elevator Pitch")

> "My architecture focuses on **Reactive Consistency** and **Offline Reliability**. By enforcing a **Single Source of Truth** in Room and using **Client-Side UUIDs** for identity resolution, I've built a system that handles large datasets (150+) and flaky connectivity without triplication bugs or UI jank."
