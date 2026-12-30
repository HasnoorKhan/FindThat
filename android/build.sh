#!/bin/sh
# Builds download/FindThat.apk from the web files.
# Needs: aapt2 apksigner zipalign dalvik-exchange android-sdk-platform-23 (Ubuntu packages)
# Usage: KEYSTORE=/path/findthat.keystore KEYPASS=secret sh android/build.sh
# VERSION is the build number: raise it for every release, or phones won't treat it
# as an update. NAME is the version people see.
set -eu
: "${KEYSTORE:?}" "${KEYPASS:?}"
VERSION=${VERSION:-20}
NAME=${NAME:-1.0}
cd "$(dirname "$0")/.."
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
OUT=$(mktemp -d)
mkdir -p "$OUT/assets/icons" "$OUT/classes" download
cp index.html "$OUT/assets/"
cp icons/icon.svg "$OUT/assets/icons/"
aapt2 compile --dir android/res -o "$OUT/res.zip"
aapt2 link -I "$JAR" --manifest android/AndroidManifest.xml -A "$OUT/assets" \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code "$VERSION" --version-name "$NAME" -o "$OUT/base.apk" "$OUT/res.zip"
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d "$OUT/classes" android/src/in/hasnoor/findthat/*.java
dalvik-exchange --dex --min-sdk-version=26 --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && zip -q base.apk classes.dex)
zipalign -f -p 4 "$OUT/base.apk" "$OUT/aligned.apk"
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYPASS --v4-signing-enabled false \
  --out download/FindThat.apk "$OUT/aligned.apk"
apksigner verify download/FindThat.apk
rm -rf "$OUT"
