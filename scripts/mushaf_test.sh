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
waitpages() {
  for i in $(seq 1 30); do
    e=$(empties); echo "  wait t=$((i*5))s empty=$e"
    if [ "$e" = "0" ]; then echo "  PAGES READY"; return 0; fi
    sleep 5
  done
  echo "  PAGES NOT READY"; return 1
}

echo "### STEP 0/1: clean install, first launch, page download"
adb uninstall $P >/dev/null 2>&1 || true
adb install -r app.apk
adb shell pm clear $P >/dev/null 2>&1 || true
adb logcat -c || true
adb shell am start -W -n $P/.MainActivity
sleep 3
shot s1-launch-3s
sleep 5
shot s2-launch-8s
waitpages
shot s3-after-download

echo "### STEP 2: page turns"
adb shell input swipe 900 1000 200 1000 300; sleep 3
adb shell input swipe 900 1000 200 1000 300; sleep 3
shot s4-page-forward
adb shell input swipe 200 1000 900 1000 300; sleep 3
shot s5-page-back

echo "### STEP 3: airplane mode and relaunch"
adb shell svc wifi disable || true
adb shell svc data disable || true
adb shell am force-stop $P; sleep 2
adb shell am start -W -n $P/.MainActivity; sleep 8
shot s6-offline-relaunch
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 6

echo "### STEP 4: more menu, verify files"
python3 scripts/ui.py tap "المزيد" || true
sleep 3
shot s7-more-menu
python3 scripts/ui.py tap "إعادة التحقق" || true
sleep 1
shot s8-verify-immediate
sleep 5
shot s9-verify-result

echo "### STEP 5: failure path - network cut in the middle"
adb shell pm clear $P >/dev/null 2>&1 || true
adb shell am start -W -n $P/.MainActivity
sleep 2
adb shell svc wifi disable || true
adb shell svc data disable || true
sleep 3
shot s10-cut-early
sleep 20
shot s11-cut-23s
sleep 15
shot s12-cut-38s
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 8
shot s13-network-back
python3 scripts/ui.py tap "إعادة المحاولة" || python3 scripts/ui.py tap "تنزيل" || python3 scripts/ui.py tap "حاول" || true
sleep 20
shot s14-retry-20s
waitpages
shot s15-after-retry

echo "### LOGS"
adb logcat -d -v time > out/logcat.txt 2>/dev/null || true
adb shell dumpsys activity top > out/activity-top.txt 2>/dev/null || true
ls -l out
