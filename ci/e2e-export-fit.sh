#!/bin/bash
# Does a lane clip COVER the canvas instead of sitting in black bars?
# A 9:16 base clip sets a 9:16 canvas; the lane clips are 16:9 and 1:1. For each one the exported
# frame where the lane covers everything is measured two ways:
#   edge black ratio   - the share of near-black pixels on the outer 6% of the frame; over 2% is a fail
#   centre brightness  - the mean level of the middle block; a black centre means the crop went to a
#                        corner instead of the middle, which the edge check alone cannot tell apart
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
for n in 1 2 3; do adb push /tmp/fit$n.mp4 /sdcard/Movies/fit$n.mp4 >> result-home.txt 2>&1; done
adb shell content call --uri content://media/external --method scan_volume --arg external_primary >> result-home.txt 2>&1
sleep 10
id_of() { adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep "$1" | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2; }
VID=$(id_of 'fit1.mp4'); W=$(id_of 'fit2.mp4'); S=$(id_of 'fit3.mp4')
echo "base 9:16 [$VID] wide 16:9 [$W] square 1:1 [$S]" >> result-home.txt
[ -z "$VID" ] && harnessFail "no 9:16 base clip in the media store"
[ -z "$W" ] && harnessFail "no 16:9 clip in the media store"
[ -z "$S" ] && harnessFail "no 1:1 clip in the media store"

measure() { # $1 png -> "blackRatio centreLevel"
  python3 - "$1" <<'PYX'
import sys,subprocess
d=subprocess.run(['ffmpeg','-v','error','-i',sys.argv[1],'-f','rawvideo','-pix_fmt','rgb24','-'],capture_output=True).stdout
w,h=1080,1920
if len(d)<w*h*3:
    print('-1 -1'); raise SystemExit
def dark(x,y):
    i=(y*w+x)*3
    return d[i]<18 and d[i+1]<18 and d[i+2]<18
edge=0; n=0
bx,by=int(w*0.06),int(h*0.06)
for y in range(0,h,4):
    for x in range(0,w,4):
        if x<bx or x>=w-bx or y<by or y>=h-by:
            n+=1
            if dark(x,y): edge+=1
cx0,cx1=int(w*0.35),int(w*0.65); cy0,cy1=int(h*0.35),int(h*0.65)
tot=0; m=0
for y in range(cy0,cy1,4):
    for x in range(cx0,cx1,4):
        i=(y*w+x)*3
        tot+=(d[i]+d[i+1]+d[i+2])/3.0; m+=1
print(round(100.0*edge/max(1,n),2), round(tot/max(1,m),1))
PYX
}
runFit() { # $1 tag, $2 lane clip id
  adb shell am force-stop com.mahmoud.videoeditor >> result-home.txt 2>&1; sleep 3
  adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_lanes 'content://media/external/video/media/$2@0,2000' --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
  sleep 16
  # The app deletes an export it refuses, so the file must be grabbed while it exists: a missing frame
  # then means "the export was refused", not "the harness could not read a file".
  BEFORE_F=$(adb shell run-as com.mahmoud.videoeditor ls cache 2>/dev/null | grep '^export-' | tr -d '\r' | tr '\n' ' ')
  ( for i in $(seq 1 90); do
      sleep 2
      for f in $(adb shell run-as com.mahmoud.videoeditor ls cache 2>/dev/null | grep '^export-' | tr -d '\r'); do
        case " $BEFORE_F " in *" $f "*) continue;; esac
        SZ=$(adb shell run-as com.mahmoud.videoeditor ls -l "cache/$f" 2>/dev/null | awk '{print $4}' | tr -dc '0-9')
        if [ "${SZ:-0}" -gt 50000 ]; then adb exec-out run-as com.mahmoud.videoeditor cat "cache/$f" > "/tmp/captured-$1.mp4" 2>/dev/null; exit 0; fi
      done
    done ) &
  CAPPER=$!
  exportNow /tmp/out-fit-$1.mp4
  kill $CAPPER 2>/dev/null; wait $CAPPER 2>/dev/null
  if [ -s "/tmp/captured-$1.mp4" ]; then
    echo "captured the export before the app could delete it: /tmp/captured-$1.mp4 $(wc -c < /tmp/captured-$1.mp4) bytes, duration $(ffprobe -v error -show_entries format=duration -of csv=p=0 /tmp/captured-$1.mp4 2>/dev/null)" >> result-home.txt
    [ -s "/tmp/out-fit-$1.mp4" ] || cp "/tmp/captured-$1.mp4" "/tmp/out-fit-$1.mp4"
  else
    echo "nothing was captured for $1 (source: a 2 s poll of run-as cache during the export)" >> result-home.txt
  fi
  adb exec-out screencap -p > fit-$1-screen.png
  # why an export was refused: the app logs its own numbers, and the screen says it in words
  FPID=$(adb shell pidof com.mahmoud.videoeditor 2>/dev/null | tr -d '\r' | awk '{print $1}')
  adb logcat -d --pid="$FPID" -v brief 2>/dev/null | grep -aiE "MOOCUTGATE|MOOCUTCOMP|MOOCUTPATH|Export|Exception" | tail -30 >> result-home.txt
  dumpUi fx
  echo "app screen after export [$1]: $(grep -o 'text="[^"]*"' /tmp/fx.xml | grep -v 'text=""' | head -8 | tr '\n' ' ')" >> result-home.txt
  ffmpeg -v error -y -ss 0.8 -i /tmp/out-fit-$1.mp4 -frames:v 1 -vf scale=1080:1920 /tmp/f_$1.png 2>>result-home.txt
  R=$(measure /tmp/f_$1.png)
  BR=$(echo "$R" | cut -d' ' -f1); CL=$(echo "$R" | cut -d' ' -f2)
  echo "fit $1: edge black ${BR}% centre level ${CL} (source: /tmp/f_$1.png, 1080x1920, 0.8s)" >> result-home.txt
  TEST_TOTAL=$((TEST_TOTAL+1))
  if [ "${BR:-x}" = "-1" ] || [ -z "$BR" ]; then
    echo "CHECK fit-$1 FAIL: no frame to measure — a missing number is a failure" >> result-home.txt; APP_FAIL=$((APP_FAIL+1))
  elif python3 -c "import sys;sys.exit(0 if float(sys.argv[1])<=2.0 and float(sys.argv[2])>20 else 1)" "$BR" "$CL"; then
    echo "CHECK fit-$1 PASS: the lane covers the canvas (edge black ${BR}%, centre ${CL})" >> result-home.txt
  else
    echo "CHECK fit-$1 FAIL: edge black ${BR}% centre ${CL} — bars, or the crop went to a corner" >> result-home.txt; APP_FAIL=$((APP_FAIL+1))
  fi
}
runFit wide "$W"
runFit square "$S"
summary
cat result-home.txt
