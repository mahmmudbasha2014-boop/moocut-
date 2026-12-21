#!/bin/bash
# The linear experiment: base clip and lane clip appended INSIDE ONE sequence, one after the other.
# If the lane clip reaches the file this way, the sequential path works and the parallel composition
# (one sequence per lane, played together) is what drops the lanes. If it does not reach the file
# either, the lane item itself is wrong and the composition is innocent.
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
for n in 1 2; do adb push /tmp/v$n.mp4 /sdcard/Movies/v$n.mp4 >> result-home.txt 2>&1; done
adb shell content call --uri content://media/external --method scan_volume --arg external_primary >> result-home.txt 2>&1
sleep 10
id_of() { adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep "$1" | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2; }
VID=$(id_of 'v1.mp4'); SVID=$(id_of 'v2.mp4')
echo "base [$VID] lane clip [$SVID]" >> result-home.txt
[ -z "$VID" ] && harnessFail "no base clip in the media store"
[ -z "$SVID" ] && harnessFail "no lane clip in the media store"

# one lane, starting at 0 so its item list is the clip alone with no transparent padding in front
LANES="content://media/external/video/media/$SVID@0,1500"
EXTRA=""
[ "$LANE_AUDIO" = "1" ] && EXTRA="--ez mt_demo_linear_audio true"
echo "lane audio kept [$LANE_AUDIO]" >> result-home.txt
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_lanes '$LANES' --ez mt_demo_linear true $EXTRA --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
sleep 18
adb exec-out screencap -p > linear-timeline.png
dumpUi lb
echo "lane text on screen: $(python3 - /tmp/lb.xml <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
best=''
for m in re.finditer(r'<node[^>]*text="([^"]*)"',xml):
    t=m.group(1)
    if 'مسار' in t: best=t
print(best.replace('&#10;',' / '))
PYX
)" >> result-home.txt

exportNow /tmp/out-lin.mp4
# The first run's export file appeared and then vanished, and the whole-device logcat grep was drowned by
# other apps' "Caused by" lines, so the reason was not in the artifact. Read this app's own lines only.
PID=$(adb shell pidof com.mahmoud.videoeditor 2>/dev/null | tr -d '\r' | awk '{print $1}')
echo "app pid after export [$PID]" >> result-home.txt
if [ -n "$PID" ]; then
  adb logcat -d --pid="$PID" -v brief 2>/dev/null | grep -aiE "MOOCUT|Export|Transformer|Exception|Codec|Graph|Compositor|FATAL" | tail -150 >> result-home.txt
else
  adb logcat -d -v brief 2>/dev/null | grep -aE "AndroidRuntime|FATAL EXCEPTION|com.mahmoud.videoeditor" | tail -80 >> result-home.txt
fi
adb shell run-as com.mahmoud.videoeditor ls -l cache >> result-home.txt 2>&1
dumpUi ux
echo "app screen after export [$(grep -o 'text="[^"]*"' /tmp/ux.xml | head -10 | tr '\n' ' ')]" >> result-home.txt

dur() { ffprobe -v error -show_entries format=duration -of csv=p=0 "$1" 2>/dev/null | cut -d. -f1; }
isnum() { case "$1" in ''|none|None|nan|NaN|-1) return 1;; esac; python3 -c "import sys;sys.exit(0 if float(sys.argv[1])>=0 else 1)" "$1"; }
DBASE=$(dur /tmp/v1.mp4); DOUT=$(dur /tmp/out-lin.mp4)
echo "duration base clip = ${DBASE:-none} s (source: ffprobe /tmp/v1.mp4)" >> result-home.txt
echo "duration export     = ${DOUT:-none} s (source: ffprobe /tmp/out-lin.mp4)" >> result-home.txt

# CHECK 1: the linear file is longer than the base clip, i.e. the lane item was actually appended
TEST_TOTAL=$((TEST_TOTAL+1))
if ! isnum "$DBASE" || ! isnum "$DOUT"; then
  echo "CHECK 1 FAIL: no duration to read (base=${DBASE:-none} export=${DOUT:-none}) — a missing number is a failure" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
elif python3 -c "import sys;sys.exit(0 if float(sys.argv[2])>=float(sys.argv[1])+1.0 else 1)" "$DBASE" "$DOUT"; then
  echo "CHECK 1 PASS: the export is longer than the base clip, so the lane item was appended (base ${DBASE}s, export ${DOUT}s, sources ffprobe /tmp/v1.mp4 and /tmp/out-lin.mp4)" >> result-home.txt
else
  echo "CHECK 1 FAIL: the export is not longer than the base clip, the lane item never reached the file (base ${DBASE}s, export ${DOUT}s, sources ffprobe /tmp/v1.mp4 and /tmp/out-lin.mp4)" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
fi

# CHECK 2: the pixels after the base clip ends are the lane clip, not the base again
frame() { ffmpeg -v error -y -ss "$2" -i "$1" -frames:v 1 -vf scale=640:360 "/tmp/f_$3.png" 2>>result-home.txt; }
ssim() { ffmpeg -v info -i "$1" -i "$2" -lavfi ssim -f null - 2>&1 | grep -o 'All:[0-9.]*' | head -1 | cut -d: -f2; }
T=$(python3 -c "print(max(0.2,float('${DBASE:-0}')+0.75))" 2>/dev/null)
echo "frame time after the base clip ends = ${T:-none} s" >> result-home.txt
frame /tmp/out-lin.mp4 "$T" lin
frame /tmp/v2.mp4 0.75 lane
SL=$(ssim /tmp/f_lin.png /tmp/f_lane.png)
echo "SSIM export@${T}s vs lane clip@0.75s = ${SL:-none} (source: /tmp/f_lin.png vs /tmp/f_lane.png)" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
if ! isnum "$SL"; then
  echo "CHECK 2 FAIL: no SSIM value (${SL:-none}) — a missing number is a failure" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
elif python3 -c "import sys;sys.exit(0 if float(sys.argv[1])>0.85 else 1)" "$SL"; then
  echo "CHECK 2 PASS: the lane clip is in the file after the base clip (SSIM $SL, source /tmp/f_lin.png vs /tmp/f_lane.png)" >> result-home.txt
else
  echo "CHECK 2 FAIL: the lane clip is not in the file after the base clip (SSIM $SL, source /tmp/f_lin.png vs /tmp/f_lane.png)" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
fi

summary
cat result-home.txt
