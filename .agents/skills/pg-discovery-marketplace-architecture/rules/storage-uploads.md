# Direct-to-S3 File Uploads & CloudFront Media Guidelines

This guide defines the mandatory architecture and rules for handling documents and photo uploads across all features in `PGDiscoveryMarketplace`.

---

## 1. Core Architecture & Rules

1. **Direct-to-S3 Uploads via Presigned PUT URLs**:
   - The backend server **never** receives, proxies, or buffers raw file bytes.
   - The mobile client calls the backend unified storage endpoint to obtain temporary presigned upload URLs, then uploads raw file bytes **directly to Amazon S3** via HTTP `PUT`.

2. **Strict Upload Timing Rule**:
   - When a user picks photos from the gallery or snaps photos with the camera, **DO NOT upload immediately**.
   - Store the local file URI / path in ViewModel state and render a local preview thumbnail.
   - Trigger presigned URL requests and direct S3 uploads **ONLY when the user taps "Submit" / "Save"**.

3. **CloudFront CDN for Viewing**:
   - Files are served via CloudFront CDN (`https://cdn.example.com`).
   - All backend `GET` responses automatically resolve and return full CloudFront URLs for documents and photos.
   - `cloudFrontBaseUrl` is dynamically returned in Login (`/api/v1/auth/login`) and Token Refresh (`/api/v1/auth/refresh`) responses. Store it in `SharedPrefsManager` alongside the access token.

4. **Bucket Isolation (backend namespace prefix)**:
   - The backend automatically namespaces all file keys with its configured prefix (e.g. `marketplace/projects/{projectId}/documents/...`).
   - Pass the returned `storageKey` directly into subsequent business creation/update APIs.

---

## 2. Unified Storage Endpoint Reference

All endpoints live under `/api/v1` and require the Bearer token:
`Authorization: Bearer <ACCESS_TOKEN>`

### Request Presigned Upload URLs
Handles both single and batch file uploads (**1 to 10 files per request**).

- **Method**: `POST`
- **Route**: `storage/presigned-urls` (Centralized base `/api/v1`)
- **Headers**:
  ```http
  Content-Type: application/json
  Authorization: Bearer <access_token>
  ```

#### Supported `entityType` Values:
- `PROJECT`
- `PROJECT_UPDATE`
- `PROJECT_COST`
- `PRODUCT`
- `CUSTOMER`
- `SUPPLIER`
- `SALES_ORDER`
- `DELIVERY`
- `PURCHASE_ORDER`
- `STOCK_RECEIVING`
- `COLLECTION`
- `EXPENSE`
- `STOCK_ADJUSTMENT`
- `FEEDBACK`

#### Request Payload:
```json
{
  "entityType": "PROJECT",
  "entityId": "55555555-5555-4555-8555-555555555555",
  "files": [
    {
      "fileName": "blueprint.pdf",
      "mimeType": "application/pdf",
      "fileSize": 2097152
    }
  ]
}
```

#### Success Response (Shared `ApiResponse<List<PresignedUrlData>>`):
```json
{
  "success": true,
  "status": 200,
  "message": "Batch presigned upload URLs generated successfully",
  "data": [
    {
      "uploadUrl": "https://s3.example.com/marketplace/projects/55555555-5555-4555-8555-555555555555/documents/1729339200000-abcd1234-blueprint.pdf?X-Amz-Algorithm=AWS4-HMAC-SHA256&...",
      "storageKey": "marketplace/projects/55555555-5555-4555-8555-555555555555/documents/1729339200000-abcd1234-blueprint.pdf",
      "publicUrl": "https://cdn.example.com/marketplace/projects/55555555-5555-4555-8555-555555555555/documents/1729339200000-abcd1234-blueprint.pdf",
      "expiresInSeconds": 900
    }
  ]
}
```

---

## 3. Direct HTTP PUT to AWS S3

Immediately stream/upload raw file bytes directly to the `uploadUrl` returned by the backend.

- **HTTP Method**: `PUT`
- **URL**: `uploadUrl` (full URL with AWS query parameters)
- **Headers**:
  ```http
  Content-Type: <matching mimeType, e.g. image/jpeg or application/pdf>
  ```
- **Body**: Raw binary bytes of the file.
- **Expected Status**: `200 OK` or `204 No Content`.

> [!CRITICAL]
> - **NO Bearer Token to S3**: Do **NOT** send `Authorization: Bearer` to the `uploadUrl`. AWS authentication is already encoded in the query parameters. Sending an `Authorization` header will cause S3 to reject the request (`400 Bad Request` / `SignatureDoesNotMatch`).
> - OkHttp clients used for S3 uploads must either omit the application's `AuthInterceptor` or strip the `Authorization` header for S3 domains.
> - `Content-Type` header must **exactly match** the `mimeType` sent when requesting the presigned URL.

---

## 4. Persisting Business Data to Backend

After S3 upload completes successfully, send the returned `storageKey` to the business API:

### A. Attaching a Project Document
- **Method**: `POST`
- **Route**: `projects/{id}/documents`
- **Request Body**:
  ```json
  {
    "title": "Architectural Drawing Phase 1",
    "fileName": "blueprint.pdf",
    "fileUrl": "marketplace/projects/55555555-5555-4555-8555-555555555555/documents/1729339200000-abcd1234-blueprint.pdf",
    "fileSize": 2097152,
    "mimeType": "application/pdf"
  }
  ```
  *(Pass the `storageKey` in the `fileUrl` field).*

### B. Posting a Project Update with Photos
- **Method**: `POST`
- **Route**: `projects/{id}/updates`
- **Request Body**:
  ```json
  {
    "title": "Flooring & false ceiling completed",
    "description": "Master bedroom Italian marble laid and false ceiling frame mounted.",
    "updateDate": "2026-10-19",
    "photos": [
      "marketplace/projects/55555555-5555-4555-8555-555555555555/updates/1729339200000-uuid1-site_photo_1.jpg",
      "marketplace/projects/55555555-5555-4555-8555-555555555555/updates/1729339200000-uuid2-site_photo_2.jpg"
    ]
  }
  ```
  *(Pass the array of `storageKey` strings in the `photos` field).*

---

## 5. Media Display & CloudFront Resolution

1. Backend `GET` endpoints (`GET /projects/:id`, `GET /projects/:id/documents`, `GET /projects/:id/updates`) automatically convert storage keys into full CloudFront CDN URLs.
2. In Compose, render CDN URLs directly using standard image loaders (e.g. Coil's `AsyncImage` / `rememberAsyncImagePainter`).
3. If an API returns a relative `storageKey`, resolve the full URL using `cloudFrontBaseUrl` saved in `SharedPrefsManager`:
   ```kotlin
   val fullUrl = "$cloudFrontBaseUrl/$storageKey"
   ```

---

## 6. Android Implementation Architecture Pattern

```kotlin
// 1. Data Models
data class PresignedUrlRequest(
    val entityType: String,
    val entityId: String,
    val files: List<PresignedFileItem>,
)

data class PresignedFileItem(
    val fileName: String,
    val mimeType: String,
    val fileSize: Long,
)

data class PresignedUrlData(
    val uploadUrl: String,
    val storageKey: String,
    val publicUrl: String,
    val expiresInSeconds: Long,
)

// 2. Direct S3 Upload with Unauthenticated OkHttpClient
suspend fun uploadToS3(uploadUrl: String, mimeType: String, bytes: ByteArray) = withContext(Dispatchers.IO) {
    val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
    val request = Request.Builder()
        .url(uploadUrl)
        .put(requestBody)
        .header("Content-Type", mimeType)
        // Ensure no Authorization header is passed to AWS S3
        .build()

    val response = unauthenticatedOkHttpClient.newCall(request).execute()
    if (!response.isSuccessful) {
        throw IOException("S3 Upload failed with code: ${response.code}")
    }
}
```

---

## 7. Developer Summary Checklist

| Requirement | Rule |
| :--- | :--- |
| **Unified Endpoint** | `POST /api/v1/storage/presigned-urls` handles single and batch uploads (1 to 10 files). |
| **Upload Timing** | **ONLY on Submit/Save button tap.** Never upload immediately on picker/camera selection. |
| **Direct to S3** | Use HTTP `PUT` with the `uploadUrl`. Never stream or multipart file bytes to the app backend. |
| **No Auth Header on S3** | Do **NOT** send `Authorization: Bearer` to S3 `uploadUrl`. |
| **Content-Type** | S3 `PUT` must send exact matching `Content-Type` header (e.g. `image/jpeg`). |
| **Persist storageKey** | Send returned `storageKey` string(s) to business record creation/update endpoints. |
| **CloudFront CDN** | Consume CDN URLs from `GET` endpoints or build with `cloudFrontBaseUrl` from `SharedPrefsManager`. |
