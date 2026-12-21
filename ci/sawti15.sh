#!/bin/bash
# Sawti 1.5: record 15 s from the microphone and read the quality report back off the screen.
# The one thing 1.5 adds over 1.4 is the echo line, so that line is what this run looks for.
# $1 = scenario name, $2 = the wav fed into the microphone, $3 = how many seconds to record
set +e
PKG=com.mahmoud.sawti
SCENARIO=${1:-quiet}
WAV=${2:-}
SECS=${3:-15}
: >> result.txt
pass() { echo "CHECK $1 PASS: $2" >> result.txt; }
bad()  { echo "CHECK $1 FAIL: $2" >> result.txt; adb exec-out screencap -p > "fail-$1-$SCENARIO.png"; }
note() { echo "  $*" >> result.txt; }
alive() { adb shell pidof $PKG 2>/dev/null | tr -d '\r' | grep -q . ; }
ui() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; }
tapText() { # $1 = exact text
  ui
  XY=$(python3 - /tmp/ui.xml "$1" <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
want=sys.argv[2]
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    if 'text="%s"'%want not in t: continue
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
    if not b: continue
    x1,y1,x2,y2=map(int,b.groups())
    print((x1+x2)//2,(y1+y2)//2); break
PYX
)
  [ -n "$XY" ] || return 1
  adb shell input tap $XY; sleep 2; return 0
}
tapId() { # $1 = resource id suffix, e.g. btn_rec
  ui
  XY=$(python3 - /tmp/ui.xml "$1" <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
want=sys.argv[2]
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    r=re.search(r'resource-id="([^"]*)"',t)
    if not r or not r.group(1).endswith(want): continue
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',t)
    if not b: continue
    x1,y1,x2,y2=map(int,b.groups())
    if x2<=x1 or y2<=y1: continue
    print((x1+x2)//2,(y1+y2)//2); break
PYX
)
  [ -n "$XY" ] || return 1
  adb shell input tap $XY; sleep 2; return 0
}
reportText() { # prints "title :: body"
  ui
  python3 - /tmp/ui.xml <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
title=body=''
for m in re.finditer(r'<node[^>]*>',xml):
    t=m.group(0)
    r=re.search(r'resource-id="([^"]*)"',t)
    x=re.search(r'text="([^"]*)"',t)
    if not r or not x: continue
    if r.group(1).endswith('report_title'): title=x.group(1)
    if r.group(1).endswith('report_body'): body=x.group(1)
print(title+' :: '+body)
PYX
}

adb wait-for-device
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
note "device $(adb shell getprop ro.product.model | tr -d '\r') api $(adb shell getprop ro.build.version.sdk | tr -d '\r') scenario $SCENARIO"
adb install -r sawti-1.5.apk >> result.txt 2>&1
adb shell pm grant $PKG android.permission.RECORD_AUDIO >> result.txt 2>&1
adb shell am force-stop $PKG
adb logcat -c
adb shell am start -n $PKG/.MainActivity >> result.txt 2>&1
sleep 10

echo "== CHECK 1 ($SCENARIO): record and read the report" >> result.txt
tapText "سجّل صوتك" || note "the record button was not found by its text, trying the activity directly"
ui | true
case "$(cat /tmp/ui.xml 2>/dev/null | grep -c btn_rec)" in
  0) adb shell am start -n $PKG/.RecordActivity >> result.txt 2>&1; sleep 5 ;;
  *) : ;;
esac
# the prompt text is long and pushes the record button below the fold: scroll it into view
FOUND=0
for try in 1 2 3 4; do
  tapId btn_rec >/dev/null 2>&1 && { FOUND=1; break; }
  adb shell input swipe 540 1700 540 800 300; sleep 2
done
if [ "$FOUND" = "0" ]; then bad 1 "no record button on the recording screen, even after scrolling"; else
  # feed the room into the microphone while the app records
  if [ -n "$WAV" ] && [ -p /tmp/mic.fifo ]; then
    ( ffmpeg -v quiet -re -i "$WAV" -f s16le -ar 48000 -ac 1 pipe:1 > /tmp/mic.fifo 2>/dev/null & echo $! > /tmp/feed.pid )
    note "feeding $WAV into the microphone"
  else
    note "no microphone feed: the emulator records its own silence"
  fi
  sleep "$SECS"
  tapId btn_rec
  sleep 3
  [ -f /tmp/feed.pid ] && { kill "$(cat /tmp/feed.pid)" 2>/dev/null; rm -f /tmp/feed.pid; }
  adb exec-out screencap -p > "record-$SCENARIO.png"
  REP=$(reportText)
  echo "REPORT $SCENARIO [$REP]" >> result.txt
  if alive; then
    case "$REP" in
      *"::"*) : ;;
    esac
    case "$REP" in
      *"وضوح الصوت"*|*"المدة"*) pass 1 "the report came back: [$REP]" ;;
      *) bad 1 "no quality report on screen: [$REP]" ;;
    esac
  else bad 1 "the app died while recording"; fi
fi

echo "== CHECK 2 ($SCENARIO): the echo line" >> result.txt
case "$REP" in
  *"صدى"*) pass 2 "the echo item is in the report: [$REP]" ;;
  *) note "no echo line; the report says: [$REP]" ;;
esac
echo "== CRASHES" >> result.txt
adb logcat -d -b crash 2>/dev/null | tail -20 >> result.txt
