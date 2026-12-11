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

echo "### STEP 0: clean install and first launch"
adb uninstall $P >/dev/null 2>&1 || true
adb install -r app.apk
adb shell pm clear $P >/dev/null 2>&1 || true
adb logcat -c || true
adb shell am start -W -n $P/.MainActivity
sleep 12
shot s1-first-launch
echo "empty placeholders: $(empties)"

echo "### STEP 1: press the download button (top-left arrow)"
adb shell input tap 28 92
sleep 3
shot s2-after-tap
for i in 1 2 3 4 5 6 7 8 9 10 11 12; do
  sleep 10
  echo "t=$((i*10))s empty=$(empties)"
  if [ "$(empties)" = "0" ]; then echo "DOWNLOAD LOOKS COMPLETE"; break; fi
  if [ "$i" = "3" ] || [ "$i" = "6" ] || [ "$i" = "9" ]; then shot "s3-progress-$i"; fi
done
shot s4-after-download

echo "### STEP 2: reader pages"
adb shell input swipe 900 1000 200 1000 300; sleep 3
adb shell input swipe 900 1000 200 1000 300; sleep 3
shot s5-page-forward
adb shell input swipe 200 1000 900 1000 300; sleep 3
shot s6-page-back

echo "### STEP 3: airplane mode and relaunch"
adb shell svc wifi disable || true
adb shell svc data disable || true
adb shell am force-stop $P; sleep 2
adb shell am start -W -n $P/.MainActivity; sleep 10
shot s7-offline-relaunch
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 6

echo "### STEP 4: more menu, verify files"
python3 scripts/ui.py tap "المزيد" || true
sleep 3
shot s8-more-menu
python3 scripts/ui.py tap "إعادة التحقق" || true
sleep 2
shot s9-verify-toast
sleep 6
shot s10-verify-result

echo "### STEP 5: failure path"
adb shell pm clear $P >/dev/null 2>&1 || true
adb shell am start -W -n $P/.MainActivity; sleep 10
shot s11-fresh-again
adb shell input tap 28 92
sleep 8
shot s12-download-started-again
adb shell svc wifi disable || true
adb shell svc data disable || true
sleep 25
shot s13-network-cut
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 10
shot s14-network-back
python3 scripts/ui.py tap "إعادة المحاولة" || python3 scripts/ui.py tap "تنزيل" || adb shell input tap 28 92
sleep 40
shot s15-retry-result
echo "empty placeholders after retry: $(empties)"

echo "### LOGS"
adb logcat -d -v time > out/logcat.txt 2>/dev/null || true
adb shell dumpsys activity top > out/activity-top.txt 2>/dev/null || true
ls -l out
