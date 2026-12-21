# Test on an Android emulator — Sawti 1.0

Install `sawti-1.4.apk` (package `com.mahmoud.sawti`, minSdk 24, targetSdk 33).
Two builds exist: full 4.8 MB, and slim 476 KB (same app, without the three bundled preset
reference voices that only the cloning path used). Test the slim one — that is what ships.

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
9. **Online voice (needs internet)** — the «صوت أونلاين» chip is always listed. Generating with it
   fetches MP3 from a public endpoint and must show, on screen, that the text is sent to an
   external service. If it fails, the error must offer «جرّب صوت الموبايل» — not a blank screen.
10. **Cloned voice (off by default)** — open Settings and turn on «النسخ الصوتي (تجريبي)»; the
   «صوتي (تجريبي)» chip then appears only if a recording was saved. Generating with it calls a
   public Gradio space (30–60 s cold, ~17 s warm per chunk). Report the error text if it fails.

Report also: device/API level, whether a TTS engine was present, and any ANR or crash.
