# moocut × CapCut — gap analysis and build order

Written 2026-12-06 after Mahmoud's message: «تطبيق المونتاج هوا ال مش تمام انا عايزك انتا تشوف ايه الاختلاف بينه وبين كاب كات وتكملها مع نفسك».

Method: walked CapCut's core flow screen by screen (import → multi-track timeline → cut/split/delete → speed → text & captions → audio level/fade → filters & colour → mask/chroma → transitions → ratio & canvas → undo/redo → export), then checked every step against this repo's code and the builds already shipped. Only what the code and a test can prove is marked done. No wish list: every item below is a step where a user would notice CapCut doing something moocut does not.

Legend: `[x]` done and proven by a test · `[~]` partly there, with the exact limitation written next to it · `[ ]` not there yet.

## جرد ٢ يناير ٢٠٢٧ — مرتّب بالأثر على «ينفع أستخدمه»، مش بالرقم

الملف ده مكتوب ٦ ديسمبر ومحدّثش؛ الجدول ده إعادة قياس على الكود والتستات النهاردة.
`[خلص]` = فيه تست بيثبته · `[جزئي]` = موجود وناقصه حاجة محددة · `[ناقص]` = مش موجود.

| البند | الحالة | الدليل | لو ناقص بيمنع إيه |
| --- | --- | --- | --- |
| G3 المعاينة تعرض اللي هيتصدّر | جزئي | معاينة حية للماسك (`maskOnStill`/`MaskView`)، الفلاتر (`setPreviewMatrix` + `UIShotTest.editor-live-colour`)، الكابشن والعنوان (`CaptionPreview`)، شرائح الفلاتر. **وقت التشغيل المشغّل بيعرض الفريم الخام** | كل تعديل يبقى رهان — أخطر بند على «ينفع أستخدمه» |
| G7 تصدير يتوثق فيه | جزئي | ١٠٨٠ مقيس على الفريم (`exportWritesTheResolutionTheSheetSays`) · الإلغاء بيمسح الملف (`cancelExport`→`discardOutput`) · شريط تقدّم مقيس (`exportShowsProgressAndTime`). **الصوت مش مسموع قبل التصدير، والتقدّم بالوقت مش بالإنكود** | الثقة في الملف الناتج |
| G4 نظام نصوص حقيقي | جزئي | عنوان واحد بتوقيت مكتوب + كيمفريم (`KeyTitleOverlay`, مقيس على ملف) | فيديو حقيقي محتاج أكتر من نص واحد، وسحب وتكبير على المعاينة |
| G5 كابشن على المشروع كله | جزئي | كابشن على أكتر من مقطع (`captionsReachTheSecondClipOfAProject`) · موديل small ١٤/١٥ على تلاوة معروفة · تصحيح سطر سطر. **سقف ٦٠ ثانية للتفريغ، والتظليل بالتقسيم المتساوي مش بالتوقيت** | الكابشن أهم حاجة لمحتواه |
| G2 تايم لاين متعدد المقاطع | جزئي (قرب يخلص) | لوحة المقاطع، ترتيب/حذف، صوت لكل مقطع، مسارات، لافتات الصفوف، تستات الجهاز | ناقصه سرعة لكل مقطع |
| G6 تحكم في الصوت | جزئي | مستوى الموسيقى، صوت كل مقطع، fade in/out (`FadeAudio`)، حذف السكتات | ناقصه تسجيل تعليق صوتي |
| G13 تراجع لكل تعديل | جزئي | تراجع القص (`UndoTest`)، تراجع القسمة، «رجّع آخر حذف» | مش تراجع عام — المستخدم بيفقد شغل |
| G19 راحة التايم لاين | جزئي (قرب يخلص) | زوم بإصبعين (×٨)، تمرير، مؤشر، مسطرة، مسارات، أسماء صفوف | ناقصه snapping ومحاذاة الفريم |
| G17 حذف السكتات | خلص | `runSilenceCuts` + `SilenceCutsTest` + شاشة العتبة | — |
| G9 تدريج ألوان | جزئي (قرب يخلص) | سلايدرات سطوع/تباين/تشبع (`AdjustEffect`) + ١٠ فلاتر | ناقصه حرارة اللون |
| G16 منحنى سرعة · عكس · تجميد | جزئي | **التجميد خلص ومُثبت على الجهاز** (٤ تستات) · **العكس خلص بحدوده**: صورة بس، لحد ١٠ ثواني (مقيس: ١٩٦ms/فريم على الإيميولاتور)، والصوت مكتوم — مُثبت بتست بيقارن أول فريم في الملف بآخر فريم في الأصل (فرق ١.٣٦ مقابل ١٢.٨ للأول) · منحنى السرعة ناقص | — |
| G1 السرعة مع القص | خلص | ٣ تستات جهاز (٢× مع قص وحذف وموسيقى) | — |
| G14 حفظ تلقائي واستكمال | خلص | `saveProject()` على كل تغيير + `onPause` + `.bak` (`ProjectStoreTest`) | — |
| G25 كيمفريم | خلص | `Keyframes` + `KeyTitleOverlay` + قياسات على الملف المصدَّر | — |
| G10 ماسك بموضع | جزئي | حجم + تنعيم + كيمفريم مقيسين | ناقصه تحريك الموضع |
| G11 إزالة الخلفية | جزئي | ML Kit على الجهاز، ١٩٢px/٨fps، تصدير فقط | جودة منخفضة ومعاينة مش حية |
| G12 طبقات فوق الفيديو | جزئي | ملصقات (`StickerOverlay`) | ناقصه صورة داخل صورة وblend |
| G15 كانفاس بيملا الفريم | جزئي | `FrameFit` + إعادة تأطير ٩:١٦ | ناقصه خلفية مموّهة |
| G18 قوالب حقيقية | جزئي | ٦ قوالب أوفلاين | مش قوالب حركة |
| G20 مكتبة مؤثرات | جزئي | ١٠ فلاتر | مش مؤثرات (glitch/shake…) |
| G26 تنسيق كابشن | جزئي | ١٢ ستايل + ١١ خط عربي | ناقصه كاريوكي بالكلمة |
| G29 مكتبة خطوط | جزئي | ١١ خط عربي | مش مكتبة |
| G8 انتقالات | جزئي | fade أسود/أبيض بمدة | مفيش crossfade ولا اختيار |
| G21 · G22 · G23 · G24 · G27 · G28 | ناقص | — | بيت/إيقاع، مؤثرات صوت، مؤثرات صوتية جاهزة، أنيميشن نص، بريستس منصات، غلاف |
| **G30 الكاميرا (جديد)** | **ناقص ومش مطلوب** | مفيش `CAMERA` في المانيفست ولا `ACTION_VIDEO_CAPTURE` — الاستيراد من الجاليري بس | **محمود مطلبهاش، ومش في الـ٢٩. متفتحش من نفسها ومتعدّهاش خلصت.** |

### الحد الأدنى القابل للتسليم — ٦ بنود بالترتيب
أصغر مجموعة تخلي التطبيق ينفع يتنزّل على تليفونه ويتعمل بيه فيديو كامل من أول الاستيراد لآخر التصدير:

1. **G7 — تصدير يتوثق فيه**: الصوت مسموع قبل التصدير، تقدّم بيقيس الإنكود، الإلغاء بيمسح الملف. (تطبيق بيصدّر ملف ناقص = «مش عايز غلطات».)
2. **G3 — المعاينة تعرض اللي هيتصدّر** لكل حاجة بتغيّر الصورة، بما فيها وقت التشغيل.
3. **G4 — أكتر من نص واحد**، بتوقيت، ومسحوب ومكبّر على المعاينة.
4. **G5 — الكابشن على المشروع كله** من غير سقف ٦٠ ثانية، وبكلمة-بكلمة من التوقيت الحقيقي.
5. **G2 الباقي — سرعة لكل مقطع** (عشان السرعة تشتغل مع مشروع فيه أكتر من مقطع).
6. **G13 — تراجع لكل تعديل** مش للقص بس.

## Current state (proven, build 0.17.1)

- [x] Import one video, or pick several in the gallery and join them back to back into one working file before the editor opens.
- [x] Single-clip editor screen: preview + play, timecode, filmstrip timeline from the clip's own frames, drag trim handles, playhead with time bubble, selected-length chip.
- [x] Split at playhead, delete a middle range, reorder the split segments, undo/redo for the trim range only.
- [x] Speed 0.5/1/1.5/2 — `[~]` only when nothing else is used: blocked with split, middle delete, reorder, music, captions, title.
- [x] 10 colour filters — `[~]` preview is approximate, export is the reference.
- [x] Mask shapes (circle, rounded square, heart) with a size slider, feather and keyframes — preview and export draw from the same renderer, and the keys are measured on the exported file (size 198→961 px of picture, feather 18→230 px of fade). No position control yet.
- [x] Chroma key on a solid colour, visible on the playhead and animated with strength keys — `[~]` no spill reduction, and the removal is not shown during playback (the preview player cannot take the GL effect; the still frame is drawn by the same rule and measured against the file).
- [x] Person cutout on device (ML Kit selfie segmentation) — `[~]` 192 px masks at 8 fps, export only, black background only, blocked with split/reorder/speed.
- [~] Opacity over black, aspect ratio (original/9:16/1:1/16:9), rotation — the still frame now goes through the export's own placement (`FrameFit`, host-tested: a 1280x720 frame cropped to 9:16 comes out 405x720, one source pixel per canvas pixel). **`G3-FRAME-UNSEEN` closed 26 Dec**: run 51986870898 booted an emulator (after the KVM fix below), ran the two device tests, `OK (2 tests)`, and the still frames were pulled and looked at (reviewed visually by Main, 26 Dec): `preview_9x16.png` 406x720 (ratio 0.5639 against 9/16 = 0.5625) showing a vertical crop of the landscape clip, and `preview_turned90.png` 608x1080 showing the frame turned a quarter with the source's own black bar turned with it. The old note follows for the record: **OPEN ITEM `G3-FRAME-UNSEEN`: nobody has looked at that frame yet.** The arithmetic is measured on the host, the device test `thePreviewShowsTheAspectAndTheTurnTheFileGets` measures the still's own shape and writes the PNGs, but every emulator run so far died before a test started (51910797549, 51911834042: no `Starting N tests`, no artifacts), and `emu-manual` (51916010780) is the first attempt that starts the AVD by hand. Until a frame is seen, this stays unproven however green the host tests are. The live player during playback still shows the raw frame.

**Why five emulator runs produced nothing (found 26 Dec):** the runner user is not in the `kvm` group, so the
emulator refused x86_64 with `This user doesn't have permissions to use KVM (/dev/kvm)` and never booted. The
`emu-manual` workflow now runs `sudo chmod 666 /dev/kvm` (falling back to `sudo gpasswd -a "$USER" kvm`) and
prints `ls -l /dev/kvm` before starting, so a runner without KVM access says so instead of timing out. The other
two causes fixed on the way: `adb` was not installed and not on PATH, and `avdmanager` put the AVD in
`~/.config/.android/avd` while the check looked in `~/.android/avd`.
- [x] One text heading with relative timing, font/size/colour/position.
- [x] Auto captions on device with whisper.cpp — `[~]` one trimmed segment of ≤60 s, per-word highlight estimated by even split, manual line-by-line correction, blocked with middle delete, reorder and speed.

**Caption accuracy on a known recitation (26 Dec, device, 15 words):** five ayahs of Al-Fatiha by Mishary
Alafasy (27.9 s, `speech_quran_long.mp4`), 15 distinct words known before the run.

| model | download | words correct | heard |
|---|---|---|---|
| `base` | 148 MB | **9/15** (60%) | `ارحمان` for الرحمن, `ايا كان` for إياك, `عبد` for نعبد, `استعيين` for نستعين, `اهد` for اهدنا, `نصراط` for الصراط |
| `small` | 487 MB | **14/15** (93%) | the whole passage; the only miss is `المستقين` for المستقيم |

Both runs: `OK (2 tests)`, runs 51988380142 (`base`) and 51991872489 (`small`, after the comparison was
fixed in bbd2a40). The first `small` run read 13/15 because the expected word `إياك` carried a hamza while the
heard text was normalised; both sides are reduced the same way now, so the number is 14/15.

**Inference, not a measurement:** these are recitations (names, tajweed, unusual words). Ordinary speech is
likely easier, so 87% here is not a ceiling for normal talking.
- [x] One music file mixed under the clip — `[~]` no fade, no level curve, not audible in preview.
- [x] Fade to black at split points — `[~]` fixed length, no other transition.
- [x] Export with resolution/fps/quality settings, 720p pipeline.
- [x] Project save/load (ProjectStore), no auto-save.
- [x] On-device only, no upload, no paid API, no store publication.

## P0 — without these a user cannot finish a normal video

1. **[x] G1 — Speed composes with cutting, deleting, reordering and music.** Done 6 Dec, build 0.18.0 (versionCode 34). Speed is now a composition-level effect: split, middle delete, reorder and a music track all export together with 0.5/1/1.5/2x. Proven by three device tests that cut, delete, add music and export at 2x, then assert the exported duration is the cut length halved and that the audio and video tracks stay the same length. Captions and the text heading are still refused with speed (G5/G4 close that). One caveat found on the way: a per-clip speed effect made media3's muxer fail with error 7002, so the speed effect must stay on the composition, not on each clip item.
2. **[~] G2 — A real multi-clip timeline.** Part 1 done 7 Dec, build 0.19.0 (versionCode 35). Several picked videos are no longer joined into one file: each one is copied as it is and kept as its own clip, with its own in/out, its own splits and its own deleted parts. A new «مقاطع» panel lists the clips in export order with move up / move down and delete, and tapping a clip opens it for cutting. The export walks the clip list, one item per clip read from its own file; the preview plays the clips in order (it may blink at a cut, the exported file has no gap); a project with several clips saves its clip list and reopens with it. Proven by four device tests: three picked videos open as three clips (project 11 s, editor opens on the 4 s first clip, nothing joined), deleting the middle 3 s clip exports 8 s instead of 11 s, moving the green clip to the front makes the exported file start green at 1 s, and a landscape clip plus a portrait clip export as 7 s with the audio kept. Still to do (part 2): per-clip speed and volume, and transitions between clips (G8). Captions are refused on a project with more than one clip until G5.
3. **[ ] G3 — Preview must show what will be exported.** Filters, mask, chroma, ratio, rotation, text, captions and music level are currently export-only. CapCut previews everything live. Without this, every edit is a blind bet.
4. **[ ] G4 — A real text system.** Several text items, each with its own timing, drag and resize on the preview, style presets, at least basic in/out animation. Today: one heading, typed timing.
5. **[ ] G5 — Captions over the whole project with real word timings.** No 60 s ceiling, not tied to one trimmed segment, survives delete/reorder/speed, editable per line and per word, karaoke highlight from actual timings rather than an even split.
6. **[ ] G6 — Audio control.** Fade in/out on music, a level curve, original-clip volume per clip, and voiceover recording. Today: one music file at one level, silent in preview.
7. **[ ] G7 — Export that matches CapCut's basics.** 1080p option, audio mix audible before export, a cancel that leaves no half file, and a progress that reflects real work.

## P1 — these save the user time once P0 is closed

8. **[ ] G8 — Transitions between clips** with a choice of at least 6 and a duration control (today: fade to black, fixed).
9. **[ ] G9 — Colour grading** — brightness/contrast/saturation/temperature sliders plus a wider preset library, and a preview that matches the export.
10. **[ ] G10 — Mask with position, size and feather controls**, and chroma key with spill reduction and a live preview.
11. **[ ] G11 — Person cutout worth using**: higher mask resolution and preview support, and compatible with split/reorder/speed.
12. **[ ] G12 — Overlay layers**: stickers/emoji, picture-in-picture, blend modes.
13. **[ ] G13 — Undo/redo for every edit**, not just the trim range.
14. **[ ] G14 — Auto-save and resume** a project after the app is closed.
15. **[ ] G15 — Canvas that fits the frame**: blurred-background fill instead of black bars for 9:16 on a landscape clip, and auto reframe.
16. **[ ] G16 — Speed curve, reverse, freeze frame.**
17. **[ ] G17 — Automatic silence removal** (Mahmoud asked for this as its own phase): waveform, threshold, detect and cut silent ranges, preview the result before export.
18. **[ ] G18 — Templates that are real**: motion/layout templates, not a filter + caption style + aspect preset.
19. **[ ] G19 — Timeline ergonomics**: zoom, horizontal scroll, snapping, frame-accurate scrub, thumbnails at the zoomed scale.

## P2 — polish and parity extras

20. **[ ] G20 — Effect library** (glitch, shake, light leak, blur-in and similar), previewable.
21. **[ ] G21 — Beat detection** with beat markers on the timeline.
22. **[ ] G22 — Voice effects.**
23. **[ ] G23 — Built-in sound effects.**
24. **[ ] G24 — Text animation presets.**
25. **[x] G25 — Keyframes** for mask, text and colour.
    - Arithmetic: `Keyframes.java`, `Ease.LINEAR` and `Ease.IN_OUT` (smoothstep), 23 checks green by `ci/keyframes-test.sh`.
    - Text: done and proven on an exported file. `KeyTitleOverlay` reads place, size and opacity from the keys every frame; `ci/e2e-keyframes.sh` exports a title on black and measures its pixels at three moments (run 51007701803, 3/3 pass): absent at 0.2 s (0 px), present at 3.0 s (2457 px, centre 0.477 of the height, block 54 px, mean 175.5), and at 5.7 s lower, bigger and fainter (centre 0.581, block 71 px, mean 49.5).
    - Keys on screen 24 Dec: «مفتاح هنا» / «امسح المفتاح» / «مفاتيح: N» in the text, mask and background-removal panels. The mask got a size slider with its own keys, and the colour removal keys its strength inside the same shader, read per frame from the presentation time.
    - Measured on the exported files 24 Dec: mask size keys 198 px of picture at 0.2 s → 961 px at 3.2 s with black corners; mask feather keys 18 px of fade at 0.7 s → 230 px at 2.5 s; colour strength keys keep 0.122 of the picture at 0.7 s and 0.000 at 2.8 s.
    - Keys are saved with the project (title place/size/opacity, mask feather/size, colour strength), proven by a device test that runs the app's own snap, save and restore.
    - The preview's still frame and the file agree on the colour removal in three cases: preview black 0.88 / file 0.88 (mean pixel difference 0.35 levels), 0.0 / 0.0 (4.76), 1.0 / 1.0 (0.0).
26. **[ ] G26 — Caption styling parity**: karaoke word-by-word, outline/box presets, per-word emphasis.
27. **[ ] G27 — Export presets per platform** (TikTok/Shorts/Reels sizes and bitrates).
28. **[ ] G28 — Cover/thumbnail pick.**
29. **[ ] G29 — Font library expansion** with Arabic-first choices.

## Test and delivery rules for every item

- Each item is proven by a test that asserts on the exported MP4 (frame colour, duration, audio level) or on the exported text/state, never by the UI alone.
- Every build is installed and driven on an **Android 13 (API 33) emulator**, not the old API 30 image, through the full path: import a real video → trim → add text → export. The report says plainly that it is the emulator, not his Redmi Note 11. (Since 6 Dec the functional suite runs on API 33. The separate install-and-launch check still uses the API 30 image because the API 33 x86_64 image has no arm64 translation and the release APK ships arm64 native libraries only; installing the release APK on an API 33 image fails with NO_MATCHING_ABIS.)
- A control that does not change the export gets removed rather than shipped.
- The 18:00 build contains at least one item from this list, and «إيه الجديد» names the CapCut gap it closes. Cosmetic-only builds are not shipped.

## Build order (one item per day, 18:00)

| Date | Item | What the user sees |
|---|---|---|
| 7 Dec | G1 + API 33 test rig (shipped 6 Dec) → G2 part 1 | Clips stay clips: reorder and delete an individual clip |
| 8 Dec | G2 part 2 + G8 | Per-clip speed and volume, transitions between clips |
| 9 Dec | G2 (part 2) + G8 | Transitions between clips, not just fade to black |
| 10 Dec | G3 | Preview shows filters, mask, aspect and text before export |
| 11 Dec | G4 | Several text items, dragged into place on the preview |
| 12 Dec | G5 | Captions over the whole video, real word timing |
| 13 Dec | G6 | Music fade in/out, clip volume, voiceover |
| 14 Dec | G17 | Automatic silence removal |
| 15 Dec | G9 + G10 | Colour sliders, mask placement, chroma preview |
| 16 Dec | G11 + G12 | Usable person cutout, stickers and PiP |
| 17 Dec | G13 + G14 | Undo everywhere, projects that survive a restart |
| 18 Dec | G15 + G16 | Canvas fill, speed curve, reverse, freeze |
| 19 Dec | G7 | 1080p export with an audible mix |

Order can shift if a day's item turns out to need two days; the list above is the commitment, the date is the plan.
