# PGDiscoveryMarketplace Architectural & UI Guidelines

All AI agents and contributors working in this repository must strictly adhere to the following architectural, design system, typography, responsive design, and preview rules.

---

## 1. API Calls

* **Base Path `/api/v1`**: All API endpoints must use the base path `/api/v1` (e.g. `/api/v1/auth/login`). Never hardcode `/api/v1` in individual Retrofit endpoints or route constants when a centralized API base URL/path already exists (`BuildConfig.API_BASE_URL` / `ApiConfig.baseUrl`). Keep relative routes in `Constants.Api` without repeating the version prefix.
* **Common Response Wrapper**: The backend uses one standard response for every API. Always handle responses via the shared `ApiResponse<T>` (`com.pgdiscovery.marketplace.core.base.api.ApiResponse`). Do **not** create a different response wrapper per API. Every Retrofit endpoint return type must be `ApiResponse<T>`; name `T` after the endpoint/domain payload (e.g. `LoginData`, `ReferenceContactsData`) and unwrap `data` in the repository after checking `success`—never remap into a second envelope. **Sole exception**: `POST /api/v1/reports/pdf` returns raw PDF bytes on success (see §10).

  ```json
  {
    "success": true,
    "status": 200,
    "message": "Request successful",
    "data": {}
  }
  ```

  * `data` holds the API-specific payload and may be an object, list, or other appropriate type.
  * Keep API models, Retrofit services, repositories, and error handling consistent with this format.
* **Mandatory BaseViewModel Invocation**: All API calls must be initiated and handled through the project's existing `BaseViewModel` (`com.pgdiscovery.marketplace.core.base.BaseViewModel`).
* **No Direct UI Network Invocations**: Never make API calls directly from Composables, Activities, Fragments, UI components, or outside ViewModel control unless explicitly required by existing lower-level architecture.
* **MVI & LceState Pattern**: Follow the established `BaseViewModel` pattern for network operations:
  * Use `launchApiCall(onStart, onError, onSuccess) { ... }` or `MutableStateFlow<LceState<T>>.launchApiCall { ... }` or `executeApiCall { ... }`.
  * Manage loading, success, and error states via `UiState` / `LceState`.
  * Map errors through `parseErrorToAppError` / `parseErrorToUiText` into `AppError` and `UiText`.
  * Emit side-effects (navigation, dialogs, snackbars) via `sendEffect(Effect)`.
* **Standard Lifecycle-Aware UI State Collection**:
  * Always collect UI state in Composables using `collectUi()` or `collectUiState()` (`com.pgdiscovery.marketplace.core.base.collectUi`).
  * Never call `collectAsStateWithLifecycle()` or raw `collectAsState()` directly in screens; use the centralized `viewModel.collectUi()` / `viewModel.uiState.collectUi()`.


---

## 2. UI Design System

* **Centralized BaseTheme**: Always wrap Compose UIs in `ComposeBaseTheme` (`com.pgdiscovery.marketplace.core.designsystem.theme.ComposeBaseTheme`).
* **Design Tokens Only**:
  * Colors must be referenced via `MaterialTheme.colorScheme.*` (e.g., `primary`, `surface`, `onSurface`, `surfaceContainerLowest`). Never use hardcoded hex values (`Color(0xFF...)`).
  * Spacing must be referenced via `MaterialTheme.spacing.*` (`LocalAppSpacing.current`) from `com.pgdiscovery.marketplace.core.designsystem.theme.SpacingKt` (e.g., `xxs`, `xs`, `sm`, `md`, `lg`, `xl`, `xxl`). Never hardcode arbitrary padding/margin `dp` values.
  * Shapes must be referenced via `MaterialTheme.shapes.*` / `AppShapes`.
* **Centralized Reusable Components**: Always use core components like `AppScaffold`, `AppTopBar`, `AppStateViews` (`AppLoadingView`, `AppErrorView`, `AppEmptyView`), `SkeletonBox` (`AppSkeletonView.kt`), `ShimmerEffect`, and `AppModalBottomSheet` instead of creating ad-hoc implementations.
* **Mandatory Screen Skeleton / Shimmer**: Every new data-driven screen MUST include a Loading skeleton built with the centralized `SkeletonBox` (`com.pgdiscovery.marketplace.core.baseshimmer.SkeletonBox`). Do not create per-screen shimmer implementations. Account for Loading, Content, Error, and Empty (optional) states; Loading must use `SkeletonBox`.
* **Common Bottom Sheets**: Never configure `ModalBottomSheet` styling per screen. Always use `AppModalBottomSheet` (`com.pgdiscovery.marketplace.core.ui.components.AppModalBottomSheet`) for shape, colors, drag handle, padding, and navigation-bar handling. Screens only supply content and actions. Only create a new shared bottom-sheet variant when the common component cannot support the required behavior.
* **Shared Preferences**: All preference-based persistent data MUST go through `SharedPrefsManager` (`com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager`). Never call `context.getSharedPreferences(...)` directly or create feature-local prefs helpers.
* **No Hardcoded Strings (Localization)**: Never hardcode user-facing text in Composables, ViewModels, layouts, or UI components. Every string must be added to Android string resources for all supported languages:
  * English (default): `app/src/main/res/values/strings.xml`
  * Hindi: `app/src/main/res/values-hi/strings.xml`
  * Gujarati: `app/src/main/res/values-gu/strings.xml`
  * In Compose use `stringResource(R.string.*)`; in ViewModels/state prefer `UiText.resource(R.string.*)` over `UiText.dynamic("...")`.

---

## 3. Typography

* **No Arbitrary `sp` Values**: Never define or hardcode arbitrary `sp` font sizes (`fontSize = 16.sp`), `fontWeight`, or line heights directly in individual screens.
* **Centralized Material 3 Typography**: Every text element must consume typography tokens from `MaterialTheme.typography`:
  * Display: `displayLarge`, `displayMedium`, `displaySmall`
  * Headline: `headlineLarge`, `headlineMedium`, `headlineSmall`
  * Title: `titleLarge`, `titleMedium`, `titleSmall`
  * Body: `bodyLarge`, `bodyMedium`, `bodySmall`
  * Label: `labelLarge`, `labelMedium`, `labelSmall`
* **Adaptive Scaling**: `ComposeBaseTheme` automatically switches between `AppTypography` and `FoldableExpandedTypography` according to screen class. Consuming `MaterialTheme.typography` ensures seamless typography scaling across compact phones, unfolded foldables, and tablets.

---

## 4. Foldable Device Support

* **Every Screen Adaptive**: Every screen must be designed with foldable devices (folded & unfolded) and varying screen dimensions in mind from day one.
* **No Separate Foldable UIs**: Do **not** create separate UI designs, dual screen composables, or duplicate layouts specifically for foldable devices.
* **Single Responsive Hierarchy**:
  * The exact same responsive composables must adapt fluidly between compact phones, folded screens, unfolded inner displays, and tablets.
  * Avoid fixed widths, fixed absolute heights, or rigid positions that break or clip when window size or aspect ratio changes.
  * Use adaptive primitives from `com.pgdiscovery.marketplace.core.ui.adaptive`:
    * `ResponsiveContainer` / `PortraitContainer`: Constrains max readable width (e.g., `PortraitPhoneMax = 580.dp`) and centers portrait content to avoid unreadable horizontal stretching on unfolded screens.
    * `AdaptiveRowColumn`: Automatically renders as a `Row` on wide/unfolded screens and stacks as a `Column` on compact phones.
    * `Modifier.adaptiveComponentWidth()`: Expands buttons/cards to full width on compact phones while capping width cleanly on wide foldable screens.
    * `rememberWindowSizeInfo()` / `LocalWindowSizeInfo.current`: Read `isFoldableOrTablet`, `isCompactWidth`, `widthSizeClass`, and `posture` for adaptive conditional behavior.

---

## 5. Mandatory Compose Previews & Centralized Preview Architecture

* **Centralized Base Preview Mandate**: Never write custom, repetitive `@Preview` annotations or ad-hoc wrapper themes in individual files. Always use the project's centralized preview configuration from `com.pgdiscovery.marketplace.core.ui.preview`:
  * `@AppScreenPreviews`: For all full screens. Automatically provisions Compact Phone (Light & Dark), Foldable (Unfolded wide display), and Tablet dimensions.
  * `@AppComponentPreviews`: For all reusable UI components (Buttons, Cards, TopBars, BottomBars, Views). Automatically provisions Light and Dark theme modes.
  * `@AppDevicePreviews`: For multi-device responsive inspection.
  * `AppBasePreview { ... }`: Mandatory base preview container composable. Automatically wires `ComposeBaseTheme`, adaptive spacing/typography, and standard theme `Surface` background.
* **Separation of Stateful and Stateless Composables**:
  * Keep stateful container composables separated from stateless content composables (e.g. `FeatureScreen` collects state and passes down to `FeatureContent`).
  * Only preview the stateless composable with realistic dummy data.
* **Cover All Key UI States**:
  * Provide distinct preview composables for each critical state: **Loading**, **Success / Content**, **Error**, and **Empty**.
* **Zero Duplication**: When preview dimensions, default devices, or system themes need updating in the future, modify `AppPreview.kt` in one central place.


---

## 6. General Rule: Architecture First & Reuse

* **Inspect Before Implementing**: Before creating any new screen, view model, or feature:
  1. Inspect existing architecture (`BaseViewModel`, `UiState`, `UiEvent`, `UiEffect`).
  2. Inspect existing design system tokens (`ComposeBaseTheme`, `Spacing`, `Typography`, `Shape`).
  3. Inspect existing adaptive containers and reusable components.
* **Zero Duplication**: Reuse existing patterns and components instead of re-inventing state handling, error handling, shimmers, dialogs, or typography tokens.
* **Consistency**: Maintain strict consistency with the existing codebase structure and naming conventions at all times.

---

## 7. Gradle Commands & Terminal Execution

* **No Automated Post-Task Gradle Execution**: AI agents must **NEVER** automatically execute `./gradlew` commands (e.g. `compileDevDebugKotlin`, `assembleDevDebug`, `testDevDebugUnitTest`, `lint`) after editing files or completing a task, unless the user explicitly requests a build, compile, or test check.
* **Prevent Unnecessary Chaining & Wasted Time**: Never run heavy test suites (`testDevDebugUnitTest`) or multi-task builds automatically after minor UI, resource, or code changes.
* **Target Specific Flavor Tasks**: When the user explicitly requests a compilation verification:
  * ✅ Use `./gradlew compileDevDebugKotlin`
  * ❌ Never run `./gradlew compileDebugKotlin` (fails with ambiguity error across `dev`, `staging`, and `prod` flavors).
* **Ask First if Verification is Critical**: If a compilation check is considered necessary, propose the single exact command to the user instead of automatically launching background tasks that prompt for confirmations.

---

## 8. Git Status and Diff Rules

* **No Default Inspection**: Do not run `git status`, `git diff`, or any related Git commands to inspect the working tree or review changes by default.
* **Explicit User Request Only**: Only use these commands when explicitly asked to check Git status, review diffs, or inspect code changes as part of the task.
* **No Automatic Workflow Triggers**: Do not run these commands automatically before starting a task, during implementation, or after completing a task.
* **Task Focus**: Focus on the requested task and avoid unnecessary Git inspections or commands unless explicitly instructed by the user.

---

## 9. Direct-to-S3 File Uploads & CloudFront Media Guidelines

* **Unified Storage Endpoint**: Always request upload URLs via `POST /api/v1/storage/presigned-urls`. This single endpoint handles single and batch uploads (1 to 10 files per request). Use the marketplace backend's documented `entityType` values only — do not invent ad-hoc types.
* **Strict Upload Timing**: **NEVER** upload immediately upon user picking files or capturing photos. Hold the local file URI/path in ViewModel/UI state and render local thumbnail previews. Trigger presigned URL generation and direct S3 uploads **ONLY when the user taps "Submit" / "Save"**.
* **Direct-to-S3 Upload (HTTP PUT)**: Upload binary bytes directly to the returned `uploadUrl` via HTTP `PUT` with the exact matching `Content-Type`. Never proxy file bytes through the backend server.
* **No Bearer Auth Header on S3 Requests**: Do **NOT** include `Authorization: Bearer` when uploading to AWS S3 (`uploadUrl`). AWS query parameters already contain authentication. Sending a Bearer token will cause S3 to reject the upload with `400 Bad Request` or signature mismatch.
* **Persisting `storageKey`**: After S3 upload completes, pass the returned `storageKey` string(s) (e.g. `marketplace/projects/...`) to the respective creation/update business API (e.g. `fileUrl` for documents, `photos` array for project updates).
* **CloudFront CDN Display**: Display media using CloudFront CDN URLs. Backend `GET` endpoints automatically return resolved CDN URLs. `cloudFrontBaseUrl` is provided in Login and Token Refresh responses—store it in `SharedPrefsManager` to resolve relative keys if ever needed.

---

## 10. PDF Reports, Receipts & Document Exports

* **Review first**: Before implementing Download Report, View/Share PDF, receipt, challan, statement, voucher, print, or export, read `.agents/skills/pg-discovery-marketplace-architecture/rules/reports-pdf.md` and `.cursor/rules/reports-pdf.mdc`.
* **Single endpoint**: All business PDFs use `POST /api/v1/reports/pdf` with `reportType`, `referenceId` (omit only for `INVENTORY_SUMMARY`), and optional `options` (`startDate`/`endDate` as `YYYY-MM-DD`, single `categoryId`, `includeTerms`). Do not invent per-domain PDF routes.
* **Binary success / JSON errors**: Success returns raw `application/pdf` bytes and a `Content-Disposition` filename — **not** `ApiResponse<T>` and **not** an S3 URL. This is the only approved exception to the shared JSON envelope for Retrofit success bodies. Errors still return the standard JSON `{ success, status, message, data }` shape.
* **Server owns document content**: Mobile sends ids/options only. Do not rebuild invoice/ledger PDF layouts client-side when the server supports the `reportType`. Do not reintroduce local PDF generators or text-only WhatsApp document shares.
* **Shared client layer**: One Report API + repository + Downloads file helper. Feature ViewModels call that layer via `BaseViewModel`; screens handle Open/WhatsApp through `UiEffect`. No networking in Composables.
* **Save to system Downloads**: Write each downloaded PDF **once** to the device **Downloads** directory. Never save report PDFs in app cache, internal files, or temp storage.
* **Success Snackbar + Open**: After save, show a Snackbar with an **Open** action that launches `ACTION_VIEW` on that Downloads file in an installed PDF viewer.
* **WhatsApp / share**: Share the **same** Downloads file (`ACTION_SEND`). Do not generate a second PDF or a cache/temp copy for WhatsApp.
* **Data validation gate**: Confirm `referenceId` exists in navigation/UI state/detail DTO before adding a CTA. If the domain or detail API is missing, document the gap instead of faking PDFs. Validate optional dates and category filters before the request.
* **UX & localization**: Explicit user action → loading → Downloads save → Snackbar with Open / WhatsApp; all new strings in English, Hindi, and Gujarati; design tokens only. Do not confuse report **downloads** with storage **uploads** (`storage/presigned-urls` + S3 PUT).

