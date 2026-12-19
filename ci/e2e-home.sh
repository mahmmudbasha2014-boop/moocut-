#!/bin/bash
set +e
MISSING=0
adb wait-for-device
adb root >/dev/null 2>&1 || true
sleep 6
adb wait-for-device
for g in hide_error_dialogs:1 window_animation_scale:0 transition_animation_scale:0 animator_duration_scale:0; do
  adb shell settings put global "${g%%:*}" "${g##*:}" >/dev/null 2>&1
done
# helpers first: a test block placed above them failed with "dumpUi: command not found".
hideIme() { if adb shell dumpsys input_method 2>/dev/null | grep -q 'mInputShown=true'; then adb shell input keyevent 4 >/dev/null 2>&1; sleep 2; fi; }
fail() { adb logcat -d | grep MOOCUTWAVE >> result-home.txt 2>&1; echo "FATAL: $*" >> result-home.txt; adb exec-out screencap -p > failure.png; adb logcat -d | tail -80 >> result-home.txt; exit 1; }
ensureApp() {
  for k in 1 2 3; do
    adb shell uiautomator dump /sdcard/chk.xml >/dev/null 2>&1
    adb pull /sdcard/chk.xml /tmp/chk.xml >/dev/null 2>&1
    if grep -q 'com.mahmoud.videoeditor' /tmp/chk.xml 2>/dev/null; then return 0; fi
    echo "app not on screen (try $k), dismissing dialog" >> result-home.txt
    adb shell input keyevent 4 >/dev/null 2>&1
    sleep 3
  done
  fail "app window not found in the UI dump"
}
tapBy() { # $1 xml file, $2 grep pattern -> prints "x y"
  B=$(grep -o "<node[^>]*$2[^>]*>" "$1" | head -1 | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"')
  printf '%s' "$B" | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'
}
dumpUi() { adb shell uiautomator dump /sdcard/$1.xml >/dev/null 2>&1; adb pull /sdcard/$1.xml /tmp/$1.xml >> result-home.txt 2>&1; }
echo "== INSTALL" > result-home.txt
adb install -r app/build/outputs/apk/debug/app-debug.apk >> result-home.txt 2>&1
adb shell pm grant com.mahmoud.videoeditor android.permission.READ_MEDIA_VIDEO >> result-home.txt 2>&1
adb shell mkdir -p /sdcard/Movies >> result-home.txt 2>&1
adb push /tmp/v1.mp4 /sdcard/Movies/v1.mp4 >> result-home.txt 2>&1
adb push /tmp/v2.mp4 /sdcard/Movies/v2.mp4 >> result-home.txt 2>&1
adb push /tmp/v3.mp4 /sdcard/Movies/v3.mp4 >> result-home.txt 2>&1
adb shell content call --uri content://media/external --method scan_volume --arg external_primary >> result-home.txt 2>&1
sleep 8
echo "== MEDIA" >> result-home.txt
adb push ci/silent.mp4 /sdcard/Movies/silent.mp4 >> result-home.txt 2>&1
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Movies/silent.mp4 >/dev/null 2>&1
sleep 4
SVID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep silent | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2)
echo "silent video id [$SVID]" >> result-home.txt
adb push /tmp/tone.mp4 /sdcard/Movies/tone.mp4 >> result-home.txt 2>&1
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Movies/tone.mp4 >/dev/null 2>&1
sleep 4
AUID=""
for k in 1 2 3 4 5 6 7 8 9 10; do
  AUID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep tone | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2)
  [ -n "$AUID" ] && break
  adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Movies/tone.mp4 >/dev/null 2>&1
  sleep 3
done
echo "tone clip id [$AUID]" >> result-home.txt
[ -z "$AUID" ] && { echo "FATAL: the tone never appeared in the media store" >> result-home.txt; exit 1; }
adb shell content query --uri content://media/external/video/media --projection _id:_display_name >> result-home.txt 2>&1
adb shell wm size >> result-home.txt 2>&1
adb shell am start -n com.mahmoud.videoeditor/.MainActivity >> result-home.txt 2>&1
sleep 14
adb exec-out screencap -p > home.png
echo "== ACTIVITY" >> result-home.txt
adb shell dumpsys activity activities | grep -i com.mahmoud.videoeditor -m3 >> result-home.txt 2>&1
VID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name | sed -n 's/.*_id=\([0-9]*\).*/\1/p' | head -1)
echo "== OPEN id=$VID" >> result-home.txt
adb shell am force-stop com.mahmoud.videoeditor
adb shell am start -a android.intent.action.VIEW -d "content://media/external/video/media/$VID" -t video/mp4 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity >> result-home.txt 2>&1
sleep 18
adb exec-out screencap -p > editor.png
echo "== PLAY" >> result-home.txt
adb shell uiautomator dump /sdcard/ui0.xml >/dev/null 2>&1; adb pull /sdcard/ui0.xml /tmp/ui0.xml >> result-home.txt 2>&1
PXY=$(grep -o '<node[^>]*text="▶"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/ui0.xml | head -1 | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
echo "== PLAY TAP [$PXY]" >> result-home.txt
if [ -n "$PXY" ]; then adb shell input tap $PXY; sleep 3; fi
adb exec-out screencap -p > playing.png
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
adb pull /sdcard/ui.xml /tmp/ui.xml >> result-home.txt 2>&1
NODE=$(grep -o '<node[^>]*content-desc="فلاتر"[^>]*>' /tmp/ui.xml | head -1)
B=$(printf '%s' "$NODE" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"')
XY=$(printf '%s' "$B" | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
echo "== TAP [$XY]" >> result-home.txt
if [ -n "$XY" ]; then adb shell input tap $XY; sleep 12; fi
adb exec-out screencap -p > tools.png
echo "== TITLE" >> result-home.txt
adb shell am force-stop com.mahmoud.videoeditor
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_title 'عيني على الشغل' --ei mt_demo_title_end 2 --ei mt_demo_fade 2 --ei mt_demo_filter 2 --ei mt_demo_split 2900 --es mt_demo_overlay_uri "content://media/external/video/media/$SVID" --ei mt_demo_overlay_start 2500 --es mt_demo_music_uri "content://media/external/video/media/$AUID" --ei mt_demo_music_start 2000 --es mt_demo_cues "500,2500|4000,6000" --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
sleep 22
adb exec-out screencap -p > title.png
# Drag the text block. Its row is found in the screenshot (the violet 0x7c3aed band) instead of a
# guessed y: a fixed point sat in the gap between rows and the drag never reached the block.
ffmpeg -v error -y -i title.png -f rawvideo -pix_fmt rgb24 /tmp/title.raw >/dev/null 2>&1
TY=$(python3 -c "
d=open('/tmp/title.raw','rb').read(); w,h=1080,2400
rows=[]
for y in range(h):
    c=0
    for x in range(0,w,4):
        i=(y*w+x)*3
        r,g,b=d[i],d[i+1],d[i+2]
        if abs(r-0x7c)<22 and abs(g-0x3a)<22 and abs(b-0xed)<28: c+=1
    if c>15: rows.append(y)
print((min(rows)+max(rows))//2 if rows else -1)
")
echo "text row y [$TY]" >> result-home.txt
if [ "$TY" -gt 0 ] 2>/dev/null; then
  adb shell input motionevent DOWN 700 $TY >/dev/null 2>&1
  sleep 1
  adb shell input motionevent MOVE 800 $TY >/dev/null 2>&1
  sleep 1
  adb shell input motionevent MOVE 900 $TY >/dev/null 2>&1
  sleep 1
  adb exec-out screencap -p > text-mid.png      # finger still down
  adb shell input motionevent UP 900 $TY >/dev/null 2>&1
  sleep 2
fi
adb exec-out screencap -p > text-drag.png
echo "cue log: $(adb logcat -d | grep -a MOOCUTCUES | tail -2 | tr '\n' ' ')" >> result-home.txt
# drag left by 200 px, then by 500 px: the block must stop at the selection's start, not leave the strip
if [ "$TY" -gt 0 ] 2>/dev/null; then
  adb shell input motionevent DOWN 500 $TY >/dev/null 2>&1
  sleep 1
  adb shell input motionevent MOVE 300 $TY >/dev/null 2>&1
  sleep 1
  adb exec-out screencap -p > text-left.png
  adb shell input motionevent UP 300 $TY >/dev/null 2>&1
  sleep 2
  adb shell input motionevent DOWN 500 $TY >/dev/null 2>&1
  sleep 1
  adb shell input motionevent MOVE 0 $TY >/dev/null 2>&1
  sleep 1
  adb exec-out screencap -p > text-left-far.png
  adb shell input motionevent UP 0 $TY >/dev/null 2>&1
  sleep 2
  adb exec-out screencap -p > text-left-done.png
fi
dumpUi utxt
echo "text drag status: $(grep -o 'text="[^"]*النص بقى يبدأ[^"]*"' /tmp/utxt.xml | head -1)" >> result-home.txt

adb logcat -d | grep MOOCUTWAVE >> result-home.txt 2>&1
echo "== EDIT: filter" >> result-home.txt
dumpUi u1
ensureApp
XY=$(tapBy /tmp/u1.xml 'content-desc="فلاتر"'); echo "filters tool [$XY]" >> result-home.txt
[ -z "$XY" ] && fail "filter tool button not found"
adb shell input tap $XY; sleep 6
dumpUi u2
XY=$(tapBy /tmp/u2.xml 'text="دافئ"'); echo "warm filter [$XY]" >> result-home.txt
[ -z "$XY" ] && fail "warm filter card not found"
adb shell input tap $XY; sleep 4
adb exec-out screencap -p > edit-filter.png
adb exec-out screencap -p > wave.png

echo "== EDIT: trim" >> result-home.txt
XY=$(tapBy /tmp/u2.xml 'content-desc="قص"'); echo "trim tool [$XY]" >> result-home.txt
[ -z "$XY" ] && fail "trim tool button not found"
adb shell input tap $XY; sleep 5
dumpUi u3
cp /tmp/u3.xml u3.xml 2>/dev/null || true
fieldAt() { # $1 = 1 (start, right in RTL) or 2 (end, left) - fresh dump every time
  adb shell uiautomator dump /sdcard/uf.xml >/dev/null 2>&1
  adb pull /sdcard/uf.xml /tmp/uf.xml >/dev/null 2>&1
  grep -o '<node[^>]*class="android.widget.EditText"[^>]*>' /tmp/uf.xml | sed -n "${1}p" \
    | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | tr -cs '0-9' ' ' \
    | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'
}
typeInto() { # $1 field index, $2 value - closes the keyboard first so the layout is settled
  hideIme; sleep 2
  XY=$(fieldAt $1); echo "field $1 [$XY]" >> result-home.txt
  [ -z "$XY" ] && fail "trim field $1 not found"
  adb shell input tap $XY; sleep 2
  adb shell input keyevent KEYCODE_MOVE_END
  for k in 1 2 3 4 5 6; do adb shell input keyevent 67 >/dev/null 2>&1; done
  adb shell input text "$2"; sleep 2
}
typeInto 1 "0.8"
typeInto 2 "5.0"
hideIme; sleep 3
# split the clip once at the playhead so the export really has two segments (the junction fade needs one)
adb shell input tap 540 1210; sleep 2
adb shell uiautomator dump /sdcard/us.xml >/dev/null 2>&1
adb pull /sdcard/us.xml /tmp/us.xml >/dev/null 2>&1
SP=$(grep -o '<node[^>]*text="[^"]*قسّم هنا[^"]*"[^>]*>' /tmp/us.xml | head -1 | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
echo "split button [$SP]" >> result-home.txt
if [ -n "$SP" ]; then adb shell input tap $SP; sleep 3; adb shell uiautomator dump /sdcard/ut2.xml >/dev/null 2>&1; adb pull /sdcard/ut2.xml /tmp/ut2.xml >/dev/null 2>&1; echo "split status: $(grep -o 'text="[^"]*اتقسم[^"]*"' /tmp/ut2.xml | head -1)" >> result-home.txt; fi
adb shell uiautomator dump /sdcard/ut.xml >/dev/null 2>&1
adb pull /sdcard/ut.xml /tmp/ut.xml >/dev/null 2>&1
cp /tmp/ut.xml u3-after.xml
echo "strip after typing: $(grep -o 'text="[^"]*المختار[^"]*"' /tmp/ut.xml | head -2 | tr '\n' ' ')" >> result-home.txt
adb exec-out screencap -p > edit-trim.png

exportNow() {
echo "== EXPORT" >> result-home.txt
dumpUi u4
hideIme   # close the numeric keypad only if it is really up
XY=$(tapBy /tmp/u4.xml 'text="تصدير"'); echo "export tab [$XY]" >> result-home.txt
[ -z "$XY" ] && fail "export tab not found"
adb shell input tap $XY; sleep 5
dumpUi u5
hideIme   # make sure no keypad covers the button
sleep 3   # let the bottom sheet settle after the keyboard closes
cyanAt() { # $1 x, $2 y - true when that pixel is the app's cyan button colour
  adb exec-out screencap -p > /tmp/px.png
  ffmpeg -v quiet -i /tmp/px.png -vf "crop=1:1:$1:$2" -f rawvideo -pix_fmt rgb24 - 2>/dev/null \
    | od -An -tu1 | awk '{exit !($1>20 && $1<70 && $2>185 && $2<235 && $3>215 && $3<255)}'
}
# step 1: the export tab's own button ("تصدير الفيديو"), found in the dump
adb shell uiautomator dump /sdcard/u5.xml >/dev/null 2>&1
adb pull /sdcard/u5.xml /tmp/u5.xml >/dev/null 2>&1
cp /tmp/u5.xml u5-attempt1.xml
XY=$(tapBy /tmp/u5.xml 'text="تصدير الفيديو')
echo "step1 button [$XY]" >> result-home.txt
[ -z "$XY" ] && fail "export step 1 button not found"
adb shell input tap $XY
sleep 4
adb exec-out screencap -p > pretap1.png
# step 2: the sheet's own button, found in a fresh dump. A hardcoded point missed it once the sheet's
# text grew, which read as "the export produced no file" when the button was simply never tapped.
dumpUi u6
XY=$(grep -o '<node[^>]*text="تجهيز الفيديو المقصوص"[^>]*>' /tmp/u6.xml | tail -1 | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
echo "step2 button [$XY]" >> result-home.txt
if [ -z "$XY" ]; then
  if cyanAt 150 2030; then echo "no node, cyan button at 150,2030 - tapping" >> result-home.txt; adb shell input tap 150 2030; else fail "export settings button is not on screen"; fi
else
  adb shell input tap $XY
fi
sleep 8
adb exec-out screencap -p > export-attempt1.png
N=$(adb shell run-as com.mahmoud.videoeditor ls cache 2>/dev/null | grep -c '^export-')
adb shell run-as com.mahmoud.videoeditor ls -la cache >> result-home.txt 2>&1
adb shell run-as com.mahmoud.videoeditor id >> result-home.txt 2>&1
echo "after step2: export files=$N" >> result-home.txt
PREV=-1
for i in $(seq 1 40); do
  sleep 6
  SZ=$(adb shell run-as com.mahmoud.videoeditor ls -l cache 2>/dev/null | grep 'export-' | awk '{print $4}' | tr -dc '0-9' | sort -n | tail -1)
  case "$SZ" in ''|*[!0-9]*) SZ=0;; esac
  echo "poll $i: newest export size=$SZ" >> result-home.txt
  if [ "$SZ" -gt 10000 ] && [ "$SZ" = "$PREV" ]; then break; fi
  PREV=$SZ
done

adb exec-out screencap -p > export-done.png
adb shell run-as com.mahmoud.videoeditor ls -l cache >> result-home.txt 2>&1
adb shell run-as com.mahmoud.videoeditor ls -l cache >> result-home.txt 2>&1
N=$(adb shell run-as com.mahmoud.videoeditor ls cache 2>/dev/null | grep -c '^export-')
case "$N" in ''|*[!0-9]*) N=0;; esac
if [ "$N" -lt 1 ]; then
  echo "NOFILE $1" >> result-home.txt
  MISSING=$((MISSING+1))
  adb logcat -d -v brief | grep -aE "MOOCUTEXPORT|ExportException|Caused by|E/Transformer|E/ExoPlayer|E/MediaCodec" | tail -120 >> result-home.txt
  return
fi
OUT=$(adb shell run-as com.mahmoud.videoeditor ls -t cache 2>/dev/null | grep '^export-' | head -1)   # newest, not first
echo "== PULL $1 $OUT" >> result-home.txt
if [ -n "$OUT" ]; then adb exec-out run-as com.mahmoud.videoeditor cat "cache/$OUT" > "$1"; ls -l "$1" >> result-home.txt 2>&1; fi

}
exportNow exported.mp4
# the music block sat at 2.0 s: the 440 Hz tone must be absent before it and present after it
for r in "0.2 1.8" "2.3 3.8"; do
  set -- $r
  V=$(ffmpeg -hide_banner -i exported.mp4 -af "atrim=$1:$2,bandpass=f=440:w=100,volumedetect" -f null - 2>&1 | grep -m1 mean_volume | awk '{print $5}')
  echo "tone $1-$2 mean_volume=$V dB" >> result-home.txt
done

# Same trim, same title, filter off: the pair exported.mp4 / exported-nofilter.mp4 is the filter proof.
echo "== SECOND EXPORT: filter off" >> result-home.txt
adb shell am force-stop com.mahmoud.videoeditor
sleep 3
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_title 'عيني على الشغل' --ei mt_demo_fade 2 --ei mt_demo_filter 0 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
sleep 20
adb exec-out screencap -p > second-nofilter.png
dumpUi u2
XY=$(tapBy /tmp/u2.xml 'content-desc="قص"'); echo "second trim tool [$XY]" >> result-home.txt
if [ -n "$XY" ]; then adb shell input tap $XY; sleep 5; typeInto 1 "0.8"; typeInto 2 "5.0"; hideIme; sleep 2; fi
exportNow exported-nofilter.mp4

adb logcat -d | grep -iE "videoeditor|MOOCUT|FATAL|MediaStore" | tail -60 >> result-home.txt
adb logcat -d | grep MOOCUTFILTER >> result-home.txt 2>&1
adb logcat -d | grep MOOCUTPATH >> result-home.txt 2>&1
adb logcat -d | grep MOOCUTLANE >> result-home.txt 2>&1
echo "== SILENT CLIP: the waveform must stay empty" >> result-home.txt
if [ -n "$SVID" ]; then
  adb shell am force-stop com.mahmoud.videoeditor
  sleep 2
  adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$SVID' -t video/mp4 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
  sleep 16
  adb exec-out screencap -p > wave-silent.png
  adb logcat -d | grep MOOCUTWAVE | tail -2 >> result-home.txt
  echo "silent screenshot taken" >> result-home.txt
fi

# == LONG CLIP: five minutes, opened like a person would open it from the gallery
echo "== LONG" >> result-home.txt
adb push /tmp/vlong.mp4 /sdcard/Movies/vlong.mp4 >> result-home.txt 2>&1
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Movies/vlong.mp4 >/dev/null 2>&1
sleep 6
LID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name 2>/dev/null | grep vlong | grep -o '_id=[0-9]*' | head -1 | cut -d= -f2)
echo "long video id [$LID]" >> result-home.txt
if [ -n "$LID" ]; then
  adb shell am force-stop com.mahmoud.videoeditor
  adb shell am start -a android.intent.action.VIEW -d "content://media/external/video/media/$LID" -t video/mp4 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity >> result-home.txt 2>&1
  sleep 20
  adb exec-out screencap -p > long.png
  dumpUi ulong
  echo "long ruler: $(grep -o 'text="[0-9]:[0-9][0-9]"' /tmp/ulong.xml | head -12 | tr '\n' ' ')" >> result-home.txt
  echo "long selected chip: $(grep -o 'text="[^"]*المختار[^"]*"' /tmp/ulong.xml | head -2 | tr '\n' ' ')" >> result-home.txt
fi


# == CAPTIONS IN THE EXPORTED FILE: the drag is only real if the exported video moves the caption with it.
echo "== CAPTION EXPORT" >> result-home.txt
capOpen() {
  adb shell am force-stop com.mahmoud.videoeditor
  sleep 3
  adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_cues '500,2500|4000,6000' --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
  sleep 22
}
capRuns() { # $1 = png -> prints "y c0 c1 W1 c0b" for the violet caption lane (0x8b5cf6)
  ffmpeg -v error -y -i "$1" -f rawvideo -pix_fmt rgb24 /tmp/cap.raw >/dev/null 2>&1
  python3 -c "
d=open('/tmp/cap.raw','rb').read()
import re,subprocess
sz=subprocess.run(['ffprobe','-v','error','-select_streams','v','-show_entries','stream=width,height','-of','csv=p=0','$1'],capture_output=True,text=True).stdout.strip().split(',')
w,h=int(sz[0]),int(sz[1])
def vio(x,y):
    i=(y*w+x)*3;r,g,b=d[i],d[i+1],d[i+2]
    return abs(r-0x8b)<26 and abs(g-0x5c)<26 and abs(b-0xf6)<26
rows=[y for y in range(h) if sum(1 for x in range(0,w,4) if vio(x,y))>8]
if not rows: print('-1 -1 -1 -1 -1');raise SystemExit
cy=(min(rows)+max(rows))//2
xs=[x for x in range(w) if vio(x,cy)]
runs=[];cur=[xs[0]]
for x in xs[1:]:
    if x-cur[-1]<=14: cur.append(x)
    else: runs.append((cur[0],cur[-1]));cur=[x]
runs.append((cur[0],cur[-1]))
runs=[r for r in runs if r[1]-r[0]>20]
print(cy,runs[0][0],runs[0][1],runs[0][1]-runs[0][0],(runs[1][0] if len(runs)>1 else -1))
"
}
capOpen
adb exec-out screencap -p > captions-before.png
exportNow cap-before.mp4
capOpen
adb exec-out screencap -p > cap0.png
read CY CC0 CC1 CW1 CC0B <<< "$(capRuns cap0.png)"
echo "caption lane: row y=$CY block1 x=$CC0..$CC1 width=${CW1}px (=2000 ms) block2 starts x=$CC0B" >> result-home.txt
if [ "$CY" -gt 0 ] 2>/dev/null; then
  PPM=$(python3 -c "print(round($CW1/2000.0,4))")
  echo "caption px per ms [$PPM] block2 offset ms [$(python3 -c "print(round(($CC0B-$CC0)/$PPM))" 2>/dev/null)]" >> result-home.txt
  # drag block 1 right by exactly its own width: start 500 ms -> 2500 ms
  MIDX=$(( (CC0+CC1)/2 ))
  adb shell input motionevent DOWN $MIDX $CY >/dev/null 2>&1
  sleep 1
  adb shell input motionevent MOVE $((MIDX+CW1/2)) $CY >/dev/null 2>&1
  sleep 1
  adb shell input motionevent MOVE $((MIDX+CW1)) $CY >/dev/null 2>&1
  sleep 1
  adb shell input motionevent UP $((MIDX+CW1)) $CY >/dev/null 2>&1
  sleep 3
  dumpUi ucap
  echo "caption after drag: $(grep -o 'text=\"[^\"]*الكابشن بقى يبدأ[^\"]*\"' /tmp/ucap.xml | head -1)" >> result-home.txt
  adb exec-out screencap -p > captions-after.png
  echo "caption lane after: $(capRuns captions-after.png)" >> result-home.txt
fi
exportNow cap-after.mp4
# the two exports differ only in where the caption sits: at each time, count changed pixels
for t in 0.8 1.6 3.0 4.2; do
  for f in cap-before cap-after; do
    ffmpeg -v error -y -ss $t -i $f.mp4 -frames:v 1 -vf scale=270:480 -f rawvideo -pix_fmt rgb24 /tmp/$f-$t.raw >/dev/null 2>&1
  done
  if [ -f "/tmp/cap-before-$t.raw" ] && [ -f "/tmp/cap-after-$t.raw" ]; then
    D=$(python3 -c "
a=open('/tmp/cap-before-$t.raw','rb').read();b=open('/tmp/cap-after-$t.raw','rb').read()
n=sum(1 for i in range(0,min(len(a),len(b)),3) if abs(a[i]-b[i])+abs(a[i+1]-b[i+1])+abs(a[i+2]-b[i+2])>90)
print(n)")
    echo "caption pixels changed at ${t}s = $D" >> result-home.txt
  fi
done

if [ "${MISSING:-0}" -gt 0 ]; then echo "FATAL: $MISSING export(s) produced no file" >> result-home.txt; exit 1; fi
exit 0
