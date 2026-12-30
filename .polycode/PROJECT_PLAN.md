# BaranWods Desktop — Project Plan

## Goal
Build a Windows-inspired Android launcher APK with app discovery/launch, a Start panel, desktop shortcuts, taskbar, and user-mediated document access.

## Acceptance criteria
- [x] Repository inspected; confirmed empty public repository and write access.
- [ ] Android project compiles to a debug APK.
- [ ] Launcher activity is discoverable as Android Home app.
- [ ] Installed launchable apps appear and can be opened.
- [ ] Start panel filters apps.
- [ ] Folder access is requested through Android's system document picker.
- [ ] APK artifact is uploaded by GitHub Actions and inspected.

## Design
Native Kotlin Activity and platform widgets; no third-party UI dependencies. Android Storage Access Framework is used so the user explicitly chooses folders and Android controls access. This is a launcher, not a Windows OS replacement.

## Implementation stages
1. [x] Initialize empty repository and Gradle Android project.
2. [x] Implement desktop, app grid, Start/search panel, taskbar and folder picker.
3. [x] Add least-privilege GitHub Actions APK build workflow.
4. [ ] Run CI, diagnose failures, inspect and deliver APK.

## Verification
- GitHub Actions build: pending.
- APK archive/manifest inspection: pending.
- Real-device default-launcher and document-picker smoke test: not run in cloud CI.

## Known limitations
- Android applications remain Android apps; desktop-style windows do not make every app resizable.
- Folder access is user-granted through Android's picker; the app does not silently scan storage.
- Debug APK is not a Play Store release build.
