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
LANES="content://media/external/video/media/$SVID@1000,1500;content://media/external/video/media/$TVID@3000,1500"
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

# frames: the base alone at 0.5 s, the second lane over it at 1.5 s, the third at 3.5 s
frame() { ffmpeg -v error -y -ss "$2" -i "$1" -frames:v 1 -vf scale=640:360 "/tmp/f_$3.png" 2>>result-home.txt; }
frame /tmp/out-lanes.mp4 0.5 out05
frame /tmp/out-lanes.mp4 1.5 out15
frame /tmp/out-lanes.mp4 3.5 out35
frame /tmp/v1.mp4 0.5 base05
frame /tmp/v1.mp4 1.5 base15
frame /tmp/v1.mp4 3.5 base35
ssim() { ffmpeg -v error -i "$1" -i "$2" -lavfi ssim -f null - 2>&1 | grep -o 'All:[0-9.]*' | head -1 | cut -d: -f2; }
S05=$(ssim /tmp/f_out05.png /tmp/f_base05.png)
S15=$(ssim /tmp/f_out15.png /tmp/f_base15.png)
S35=$(ssim /tmp/f_out35.png /tmp/f_base35.png)
echo "SSIM out05 vs base05 = ${S05:-none} (source: /tmp/f_out05.png vs /tmp/f_base05.png)" >> result-home.txt
echo "SSIM out15 vs base15 = ${S15:-none} (source: /tmp/f_out15.png vs /tmp/f_base15.png)" >> result-home.txt
echo "SSIM out35 vs base35 = ${S35:-none} (source: /tmp/f_out35.png vs /tmp/f_base35.png)" >> result-home.txt

TEST_TOTAL=$((TEST_TOTAL+1))
python3 - "${S05:-0}" "${S15:-0}" <<'PYX' && echo "CHECK 1 PASS: the export shows the base at 0.5 s and a different picture under the lane at 1.5 s (SSIM ${S05:-0} vs ${S15:-0})" >> result-home.txt || { echo "CHECK 1 FAIL: the export does not show the lane (SSIM ${S05:-0} base vs ${S15:-0} lane)" >> result-home.txt; APP_FAIL=$((APP_FAIL+1)); }
import sys
base, lane = float(sys.argv[1]), float(sys.argv[2])
raise SystemExit(0 if base > 0.85 and lane < 0.75 else 1)
PYX

TEST_TOTAL=$((TEST_TOTAL+1))
python3 - "${S35:-0}" <<'PYX' && echo "CHECK 2 PASS: the third lane is over the base at 3.5 s (SSIM ${S35:-0})" >> result-home.txt || { echo "CHECK 2 FAIL: the third lane is not in the export at 3.5 s (SSIM ${S35:-0})" >> result-home.txt; APP_FAIL=$((APP_FAIL+1)); }
import sys
raise SystemExit(0 if float(sys.argv[1]) < 0.75 else 1)
PYX

summary
cat result-home.txt
