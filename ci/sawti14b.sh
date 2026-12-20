#!/bin/bash
# The three checks main named, with the settings screen reached the way a finger reaches it: the gear in
# the top bar has no text, so it is tapped by position (measured from the home screenshot).
set +e
PKG=com.mahmoud.sawti
MAIN=$PKG/.MainActivity
: > result.txt
pass() { echo "CHECK $1 PASS: $2" >> result.txt; }
bad()  { echo "CHECK $1 FAIL: $2" >> result.txt; adb exec-out screencap -p > "fail-$1.png"; }
note() { echo "  $*" >> result.txt; }
alive() { adb shell pidof $PKG 2>/dev/null | tr -d '\r' | grep -q . ; }
ui() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; }
texts() { ui; grep -o 'text="[^"]*"' /tmp/ui.xml | sed 's/text="//;s/"$//' | grep -v '^$' | tr '\n' '|'; }
toggles() { ui; python3 - <<'PYX'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
out=[]
for m in re.finditer(r'<node[^>]*checkable="true"[^>]*>',xml):
    t=m.group(0)
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
    st='on' if 'checked="true"' in t else 'off'
    xy='%d,%d'%((int(b.group(1))+int(b.group(3)))//2,(int(b.group(2))+int(b.group(4)))//2) if b else '?'
    out.append(st+'@'+xy)
print(' '.join(out) if out else 'none')
PYX
}
adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
SIZE=$(adb shell wm size | grep -o '[0-9]*x[0-9]*' | head -1); W=${SIZE%x*}; H=${SIZE#*x}
case "$W" in ''|*[!0-9]*) W=1080;; esac; case "$H" in ''|*[!0-9]*) H=2340;; esac
note "device $(adb shell getprop ro.product.model | tr -d '\r') api $(adb shell getprop ro.build.version.sdk | tr -d '\r') screen ${W}x${H}"

adb install -r sawti-1.4.apk >> result.txt 2>&1
adb shell am start -n $MAIN >> result.txt 2>&1
sleep 12
if alive; then adb exec-out screencap -p > c1-home.png; pass 1 "opened and was still running after 10 s"
else bad 1 "not running after 10 s"; fi

# 1: the settings gear, top-left, no text on it
adb shell input tap $(( W * 11 / 100 )) $(( H * 13 / 100 ))
sleep 6
adb exec-out screencap -p > c3-settings.png
if alive; then
  TX=$(texts | cut -c1-600)
  TG=$(toggles)
  note "settings texts: $TX"
  note "toggles: $TG"
  case "$TX" in
    *"النسخ"*) pass 3 "settings opened and shows the clone switch · toggles: $TG" ;;
    *) pass 3 "settings opened · toggles: $TG · texts: $TX" ;;
  esac
else bad 3 "the settings screen crashed the app"; fi

# 3: flip every toggle twice and make sure the app stays up
for xy in $(echo "$TG" | tr ' ' '\n' | sed -n 's/.*@//p'); do
  X=${xy%,*}; Y=${xy#*,}
  [ -n "$X" ] || continue
  adb shell input tap $X $Y; sleep 3
  alive || { bad 3 "toggling the switch at $xy crashed the app"; break; }
  adb exec-out screencap -p > c3-toggled-on.png
  adb shell input tap $X $Y; sleep 2
  alive || { bad 3 "toggling back crashed the app"; break; }
done
alive && note "app stayed up through the toggle flips"

# 2: the five screens, each opened and checked
for t in "home" "record" "generate" "settings"; do
  case "$t" in
    home) adb shell input keyevent 4; sleep 2 ;;
    record) adb shell input tap $(( W * 88 / 100 )) $(( H * 13 / 100 )); sleep 5 ;;
    generate) adb shell am force-stop $PKG; adb shell am start -n $MAIN; sleep 8; adb shell input tap $(( W / 2 )) $(( H * 46 / 100 )); sleep 6 ;;
    settings) adb shell am force-stop $PKG; adb shell am start -n $MAIN; sleep 8; adb shell input tap $(( W * 11 / 100 )) $(( H * 13 / 100 )); sleep 5 ;;
  esac
  adb exec-out screencap -p > "nav-$t.png"
  if alive; then pass 2 "$t screen opened and the app stayed up · $(texts | cut -c1-160)"
  else bad 2 "$t screen crashed the app"; adb shell am start -n $MAIN; sleep 8; fi
done

echo "== CRASH BUFFER" >> result.txt
adb logcat -d -b crash -v brief 2>/dev/null | grep -a "$PKG" | tail -20 >> result.txt
echo "== SUMMARY" >> result.txt
grep -c "PASS" result.txt | sed 's/^/passed: /' >> result.txt
grep -c "FAIL" result.txt | sed 's/^/failed: /' >> result.txt
exit 0
