<div align="center">

<img src="icons/icon-192.png" width="96" alt="FindThat icon">

# FindThat

**A spirit level and compass with real-time liquid water, for Android and the web.**

[Web app](https://water-level-xi.vercel.app) · [Download for Android](download/FindThat.apk?raw=true)

<br>

<img src="screenshots/level.png" width="260" alt="Spirit level screen">&nbsp;&nbsp;
<img src="screenshots/compass.png" width="260" alt="Compass screen">

</div>

## Overview

FindThat turns a phone's motion sensors into two measuring tools in one minimal interface. The level is drawn as liquid that moves with the device, and the compass is one swipe away. It works offline, collects no data and has no third-party dependencies.

## Features

**Spirit level**

- Water line for upright surfaces and a droplet that runs downhill on flat ones, chosen automatically
- Live angle readout, with a tint and vibration when level (within 0.6°)
- Calibration against a reference surface, saved on the device

**Compass**

- Tilt-compensated magnetic heading
- Bearing lock with turn guidance
- Flatness indicator for accurate readings

**Water**

- Particle-based fluid simulation with surface tension, rendered in WebGL
- Responds to tilting and shaking, and settles to the true level at rest

## Installation

| Platform | Steps |
| --- | --- |
| **Android 8.0+** | Download [`FindThat.apk`](download/FindThat.apk?raw=true) (version 1.2), open it and allow installation from your browser if asked. |
| **iPhone / iPad** | Open the [web app](https://water-level-xi.vercel.app) in Safari, then choose **Share → Add to Home Screen**. |
| **Browser** | Open the [web app](https://water-level-xi.vercel.app). Sensor readings require a phone. |

## Usage

| Action | Result |
| --- | --- |
| Swipe left or right | Switch between level and compass |
| **Set zero** | Treat the current position as level |
| **Reset** | Clear the calibration |
| Tap the compass dial | Lock or clear a bearing |
| Shake | Disturb the water |

## How it works

- **Sensing.** The web app reads the browser's device orientation and motion APIs. The Android app feeds the same interface from native rotation-vector and linear-acceleration sensors.
- **Simulation.** A FLIP (fluid-implicit-particle) solver runs at 60 Hz on a staggered grid.
- **Rendering.** Particles are splatted into a density field, smoothed, and shaded with refraction and highlights.
- **Offline support.** A service worker fetches from the network first and falls back to its cache.

## Project structure

```
index.html              The entire application: UI, sensors, simulation, rendering
sw.js                   Service worker for offline use
manifest.webmanifest    Install metadata
icons/                  App icons
screenshots/            Images for this README and the install prompt
android/                Android wrapper (WebView and native sensors) and build script
download/FindThat.apk   Latest signed Android build
vercel.json             Download headers for the APK
```

## Development

### Web

There is no build step. Serve the repository root from any static host. Browsers only expose motion sensors over **HTTPS**.

```sh
python3 -m http.server 8000   # layout and mouse preview on a computer
```

### Android

Requires a JDK and, on Ubuntu, the packages `aapt2`, `apksigner`, `zipalign`, `dalvik-exchange`, `android-sdk-platform-23` and `zip`.

```sh
KEYSTORE=/path/to/findthat.keystore KEYPASS=<password> VERSION=31 NAME=1.3 sh android/build.sh
```

`VERSION` is the build number and must increase with every release; `NAME` is the version shown to users. Updates must be signed with the original keystore, which is deliberately kept out of this repository.

## Privacy

Sensor data is processed on the device and never leaves it. The app has no accounts, analytics or tracking, and the Android app does not request internet access.

## Limitations

- Accuracy depends on the phone's sensors. Do not rely on FindThat for safety-critical or precision work.
- The compass shows **magnetic** north and is affected by nearby metal and magnets. Moving the phone in a figure of eight can recalibrate it.
- The fluid simulation may run slowly on older or low-end devices.
