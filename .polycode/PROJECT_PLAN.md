# BaranWods Desktop — Project Plan

## Goal
Build a Windows-inspired Android launcher APK with app discovery/launch, a Start panel, desktop shortcuts, taskbar, and user-mediated document access.

## Acceptance criteria
- [x] Repository inspected; confirmed empty public repository and write access.
- [x] Android project compiles to a debug APK.
- [x] Launcher activity includes Android HOME and DEFAULT intent categories.
- [x] Installed launchable apps are discovered and can be launched by the implementation.
- [x] Start panel filters apps.
- [x] Folder access is requested through Android's system document picker.
- [x] APK artifact uploaded by GitHub Actions and archive contents inspected.
- [ ] Real-device default-launcher and document-picker smoke test.

## Design
Native Kotlin Activity and platform widgets; no third-party UI dependencies. Android Storage Access Framework is used so the user explicitly chooses folders and Android controls access. This is a launcher, not a Windows OS replacement.

## Implementation stages
1. [x] Initialize empty repository and Gradle Android project.
2. [x] Implement desktop, app grid, Start/search panel, taskbar and folder picker.
3. [x] Add least-privilege GitHub Actions APK build workflow.
4. [x] Build APK, recover checkout issue, inspect and retrieve artifact.

## Verification
- GitHub Actions run 52672046188: passed; build, APK existence check and artifact upload all succeeded.
- Artifact: BaranWods-Desktop-debug-apk, 827045-byte APK inside ZIP; APK archive inspected and contains AndroidManifest.xml and DEX files.
- Real-device default-launcher and document-picker smoke test: not run in cloud CI.

## Known limitations
- Android applications remain Android apps; desktop-style windows do not make every app resizable.
- Folder access is user-granted through Android's picker; the app does not silently scan storage.
- Debug APK is not a Play Store release build.
