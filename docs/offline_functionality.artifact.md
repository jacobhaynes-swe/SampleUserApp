# Offline Functionality & Data Sync Strategy

This document details the offline capabilities of the **SampleUserApp**, focusing on the "Offline-First" approach and ID synchronization.

## 1. Offline Constraints

The app adheres to the following business logic when no internet connection is detected:
*   **Deletion Restriction**: Users cannot be deleted while offline. The "Delete User" button is disabled in the UI.
*   **Offline Addition**: Users can be added while offline. They are saved locally with a `isSyncPending` flag and an auto-generated local ID.

---

## 2. Sync Architecture

### State Monitoring
We implemented a `ConnectivityObserver` (using Android's `ConnectivityManager`) that exposes a `Flow<Boolean>` representing the real-time network status.

### The Sync Cycle
1.  **Offline Write**: When the user clicks "Save Offline", the repository inserts the user into Room with `isSyncPending = true`.
2.  **Visual Feedback**: In the Users List, these users appear with a **"(Pending Sync)"** badge.
3.  **Connection Restoration**: The `UsersListViewModel` monitors the connectivity flow. The moment it detects the app has returned online, it triggers `repository.syncPendingUsers()`.
4.  **Remote Resolution**:
    *   The repository fetches all pending users from Room.
    *   It sends each user to the API (`POST /users/adduser`).
    *   **The server assigns a permanent ID.**

---

## 3. ID Synchronization Logic

A critical challenge is ensuring that the local ID (auto-incremented) matches the server ID (which might have changed if other devices were active).

### Implementation:
```kotlin
// In RoomUserRepository
override suspend fun syncPendingUsers() {
    val pendingUsers = userDao.getPendingUsers()
    pendingUsers.forEach { localUser ->
        // 1. Post to server (Server assigned ID returned)
        val remoteUser = remoteSource.addUser(localUser)

        // 2. Resolve conflict: Delete the local "temporary" record
        userDao.delete(localUser.id)

        // 3. Insert the "real" server record with the official ID
        userDao.insert(remoteUser.copy(isSyncPending = false))
    }
}
```

> [!IMPORTANT]
> **Primary Key Updates**: In SQLite, you cannot easily change a primary key. We handle this by **deleting the pending record** and **re-inserting the server-verified record**. This ensures that the ID used in the app is the exact one reserved by the backend.

---

## 4. UI/UX Considerations
*   **Users List**: Displays a red banner when offline to inform the user that data is cached.
*   **Add Screen**: Changes the button text to "Save Offline" to manage user expectations.
*   **Detail Screen**: Explains why deletion is disabled, preventing frustrating "silent failures."
