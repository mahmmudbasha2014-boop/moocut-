#!/bin/bash
# Installs the trial build on a fresh emulator, walks the five tabs, then seeds the preferences state that
# used to crash the app and relaunches. Screenshots prove each step; the crash buffer names any real crash.
set +e
PKG=app.mahmoud.downloader.trial
ACT=$PKG/app.mahmoud.downloader.Main
: > result.txt
adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
SIZE=$(adb shell wm size | grep -o '[0-9]*x[0-9]*' | head -1)
W=${SIZE%x*}; H=${SIZE#*x}
case "$W" in ''|*[!0-9]*) W=1080;; esac
case "$H" in ''|*[!0-9]*) H=2400;; esac
echo "screen ${W}x${H}" >> result.txt

alive() { adb shell pidof $PKG 2>/dev/null | tr -d '\r' | grep -q . ; }
crashDump() {
  adb logcat -d -b crash -v brief 2>/dev/null | tail -60 >> result.txt
  adb logcat -d -v brief 2>/dev/null | grep -aE "FATAL EXCEPTION|ClassCastException|$PKG.*Exception" | tail -40 >> result.txt
}
fail() { echo "FAIL: $*" | tee -a result.txt; adb exec-out screencap -p > failure.png; crashDump; exit 1; }

echo "== INSTALL" >> result.txt
adb install -r app/build/outputs/apk/debug/app-debug.apk >> result.txt 2>&1 || fail "install failed"
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS 2>/dev/null
echo "== LAUNCH" >> result.txt
adb shell am start -n $ACT >> result.txt 2>&1 || fail "could not start the app"
sleep 15
alive || fail "the app is not running after launch"
adb exec-out screencap -p > home.png

# the five tabs are fixed in the bottom bar: tap the middle of each fifth and prove the screen changed
tabTap() { # $1 = tab index 0..4, $2 = screenshot
  # the bar is RTL: tab 0 sits on the right edge, so the position mirrors the index
  X=$(( W - W * (2 * $1 + 1) / 10 ))
  Y=$(( H - H / 40 ))
  adb shell input tap $X $Y
  sleep 5
  adb exec-out screencap -p > "$2"
  alive || fail "the app died on tab $1"
  echo "tab $1 tap ($X,$Y) -> $2 $(wc -c < "$2") bytes" >> result.txt
}
tabTap 2 downloads.png
tabTap 3 files.png
tabTap 4 more.png
tabTap 0 home2.png
tabTap 1 subs.png

echo "== SEED THE OLD KEY" >> result.txt
adb shell am force-stop $PKG
adb shell "run-as $PKG mkdir -p shared_prefs" >> result.txt 2>&1
adb shell "run-as $PKG sh -c 'printf \"<?xml version=\\\"1.0\\\" encoding=\\\"utf-8\\\" standalone=\\\"yes\\\" ?>\\n<map>\\n    <string name=\\\"subs\\\">[{\\\"id\\\":\\\"c1\\\",\\\"name\\\":\\\"channel\\\"}]</string>\\n</map>\\n\" > shared_prefs/matube.xml'" >> result.txt 2>&1
adb shell "run-as $PKG cat shared_prefs/matube.xml" >> result.txt 2>&1
adb shell am start -n $ACT >> result.txt 2>&1
ALIVE=0
for i in $(seq 1 20); do
  sleep 3
  alive || fail "the app died ${ALIVE}s after the seeded old subs key"
  ALIVE=$(( ALIVE + 3 ))
done
echo "alive_seconds_after_seed=$ALIVE" >> result.txt
adb exec-out screencap -p > after-seed.png
tabTap 4 more-after-seed.png
echo "PASS" >> result.txt
exit 0
