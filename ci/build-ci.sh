#!/bin/bash
# The archive's build.sh is written for one machine (/workspace/sawti, /tmp/sdk, a fixed JDK and the
# author's sawti.jks). This one builds the same APK on a runner: the SDK and JDK come from the
# environment, and the APK is signed with a throwaway key made in the job, because sawti.jks is not in
# the archive. A CI-built APK therefore cannot install over the author's build; it is a test artifact.
set -e
SDK=${ANDROID_HOME:?ANDROID_HOME is not set}
JAVA_HOME=${JAVA_HOME:?JAVA_HOME is not set}
BT=$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1)
PLATFORM=$SDK/platforms/android-33/android.jar
APP=$PWD/app
OUT=$PWD/build
JAR=$PWD/libs/jump3r-min.jar
KS=/tmp/sawti-ci.jks
[ -d "$SDK/platforms/android-33" ] || SDKMANAGER=1
echo "sdk=$SDK build-tools=$BT java=$JAVA_HOME"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "== aapt2 compile"
"$BT/aapt2" compile --dir "$APP/res" -o "$OUT/res.zip"
echo "== aapt2 link"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$PLATFORM" \
  --manifest "$APP/AndroidManifest.xml" \
  -A "$APP/assets" --auto-add-overlay "$OUT/res.zip" \
  --java "$OUT/gen" \
  --min-sdk-version 24 --target-sdk-version 33 \
  --version-code 8 --version-name 1.7
echo "== javac"
find "$OUT/gen" -name "*.java" > "$OUT/sources.txt"
find "$APP/src" -name "*.java" >> "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$PLATFORM" -classpath "$JAR" \
  -d "$OUT/classes" @"$OUT/sources.txt" > "$OUT/javac.log" 2>&1 || { grep -v "bootstrap class path" "$OUT/javac.log" | head -30; exit 1; }
echo "== d8"
"$BT/d8" --lib "$PLATFORM" --min-api 24 --release --output "$OUT/dex" \
  $(find "$OUT/classes" -name "*.class") "$JAR" 2>&1 | tail -3
echo "== package"
cp "$OUT/base.apk" "$OUT/app-unsigned.apk"
( cd "$OUT/dex" && zip -q -X "$OUT/app-unsigned.apk" classes.dex )
echo "== align + sign"
"$BT/zipalign" -f 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"
PASS=$(head -c 24 /dev/urandom | base64 | tr -d '/+=' | head -c 24)
"$JAVA_HOME/bin/keytool" -genkeypair -keystore "$KS" -alias sawti -keyalg RSA -keysize 2048 \
  -validity 10000 -storepass "$PASS" -keypass "$PASS" \
  -dname "CN=Sawti CI, O=Mahmoud Hassan, C=EG" 2>&1 | tail -1
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --out "$OUT/sawti-1.7.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" verify --print-certs "$OUT/sawti-1.7.apk" | head -3
md5sum "$OUT/sawti-1.7.apk"
ls -lh "$OUT/sawti-1.7.apk"
