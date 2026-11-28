# Project Architecture Map

| Concern | Package / Location | Key Classes & Primitives |
| :--- | :--- | :--- |
| **Base ViewModel & UI State** | `com.pgdiscovery.marketplace.core.base` | `BaseViewModel`, `collectUi()`, `CollectEffect()`, `UiState`, `UiEvent`, `UiEffect`, `LceState` |
| **Results & Errors** | `com.pgdiscovery.marketplace.core.common.result` | `AppResult`, `AppError` |
| **Theme & Tokens** | `com.pgdiscovery.marketplace.core.designsystem.theme` | `ComposeBaseTheme`, `MaterialTheme.spacing`, `MaterialTheme.colorScheme`, `AppShapes` |
| **Typography** | `com.pgdiscovery.marketplace.core.designsystem.theme` | `AppTypography`, `FoldableExpandedTypography`, `adaptiveTypography` |
| **Adaptive & Foldables** | `com.pgdiscovery.marketplace.core.ui.adaptive` | `WindowSizeInfo`, `ResponsiveContainer`, `AdaptiveComponents` |
| **Core UI Components** | `com.pgdiscovery.marketplace.core.ui` / `core.baseshimmer` | `AppScaffold`, `AppTopBar`, `AppStateViews`, `SkeletonBox` (`AppSkeletonView.kt`), `ShimmerEffect`, `AppModalBottomSheet` |
| **Shared Preferences** | `com.pgdiscovery.marketplace.core.sharedprefs` | `SharedPrefsManager` (single source of truth; no direct `getSharedPreferences`) |
| **Localization** | `app/src/main/res/values*/strings.xml` + `core.locale` | English (`values`), Hindi (`values-hi`), Gujarati (`values-gu`); `AppLanguage`, `LanguagePreferences`, `AppLocaleController`, `LocaleManager`; `stringResource`, `UiText.resource` |
| **Feature UI** | `feature/<domain>/` | `*Screen` (stateful) + stateless content. `*State` / `*Event` / `*Effect` live in the `*ViewModel.kt` file. `@HiltViewModel`. |
| **Feature data** | `data/<domain>/` | `*Api` returns `ApiResponse<Payload>`. `*RepositoryImpl` unwraps `data` or throws `IllegalStateException(message)`. Bind in `ApiModule` + `RepositoryModule`. |
| **Routes** | `Constants.Api` | Flavor `API_BASE_URL` is the host only. New paths use `Constants.Api.BASE` (`api/v1/`). |
| **Navigation** | `core/navigation/AppNavKey.kt`, `AppNavGraph.kt` | Navigation 3. `@Serializable` `AppNavKey`. Register `entry<Key>`. Push `backStack.add`, pop `removeLastOrNull()`. Form keys include `instanceId`. |
| **PDF reports / receipts** | `data/report/` (add when needed) + [reports-pdf.md](reports-pdf.md) | `POST reports/pdf` binary download; save **once** to system Downloads; Snackbar **Open** (`ACTION_VIEW`); WhatsApp/share the **same** Downloads `Uri` (`ACTION_SEND`). Never cache/temp copies. |

## Feature wiring

1. Add the route constant, Retrofit method, repository method, and Hilt bindings before the screen.
2. Add the nav key and an `entry` in `AppNavGraph`.
3. Screen collects with `collectUi()` and `CollectEffect`. User actions go through `onEvent`.
4. Reuse `AppTextField`, `AppPrimaryButton` / `AppSecondaryButton` / `AppTonalButton` / `AppTextButton`, `AppScaffold`, `AppTopBar` / `AppDetailTopBar`, `AppModalBottomSheet`, `AppSingleSelectBottomSheet`, `SkeletonBox`, `PortraitContainer`.
5. Field errors use `AppTextField(isError, errorMessage)`. Submit bumps `validationAttempt` via `LocalValidationAttempt`.
6. Colors: `MaterialTheme.colorScheme` or existing `MaterialTheme.appColors`. No new hex values.
