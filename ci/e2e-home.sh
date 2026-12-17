#!/bin/bash
set +e
adb wait-for-device
adb root >/dev/null 2>&1 || true
sleep 6
adb wait-for-device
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
NODEP=$(grep -o '<node[^>]*content-desc="تشغيل"[^>]*>' /tmp/ui.xml | head -1)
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
adb shell "am start -a android.intent.action.VIEW -d 'content://media/external/video/media/$VID' -t video/mp4 --es mt_demo_title 'عيني على الشغل' --grant-read-uri-permission -n com.mahmoud.videoeditor/.MainActivity" >> result-home.txt 2>&1
sleep 22
adb exec-out screencap -p > title.png
adb logcat -d | grep -iE "videoeditor|FATAL|MediaStore" | tail -40 >> result-home.txt
exit 0
