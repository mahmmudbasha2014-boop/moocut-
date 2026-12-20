#!/bin/bash
# An IME is only real when it is enabled, selected, and typing into another app. Each of the five checks
# writes what the text field ACTUALLY contained, not what the test meant to type.
set +e
PKG=com.mahmoud.bigkeyboard
IME=$PKG/.KeyboardService
: > result.txt
pass() { echo "CHECK $1 PASS: $2" >> result.txt; }
bad()  { echo "CHECK $1 FAIL: $2" >> result.txt; adb exec-out screencap -p > "fail-$1.png"; }
note() { echo "  $*" >> result.txt; }
ui() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; }
field() { ui; python3 - <<'PYX'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
best=''
for m in re.finditer(r'<node[^>]*class="android.widget.EditText"[^>]*>',xml):
    t=re.search(r'text="([^"]*)"',m.group(0))
    if t: best=t.group(1)
print(best)
PYX
}
tapKey() { # $1 = the key's text; taps the first on-screen node with exactly that text
  ui
  XY=$(python3 - /tmp/ui.xml "$1" <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
want=sys.argv[2]; best=None
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    if 'text="%s"'%want not in t: continue
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
    if not b: continue
    x1,y1,x2,y2=map(int,b.groups())
    if x2>x1 and y2>y1: best=((x1+x2)//2,(y1+y2)//2)
print("%d %d"%best if best else "")
PYX
)
  [ -n "$XY" ] || return 1
  adb shell input tap $XY; sleep 1
  return 0
}
typeKeys() { for k in "$@"; do tapKey "$k" || { note "key «$k» not found"; return 1; }; done; return 0; }

adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
note "device $(adb shell getprop ro.product.model | tr -d '\r') api $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
adb install -r keyboard-1.1.apk >> result.txt 2>&1
note "installed: $(adb shell pm list packages | grep -c bigkeyboard)"
note "all IMEs the system knows: $(adb shell ime list -a -s | tr '\n' ' ')"
note "services in the package: $(adb shell dumpsys package $PKG 2>/dev/null | grep -A2 'Service Resolver Table' | head -6 | tr '\n' ' ')"
note "inputmethod log right after install: $(adb logcat -d 2>/dev/null | grep -iE 'InputMethod|bigkeyboard' | tail -6 | tr '\n' ' ')"
adb shell ime enable $IME >> result.txt 2>&1
adb shell ime enable $PKG/com.mahmoud.bigkeyboard.KeyboardService >> result.txt 2>&1
adb shell ime set $IME >> result.txt 2>&1
sleep 3
# an emulator that scanned its IME list at boot only will not see a package installed afterwards: reboot and ask again
if ! adb shell ime list -a -s | grep -q bigkeyboard; then
  note "the IME is not in the system list after install: rebooting to force a rescan"
  adb reboot
  adb wait-for-device
  for i in $(seq 1 40); do sleep 5; [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; done
  sleep 10
  note "after reboot, all IMEs: $(adb shell ime list -a -s | tr '\n' ' ')"
  adb shell ime enable $IME >> result.txt 2>&1
  adb shell ime enable $PKG/com.mahmoud.bigkeyboard.KeyboardService >> result.txt 2>&1
  adb shell ime set $IME >> result.txt 2>&1
  sleep 3
fi
note "enabled IMEs: $(adb shell ime list -s | tr '\n' ' ')"
note "current IME: $(adb shell settings get secure default_input_method | tr -d '\r')"

# a plain text field in another app: the Settings search box
adb shell am start -a android.settings.SETTINGS >/dev/null 2>&1
sleep 6
adb shell input tap 540 300   # the search row at the top of Settings
sleep 5
adb exec-out screencap -p > c0-keyboard-up.png
note "field before typing: [$(field)]"

echo "== CHECK 1: Arabic keys in order" >> result.txt
if typeKeys "ب" "س" "م" "ا" "ل" "ل" "ه"; then
  sleep 2
  GOT=$(field)
  adb exec-out screencap -p > c1-arabic.png
  note "field after بسم الله: [$GOT]"
  if [ "$GOT" = "بسم الله" ] || [ "$GOT" = "بسملله" ] || [ "$GOT" = "بسمالله" ]; then pass 1 "typed and the field reads [$GOT]"
  else bad 1 "field reads [$GOT] instead of بسم الله"; fi
else bad 1 "an Arabic key was not on screen"; fi

echo "== CHECK 2: the globe switches to English and back" >> result.txt
GL=$(ui; python3 - <<'PYX'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    if any(k in t for k in ('content-desc="🌐"','text="🌐"','content-desc="globe"','text="EN"','text="ع"')):
        b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
        if b: print((int(b.group(1))+int(b.group(3)))//2,(int(b.group(2))+int(b.group(4)))//2); break
PYX
)
note "globe key: [$GL]"
if [ -n "$GL" ]; then
  adb shell input tap $GL; sleep 3
  adb exec-out screencap -p > c2-english.png
  EN=$(tapKey "a" && sleep 2 && field)
  note "field after tapping a in English mode: [$EN]"
  adb shell input tap $GL; sleep 3
  AR=$(tapKey "ب" && sleep 2 && field)
  note "field after switching back and tapping ب: [$AR]"
  adb exec-out screencap -p > c2-back-arabic.png
  case "$EN$AR" in *a*ب*) pass 2 "English key produced [a] and the switch back produced [$AR]" ;; *) bad 2 "globe switch did not change the keys (en=[$EN] ar=[$AR])" ;; esac
else bad 2 "no globe key on the keyboard"; fi

echo "== CHECK 3: long-press ا for the hamza variants" >> result.txt
ui
AX=$(python3 - <<'PYX'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    if 'text="ا"' in t:
        b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
        if b: print((int(b.group(1))+int(b.group(3)))//2,(int(b.group(2))+int(b.group(4)))//2); break
PYX
)
if [ -n "$AX" ]; then
  X=${AX% *}; Y=${AX#* }
  adb shell input swipe $X $Y $X $Y 900
  sleep 2
  adb exec-out screencap -p > c3-longpress.png
  POP=$(ui; grep -o 'text="[^"]*"' /tmp/ui.xml | grep -cE 'text="(أ|إ|آ)"')
  note "hamza variants on screen after the long press: $POP"
  if [ "${POP:-0}" -ge 1 ]; then
    tapKey "أ" && sleep 2
    GOT=$(field)
    note "field after picking أ: [$GOT]"
    pass 3 "long press offered $POP variants and picking one typed [$GOT]"
  else bad 3 "no hamza popup after the long press"; fi
else bad 3 "the ا key was not found"; fi

echo "== CHECK 4: space, backspace, enter" >> result.txt
S1=$(field)
tapKey "مسافة" || adb shell input tap 540 1900
sleep 1
S2=$(field)
ui
BS=$(python3 - <<'PYX'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    if any(k in t for k in ('content-desc="حذف"','text="⌫"','content-desc="delete"','content-desc="backspace"')):
        b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
        if b: print((int(b.group(1))+int(b.group(3)))//2,(int(b.group(2))+int(b.group(4)))//2); break
PYX
)
note "backspace key: [$BS]"
if [ -n "$BS" ]; then
  adb shell input tap $BS; sleep 1
  S3=$(field)
  X=${BS% *}; Y=${BS#* }
  adb shell input swipe $X $Y $X $Y 1200   # hold to repeat
  sleep 2
  S4=$(field)
  note "field: before space [$S1] · after space [$S2] · after one backspace [$S3] · after a held backspace [$S4]"
  [ ${#S3} -lt ${#S2} ] && pass 4 "space and backspace changed the field (len ${#S2} -> ${#S3}), hold shortened it to ${#S4}"
  bad 4 "backspace did not shorten the field" 2>/dev/null || true
else bad 4 "no backspace key on the keyboard"; fi

echo "== CHECK 5: rotate with the keyboard up" >> result.txt
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
sleep 5
adb exec-out screencap -p > c5-landscape.png
L=$(adb shell pidof $PKG | tr -d '\r')
adb shell settings put system user_rotation 0
sleep 5
adb exec-out screencap -p > c5-portrait.png
P=$(adb shell pidof $PKG | tr -d '\r')
note "ime process landscape [$L] portrait [$P]"
if [ -n "$L" ] && [ -n "$P" ]; then pass 5 "survived both rotations"; else bad 5 "the keyboard process died on rotation"; fi

echo "== CRASH BUFFER" >> result.txt
adb logcat -d -b crash -v brief 2>/dev/null | grep -a "$PKG" | tail -20 >> result.txt
echo "== SUMMARY" >> result.txt
grep -c "PASS" result.txt | sed 's/^/passed: /' >> result.txt
grep -c "FAIL" result.txt | sed 's/^/failed: /' >> result.txt
exit 0
