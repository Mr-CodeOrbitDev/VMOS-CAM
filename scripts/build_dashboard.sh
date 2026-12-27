#!/bin/bash
# Builds the VDashboard launcher into the assets that go into each machine.
# Usage: scripts/build_dashboard.sh <android-sdk-dir>
set -euo pipefail

SDK="$1"
HERE="$(cd "$(dirname "$0")" && pwd)"
BT="$SDK/build-tools/35.0.0"
[ -d "$BT" ] || "$SDK/cmdline-tools/latest/bin/sdkmanager" "build-tools;35.0.0"
JAR="$SDK/platforms/android-35/android.jar"
OUT="$HERE/../build/guest_dashboard"
DST="$HERE/../app/src/main/assets/guest/common/system/product/app/VDashboard"
mkdir -p "$OUT/classes" "$DST"
cd "$HERE/guest_dashboard"
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -o "$OUT/base.apk"
javac -nowarn --release 11 -cp "$JAR" -d "$OUT/classes" $(find src -name '*.java')
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$JAR" --output "$OUT" $(find "$OUT/classes" -name '*.class')
(cd "$OUT" && jar uf base.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/base.apk" "$OUT/aligned.apk"
[ -f "$OUT/key.jks" ] || keytool -genkeypair -keystore "$OUT/key.jks" -alias key -keyalg RSA -keysize 2048 -validity 10000 -dname CN=VDashboard -storepass android
java -jar "$BT/lib/apksigner.jar" sign --v4-signing-enabled false --ks "$OUT/key.jks" --ks-pass pass:android --out "$DST/VDashboard.apk" "$OUT/aligned.apk"
echo "built VDashboard.apk"
