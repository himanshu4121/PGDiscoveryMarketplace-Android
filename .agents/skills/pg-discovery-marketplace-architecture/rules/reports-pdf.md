# PDF Reports, Receipts & Document Export Guidelines

Mandatory architecture for download/view/share of reports, receipts, challans, statements, vouchers, and similar PDF exports in `PGDiscoveryMarketplace`.

**Review this document first** before implementing any Download Report, View Receipt, Share PDF, Export, Print, or related feature.

---

## 1. Core Architecture

1. **One server endpoint for all report PDFs**:
   - Use only `POST /api/v1/reports/pdf` (`Constants.Api.REPORTS_PDF` once added).
   - Do **not** invent per-domain PDF endpoints (e.g. `sales-orders/{id}/pdf`, `customers/{id}/statement-pdf`).
   - Do **not** build new client-side `PdfDocument` generators for business documents when the server report API can produce them.

2. **Server generates the document**:
   - Mobile sends `reportType` + `referenceId` (+ optional `options`).
   - Mobile does **not** assemble invoice lines, tax-in-words, T&C, or ledger rows for the PDF payload.
   - Detail-screen JSON is used for UI display and to obtain IDs — not to reconstruct the PDF body.

3. **Success = binary PDF stream**:
   - Success response is **raw PDF bytes** (`Content-Type: application/pdf`), **not** `ApiResponse<T>` JSON and **not** an S3 URL.
   - Filename comes from `Content-Disposition: inline; filename="..."`.
   - This is the **only approved exception** to the usual “every Retrofit call returns `ApiResponse<T>`” rule.

4. **Errors = standard JSON envelope**:
   - On failure the body is the shared JSON error shape (`success: false`, `status`, `message`, `data`).
   - Map `message` through existing error → `UiText` / toast / dialog patterns.

5. **Authentication**:
   - Send JWT: `Authorization: Bearer <access_token>` (same authenticated Retrofit client as other APIs).

---

## 2. API Contract

```http
POST /api/v1/reports/pdf
Authorization: Bearer <access_token>
Content-Type: application/json
```

*(Browser/WebView alternative only: `GET /api/v1/reports/pdf?reportType=...&referenceId=...`. Prefer POST from the Android app.)*

### Request body

| Field | Type | Required | Notes |
| :--- | :--- | :--- | :--- |
| `reportType` | String (enum) | **Yes** | One of the supported values below |
| `referenceId` | UUID string | **Yes\*** | Entity id. \*Not required for `INVENTORY_SUMMARY` |
| `options` | Object | No | Date / category / terms filters |

### `options` fields

| Field | Type | Notes |
| :--- | :--- | :--- |
| `startDate` | `YYYY-MM-DD` | Statements & ledgers |
| `endDate` | `YYYY-MM-DD` | Statements & ledgers |
| `categoryId` | UUID | `INVENTORY_SUMMARY` only; single id |
| `includeTerms` | Boolean | Defaults to `true` |

### HTTP status handling

| Code | Meaning | UX |
| :--- | :--- | :--- |
| `200` | PDF bytes | Save to system Downloads, then show a Snackbar with an **Open** action |
| `400` | Bad request (missing id, bad date) | Toast/alert from backend `message` |
| `401` | Auth failure | Existing session/login flow |
| `404` | Record not found | User-facing “document not found” style message |

---

## 3. Supported `reportType` → screen → `referenceId`

| Screen / action | `reportType` | `referenceId` |
| :--- | :--- | :--- |
| Sales Order Detail — Download / Share Order PDF | `SALES_ORDER` | `sales_order.id` |
| Delivery Detail — View Delivery Challan | `DELIVERY_CHALLAN` | `delivery.id` |
| Sales Return Detail — Print Return Note | `SALES_RETURN` | `sales_return.id` |
| Purchase Order Detail — Download PO PDF | `PURCHASE_ORDER` | `purchase_order.id` |
| Stock Receiving Detail — Download GRN | `STOCK_RECEIVING` | `stock_receiving.id` |
| Product Detail / Stock Ledger — Stock Movement | `PRODUCT_STOCK_LEDGER` | `product.id` |
| Inventory tab — Export Inventory Valuation | `INVENTORY_SUMMARY` | omit / null |
| Customer Detail — Download Statement | `CUSTOMER_STATEMENT` | `customer.id` |
| Collection Detail — Share Payment Receipt | `COLLECTION_RECEIPT` | `collection.id` |
| Project Detail — Project Cost Sheet | `PROJECT_SUMMARY` | `project.id` |
| Project Materials tab — Material Requisition Slip | `PROJECT_MATERIAL_SLIP` | `project.id` |
| Expense Detail — Download Voucher | `EXPENSE_VOUCHER` | `expense.id` |
| Supplier Detail — Download Supplier Statement | `SUPPLIER_STATEMENT` | `supplier.id` |

Do not invent new `reportType` values in the app. If a new document type is required, confirm backend support first, then extend this table in the same guideline files.

---

## 4. Mandatory reuse (no per-feature forks)

When the shared reports layer exists (or when building it), place it under `data/report/` (or equivalent shared package) and reuse from every feature:

| Piece | Responsibility |
| :--- | :--- |
| `Constants.Api.REPORTS_PDF` | Single route constant: `BASE + "reports/pdf"` |
| `ReportType` enum / sealed values | Exact backend strings only |
| `ReportPdfRequest` (+ `options`) | Shared request model |
| `ReportApi` | Retrofit `@Streaming` / `ResponseBody` (or equivalent) for binary success |
| `ReportRepository` | Download, parse filename, map error JSON → exception/`AppError` |
| Shared file helper | Write bytes **once** to the device **system Downloads** directory; return that same file’s content `Uri` |
| Shared open/share effects | Open = `ACTION_VIEW` on the Downloads `Uri`; WhatsApp/share = `ACTION_SEND` of **that same** `Uri` — handled from screen effects, not duplicated networking in UI |

### Rules

- Feature ViewModels call the **shared** repository (via `BaseViewModel` helpers), passing `reportType` + id + options.
- Do **not** copy Retrofit report methods into `SalesApi`, `DeliveryApi`, etc.
- Do **not** reintroduce feature-local PDF layout generators, cache/temp PDF files, or text-only WhatsApp document shares. All PDF download and WhatsApp PDF sharing must go through `POST /api/v1/reports/pdf` and the shared Downloads file.
- Prefer one shared loading flag / effect pattern (e.g. `isDownloadingReport`, `PdfDownloaded(uri, fileName, mimeType)`).
- **One file, two uses**: download writes to Downloads; Open and WhatsApp must reuse that file. Never write a cache/temp copy for sharing.

---

## 5. Binary response handling (critical)

```kotlin
// ✅ GOOD — dedicated binary download path
@Streaming
@POST(Constants.Api.REPORTS_PDF)
suspend fun downloadReportPdf(@Body body: ReportPdfRequest): Response<ResponseBody>

// Repository: if response.isSuccessful && body content-type is PDF → write bytes
// else parse error JSON envelope → throw with message

// ❌ BAD — treating success like a normal ApiResponse unwrap
@POST(Constants.Api.REPORTS_PDF)
suspend fun downloadReportPdf(@Body body: ReportPdfRequest): ApiResponse<Unit>

// ❌ BAD — expecting an S3/CloudFront URL in JSON data
data class ReportPdfData(val url: String)
```

- Keep JWT on this call (authenticated client).
- This exception does **not** allow other endpoints to skip `ApiResponse<T>`.

---

## 6. Pre-implementation data checklist

Before coding a Download / Share / Receipt / Export CTA:

1. **Read this guideline** and confirm the exact `reportType`.
2. Confirm the **detail (or list) screen** where the action lives.
3. Confirm **`referenceId` is already in nav args / UI state / detail DTO** (`id` / domain alias).
4. If the domain has no id yet (e.g. stub create-only flows), **do not fake a PDF** — call out missing API/detail work first.
5. For statements/ledgers, decide whether optional `startDate`/`endDate` UI is in scope.
6. For inventory export, map filters to a **single** optional `categoryId` (not a comma-separated multi-id string) unless product says otherwise.
7. Validate dates as `YYYY-MM-DD` before calling the API; surface field/errors with existing validation patterns.
8. Reuse design-system buttons/menus already used on detail screens (Download PDF, Share, overflow items); localize all new copy (EN / HI / GU).

---

## 7. Download location, Open snackbar, and WhatsApp share

These UX rules apply to **every** report/receipt/export PDF in the app.

### 7.1 Save to system Downloads (mandatory)

- On a successful PDF response, write the bytes **directly** to the device **system Downloads** directory (public Downloads / `MediaStore.Downloads`, using the `Content-Disposition` filename).
- **Do not** save report PDFs in the app’s internal cache (`cacheDir`), app-private files, or any other temporary directory.
- **Do not** keep a second copy of the same PDF for opening or sharing.
- The shared file helper must return a **content `Uri` that points at that Downloads file**. Open and share both use this `Uri`.

### 7.2 Success Snackbar with Open

- After the file is saved to Downloads, show a **Snackbar** (existing screen snackbar host / `UiEffect` — not a toast-only success).
- The Snackbar **must** include an **Open** action.
- Open launches `Intent.ACTION_VIEW` with `application/pdf` on the **same Downloads `Uri`**, with read-URI permission granted, so a PDF viewer installed on the device can display it.
- If no viewer can handle the intent, show a localized error via `UiEffect` / snackbar — do not crash.

### 7.3 WhatsApp / share uses the same Downloads file

- WhatsApp sharing (and any other share CTA for that report) **must** send the **exact same PDF** already saved in Downloads.
- Use `Intent.ACTION_SEND` (`application/pdf`, `EXTRA_STREAM` = the Downloads `Uri`, `FLAG_GRANT_READ_URI_PERMISSION`).
- **Do not** call `reports/pdf` again to share.
- **Do not** generate another PDF or copy bytes into cache/temp just for WhatsApp.
- If the user shares before a download exists, download **once** to Downloads, then share that file.

```kotlin
// ✅ GOOD — one Downloads file for Open and WhatsApp
val saved = reportPdfFileHelper.writeToDownloads(bytes, fileName)
sendEffect(PdfDownloaded(uri = saved.uri, fileName = saved.fileName, mimeType = PDF_MIME))
// Screen: Snackbar + Open → ACTION_VIEW(saved.uri)
// Screen: WhatsApp → ACTION_SEND EXTRA_STREAM = saved.uri

// ❌ BAD — cache / temp copy
File(context.cacheDir, "reports/$fileName").writeBytes(bytes)

// ❌ BAD — second file for WhatsApp
val shareCopy = File(context.cacheDir, "share-$fileName")
```

## 8. UI / UX standards

- Trigger download only on explicit user action (Download / Share / View Receipt / Export / WhatsApp).
- Show loading while the PDF request is in flight (button progress or non-blocking indicator consistent with the screen).
- On success: save to Downloads, then Snackbar with **Open**; WhatsApp shares that same file. Do not leave the user without feedback.
- On error: toast/snackbar/dialog via `UiEffect` + `UiText` (prefer backend `message` when safe/user-facing).
- Never hardcode user-facing strings; add EN / HI / GU resources; ViewModels use `UiText.resource`.
- Colors / spacing / typography from `MaterialTheme` tokens only.
- Follow adaptive layout rules on any new filter sheet (date range, category) via `AppModalBottomSheet` / existing field components.

---

## 9. Architecture alignment

| Concern | Rule |
| :--- | :--- |
| Where to call API | `BaseViewModel` only (`launchApiCall` / `executeApiCall` or an equivalent shared report helper that still keeps loading/errors out of Composables) |
| UI collection | `viewModel.collectUi()` + `CollectEffect` |
| Navigation | Existing detail `AppNavKey` ids; do not invent parallel “pdf screen” keys unless a dedicated viewer screen is explicitly required |
| Prefs | `SharedPrefsManager` only (e.g. if caching last statement date range later) |
| Uploads vs downloads | Uploads stay on `storage/presigned-urls` + S3 PUT. Report PDFs are **downloaded** from `reports/pdf` into **system Downloads** — do not confuse the two flows |
| File location | System Downloads; never app cache/temp. Open and WhatsApp reuse that one file |
| Localization | EN + HI + GU for every new string |

---

## 10. Request examples (reference)

```json
{ "reportType": "SALES_ORDER", "referenceId": "11111111-1111-4111-8111-111111111111" }
```

```json
{
  "reportType": "CUSTOMER_STATEMENT",
  "referenceId": "33333333-3333-4333-8333-333333333333",
  "options": { "startDate": "2026-01-01", "endDate": "2026-10-27" }
}
```

```json
{
  "reportType": "INVENTORY_SUMMARY",
  "options": { "categoryId": "66666666-6666-4666-8666-666666666666" }
}
```

```json
{ "reportType": "COLLECTION_RECEIPT", "referenceId": "44444444-4444-4444-8444-444444444444" }
```

---

## 11. Developer summary checklist

| Requirement | Rule |
| :--- | :--- |
| Review first | Read this guideline before any report/receipt/export work |
| Single endpoint | `POST /api/v1/reports/pdf` only |
| Success body | Raw PDF bytes + `Content-Disposition` filename |
| Error body | Shared JSON `ApiResponse`-style error; show `message` |
| Auth | Bearer JWT on the report request |
| `referenceId` | Required except `INVENTORY_SUMMARY` |
| Options | Optional; validate date format / single `categoryId` |
| Reuse | Shared Report API + repository + Downloads file helper |
| Save location | System Downloads only — never `cacheDir` / temp / app-private copies |
| Success UX | Snackbar with **Open** → `ACTION_VIEW` on the Downloads `Uri` |
| WhatsApp / share | Same Downloads file (`ACTION_SEND`); no second PDF or temp copy |
| No client PDF rebuild | Prefer server PDF over new local `PdfDocument` layouts |
| MVI | ViewModel-driven; effects for open/share; localized strings |
| Blocked domains | If entity id/screen/API missing, report gap before implementing PDF CTA |
