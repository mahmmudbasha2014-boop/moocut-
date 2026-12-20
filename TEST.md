# Test on an Android emulator — Sawti 1.0

Install `sawti-1.0.apk` (package `com.mahmoud.sawti`, minSdk 24, targetSdk 33).

Run through these in order and report pass/fail per step, with a screenshot of the failing screen:

1. **Open** — app launches to the home screen (purple, «صوتي», gold «اكتب واتكلم» button).
   Watch logcat for `FATAL EXCEPTION`.
2. **Voice list** — tap «اكتب واتكلم». The top row must show at least one chip.
   On a bare emulator image with no TTS data the row shows the "no voice installed" message —
   if so, install a TTS engine + Arabic voice data and retry, and say which engine was used.
3. **Generate offline** — type «السلام عليكم، ده اختبار للتطبيق» and tap «ولّد الصوت» with the
   network **off**. Expect a result card with duration and a play button.
4. **Play** — tap play; audio must be audible and the seek bar must move.
5. **Export WAV** — tap «حفظ WAV»; check `Music/صوتي` on the emulator has a .wav of the same length.
6. **Export MP3** — tap «حفظ MP3»; a .mp3 must appear and play back (this exercises the
   pure-Java LAME encoder on-device — the most likely place for a slow/failed run).
7. **Share** — tap «مشاركة»; the system share sheet must open with the audio attached.
8. **Record** — back to home → «سجّل صوتك» → grant the mic permission → record 20–30 s →
   stop. The report card must show duration and a quality verdict. Save.
9. **Cloned voice (optional, needs internet)** — the «صوتي (تجريبي)» chip appears only after a
   recording is saved. Generating with it calls a public Gradio space; a cold call takes
   30–60 s, a warm one ~17 s per chunk. If it fails, report the error text shown on screen.

Report also: device/API level, whether a TTS engine was present, and any ANR or crash.
