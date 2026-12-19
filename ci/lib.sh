#!/bin/bash
# Harness helpers for ci/e2e-home.sh. Every helper lives here and is defined before the test body runs:
# a test step placed above a definition failed once with "dumpUi: command not found" and read as an app defect.
set +e
TEST_TOTAL=0; APP_FAIL=0; HARNESS_ERROR=0
summary() { echo "SUMMARY tests=$TEST_TOTAL app_fail=$APP_FAIL harness_error=$HARNESS_ERROR" >> result-home.txt; }
# A harness problem is never reported as an app defect: different exit code, different label.
harnessFail() { HARNESS_ERROR=$((HARNESS_ERROR+1)); summary; echo "HARNESS_ERROR: $*" >> result-home.txt; adb exec-out screencap -p > failure.png 2>/dev/null; exit 2; }
appFail() { APP_FAIL=$((APP_FAIL+1)); summary; echo "APP_FAIL: $*" >> result-home.txt; adb exec-out screencap -p > failure.png 2>/dev/null; adb logcat -d | tail -80 >> result-home.txt; exit 1; }

hideIme() { if adb shell dumpsys input_method 2>/dev/null | grep -q 'mInputShown=true'; then adb shell input keyevent 4 >/dev/null 2>&1; sleep 2; fi; }


ensureApp() {
  for k in 1 2 3; do
    adb shell uiautomator dump /sdcard/chk.xml >/dev/null 2>&1
    adb pull /sdcard/chk.xml /tmp/chk.xml >/dev/null 2>&1
    if grep -q 'com.mahmoud.videoeditor' /tmp/chk.xml 2>/dev/null; then return 0; fi
    echo "app not on screen (try $k), dismissing dialog" >> result-home.txt
    adb shell input keyevent 4 >/dev/null 2>&1
    sleep 3
  done
  harnessFail "app window not found in the UI dump"
}

tapBy() { # $1 xml file, $2 grep pattern -> prints "x y"
  B=$(grep -o "<node[^>]*$2[^>]*>" "$1" | head -1 | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"')
  printf '%s' "$B" | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'
}

dumpUi() { adb shell uiautomator dump /sdcard/$1.xml >/dev/null 2>&1; adb pull /sdcard/$1.xml /tmp/$1.xml >> result-home.txt 2>&1; }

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
  [ -z "$XY" ] && harnessFail "trim field $1 not found"
  adb shell input tap $XY; sleep 2
  adb shell input keyevent KEYCODE_MOVE_END
  for k in 1 2 3 4 5 6; do adb shell input keyevent 67 >/dev/null 2>&1; done
  adb shell input text "$2"; sleep 2
}

cyanAt() { # $1 x, $2 y - true when that pixel is the app's cyan button colour
  adb exec-out screencap -p > /tmp/px.png
  ffmpeg -v quiet -i /tmp/px.png -vf "crop=1:1:$1:$2" -f rawvideo -pix_fmt rgb24 - 2>/dev/null \
    | od -An -tu1 | awk '{exit !($1>20 && $1<70 && $2>185 && $2<235 && $3>215 && $3<255)}'
}
exportNow() {
echo "== EXPORT" >> result-home.txt
dumpUi u4
hideIme   # close the numeric keypad only if it is really up
XY=$(tapBy /tmp/u4.xml 'text="تصدير"'); echo "export tab [$XY]" >> result-home.txt
[ -z "$XY" ] && harnessFail "export tab not found"
adb shell input tap $XY; sleep 5
dumpUi u5
hideIme   # make sure no keypad covers the button
sleep 3   # let the bottom sheet settle after the keyboard closes
# step 1: the export tab's own button ("تصدير الفيديو"), found in the dump
adb shell uiautomator dump /sdcard/u5.xml >/dev/null 2>&1
adb pull /sdcard/u5.xml /tmp/u5.xml >/dev/null 2>&1
cp /tmp/u5.xml u5-attempt1.xml
XY=$(tapBy /tmp/u5.xml 'text="تصدير الفيديو')
echo "step1 button [$XY]" >> result-home.txt
[ -z "$XY" ] && harnessFail "export step 1 button not found"
adb shell input tap $XY
sleep 4
adb exec-out screencap -p > pretap1.png
# step 2: the sheet's own button, found in a fresh dump. A hardcoded point missed it once the sheet's
# text grew, which read as "the export produced no file" when the button was simply never tapped.
dumpUi u6
XY=$(grep -o '<node[^>]*text="تجهيز الفيديو المقصوص"[^>]*>' /tmp/u6.xml | tail -1 | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | tr -cs '0-9' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
echo "step2 button [$XY]" >> result-home.txt
if [ -z "$XY" ]; then
  if cyanAt 150 2030; then echo "no node, cyan button at 150,2030 - tapping" >> result-home.txt; adb shell input tap 150 2030; else harnessFail "export settings button is not on screen"; fi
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

# PREFLIGHT: nothing below this line runs until the harness itself is proven whole.
preflight() {
  for c in adb ffmpeg ffprobe python3 od awk grep tr sed cut sort seq cp ls; do
    command -v "$c" >/dev/null 2>&1 || harnessFail "harness needs $c and it is not installed"
  done
  for f in hideIme appFail harnessFail ensureApp tapBy dumpUi fieldAt typeInto exportNow cyanAt capOpen capRuns; do
    [ "$(type -t "$f")" = function ] || harnessFail "helper $f is not defined before the test body"
  done
  adb wait-for-device || harnessFail "no device"
  # a launch line with a quote inside the adb shell string split once into a pipe and read as "app not on screen"
  LIBDIR=$(cd "$(dirname "${BASH_SOURCE[0]:-$0}")" && pwd)
  for f in "$LIBDIR/lib.sh" "$LIBDIR/e2e-home.sh"; do
    BAD=$(awk 'index($0,"adb shell \"")==1 { n=gsub(/"/,""); if (n!=2) print FILENAME":"NR }' "$f")
    [ -z "$BAD" ] || harnessFail "unbalanced quotes in launch line: $BAD"
  done
}
preflight
