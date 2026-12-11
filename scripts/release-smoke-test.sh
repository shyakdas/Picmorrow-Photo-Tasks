#!/usr/bin/env bash
# Installs the R8-shrunk release APK on a running emulator, launches it and fails if the app
# crashes or isn't running a few seconds later. Signs the unsigned APK with a throwaway key
# (the local debug keystore when there is one), so no release secrets are needed.
set -euo pipefail

package="com.picmorrow"
unsigned=$(find androidApp/build/outputs/apk/release -name '*-unsigned.apk' | head -n 1)
signed="$(dirname "$unsigned")/androidApp-release-smoke.apk"
build_tools=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)

# CI runners have no ~/.android/debug.keystore until a debug build signs with it, so make one.
keystore="$HOME/.android/debug.keystore"
if [ ! -f "$keystore" ]; then
  keystore="${RUNNER_TEMP:-/tmp}/smoke-test.keystore"
  rm -f "$keystore"
  keytool -genkeypair -keystore "$keystore" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 1 \
    -dname "CN=Smoke Test" -noprompt
fi

"$build_tools/zipalign" -f -p 4 "$unsigned" "$signed.aligned"
"$build_tools/apksigner" sign --ks "$keystore" --ks-pass pass:android \
  --key-pass pass:android --ks-key-alias androiddebugkey --out "$signed" "$signed.aligned"

adb install -r "$signed"
adb logcat -c
adb shell am start -W -n "$package/$package.MainActivity"
sleep 10

if adb logcat -d -b crash | grep -q "$package"; then
  echo "::error::The release build crashed on launch."
  adb logcat -d -b crash
  exit 1
fi
if ! adb shell pidof "$package" > /dev/null; then
  echo "::error::The release build is not running 10 seconds after launch."
  adb logcat -d | tail -n 200
  exit 1
fi
echo "Release build launched and is still running."
