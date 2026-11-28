---
name: pg-discovery-marketplace-architecture
description: >-
  Use this skill whenever creating, updating, or reviewing screens, ViewModels, API integrations,
  or UI components in PGDiscoveryMarketplace. Enforces BaseViewModel API conventions, `/api/v1` base path,
  shared `ApiResponse<T>` envelope, ComposeBaseTheme design tokens, centralized typography,
  foldable/responsive layout guidelines, mandatory Compose Previews, mandatory screen skeleton/shimmer
  loading via SkeletonBox, SharedPrefsManager-only preference access, direct-to-S3 uploads,
  presigned URLs, CloudFront media, PDF reports/receipts/exports via `POST /api/v1/reports/pdf`
  (system Downloads, Snackbar Open, WhatsApp on the same file),
  and no hardcoded strings (English, Hindi, Gujarati string resources).
---

# PGDiscoveryMarketplace Architecture & UI Skill

This skill guides the implementation and refactoring of features, screens, ViewModels, and UI components in `PGDiscoveryMarketplace`, ensuring adherence to the project's MVI architecture, centralized design system, typography standards, foldable device support, comprehensive Compose Previews, localized string resources for English, Hindi, and Gujarati, direct-to-S3 storage uploads, and unified PDF report/receipt downloads (system Downloads, Snackbar Open, WhatsApp on the same file).

## Rules

- [Architecture](rules/architecture.md) — Project Architecture Map
- [API Calls](rules/api.md) — API and BaseViewModel API-call rules
- [UI Design System](rules/ui-design.md) — ComposeBaseTheme, colors, spacing, shapes, Text, component reuse
- [UI Validation](rules/ui-validation.md) — Input fields, validation errors, and validation state
- [Localization](rules/localization.md) — No hardcoded strings; English, Hindi, and Gujarati `strings.xml`
- [Typography](rules/typography.md) — Typography rules and typography reference
- [Adaptive Layout](rules/adaptive-layout.md) — Foldable and adaptive layout rules
- [Compose Previews](rules/compose-preview.md) — Preview rules and preview requirements
- [Bottom Sheet](rules/bottom-sheet.md) — Reuse `AppModalBottomSheet`; no per-screen ModalBottomSheet styling
- [Screen Skeleton / Shimmer](rules/screen-skeleton.md) — Every new screen must ship a `SkeletonBox` loading state
- [Shared Preferences](rules/shared-prefs.md) — All prefs go through `SharedPrefsManager` only
- [Direct-to-S3 Storage & Uploads](rules/storage-uploads.md) — Direct-to-S3 uploads, presigned URLs, timing rules, and CloudFront media
- [PDF Reports, Receipts & Exports](rules/reports-pdf.md) — Unified `reports/pdf` downloads, binary response handling, system Downloads save, Snackbar **Open**, WhatsApp on the same file; **read before any report/receipt/export work**
- [Gradle Commands](rules/gradle.md) — No automatic post-task builds; flavor-specific commands only
- [Git Status and Diff](rules/git.md) — No default git status/diff inspections; explicit request only
- [Pre-Implementation Checklist](rules/checklist.md) — Verification checklist before committing changes

