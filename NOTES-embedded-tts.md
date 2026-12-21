# Embedded offline TTS — plan for after v1 ships

Decision from main (Dec 20): not in the v1 build. Start later, under two conditions:
1. the model is downloaded on first run inside the app, never shipped in the APK (APK stays small);
2. no native (JNI) code goes into a delivered build before an emulator has actually run it.

## Route

- **sherpa-onnx** (k2-fsa), Apache-2.0 — commercial use allowed. Provides Android AAR with the
  JNI layer, and VITS/piper TTS support in Java.
  - AAR source: https://github.com/k2-fsa/sherpa-onnx/tree/master/android/SherpaOnnxAar
  - Docs: https://k2-fsa.github.io/sherpa/onnx/java-api/gradle-tts.html
  - Java packages are hosted on **JitPack**, not Maven Central (Central coordinates 404).
- Model: Arabic piper voice `ar_JO-kareem-low` (already downloaded once at /tmp/piper, 61 MB float32;
  an int8 quantised variant would be ~16 MB). Piper models are MIT-ish runtime + dataset licence;
  check the model card before shipping.

## Open questions to settle before writing code

1. Does the published AAR bundle **piper-phonemize / espeak-ng**? Piper models need phonemes.
   If not, a lexicon-based model or a different frontend is required for Arabic.
2. Exact AAR size and per-ABI `.so` size (arm64-v8a + armeabi-v7a cover his Redmi Note 11).
3. Whether the model can be downloaded at runtime and stored in app files (needs a hosting URL;
   HuggingFace resolve URLs work).
4. How to wire an AAR into the current build (no Gradle): unzip AAR → `classes.jar` into d8 →
   `jni/<abi>/*.so` into the APK at `lib/<abi>/` → merge any manifest entries.

## Why it cannot be validated from here

The build box has 1 core, 1 GB RAM and no KVM: no emulator. Native code that has never run is a
crash risk on the first tap, so it must be exercised by the emulator agent before any delivery.

## Current voice paths in 1.3

1. `tts:` — the phone's own engine (`android.speech.tts`), offline, preferred.
2. `net:` — public endpoint returning MP3 (`NetTts`), used when the phone has no voice.
   Discloses on screen that the text goes to an external service.
3. `me` — experimental cloning through a public Coqui XTTS space (`TtsClient`), needs internet,
   labelled as experimental with the "stops when the server stops" caveat.
