#!/bin/bash
set +e
MISSING=0
# helpers and preflight first: the body below only calls functions that already exist
. "$(dirname "$0")/lib.sh"
adb root >/dev/null 2>&1 || true
sleep 6
adb wait-for-device
for g in hide_error_dialogs:1 window_animation_scale:0 transition_animation_scale:0 animator_duration_scale:0; do
  adb shell settings put global "${g%%:*}" "${g##*:}" >/dev/null 2>&1
done
# helpers first: a test block placed above them failed with "dumpUi: command not found".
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
TEST_TOTAL=$((TEST_TOTAL+1))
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
TEST_TOTAL=$((TEST_TOTAL+1))
adb shell dumpsys activity activities | grep -i com.mahmoud.videoeditor -m3 >> result-home.txt 2>&1
VID=$(adb shell content query --uri content://media/external/video/media --projection _id:_display_name | sed -n 's/.*_id=\([0-9]*\).*/\1/p' | head -1)
echo "== OPEN id=$VID" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
adb shell am force-stop com.mahmoud.videoeditor
adb shell am start -a android.intent.action.VIEW -d "content://media/external/video/media/$VID" -t video/mp4 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity >> result-home.txt 2>&1
sleep 18
adb exec-out screencap -p > editor.png
echo "== PLAY" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
adb shell uiautomator dump /sdcard/ui0.xml >/dev/null 2>&1; adb pull /sdcard/ui0.xml /tmp/ui0.xml >> result-home.txt 2>&1
PXY=$(grep -o '<node[^>]*text="▶"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/ui0.xml | head -1 | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
echo "== PLAY TAP [$PXY]" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
if [ -n "$PXY" ]; then adb shell input tap $PXY; sleep 3; fi
adb exec-out screencap -p > playing.png
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
adb pull /sdcard/ui.xml /tmp/ui.xml >> result-home.txt 2>&1
NODE=$(grep -o '<node[^>]*content-desc="فلاتر"[^>]*>' /tmp/ui.xml | head -1)
B=$(printf '%s' "$NODE" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"')
XY=$(printf '%s' "$B" | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
echo "== TAP [$XY]" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
if [ -n "$XY" ]; then adb shell input tap $XY; sleep 12; fi
adb exec-out screencap -p > tools.png
echo "== TITLE" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
adb shell am force-stop com.mahmoud.videoeditor
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_title 'عيني على الشغل' --ei mt_demo_title_end 2 --ei mt_demo_fade 2 --ei mt_demo_filter 2 --ei mt_demo_split 2900 --es mt_demo_overlay_uri 'content://media/external/video/media/$SVID' --ei mt_demo_overlay_start 2500 --es mt_demo_music_uri 'content://media/external/video/media/$AUID' --ei mt_demo_music_start 2000 --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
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
TEST_TOTAL=$((TEST_TOTAL+1))
dumpUi u1
ensureApp
XY=$(tapBy /tmp/u1.xml 'content-desc="فلاتر"'); echo "filters tool [$XY]" >> result-home.txt
[ -z "$XY" ] && harnessFail "filter tool button not found"
adb shell input tap $XY; sleep 6
dumpUi u2
XY=$(tapBy /tmp/u2.xml 'text="دافئ"'); echo "warm filter [$XY]" >> result-home.txt
[ -z "$XY" ] && harnessFail "warm filter card not found"
adb shell input tap $XY; sleep 4
adb exec-out screencap -p > edit-filter.png
adb exec-out screencap -p > wave.png

echo "== EDIT: trim" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
XY=$(tapBy /tmp/u2.xml 'content-desc="قص"'); echo "trim tool [$XY]" >> result-home.txt
[ -z "$XY" ] && harnessFail "trim tool button not found"
adb shell input tap $XY; sleep 5
dumpUi u3
cp /tmp/u3.xml u3.xml 2>/dev/null || true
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

exportNow exported.mp4
# the music block sat at 2.0 s: the 440 Hz tone must be absent before it and present after it
for r in "0.2 1.8" "2.3 3.8"; do
  set -- $r
  V=$(ffmpeg -hide_banner -i exported.mp4 -af "atrim=$1:$2,bandpass=f=440:w=100,volumedetect" -f null - 2>&1 | grep -m1 mean_volume | awk '{print $5}')
  echo "tone $1-$2 mean_volume=$V dB" >> result-home.txt
done

# Same trim, same title, filter off: the pair exported.mp4 / exported-nofilter.mp4 is the filter proof.
echo "== SECOND EXPORT: filter off" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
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
TEST_TOTAL=$((TEST_TOTAL+1))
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
TEST_TOTAL=$((TEST_TOTAL+1))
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
TEST_TOTAL=$((TEST_TOTAL+1))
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
# the caption is anchored to the clip: trimming after the captions exist must not refuse the export and
# must not move the caption by more than the trim did
echo "== CAPTION AFTER A TRIM" >> result-home.txt
TEST_TOTAL=$((TEST_TOTAL+1))
capOpen
dumpUi ucap2
XY=$(tapBy /tmp/ucap2.xml 'content-desc="قص"'); echo "caption trim tool [$XY]" >> result-home.txt
[ -z "$XY" ] && harnessFail "trim tool not found in the caption project"
adb shell input tap $XY; sleep 5
typeInto 1 "0.8"
typeInto 2 "5.0"
hideIme; sleep 3
adb exec-out screencap -p > captions-trimmed.png
exportNow cap-trimmed.mp4
for t in 0.4 2.5 3.6; do
  echo "caption pixels at ${t}s after the trim = $(capText cap-trimmed.mp4 $t)" >> result-home.txt
done

for f in cap-before.mp4 cap-after.mp4; do
  SZ=$(wc -c < "$f" 2>/dev/null | tr -dc '0-9')
  [ "${SZ:-0}" -gt 10000 ] || appFail "caption export $f is missing or empty (${SZ:-0} bytes)"
done
# the two exports differ only in where the caption sits: at each time, count changed pixels
for t in 0.8 1.6 3.0 4.2; do
  for f in cap-before cap-after; do
    ffmpeg -v error -y -ss $t -i $f.mp4 -frames:v 1 -vf scale=270:480 -f rawvideo -pix_fmt rgb24 /tmp/$f-$t.raw >/dev/null 2>&1
  done
  BSZ=$(wc -c < "/tmp/cap-before-$t.raw" 2>/dev/null | tr -dc '0-9'); ASZ=$(wc -c < "/tmp/cap-after-$t.raw" 2>/dev/null | tr -dc '0-9')
  # an empty frame must never be read as "no caption": that is the harness failing, not the app agreeing
  [ "${BSZ:-0}" -gt 1000 ] && [ "${ASZ:-0}" -gt 1000 ] || harnessFail "frame at ${t}s came out empty (before=${BSZ:-0} after=${ASZ:-0} bytes)"
  if [ -f "/tmp/cap-before-$t.raw" ] && [ -f "/tmp/cap-after-$t.raw" ]; then
    D=$(python3 -c "
a=open('/tmp/cap-before-$t.raw','rb').read();b=open('/tmp/cap-after-$t.raw','rb').read()
n=sum(1 for i in range(0,min(len(a),len(b)),3) if abs(a[i]-b[i])+abs(a[i+1]-b[i+1])+abs(a[i+2]-b[i+2])>90)
print(n)")
    echo "caption pixels changed at ${t}s = $D" >> result-home.txt
  fi
done

if [ "${MISSING:-0}" -gt 0 ]; then appFail "$MISSING export(s) produced no file"; fi
summary
echo "== DONE tests=$TEST_TOTAL" >> result-home.txt
exit 0

