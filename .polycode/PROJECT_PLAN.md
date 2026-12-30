# BaranWods Desktop — Project Plan

## Goal
Build a Windows-inspired Android launcher APK with app discovery/launch, a Start panel, taskbar, and user-mediated in-app file browsing.

## Acceptance criteria
- [x] Repository inspected; confirmed empty public repository and write access.
- [x] Android project compiles to a debug APK.
- [x] Launcher activity includes Android HOME and DEFAULT intent categories.
- [x] Installed launchable apps are discovered and can be launched.
- [x] Start panel filters apps.
- [x] Folder access is requested through Android's system document picker.
- [x] Selected folders and subfolders can be browsed in the in-app file browser.
- [x] Files can be handed to compatible Android apps for opening.
- [x] APK artifact uploaded by GitHub Actions and archive contents inspected.
- [ ] Real-device default-launcher and document-picker smoke test.

## Design
Native Kotlin Activity and platform widgets, with AndroidX DocumentFile for user-granted Storage Access Framework trees. The launcher does not request broad storage permissions or silently scan storage. This is a desktop-style Android launcher, not a Windows OS replacement.

## Implementation stages
1. [x] Initialize empty repository and Gradle Android project.
2. [x] Implement desktop, app grid, Start/search panel and taskbar.
3. [x] Implement user-selected folder browsing and file opening.
4. [x] Add least-privilege GitHub Actions APK build workflow.
5. [x] Build APK, fix compile failure, rebuild, inspect and retrieve artifact.

## Verification
- GitHub Actions run 52673015941: passed; source download, Java/Gradle setup, Kotlin/Android build, APK existence check and artifact upload all succeeded.
- Artifact: BaranWods-Desktop-debug-apk; APK size 838192 bytes. ZIP integrity and APK archive contents (AndroidManifest.xml and DEX files) inspected.
- Real-device default-launcher and document-picker smoke test: not run in cloud CI.

## Known limitations
- Android applications remain Android apps; this version does not provide free-floating resizable windows for every app.
- Folder access is limited to the folder the user selects through Android's picker.
- Debug APK is not a Play Store release build.
