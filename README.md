# BaranWods Desktop

A Windows-inspired Android home launcher with an app desktop, taskbar, Start panel, app search, and an in-app file browser for folders selected by the user.

## Features
- Set BaranWods Desktop as the Android Home app.
- Discover and launch installed apps.
- Desktop grid of app shortcuts.
- Start panel with live app filtering.
- Taskbar shortcuts for Start, Files, Apps, and Android Settings.
- Select a folder through Android's Storage Access Framework.
- Browse the selected folder and its subfolders inside BaranWods.
- Open files using compatible Android apps.
- No root access, hidden collection, or background file scanning.

## Install and use
1. Open the successful GitHub Actions run for the `desktop-launcher-v1` branch.
2. Download the `BaranWods-Desktop-signed-sideload-apk` artifact and extract `app-release.apk`.
3. Install the APK on Android 8.0 (API 26) or newer.
4. Press the Android Home button and select **BaranWods Desktop**.
5. Choose **Always** if you want it to become your default home launcher.
6. Tap **Files** and select a folder when Android asks for permission.

To change the default launcher later, open Android Settings and find the **Default apps / Home app** setting. The exact menu name varies by device.

The debug build uses the separate package ID `com.baranwods.desktop.debug`; the sideload APK uses `com.baranwods.desktop`.

## Build and verification
GitHub Actions builds the debug and signed sideload variants. It runs instrumentation smoke tests, then installs and launches the sideload APK on Android 8 (API 26) and Android 15 (API 35). The tested sideload APK is uploaded as `BaranWods-Desktop-signed-sideload-apk`.

The sideload APK uses the repository's cached Android development signing key so later builds can update the same installation. This is a local testing/sideloading signature, **not a Play Store production signing key**.

## Compatibility
- Android 8.0 (API 26) and newer.
- The launcher runs Android apps normally; it does not convert the operating system into Windows.
