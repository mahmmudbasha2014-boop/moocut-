#!/bin/bash
# Sawti 1.2 on a fresh emulator. Two voice paths, kept apart on purpose: the phone's own voice works
# offline, the online voice does not. Every step writes PASS/FAIL with its reason to result.txt.
set +e
PKG=com.mahmoud.sawti
MAIN=$PKG/.MainActivity
: > result.txt
step=0
pass() { echo "STEP $step PASS: $*" >> result.txt; }
bad()  { echo "STEP $step FAIL: $*" >> result.txt; adb exec-out screencap -p > "fail-step$step.png"; }
note() { echo "  $*" >> result.txt; }
alive() { adb shell pidof $PKG 2>/dev/null | tr -d '\r' | grep -q . ; }
crashed() { adb logcat -d -b crash -v brief 2>/dev/null | grep -q "$PKG" ; }
ui() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; }
tapText() {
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
  adb shell input tap $XY
  return 0
}
hasText() { ui; python3 - /tmp/ui.xml "$1" <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
print("yes" if 'text="%s"'%sys.argv[2] in xml else "no")
PYX
}
enabledText() { ui; python3 - /tmp/ui.xml "$1" <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
key='text="%s"'%sys.argv[2]
i=xml.find(key)
if i<0: print("missing"); raise SystemExit
seg=xml[max(0,i-300):i]
print("no" if 'enabled="false"' in seg else "yes")
PYX
}
textFieldXY() { ui; python3 - /tmp/ui.xml <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
for m in re.finditer(r'<node[^>]*class="android.widget.EditText"[^>]*>',xml):
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',m.group(0))
    if b:
        x1,y1,x2,y2=map(int,b.groups()); print((x1+x2)//2,(y1+y2)//2); break
PYX
}
typeText() { # $1 = text
  XY=$(textFieldXY)
  [ -n "$XY" ] || return 1
  adb shell input tap $XY; sleep 2
  adb shell input keyevent KEYCODE_MOVE_END
  for k in $(seq 1 12); do adb shell input keyevent 67 >/dev/null 2>&1; done
  adb shell input text "$1"; sleep 2
  adb shell input keyevent 111
  return 0
}

adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
note "device: $(adb shell getprop ro.product.model | tr -d '\r') api $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
note "tts packages: $(adb shell pm list packages 2>/dev/null | grep -i tts | tr '\n' ' ')"
note "default synth: $(adb shell settings get secure tts_default_synth | tr -d '\r')"

step=1
adb install -r sawti-1.2.apk >> result.txt 2>&1
adb shell am start -n $MAIN >> result.txt 2>&1
sleep 12
if alive && ! crashed; then adb exec-out screencap -p > s1-home.png; pass "opened to the home screen"
else bad "did not open"; adb logcat -d -b crash -v brief | tail -40 >> result.txt; fi

step=2
if tapText "اكتب واتكلم"; then
  sleep 8
  adb exec-out screencap -p > s2-voices.png
  note "voices on screen: $(ui; grep -o 'text="[^"]*"' /tmp/ui.xml | sed 's/text=//' | tr '\n' ' ' | cut -c1-600)"
  CHIP=$(hasText "صوت جاهز"); NET=$(hasText "صوت أونلاين")
  ARABIC=$(hasText "مش لاقي بيانات العربي")
  note "device chip: $CHIP · online chip: $NET · arabic-data warning: $ARABIC"
  if [ "$ARABIC" = yes ]; then note "ENVIRONMENT: no Arabic voice data on this emulator (not an app defect)"; fi
  if [ "$CHIP" = yes ] || [ "$NET" = yes ]; then pass "voice list is populated (device=$CHIP online=$NET)"; else bad "no voice chip on screen"; fi
else bad "the «اكتب واتكلم» button was not found"; fi

step=3
# PATH A: the phone's own voice, with the network off
typeText "السلام عليكم، ده اختبار للتطبيق"
CHIP=$(hasText "صوت جاهز")
if [ "$CHIP" = yes ] && tapText "صوت جاهز"; then
  sleep 2
  adb shell svc wifi disable; adb shell svc data disable; sleep 3
  if tapText "ولّد الصوت"; then
    for i in $(seq 1 20); do sleep 5; [ "$(enabledText "حفظ WAV")" = yes ] && break; done
    adb exec-out screencap -p > s3a-device.png
    if [ "$(enabledText "حفظ WAV")" = yes ]; then pass "PATH A device voice: generated with the network off"
    else bad "PATH A device voice: no clip after 100 s"; adb logcat -d | grep -aE "sawti|TextToSpeech|TTS" | tail -40 >> result.txt; fi
  else bad "PATH A: the «ولّد الصوت» button was not found"; fi
else
  note "PATH A skipped: no device voice chip on this emulator"
  bad "PATH A device voice: not offered by this emulator (environment, not the app)"
fi

step=4
# PATH B: the online voice. Not offline, and reported on its own line.
adb shell svc wifi enable; adb shell svc data enable; sleep 6
if tapText "صوت أونلاين"; then
  sleep 2
  typeText "السلام عليكم، ده اختبار للتطبيق"
  if tapText "ولّد الصوت"; then
    for i in $(seq 1 24); do sleep 5; [ "$(enabledText "حفظ MP3")" = yes ] && break; done
    adb exec-out screencap -p > s4-online.png
    if [ "$(enabledText "حفظ MP3")" = yes ]; then pass "PATH B online voice: generated with the network on"
    else bad "PATH B online voice: no clip after 120 s"; adb logcat -d | grep -aE "sawti|NetTts|translate_tts" | tail -40 >> result.txt; fi
  else bad "PATH B: the «ولّد الصوت» button was not found"; fi
else bad "PATH B: the «صوت أونلاين» chip was not found"; fi

step=5
adb exec-out screencap -p > s5-play-before.png
adb shell input tap 540 700; sleep 3
adb exec-out screencap -p > s5-play-after.png
D=$(python3 -c "
a=open('s5-play-before.png','rb').read(); b=open('s5-play-after.png','rb').read()
print('same' if a==b else 'different')")
note "screen after the play tap: $D"
[ "$D" = different ] && pass "the player reacted to the play tap" || bad "nothing changed on screen after play"

step=6
if tapText "حفظ MP3"; then
  sleep 30
  adb shell content query --uri content://media/external/audio/media --projection _display_name:relative_path:_size 2>/dev/null | grep -i "\.mp3" >> result.txt
  N=$(adb shell content query --uri content://media/external/audio/media --projection _display_name 2>/dev/null | grep -ci "\.mp3")
  adb exec-out screencap -p > s6-mp3.png
  [ "${N:-0}" -ge 1 ] && pass "MP3 export landed in the media store ($N)" || bad "no .mp3 in the media store"
else bad "the «حفظ MP3» button was not found"; fi

step=7
W=$(enabledText "حفظ WAV")
if [ "$W" = yes ]; then
  if tapText "حفظ WAV"; then
    sleep 10
    adb shell content query --uri content://media/external/audio/media --projection _display_name:relative_path:_size 2>/dev/null | grep -i "\.wav" >> result.txt
    N=$(adb shell content query --uri content://media/external/audio/media --projection _display_name 2>/dev/null | grep -ci "\.wav")
    adb exec-out screencap -p > s7-wav.png
    [ "${N:-0}" -ge 1 ] && pass "WAV export landed in the media store ($N)" || bad "no .wav in the media store"
  else bad "the «حفظ WAV» button was not found"; fi
else
  note "WAV button state: $W"
  bad "WAV export unavailable for this voice path (the online voice produces MP3 only)"
fi

step=8
if tapText "مشاركة"; then
  sleep 6
  adb exec-out screencap -p > s8-share.png
  ui
  SH=$(python3 -c "
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
print('yes' if ('android.intent.action.SEND' in xml or 'مشاركة عبر' in xml or 'Share with' in xml) else 'no')")
  note "share sheet detected: $SH"
  adb shell input keyevent 4; sleep 2
  [ "$SH" = yes ] && pass "the share sheet opened" || bad "no share sheet"
else bad "the «مشاركة» button was not found"; fi

step=9
adb shell am force-stop $PKG; sleep 2
adb shell am start -n $MAIN; sleep 8
adb shell pm grant $PKG android.permission.RECORD_AUDIO 2>/dev/null
if tapText "سجّل صوتك"; then
  sleep 6
  adb exec-out screencap -p > s9-record.png
  adb shell input tap 540 1500; sleep 20; adb shell input tap 540 1500; sleep 8
  adb exec-out screencap -p > s9-record-done.png
  if alive; then pass "recording screen opened and survived 20 s of recording"
  else bad "died during recording"; adb logcat -d -b crash -v brief | tail -40 >> result.txt; fi
else bad "the «سجّل صوتك» button was not found"; fi

echo "== SUMMARY" >> result.txt
grep -c "PASS" result.txt | sed 's/^/passed: /' >> result.txt
grep -c "FAIL" result.txt | sed 's/^/failed: /' >> result.txt
adb logcat -d -b crash -v brief 2>/dev/null | tail -60 >> result.txt
exit 0
