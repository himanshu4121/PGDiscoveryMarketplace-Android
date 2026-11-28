# Centralized Base Compose Previews

### Core Rules:
1. **Never Re-invent Preview Setup**: Avoid repeating manual `@Preview` parameters, device specs, or theme wrappers in individual files. Always use the centralized definitions from `com.pgdiscovery.marketplace.core.ui.preview`:
   - `@AppScreenPreviews`: MultiPreview for full screens. Automatically renders:
     1. Compact Phone (Light Theme)
     2. Compact Phone (Dark Theme)
     3. Foldable Unfolded (Wide display check)
     4. Tablet (Large display check)
   - `@AppComponentPreviews`: MultiPreview for reusable components. Automatically renders Light and Dark themes.
   - `@AppDevicePreviews`: MultiPreview testing layout responsiveness across Phone, Foldable, and Tablet.
   - `AppBasePreview { ... }`: The mandatory container composable. Automatically applies `ComposeBaseTheme`, adaptive spacing/typography, and standard theme background `Surface`.
2. **Separate Stateful Screen from Stateless Content**:
   - `FeatureScreen`: Connects to ViewModel and collects state.
   - `FeatureContent`: Pure Composable accepting `state: FeatureState` and `onEvent: (FeatureEvent) -> Unit`.
   - Allows previewing any state cleanly without ViewModel mocks or Hilt dependencies.
3. **Represent Real Design & Multiple States**:
   - Wrap with `AppBasePreview { ... }`.
   - Provide realistic dummy data reflecting actual length and appearance.
   - Provide previews for key states: **Content / Success**, **Loading**, **Error**, and **Empty**.

### Screen Architecture & Multi-State Preview Pattern:

```kotlin
// 1. Stateful Screen (Entry point for Navigation)
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
) {
    val state by viewModel.collectUi()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is FeatureEffect.NavigateBack -> onNavigateBack()
        }
    }

    FeatureContent(
        state = state,
        onEvent = viewModel::onEvent,
    )
}

// 2. Stateless Content (Pure UI, easily previewed)
@Composable
fun FeatureContent(
    state: FeatureState,
    onEvent: (FeatureEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    PortraitContainer(modifier = modifier) {
        when {
            state.isLoading -> AppLoadingView(message = "Loading details...")
            state.error != null -> AppErrorView(
                message = state.error,
                onRetry = { onEvent(FeatureEvent.Retry) }
            )
            state.items.isEmpty() -> AppEmptyView(
                title = "No Items Found",
                description = "Tap refresh to fetch new data.",
                actionLabel = "Refresh",
                onAction = { onEvent(FeatureEvent.Refresh) }
            )
            else -> FeatureList(
                items = state.items,
                onItemClick = { onEvent(FeatureEvent.ItemClicked(it)) }
            )
        }
    }
}

// 3. Centralized Previews (Clean, unified, and zero boilerplate)
@AppScreenPreviews
@Composable
private fun FeatureContentSuccessPreview() {
    AppBasePreview {
        FeatureContent(
            state = FeatureState(
                isLoading = false,
                items = listOf(
                    FeatureItem(id = "1", title = "Enterprise Dashboard", subtitle = "Active"),
                    FeatureItem(id = "2", title = "Financial Reports", subtitle = "Pending Review")
                )
            ),
            onEvent = {}
        )
    }
}

@AppComponentPreviews
@Composable
private fun FeatureContentLoadingPreview() {
    AppBasePreview {
        FeatureContent(
            state = FeatureState(isLoading = true),
            onEvent = {}
        )
    }
}

@AppComponentPreviews
@Composable
private fun FeatureContentErrorPreview() {
    AppBasePreview {
        FeatureContent(
            state = FeatureState(isLoading = false, error = "Failed to load data. Network timeout."),
            onEvent = {}
        )
    }
}

@AppComponentPreviews
@Composable
private fun FeatureContentEmptyPreview() {
    AppBasePreview {
        FeatureContent(
            state = FeatureState(isLoading = false, items = emptyList()),
            onEvent = {}
        )
    }
}
```
