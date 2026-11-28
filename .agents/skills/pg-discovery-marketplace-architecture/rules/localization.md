# Localization (English, Hindi, Gujarati)

### Core Rules:
1. **No Hardcoded Strings**: Do **not** hardcode user-facing text anywhere in Composables, ViewModels, XML layouts, or UI components (e.g. `"Loading..."`, `"Retry"`, `"No Items Found"`).
2. **String Resources Required**: Every user-facing string must be defined in Android string resources and referenced via `R.string.*` / `stringResource(...)` / `UiText.resource(...)`.
3. **Triple Locale Parity**: Whenever a string is added or changed, add the same `name` key with translated values in **all three** locale files:
   - English (default): `app/src/main/res/values/strings.xml`
   - Hindi: `app/src/main/res/values-hi/strings.xml`
   - Gujarati: `app/src/main/res/values-gu/strings.xml`
4. **Prefer `UiText.resource`**: For ViewModel / state-facing text, prefer `UiText.resource(R.string.some_key)` over `UiText.dynamic("...")` so copy remains localizable.
5. **Design-side obligation**: UI and design implementation must never ship English-only literals. Screens, dialogs, snackbars, empty/error/loading messages, button labels, and content descriptions must all resolve through string resources for English, Hindi, and Gujarati.
6. **Runtime language selection**: Persist the user language with `LanguagePreferences` / `AppLocaleController` (`core.locale`). Apply globally via `LocaleManager` in `Application` / `MainActivity` (`attachBaseContext`, `onConfigurationChanged`, and Compose `LocalConfiguration`). Do not hardcode locale switching inside individual screens beyond dispatching selection events.

### Usage Pattern:

```kotlin
// strings.xml (values, values-hi, values-gu) must all define `feature_loading_message`
Text(
    text = stringResource(R.string.feature_loading_message),
    style = MaterialTheme.typography.bodyMedium,
)

// ViewModel / UiState
setState {
    copy(error = UiText.resource(R.string.feature_load_error))
}
```
