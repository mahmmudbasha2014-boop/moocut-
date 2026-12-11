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
has() { python3 scripts/ui.py has "$1" >/dev/null 2>&1 && echo yes || echo no; }

echo "### STEP 1: uninstall 2.6.0 first, then install 2.6.1"
adb uninstall $P >/dev/null 2>&1 || true
adb shell pm list packages $P || true
adb install -r app.apk
adb shell dumpsys package $P | grep -E "versionName|versionCode" | head -2
adb logcat -c || true

echo "### STEP 2: first launch, wait for a real 100%"
adb shell am start -W -n $P/.MainActivity
ok=no
for i in $(seq 1 36); do
  sleep 5
  e=$(empties); p=$(has "١٠٠٪"); s=$(has "تنزيل صفحات المصحف")
  echo "t=$((i*5))s empty=$e pct100=$p sheet=$s"
  [ "$i" = "2" ] && shot e1-10s
  [ "$i" = "6" ] && shot e2-30s
  if [ "$s" = "no" ] && [ "$e" = "0" ]; then ok=yes; echo "READY at $((i*5))s"; break; fi
done
shot e3-after-download
echo "RESULT download: ready=$ok empty=$(empties)"

echo "### STEP 3: turn three pages"
adb shell input swipe 280 320 40 320 250; sleep 4
shot e4-page2
adb shell input swipe 280 320 40 320 250; sleep 4
shot e5-page3
adb shell input swipe 280 320 40 320 250; sleep 4
shot e6-page4

echo "### STEP 3b: thumbnail strip after turning pages and coming back"
adb shell input swipe 40 320 280 320 250; sleep 4
shot e6b-strip-back
echo "empty slots in the strip: $(empties)"
adb exec-out screencap -p > out/e6c-strip-only.png 2>/dev/null || true

echo "### STEP 4: airplane mode, close, reopen"
adb shell svc wifi disable || true
adb shell svc data disable || true
adb shell am force-stop $P; sleep 3
adb shell am start -W -n $P/.MainActivity; sleep 10
shot e7-offline-reopen
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 8

echo "### STEP 5: verify files message"
python3 scripts/ui.py tap "المزيد" || true
sleep 2
shot e8-more
python3 scripts/ui.py tap "إعادة التحقق" || true
adb exec-out screencap -p > out/e9-verify-instant.png 2>/dev/null || true
sleep 2
adb exec-out screencap -p > out/e9b-verify-2s.png 2>/dev/null || true
shot e10-verify-1s
sleep 3
adb exec-out screencap -p > out/e11b-verify-5s.png 2>/dev/null || true
shot e11-verify-5s

echo "### STEP 6: failure path"
adb shell pm clear $P >/dev/null 2>&1 || true
adb shell am start -W -n $P/.MainActivity
sleep 3
adb shell svc wifi disable || true
adb shell svc data disable || true
sleep 20
shot e12-cut
adb shell svc wifi enable || true
adb shell svc data enable || true
sleep 10
shot e13-network-back
python3 scripts/ui.py tap "إعادة المحاولة" || true
sleep 30
shot e14-after-retry
for i in $(seq 1 12); do sleep 5; e=$(empties); [ "$e" = "0" ] && { echo "READY after retry at $((i*5))s"; break; }; done
shot e15-final

echo "### STEP 7: diagnostics if the pages are still empty"
if [ "$(empties)" != "0" ]; then
  python3 scripts/ui.py tap "المزيد" || true
  sleep 2
  shot e16-more-again
  python3 scripts/ui.py tap "تشخيص" || true
  sleep 3
  shot e17-diagnostics
fi

echo "### LOGS"
adb logcat -d -v time > out/logcat.txt 2>/dev/null || true
grep -a "instinct.mushaf" out/logcat.txt | tail -120 > out/applog.txt 2>/dev/null || true
ls -l out
