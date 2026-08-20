# Android System Design Interview: Gap Analysis

This document analyzes the architecture of the **SampleUserApp** to prepare for a Senior Android Developer system design interview.

---

## 1. Responsibility Split: Who designed what?

| Component | Origin | Purpose in Interview |
| :--- | :--- | :--- |
| **Offline-First Requirement** | **User** | Shows understanding of mobile-specific reliability constraints. |
| **No-Delete-While-Offline Rule** | **User** | A "Product Constraint" that simplifies distributed state management. |
| **ID Collision Concern** | **User** | A high-level system design concern regarding distributed systems. |
| **Architecture Evolution** | **User** | Demonstrates the ability to start simple and refactor to scale. |
| **RemoteMediator Implementation** | Agent | Standard pattern for bridging Room + Retrofit + Paging 3. |
| **Reactive StateFlows (`stateIn`)** | Agent | Modern Android practice for lifecycle-aware UI updates. |
| **Domain Layer Abstraction** | Agent | Decouples business logic from specific data engines (SQLite vs Room). |

---

## 2. Tech Stack: Pro/Con Analysis

### Stack: Room + Retrofit + Paging 3 + MVVM + Clean Architecture

#### **Pros**
*   **Reactivity**: Using `Flow` from Room to UI ensures the view always matches the database without manual polling.
*   **Memory Efficiency**: Paging 3 handles large datasets (150+ users) by only loading what's visible.
*   **Testability**: The Domain layer (Interfaces) allows for 100% unit test coverage of logic without Robolectric or Emulators.
*   **Offline Support**: Room acts as a Single Source of Truth (SSOT), providing a snappy UI even on "lie-fi" (low speed) connections.

#### **Cons (and Interview "Gotchas")**
*   **Boilerplate**: Clean Architecture adds many files (Entities, DTOs, DAOs, Repos, ViewModels). Interviewers might ask: *"Is this overkill for a simple list?"*
*   **Sync Complexity**: Managing `isSyncPending` flags manually is error-prone.
*   **Retrofit KMP**: Retrofit isn't truly Multiplatform (JVM only). For a real KMP project, **Ktor** would be the "Pro" choice.

---

## 3. Critical Improvements (The "Unknown Unknowns")

### A. The "Duplicate User" Bug (Distributed IDs)
**Current Issue**: Client uses auto-incrementing Int IDs. Server also assigns IDs. When you sync, IDs clash.
**The Pro Fix**: Use **UUIDs (Strings)**. If the client generates `550e8400-e29b...`, that ID is unique globally. The server just accepts it. No more re-mapping IDs after sync.

### B. Reliable Sync with WorkManager
**Current Issue**: We sync in the `ViewModelScope`. If the user closes the app before the sync finishes, it dies.
**The Pro Fix**: Use **WorkManager**. It handles retries, "only on unmetered wifi" constraints, and ensures the sync completes even if the app is killed.

### C. DTO vs. Entity Separation
**Current Issue**: We use the same `User` class for JSON (Network) and Database (Room).
**The Pro Fix**: Create `UserDto` (Network) and `UserEntity` (Database). If the API changes "name" to "full_name", you only change the DTO and the Mapper, not your whole database schema.

---

## 4. Transitioning to "Orders and Voids"

When designing for **Orders**, expect these interview questions:

1.  **Concurrency**: *"Two waiters void the same order at the same time. How do you handle it?"*
    *   **Answer**: **Optimistic Concurrency Control**. Add a `version` or `lastUpdated` timestamp to the Order. The server rejects the void if the version has changed.
2.  **Atomicity**: *"An order has 10 items. We need to save the order and the items. What if the items save but the order doesn't?"*
    *   **Answer**: **Room Transactions**. Ensure all related data is written as an atomic unit.
3.  **Audit Logs**: Orders usually require an immutable history.
    *   **Answer**: Instead of deleting, use a `status` field (Active, Voided, Completed). Never truly delete financial records.

---

## 5. Summary Checklist for your Interview
*   [ ] Can I explain **Dependency Inversion**? (Why the Repo is an Interface).
*   [ ] Do I understand **SSOT**? (Why UI only reads from Room, never Network).
*   [ ] Can I handle **Race Conditions**? (What happens if a sync and a delete happen at once).
*   [ ] Do I know when to use **WorkManager** vs **Coroutines**? (Persistent tasks vs UI-bound tasks).
