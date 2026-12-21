# صوتي (Sawti) — Android voice studio

Package: `com.mahmoud.sawti` · versionName 1.0 · minSdk 24 · targetSdk 33
Built APK: `sawti-1.0.apk` (signed, 4.8 MB)

## What it does (v1)

1. **Record from the mic** — AudioRecord 24 kHz mono 16-bit → WAV, with a quality report
   (duration, noise floor, clipping, silence ratio, SNR) and automatic pick of the best 45 s.
2. **Voice list from the phone's own TTS engine** (`android.speech.tts.TextToSpeech`) —
   works offline, no server, no key.
3. **Text → speech** with speed 0.6–1.4× and pitch −5…+5 semitones, chunked at ≤180 chars.
4. **Export WAV and MP3** into `Music/صوتي` via MediaStore. MP3 is encoded in-process by
   `Mp3Exporter` (jump3r, a pure-Java LAME port — no native libs).
5. **Share** to any app through `ShareProvider` (own ContentProvider, no AndroidX).

Extra, **off by default behind a Settings switch**: "صوتي (تجريبي)" — voice cloning through a
free public Coqui XTTS space (Gradio HTTP API in `TtsClient`). Isolated: removing `TtsClient`
and the "me" voice leaves the rest of the app intact.

Third voice path: "صوت أونلاين" (`NetTts`) — a public endpoint returning MP3, used when the phone
has no TTS voice. Discloses on screen that the text goes to an external service.

Build variants: full (4.8 MB, includes 3 preset reference voices) and slim (476 KB, presets
removed — they are only used by the cloning path).

## Build

```
bash build.sh
```
Needs: JDK 17, Android SDK build-tools 33.0.2 + platform android-33, `libs/jump3r-min.jar`.
Paths are set at the top of `build.sh`. No Gradle: aapt2 → javac → d8 → zipalign → apksigner.

The signing keystore is **not** in this archive (kept with the build environment).

## What has and has not been verified

Verified:
- builds clean; APK signed and `apksigner verify` passes; manifest/resources/dex inspected.
- MP3 encoder tested on the JVM with real audio (6.1 s in → 96 KB at 128 kbps).
- audio chain (`WavIO`, `Dsp` WSOLA/pitch, `Chunker`, `QualityAnalyzer`) tested on the JVM.
- static resource check: every `R.id`/`R.layout`/`R.drawable`/`R.string` used in Java exists.

**Not verified: nothing has run on a device or emulator.** See TEST.md.
