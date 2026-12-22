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
