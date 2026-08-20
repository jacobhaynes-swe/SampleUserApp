# Scaling the Data Layer: Paging & Sorting

This document explains how the **SampleUserApp** handles large datasets (150+ users) using Paging 3, Room, and Retrofit.

## 1. Pagination with Paging 3

To handle 150 users without overloading the device's memory or the network, we implemented the **Paging 3** library.

### Key Components:
*   **`UserRemoteMediator`**: Orchestrates loading data from the remote API into the local Room database. It handles the `REFRESH` and `APPEND` load types.
*   **`RemoteKey`**: A new database entity that stores the next page to fetch from the API for the user list.
*   **`Pager`**: Coordinates the `PagingSource` (from Room) and the `RemoteMediator`. It exposes a `Flow<PagingData<User>>` to the ViewModel.
*   **`collectAsLazyPagingItems()`**: A Compose-specific collector that handles the multi-state list (Loading, Error, Data) efficiently.

---

## 2. Sorting Logic

Sorting is performed at the **Database level** for maximum performance.

### Implementation:
1.  **DAO**: Defined two `PagingSource` queries: `getUsersSortedById()` and `getUsersSortedByName()`.
2.  **ViewModel**: Maintains a `sortOrder` StateFlow. When the order changes, it uses `flatMapLatest` to switch the Pager's underlying query.
3.  **UI**: `FilterChip` components allow the user to toggle between ID and A-Z sorting.

> [!TIP]
> Sorting a large list in memory (on the JVM) can cause UI jank. By doing it in SQLite, we leverage optimized indexes and keep the UI thread free for animations.

---

## 3. Remote Sync (Scale Constraints)

To ensure the list stays updated with remote changes:
*   **Mock Implementation**: The mock now supports `page` and `limit` query parameters and returns 150 users.
*   **Automatic Refresh**: The `RemoteMediator` triggers a fetch whenever the user scrolls to the end of the cached data.
*   **Conflict Resolution**: Room uses `OnConflictStrategy.REPLACE`, so if a user's data is updated on the remote, it is automatically merged into the local database during the next sync.

---

## 4. Constraint Checklist for Scale

| Constraint | Strategy |
| :--- | :--- |
| **Memory Usage** | Paging 3 discards old pages as the user scrolls. |
| **Network Efficiency** | Only fetches data when the user actually needs it (lazy loading). |
| **Offline Support** | Data is always read from Room first; network only fills the gaps. |
| **User Experience** | Placeholders and loading states prevent "blank screen" issues during sync. |
