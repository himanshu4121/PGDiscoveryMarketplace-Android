# Screen Skeleton / Shimmer Rule

## Purpose

This skill defines the mandatory loading-state UI pattern for every new
screen in the PG Discovery Marketplace Android application.

## Mandatory Rule

EVERY NEW SCREEN MUST HAVE A SKELETON LOADING UI.

Whenever an AI agent creates a new screen, it MUST also create the
corresponding shimmer/skeleton state for that screen.

The skeleton MUST use the project's centralized skeleton component:

`SkeletonBox`

Package: `com.pgdiscovery.marketplace.core.baseshimmer`  
File: `app/src/main/java/com/creative/enterprise/app/core/baseshimmer/AppSkeletonView.kt`

Use the exact existing implementation and package from the project.

Do NOT create a new shimmer implementation for individual screens.

## Mandatory Screen States

Every data-driven screen should account for at least:

1. Loading
2. Content
3. Empty (Optional)
4. Error

The loading state MUST use the centralized skeleton component.

Example conceptual structure:

```kotlin
when (state.contentState) {
    LceState.Loading -> {
        ScreenSkeleton()
    }

    is LceState.Success -> {
        ScreenContent(...)
    }

    is LceState.Error -> {
        AppErrorView(...)
    }
}
```

## Skeleton Composition Rules

1. Build a screen-specific skeleton composable (e.g. `CustomersScreenSkeleton`) that mirrors the real content layout using `SkeletonBox` placeholders.
2. Compose skeletons from `SkeletonBox` only — do not invent per-screen shimmer modifiers, custom brush animations, or alternate skeleton libraries.
3. Include a Loading preview that renders the skeleton state (via `@AppScreenPreviews` + `AppBasePreview`).
4. Prefer skeleton placeholders over a generic spinner/`CircularProgressIndicator` for full-screen data loading.

## Anti-Patterns

```kotlin
// BAD — ad-hoc shimmer / spinner instead of SkeletonBox
CircularProgressIndicator()
Box(Modifier.background(...).shimmerEffect()) // custom per-screen shimmer

// GOOD — centralized SkeletonBox
SkeletonBox(modifier = Modifier.fillMaxWidth(), height = MaterialTheme.spacing.xl)
```
