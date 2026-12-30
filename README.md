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
1. Install the debug APK from the GitHub Actions artifact.
2. Press the Android Home button and select **BaranWods Desktop**.
3. Choose **Always** if you want it to become your default home launcher.
4. Tap **Files** and select a folder when Android asks for permission.
5. The selected folder can then be browsed from the Files taskbar shortcut.

To change the default launcher later, open Android Settings and find the **Default apps / Home app** setting. The exact menu name varies by device.

## Build
GitHub Actions builds a debug APK on pushes to `main` and `desktop-launcher-v1`, pull requests to `main`, and manual workflow dispatch.

The APK is uploaded as the `BaranWods-Desktop-debug-apk` workflow artifact.

## Compatibility
- Android 8.0 (API 26) and newer.
- Debug build; not signed for Play Store release.
- Android apps continue to run as Android apps; this launcher does not convert the operating system into Windows.
