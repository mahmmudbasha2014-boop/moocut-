#!/bin/bash
# A title whose place, size and opacity come from keyframes, checked on the exported file's own frames.
# The base clip is pure black, so every bright pixel in the export is the title and nothing else:
# where those pixels are, and how many there are, is the animation itself.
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
ffmpeg -v error -y -f lavfi -i color=c=black:s=1280x720:r=24:d=7 -pix_fmt yuv420p /tmp/black.mp4 >> result-home.txt 2>&1
[ -s /tmp/black.mp4 ] || harnessFail "could not make the black base clip"
adb push /tmp/black.mp4 /sdcard/Movies/black.mp4 >> result-home.txt 2>&1
adb shell content call --uri content://media/external --method scan_volume --arg external_primary >> result-home.txt 2>&1
sleep 10
id_of() { adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep "$1" | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2; }
VID=$(id_of 'black.mp4')
echo "black base [$VID]" >> result-home.txt
[ -z "$VID" ] && harnessFail "no black clip in the media store"

# title from 0 to 6 s, and the keyframe path on: y 0.60 -> -0.30, scale 0.65 -> 1.35, alpha 0 -> 1 -> 0.25
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_title 'كين فريمز' --ei mt_demo_title_end 6 --es mt_key_title 1 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
sleep 20
# exportNow exits the script on its own harnessFail, so it runs in a subshell: the log and the screen
# of the failed attempt are what tell an app refusal apart from a harness that lost the button.
( exportNow /tmp/out-keys.mp4 ); export_rc=$?
adb exec-out screencap -p > export-attempt.png 2>/dev/null
adb logcat -d -v brief 2>/dev/null | grep -aE "MOOCUTKEYS|MOOCUTPATH|ExportException|E/Transformer|AndroidRuntime" | tail -40 >> result-home.txt
if [ "$export_rc" != "0" ]; then
  echo "export did not start (exit $export_rc); the log and export-attempt.png say why" >> result-home.txt
  harnessFail "export did not start (exit $export_rc)"
fi

frameAt() { ffmpeg -v error -y -ss "$2" -i "$1" -frames:v 1 "/tmp/kf_$3.png" 2>>result-home.txt; }
frameAt /tmp/out-keys.mp4 0.2 k02
frameAt /tmp/out-keys.mp4 3.0 k30
frameAt /tmp/out-keys.mp4 5.7 k57

# where the title's pixels are: count, vertical centre as a fraction of the frame, block height, brightness
measure() { # $1 png, $2 label
  ffmpeg -v error -y -i "$1" -f rawvideo -pix_fmt gray "/tmp/g_$2.raw" 2>>result-home.txt
  python3 - "$1" "/tmp/g_$2.raw" "$2" <<'PYX' >> result-home.txt
import sys,struct,subprocess
png,raw,label=sys.argv[1],sys.argv[2],sys.argv[3]
w,h=map(int,subprocess.check_output(["ffprobe","-v","error","-select_streams","v:0","-show_entries","stream=width,height","-of","csv=p=0",png]).decode().strip().split(','))
data=open(raw,'rb').read()
if len(data)!=w*h:
    print("MEASURE %s WIDTH_MISMATCH got=%d want=%d"%(label,len(data),w*h)); sys.exit(0)
ys=[];vals=[]
for i,v in enumerate(data):
    if v>25:
        ys.append(i//w); vals.append(v)
if not ys:
    print("MEASURE %s count=0 cy=0 top=0 bottom=0 height=0 mean=0 frame=%dx%d threshold=25"%(label,w,h)); sys.exit(0)
cy=sum(ys)/len(ys)
print("MEASURE %s count=%d cy=%.4f top=%d bottom=%d height=%d mean=%.1f frame=%dx%d threshold=25"%(label,len(ys),cy/h,min(ys),max(ys),max(ys)-min(ys),sum(vals)/len(vals),w,h))
PYX
}
measure /tmp/kf_k02.png k02
measure /tmp/kf_k30.png k30
measure /tmp/kf_k57.png k57
get() { grep "^MEASURE $2 " result-home.txt | tail -1 | sed -n "s/.*$1=\([0-9.]*\).*/\1/p"; }

C02=$(get count k02); C30=$(get count k30); C57=$(get count k57)
Y30=$(get cy k30); Y57=$(get cy k57)
H30=$(get height k30); H57=$(get height k57)
M30=$(get mean k30); M57=$(get mean k57)
F30=$(get frame k30)

TEST_TOTAL=$((TEST_TOTAL+1))
if [ -z "$C02" ] || [ -z "$C30" ] || [ -z "$C57" ] || [ -z "$Y30" ] || [ -z "$Y57" ]; then
  echo "CHECK 1 FAIL: a measurement is missing (counts $C02/$C30/$C57, centres $Y30/$Y57) — a missing number is a failure, not a pass" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
elif [ "$C30" -ge 500 ] && [ "$C02" -lt 50 ]; then
  echo "CHECK 1 PASS: the title is absent at 0.2 s ($C02 bright px) and present at 3.0 s ($C30 bright px, source /tmp/kf_k30.png)" >> result-home.txt
else
  echo "CHECK 1 FAIL: expected no title at 0.2 s and a title at 3.0 s, got $C02 and $C30 bright pixels" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
fi

TEST_TOTAL=$((TEST_TOTAL+1))
if [ -z "$Y30" ] || [ -z "$Y57" ]; then
  echo "CHECK 2 FAIL: no vertical centre to compare (3.0 s $Y30, 5.7 s $Y57)" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
elif python3 -c "import sys;sys.exit(0 if float(sys.argv[1])>float(sys.argv[2])+0.05 else 1)" "$Y57" "$Y30"; then
  echo "CHECK 2 PASS: the title moved down the frame between 3.0 s and 5.7 s (centre $Y30 -> $Y57 of the height, sources /tmp/kf_k30.png and /tmp/kf_k57.png)" >> result-home.txt
else
  echo "CHECK 2 FAIL: the title did not move down (centre $Y30 -> $Y57 of the height, sources /tmp/kf_k30.png, /tmp/kf_k57.png)" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
fi

TEST_TOTAL=$((TEST_TOTAL+1))
if [ -z "$H30" ] || [ -z "$H57" ] || [ -z "$M30" ] || [ -z "$M57" ]; then
  echo "CHECK 3 FAIL: no size or brightness to compare (height $H30/$H57, mean $M30/$M57)" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
elif python3 -c "import sys;sys.exit(0 if int(sys.argv[1])>int(sys.argv[2]) and float(sys.argv[3])<float(sys.argv[4]) else 1)" "$H57" "$H30" "$M57" "$M30"; then
  echo "CHECK 3 PASS: the title grew and faded between 3.0 s and 5.7 s (block height $H30 -> $H57 px, mean brightness $M30 -> $M57, frame $F30)" >> result-home.txt
else
  echo "CHECK 3 FAIL: expected a taller and fainter title at 5.7 s, got height $H30 -> $H57 and mean $M30 -> $M57" >> result-home.txt
  APP_FAIL=$((APP_FAIL+1))
fi

summary
cat result-home.txt
