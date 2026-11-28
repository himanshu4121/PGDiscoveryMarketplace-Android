# Foldable & Adaptive Device Support

### Core Rules:
1. **Single Responsive Hierarchy**: Do **not** write dual composables (e.g. `PhoneScreen()` vs `FoldableScreen()`). The same composable must adapt smoothly.
2. **Avoid Fixed Widths**: Avoid `Modifier.width(360.dp)` or rigid absolute coordinates that break when unfolded or rotated.
3. **Use Adaptive Primitives**:
   - `PortraitContainer`: For portrait-first flows (login, forms, profile). On phones it is full width; on foldables/tablets, it automatically constrains width to `580.dp` and centers content.
   - `ResponsiveContainer(mode = ContainerWidthMode.GridBounded)`: For lists, catalogs, and dashboards. Constrains max width to `840.dp` on Medium and `1200.dp` on Expanded screens.
   - `AdaptiveRowColumn`: Automatically renders as a `Row` on wide displays (unfolded foldables/tablets) and stacks into a `Column` on compact phones.
   - `Modifier.adaptiveComponentWidth()`: Stretches buttons/cards to full width on compact phones, but caps width (default `380.dp`) when unfolded.
   - `LocalWindowSizeInfo.current`: Read `windowSizeInfo.isFoldableOrTablet`, `windowSizeInfo.isCompactWidth`, and `widthSizeClass` when conditional behavior is required.
