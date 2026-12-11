#!/usr/bin/env bash
# Runs the Maestro journeys and then the Python Appium suite on the emulator that is already running,
# writing JUnit results under $REPORT_DIR. Every suite runs even if an earlier one fails; the script
# exits non-zero if any suite failed. Used by .github/workflows/regression.yml; also works locally:
#   REPORT_DIR=build/regression regression/scripts/run_on_emulator.sh
set -u

ROOT=$(cd "$(dirname "$0")/../.." && pwd)
REPORT_DIR=${REPORT_DIR:-$ROOT/build/regression}
mkdir -p "$REPORT_DIR" && REPORT_DIR=$(cd "$REPORT_DIR" && pwd)
APK=${PICMORROW_APK:-$ROOT/androidApp/build/outputs/apk/debug/androidApp-debug.apk}
APPIUM_PORT=${APPIUM_PORT:-4723}
mkdir -p "$REPORT_DIR/maestro" "$REPORT_DIR/appium"

# A software-rendered emulator is slow enough that the launcher can show an "isn't responding" dialog
# over the app; hide system error dialogs for the run, as maestro.yml does.
adb shell settings put global hide_error_dialogs 1
adb logcat -G 16M
adb install -r "$APK"

echo "::group::Maestro journeys"
maestro test "$ROOT/.maestro" --format junit --output "$REPORT_DIR/maestro/report.xml" \
  --test-output-dir "$REPORT_DIR/maestro"
maestro_status=$?
echo "::endgroup::"

echo "::group::Appium regression (pytest)"
appium --port "$APPIUM_PORT" --log "$REPORT_DIR/appium/appium-server.log" --log-no-colors &
appium_pid=$!
for _ in $(seq 1 60); do
  curl -fs "http://127.0.0.1:$APPIUM_PORT/status" > /dev/null && break
  sleep 1
done
(
  cd "$ROOT/regression" &&
    APPIUM_URL="http://127.0.0.1:$APPIUM_PORT" PICMORROW_APK="$APK" REGRESSION_REPORT_DIR="$REPORT_DIR/appium" \
      python -m pytest --junitxml="$REPORT_DIR/appium/junit.xml"
)
pytest_status=$?
kill "$appium_pid" 2> /dev/null
echo "::endgroup::"

echo "maestro=$maestro_status pytest=$pytest_status"
[ "$maestro_status" -eq 0 ] && [ "$pytest_status" -eq 0 ]
