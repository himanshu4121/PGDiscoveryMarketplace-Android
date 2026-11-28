# PG Discovery Marketplace (Android)

Independent Android app scaffold for **PG Discovery Marketplace**, built on the same architectural foundation as the Creative Enterprise reference project (MVI + Hilt + Compose Material 3), without any Creative feature or business modules.

## Package

- Namespace / applicationId: `com.pgdiscovery.marketplace`
- Flavors: `dev`, `staging`, `prod` (`environment` dimension)

## Architecture (foundation only)

```
UI (Composables)
    │  onEvent(Event)
    ▼
ViewModel (BaseViewModel<State, Event, Effect>)
    │  launchApiCall / executeApiCall
    ▼
Repository / Network (AppResult / AppError)
    │
    ▼
UI State (StateFlow) + one-shot Effects (Channel)
```

Reusable foundation lives under `core/`:

- MVI base (`BaseViewModel`, `UiContract`, `collectUi`, `CollectEffect`)
- API envelope (`ApiResponse`, `AppResult` / `AppError`)
- Network stack (Retrofit / OkHttp / token refresh)
- Design system (theme, typography, spacing, shapes)
- Shared Compose UI kit, adaptive layouts, previews
- SharedPrefs, locale, logging, permissions, in-app update, FCM wiring, RBAC shell
- Navigation 3 host with a Home placeholder only

Feature modules and domain `data/` layers are intentionally **not** included yet.

## Setup

1. Copy `secretkeys.properties.example` → `secretkeys.properties` and set API base URLs.
2. Replace `app/google-services.json` with a real Firebase project config for this package (and `.dev` / `.staging` applicationIds).
3. Open in Android Studio (AGP 9 / Gradle 9.2.1 / JDK 21 recommended).
4. Run the `devDebug` variant.

## Contributor rules

See [`AGENTS.md`](AGENTS.md) and [`.agents/skills/pg-discovery-marketplace-architecture/`](.agents/skills/pg-discovery-marketplace-architecture/).
Structure overview: [`PROJECT_STRUCTURE.md`](PROJECT_STRUCTURE.md).
