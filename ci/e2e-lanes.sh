#!/bin/bash
# Three video lanes on a real emulator, and a fourth one refused with a message instead of silently
# replacing a lane that is already on the timeline.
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
adb push /tmp/v1.mp4 /sdcard/Movies/v1.mp4 >> result-home.txt 2>&1
adb push /tmp/v2.mp4 /sdcard/Movies/v2.mp4 >> result-home.txt 2>&1
adb push /tmp/v3.mp4 /sdcard/Movies/v3.mp4 >> result-home.txt 2>&1
adb shell content call --uri content://media/external --method scan_volume --arg external_primary >> result-home.txt 2>&1
sleep 8
VID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep 'v1.mp4' | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2)
SVID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep 'v2.mp4' | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2)
TVID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep 'v3.mp4' | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2)
echo "base clip id [$VID] second [$SVID] third [$TVID]" >> result-home.txt
[ -z "$VID" ] && { echo "HARNESS_ERROR: no base clip in the media store" >> result-home.txt; exit 2; }

LANES="content://media/external/video/media/$SVID@1000,1500;content://media/external/video/media/$TVID@3000,1500;content://media/external/video/media/$SVID@6000,1500;content://media/external/video/media/$TVID@9000,1500"
echo "== LAUNCH with four lanes, the cap is three" >> result-home.txt
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_lanes '$LANES' --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
sleep 16
adb exec-out screencap -p > lanes.png

TEST_TOTAL=$((TEST_TOTAL+1))
dumpUi lanes
STATUS=$(python3 - /tmp/lanes.xml <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
best=''
for m in re.finditer(r'<node[^>]*text="([^"]*)"',xml):
    t=m.group(1)
    if 'مسارات' in t or 'شيل واحد' in t or 'مسار' in t: best=t
print(best)
PYX
)
echo "status text [$STATUS]" >> result-home.txt
case "$STATUS" in
  *"شيل واحد"*|*"الحد"*) echo "CHECK 1 PASS: a fourth lane is refused with [$STATUS]" >> result-home.txt ;;
  *) appFail "a fourth lane was not refused; the screen said [$STATUS]" ;;
esac

TEST_TOTAL=$((TEST_TOTAL+1))
INFO=$(python3 - /tmp/lanes.xml <<'PYX'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
lines=[]
for m in re.finditer(r'<node[^>]*text="([^"]*)"',xml):
    t=m.group(1)
    if 'مسار' in t and ('←' in t or ':' in t): lines.append(t)
print(" | ".join(lines))
PYX
)
echo "lane info [$INFO]" >> result-home.txt
case "$INFO" in
  *"مسار ٣"*) echo "CHECK 2 PASS: the info line lists three lanes [$INFO]" >> result-home.txt ;;
  *"مسار ٢"*) echo "CHECK 2 FAIL: only two lanes on the info line [$INFO]" >> result-home.txt; APP_FAIL=$((APP_FAIL+1)) ;;
  *) echo "CHECK 2 FAIL: the info line does not list the lanes [$INFO]" >> result-home.txt; APP_FAIL=$((APP_FAIL+1)) ;;
esac

summary
cat result-home.txt
