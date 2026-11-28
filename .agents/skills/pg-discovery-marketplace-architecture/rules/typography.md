# Centralized Typography

### Core Rules:
1. **Zero Hardcoded `sp`**: Never specify `fontSize = 14.sp` or inline typography parameters directly in screens.
2. **Use MaterialTheme Typography**: Always assign `style = MaterialTheme.typography.<style>`.
3. **Automatic Adaptive Typography**: `ComposeBaseTheme` automatically switches between standard phone typography (`AppTypography`) and foldable/tablet typography (`FoldableExpandedTypography`). Relying on `MaterialTheme.typography` guarantees that text scales smoothly without any manual adjustments.
4. **Text Composables**: When handling `Text` / Text composables, follow the project's centralized typography rules. Text should use the appropriate `MaterialTheme.typography` style instead of defining typography directly in the screen.
5. **Consistent Font Padding**: Handle font padding consistently across text components. Use `includeFontPadding = false` where the project's design system requires it.
6. **No Random Text Properties**: Do **not** define random text properties directly in individual screens when they can be handled through the centralized design system.

### Typography Reference:

| Token | Typical Usage |
| :--- | :--- |
| `MaterialTheme.typography.displayLarge/Medium/Small` | Hero banners, splash screens, massive numeric callouts |
| `MaterialTheme.typography.headlineLarge/Medium/Small`| Screen titles, major section headers |
| `MaterialTheme.typography.titleLarge/Medium/Small`   | Card headings, app bar titles, dialog titles |
| `MaterialTheme.typography.bodyLarge/Medium/Small`     | Primary content, descriptions, body text |
| `MaterialTheme.typography.labelLarge/Medium/Small`    | Button labels, chip text, badges, captions |
