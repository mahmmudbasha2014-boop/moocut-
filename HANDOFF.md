# Android editor handoff (Mahmoud, Redmi Note 11, Android 13)

> **UI direction, decided 11 Dec 2026 (Mahmoud, relayed by main).** Mahmoud's «انا قصدي محصلش تغيير» means the
> app on his phone showed no visible change; he wants the new look built, not dropped. The mockups sent at 09:16
> (editor, speed panel, home) are the approved design and are implemented in phases; every build must show a
> visible difference. Phase 1 (today, 6 PM): home screen and the editor's top bar and tool rows. Later phases:
> timeline, the remaining tabs, then keyframes, transitions and silence removal. Nothing may break: every tool,
> panel, save and export that works today keeps working, and the device tests must stay 52/52.

State at 2026-11-24 ~11:42 Cairo. Project dir was /tmp/android-foundation (ephemeral). Source ZIP excludes build output and tooling.
- 0.3: delivered to user, installed+opened (user msg 2026-11-23 22:48). Private Drive file 1c14iTrugmanH29vkfR9xcut25wM_N__p. Recovery artifact: keep.
- 0.4 candidate (manual title overlay): built, tested on host, NOT delivered. Folded into 0.5 source.
- 0.5 candidate (this ZIP): new TrimBar view (draggable start/end handles + playhead, synced to numeric fields), home state that hides the editor until a video is loaded, "+ مشروع جديد" entry. 12 host tests pass (4 ModelStore incl. real model with MODEL_TEST_FILE, 6 Visual, 2 TrimBar). Lint 0 errors. Not delivered.
- NOT verified on any phone: video decode/playback, trim, export, save, audio, ASR, title/caption overlay. User said he could not figure out the UI; that is not a pass or fail of media.
- Roadmap (user: ~5 features/day target, usability first, CapCut as ref): bottom tool bar with panels (trim/captions/text/filter/quality), play/pause + timecode over preview, whole-screen layout without scroll form, split, speed, volume, then multi-clip. No fake controls; label unavailable tools.
- Constraints: no spending, store publication, external accounts, outreach. Delivery via parent over WhatsApp; APK >25MB can't go to Drive via old path; Drive link route used for 0.3 (parent handles). No INTERNET permission; model ggml-tiny.bin imported separately (sha256 be07e048e1e599ad46341c8d2a135645097a538221678b7acdd1b1919c6e1b21, ~78MB, from huggingface ggerganov/whisper.cpp).
- Build: JDK17, Gradle 8.13, Android SDK 35, NDK 27.2.12479018, CMake 3.22.1, whisper.cpp; `gradle --offline assembleDebug lintDebug testDebugUnitTest`. See README.md.

## Update 11:50 (successor agent)
- Toolchain rebuilt in /tmp/android-tooling (JDK17.0.21, Gradle 8.13, SDK35, NDK27.2, CMake3.22.1; ephemeral). Baseline 0.5 built and 12 tests passed.
- 0.6 candidate source: one-screen editor. Top: title, new-project button, status, video preview (170dp), play/pause + timecode, trim bar; middle: panel for selected tool; bottom tool bar (قص / ترجمة / نص / فلتر / تصدير). Panels reuse existing controls. Play respects trim range. Host tests + lint pass; loaded editor with a real video not rendered; not run on a phone.
- SIGNING: rebuilt in new box => new debug keystore => APK NOT update-compatible with 0.3 (cert 5eaf0cf1...6de1). Original key is in the old build box only.
- WISHLIST_user_2026-11-23.md = user's full requested feature list (10 sections + priorities). It is the overall requirement; stage, do not drop.

## Update 12:22 (0.7 candidate, source only)
- Import-appears fix attempt: VideoView sits in a FrameLayout with an ImageView still frame on top (MediaMetadataRetriever frame, latest-wins on a background executor). Frame is shown on load, while scrubbing/dragging handles and when paused; the video surface shows only while playing. Error listener on VideoView shows a message instead of the system dialog. Metadata line shows WxH.
- Thumbnail timeline: 10 frames extracted in background drawn in TrimBar, dimmed outside trim range. Touch on mid-track now scrubs the playhead (preview frame + timecode).
- Renamed visible app label and home title to "moocut" (package com.mahmoud.videoeditor unchanged). versionCode 6, 0.7-experimental.
- Root cause of the user's "video not shown" report is NOT confirmed. Hypothesis: VideoView surface not drawing on his device; unverified. Host tests cannot decode video. 12 tests + lint pass.

## Update 12:27 (0.7 candidate, async load)
- load() now runs metadata read on a background thread (loadId guards stale results, interrupted on re-pick/destroy). Errors: missing duration, too short, URI permission denied (SecurityException), unreadable; failed import leaves previously loaded video (or home) intact with a status message. Blocked while exporting/saving/transcribing/importing model.
- Frame retriever reused on single executor, released on destroy.
- Tests: LoadFlowTest (3: success flow with shadowed retriever, unreadable stays home, stale load ignored). Host only. No real Android run (no KVM here).

## Update 13:21 (icons)
- Bottom bar is now a horizontally scrollable row of drawn icons + Arabic labels (ToolIcon): قص، كابشن (CC)، نص (T)، فلتر، ماسك، إزالة خلفية، سرعة، صوت، تصدير. Mask/background removal/speed/audio are dimmed with "قريبًا" and tapping only shows a status message (not functional).
- Roadmap guard (user 13:18): >5 features/day and AI features welcome; AI must run on device unless user approves external processing; no paid APIs/uploads without approval. Candidates: on-device background removal (ML Kit/MediaPipe segmentation, check license/size), auto captions (whisper tiny already), noise reduction (RNNoise), TTS via Android TextToSpeech (offline Arabic voice availability to verify).
- Core import repair still unconfirmed on device; do not ship cosmetic-only release.
- Source now versionCode 7 / 0.7.1-experimental (0.7 signed held build, code 6, lacks icons).

## Update 13:26 (0.7.2 source, internal)
- Export-time options added (compile/lint/host tests only, never run on a phone): speed 0.5/1/1.5/2x (blocks caption/title when speed!=1), volume mute/50/100/150%, aspect original/9:16/1:1/16:9 (crop to fill), rotation 0/90/180/270, quality 480/720/1080. New tool icons: سرعة, صوت, أبعاد enabled. Preview does not reflect these.
- Dated plan delivered to user as images (moocut-plan-1..3.png). Targets: phase1 Thu 26 Nov, multi-clip 10 Dec, text/stickers 24 Dec, audio 7 Jan 2027, filters/transitions 21 Jan 2027, AI feasibility 24 Dec, advanced no date.

## Update 16:11
- Panels 5-7 (speed, aspect/rotate/quality, volume) now rendered on host (visual/panel5-7.png), inspected. Preview area is black in host renders (no real video).
- New RealMediaParseTest: parses real mp4s from /tmp/media (generate with ffmpeg: 1280x720 h264+aac 6s, 720x1280 h264 no audio 4s) using media3 Mp4Extractor under Robolectric. Verifies container/track/duration parsing only; no decoding, no MediaMetadataRetriever, no VideoView, no Android.
- 16:13 showFrame(): if the first frame can't be read, it now retries with OPTION_CLOSEST then getFrameAtTime(), and if still null shows an Arabic status message instead of a silent black preview. Host build/tests/lint pass; never run on a phone.

## Update 18:40 (0.7.3 / code 9, internal) CapCut-style UI step
User: "I want the same CapCut interface". Changes: option selectors are now chip rows (speed, volume, aspect, rotation, quality, plus any setting()), preview 240dp, round play button + timecode row, compact "change video" button. Host render only. Still form-like: trim has number fields, captions/title panels have forms, TrimBar has no centered playhead, no undo/redo, no multi-track timeline. Not run on a phone.
- 18:43 chips now equal-width in one row (all fit at 1080x2400 host viewport), shorter ratio labels, preview 190dp, shorter notes. Trim panel got "ابدأ من هنا"/"انتهي هنا" buttons (set start/end from the last scrubbed or playing position); number fields remain. Host-only.

## Update 23:47 (0.7.4 / code 10, internal)
Buttons restyled (rounded, cyan primary for export/save, disabled state), text/title panel compacted (inline size/color/position chips, shorter notes, preview shrinks to 130dp on text/caption/filter panels, 200dp elsewhere) so everything fits above the tool bar at 1080x2400 host viewport. Host render only; never on a phone. Still form-like: trim number fields, caption panel, export panel text; no centered playhead/multi-track/undo.

## Update 23:52 (0.7.5 / code 11, internal)
Top row in editor: small "change video" button (right) and cyan "تصدير" shortcut (left, opens export panel); status text 13sp. Host render only. Remaining: caption panel redesign, centered playhead/multi-track/undo, real device/import verification.

## Update 23:58 (0.7.6 / code 12, internal)
Stage 1 of approved design started: TrimBar is now a centered-playhead timeline (fixed playhead, strip scrolls under it, ruler ticks, drag on strip = scrub, drag trim handles). 36dp per second. TrimBarTest rewritten for it; host tests pass. Render viewed (panel1). Not done: split-at-playhead, undo/redo, tool-specific bottom bars, text/audio tracks, captions redesign. Not tested on a device.

## Update 06:50 25 Nov: offline device-test prep
app/src/androidTest: FixtureSmokeTest (3 staged fixtures in assets). Checks MediaMetadataRetriever duration/size/frame decode on a device. Compiled (assembleDebugAndroidTest ok), NEVER run. Not covered: system picker, content:// import, VideoView, export. Firebase Test Lab is deprecated (shuts down 30 Sep 2027); nothing uploaded or created.

## Update 08:05 25 Nov (0.7.7 / code 13, internal)
Import hardening: picked video is copied into app cache (work-*.mp4, cleaned after 24h) and all preview/frames/export use that private file URI, not the provider content:// URI. Original untouched. Motivation: possible cause of "imported video not shown" (provider streaming/seek limits) — UNCONFIRMED, host-only, not run on a phone. Cost: copy time and cache space for large videos.

## Update 09:55 25 Nov (0.7.8 / code 14, internal)
Undo/redo for the trim range (start/end), buttons next to the play button, history cleared on loading a video; UndoTest passes (host). Commit points: handle drag release, "ابدأ/انتهي من هنا" buttons. Typing in the number fields is not yet recorded. Text/caption changes not covered. Real split into multiple segments NOT done: export/captions/title are built around one start-end range, so multi-segment needs a pipeline change (sequence of clipped items, overlay timing) and is its own task.

## Update 13:35 25 Nov (0.7.9 / code 15, internal)
"Delete a middle part" (holes): cut panel button marks hole start/end at the playhead; Segments.keep (pure, SegmentsTest) computes pieces. Export with holes uses a media3 Composition of clipped items (one per piece) with title overlay at composition level (title times = output timeline). Blocked with Arabic message when captions or speed != 1x are set. Preview plays the whole range (holes only in export). Host: compiled, SegmentsTest passes, render viewed. The Composition export path has NEVER run (no device; Robolectric cannot run Transformer). Not built: visual holes on the timeline, undo of holes via the history buttons (own "رجّع آخر حذف" button).

## Update 13:40 (0.7.10 / code 16, internal)
Preview skips deleted parts (playTick seeks past a hole, up to ~100ms may still play at the boundary). Segments.skip unit-tested. Still unverified on a device: playback seeking, hole export Composition, import copy.

## Update 26 Nov 09:55 (0.7.11 / code 17, internal)
Preview alignment: VideoView is now centered in its frame. Reason: user's phone screenshot (25 Nov 14:20, old 0.6-style build) showed a portrait video box small and pushed to the right edge; VideoView sizes to the video aspect ratio and, with the default start gravity in an RTL layout, sits at the right. Plausible cause, not verified; host tests cannot render a real VideoView.

## Update 26 Nov 18:20 (0.7.12 / code 18, internal)
Timeline now draws deleted parts (dark block with red X and edges) and a purple text bar under the strip for the title span (only when no holes, since title times follow the output). TrimBar.setHoles/setTitleSpan. Test fixture shows a sample hole 11-14s. Host render viewed. Title bar not rendered in a test image yet (fixture has no title). Device-unverified.

## Update 27 Nov 09:55 (0.7.13 / code 19, internal)
Fixed clipped text bar under the timeline (strip height reduced a bit, bar fully visible). New TrimBarTest.titleBarAndHolesRender writes visual/trimbar-title.png. Host render viewed. Device-unverified.

## Signing (27 Nov 23:40)
New release key (no secrets here). Cert SHA-256 389aedd468b6ac1fcee4bf0e51bfc8d7fc4a77c3b0064b90e4a01b66477725e1, alias moocut, PKCS12.
Keystore encrypted (MCS1|salt16|nonce12|AES-256-GCM, PBKDF2-SHA256 600k, AAD "moocut-signing-v1") in his Drive: moocut-signing.enc id 1XvmEM10zN-9jUYJ8xWMX4GzSOMkDNiZH.
Passphrase: vault login "moocut: كلمة سر مفتاح توقيع التطبيق (Drive moocut-signing.enc)".
APK in Drive: moocut-0.7.13-experimental.apk id 1XnFOAxRll__vBoQgI7b8URTU_2JM1vKB. Not update-compatible with old 5eaf0cf1 installs. Never run on a device.

## 0.7.14 (28 Nov 00:08)
From his phone recording of 0.7.13: preview height now ~34% of screen (22% on caption/text/filter panels), status line cleared on panel switch. Drive APK id 1IPnDiwl5GmXhuXy4jMgf78eXtGbRf8y2, same signer 389aedd4.

## 0.7.15 (28 Nov 00:16)
Preview player replaced: VideoView -> TexVideo (MediaPlayer+TextureView) because recording 2 of 0.7.13 showed black preview while playing. Drive id 1CmrfaaeDnU3vKB2-mdaMripj2CY6aL8c. Untested on device.

## 0.8.0 (28 Nov 05:05)
Logo from user (res/drawable-nodpi/logo_home.png, adaptive launcher icon mipmap-anydpi-v26 + legacy mipmaps, home screen logo). Trim UX: buttons "قص البداية هنا"/"قص النهاية هنا", selected-range line, status confirmations. Captions: in-app hash-verified model download (INTERNET permission added). Mask: MaskOverlay (circle/rounded/heart) export-only. Drive APK id 1oggjKkDGnTiVfKwnac9rQUQJWQ3fuZUr. Nothing run on a device.

## 0.9.0 (28 Nov 18:34)
Logo 64dp; mask live preview (MaskView) + shorter names; split at playhead (splits list, scissors tab on active trim panel splits, "قسّم هنا", "احذف الجزء ده" adds hole); export duration readout; captions: 12 presets (CaptionStyles, StyledCaptionOverlay, CaptionPreview), 11 Arabic OFL fonts; filters 10 presets with live preview (TexVideo.setColorMatrix) + export effects; 6 templates. Drive id 1exBe7jmvYOvlfblkmUGEfRgJgXDrbJom. Host-only.

## 0.10.0 (29 Nov 10:04)
Clips: split cuts the clip list (clipList = range minus holes, cut at splits, ordered by `order`); moveClip reorder; preview plays in new order; export Composition in order. Audio: music file picker (MUSIC=13), mixed via 2nd sequence, volume 25/50/100. Speed blocked with split/music. Transitions NOT built (media3 1.5.1 has none built in). ClipsTest added. Drive id 1G9Y9cGebkvVUVeYpff2sRuhHTIjscRTF. Host only.

## 0.11.0 (30 Nov)
FadeOverlay dip-to-black (fadeSpin in filters panel). Drive id 1a-xjpYxWrBWUGbG23uTHeE2rhDgWqj38, vc25. Not a true crossfade. Computer-verified only.

## Rebuilding after a wiped sandbox (learned 6 Dec 2026)
The platform can wipe /tmp entirely (project, toolchain, keystore). Nothing in /tmp is durable.

Toolchain rebuild (about 5 min, network needed):
```
mkdir -p /tmp/android-tooling && cd /tmp/android-tooling
curl -sL -o jdk17.tar.gz "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse" && tar xzf jdk17.tar.gz
curl -sL -o cmdline.zip "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
unzip -q cmdline.zip -d tmpcmd && mkdir -p sdk/cmdline-tools && mv tmpcmd/cmdline-tools sdk/cmdline-tools/latest
curl -sL -o gradle.zip "https://services.gradle.org/distributions/gradle-8.13-bin.zip" && unzip -q gradle.zip
export JAVA_HOME=/tmp/android-tooling/jdk-17.0.21.1+2 PATH=$JAVA_HOME/bin:$PATH
yes | sdk/cmdline-tools/latest/bin/sdkmanager --sdk_root=/tmp/android-tooling/sdk --licenses
sdk/cmdline-tools/latest/bin/sdkmanager --sdk_root=/tmp/android-tooling/sdk "platform-tools" "platforms;android-35" "build-tools;35.0.0" "ndk;27.2.12479018" "cmake;3.22.1"
git clone https://github.com/mahmmudbasha2014-boop/moocut-.git /tmp/proj
```
Gradle builds must run in the foreground with `timeout 110` and be re-run until BUILD SUCCESSFUL (detached jobs are killed when the bash call returns).

Signing key recovery (the key itself is never in the repo):
1. Download the encrypted backup: Drive file `moocut-signing.enc` (id 1XvmEM10zN-9jUYJ8xWMX4GzSOMkDNiZH).
2. Get the passphrase into the sandbox: `tools vault write-file --name "moocut: كلمة سر مفتاح توقيع التطبيق (Drive moocut-signing.enc)" --key password --return-channel whatsapp`. This needs the user's approval once; pass the returned approval_url to main verbatim.
3. Decrypt: blob = b'MCS1' + salt[16] + nonce[12] + AESGCM(PBKDF2-SHA256(pass, salt, 600000), nonce, ct, aad=b'moocut-signing-v1').
4. `keytool -list` must show SHA-256 38:9A:ED:D4:68:B6:AC:1F:CE:E4:BF:0E:51:BF:C8:D7:FC:4A:77:C3:B0:06:4B:90:E4:A0:1B:66:47:77:25:E1.

Install-and-launch check of a signed APK: create a DRAFT GitHub release, upload the apk as an asset, then dispatch `.github/workflows/verify-apk.yml` with release_id, asset_id and sha256. Pull the `installed-apk-result` artifact (install.txt, pkg.txt, launch.txt, pid.txt, crash.txt, installed_home.png). Delete the draft release and tag afterwards so no APK stays in the repo.

## 0.19.0 (7 Dec 10:19) — G2 part 1: clips stay clips
- versionCode 35. Drive id 1psCtG1s5QoJc0vwDTgF-6_AA0nU4RjAm, sha256 55498e6b0e9ce135c6c9881d67a9a27e592b73931e5e34da086d3f27952e80b5, signer 389aedd4 (arm64 only; built WITHOUT -Pci).
- Picking several videos no longer joins them: each is copied to cache and kept as a Clips.Clip (own uri, in/out, splits, holes, order). New Clips.java holds the model + pure segment logic. MainActivity: clips list, clipSel, openClip/deleteProjectClip/moveProjectClip/renderClipsPanel, projectSegs() feeds the export (one MediaItem per segment from its own uri), project playback (startProjectPlayback/projectTick). ProjectStore saves the clip list in a "clips" JSON field so multi-clip projects reopen.
- UI: new «مقاطع» tool (ToolIcon.CLIPS=13) -> panel 12; panels array is now 13. Row buttons carry content descriptions "تقديم المقطع N", "تأخير المقطع N", "حذف المقطع N" for the device tests.
- CI run 47776741647: 46/46 on the API 33 emulator (4 new clip tests: pickedVideosStaySeparateClips, deletingAClipShortensTheExportedFile, reorderingClipsChangesTheExportedOrder, clipsWithDifferentSizesExport). verify-apk run 47777332414: install Success, cold launch ok.
- Known: captions refused with more than one clip; per-clip speed/volume not yet; the clips panel shows about one row at a time (scroll for the rest) — compact it in part 2.

## 0.20.0 (8 Dec 13:33) — per-clip volume (G2 part 2)
- versionCode 36. Each clip carries its own volume: كتم / ٥٠٪ / ١٠٠٪ / ١٥٠٪. Default full.
- Model: `Clips.Clip.vol` (0..3) and `Clips.Seg.vol`, so every piece of the export knows which clip it came from. `projectSegs()` passes it through.
- Export: the composition path applies the clip volume times the project volume per item (`setRemoveAudio(eff==0)` + a `ChannelMixingAudioProcessor` scaled by the product); the single-item path uses the open clip's volume the same way. `Effects`/`AudioProcessor` only, so no muxer risk.
- UI: the «صوت» panel has a second chip row «صوت المقطع المفتوح» under the project-wide one, with a note that the preview can only play mute and half (MediaPlayer cannot amplify; 150٪ is export-only). The clips panel row shows «صوت: كتم/٥٠٪/١٥٠٪» in cyan when a clip is not at full volume.
- Preview: `TexVideo.setVolume` (mute and half are honest; 150٪ plays at full in the preview).
- Persistence: `clipsJson` writes `vol`; the clip list is now saved for a single clip too when any clip has its own volume (`anyClipVolume()`), and `openProjectClips` accepts one clip instead of two.
- Tests: ClipsTest +2 (pieces carry their clip volume, the volume is saved and gates the clip list) = 5/5 host. EditorDeviceTest +3: muting the open clip exports with no audio track, half volume keeps the track, muting the first of two clips keeps the second clip's sound.
- Fix (commit a840bb8, after the first emulator run failed): removing a muted item's audio made media3 reject the next item (`The preceding MediaItem does not contain any track of type 1`) and the export died with 1001. The composition path now keeps the muted clip's audio track and sets its gain to 0.0001f instead of `setRemoveAudio(true)`; the single-item path still removes the track when it is the only item.
- Result: instrumented suite 49/49 green on the API 33 emulator (CI run 48054051809, 560 s), host tests 11/11 classes. verify-apk run 48054131936 installed and cold-launched the signed APK (versionCode 36, 1.67 s, no crash).
- Not done: per-clip speed (still composition-level; per-item speed breaks the muxer with 7002), transitions, captions with more than one clip.

## 0.21.0 (9 Dec) — captions with more than one clip (G2 part 3)
- versionCode 37. Captions are no longer refused when the project has more than one clip, when a middle part of the open clip is deleted, or when its pieces are reordered.
- How: a caption belongs to the open clip, timed from `captionStart` in that clip's own source time. The export lays every clip's pieces one after another, so `Clips.exportCueWindows()` moves each cue by the length of everything exported before its piece, and splits a cue that crosses a deleted middle into the parts that actually play. `MainActivity.exportCues()` builds the overlay from those windows; the overlay itself is unchanged.
- The single-item path is the same mapping with one piece at offset 0, so both paths share one code path.
- Still refused, honestly: captions with a speed change (the export timeline is rescaled, so the cue times would be wrong), and captions on a clip other than the one that generated them (each clip's captions are its own).
- Tests: ClipsTest +1 (`captionsMoveToTheirPlaceInTheExportedFile`: a cue on the second clip starts at 4 s, a cue crossing a deleted middle becomes two windows, the first clip's cue is untouched) = 6 tests. EditorDeviceTest +1 (`captionsReachTheSecondClipOfAProject`: 4 s + 3 s project exports 7 s, caption absent at 4.2 s, present at 5.0 s).
- Built and shipped: moocut-0.21.0.apk, versionCode 37, 25,199,337 bytes, sha256 97ab9d81824273e28ce3a2d05913719e6e5448b841a7db124f158a08aeb947fc, Drive id 1pM4nRRCkAZh6c1pMY_yHgxwM57r_1y-v (folder 0AANOSv69SEAVUk9PVA), signer 389aedd4.
- CI run 48347460427: 50/50 instrumented tests green on the API 33 emulator (610 s). Host: 11 classes, 37 tests, 0 failed, 1 skipped. verify-apk run 48347746696: install Success, versionCode 37, cold launch Status ok 1.862 s, pid alive, no crash. Draft release and tag deleted after the check.

## 0.22.0 (10 Dec) — attempted: captions and title with a speed change; NOT SHIPPED
- versionCode 38 was built three times and every attempt failed the same device test with export error 7002 (Muxer error). The experimental media3 speed effect and any overlay in the same export do not survive the mux together, wherever the overlay sits: composition after the speed effect, composition before it, and per piece (item-level) all failed. Speed alone, and captions alone, both still pass.
- So 0.22.0 is not shipped. The app keeps refusing captions/title with a speed other than 1x, with a message that says so, and the panel text says the same. The last verified build stays 0.21.0 (50/50 on the emulator, install/launch confirmed).
- Next idea for tomorrow: bake the caption into the frames before the speed stage, or move to a speed implementation that does not use the experimental effect.
- versionCode 38. Until now the export refused captions and the title whenever the speed was not 1x. The export applies the speed to the whole composition, so the overlay timeline is the sped-up one: `Clips.exportCueWindows(..., speed)` divides each piece and each cue position by the speed, and the title's times are divided the same way. 0.5x stretches, 2x squeezes.
- The speed panel note now says the truth: speed applies to the whole project, captions and title move with it, audio changes with it.
- First attempt divided the cue times by the speed. The device test caught a real export failure: composition-level overlay placed AFTER the speed effect makes the muxer fail with 7002. Fixed by putting the overlay first and the speed change last: the caption is drawn in source time (no division) and the speed effect rescales the finished frames.
- Second attempt put the overlay before the speed effect at composition level: still 7002. The fix that works is to draw the caption and the title on each piece (item-level overlay, times relative to the piece) and leave the composition with only the speed effect. Mask, fade and cutout stay at composition level as before.
- Tests: EditorDeviceTest +1 (`captionsFollowTheSpeedChange`: 4 s clip at 2x exports 2 s, caption absent at 0.5 s, present at 1.2 s).

## 0.22.0 — cancelled (10 Dec)
Three placements of the overlay with a speed change all failed the device test `captionsFollowTheSpeedChange`
with export error 7002 after one encoded frame. Nothing was shipped; every broken Drive file and draft release
was deleted.

## 0.22.1 (10 Dec, night) — captions/title with a speed change, two-pass export
- Root cause, from the logcat of run 48590673366 and every run after it: the video pipeline stalls, MPEG4Writer
  gets exactly one 0-duration frame, and the export dies after about 20 s. It is not filter order and not the
  timeline: the same failure appears with the overlay on the composition before the speed effect, after it, and
  per item, and it also appears with the speed effect alone on the finished file.
- The pattern that finally separated the cases: every failing run used `red_blue.mp4` (15 fps) and every passing
  speed test uses `h264_aac.mp4` (30 fps). media3 1.5.1's experimental speed effect stalls on a 15 fps source,
  with or without an overlay. Forcing pass 1 to 30 fps does not help: a 15 fps source still yields 15 fps.
- Fix shipped: a caption or title with a speed change is exported in two passes. Pass 1 draws everything at 1x,
  pass 2 applies only the speed change to the finished file, with `Presentation.createForHeight` in the item
  effects (the one thing every working speed export has). Device test `captionsAndSpeedOnThirtyFpsSource`
  asserts the export halves the trimmed range and the caption is visible at 0.75 s and absent at 1.4 s.
- Speed on a source under 24 fps is refused with a clear Arabic message instead of a 20 s hang and 7002.
  Device test `lowFrameRateRefusesSpeedWithAClearMessage` covers it. `fpsOf()` reads KEY_FRAME_RATE.
- Host tests 37 pass, 1 skipped.
- Verified build: CI run 48659186457 attempt 2, 52/52 device tests on the API 33 emulator, including
  `captionsAndSpeedOnThirtyFpsSource` (export halves the trimmed range and the caption changes the frame at
  0.75 s compared with the same project exported without captions) and
  `lowFrameRateRefusesSpeedWithAClearMessage`. verify-apk run 48662681247: install Success, cold launch ok,
  no crash lines, screenshot shows the home screen.
- APK: moocut-0.22.1.apk, 25,199,337 bytes, sha256 3175e387f6ca714e3f97a9e388c2d42782c9be6ffb11f8ec984bd8a34d982b52,
  cert 389aedd4 (same key as every shipped build). Private Drive file 1VwuXjG0Kyjm7mtywRbixQkA70W4t2l9r.
- Known limitation: a source under 24 fps cannot take a speed change (media3 1.5.1 stalls the video pipeline).
  The app now says so instead of failing with 7002.

## 0.22.2 (11 Dec) — clearer export errors, better two-pass quality
- Export failures now show the reason for the codes we actually see: 1001 audio/sequence mismatch,
  7002 encode stall, 7003 cannot write, 1003 unreadable source. `ExportHints` is a pure class with host tests.
- A two-pass export encodes the video twice, so pass 1 now renders at 12 Mbps and the final file does not
  inherit the first pass's compression loss.
- Verified: device tests 52/52 (API 33), host tests 40 pass / 1 skipped, verify-apk install Success and cold
  launch ok, no crash lines. APK moocut-0.22.2.apk, sha256
  6d2d86bb29772396a9e5167d129c36e0db328e6dbe2cea1aa483bfe2989d19b3, cert 389aedd4.

## 0.22.3 (11 Dec) — captions that fit the screen, project saves that survive a kill
- `CaptionCues`: a speech-to-text line is often a whole sentence, and drawn as one caption it shrinks until
  it cannot be read. A long line is now cut at word boundaries into chunks of at most 40 characters, preferring
  a cut after punctuation (`. ! ? ؟ ، ؛ :`), and the cue's time is divided by how much of the line each chunk
  covers. A cue shorter than 700 ms takes some of the silence after it, never overlapping the next cue. Invisible
  bidi and zero-width marks and runs of spaces are cleaned out. Pure Java, 7 host tests (`CaptionCuesTest`).
  The caption review screen keeps one line per caption, so the line count still matches the cues.
- `ProjectStore.save` now writes `<id>.json.tmp`, syncs it, keeps the last good file as `<id>.json.bak`, then
  renames the temporary file into place. A kill or a full disk in the middle of a save no longer leaves a
  half-written project: `list()` falls back to the backup, repairs the live file and the project stays in
  مشاريعي. `delete()` removes the backup and the temporary file too. 4 host tests (`ProjectStoreTest`).
- Host tests 51 pass, 1 skipped, 0 fail (was 40 pass, 1 skipped).
- Verified build: CI run 48735282256, 52/52 device tests on the API 33 emulator, host step BUILD SUCCESSFUL;
  verify-apk run 48735401568 install Success, versionName 0.22.3 versionCode 41, cold launch ok in 1.33 s,
  no crash lines. Screenshot `/downloads/moocut223-installed.png` (API 30 emulator, not a phone).
- APK: moocut-0.22.3.apk, 25,199,337 bytes, sha256
  4e8e47af3fa775b9b6c83ed9e753789102514e33f8af08c1c38b2f2ce344952b, cert 389aedd4 (same key as every
  shipped build). Private Drive file 1cgoNnlQ1i4AHGODkH5AEmqfbc2Kyd0dH, anyone with the link, direct download
  re-fetched without cookies and checked against the size and sha256.

## Decision 11 Dec — keep the current UI (no redesign)
Mahmoud answered the editor mockup with «الواجهة زي ما هيا» and screenshots of the app he runs (0.22.0). The
seven-build redesign plan and every mockup are dropped. The editor, home and tabs keep their current layout.
Allowed from now on: functional work inside the existing layout, and a visual change only when it fixes a
concrete defect (unreadable text, a control that cannot be seen). Nothing in 0.22.3 is dimmed as «قريبًا»:
all thirteen toolbar tools open a working panel. What is genuinely missing is deeper: silence removal
(«حذف السكتات», asked for 4 Dec), keyframes, clip-to-clip transitions, caption templates/fonts inside the
editor, and export performance. Those are the next increments, one per daily build.

## 0.23.0 (11 Dec) — phase 1 of the new look: home screen, editor top bar, two-row tools
Mahmoud's «انا قصدي محصلش تغيير» meant he wants the approved look built, so this build is the first visible
redesign step. Nothing was removed: every tool still opens its panel, and the same handlers drive the new views.
- Home: the home pane scrolls as one page. Header keeps the logo and wordmark and gains a round ＋ button. The
  purple «مشروع جديد» bar is now a dark teal card. Under it a dimmed «تعديل الصورة · قريبًا» card (the photo
  editor does not exist yet, so it says so instead of pretending). A new «أدوات» section shows six working tools
  three across with coloured tiles. «مشاريعي» keeps its search box, cards, duration badge and long-press menu.
- The «أدوات» tab now lists the tools that are not on the home grid (مقاطع، نص، إزالة خلفية، شفافية، أبعاد،
  قوالب) so nothing appears twice.
- Editor: new top bar — round ✕, a chip that shows the export resolution the next export will use, «تغيير»,
  undo/redo and a gradient «تصدير» button. The tool bar is two rows (قص، مقاطع، كابشن، نص، فلتر، ماسك / شفافية،
  إزالة خلفية، سرعة، صوت، أبعاد، قوالب) plus two dimmed placeholders, «كيمفريم» and «انتقال», which say they are
  not built yet instead of doing nothing.
- New drawn icons in `ToolIcon`: KEYFRAME (star) and TRANSITION (two frames with an arrow). `setIconScale` lets a
  tile draw a smaller icon than the old 1.9× bare scale.
- Verified build: CI run 48743657884, **52/52 device tests** on the API 33 emulator, host step BUILD SUCCESSFUL;
  verify-apk run 48743765884 install Success, versionName 0.23.0 versionCode 42, cold launch ok, no crash lines.
  Screenshot `/downloads/moocut230-installed.png` (API 30 emulator, not a phone). Host renders for review:
  `/downloads/moocut230-home.png` and `/downloads/moocut230-editor.png` at 393x873dp.
- APK: moocut-0.23.0.apk, 25,199,337 bytes, sha256
  dc265754e2d70e1c1e45aa64da8596d08de3aa4f0818969dc7e8a3b5af154a3b, cert 389aedd4. Private Drive file
  11OyoLxb36YP7EmxQ0BqCi15b69GQGlmb (anyone with the link), direct download re-fetched without cookies and
  checked against size and sha256.
- Two device tests needed updating for the new home: the card-tap test now taps the home tools grid, and the
  cutout test clicks the switch itself instead of a heading with the same words (`findSwitch`).

- Drive link replaced 11 Dec 17:38: the first file (11OyoLxb36YP7EmxQ0BqCi15b69GQGlmb) was deleted from the account
  and returned 404. The same signed APK is now at 1BIAh9jWiPjp5Rw6mFIcRga6ZLUfU7c4D with a backup copy at
  1DWm75k7Rb-VNDiBSaomcTiUi1v8QBC20, both anyone-with-link and both re-checked cookie-less (size, sha256, version).
  Check the link before every delivery.

## 11 Dec 18:07 — full stop on builds, rebuild on a CapCut-style UI from scratch
Mahmoud: «معتش تبعتلي حاجة اثبتها لحد ما توصل لحل. عايزك تعيد بنايته من أول وجديد على واجهة capcut». Main's order:
no APK goes to him until he says so; the daily 6 PM build slot and every wake that sent a build are cancelled (both
wakes deleted). The work is a rebuild on a CapCut-like UI, not more polish on the current look: home (projects +
new project), editor (player on top, timeline below, bottom tool bar split into قص / صوت / نص / ملصقات / فلاتر /
خلفية / نسبة أبعاد), and the export screen. First delivery is screen mockups only (1080x2400), no code before
approval; after that, phases that are functionally complete, not just visually.
- Mockups delivered 18:10: `/downloads/moocut-capcut-1-home.png` .. `-5-export.png`, sources in `/tmp/mock3`
  (s1-home.html .. s5-export.html + style.css, rendered with headless Chrome at 360x800 CSS px, scale 3 =
  1080x2400). moocut identity only: cyan on near-black, Noto Kufi Arabic, no CapCut name, logo or assets.
- Nothing was coded for the new UI; 0.23.0 stays the last built APK and is not being sent anywhere.

## 2 Jan 2027 — new sandbox: how the toolchain was rebuilt in 10 minutes, and what changed
- The box was fresh: no JDK17, no SDK, no Gradle, no `/dev/kvm`. The recipe above still works except for two things.
- **NDK:** `sdkmanager "ndk;27.2.12479018"` wants r27c. `android-ndk-r27b-linux.zip` reports `Pkg.Revision = 27.1.12297006`
  and does not satisfy the build; `android-ndk-r27c-linux.zip` is the one that reports 27.2.12479018.
- **sdkmanager is slow here** (it was killed inside two minutes without finishing one package). Downloading the
  same packages straight from `https://dl.google.com/android/repository/` and unzipping them into the SDK layout
  took seconds, and AGP accepts it: `platform-tools-latest-linux.zip` → `sdk/platform-tools`,
  `build-tools_r35_linux.zip` (unzips as `android-15`) → `sdk/build-tools/35.0.0`, `platform-35_r02.zip` →
  `sdk/platforms/android-35`, `cmake-3.22.1-linux.zip` → `sdk/cmake/3.22.1`, NDK zip → `sdk/ndk/27.2.12479018`.
  Licences: `yes | sdkmanager --licenses` still has to run once.
- Put the toolchain and the clone in `/tmp` (local disk), not `/workspace`: `/workspace` is S3-backed and a
  `git reset --hard` or a 500 MB extract there times out. `/workspace` has a 1 GB budget as well.
- **No KVM ⇒ no emulator.** The local judge is `:app:testDebugUnitTest` (170 tests, 34 classes) plus the Robolectric
  `@GraphicsMode(NATIVE)` renders that `UIShotTest`/`VisualTest` write to `/tmp/proj/visual/*.png` — those are real
  Skia pixels of the real screens and are what to look at for anything visual. Device-level proof only comes from
  the GitHub Actions emulator matrix.
- **Git push:** the sandbox vault file for the token is not present in a fresh box. `tools vault write-file --name
  "GitHub token (agent app builds, 30 days, repo+workflow)" --key password --return-channel whatsapp` re-creates it
  at `/home/sandbox/.vault/github-token-agent-app-builds-30-days-repo-workflow-087399/password` with no user step.
