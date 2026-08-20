# SampleUserApp: Order Management System

A sample Android application and system design created as part of a technical design interview exercise. This project demonstrates modern Android development practices, including offline-first architecture, reactive data streams, and scalable pagination.

## Architecture: Tube / Socket / Grid

This app follows a strict **Clean Architecture** pattern, conceptualized through the following analogy:

- **📺 Tube (UI Layer)**: A declarative UI built with **Jetpack Compose**. It is a "Stateless Mirror" that reactively renders data from the Socket using **StateFlow**.
- **🔌 Socket (Domain Layer)**: The "Brain" of the application. It defines business entities (`Order`, `OrderItem`), enforces business rules via **Use Cases**, and establishes infrastructure contracts through **Interfaces**.
- **⚡ Grid (Data Layer)**: The infrastructure engine. It manages the **Single Source of Truth (SSOT)** using **Room**, orchestrates network synchronization with **Retrofit**, and handles data mapping and conflict resolution.

## Key Features

- **Offline-First**: Orders are cached locally in Room and are viewable without an internet connection.
- **Intelligent Sync**: Uses client-side **UUIDs (SyncIDs)** to prevent duplicate orders when synchronizing with server-assigned Int IDs.
- **Scalable Pagination**: Implements **Paging 3** with `RemoteMediator` to efficiently handle hundreds of orders.
- **Reactive Consistency**: Data flows from the database to the UI automatically via Kotlin **Flows**.
- **Search & Sort**: Orders are searchable and sortable by Order Number and Customer Name, with sorting performed at the database level for performance.

## Design Documentation

Detailed system design deep-dives are available in the `docs/` folder:
- [System Design Analysis](docs/system_design_analysis.artifact.md)
- [Scaling & Pagination](docs/scaling_and_pagination.artifact.md)
- [Offline Functionality](docs/offline_functionality.artifact.md)
- [Presentation Outline](docs/final_design_presentation_outline.artifact.md)

## Getting Started

1. Clone the repository.
2. Open the project in **Android Studio**.
3. Sync Gradle and run the `androidApp` configuration on an emulator.
4. Use the **Airplane Mode** on the emulator to test offline behavior and the "(Pending Sync)" badges.
