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
echo "### STEP 0: clean install and first launch"
adb uninstall $P >/dev/null 2>&1 || true
adb install -r app.apk
adb shell pm clear $P >/dev/null 2>&1 || true
adb logcat -c || true
adb shell am start -W -n $P/.MainActivity
sleep 12
shot s1-first-launch

echo "### STEP 1: start the page download"
python3 scripts/ui.py tap "تنزيل" || python3 scripts/ui.py tap "تحميل" || python3 scripts/ui.py tap "ابدأ" || true
sleep 8
shot s2-download-running
sleep 20
shot s3-download-progress
sleep 30
shot s4-download-more
sleep 40
shot s5-download-late

echo "### STEP 2: open the reader and turn pages"
python3 scripts/ui.py tap "اقرأ" || python3 scripts/ui.py tap "المصحف" || python3 scripts/ui.py tap "فتح" || true
sleep 5
shot s6-reader
adb shell input swipe 900 1000 200 1000 300; sleep 2
adb shell input swipe 900 1000 200 1000 300; sleep 2
shot s7-page-turned
adb shell input swipe 200 1000 900 1000 300; sleep 2
shot s8-page-back

echo "### STEP 3: airplane mode and relaunch"
adb shell svc wifi disable || true
adb shell svc data disable || true
adb shell am force-stop $P; sleep 2
adb shell am start -W -n $P/.MainActivity; sleep 8
shot s9-offline-relaunch
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 5

echo "### STEP 4: more menu and verify files"
python3 scripts/ui.py tap "المزيد" || true
sleep 3
shot s10-more-menu
python3 scripts/ui.py tap "إعادة التحقق" || python3 scripts/ui.py tap "تحقق" || true
sleep 6
shot s11-verify-result

echo "### STEP 5: failure path - cut the network in the middle of the download"
adb shell pm clear $P >/dev/null 2>&1 || true
adb shell am start -W -n $P/.MainActivity; sleep 8
shot s12-fresh-install-again
python3 scripts/ui.py tap "تنزيل" || python3 scripts/ui.py tap "تحميل" || true
sleep 8
adb shell svc wifi disable || true
adb shell svc data disable || true
sleep 25
shot s13-network-cut-error
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 8
shot s14-after-network-back
python3 scripts/ui.py tap "إعادة المحاولة" || python3 scripts/ui.py tap "حاول" || python3 scripts/ui.py tap "تنزيل" || true
sleep 45
shot s15-retry-result

echo "### LOGS"
adb logcat -d -v time > out/logcat.txt 2>/dev/null || true
adb shell dumpsys activity top > out/activity-top.txt 2>/dev/null || true
adb shell run-as $P ls -R /data/data/$P/files 2>/dev/null | head -50 > out/files.txt || true
ls -l out
