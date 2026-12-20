#!/bin/bash
# Sawti 1.0 on a fresh emulator, one TEST.md step at a time. Every step writes PASS/FAIL and its reason to
# result.txt, so a failure names the step instead of the app as a whole.
set +e
PKG=com.mahmoud.sawti
MAIN=$PKG/.MainActivity
: > result.txt
step=0
pass() { echo "STEP $step PASS: $*" >> result.txt; }
bad()  { echo "STEP $step FAIL: $*" >> result.txt; adb exec-out screencap -p > "fail-step$step.png"; }
note() { echo "  $*" >> result.txt; }
crashed() { adb logcat -d -b crash -v brief 2>/dev/null | grep -q "$PKG" ; }
alive() { adb shell pidof $PKG 2>/dev/null | tr -d '\r' | grep -q . ; }
ui() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; }
tapText() { # $1 = exact text -> prints nothing, taps its centre
  ui
  XY=$(python3 - /tmp/ui.xml "$1" <<'PY'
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
PY
)
  [ -n "$XY" ] || return 1
  adb shell input tap $XY
  return 0
}
hasText() { ui; python3 - /tmp/ui.xml "$1" <<'PY'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
print("yes" if 'text="%s"'%sys.argv[2] in xml else "no")
PY
}

adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
note "device: $(adb shell getprop ro.product.model | tr -d '\r') api $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
note "tts engines: $(adb shell pm list packages 2>/dev/null | grep -i tts | tr '\n' ' ')"
note "default synth: $(adb shell settings get secure tts_default_synth | tr -d '\r')"
note "arabic in engine: $(adb shell pm list packages 2>/dev/null | grep -c 'com.google.android.tts') google tts package(s)"

step=1
adb install -r sawti-1.1.apk >> result.txt 2>&1
adb shell am start -n $MAIN >> result.txt 2>&1
sleep 12
if alive && ! crashed; then
  adb exec-out screencap -p > s1-home.png
  pass "opened to the home screen"
else
  bad "did not open"; adb logcat -d -b crash -v brief | tail -40 >> result.txt
fi

step=2
if tapText "اكتب واتكلم"; then
  sleep 6
  adb exec-out screencap -p > s2-voices.png
  VOICES=$(hasText "صوت جاهز")
  ARABIC=$(hasText "محرك الصوت على الموبايل مش لاقي بيانات العربي. اضغط على الزرار اللي تحت ونزّل العربي، وبعدها ارجع للتطبيق.")
  OPENBTN=$(hasText "افتح إعدادات صوت الموبايل")
  OFFLINE=$(hasText "بيشتغل من غير نت")
  note "preset chip: $VOICES · arabic-missing message: $ARABIC · open-tts-settings button: $OPENBTN · offline label: $OFFLINE"
  if [ "$ARABIC" = yes ]; then
    note "ENVIRONMENT: this emulator has no Arabic voice data. Not an app failure."
    bad "voice list: emulator has no Arabic TTS data (environment, not the app)"
  elif [ "$VOICES" = yes ]; then pass "voice list shows a chip"
  else bad "no voice chip on screen"; fi
else
  bad "the «اكتب واتكلم» button was not found"
fi

step=3
ui
XY=$(python3 - /tmp/ui.xml <<'PY'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
for m in re.finditer(r'<node[^>]*class="android.widget.EditText"[^>]*>',xml):
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',m.group(0))
    if b:
        x1,y1,x2,y2=map(int,b.groups()); print((x1+x2)//2,(y1+y2)//2); break
PY
)
if [ -n "$XY" ]; then
  adb shell input tap $XY; sleep 2
  adb shell input text "السلام عليكم، ده اختبار للتطبيق"; sleep 3
  adb shell input keyevent 111  # ESC closes the keyboard
  adb shell svc wifi disable; adb shell svc data disable; sleep 3
  note "network: $(adb shell dumpsys connectivity | grep -m1 'Active default network' | tr -d '\r')"
  if tapText "ولّد الصوت"; then
    for i in $(seq 1 20); do sleep 5; [ "$(hasText "حفظ WAV")" = yes ] && break; done
    adb exec-out screencap -p > s3-generated.png
    if [ "$(hasText "حفظ WAV")" = yes ]; then pass "generated a clip with the network off"; else bad "no result card after 100 s"; adb logcat -d | grep -aE "sawti|TTS|TextToSpeech" | tail -40 >> result.txt; fi
  else bad "the «ولّد الصوت» button was not found"; fi
else bad "the text field was not found"; fi

step=4
adb exec-out screencap -p > s4-play-before.png
adb shell input tap 540 700; sleep 3
adb exec-out screencap -p > s4-play-after.png
if [ -s s4-play-before.png ] && [ -s s4-play-after.png ]; then
  D=$(python3 -c "
a=open('s4-play-before.png','rb').read(); b=open('s4-play-after.png','rb').read()
print('same' if a==b else 'different')")
  note "screen while playing: $D"
  [ "$D" = different ] && pass "the player reacted to the play tap" || bad "nothing changed on screen after play"
else bad "no screenshots for the play step"; fi

step=5
adb shell svc wifi enable; adb shell svc data enable; sleep 4
if tapText "حفظ WAV"; then
  sleep 8
  adb shell content query --uri content://media/external/audio/media --projection _display_name:relative_path:_size 2>/dev/null | grep -i "\.wav" >> result.txt
  N=$(adb shell content query --uri content://media/external/audio/media --projection _display_name 2>/dev/null | grep -ci "\.wav")
  adb exec-out screencap -p > s5-wav.png
  [ "${N:-0}" -ge 1 ] && pass "a .wav landed in the media store ($N)" || bad "no .wav in the media store"
else bad "the «حفظ WAV» button was not found"; fi

step=6
if tapText "حفظ MP3"; then
  sleep 25
  adb shell content query --uri content://media/external/audio/media --projection _display_name:relative_path:_size 2>/dev/null | grep -i "\.mp3" >> result.txt
  N=$(adb shell content query --uri content://media/external/audio/media --projection _display_name 2>/dev/null | grep -ci "\.mp3")
  adb exec-out screencap -p > s6-mp3.png
  [ "${N:-0}" -ge 1 ] && pass "a .mp3 landed in the media store ($N)" || bad "no .mp3 in the media store"
else bad "the «حفظ MP3» button was not found"; fi

step=7
if tapText "مشاركة"; then
  sleep 5
  adb exec-out screencap -p > s7-share.png
  SH=$(ui; python3 -c "
import re
xml=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
print('yes' if 'android.intent.action.SEND' in xml or 'مشاركة عبر' in xml or 'Share with' in xml or 'resolver' in xml.lower() else 'no')")
  note "share sheet detected: $SH"
  adb shell input keyevent 4; sleep 2
  [ "$SH" = yes ] && pass "the share sheet opened" || bad "no share sheet"
else bad "the «مشاركة» button was not found"; fi

step=8
adb shell am force-stop $PKG; sleep 2
adb shell am start -n $MAIN; sleep 8
adb shell pm grant $PKG android.permission.RECORD_AUDIO 2>/dev/null
if tapText "سجّل صوتك"; then
  sleep 6
  adb exec-out screencap -p > s8-record.png
  REC=$(hasText "إيقاف")
  note "record screen has a stop control: $REC"
  adb shell input tap 540 1500; sleep 20; adb shell input tap 540 1500; sleep 6
  adb exec-out screencap -p > s8-record-done.png
  if alive; then pass "recording screen opened and survived 20 s"; else bad "died during recording"; adb logcat -d -b crash -v brief | tail -40 >> result.txt; fi
else bad "the «سجّل صوتك» button was not found"; fi

echo "== SUMMARY" >> result.txt
grep -c "PASS" result.txt | sed 's/^/passed: /' >> result.txt
grep -c "FAIL" result.txt | sed 's/^/failed: /' >> result.txt
adb logcat -d -b crash -v brief 2>/dev/null | tail -60 >> result.txt
exit 0
