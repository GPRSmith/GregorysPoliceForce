#!/usr/bin/env bash
# Runs the real app on the CI emulator and captures the list and detail screens.
set -euo pipefail
mkdir -p screenshots
./gradlew installDebug
"$ANDROID_HOME/platform-tools/adb" shell am start -W -n com.example.gregoryspoliceforce/.ui.MainActivity
sleep 15
"$ANDROID_HOME/platform-tools/adb" exec-out screencap -p > screenshots/list.png
"$ANDROID_HOME/platform-tools/adb" shell input tap 300 700
sleep 10
"$ANDROID_HOME/platform-tools/adb" exec-out screencap -p > screenshots/detail.png
