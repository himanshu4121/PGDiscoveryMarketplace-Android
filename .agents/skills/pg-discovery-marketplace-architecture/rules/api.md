# API Calls via BaseViewModel

### Endpoint & Response Contract:
1. **Base path `/api/v1`**: Every endpoint is under `/api/v1` (example: `/api/v1/auth/login`).
2. **Centralize the versioned base**: Do **not** hardcode `/api/v1` on individual Retrofit paths or in `Constants.Api` when `BuildConfig.API_BASE_URL` / `ApiConfig.baseUrl` already provides the API root. Keep route constants relative (e.g. `auth/login`, `customers`).
3. **One response wrapper for all APIs**: Every Retrofit endpoint **must** return `ApiResponse<T>` (`com.pgdiscovery.marketplace.core.base.api.ApiResponse`). Never invent a per-API envelope, never unwrap at the Retrofit layer, and never introduce alternate wrappers (`*SuccessResponse`, `*ApiResult`, etc.).
   - **Sole exception**: `POST /api/v1/reports/pdf` returns raw PDF bytes on success (and standard JSON error body on failure). See [PDF Reports, Receipts & Exports](reports-pdf.md). Do not use this exception for any other endpoint.

```json
{
    "success": true,
    "status": 200,
    "message": "Request successful",
    "data": {}
}
```

- `data` is the API-specific payload (object, list, or other type). Name that payload type after the endpoint/domain (e.g. `ReferenceContactsData`, `LoginData`) — do **not** invent a second envelope around it.
- Models, Retrofit services, repositories, and error handling must stay consistent with this structure.
- Repositories unwrap `response.data` after checking `success`; they must not remap into a different response wrapper type.

```kotlin
// ✅ GOOD — shared envelope + named data payload
@GET(Constants.Api.REFERENCE_CONTACTS)
suspend fun getReferenceContacts(...): ApiResponse<ReferenceContactsData>

// ❌ BAD — per-API wrapper or hardcoded version prefix
@GET("api/v1/reference-contacts")
suspend fun getReferenceContacts(...): ReferenceContactsSuccessResponse
```

### Core Rules:
1. **Never** make API calls directly from Composables, Activities, Fragments, or UI components.
2. ViewModel must inherit from `BaseViewModel<State, Event, Effect>`.
3. Use the built-in API execution helpers in `BaseViewModel`:
   - `launchApiCall(...)`: Handles coroutine launching, offloading to `Dispatchers.IO`, cancellation propagation, and error parsing into `AppError`.
   - `MutableStateFlow<LceState<T>>.launchApiCall(...)`: Dispatches `LceState.Loading`, executes call, and sets `LceState.Content` or `LceState.Error`.
   - `executeApiCall(...)`: For lower-level calls returning `AppResult<T>`.

### ViewModel Implementation Pattern:

```kotlin
@HiltViewModel
class ExampleViewModel @Inject constructor(
    private val exampleRepository: ExampleRepository,
) : BaseViewModel<ExampleContract.State, ExampleContract.Event, ExampleContract.Effect>(
    initialState = ExampleContract.State(),
) {

    override fun onEvent(event: ExampleContract.Event) {
        when (event) {
            is ExampleContract.Event.LoadData -> fetchData()
            is ExampleContract.Event.ItemClicked -> sendEffect(ExampleContract.Effect.NavigateToDetail(event.id))
        }
    }

    private fun fetchData() {
        launchApiCall(
            onStart = { setState { copy(isLoading = true, error = null) } },
            onSuccess = { data ->
                setState { copy(isLoading = false, items = data) }
            },
            onError = { appError ->
                setState { copy(isLoading = false, error = appError.toReadableMessage()) }
            },
            apiCall = { exampleRepository.getItems() }
        )
    }
}
```
