#!/usr/bin/env bash
# Build a debug-signed Imposter APK without Gradle.
# Requirements: JDK 17 and Android SDK build-tools 34.0.0 + platform android-34.
# Point ANDROID_SDK_ROOT (or ANDROID_HOME) at your SDK, e.g.:
#   ANDROID_SDK_ROOT=$HOME/Android/Sdk bash build.sh
# Output: build/imposter.apk
set -euo pipefail
cd "$(dirname "$0")"

if [ -n "${JAVA_HOME:-}" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Android/Sdk}}"
BT="$SDK/build-tools/${BUILD_TOOLS_VERSION:-34.0.0}"
AJAR="$SDK/platforms/android-34/android.jar"

for f in "$BT/aapt2" "$BT/d8" "$BT/zipalign" "$BT/apksigner" "$AJAR"; do
  if [ ! -e "$f" ]; then
    echo "Missing: $f" >&2
    echo "Install JDK 17, Android build-tools 34.0.0 and platform android-34," >&2
    echo "then set ANDROID_SDK_ROOT to your SDK directory." >&2
    exit 1
  fi
done
command -v javac >/dev/null || { echo "javac not found; install JDK 17." >&2; exit 1; }
command -v python3 >/dev/null || { echo "python3 not found." >&2; exit 1; }

rm -rf build
mkdir -p build/compiled build/classes build/dex

"$BT/aapt2" compile --dir app/res -o build/compiled/res.zip
"$BT/aapt2" link -o build/base.apk -I "$AJAR" \
  --manifest app/AndroidManifest.xml -A app/assets \
  --min-sdk-version 24 --target-sdk-version 34 \
  build/compiled/res.zip

javac -source 8 -target 8 -bootclasspath "$AJAR" -d build/classes \
  app/src/com/shahbaz/imposter/MainActivity.java

"$BT/d8" --lib "$AJAR" --min-api 24 --output build/dex \
  $(find build/classes -name '*.class')

python3 - <<'PY'
import zipfile
z = zipfile.ZipFile('build/base.apk', 'a', zipfile.ZIP_DEFLATED)
z.write('build/dex/classes.dex', 'classes.dex')
z.close()
print('dex added')
PY

"$BT/zipalign" -f -p 4 build/base.apk build/aligned.apk

if [ "${UNSIGNED:-0}" = "1" ]; then
  # F-Droid signs with its own key; emit the aligned unsigned APK.
  cp build/aligned.apk build/imposter.apk
  echo "=== BADGING (unsigned) ==="
  "$BT/aapt2" dump badging build/imposter.apk | head -n 5 || true
  ls -lh build/imposter.apk
  exit 0
fi

# Debug signing only. For a release build, sign with your own keystore
# (never commit it) via KEYSTORE / KEYSTORE_PASS / KEY_ALIAS / KEY_PASS.
KEYSTORE="${KEYSTORE:-debug.keystore}"
KEYSTORE_PASS="${KEYSTORE_PASS:-android}"
KEY_ALIAS="${KEY_ALIAS:-androiddebugkey}"
KEY_PASS="${KEY_PASS:-android}"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storepass "$KEYSTORE_PASS" \
    -keypass "$KEY_PASS" -alias "$KEY_ALIAS" -keyalg RSA -keysize 2048 \
    -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi

"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASS" \
  --key-pass "pass:$KEY_PASS" --out build/imposter.apk build/aligned.apk

echo "=== VERIFY ==="
"$BT/apksigner" verify --verbose build/imposter.apk
echo "=== BADGING ==="
"$BT/aapt2" dump badging build/imposter.apk | head -n 5 || true
ls -lh build/imposter.apk
