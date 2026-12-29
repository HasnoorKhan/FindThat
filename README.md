# FindThat

A minimal spirit level and compass for your phone, with a transparent, refracting water effect (WebGL). Installable, works offline, no dependencies.

- **Phone on its edge:** the water line stays horizontal and the angle shows how far you are from level or plumb.
- **Phone flat:** a bubble drifts toward the higher side.
- Picks up a faint mint tint and vibrates (where supported) within 0.6°.
- **Set zero** calibrates against a surface you trust; **Reset** clears it.

## Water

A FLIP particle simulation: tilt, shake, tap or drag up and down to splash. Particles cohere, so it has surface tension and forms drops. When it comes to rest it settles exactly onto the true level.

## Compass

Swipe left for a compass (swipe right to return). It shows **magnetic** north, so hold the phone flat and away from metal.
Tap the dial to lock the current bearing, then follow the arc back to it; tap again to clear.
The circle in the middle turns green when the phone is flat.
If the reading looks wrong, move the phone in a figure of eight to recalibrate.

## Fullscreen

Opening either tool goes fullscreen. iPhone Safari doesn't allow websites to do this, so there use **Share → Add to Home Screen** and open it from the icon.

## Install

**Install app** on the start screen downloads the Android APK. On iPhone it shows how to use **Share → Add to Home Screen**.

## Android app

The start screen offers `download/FindThat.apk`, a WebView app with the page bundled in. It reads Android's sensors directly, works offline, is always dark and needs Android 8 or newer.
Rebuild it with `android/build.sh` after changing `index.html`. Updates must be signed with the same keystore, which is **not** in this repo.

## Run

Phones only expose tilt sensors on **HTTPS** pages, so opening `index.html` as a file is not enough.
Host it on any static HTTPS host (Vercel, Netlify, GitHub Pages), open it on your phone and pick **Level** or **Compass**.

It uses the `deviceorientation` API (accelerometer and gyroscope fused by the phone), since a gyroscope alone drifts.
Accuracy depends on your phone's sensor, so don't rely on it for precision work.
