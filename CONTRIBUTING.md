# Contributing to Dino Rush AR

Thanks for helping make the dinosaur more real! 🦖

## Ground rules
- Be kind and constructive.
- One topic per issue or pull request.
- Test on a **real ARCore device** before opening a PR; emulators can't run AR.

## Reporting a bug
Open a [bug report](https://github.com/seadmustafa/dino-rush-ar/issues/new?template=bug_report.yml) and include:
- the phone model and Android version
- the start mode (poster or floor) and size
- steps to reproduce, plus a screenshot or screen recording if possible

## Development setup
| Tool | Version |
|---|---|
| JDK | 17 |
| Android SDK | Platform 34, Build-Tools 34 |
| Gradle | 8.9 |
| Android Studio | Koala (2024.1) or newer (optional) |

```bash
git clone https://github.com/seadmustafa/dino-rush-ar.git
cd dino-rush-ar
gradle :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Web AR (`web/`)
```bash
cd web && npm ci && npx playwright install chromium
npm run build && npm test     # must pass before a PR
```
Test on a real phone over HTTPS (GitHub Pages or an HTTPS tunnel). Phones block the camera on plain `http://`.

## Code style
- Kotlin [official code style](https://kotlinlang.org/docs/coding-conventions.html) (`kotlin.code.style=official`).
- UI in Jetpack Compose; keep per-frame AR state out of Compose state to avoid recomposing every frame (see `FrameState` in `ArScreen.kt`).
- Colors and icons come from `Theme.kt`; don't hard-code new colors in screens.
- Keep `DinoController` free of Android UI code so the animation stays easy to reason about.

## Pull requests
1. Branch from `main`: `feature/<short-name>` or `fix/<short-name>`.
2. Use clear commits, e.g. `feat: footprint decals on landing`, `fix: poster spawn height on stairs`.
3. Make sure the **Build APK** check is green.
4. Fill in the PR template, with before/after screenshots for any visual change.
5. Add an entry under *Unreleased* in [CHANGELOG.md](CHANGELOG.md).

## 3D assets
- Format: glTF 2.0 binary (`.glb`) with PBR materials.
- Budget: **≤ 150k triangles** and **≤ 2048 px** textures.
- Orientation: feet at `y = 0`, facing **−Z**. Otherwise update `DinoController.MODEL_HEIGHT` and the heading math.
- Only add assets whose license allows redistribution.
- Changing `dino.glb` triggers **all three** pipelines: the APK, the iPhone USDZ files and the web AR site. Check `python tools/quicklook/validate.py` passes locally.
