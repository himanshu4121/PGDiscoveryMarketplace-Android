# PGDiscoveryMarketplace — Project Structure

Documentation of the Android architecture, package layout, base components, theme configuration, and conventions for the **foundation** scaffold.

> Last reviewed against the foundation scaffold as of November 2026.

---

## 1. Overview

| Item | Value |
| :--- | :--- |
| **App name** | PG Discovery Marketplace |
| **Namespace / Application ID** | `com.pgdiscovery.marketplace` |
| **Module** | Single-module (`:app`) |
| **UI toolkit** | Jetpack Compose + Material 3 |
| **Architecture** | MVI (Unidirectional Data Flow) via `BaseViewModel` |
| **DI** | Hilt |
| **Networking** | Retrofit + OkHttp (via `NetworkModule`) |
| **Product flavors** | `dev`, `staging`, `prod` (dimension `environment`) |

---

## 2. Project Architecture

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

### 2.1 Data flow primitives (`core.base`)

| Type | Role |
| :--- | :--- |
| `UiState` | Immutable screen state marker |
| `UiEvent` | User intents from UI → ViewModel |
| `UiEffect` | One-shot side effects (navigation, snackbar, toast) |
| `UiText` | Context-free text (`DynamicString` / `StringResource`) |
| `LceState<T>` | Loading / Content / Error wrapper |
| `BaseViewModel` | MVI base: `uiState`, `effect`, `onEvent`, `setState`, `sendEffect`, API helpers |
| `collectUi()` | Lifecycle-aware state collection in Composables |
| `CollectEffect()` | One-shot effect collector |

### 2.2 Results & errors (`core.common.result`)

| Type | Role |
| :--- | :--- |
| `AppResult<T>` | `Success` / `Error` — UI must not see raw Retrofit exceptions |
| `AppError` | `NoInternet`, `Timeout`, `Serialization`, `Unauthorized`, `NotFound`, `Http`, `Unknown` |

### 2.3 Screen pattern

1. **Stateful screen** — collects ViewModel state via `collectUi()`, handles effects.
2. **Stateless content** — pure UI taking `state` + `onEvent`; this is what gets previewed.
3. Wrap UI roots in `ComposeBaseTheme` / `AppBrandedSurface` as appropriate.
4. Prefer `AppScaffold`, adaptive containers, and centralized state views.

### 2.4 Entry points

| File | Role |
| :--- | :--- |
| `PGDiscoveryMarketplaceApp` | `@HiltAndroidApp` Application |
| `MainActivity` | Splash → Main Crossfade; installs Android 12+ SplashScreen; wraps content in `ComposeBaseTheme` |
| `AppNavGraph` / `AppNavKey` | Navigation graph and route keys (Home placeholder only) |

---

## 3. Folder / Package Structure

Root Kotlin package: `com.pgdiscovery.marketplace`

```
app/src/main/java/com/pgdiscovery/marketplace/
├── PGDiscoveryMarketplaceApp.kt      # Application class
├── MainActivity.kt                   # Single Activity host
│
├── core/                             # Shared infrastructure (no feature UI)
│   ├── base/                         # MVI base + UI collection helpers
│   │   ├── BaseViewModel.kt
│   │   ├── UiContract.kt
│   │   ├── CollectUi.kt
│   │   ├── CollectEffect.kt
│   │   └── api/                      # ApiResponse envelope + token models
│   │
│   ├── baseshimmer/                  # Loading skeletons
│   ├── common/                       # Result, DI, network monitor, utils
│   ├── designsystem/theme/           # Colors, Theme, Typography, Spacing, Shape
│   ├── firebase/                     # FCM wiring (backend sync deferred)
│   ├── inappupdate/                  # Play in-app update
│   ├── locale/                       # EN / HI / GU locale controller
│   ├── logging/                      # Timber trees, Crashlytics, file logs
│   ├── navigation/                   # AppNavGraph, AppNavKey (shell)
│   ├── network/                      # ApiConfig + NetworkModule (Retrofit/OkHttp)
│   ├── permission/                   # Runtime permission host
│   ├── rbac/                         # Session + permission gating shell
│   ├── sharedprefs/                  # Encrypted SharedPrefsManager
│   └── ui/                           # Scaffold, components, adaptive, preview
│
├── feature/                          # (empty — add feature modules here)
└── data/                             # (empty — add repositories/APIs here)
```

Contributor guidelines: `AGENTS.md` and `.agents/skills/pg-discovery-marketplace-architecture/`.

---

## 4. Base Components

| Component | Package | Purpose |
| :--- | :--- | :--- |
| `AppScaffold` | `core.ui.scaffold` | Adaptive Scaffold (bottom bar / rail) |
| `AppTopBar` | `core.ui.components` | Shared top app bar |
| `AppStateViews` | `core.ui.components` | Loading / Error / Empty |
| `SkeletonBox` / `ShimmerEffect` | `core.baseshimmer` | Loading skeletons |
| Adaptive primitives | `core.ui.adaptive` | Foldable / window-size helpers |
| `AppBrandedSurface` | `core.ui.background` | Brand ellipse background |
| Previews | `core.ui.preview` | `@AppScreenPreviews`, `AppBasePreview` |

---

## 5. Theme Configuration

- Compose: `ComposeBaseTheme` + `MaterialTheme.colorScheme` / `appColors` / `spacing` / `shapes` / `typography`
- XML: `colors.xml`, `themes.xml`, `values-night/themes.xml`, `attrs.xml`
- Fonts: Sen + Mulish under `res/font/`
- Platform theme: `Theme.PGDiscoveryMarketplace` / `Theme.App.Starting`

---

## 6. Conventions (quick reference)

1. API calls only through `BaseViewModel` (`launchApiCall` / `executeApiCall`).
2. Collect state with `collectUi()` — not raw `collectAsStateWithLifecycle()` in screens.
3. Colors: `MaterialTheme.colorScheme` or `MaterialTheme.appColors` — never hardcoded hex in UI.
4. Spacing: `MaterialTheme.spacing.*`.
5. Typography: `MaterialTheme.typography.*`.
6. One responsive hierarchy for phones, foldables, and tablets.
7. Previews: `@AppScreenPreviews` / `@AppComponentPreviews` + `AppBasePreview`.
8. New features go under `feature/<domain>/` with matching `data/<domain>/` — never inside `core/`.

For full contributor rules, see [`AGENTS.md`](AGENTS.md).
