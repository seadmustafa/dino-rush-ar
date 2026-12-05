# Changelog

All notable changes to this project are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added
- **iPhone and iPad support via AR Quick Look:** three USDZ files (XL 5 m, Indoor 1.6 m, Toy 30 cm) that open in iOS's built-in AR viewer with no app to install.
- `tools/quicklook`: GLB to USDZ converter (three.js `USDZExporter` in headless Chromium) with a 50 % mesh simplification for faster iPhone downloads.
- `tools/quicklook/validate.py`: Pixar USD checks for USDZ packaging, Y-up metres, height and grounding.
- New **iOS AR Quick Look** GitHub workflow that publishes `ios-vX.Y.Z-build.N` releases without replacing the APK as the latest release.

## [1.0.0] - 2026-12-05

### Added
- Welcome screen with two start modes: **Scan a poster** and **Place on floor**.
- Poster tracking with ARCore Augmented Images (A4, 21 cm wide). Wall posters spawn the dinosaur on the floor in front.
- Floor placement with a live preview at the screen-centre ground hit and the plane overlay shown only while placing.
- Three sizes: **XL** (5 m), **Indoor** (1.6 m) and **Toy** (30 cm), with animated transitions.
- Burst-out reveal: haptic rumble, ease-out-back pop with shake, then a roar.
- Live controls: **Path** (tap to queue run targets), **Run** (lap), **Roar** and **Size**, plus a **Stop** action.
- Procedural animation for the static GLB: hop-run gait, lean, smooth turning and breathing idle.
- Footstep sounds and haptics on every landing, scaled by distance and size.
- Realism: Environmental HDR lighting, real-time Filament shadows and depth occlusion on supported devices.
- Photo capture via `PixelCopy`, saved to *Pictures/DinoRush*, with a share sheet. The AR session is kept alive underneath.
- GitHub Actions workflow that builds the APK and publishes a GitHub Release on every push to `main`.

### Changed
- 3D model optimized from about 500k to 150k triangles (26 MB to 16 MB) with no visible change to the silhouette.

[1.0.0]: https://github.com/seadmustafa/dino-rush-ar/releases
