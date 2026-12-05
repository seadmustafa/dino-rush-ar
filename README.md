<div align="center">

<img src="docs/banner.png" alt="Dino Rush AR: a T-Rex bursts out of your floor, then runs, hops and roars around you" width="100%">

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![ARCore](https://img.shields.io/badge/ARCore-Google-34A853?logo=google&logoColor=white)](https://developers.google.com/ar)
[![SceneView](https://img.shields.io/badge/SceneView-2.2.1-0E1210)](https://github.com/SceneView/sceneview-android)
[![Filament](https://img.shields.io/badge/Renderer-Filament%20PBR-FF5A3C)](https://github.com/google/filament)
[![Android](https://img.shields.io/badge/Android-10%2B%20(API%2029)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-8.9%20·%20AGP%208.5-02303A?logo=gradle&logoColor=white)](https://gradle.org)
[![iOS AR Quick Look](https://img.shields.io/badge/iOS-AR%20Quick%20Look%20·%20USDZ-000000?logo=apple&logoColor=white)](#-open-on-iphone-ar-quick-look)
[![three.js](https://img.shields.io/badge/three.js-r170-049EF4?logo=threedotjs&logoColor=white)](https://threejs.org)
[![8th Wall](https://img.shields.io/badge/Web%20AR-8th%20Wall%20engine-C6F24E)](https://8thwall.org)
[![Play in browser](https://img.shields.io/badge/▶%20Play-in%20your%20browser-FF5A3C)](https://seadmustafa.github.io/dino-rush-ar/)

[![Build APK](https://github.com/seadmustafa/dino-rush-ar/actions/workflows/build-apk.yml/badge.svg)](https://github.com/seadmustafa/dino-rush-ar/actions/workflows/build-apk.yml)
[![iOS AR Quick Look](https://github.com/seadmustafa/dino-rush-ar/actions/workflows/ios-quicklook.yml/badge.svg)](https://github.com/seadmustafa/dino-rush-ar/actions/workflows/ios-quicklook.yml)
[![Web AR](https://github.com/seadmustafa/dino-rush-ar/actions/workflows/web-ar.yml/badge.svg)](https://github.com/seadmustafa/dino-rush-ar/actions/workflows/web-ar.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-C6F24E)](LICENSE)

**Scan a poster or point at the floor, and a T‑Rex bursts out of the ground, then runs, hops and roars around you in augmented reality.**

[**▶ Play in your browser**](https://seadmustafa.github.io/dino-rush-ar/) · [**🤖 Android APK**](https://github.com/seadmustafa/dino-rush-ar/releases/latest) · [**🍏 iPhone (AR Quick Look)**](https://github.com/seadmustafa/dino-rush-ar/releases?q=ios&expanded=true) · [Install guide](#-install-on-android) · [How it works](#-how-it-works) · [Changelog](CHANGELOG.md)

<img src="docs/screenshots/flow.png" alt="The six screens of Dino Rush AR: welcome, scan poster, place on floor, reveal, live AR and share" width="100%">

</div>

---

## Contents

- [Platforms](#-platforms)
- [Features](#-features)
- [Screens](#-screens)
- [Technologies used](#-technologies-used)
- [Requirements](#-requirements)
- [Install on Android](#-install-on-android)
- [Play in your browser (iPhone + Android)](#-play-in-your-browser-iphone--android)
- [Open on iPhone (AR Quick Look)](#-open-on-iphone-ar-quick-look)
- [How to play](#-how-to-play)
- [Build from source](#-build-from-source)
- [How it works](#-how-it-works)
- [Project structure](#-project-structure)
- [Troubleshooting](#-troubleshooting)
- [Roadmap](#-roadmap)
- [Contributing](#-contributing)
- [Credits and license](#-credits-and-license)

---

## 📦 Platforms

| | 🌐 **Web AR game** | 🤖 **Android app** | 🍏 **iPhone / iPad: AR Quick Look** |
|---|:---:|:---:|:---:|
| How you get it | Open **[the link](https://seadmustafa.github.io/dino-rush-ar/)** | APK from [Releases](https://github.com/seadmustafa/dino-rush-ar/releases/latest) | `.usdz` files from [iOS releases](https://github.com/seadmustafa/dino-rush-ar/releases?q=ios&expanded=true) |
| Works on | iPhone (Safari) + Android (Chrome) | Android (ARCore phones) | iPhone / iPad |
| Install needed | **None** | Sideload APK | **None** |
| Burst-out reveal, running path, roar | ✅ | ✅ | — |
| Dinosaur sizes | XL · Indoor · Toy (switch live) | XL · Indoor · Toy (switch live) | One file per size + pinch |
| Poster scanning | — | ✅ | — |
| Shadows · room lighting | ✅ soft shadow · brightness match | ✅ real-time · HDR | ✅ |
| People occlusion | — | ✅ depth-capable phones | ✅ A12 chip or newer |
| Photo / video | Photo + share | Photo + share | Photo **and video** (built in) |
| Realism | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐ (model only) |
| Built by | [`web-ar.yml`](.github/workflows/web-ar.yml) | [`build-apk.yml`](.github/workflows/build-apk.yml) | [`ios-quicklook.yml`](.github/workflows/ios-quicklook.yml) |

---

## ✨ Features

| | |
|---|---|
| **Two ways to start** | Scan the Dino Rush poster (image tracking) or place the dinosaur on any floor (plane detection). |
| **Burst-out reveal** | Phone rumble, then the dinosaur pops out of the ground with an overshoot, a shake and a roar. |
| **Three sizes** | **XL** (5 m tall), **Indoor** (1.6 m) and **Toy** (30 cm). You can switch at any time with a smooth transition. |
| **Run anywhere** | Tap points on the ground and it runs to each one with a hopping gait, or press **Run** for a lap around you. |
| **Feels physical** | Footstep thumps and haptics timed to each landing, louder when it's closer. Roar lifts its head. |
| **Looks grounded** | Real-time shadows, room-matched HDR lighting, and depth occlusion so real objects and people can hide it. |
| **Photo + share** | Captures a clean shot without the UI, saves it to *Photos › DinoRush* and opens the share menu. |

---

## 📱 Screens

> These are the design mockups the app's UI is built from (made in the Design canvas before coding).
> Real device screenshots will be added in [`docs/screenshots/device/`](docs/screenshots) after on-device testing.

| 1 · Welcome | 2 · Scan poster | 3 · Place on floor |
|:---:|:---:|:---:|
| <img src="docs/screenshots/1-welcome.png" width="240" alt="Welcome screen with mode choice and Start AR button"> | <img src="docs/screenshots/2-scan-poster.png" width="240" alt="Scanning frame over the Dino Rush poster"> | <img src="docs/screenshots/3-place-on-floor.png" width="240" alt="Ground reticle, size picker and Place button"> |
| Pick **Scan a poster** or **Place on floor**, then **Start AR**. | Fit the poster in the frame; it's detected automatically. | Choose Real / Indoor / Toy, aim the ring, tap **Place T‑Rex here**. |

| 4 · Reveal | 5 · Live AR | 6 · Share |
|:---:|:---:|:---:|
| <img src="docs/screenshots/4-reveal.png" width="240" alt="Dinosaur bursting out of cracked ground"> | <img src="docs/screenshots/5-live-ar.png" width="240" alt="Dinosaur running along a drawn path with Roar, Path, Size and Run controls"> | <img src="docs/screenshots/6-share.png" width="240" alt="Captured result with Save and Share buttons"> |
| Rumble, burst-out, roar. **Skip** jumps ahead. | Roar · Path · Size · Run, shutter and haptics toggle. | Share the shot or go straight back to the same dinosaur. |

> ℹ️ The mockups show video recording; **version 1.0 captures photos**. Video is on the [roadmap](#-roadmap).

---

## 🧰 Technologies used

| Layer | Technology | Why |
|---|---|---|
| Language | **Kotlin 2.0.20** | Modern, null-safe Android language |
| UI | **Jetpack Compose + Material 3** | Declarative UI for the overlays, sheets and controls |
| AR tracking | **Google ARCore** | Motion tracking, plane detection, augmented images, depth, light estimation |
| 3D engine | **SceneView 2.2.1** (`arsceneview`) | Compose-friendly AR scene on top of ARCore |
| Renderer | **Google Filament** | Physically based rendering, shadows, glTF 2.0 loading |
| 3D asset | **glTF 2.0 / GLB** | PBR model with base color, normal and metallic-roughness maps |
| Audio and haptics | `SoundPool`, `VibrationEffect` | Low-latency roar/footsteps and waveform vibration |
| Capture | `PixelCopy` + `MediaStore` | Grabs the rendered AR frame and saves it to the gallery |
| Build | **Gradle 8.9**, Android Gradle Plugin 8.5.2, JDK 17 | |
| CI/CD | **GitHub Actions** | Builds the APK on every push and publishes it as a GitHub Release |
| Asset pipeline | `gltf-transform` (weld + simplify) | Cut the model from 500k to 150k triangles (26 MB to 16 MB) |
| iOS export | **three.js `USDZExporter`** in headless **Chromium** (Playwright) | Converts the same GLB into Apple USDZ files for AR Quick Look |
| iOS validation | **Pixar USD** (`usd-core`) | Checks packaging rules, real-world scale and grounding before publishing |
| Web AR tracking | **8th Wall engine** (self-hosted binary, SLAM) | World tracking in iPhone Safari, which has no WebXR |
| Web 3D | **three.js r170** + `GLTFLoader` + Meshopt + `RoomEnvironment` | PBR rendering, soft shadows, image-based lighting in the browser |
| Web assets | `gltf-transform optimize` (Meshopt + WebP) | Web model shrunk from 16 MB to **under 1 MB** |
| Web hosting + tests | **GitHub Pages** + **Playwright** | Every deploy is smoke-tested end to end in headless Chromium |

---

## ✅ Requirements

### To install and play

| Requirement | Details |
|---|---|
| **Android phone that supports ARCore** | Check yours on Google's [ARCore supported devices](https://developers.google.com/ar/devices) list. |
| **Android 10 or newer** | `minSdk 29` |
| **Google Play Services for AR** | Installs or updates automatically on first launch (from Google Play). |
| **Camera permission** | Asked the first time you start AR. |
| **Space** | About 80 MB for the app. For **XL** size, an open area such as a park or a large room. |
| Optional: a **depth-capable phone** | Enables occlusion (real objects and people hide the dinosaur). Works without it too. |
| Optional: the **poster** | [`poster.jpg`](app/src/main/assets/poster.jpg). Print it on A4 or show it on another screen. |

### To open on iPhone or iPad

| Requirement | Details |
|---|---|
| **iOS / iPadOS 13 or newer** | Any iPhone or iPad with an A9 chip or later (iPhone 6s and newer) |
| **Safari, Files, Messages or Mail** | Built-in. Nothing to install. |
| Optional: an **A12 chip or newer** | People occlusion (iPhone XS / XR and later, including iPhone 15) |

### To play in the browser

| Requirement | Details |
|---|---|
| **iPhone** | iOS 15 or newer, in **Safari** |
| **Android** | A recent **Chrome** on a phone with a gyroscope |
| **Permissions** | Camera and motion & orientation (asked when you tap **Start AR**) |
| **Connection** | About 8 MB on first load (engine + model), cached afterwards |
| **Desktop** | Any modern browser opens the **3D preview** (no camera) |

### To build from source

| Requirement | Version |
|---|---|
| JDK | 17 |
| Android SDK | Platform 34, Build-Tools 34 |
| Gradle | 8.9 (or let Android Studio manage it) |
| Android Studio *(optional)* | Koala (2024.1) or newer |
| *Or nothing at all* | Push to GitHub and Actions builds the APK for you |

---

## 📲 Install on Android

1. **Download the APK on your phone.**
   Open [**Releases**](https://github.com/seadmustafa/dino-rush-ar/releases/latest) in your phone's browser and tap **`DinoRushAR.apk`**.
   *(If the repository is private, sign in to GitHub in the browser first.)*
2. **Allow the install.** Android will say the browser can't install unknown apps. Tap **Settings**, turn on **Allow from this source**, then go back.
3. **Install.** Tap **Install**. If Play Protect warns about an unknown developer, tap **More details**, then **Install anyway**. The APK is debug-signed and built by this repo's own GitHub Action.
4. **Open Dino Rush AR.** On first launch, accept **Google Play Services for AR** if prompted, then allow **camera access**.
5. **Get the poster (optional).** Download `poster.jpg` from the same release and print it on A4 or open it on a laptop or tablet screen.

> **Updating:** each new release installs over the old one. Just download and install the newer APK.

---

## 🌐 Play in your browser (iPhone + Android)

**👉 [seadmustafa.github.io/dino-rush-ar](https://seadmustafa.github.io/dino-rush-ar/)**: the full game, nothing to install.

1. Open the link in **Safari** (iPhone) or **Chrome** (Android).
2. Tap **Start AR** and **Allow** camera and motion access.
3. Point at the floor until **✓ Ground found** shows, choose **XL / Indoor / Toy** and tap **Place T‑Rex here**.
4. Watch it burst out, then tap the ground to make it run, or use **Roar**, **Size** and **Run**.
5. Tap the shutter for a photo, then **Share** or press and hold to save.

On a laptop, tap **"No camera? Try the 3D preview"** to play on a virtual lawn (drag to look around).

| Welcome | Place | Reveal | Live | Share |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/web/1-welcome.png" width="150" alt="Web welcome screen"> | <img src="docs/screenshots/web/2-place.png" width="150" alt="Size picker with the placement ring"> | <img src="docs/screenshots/web/3-reveal.png" width="150" alt="Dinosaur bursting out"> | <img src="docs/screenshots/web/4-live.png" width="150" alt="Running with controls"> | <img src="docs/screenshots/web/5-share.png" width="150" alt="Photo with share buttons"> |

<sub>Captured automatically by the CI smoke test in the 3D preview. In AR, the lawn is your camera view.</sub>

---

## 🍏 Open on iPhone (AR Quick Look)

No App Store, no TestFlight, no app. iOS opens `.usdz` files in its built-in AR viewer.

1. **On your iPhone, open the [iPhone releases](https://github.com/seadmustafa/dino-rush-ar/releases?q=ios&expanded=true) in Safari** *(sign in to GitHub first if the repo is private)*.
2. **Pick a size** and tap it, then choose **Download**:
   - `DinoRush-Indoor.usdz`: 1.6 m tall, for rooms
   - `DinoRush-XL.usdz`: 5 m tall, for parks and open spaces
   - `DinoRush-Toy.usdz`: 30 cm tall, for desks
3. **Open it:** tap the **⬇ Downloads** icon in Safari's address bar (or **Files › Downloads**) and tap the file.
4. **Tap AR** at the top and move the phone slowly until the dinosaur lands on the floor.
5. **Play:** drag to move it, use two fingers to rotate, pinch to resize (double-tap goes back to real size).
6. **Capture:** tap the white button for a photo, or press and hold it for a video.

> 💡 Send the `.usdz` by **AirDrop**, **Messages** or **Mail** and it opens in AR straight from there too.
> This version shows the model only. The burst-out reveal, running and roaring are in the Android app, and a native iOS version is on the [roadmap](#-roadmap).

---

## 🎮 How to play

| Step | What to do |
|---|---|
| **Choose a mode** | *Scan a poster* or *Place on floor* on the welcome screen, then **Start AR**. |
| **Poster mode** | Hold the phone about 1 m from the poster. Flat on the floor: the dinosaur appears on it. On a wall: it appears on the floor in front. |
| **Floor mode** | Move the phone slowly until **Ground found** shows, pick a size, aim the ring and tap **Place T‑Rex here** (or tap the screen). |
| **Path** | Tap spots on the ground and it runs to each one in order. **Stop** clears the queue. |
| **Run** | It runs a lap in front of you. |
| **Roar** | Roars once; while selected, tap anywhere to roar again. |
| **Size** | Cycles XL, then Indoor, then Toy. |
| **Shutter** | Takes a photo, then opens Share. **Take another** goes back to the same dinosaur. |
| **Haptics** | Toggles vibration (bottom-right). |

**Tips for the most realistic look:** good daylight, a textured floor (grass, carpet, tiles), and move the phone slowly at the start. For XL, step back about 10 m.

---

## 🛠 Build from source

**Option A: GitHub Actions (no installs)**
Push to `main`. The [**Build APK**](.github/workflows/build-apk.yml) workflow compiles `assembleDebug` and publishes a release `build-N` containing `DinoRushAR.apk` and `poster.jpg`. If the build fails, the log is uploaded as an artifact and pushed to the `ci-logs` branch.

**Option B: Android Studio**
1. *File › Open* the repo folder and let Gradle sync.
2. Connect a phone with USB debugging enabled.
3. Press ▶ **Run**.

**Option C: command line**
```bash
gradle :app:assembleDebug          # Gradle 8.9 + JDK 17 + Android SDK 34
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**Web AR site**
The [**Web AR**](.github/workflows/web-ar.yml) workflow builds the site, runs an 11-step end-to-end smoke test in headless Chromium, and deploys to GitHub Pages. Locally (Node 22):
```bash
cd web
npm ci && npx playwright install chromium
npm run build      # → dist/web
npm test           # smoke test + screenshots in dist/web-test
npm run serve      # http://localhost:8080 (3D preview; phones need HTTPS for the camera)
```

**iPhone files (USDZ)**
The [**iOS AR Quick Look**](.github/workflows/ios-quicklook.yml) workflow runs whenever the model or the converter changes (or on demand from the Actions tab). It publishes a separate release `ios-vX.Y.Z-build.N`, so the APK stays the "latest" release. To build the files locally (Node 22 + Python 3):
```bash
cd tools/quicklook
npm ci && npx playwright install chromium
npm run convert                         # → dist/quicklook/DinoRush-{XL,Indoor,Toy}.usdz
pip install usd-core && python validate.py
```

---

## 🔬 How it works

```mermaid
flowchart LR
    A[Welcome] -->|Scan a poster| B[Scan<br/>ARCore Augmented Images]
    A -->|Place on floor| C[Place<br/>Plane hit-test + preview]
    B -->|poster tracked| D[Reveal<br/>rumble · burst · roar]
    C -->|tap / Place| D
    D --> E[Live AR<br/>Path · Run · Roar · Size]
    E -->|shutter| F[Share<br/>PixelCopy → MediaStore]
    F -->|Take another| E
```

### Realism pipeline

| Technique | Implementation |
|---|---|
| **Lighting that matches the room** | `Config.LightEstimationMode.ENVIRONMENTAL_HDR` drives the main light direction, intensity and reflections. |
| **Contact with the ground** | Filament real-time shadows: every renderable casts and receives, and ARCore planes catch the shadow. Plane dots are only visible while placing. |
| **Hidden behind real things** | `Config.DepthMode.AUTOMATIC` plus depth occlusion on the camera stream (on supported phones). |
| **Stays put** | The dinosaur is attached to an ARCore `Anchor`; its position is refreshed every frame as tracking improves. |
| **Weight and motion** | The model has no skeleton, so `DinoController` animates it procedurally: an ease-out-back burst with shake, hop height and lean scaled to body size, smooth heading turns and a breathing idle. |
| **Sound and touch** | Footstep thump and haptic pulse on every landing, with volume and pitch based on distance and size. |

### CI/CD pipelines

```mermaid
flowchart LR
    M[(dino.glb<br/>150k tris)] --> A[build-apk.yml]
    M --> I[ios-quicklook.yml]
    M --> W[web-ar.yml]
    W -->|Meshopt + WebP · three.js · 8th Wall<br/>Playwright smoke test| P[GitHub Pages<br/>seadmustafa.github.io/dino-rush-ar]
    A -->|Gradle · AGP · Kotlin| APK[DinoRushAR.apk<br/>release v1.0.0-build.N]
    I -->|simplify 50% · three.js USDZExporter<br/>in headless Chromium| U[XL / Indoor / Toy .usdz]
    U -->|Pixar USD checks:<br/>packaging · scale · grounding| R[release ios-v1.0.0-build.N]
```

| Pipeline | Runs when | Output |
|---|---|---|
| **Build APK** | Code or app assets change on `main` (docs-only changes skipped) | `DinoRushAR.apk` + `poster.jpg`, marked as the latest release |
| **iOS AR Quick Look** | The model, the converter or its workflow changes, or run manually | Three validated `.usdz` files in an `ios-…` release |
| **Web AR** | `web/`, app assets or its workflow change, or run manually | Tested site deployed to GitHub Pages |

### Model orientation and scale
The GLB stands **0.836 m** tall with its feet at `y = 0` and its front facing **−Z**. Sizes are applied as `scale = targetHeight / 0.836`, and heading is `atan2(-dx, -dz)`.

---

## 🗂 Project structure

```
dino-rush-ar/
├── .github/
│   ├── workflows/build-apk.yml       # CI: build APK → GitHub Release
│   ├── workflows/ios-quicklook.yml   # CI: GLB → USDZ → iPhone release
│   ├── workflows/web-ar.yml          # CI: build + test + deploy web AR to Pages
│   └── ISSUE_TEMPLATE/ · PULL_REQUEST_TEMPLATE.md · release notes
├── app/
│   ├── build.gradle.kts              # SDK levels, Compose, SceneView dependency
│   └── src/main/
│       ├── AndroidManifest.xml       # Camera permission, AR required
│       ├── assets/
│       │   ├── models/dino.glb       # optimized T-Rex (150k tris, PBR)
│       │   ├── poster.jpg            # augmented-image scan target (A4, 21 cm wide)
│       │   └── dino_hero.png         # welcome-screen artwork
│       ├── res/raw/                  # roar.wav, step.wav
│       └── java/com/dinorush/ar/
│           ├── MainActivity.kt       # navigation + camera permission
│           ├── WelcomeScreen.kt      # mode picker
│           ├── ArScreen.kt           # ARScene, session config, phases, overlays
│           ├── DinoController.kt     # procedural animation + movement
│           ├── Feedback.kt           # sounds + haptics
│           ├── PhotoCapture.kt       # PixelCopy → gallery
│           ├── ShareScreen.kt        # result + share sheet
│           └── Theme.kt              # colors, stroke icons
├── web/                              # Web AR game (iPhone Safari + Android Chrome)
│   ├── src/index.html · styles.css   # the six screens
│   ├── src/main.js                   # 8th Wall + three.js setup, placement, input, photo
│   ├── src/dino.js                   # procedural animation (port of DinoController.kt)
│   ├── src/audio.js                  # Web Audio roar/footsteps + vibration
│   ├── build.mjs · serve.mjs         # static build (optimizes the model) + local server
│   └── smoke-test.mjs                # end-to-end test in headless Chromium
├── tools/quicklook/                  # GLB → USDZ converter for iPhone
│   ├── convert.mjs                   # Node + Playwright driver (simplify, export 3 sizes)
│   ├── convert.html                  # three.js USDZExporter page (runs in Chromium)
│   └── validate.py                   # Pixar USD checks before publishing
├── docs/                             # banner + README screenshots
├── build.gradle.kts · settings.gradle.kts · gradle.properties
└── LICENSE
```

---

## 🧯 Troubleshooting

| Problem | Fix |
|---|---|
| *"App not installed"* | Uninstall any older copy first, and check that you have about 200 MB free. |
| Install blocked | Allow **Install unknown apps** for your browser or file manager (Settings › Apps › Special access). |
| App closes or asks for "Google Play Services for AR" | Install or update it from Google Play. Check your phone is on the [supported devices list](https://developers.google.com/ar/devices). |
| *"Move your phone slowly"* never changes | Find more light and point at a textured surface; plain white floors and glossy tiles are hard for ARCore. |
| Poster isn't detected | Show the whole poster, avoid glare, keep it about 30 cm wide on screen, or switch to floor mode. |
| The dinosaur is cut off | Use **Indoor** or **Toy**, or step back for **XL**. |
| No occlusion | Your phone doesn't support the ARCore Depth API; everything else still works. |
| **Web:** "Motion access is needed" | Reload and tap **Allow** for motion & orientation. On iPhone, also check **Settings › Apps › Safari › Motion & Orientation Access**. |
| **Web:** "Camera access was blocked" | iPhone: **Settings › Apps › Safari › Camera › Allow**. Android Chrome: tap the 🔒 icon in the address bar › Permissions › Camera. |
| **Web:** the dinosaur drifts or slides | Start in good light, move the phone slowly for a few seconds, then use the ⌖ button to re-center and place it again. |
| **Web:** it opened inside Instagram or WhatsApp | In-app browsers often block AR. Open the link in Safari or Chrome. |
| **iPhone:** the file downloads but there's no **AR** button | Open it from Safari's Downloads list or the **Files** app, not from a third-party browser's in-app viewer. |
| **iPhone:** the dinosaur is too big | You opened **XL**; pinch to shrink it, or use **Indoor** or **Toy**. |
| **iPhone:** "Move iPhone to start" doesn't go away | Point at the floor in good light and move the phone slowly from side to side. |

---

## 🗺 Roadmap

- [ ] Video recording (15 s clips, 9:16 for reels)
- [ ] Skeletal run, walk and roar animations (rigged model)
- [ ] Footprint decals and dust particles on footfalls
- [ ] Camera-matched grain and motion blur post-processing
- [ ] Multiple dinosaurs and species picker
- [x] iPhone / iPad viewing via AR Quick Look (USDZ pipeline)
- [x] Web AR game for iPhone Safari + Android Chrome (GitHub Pages)
- [ ] Native iOS app with the full game (ARKit / RealityKit)
- [ ] Release signing + Google Play listing

---

## 🤝 Contributing

Bug reports and ideas are welcome. Please use the [issue templates](https://github.com/seadmustafa/dino-rush-ar/issues/new/choose) and read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request. Release history is in [CHANGELOG.md](CHANGELOG.md).

---

## 🙏 Credits and license

- Code: © 2026 Sead Mustafa, released under the [MIT License](LICENSE).
- 3D model: *Tiny Planet Friends: 3D Dinosaurs*. It is used under its original license, which you should check before any commercial use.
- Built with [ARCore](https://developers.google.com/ar), [SceneView](https://github.com/SceneView/sceneview-android), [Filament](https://github.com/google/filament) and [three.js](https://threejs.org).
- **Web AR engine:** the 8th Wall Distributed Engine Binary, created by **Niantic Spatial, Inc.** Copyright © 2026 Niantic Spatial, Inc. All rights reserved. It is used unmodified under the [XR Engine License Agreement](https://github.com/8thwall/engine/blob/main/LICENSE) (bundled at `external/xr/LICENSE` on the site), and is provided "as is" without warranties, as stated in that agreement. This project is not affiliated with or endorsed by Niantic Spatial.
