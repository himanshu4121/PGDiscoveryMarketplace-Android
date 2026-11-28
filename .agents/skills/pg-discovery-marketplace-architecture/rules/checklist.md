# Pre-Implementation Checklist

Before committing any screen or component changes, verify:

- [ ] All network/API calls are executed in `BaseViewModel` via `launchApiCall` / `executeApiCall`.
- [ ] UI State is collected in Composables using `viewModel.collectUi()` (or `viewModel.uiState.collectUi()`) instead of calling raw `collectAsStateWithLifecycle()` directly.
- [ ] All colors are sourced from `MaterialTheme.colorScheme`.
- [ ] All spacings are sourced from `MaterialTheme.spacing`.
- [ ] All text styles use `MaterialTheme.typography.*` (no arbitrary `sp` values).
- [ ] No hardcoded user-facing strings; every new/changed string is added to `values/strings.xml`, `values-hi/strings.xml`, and `values-gu/strings.xml` (English, Hindi, Gujarati).
- [ ] Screen renders appropriately on folded (compact) and unfolded (wide) displays without stretched elements or duplicate UIs.
- [ ] Existing reusable components (`AppScaffold`, `AppTopBar`, `AppStateViews`, `SkeletonBox`, `AppModalBottomSheet`) are reused.
- [ ] Modal bottom sheets use `AppModalBottomSheet` (no per-screen `ModalBottomSheet` styling).
- [ ] **Screen skeleton / shimmer**:
  - [ ] Every new data-driven screen has a Loading skeleton built with `SkeletonBox` (`com.pgdiscovery.marketplace.core.baseshimmer`).
  - [ ] No per-screen custom shimmer implementations.
  - [ ] Loading / Content / Error (and Empty when applicable) states are handled.
- [ ] **Shared preferences**:
  - [ ] All preference reads/writes go through `SharedPrefsManager` only.
  - [ ] No direct `context.getSharedPreferences(...)` or feature-local prefs helpers.
- [ ] **Centralized Compose Previews included**:
  - [ ] Every component and screen has previews using `@AppScreenPreviews` or `@AppComponentPreviews`.
  - [ ] Every preview uses `AppBasePreview { ... }` wrapper.
  - [ ] Realistic data and all applicable UI states (Success, Loading, Error, Empty) are represented.
  - [ ] Foldable and phone dimensions are handled automatically by the base preview setup.
- [ ] **Direct-to-S3 File Uploads & CloudFront Media**:
  - [ ] **Strict upload timing**: File/photo uploads are triggered **ONLY on Submit/Save** button tap, NEVER immediately upon picker selection or camera snap.
  - [ ] Selected local files/photos are stored as local URIs in ViewModel state and rendered as local preview thumbnails.
  - [ ] Presigned URLs are requested via unified endpoint `POST /api/v1/storage/presigned-urls` with correct `entityType`, `entityId`, and `files` (batch size: 1-10).
  - [ ] Direct file upload to AWS S3 uses HTTP `PUT` to `uploadUrl` with exact matching `Content-Type`.
  - [ ] S3 `PUT` requests strictly omit the `Authorization: Bearer` header (AWS authentication is in query parameters).
  - [ ] Backend record creation/update payloads receive the returned `storageKey` string(s) (e.g. `marketplace/projects/...`).
  - [ ] Media display consumes CloudFront CDN URLs directly from backend `GET` responses, or resolves relative keys using `cloudFrontBaseUrl` from `SharedPrefsManager`.
- [ ] **PDF Reports, Receipts & Exports** (when the feature downloads/views/shares a report, receipt, challan, statement, voucher, or export):
  - [ ] Full guideline reviewed: `rules/reports-pdf.md` (and `.cursor/rules/reports-pdf.mdc`).
  - [ ] Uses unified `POST /api/v1/reports/pdf` only — no per-domain PDF endpoints and no new client-side business PDF generators when the server type exists.
  - [ ] Correct `reportType` + `referenceId` (omit id only for `INVENTORY_SUMMARY`); optional `options` validated (`YYYY-MM-DD`, single `categoryId`).
  - [ ] Success path handles **binary PDF** + `Content-Disposition` filename; errors parse shared JSON envelope `message`.
  - [ ] Shared Report API/repository/Downloads file helper reused; call initiated from `BaseViewModel`; Open/WhatsApp via `UiEffect`.
  - [ ] PDF saved **once** to the system Downloads directory — not `cacheDir`, app-private files, or temp storage.
  - [ ] Success shows a Snackbar with an **Open** action that `ACTION_VIEW`s the Downloads PDF in an installed viewer.
  - [ ] WhatsApp/share uses the **same** Downloads file (`ACTION_SEND`); no second PDF or cache/temp copy.
  - [ ] Entity id already available in nav/state/detail API; gaps (missing domain/detail) documented instead of faking PDFs.
  - [ ] New user-facing strings added in EN / HI / GU.

