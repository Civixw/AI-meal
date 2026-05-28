# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Development Commands

**Important:** Set `JAVA_HOME` before running any Gradle commands:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

```bash
# Build the app
./gradlew assembleDebug

# Install debug build to connected device
./gradlew installDebug

# Run unit tests
./gradlew test

# Run instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest

# Clean build
./gradlew clean

# Generate Room database schema (for exports)
./gradlew exportSchema
```

## Project Overview

**AiRecipe** is an AI-powered meal planning Android app. Users take photos of ingredients or request smart recommendations, and the app suggests personalized recipes based on their profile, nutritional goals, and dietary restrictions.

- **Package**: `com.recipe.ai`
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 35 (Android 15)
- **Language**: Kotlin

## Architecture

Clean Architecture with clear separation of concerns:

```
data/           → Data sources (Room DB, DataStore, AI API)
domain/         → Business logic & models (Repositories, UseCases)
ui/            → Compose UI screens + ViewModels
di/            → Hilt dependency injection modules
```

### Layer Responsibilities

**Data Layer** (`data/`):
- `local/db/` — Room database with DAOs for UserProfile, Recipe, MealRecord
- `local/datastore/` — DataStore for user preferences (API config, onboarding status)
- `remote/ai/` — OpenAI-compatible API client for recipe recommendations

**Domain Layer** (`domain/`):
- `model/` — Pure Kotlin data classes (no Android dependencies)
- `repository/` — Interfaces for data access, implemented by data layer
- `usecase/` — Business logic (CalorieEstimator, NutritionTracker)

**UI Layer** (`ui/`):
- Compose + Material 3
- ViewModels hold state and orchestrate repository calls
- Navigation via `AppNavigation.kt` (Compose Navigation)

### Dependency Injection

Hilt manages all dependencies. Key modules:
- `DatabaseModule` — Room database and DAOs
- `NetworkModule` — OkHttp client + Gson
- `AppModule` — DataStore

Inject ViewModels with `@HiltViewModel` and `@Inject`.

## Key Design Decisions

### Single User Architecture

The app assumes a single user. `UserProfileEntity` uses a fixed `id = 1`. All repositories query this single profile. No authentication/login flow.

### AI Integration

The app uses OpenAI-compatible API format via OkHttp (not the official OpenAI SDK). This allows switching between providers (OpenAI, 通义千问, etc.) by changing:
- Base URL (default: `https://api.openai.com/v1`)
- API Key
- Model name

These are stored in `UserPreferences` (DataStore) and configurable in Settings (placeholder screen).

### Navigation Flow

First launch → Onboarding flow (5 screens) → Home screen.
Onboarding completion state stored in `UserPreferences.onboardingCompleted`.

Navigation starts at `ONBOARDING_BASIC` and redirects to `HOME` if onboarding is complete (logic in `HomeViewModel` checks this).

### Meal Completion & Re-recommendation

When a meal is marked as completed:
1. `MealRecord` updated with `isCompleted = true`
2. Home screen refreshes
3. Next meal's recommendations should adjust based on updated nutrition (partially implemented)

### Color System

Material 3 custom color scheme:
- Primary: Orange (`#a14000`) — appetite, warmth
- Primary Container: Lighter orange (`#f26d21`)
- Secondary: Green (`#006e1c`) — health, completion status
- Surface: Off-white (`#faf9f8`)

Define colors in `ui/theme/Color.kt`. Use Material 3 color tokens like `MaterialTheme.colorScheme.primary`.

## Important Files

| File | Purpose |
|------|---------|
| `di/DatabaseModule.kt` | Room DB configuration, provides DAOs |
| `data/local/db/AppDatabase.kt` | Database schema, version |
| `domain/usecase/CalorieEstimator.kt` | Harris-Benedict formula for TDEE |
| `data/remote/ai/PromptBuilder.kt` | AI prompt construction |
| `ui/navigation/AppNavigation.kt` | All routes and nav graph |
| `docs/progress.md` | Implementation status tracker |

## UI Design Reference

See `UI设计.md` for HTML/Tailwind CSS mockups of all screens. Use this for visual reference when implementing screens.

## Pending Implementation

These routes exist but have placeholder screens:
- `CAMERA` — CameraX + ML Kit ingredient recognition
- `RECOMMENDATION` — Smart recipe recommendations
- `RECIPE_DETAIL` — Full recipe view with ingredients, steps, nutrition
- `HISTORY` — Weekly meal history with charts
- `SETTINGS` — Profile editing, API configuration

## Testing

Unit tests in `app/src/test/`. Instrumented tests in `app/src/androidTest/`.

Test repositories use in-memory database via `Room.inMemoryDatabaseBuilder()`.

## Database Schema Changes

When modifying entities:
1. Increment `AppDatabase.VERSION`
2. Add migration in `AppDatabase` (or fallback to `fallbackToDestructiveMigration()` for development)
3. Update entity in `data/local/db/entity/`

## ML Kit Integration

For ingredient recognition (pending implementation):
- `mlkit:text-recognition` — OCR for text labels
- `mlkit:image-labeling` — Object detection for food items

Both run on-device, no network required. Results feed into `AiService` for recipe generation.

## Dependencies

Managed via Gradle version catalog (`gradle/libs.versions.toml`). Key libraries:
- Compose BOM `2024.12.01`
- Room `2.6.1`
- Hilt `2.53.1`
- CameraX `1.4.1`
- OkHttp `4.12.0`

Add new dependencies to `libs.versions.toml`, then reference in `app/build.gradle.kts` with `libs.xyz`.

<!-- CODEGRAPH_START -->
## CodeGraph

This project has a CodeGraph MCP server (`codegraph_*` tools) configured. CodeGraph is a tree-sitter-parsed knowledge graph of every symbol, edge, and file. Reads are sub-millisecond and return structural information grep cannot.

### When to prefer codegraph over native search

Use codegraph for **structural** questions — what calls what, what would break, where is X defined, what is X's signature. Use native grep/read only for **literal text** queries (string contents, comments, log messages) or after you already have a specific file open.

| Question | Tool |
|---|---|
| "Where is X defined?" / "Find symbol named X" | `codegraph_search` |
| "What calls function Y?" | `codegraph_callers` |
| "What does Y call?" | `codegraph_callees` |
| "How does X reach/become Y? / trace the flow from X to Y" | `codegraph_trace` (one call = the whole path, incl. callback/React/JSX dynamic hops) |
| "What would break if I changed Z?" | `codegraph_impact` |
| "Show me Y's signature / source / docstring" | `codegraph_node` |
| "Give me focused context for a task/area" | `codegraph_context` |
| "See several related symbols' source at once" | `codegraph_explore` |
| "What files exist under path/" | `codegraph_files` |
| "Is the index healthy?" | `codegraph_status` |

### Rules of thumb

- **Answer directly — don't delegate exploration.** For "how does X work" / architecture questions, answer with 2-3 codegraph calls: `codegraph_context` first, then ONE `codegraph_explore` for the source of the symbols it surfaces. For a specific **flow** ("how does X reach Y") start with `codegraph_trace` from→to — one call returns the whole path with dynamic hops bridged — then ONE `codegraph_explore` for the bodies; don't rebuild the path with `codegraph_search` + `codegraph_callers`. Codegraph IS the pre-built index, so spawning a separate file-reading sub-task/agent — or running a grep + read loop — repeats work codegraph already did and costs more for the same answer.
- **Trust codegraph results.** They come from a full AST parse. Do NOT re-verify them with grep — that's slower, less accurate, and wastes context.
- **Don't grep first** when looking up a symbol by name. `codegraph_search` is faster and returns kind + location + signature in one call.
- **Don't chain `codegraph_search` + `codegraph_node`** when you just want context — `codegraph_context` is one call.
- **Don't loop `codegraph_node` over many symbols** — one `codegraph_explore` call returns several symbols' source grouped in a single capped call, while each separate node/Read call re-reads the whole context and costs far more.
- **Index lag — check the staleness banner, don't guess a wait.** When a codegraph response starts with "⚠️ Some files referenced below were edited since the last index sync…", the listed files are pending re-index — Read those specific files for accurate content. Files NOT in that banner are fresh and codegraph is authoritative for them. `codegraph_status` also lists pending files under "Pending sync".

### If `.codegraph/` doesn't exist

The MCP server returns "not initialized." Ask the user: *"I notice this project doesn't have CodeGraph initialized. Want me to run `codegraph init -i` to build the index?"*
<!-- CODEGRAPH_END -->
