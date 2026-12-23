# Export length and the 7002 stop, 22 December 2026

**Every result below was measured on the Android emulator (API 33, x86_64, swiftshader). The emulator
has no hardware encoder: its H.264 encoding is software only. A length limit found here is a limit of
that environment until a real phone says otherwise.** Nothing in this file was measured on Mahmoud's
Redmi Note 11.

## What was fixed today, and proven

1. **The export gate compared against the trim range, not the timeline it exported.** A correct
   0.580 s file was refused as "expected 4000" (run 51008709202). The gate now expects the sum of the
   segment lengths divided by the speed, and logs `segTotal=`, `sp=` and `expect=`. The device suite
   went from 15 failures to 3.
2. **A music track shorter than the timeline cut the whole export.** media3 stops a composition at its
   shortest sequence: a 1.166 s track on a 4 s cut produced a 0.580 s file, and 0.580 s is exactly
   1166/2 at 2x speed. The track is now repeated until it covers the timeline; a longer track is still
   cut at the timeline end. `shortMusicDoesNotShortenTheExport` guards it.
3. **Device tests leaked saved projects between each other.** One test's project was restored into the
   next one's editor, which is why an export was refused for its trim in a test that never set one.
   `@Before clearSavedProjects()`.

## The open question: 7002

`ExportHints` 7002 = "الترميز وقف قبل ما يخلص". On the emulator, with a cut and 2x speed:

| Source length | Result | Source of the result |
|---|---|---|
| 4 s | passes | emulator, run 51016510606 |
| 60 s | 7002 | emulator, run 51036996396 |
| 120 s | 7002 | emulator, run 51037000685 |
| 240 s | 7002 | emulator |
| 330 s at 320x240 | 7002 | emulator |
| 330 s at 1920x1080 | 7002 | emulator |

Splitting and deleting a middle part is not the cause: the run with no split at all fails the same way.

The next question is whether the length alone breaks it or the speed effect over a long timeline does.
`longCutWithoutSpeedKeepsItsLength` runs the same 60 s cut at 1x for that answer.

## The speed pre-pass, built and measured

The plan was: export every segment on its own at the chosen speed, check each temp file, then compose
the already-sped segments so the final composition carries no speed effect. It was built and run
(run 51047792325). **It failed on its FIRST segment**: a 40 s cut at 2x, a single item with the speed
effect, stopped the encoder with 7002.

So the structure is not the cause. A single short item with a speed effect fails on the emulator the
same way the composition-wide effect does, once the clip is long enough. The speed effect is the one
piece that needs a GL pipeline (Presentation plus frame processing), and this emulator has no GPU.

The pre-pass stays in `MainActivity` switched off, with that reason written next to it. It doubles the
export time, and shipping an unverified slower path is worse than keeping the simple one.

**Do not treat any of this as an app defect until a real phone is measured.** If the same 60 s cut
exports on the Redmi and fails here, the difference is the encoder, not the app.

## Reorder reaches the file (22 Dec, evening)

The reorder defect was not the composition: `moveClip` wrote the new order into the live `order` list only,
and the export's own clip reload copied the clip's empty `order` back over it. Fixed by saving into the clip
on the move (`6201a91`).

Proof, read off the file frame by frame with a fixture whose frames carry their own index (`frames15.mp4`,
six white blocks = frame number, 15 fps, 60 frames):

- plan the app built: `400-4000` then `0-400`
- what the file plays: `[6..59, 0..5]` — exactly the requested order
- video track: 60 frames, 4.000 s; audio track 173 AAC frames, 4.017 s
- run 51088147402 (test `reorderExportedFramesAreInOrder`): green

Two numbers that were wrong before and are worth keeping:

1. **A split between frames loses a frame.** `red_blue.mp4` split at 2100 ms (not on the 15 fps grid) exported
   59 frames instead of 60 (run 51075114520). `splitHere` now snaps the cut to the nearest frame; the same
   project exports 60.
2. **Container duration is not picture duration.** The video was 60 frames all along; reading frames up to the
   container length (4.017 s, the AAC tail) counts the held last frame twice and invents a 61st. The test now
   reads the video track's duration from `MediaExtractor`.

The length gate stays at its flat 120 ms; the frame-aware tolerance that was tried for one run was reverted
once the split snapped, so a real loss still fails.

## Length at 1080p, and what the emulator cannot do (22 Dec, evening)

- 1080p, 60 s source, a 10..50 s cut: exported `duration=40.000000` against 40.000 requested, 0.000% off
  (run 51109111367). The file the app handed back measured the same 40.000.
- 8 minutes, 320x240: **not verified**. The test waited 16 minutes (the wait now follows the project length)
  and the export had still not finished (run 51106810616); no file was produced, so no length number exists.
  On the emulator (software encoding) an 8 minute timeline takes longer than 2x its own length. That is the
  emulator's ceiling, not a phone measurement.

The wait in the device tests now scales with the project (`exportWaitTicks`: four 500 ms ticks per second of
timeline, minimum 100 s), because a fixed 100 s wait called a working export unfinished.

## End to end, the way a person uses it (22 Dec, night)

Three different clips (4 + 3 + 4 = 11 s), a one second cut on the first clip, a 3x zoom on the timeline, an
export, and the exported file opened with MediaPlayer on the device (run 51139496357, green):

- video: h264 1280x720, 195 frames, **10.000 s**; audio aac 10.008 s (AAC padding)
- requested 11 - 1 = 10 s, so 0.0% off
- the test fails if the file does not open for playback, so "it plays" is asserted, not assumed

## The export screen

- The percentage and the elapsed time sit beside the bar, not only in the banner: the banner can be clipped by
  the status bar, and it was (20:00 screenshots).
- Each line of that label starts with an Arabic word (`النسبة ٧٦٪` / `منقضي ٢:٠٣`). A line that starts with
  digits and symbols gets its parts reordered by the text direction, and "منقضي" appeared in front of the
  percentage on screen.
- Two screenshots of one export (2% then 76%, 0:00 then 2:03) prove the number moves, not just that it exists.

## Night close (22 Dec)

Full ci green: **74 device tests, 0 failures** (run 51153176831, 29m26s), unit tests green.

Removed `reorderReachesExportedFile`: it drove the timeline with an injected drag that is sensitive to layout
timing (failed 51150828655, passed 51123425716 and 51096698635 on the same code). `reorderExportedFramesAreInOrder`
covers it and stronger, by reading the order out of the exported file.

## A source with no audio track cannot be exported at a speed (23 Dec)

Measured on the emulator, four runs, one variable:

| fixture | speed | result |
|---|---|---|
| 30 s, 320x240, 30 fps, **no audio track** | 2x | **7002**, every time |
| 30 s, 320x240, 30 fps, **silent AAC track** | 2x | finishes (run 51300958151) |
| short asset with audio (`h264_aac.mp4`) | 2x | finishes (`captionsAndSpeedOnThirtyFpsSource`) |
| 30 s, 30 fps, no audio | 1x | finishes (`longCutWithoutSpeedKeepsItsLength`) |

Three repairs were tried and none of them changed the result, so none is in the code:

1. Leaving the audio half of the speed change out when the source has no audio
   (`speed audio=false`, run 51308585352) - still 7002.
2. Also dropping audio from the item (`timeline audio=false`, run 51311084652) - still 7002.
3. `Composition.Builder.experimentalSetForceAudioTrack(true)` (run 51313605802) - still 7002.

What is established: the stall is inside the speed effect when the composition has no audio to
work with, and a silent audio track on the source is what makes it finish. What is not: whether a
real phone behaves the same, and what media3 does differently with a track present.

Two passes for every speed export was also tried and did not help (run 51298246234, `twoPass=true`,
still 7002), so the condition is back to captions or a title only.

Open: a timeline that mixes a clip with audio and a clip without is not covered by anything here,
and neither is the case of a user who removes the audio track before exporting.

Candidate repair, not a proven one: build a silent audio track into the composition before any
export that carries a speed change, so the speed effect always has audio to work with. It is the
only mechanism the four runs above point at - a source with a silent track finishes and one without
does not - but it has not been tried, and the third attempt above (asking media3 for a forced
silent track on the composition) did not fix it, so the two are not the same thing and the
difference is not understood yet.

Rule for anyone picking this up: a repair that changes nothing is not neutral. Each of the three
above cost a ten minute run to rule out, and the next person would have paid it again.

## A video lane now reaches the exported file (23 Dec)

The lane was built, logged and dropped: run 51269641404 exported the base clip alone. Two causes, in
order:

1. The composition path is the only place the lane sequences are built, and a project with one
   untouched clip never took it. `!lanes.isEmpty()` is part of the condition now.
2. The first sequence of a Composition is the one drawn on top (measured 50787063730), and the
   lanes were added after the base, so the base covered them. The lanes go first.

Then the frames. A lane sequence loses the incoming item's first two frames at 15 fps (67 ms each),
so:
- a 1000 ms pad put the lane at 0.867 instead of 1.000 (run 51281335520);
- extending each item's end moved the lane instead of closing the hole (51279037793, 59 frames);
- a transparent copy of the base clip as the composition's first sequence, one item, fixed the frame
  timeline completely: 60 frames in 4.000 s with no gap at all (51283556445).

Final measured state (run 51288058344): 60 frames, no gaps, 4.000 s, `avg_frame_rate=15/1`, the
lane covering 1.133-1.933 where the timeline says 1.000-2.000 - one frame at each edge, and one
frame is 67 ms on this material. That is the source's own resolution, not a tuning error.

The test that measures this reads a corner pixel with OPTION_CLOSEST: the fixture is a green field
with a red square in the middle, so a centre sample could never tell the lane from the base, and
OPTION_CLOSEST_SYNC answered 1.5 s with the 2.5 s frame.

## Close of 23 Dec

Full suite on HEAD 67260eb: 76 device tests, 0 skipped, 0 failed (run 51335570840, 29m 43s). Before
this morning the same suite was 74 tests with four of them skipping themselves through Assume.

A timeline that mixes a clip with audio and a clip without exports at 2x and lands exactly on the
length: `timeline audio=true forceSilent=false`, exportMs=17000 compositionMs=17000 for a 34 s
project (run 51348706396). The silent-track repair therefore covers the mixture as well as the
all-silent case.

Still not measured: a project of five to eight minutes. The attempt at eight minutes ends on the
emulator's job timeout, which is a limit of the machine, not a result about the app.

## 77/77 (23 Dec, run 51362523395)

Finished 77 tests, 0 skipped, 0 failed, BUILD SUCCESSFUL in 29m 41s.

The forced silent track had to be narrowed first: forcing one onto a composition whose sequences do
not line up broke the lane export with 1001 (run 51351187365, the lane test passed alone and failed
in the suite). It now applies only when the composition is a single sequence, which is the case it
was written for.
