#!/usr/bin/env bash
P=com.instinct.mushaf
mkdir -p out
shot() {
  adb exec-out screencap -p > "out/$1.png" 2>/dev/null || true
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  adb pull /sdcard/ui.xml "out/$1.xml" >/dev/null 2>&1 || true
  echo "==== SHOT $1"
  python3 scripts/ui.py texts || true
}
empties() { python3 scripts/ui.py count "فارغة" || echo 0; }
wards() { python3 scripts/ui.py count "علّم" || echo 0; }
adb shell wm size; adb shell wm density

echo "### 1) clean install, download, reader"
adb uninstall $P >/dev/null 2>&1 || true
adb install -r app.apk
adb shell dumpsys package $P | grep -E "versionName" | head -1
adb shell pm clear $P >/dev/null 2>&1 || true
adb logcat -c || true
adb shell am start -W -n $P/.MainActivity
for i in $(seq 1 30); do
  sleep 5
  e=$(empties); w=$(wards)
  echo "t=$((i*5))s empty=$e ward=$w"
  [ "$i" = "2" ] && shot f1-10s
  if [ "$e" = "0" ] || [ "$w" -gt 0 ]; then echo "READY at $((i*5))s"; break; fi
done
sleep 5
shot f2-reader

echo "### 2) three swipes"
adb shell input swipe 300 1200 900 1200 300; sleep 3
shot f3-page2
adb shell input swipe 300 1200 900 1200 300; sleep 3
shot f4-page3
adb shell input swipe 300 1200 900 1200 300; sleep 3
shot f5-page4

echo "### 3) ward strip: tap slot 1, tap again, long press"
python3 scripts/ui.py tap "علّم" || true
sleep 2
shot f6-ward-marked
python3 scripts/ui.py tap "علّم" || true
sleep 2
adb shell input tap 50 2000
sleep 3
shot f7-ward-jump
adb shell input swipe 50 2000 50 2000 900
sleep 3
shot f8-ward-longpress

echo "### 4) airplane mode and reopen"
adb shell svc wifi disable || true
adb shell svc data disable || true
adb shell am force-stop $P; sleep 3
adb shell am start -W -n $P/.MainActivity; sleep 10
shot f9-offline-reopen
adb shell svc wifi enable || true
adb shell svc data enable || true

echo "### LOGS"
adb logcat -d -v time > out/logcat.txt 2>/dev/null || true
grep -a "instinct.mushaf" out/logcat.txt | tail -80 > out/applog.txt 2>/dev/null || true
ls -l out
