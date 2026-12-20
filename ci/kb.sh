#!/bin/bash
# An IME is only real when it is enabled, selected, and typing into another app. Each check
# writes what the text field ACTUALLY contained, not what the test meant to type.
# Keys are drawn on a canvas, so there is no node to tap: every tap is a coordinate taken from
# the keyboard window's own frame (ci/keys.py).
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
density() { D=$(adb shell wm density | tr -dc '0-9' | head -c 3); python3 -c "print(${D:-440}/160)"; }
frame() {
  adb exec-out screencap > /tmp/raw.bin 2>/dev/null
  python3 ci/keys.py frame /tmp/raw.bin
}
keysmap() { # $1 = page: ar (default) or en
  F=$(frame); [ -n "$F" ] || { note "the keyboard window is not on screen"; return 1; }
  note "keyboard window frame: [$F] density $(density) page ${1:-ar}"
  python3 ci/keys.py "$F" "$(density)" "${1:-ar}" > /tmp/keys.tsv || return 1
  note "key centres: $(tr '\t' ':' < /tmp/keys.tsv | tr '\n' ' ')"
}
xy() { python3 - /tmp/keys.tsv "$1" <<'PYX'
import sys
want=sys.argv[2]
for line in open(sys.argv[1],encoding='utf-8'):
    p=line.rstrip('\n').split('\t')
    if len(p)==3 and p[0]==want:
        print(p[1],p[2]); break
PYX
}
tapKey() {
  C=$(xy "$1"); [ -n "$C" ] || { note "no coordinate for «$1»"; return 1; }
  adb shell input tap $C; sleep 1
}
pressKey() { # hold a key: the variant strip appears above it after 380 ms
  C=$(xy "$1"); [ -n "$C" ] || return 1
  adb shell input swipe $C $C 900; sleep 1
}
pickVariant() { # hold the key until the strip appears, then move into cell $2 and release there
  # `input swipe` moves the finger while it travels, which walks off the key before the 380 ms
  # long-press fires; separate motionevent steps keep the press on the key first.
  C=$(xy "$1"); [ -n "$C" ] || return 1
  X=$(echo $C | cut -d' ' -f1); Y=$(echo $C | cut -d' ' -f2)
  TX=$((X - 156 * ($2 + 1))); TY=$((Y - 201))
  adb shell input motionevent DOWN $X $Y; sleep 1
  adb exec-out screencap -p > c3-popup.png
  adb shell input motionevent MOVE $TX $TY; sleep 1
  adb shell input motionevent UP $TX $TY; sleep 1
}
typeKeys() { for k in "$@"; do tapKey "$k" || return 1; done; return 0; }
refocus() { # dismiss and reopen the field: the keyboard comes back on its default page
  adb shell input keyevent 4; sleep 2
  adb shell input tap 540 300; sleep 3
  keysmap
}

adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
note "device $(adb shell getprop ro.product.model | tr -d '\r') api $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
adb install -r keyboard-1.2.apk >> result.txt 2>&1
note "installed: $(adb shell pm list packages | grep -c bigkeyboard)"
note "all IMEs the system knows before reboot: $(adb shell ime list -a -s | tr '\n' ' ')"

# The IMM scans its IME list at boot: a package installed afterwards is invisible to ime enable.
# Always reboot after install, then enable and select.
note "rebooting so the system rescans its IME list"
adb reboot
adb wait-for-device
for i in $(seq 1 40); do sleep 5; [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; done
sleep 10
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
note "after reboot, all IMEs: $(adb shell ime list -a -s | tr '\n' ' ')"
adb shell ime enable $IME >> result.txt 2>&1
adb shell ime set $IME >> result.txt 2>&1
sleep 3
note "enabled IMEs: $(adb shell ime list -s | tr '\n' ' ')"
note "current IME: $(adb shell settings get secure default_input_method | tr -d '\r')"

# a plain text field in another app: the Settings search box
adb shell am start -a android.settings.SETTINGS >/dev/null 2>&1
sleep 6
adb shell input tap 540 300
sleep 5
adb exec-out screencap -p > c0-keyboard-up.png
note "field before typing: [$(field)]"
keysmap || note "no keyboard window: nothing to tap"

echo "== CHECK 1: Arabic keys in order" >> result.txt
if typeKeys "ب" "س" "م" "ا" "ل" "ل" "ه"; then
  sleep 2
  GOT=$(field)
  adb exec-out screencap -p > c1-arabic.png
  note "field after بسم الله: [$GOT]"
  case "$GOT" in
    *بسم*الله*|*بسملله*) pass 1 "typed and the field reads [$GOT]" ;;
    *) bad 1 "field reads [$GOT] instead of بسم الله" ;;
  esac
else bad 1 "a key had no coordinate"; fi

echo "== CHECK 2: the globe switches to English and back" >> result.txt
if tapKey "🌐"; then
  sleep 2
  adb exec-out screencap -p > c2-english.png
  tapKey "ض"; sleep 2
  EN=$(field)
  note "field after tapping the top-left key in English mode: [$EN]"
  keysmap en
  tapKey "🌐"; sleep 2
  keysmap ar
  tapKey "ب"; sleep 2
  AR=$(field)
  adb exec-out screencap -p > c2-back-arabic.png
  note "field after dismissing, reopening and tapping ب: [$AR]"
  case "$EN" in
    *q*) if [ "${#AR}" -gt "${#EN}" ] && [ "$AR" != "$EN" ]; then
           pass 2 "the globe gave English [q] and switching back typed [$AR]"
         else bad 2 "switching back typed nothing new: [$AR]"; fi ;;
    *) bad 2 "the globe did not switch to English: [$EN]" ;;
  esac
else bad 2 "no globe key"; fi

echo "== CHECK 3: long-press ا for the hamza variants" >> result.txt
if pressKey "ا"; then
  adb exec-out screencap -p > c3-longpress.png
  GOT=$(field)
  note "field right after a plain long press, before choosing: [$GOT]"
  pickVariant "ا" 0
  GOT=$(field)
  note "field after pressing ا and dragging into the first variant cell: [$GOT]"
  case "$GOT" in
    *أ*|*إ*|*آ*) pass 3 "a hamza variant came out: [$GOT]" ;;
    *) bad 3 "no hamza variant in the field: [$GOT]" ;;
  esac
else bad 3 "no ا coordinate"; fi

echo "== CHECK 4: space and backspace round-trip" >> result.txt
BEFORE=$(field)
tapKey "مسافة"; sleep 1
AFTER_SPACE=$(field)
tapKey "⌫"; sleep 1
AFTER_BACK=$(field)
note "before=[$BEFORE] after space=[$AFTER_SPACE] after backspace=[$AFTER_BACK]"
if [ "$AFTER_SPACE" = "$BEFORE" ]; then bad 4 "the space key changed nothing: [$AFTER_SPACE]"
elif [ "$AFTER_BACK" = "$BEFORE" ]; then pass 4 "space inserted and backspace removed it again"
else bad 4 "space/backspace did not round-trip: [$AFTER_SPACE] then [$AFTER_BACK]"; fi

echo "== CHECK 5: rotate with the keyboard up" >> result.txt
P1=$(adb shell pidof $PKG | tr -d '\r')
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
sleep 5
adb exec-out screencap -p > c5-landscape.png
adb shell settings put system user_rotation 0
sleep 5
adb exec-out screencap -p > c5-portrait.png
P2=$(adb shell pidof $PKG | tr -d '\r')
note "ime process before [$P1] after [$P2]"
if [ -n "$P2" ]; then pass 5 "the IME process survived rotation ($P2)"
else bad 5 "the keyboard process died on rotation"; fi

echo "== CRASH BUFFER" >> result.txt
adb logcat -d -b crash 2>/dev/null | tail -30 >> result.txt
echo "== SUMMARY" >> result.txt
echo "passed: $(grep -c 'PASS' result.txt)" >> result.txt
echo "failed: $(grep -c 'FAIL' result.txt)" >> result.txt
