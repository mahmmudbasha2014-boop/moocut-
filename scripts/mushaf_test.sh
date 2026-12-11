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

echo "### clean install and first launch"
adb uninstall $P >/dev/null 2>&1 || true
adb install -r app.apk
adb shell pm clear $P >/dev/null 2>&1 || true
adb logcat -c || true
adb shell am start -W -n $P/.MainActivity
for i in $(seq 1 24); do
  sleep 5
  e=$(empties); echo "t=$((i*5))s empty=$e"
  [ "$i" = "2" ] && shot d1-10s
  [ "$e" = "0" ] && { echo "PAGES READY"; break; }
done
shot d2-after-wait

echo "### storage after download"
adb root >/dev/null 2>&1 || true
sleep 3
adb shell du -a /data/data/$P 2>/dev/null | sort -n | tail -15 > out/files.txt || true
adb shell ls -la /data/data/$P/files 2>/dev/null >> out/files.txt || true
cat out/files.txt || true
adb shell run-as $P ls -R /data/data/$P/files 2>/dev/null | head -40 >> out/files.txt || true

echo "### restart after the download"
adb shell am force-stop $P; sleep 2
adb shell am start -W -n $P/.MainActivity; sleep 8
shot d3-after-restart
adb shell input tap 40 556
sleep 4
shot d4-tap-first-page
adb shell input swipe 900 1000 200 1000 300; sleep 3
shot d5-swipe

echo "### verify files message, captured immediately"
python3 scripts/ui.py tap "المزيد" || true
sleep 2
shot d6-more
python3 scripts/ui.py tap "إعادة التحقق" || true
adb exec-out screencap -p > out/d7-verify-instant.png 2>/dev/null || true
sleep 1
shot d8-verify-1s
sleep 4
shot d9-verify-5s

echo "### LOGS"
adb logcat -d -v time > out/logcat.txt 2>/dev/null || true
grep -a "instinct.mushaf" out/logcat.txt | tail -80 > out/applog.txt 2>/dev/null || true
ls -l out
