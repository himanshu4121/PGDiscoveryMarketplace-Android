# Shared Preferences Management Rule

## Purpose

This skill defines the mandatory project-wide rule for storing and retrieving
small persistent preference data in the PG Discovery Marketplace Android application.

## Mandatory Rule

All preference-based persistent data MUST be accessed through the project's
centralized `SharedPrefsManager`:

`app/src/main/java/com/creative/enterprise/app/core/sharedprefs/SharedPrefsManager.kt`

Package: `com.pgdiscovery.marketplace.core.sharedprefs`

The centralized preference manager is the single source of truth for
SharedPreferences access.

## What Must Use SharedPrefsManager

Use the centralized preference manager for small persistent values such as:

- Auth / session tokens and related session flags
- User identifiers and profile preference flags
- Language / locale selection
- Simple feature flags and onboarding / first-launch markers
- Last-selected filters, tabs, or lightweight UI preferences
- Any other small key-value preference that would otherwise use SharedPreferences

## What Must NOT Be Done

Do NOT call SharedPreferences APIs directly from screens, ViewModels,
repositories, use-cases, or feature modules:

```kotlin
// BAD
context.getSharedPreferences(...)
PreferenceManager.getDefaultSharedPreferences(context)
context.getSharedPreferences("my_feature_prefs", Context.MODE_PRIVATE)
```

Do NOT create a new SharedPreferences helper, wrapper, or feature-local
prefs class when `SharedPrefsManager` can store the value.

Do NOT bypass encryption / init by reading or writing the underlying
`SharedPreferences` file outside `SharedPrefsManager` APIs.

## Allowed Pattern

```kotlin
// GOOD — always go through SharedPrefsManager
SharedPrefsManager.setStr(key, value)
SharedPrefsManager.getStr(key)

SharedPrefsManager.setInt(key, value)
SharedPrefsManager.getInt(key)

SharedPrefsManager.setBool(key, value)
SharedPrefsManager.getBool(key)
```

Ensure `SharedPrefsManager.init(context)` has already been called at app
startup before any read/write (see `PGDiscoveryMarketplace`).

## When Not To Use SharedPrefsManager

Do not use SharedPreferences / `SharedPrefsManager` for:

- Large datasets, lists, or caches that belong in a database / DataStore / files
- Sensitive secrets that require a dedicated secure vault beyond app prefs
  (unless the project already stores that class of value via `SharedPrefsManager`)

If a new preference key is needed, add it via `SharedPrefsManager` (and
central key constants where the project already defines them) rather than
introducing a parallel prefs store.
