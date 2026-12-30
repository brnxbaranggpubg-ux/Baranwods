# BaranWods Desktop

A Windows-inspired Android home launcher with an app desktop, taskbar, Start panel, app search, and Android document picker integration.

## Features
- Set BaranWods Desktop as the Android Home app.
- Discover and launch installed apps.
- Start panel with live app filtering.
- Desktop-style taskbar and pinned app shortcuts.
- Open Android's Storage Access Framework picker for user-approved file and folder access.
- No root access, hidden collection, or background file scanning.

## Build
GitHub Actions builds a debug APK on pushes to `main` and manual workflow dispatch.

The APK is uploaded as the `BaranWods-Desktop-debug-apk` workflow artifact.

## Compatibility
- Android 8.0 (API 26) and newer.
- Debug build; not signed for Play Store release.
