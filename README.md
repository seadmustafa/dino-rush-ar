# Dino Rush AR (Android)

Scan the Dino Rush poster (or tap the floor) and a T-Rex bursts out of the ground, then runs, hops and roars around you.

- Kotlin + Jetpack Compose UI (matches the design canvas mockups)
- ARCore via SceneView 2.2.1 (Google Filament renderer)
- Realism: Environmental HDR light estimation, real-time shadows, depth occlusion (on depth-capable phones)
- Procedural animation: reveal burst with camera-shake wobble, hop-run gait, breathing idle, roar head-lift
- Sound + haptics: synced footstep thumps, roar, reveal rumble
- Photo capture to Pictures/DinoRush + share sheet

## Get the APK without installing anything
1. Create a new GitHub repository and upload everything in this folder (including `.github/`).
2. GitHub Actions builds it automatically (Actions tab, about 5–8 minutes).
3. Open the repo's **Releases** page on your phone and download `DinoRushAR.apk`.
4. Allow "Install unknown apps" for your browser when Android asks.

Requirements: an ARCore-supported Android phone (Android 10+). Google Play Services for AR installs automatically on first launch.

`poster.jpg` is the scan target: print it on A4 or open it on another screen.
