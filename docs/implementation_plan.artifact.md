# Transition to Pro: Committing, Agent Creation, & Personal App Ideation

This plan outlines the final steps for the **SampleUserApp** (Order Management Refactor) and sets the foundation for future development using "Architectural Agents."

## User Review Required

> [!IMPORTANT]
> **Git Configuration**: Ensure your global git user.name and user.email are set before we attempt to commit.
> **Agent Definitions**: Review the "Architectural Agent" prompts to ensure they match your mental model of the TV/Outlet analogy.

## Proposed Changes

### Phase 1: Committing the SampleUserApp
*   **Final Verification**: Run the app one last time to ensure the refactored Order/Void logic is 100% stable.
*   **Git Initialization**: Initialize a repository if one doesn't exist.
*   **Commit**: Stage all files and create a clean commit history documenting the evolution from SQLite -> Room -> Orders System.

### Phase 2: Architectural Agent Extraction
We will create a set of "Sub-Agent Prompts" (saved in your artifacts) that you can paste into future projects to "spawn" specialized help.
*   **Agent 1: The Outlet (Domain Architect)**: Specializes in Use Cases, pure Entities, and Interface boundaries.
*   **Agent 2: The Grid (Data Engine)**: Specializes in Room, Retrofit, Mappers, and Sync logic (SSOT).
*   **Agent 3: The TV (UI Mirror)**: Specializes in Compose, ViewModels, and UDF (StateFlows).

### Phase 3: Personal App Ideation
*   **Brainstorming**: Define the core "Business Truth" of your new app idea.
*   **Architecture Mapping**: Use the TV/Outlet analogy to quickly map out the layers for the new project.

## Verification Plan

### Automated Tests
*   `./gradlew assembleDebug` to ensure a clean build before the final commit.

### Manual Verification
*   User to verify the "Orange Badge" sync logic in Airplane mode one last time.
*   Review the extracted Agent prompts for clarity.
