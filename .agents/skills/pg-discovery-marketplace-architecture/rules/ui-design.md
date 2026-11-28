# UI Design System (`ComposeBaseTheme`)

### Core Rules:
1. **Root Wrapping**: Always wrap screens and previews in `ComposeBaseTheme`.
2. **Colors**: Always use `MaterialTheme.colorScheme.*` (e.g. `primary`, `background`, `surface`, `error`, `onPrimary`, `onSurface`, `surfaceContainerLowest`). Do **not** hardcode hex colors (`Color(0xFF...)`).
3. **Spacing**: Use `MaterialTheme.spacing` (from `LocalAppSpacing`) for margins, paddings, and arrangements:
   - `spacing.xxs` (2.dp)
   - `spacing.xs` (4.dp)
   - `spacing.sm` (8.dp)
   - `spacing.md` (16.dp)
   - `spacing.lg` (24.dp)
   - `spacing.xl` (32.dp)
   - `spacing.xxl` (48.dp)
4. **Shapes**: Use `MaterialTheme.shapes.*` or `AppShapes`.
5. **No Hardcoded Strings**: Do **not** hardcode user-facing text in UI. Every string must live in `strings.xml` for **English** (`values`), **Hindi** (`values-hi`), and **Gujarati** (`values-gu`). Use `stringResource(R.string.*)` / `UiText.resource(...)`. See [localization.md](localization.md).
6. **Text / Typography in UI**: When handling `Text` / Text composables, follow the project's centralized typography rules. Text should use the appropriate `MaterialTheme.typography` style instead of defining typography directly in the screen. Handle font padding consistently across text components. Use `includeFontPadding = false` where the project's design system requires it. Do **not** define random text properties directly in individual screens when they can be handled through the centralized design system. See [typography.md](typography.md).
7. **Component Reuse**: Before creating any new UI component, first check the existing project components.
   - If a suitable component already exists: **Reuse it.** Do **not** create another duplicate component.
   - If no suitable component exists: Create a new **reusable** component instead of a screen-specific implementation. Place it according to the existing project structure. Make it reusable so the same component can be used by other screens/features in the future.
8. **Bottom Sheets**: Always use `AppModalBottomSheet` for modal bottom sheets. See [bottom-sheet.md](bottom-sheet.md).

### Spacing Usage Pattern:

```kotlin
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing

Modifier
    .padding(horizontal = MaterialTheme.spacing.md, vertical = MaterialTheme.spacing.sm)
```
