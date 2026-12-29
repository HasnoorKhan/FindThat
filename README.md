# FindThat

A minimal spirit level and compass for your phone, with real-time liquid water. Android app and installable web app, works offline, no dependencies.

**[Open the web app](https://water-level-xi.vercel.app)** · **[Download the Android app](download/FindThat.apk?raw=true)**

<p>
  <img src="screenshots/level.png" width="260" alt="Spirit level with water">
  <img src="screenshots/compass.png" width="260" alt="Compass">
</p>

## Level

- **Phone on its edge:** the water stays horizontal and the angle shows how far you are from level or plumb.
- **Phone flat:** a bubble drifts toward the higher side.
- Turns faint mint and vibrates (where supported) within 0.6°.
- **Set zero** calibrates against a surface you trust; **Reset** clears it.

## Water

A FLIP particle simulation with surface tension, drawn in WebGL. Trapped air rises as bubbles and pops at the surface. Tilt or shake the phone to move it. At rest it settles onto the true level.

## Compass

Swipe left for the compass, right to return. It shows **magnetic** north, so hold the phone flat and away from metal.
Tap the dial to lock a bearing and tap again to clear it. The centre circle turns green when the phone is flat.
If the reading looks wrong, move the phone in a figure of eight.

## Install

**Android 8 or newer:** download [FindThat.apk](download/FindThat.apk?raw=true) (version 1.17) or tap **Install app** on the web start screen. Allow installs from your browser if Android asks.

**iPhone:** open the web app in Safari, then **Share → Add to Home Screen**. This also gives fullscreen, which Safari doesn't allow for ordinary pages.

## Develop

The whole app is `index.html`. Phones only expose tilt sensors on **HTTPS** pages, so serve it from a static HTTPS host.

The Android app is a WebView with the page bundled in, fed by Android's own sensors. Rebuild it after changing `index.html`:

```sh
KEYSTORE=path/to/key KEYPASS=password VERSION=18 sh android/build.sh
```

Updates must be signed with the same keystore, which is **not** in this repo.

Accuracy depends on your phone's sensors, so don't rely on it for precision work.
