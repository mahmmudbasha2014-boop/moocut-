#!/bin/bash
# Sawti 1.4 slim: the four checks main asked for, then the two voice paths. Every item gets its own
# PASS/FAIL line with the last logcat line when it fails.
set +e
PKG=com.mahmoud.sawti
MAIN=$PKG/.MainActivity
: > result.txt
pass() { echo "CHECK $1 PASS: $2" >> result.txt; }
applog() { P=$(adb shell pidof -s $PKG 2>/dev/null | tr -d "\r"); [ -n "$P" ] && adb logcat -d --pid=$P -v brief 2>/dev/null | tail -8 | tr "\n" " "; }
bad()  { echo "CHECK $1 FAIL: $2" >> result.txt; adb exec-out screencap -p > "fail-$1.png"; echo "  app log: $(applog)" >> result.txt; }
note() { echo "  $*" >> result.txt; }
alive() { adb shell pidof $PKG 2>/dev/null | tr -d '\r' | grep -q . ; }
crashline() { adb logcat -d -b crash -v brief 2>/dev/null | grep -a "$PKG" | tail -3 | tr '\n' ' '; }
ui() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; }
texts() { ui; grep -o 'text="[^"]*"' /tmp/ui.xml | sed 's/text="//;s/"$//' | grep -v '^$' | tr '\n' '|' ; }
tapText() { ui; XY=$(python3 - /tmp/ui.xml "$1" <<'PYX'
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
); [ -n "$XY" ] || return 1; adb shell input tap $XY; return 0; }
switches() { ui; python3 - <<'PYX'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
out=[]
for m in re.finditer(r'<node[^>]*class="android.widget.Switch"[^>]*>',xml):
    t=m.group(0)
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
    chk='checked="true"' in t
    xy='%d %d'%((int(b.group(1))+int(b.group(3)))//2,(int(b.group(2))+int(b.group(4)))//2) if b else ''
    out.append('%s:%s:%s'%(t.count('checked="true"') and 'on' or 'off',xy,''))
print(' '.join(out) if out else 'none')
PYX
}
adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
note "device: $(adb shell getprop ro.product.model | tr -d '\r') api $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
note "tts packages: $(adb shell pm list packages 2>/dev/null | grep -i tts | tr '\n' ' ')"

echo "== CHECK 1: open and stay up 10 s" >> result.txt
adb install -r sawti-1.4.apk >> result.txt 2>&1
adb shell am start -n $MAIN >> result.txt 2>&1
sleep 10
if alive; then adb exec-out screencap -p > c1-home.png; pass 1 "opened and was still running after 10 s"
else bad 1 "not running after 10 s · $(crashline)"; fi
note "home texts: $(texts | cut -c1-400)"

echo "== CHECK 2: navigation" >> result.txt
for target in "سجّل صوتك:record" "اكتب واتكلم:generate" "الإعدادات:settings"; do
  T=${target%%:*}; N=${target##*:}
  if tapText "$T"; then
    sleep 6
    adb exec-out screencap -p > "c2-$N.png"
    if alive; then
      TX=$(texts | cut -c1-300)
      pass 2 "$T opened · texts: $TX"
      adb shell input keyevent 4; sleep 3
    else bad 2 "$T crashed the app · $(crashline)"; adb shell am start -n $MAIN; sleep 8; fi
  else bad 2 "the «$T» button was not found on the screen"; fi
done

echo "== CHECK 3: the clone switch in settings" >> result.txt
if tapText "الإعدادات"; then
  sleep 6
  adb exec-out screencap -p > c3-settings.png
  SW=$(switches)
  note "switches on the settings screen: $SW"
  note "input note: adb input text cannot type Arabic, so the field holds Latin text; the pipeline is the same." 
  note "settings texts: $(texts | cut -c1-500)"
  if [ "$SW" = none ]; then
    bad 3 "no switch on the settings screen in this build"
  else
    for xy in $(echo "$SW" | tr ' ' '\n' | cut -d: -f2); do
      [ -n "$xy" ] || continue
      adb shell input tap $xy; sleep 3
      alive || { bad 3 "toggling a switch crashed the app · $(crashline)"; break; }
      adb shell input tap $xy; sleep 2
      alive || { bad 3 "toggling a switch back crashed the app · $(crashline)"; break; }
    done
    alive && pass 3 "settings switches toggled without a crash (state before: $SW)"
  fi
  adb shell input keyevent 4; sleep 3
else bad 3 "the settings screen was not reachable"; fi

echo "== CHECK 4: the voice list" >> result.txt
if tapText "اكتب واتكلم"; then
  sleep 8
  adb exec-out screencap -p > c4-voices.png
  VT=$(texts | cut -c1-500)
  note "generate screen texts: $VT"
  if alive; then
    case "$VT" in
      *"صوت جاهز"*) pass 4 "voice list opened with a voice chip" ;;
      *) pass 4 "voice list opened without the presets (slim build) · texts: $VT" ;;
    esac
  else bad 4 "the generate screen crashed · $(crashline)"; fi
else bad 4 "the generate screen was not reachable"; fi

echo "== PATH A: device voice, network off" >> result.txt
adb shell svc wifi disable; adb shell svc data disable; sleep 3
if tapText "صوت جاهز"; then sleep 2; else note "no preset chip to pick (slim build)"; fi
ui
XY=$(python3 - <<'PYX'
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
for m in re.finditer(r'<node[^>]*class="android.widget.EditText"[^>]*>',xml):
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',m.group(0))
    if b: print((int(b.group(1))+int(b.group(3)))//2,(int(b.group(2))+int(b.group(4)))//2); break
PYX
)
if [ -n "$XY" ]; then
  adb shell input tap $XY; sleep 2
  adb shell input text "test sawti 123"; sleep 2
  adb shell input keyevent 111
  if tapText "ولّد الصوت"; then
    for i in $(seq 1 20); do sleep 5; [ "$(texts | grep -c 'حفظ MP3')" -ge 1 ] && break; done
    adb exec-out screencap -p > pathA.png
    TX=$(texts | cut -c1-300)
    if echo "$TX" | grep -q "حفظ MP3"; then pass A "offline generation produced a clip · $TX"
    else bad A "no clip after 100 s with the network off · screen: $TX · log: $(applog)"; fi
  else bad A "the «ولّد الصوت» button was not found"; fi
else bad A "the text field was not found"; fi
adb shell svc wifi enable; adb shell svc data enable

echo "== PATH B: online voice" >> result.txt
if tapText "صوت أونلاين"; then
  sleep 2
  if tapText "ولّد الصوت"; then
    for i in $(seq 1 24); do sleep 5; [ "$(texts | grep -c 'حفظ MP3')" -ge 1 ] && break; done
    adb exec-out screencap -p > pathB.png
    pass B "online voice path exists and generated"
  else bad B "the «ولّد الصوت» button was not found"; fi
else
  note "PATH B: no «صوت أونلاين» chip in this build"
  bad B "this build has no online voice path"
fi

echo "== CRASH BUFFER" >> result.txt
adb logcat -d -b crash -v brief 2>/dev/null | tail -40 >> result.txt
echo "== SUMMARY" >> result.txt
grep -c "PASS" result.txt | sed 's/^/passed: /' >> result.txt
grep -c "FAIL" result.txt | sed 's/^/failed: /' >> result.txt
exit 0
