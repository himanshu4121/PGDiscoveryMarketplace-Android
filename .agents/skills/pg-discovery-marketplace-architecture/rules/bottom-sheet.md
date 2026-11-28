# Common Bottom Sheet (`AppModalBottomSheet`)

### Core Rules:
1. **Reuse first**: Before adding any modal bottom sheet, use the shared `AppModalBottomSheet` in `com.pgdiscovery.marketplace.core.ui.components`.
2. **Screens supply content only**: Feature screens pass `title`, dismiss handlers, and sheet body content. Do **not** reconfigure shape, container color, drag handle, horizontal/bottom padding, or navigation-bar insets on each screen.
3. **Shared header**: Every `AppModalBottomSheet` shows a left-side title and a right-side close (X) icon. Do not re-implement that header in feature content.
4. **Optional applied count**: Pass `appliedCountLabel` only for the Customers Filter sheet (e.g. `"4 applied"` in primary color). Do not use it on other sheets.
5. **No per-screen `ModalBottomSheet`**: Do not call `ModalBottomSheet` / `rememberModalBottomSheetState` directly in feature screens when `AppModalBottomSheet` covers the need.
6. **Extend only when required**: Create a new shared bottom-sheet component only if the common implementation cannot support the required behavior. Place new shared variants under `core/ui/components` and keep feature screens thin.
7. **Single-select pickers**: For simple single-choice lists (language, reference type, etc.), reuse `AppSingleSelectBottomSheet` / `LanguagePickerSheet` under `core/ui/components`. Do not re-implement radio option rows per screen.

### Usage Pattern:

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExampleSheet(
    onDismiss: () -> Unit,
) {
    AppModalBottomSheet(
        title = stringResource(R.string.example_sheet_title),
        onDismissRequest = onDismiss,
    ) {
        // Sheet body / actions only — title + close are provided by AppModalBottomSheet
    }
}
```
