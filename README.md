# VISION X MR — original Android Mixed Reality starter

This is a newly authored native Android app, not a copy of SK Vision.

## Included in this build
- Native Android CameraX live camera passthrough (permission-gated).
- Front/back camera switching and torch control (when supported).
- Compose spatial-style HUD, app dock, app launcher and control panel.
- Movable floating app panels.
- Immersive-style full-screen presentation mode.
- GitHub Actions workflow to build a debug APK.

## Build APK from GitHub using a phone
1. Create a repository, e.g. `VISION-X-MR`.
2. Upload the contents of this folder, preserving `.github/workflows/android.yml`.
3. Open repository → Actions → Build VISION X MR APK → Run workflow.
4. Open the completed run → Artifacts → download `VISION-X-MR-debug-apk`.
5. Extract the artifact ZIP and install `app-debug.apk`.

## Current limitations — transparent status
This is a functional first native MR foundation, not a complete Vision Pro equivalent.
The floating panels are in-app overlays, not anchored 3D panels in physical space.
Hand tracking/gesture recognition, true AR plane tracking, spatial anchors, working YouTube/browser/media integrations and voice command engine are not implemented in this build. They require separate modules and testing on the target phone.
The camera preview requires camera permission and a working camera. Flash is available only on supported rear cameras.
