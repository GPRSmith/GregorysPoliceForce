#!/usr/bin/env bash
# Boots an Android 13 emulator on a GitHub runner, using the SDK that is already installed there.
set -euo pipefail
image="system-images;android-33;default;x86_64"
tools="$ANDROID_HOME/cmdline-tools/latest/bin"
export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$ANDROID_AVD_HOME"

# The SDK tools need JDK 17; the app itself builds with 11. With no stdin, an unaccepted licence fails the job.
JAVA_HOME="$JAVA_HOME_17_X64" "$tools/sdkmanager" "emulator" "platform-tools" "$image" </dev/null
echo no | JAVA_HOME="$JAVA_HOME_17_X64" "$tools/avdmanager" create avd --force -n ci -k "$image" -d pixel_6

nohup "$ANDROID_HOME/emulator/emulator" -avd ci -no-window -gpu swiftshader_indirect -no-snapshot -noaudio -no-boot-anim \
  > emulator.log 2>&1 &
adb="$ANDROID_HOME/platform-tools/adb"
if ! timeout 300 "$adb" wait-for-device shell 'while [ "$(getprop sys.boot_completed)" != 1 ]; do sleep 2; done'; then
  tail -50 emulator.log; exit 1
fi
for setting in window_animation_scale transition_animation_scale animator_duration_scale; do
  "$adb" shell settings put global "$setting" 0
done
"$adb" shell input keyevent 82
