# moocut × CapCut — gap analysis and build order

Written 2026-12-06 after Mahmoud's message: «تطبيق المونتاج هوا ال مش تمام انا عايزك انتا تشوف ايه الاختلاف بينه وبين كاب كات وتكملها مع نفسك».

Method: walked CapCut's core flow screen by screen (import → multi-track timeline → cut/split/delete → speed → text & captions → audio level/fade → filters & colour → mask/chroma → transitions → ratio & canvas → undo/redo → export), then checked every step against this repo's code and the builds already shipped. Only what the code and a test can prove is marked done. No wish list: every item below is a step where a user would notice CapCut doing something moocut does not.

Legend: `[x]` done and proven by a test · `[~]` partly there, with the exact limitation written next to it · `[ ]` not there yet.

## Current state (proven, build 0.17.1)

- [x] Import one video, or pick several in the gallery and join them back to back into one working file before the editor opens.
- [x] Single-clip editor screen: preview + play, timecode, filmstrip timeline from the clip's own frames, drag trim handles, playhead with time bubble, selected-length chip.
- [x] Split at playhead, delete a middle range, reorder the split segments, undo/redo for the trim range only.
- [x] Speed 0.5/1/1.5/2 — `[~]` only when nothing else is used: blocked with split, middle delete, reorder, music, captions, title.
- [x] 10 colour filters — `[~]` preview is approximate, export is the reference.
- [x] Mask shapes (circle, rounded square, heart) with feather — `[~]` export only, no position/size control, no keyframes.
- [x] Chroma key on a solid colour — `[~]` export only, no spill reduction, no preview.
- [x] Person cutout on device (ML Kit selfie segmentation) — `[~]` 192 px masks at 8 fps, export only, black background only, blocked with split/reorder/speed.
- [x] Opacity over black, aspect ratio (original/9:16/1:1/16:9), rotation — `[~]` export only.
- [x] One text heading with relative timing, font/size/colour/position.
- [x] Auto captions on device with whisper.cpp — `[~]` one trimmed segment of ≤60 s, per-word highlight estimated by even split, manual line-by-line correction, blocked with middle delete, reorder and speed.
- [x] One music file mixed under the clip — `[~]` no fade, no level curve, not audible in preview.
- [x] Fade to black at split points — `[~]` fixed length, no other transition.
- [x] Export with resolution/fps/quality settings, 720p pipeline.
- [x] Project save/load (ProjectStore), no auto-save.
- [x] On-device only, no upload, no paid API, no store publication.

## P0 — without these a user cannot finish a normal video

1. **[x] G1 — Speed composes with cutting, deleting, reordering and music.** Done 6 Dec, build 0.18.0 (versionCode 34). Speed is now a composition-level effect: split, middle delete, reorder and a music track all export together with 0.5/1/1.5/2x. Proven by three device tests that cut, delete, add music and export at 2x, then assert the exported duration is the cut length halved and that the audio and video tracks stay the same length. Captions and the text heading are still refused with speed (G5/G4 close that). One caveat found on the way: a per-clip speed effect made media3's muxer fail with error 7002, so the speed effect must stay on the composition, not on each clip item.
2. **[ ] G2 — A real multi-clip timeline.** Today several videos are joined into one file before editing, which is destructive: you cannot re-trim, reorder or delete an individual clip afterwards. CapCut keeps clips as clips. Need a clip list as the project model, each clip with its own in/out, order, speed, volume, and the export walking that list.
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
25. **[ ] G25 — Keyframes** for mask, text and colour.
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
| 7 Dec | G1 + API 33 test rig | Speed now works together with cutting, deleting and music |
| 8 Dec | G2 (part 1) | Clips stay clips: reorder and delete individual clips |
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
