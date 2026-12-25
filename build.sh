#!/bin/bash
# Builds Thor Bluetooth Lag Fix from source with only the Android SDK and a JDK (17+).
# No Gradle, no third-party libraries: aapt2 + javac + d8 + zipalign + apksigner.
#
#   ANDROID_SDK=/path/to/android-sdk ./build.sh
#
# Signing: uses $KEYSTORE if set (KEYSTORE, KS_PASS, KEY_ALIAS, KEY_PASS),
# otherwise creates a throwaway local debug key (fine for testing, not for releases).
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}}"
[ -n "$SDK" ] || { echo "Set ANDROID_SDK to your Android SDK path"; exit 1; }
BT="$SDK/build-tools/${BUILD_TOOLS:-34.0.0}"
PLATFORM_JAR="$SDK/platforms/${PLATFORM:-android-34}/android.jar"
[ -f "$PLATFORM_JAR" ] || { echo "Missing $PLATFORM_JAR (install platforms;android-34)"; exit 1; }
[ -x "$BT/aapt2" ] || { echo "Missing $BT (install build-tools;34.0.0)"; exit 1; }

OUT=build
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/dex"

javac -source 11 -target 11 -Xlint:-options -classpath "$PLATFORM_JAR" -d "$OUT/classes" src/com/thorgameaudio/*.java
"$BT/d8" --min-api 28 --lib "$PLATFORM_JAR" --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -I "$PLATFORM_JAR" --manifest AndroidManifest.xml -R "$OUT/res.zip" --auto-add-overlay -o "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q -j -X ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ -n "${KEYSTORE:-}" ]; then
  "$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" --ks-key-alias "$KEY_ALIAS" \
    --key-pass "pass:${KEY_PASS:-$KS_PASS}" --out "$OUT/thor-bluetooth-lag-fix.apk" "$OUT/aligned.apk"
else
  KS=local-debug.keystore
  [ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass android -alias debug -keypass android \
      -dname "CN=Local Debug" -keyalg RSA -keysize 2048 -validity 10000 >/dev/null 2>&1
  "$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
    --out "$OUT/thor-bluetooth-lag-fix.apk" "$OUT/aligned.apk"
fi
"$BT/apksigner" verify "$OUT/thor-bluetooth-lag-fix.apk"
echo "built $OUT/thor-bluetooth-lag-fix.apk"
