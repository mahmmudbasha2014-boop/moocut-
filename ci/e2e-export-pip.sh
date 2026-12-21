#!/bin/bash
# The compositor probe: does the lane sequence reach the frame at all?
# The app is asked (debug flag only) to draw every sequence except the base as a 35% box in the
# top-right corner, with its colours inverted so the box cannot be mistaken for base footage.
# Two exports: the lane sequence last in the composition, then first, so z-order is covered either way.
# A missing number is a failure, never a pass.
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

LANES="content://media/external/video/media/$SVID@0,1500"
frame() { ffmpeg -v error -y -ss "$2" -i "$1" -frames:v 1 -vf scale=640:360 "/tmp/f_$3.png" 2>>result-home.txt; }
ssim() { ffmpeg -v info -i "$1" -i "$2" -lavfi ssim -f null - 2>&1 | grep -o 'All:[0-9.]*' | head -1 | cut -d: -f2; }
isnum() { case "$1" in ''|none|None|nan|NaN|-1) return 1;; esac; python3 -c "import sys;sys.exit(0 if float(sys.argv[1])>=0 else 1)" "$1"; }
# mean absolute pixel difference over the top-right quadrant, where the probe box is drawn
quad() {
  python3 - "$1" "$2" <<'PYX'
import sys,subprocess
def raw(p):
    return subprocess.run(['ffmpeg','-v','error','-i',p,'-f','rawvideo','-pix_fmt','rgb24','-'],capture_output=True).stdout
a=raw(sys.argv[1]); b=raw(sys.argv[2]); w,h=640,360
if len(a)<w*h*3 or len(b)<w*h*3:
    print('-1'); raise SystemExit
tot=0; n=0
for y in range(0,h//2):
    for x in range(w//2,w):
        i=(y*w+x)*3
        tot+=abs(a[i]-b[i])+abs(a[i+1]-b[i+1])+abs(a[i+2]-b[i+2]); n+=3
print(round(tot/max(1,n),2))
PYX
}

frame /tmp/v1.mp4 0.5 base

variant() { # $1 tag, $2 extra am flags
  adb shell am force-stop com.mahmoud.videoeditor >> result-home.txt 2>&1
  sleep 3
  echo "== VARIANT $1 flags [$2]" >> result-home.txt
  adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_lanes '$LANES' --ez mt_demo_pip true $2 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
  sleep 16
  adb exec-out screencap -p > pip-$1-timeline.png
  exportNow /tmp/out-$1.mp4
  adb exec-out screencap -p > export-$1.png
  PID=$(adb shell pidof com.mahmoud.videoeditor 2>/dev/null | tr -d '\r' | awk '{print $1}')
  adb logcat -d --pid="$PID" -v brief 2>/dev/null | grep -aiE "MOOCUT|Export|Exception|Compositor|Graph" | tail -40 >> result-home.txt
  frame /tmp/out-$1.mp4 0.5 $1
  Q=$(quad /tmp/f_$1.png /tmp/f_base.png)
  S=$(ssim /tmp/f_$1.png /tmp/f_base.png)
  echo "quadrant diff $1 = ${Q:-none} (source: /tmp/f_$1.png vs /tmp/f_base.png, top-right quadrant 0.5s)" >> result-home.txt
  echo "SSIM $1 vs base = ${S:-none} (source: /tmp/f_$1.png vs /tmp/f_base.png at 0.5s)" >> result-home.txt
  TEST_TOTAL=$((TEST_TOTAL+1))
  if ! isnum "$Q"; then
    echo "CHECK $1 FAIL: no quadrant number (${Q:-none}) — a missing number is a failure" >> result-home.txt
    APP_FAIL=$((APP_FAIL+1))
  elif python3 -c "import sys;sys.exit(0 if float(sys.argv[1])>25 else 1)" "$Q"; then
    echo "CHECK $1 PASS: the box is in the frame (quadrant diff $Q, SSIM ${S:-none}; source /tmp/f_$1.png vs /tmp/f_base.png)" >> result-home.txt
  else
    echo "CHECK $1 FAIL: nothing drawn over the base in that corner (quadrant diff $Q, SSIM ${S:-none}; source /tmp/f_$1.png vs /tmp/f_base.png)" >> result-home.txt
    APP_FAIL=$((APP_FAIL+1))
  fi
}

variant last ""
variant first "--ez mt_demo_pip_first true"
summary
cat result-home.txt
