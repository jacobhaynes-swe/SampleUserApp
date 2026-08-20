# Retrofit Integration & Design Constraints

This document outlines how Retrofit was integrated into the **SampleUserApp** and the architectural constraints to consider when designing a networked KMP application.

## 1. Architectural Integration

The networking layer is abstracted using the `RemoteUserSource` interface in `commonMain`, with a platform-specific `RetrofitUserSource` implementation in `androidMain`.

### Data Flow (Offline-First)
1.  **Repository** observes the **Room Database** (Flow).
2.  **ViewModel** collects from the Repository.
3.  **Repository** triggers a background fetch via **Retrofit**.
4.  **Retrofit** results are saved to **Room**.
5.  **Room** emits new data, and the UI updates automatically.

---

## 2. Design Constraints & Considerations

### A. Kotlin Multiplatform (KMP) Compatibility
> [!IMPORTANT]
> **Retrofit is JVM-only.**
> In this project, Retrofit is restricted to the `androidMain` source set. If you plan to support iOS or Web, you should consider **Ktor**, which is the native KMP networking library.

### B. Single Source of Truth (SSOT)
The local database (Room) acts as the SSOT. The UI should rarely (if ever) observe the network directly. This ensures the app remains functional offline and provides a smoother user experience (no loading spinners for cached data).

### C. Error Handling & Reliability
Networking introduces several failure modes:
*   **Connectivity**: Handling no internet vs. poor internet.
*   **Timeouts**: Setting reasonable OkHttp timeouts.
*   **API Errors**: Mapping 4xx/5xx responses to meaningful domain exceptions.

### D. Data Modeling (DTOs vs. Entities)
While we currently reuse the `User` class, in larger apps, you should separate:
*   **DTOs (Data Transfer Objects)**: Match the JSON schema from the server.
*   **Entities**: Match the database schema.
*   **Domain Models**: Clean objects used by the UI and business logic.

---

## 3. Mocking Strategy

We used an `OkHttp Interceptor` to intercept outgoing requests to `https://sampleuserapp.com/api/` and return pre-defined JSON responses. This allows for UI development and testing even when the backend is unavailable.

```kotlin
class MockUserInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        // Returns hardcoded JSON for /users, /adduser, etc.
    }
}
```
