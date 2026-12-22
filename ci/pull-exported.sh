#!/bin/bash
# Pull every mp4 the app left in its cache and measure it with ffprobe.
# The number that matters is the file's own duration, read by a tool that knows nothing about the app.
mkdir -p /tmp/pulled
rm -f /tmp/pulled/*.mp4
adb shell run-as com.mahmoud.videoeditor ls cache 2>/dev/null | tr -d '\r' > /tmp/cachels.txt
while read -r f; do
  case "$f" in
    *.mp4) adb exec-out run-as com.mahmoud.videoeditor cat "cache/$f" > "/tmp/pulled/$f" 2>/dev/null ;;
  esac
done < /tmp/cachels.txt
# The screenshots the test takes land in Downloads; pull them so the picture travels with the numbers.
for f in $(adb shell ls /sdcard/Download 2>/dev/null | tr -d '\r' | grep -i '\.png$'); do
  adb exec-out cat "/sdcard/Download/$f" > "/tmp/pulled/$f" 2>/dev/null || true
done
echo "== the files the app exported"
ls -l /tmp/pulled
for f in /tmp/pulled/*.mp4; do
  [ -s "$f" ] || continue
  d=$(ffprobe -v error -show_entries format=duration -of default=nw=1:nk=1 "$f")
  echo "FFPROBE $(basename "$f") duration=$d"
done
exit 0
