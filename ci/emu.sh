#!/bin/bash
# Installs the trial build on a fresh emulator and walks the five tabs. The crash this build fixes came
# from one preferences key holding two types, so the last step seeds exactly that state and relaunches.
set +e
PKG=app.mahmoud.downloader.trial
ACT=$PKG/app.mahmoud.downloader.Main
: > result.txt
fail() {
  echo "FAIL: $*" | tee -a result.txt
  adb exec-out screencap -p > failure.png
  # a screenshot alone cannot tell a crash from a missed tap: keep the crash itself
  adb logcat -d -v brief | grep -aE "FATAL EXCEPTION|AndroidRuntime|ClassCastException|$PKG" | tail -60 >> result.txt
  exit 1
}
adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
echo "== INSTALL" >> result.txt
adb install -r app/build/outputs/apk/debug/app-debug.apk >> result.txt 2>&1 || fail "install failed"
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS 2>/dev/null
echo "== LAUNCH" >> result.txt
adb shell am start -n $ACT >> result.txt 2>&1 || fail "could not start the app"
sleep 15
adb shell pidof $PKG > /tmp/pid || true
[ -s /tmp/pid ] || fail "the app is not running after launch"
adb exec-out screencap -p > home.png
tapTab() { # $1 = tab text, $2 = screenshot
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
  XY=$(python3 - /tmp/ui.xml "$1" <<'PY'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
want=sys.argv[2]
best=None
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    if ('text="%s"'%want) not in t and ('content-desc="%s"'%want) not in t: continue
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
    if not b: continue
    x1,y1,x2,y2=map(int,b.groups())
    if x2>x1 and y2>y1: best=((x1+x2)//2,(y1+y2)//2)
print("%d %d"%best if best else "")
PY
)
  echo "tab $1 -> [$XY]" >> result.txt
  [ -n "$XY" ] || return 1
  adb shell input tap $XY
  sleep 6
  adb exec-out screencap -p > "$2"
  adb shell pidof $PKG > /tmp/pid || true
  [ -s /tmp/pid ] || fail "the app died on tab $1"
}
tapTab "التنزيلات" downloads.png || echo "downloads tab not found by text" >> result.txt
tapTab "ملفاتي" files.png || echo "files tab not found by text" >> result.txt
tapTab "المزيد" settings.png || echo "settings tab not found by text" >> result.txt
tapTab "الرئيسية" home2.png || echo "home tab not found by text" >> result.txt
# the crash state: a subscriptions string under the key the subtitle toggle used to read as a boolean
echo "== SEED THE OLD KEY" >> result.txt
adb shell am force-stop $PKG
adb shell "run-as $PKG mkdir -p shared_prefs" >> result.txt 2>&1
adb shell "run-as $PKG sh -c 'printf \"<?xml version=\\\"1.0\\\" encoding=\\\"utf-8\\\" standalone=\\\"yes\\\" ?>\\n<map>\\n    <string name=\\\"subs\\\">[{\\\"id\\\":\\\"c1\\\",\\\"name\\\":\\\"channel\\\"}]</string>\\n</map>\\n\" > shared_prefs/matube.xml'" >> result.txt 2>&1
adb shell "run-as $PKG cat shared_prefs/matube.xml" >> result.txt 2>&1
adb shell am start -n $ACT >> result.txt 2>&1
sleep 15
adb shell pidof $PKG > /tmp/pid || true
[ -s /tmp/pid ] || fail "the app crashed with the old subs key present"
adb exec-out screencap -p > after-seed.png
tapTab "المزيد" settings-after-seed.png || echo "settings tab not found after seeding" >> result.txt
echo "PASS" >> result.txt
exit 0
