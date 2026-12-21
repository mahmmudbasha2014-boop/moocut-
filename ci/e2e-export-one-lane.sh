#!/bin/bash
# Two video lanes on the timeline, then a real export, then the frames of the exported file.
# The lanes on screen prove nothing until the file itself shows the second and third clip over the base.
set +e
. "$(dirname "$0")/lib.sh"
adb root >/dev/null 2>&1 || true
sleep 6
adb wait-for-device
for g in hide_error_dialogs:1 window_animation_scale:0 transition_animation_scale:0 animator_duration_scale:0; do
  adb shell settings put global "${g%%:*}" "${g##*:}" >/dev/null 2>&1
done
echo "== INSTALL" > result-home.txt
adb install -r app/build/outputs/apk/debug/app-debug.apk >> result-home.txt 2>&1
adb shell pm grant com.mahmoud.videoeditor android.permission.READ_MEDIA_VIDEO >> result-home.txt 2>&1
adb shell mkdir -p /sdcard/Movies >> result-home.txt 2>&1
for n in 1 2 3; do adb push /tmp/v$n.mp4 /sdcard/Movies/v$n.mp4 >> result-home.txt 2>&1; done
adb shell content call --uri content://media/external --method scan_volume --arg external_primary >> result-home.txt 2>&1
sleep 10
id_of() { adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep "$1" | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2; }
VID=$(id_of 'v1.mp4'); SVID=$(id_of 'v2.mp4'); TVID=$(id_of 'v3.mp4')
echo "base [$VID] lane2 clip [$SVID] lane3 clip [$TVID]" >> result-home.txt
[ -z "$VID" ] && harnessFail "no base clip in the media store"
[ -z "$SVID" ] && harnessFail "no second clip in the media store"

# two lanes: the second clip at 1 s for 1.5 s, the third clip at 3 s for 1.5 s
LANES="content://media/external/video/media/$SVID@0,1500"
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_lanes '$LANES' --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
sleep 18
adb exec-out screencap -p > lanes-before-export.png
dumpUi lb
LANETEXT=$(python3 - /tmp/lb.xml <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
best=''
for m in re.finditer(r'<node[^>]*text="([^"]*)"',xml):
    t=m.group(1)
    if t.count('مسار')>=1 and '←' in t: best=t
print(best.replace('&#10;',' / '))
PYX
)
echo "lanes on screen [$LANETEXT]" >> result-home.txt

exportNow /tmp/out-lanes.mp4
# which path the export actually took, and anything the transformer refused
adb logcat -d -v brief 2>/dev/null | grep -aE "MOOCUTPATH|MOOCUTLANE|MOOCUTAUDIO|ExportException|E/Transformer|Composition" | tail -40 >> result-home.txt

# one lane that starts at 0, so its sequence has no transparent padding at all: if this lane does not
# reach the file either, the composition is not compositing; if it does, the padding is the culprit.
frame() { ffmpeg -v error -y -ss "$2" -i "$1" -frames:v 1 -vf scale=640:360 "/tmp/f_$3.png" 2>>result-home.txt; }
frame /tmp/out-lanes.mp4 0.5 out05
frame /tmp/out-lanes.mp4 0.5 out15
frame /tmp/out-lanes.mp4 2.0 out35
frame /tmp/v1.mp4 0.5 base05
frame /tmp/v1.mp4 0.5 base15
frame /tmp/v1.mp4 2.0 base35
# -v info, not -v error: the ssim filter prints its line at info level, and silencing it made the
# number look absent. A number that is absent is a failure below, never a pass.
ssim() { ffmpeg -v info -i "$1" -i "$2" -lavfi ssim -f null - 2>&1 | grep -o 'All:[0-9.]*' | head -1 | cut -d: -f2; }
isnum() { case "$1" in ''|none|None|nan|NaN) return 1;; esac; python3 -c "import sys;sys.exit(0 if float(sys.argv[1])>=0 else 1)" "$1"; }
S05=$(ssim /tmp/f_out05.png /tmp/f_base05.png)
S15=$(ssim /tmp/f_out15.png /tmp/f_base15.png)
S35=$(ssim /tmp/f_out35.png /tmp/f_base35.png)
echo "SSIM out05 vs base05 = ${S05:-none} (source: /tmp/f_out05.png vs /tmp/f_base05.png)" >> result-home.txt
echo "SSIM out15 vs base15 = ${S15:-none} (source: /tmp/f_out15.png vs /tmp/f_base15.png)" >> result-home.txt
echo "SSIM out35 vs base35 = ${S35:-none} (source: /tmp/f_out35.png vs /tmp/f_base35.png)" >> result-home.txt

TEST_TOTAL=$((TEST_TOTAL+1))
if ! isnum "$S05" || ! isnum "$S15"; then
  echo "CHECK 1 FAIL: no SSIM value to read (base=${S05:-none} lane=${S15:-none}) — a missing number is a failure, not a pass" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
elif python3 -c "import sys;sys.exit(0 if float(sys.argv[1])>0.85 and float(sys.argv[2])<0.75 else 1)" "$S05" "$S15"; then
  echo "CHECK 1 PASS: the lane over the base at 0.5 s differs (SSIM $S05, source /tmp/f_out05.png vs /tmp/f_base05.png) and the lane differs at 1.5 s (SSIM $S15, source /tmp/f_out15.png vs /tmp/f_base15.png)" >> result-home.txt
else
  echo "CHECK 1 FAIL: base 0.5 s SSIM $S05, lane 1.5 s SSIM $S15 (sources /tmp/f_out05.png, /tmp/f_out15.png vs the base clip frames)" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
fi

TEST_TOTAL=$((TEST_TOTAL+1))
if ! isnum "$S35"; then
  echo "CHECK 2 FAIL: no SSIM value at 3.5 s (${S35:-none}) — a missing number is a failure" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
elif python3 -c "import sys;sys.exit(0 if float(sys.argv[1])<0.75 else 1)" "$S35"; then
  echo "CHECK 2 PASS: the second lane is over the base at 3.5 s (SSIM $S35, source /tmp/f_out35.png vs /tmp/f_base35.png)" >> result-home.txt
else
  echo "CHECK 2 FAIL: the second lane is not in the export at 3.5 s (SSIM $S35, source /tmp/f_out35.png vs /tmp/f_base35.png)" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
fi

summary
cat result-home.txt
