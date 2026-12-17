# DualView

A free native Android utility for selecting two installed apps and requesting Android split-screen launch.

## Build
GitHub Actions builds a debug APK whenever code is pushed to main, or when the workflow is manually run.

1. Open the Actions tab.
2. Select Build DualView APK.
3. Wait for the workflow to finish.
4. Download the DualView-debug-apk artifact from the completed run.

## Install
Download and extract the artifact, then install app-debug.apk on an Android device. You may need to allow installation from your browser or file manager.

## Compatibility
- Minimum Android version: Android 7.0 (API 24).
- Android decides whether split-screen is available and whether an app supports multi-window.
- DualView requests adjacent-task launch. Some manufacturers and Android versions may ignore this request; use the system Recents screen to enter split-screen manually when needed.
- DualView does not bypass Android security restrictions or force unsupported apps into multi-window.

## Privacy
No account, backend, analytics or network permission is required. The app queries installed launchable apps so the user can choose which apps to open.
