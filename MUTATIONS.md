# Mutation proofs

Every threshold in this repo is proved load-bearing by breaking it once and watching the test go red.
A test that stays green when its threshold is removed protects nothing, and is removed rather than kept.

Rules:

- A mutation commit is named `MUTATION(expect-fail): <what was broken>` so `git log --grep=MUTATION` lists them.
- Each one is followed by a revert commit. `main` is always correct; the pairs stay in the history because they
  are the evidence, and rewriting the history would erase it and break every link to an older run.
- **No tag and no release on a `MUTATION` commit.** Before any build that leaves the repo, check
  `git log -1 --format=%s` and confirm it does not start with `MUTATION`.

Commits from 24-25 Dec were written before the naming rule; they carry their numbers here instead.

| commit | threshold broken | what the red run printed | revert |
|---|---|---|---|
| `d94a166` | `maskSizeKeysReachExportedFile`: `small > 20` → `100000` | `the shape shows no picture at all (345 px)` · `visible px 0.8s=345 3.2s=1444 corners=0.0/0.0` | `2ccbdbd` |
| `8748aa9` | `maskFeatherReachesExportedFile` — **wrong test**: the same line in `maskReachesExportedFile` was changed | the run passed, so it proved nothing; the mutation had missed its test | `e13306e` (corrected) |
| `e13306e` | `maskFeatherReachesExportedFile`: `centre > corner*3+20` → `100000` | `the mask made no difference: corner 0.0 and centre 194.865` | `d12f86f` |
| `d12f86f` | `captionTimingReachesExportedFile`: `bi > be+60 && bi > be*2` → `100000` | `the caption did not change the frame by a margin: 0 outside, 986 inside` | `f197a00` |
| `f197a00` | `captionsAndSpeedOnThirtyFpsSource`: `abs(bc-bn) > 40` → `100000` | `the caption must change the frame at 0.75 s (with 120775, without 120032)` — and the 743-pixel gap turned out to be encoder noise, which is why the test was rebuilt around the caption band | `b39cb64` |
| `a692957` | the original defect itself: `frameAtMillis(out,750)` back to `750000` | `asked for the frame at 750000 ms but fast_captioned30.mp4 is only 1997 ms long` | `89548ef` |
| `e66b9f5` | `captionTimingScalesWithSpeed`: look at a fixed 1500 ms whatever the speed | `the caption is not where 0.5x puts it: cue 2000-4000 ms, band 0 against outside 0` | `1d76381` |
| `9effe43` | `AsrRanges.MIN_MS = 300` → `0` | `theLastCueAlsoGetsTheFloor FAILED`; the other floor test stayed green and was deleted, because the hold rule already covered its case | `b7f3bff` |
| `f92eaec` | the defect `ebe4030` fixed, put back: the rounded rectangle's middle added twice in `MaskGeometry.inside` | `the centre column must pass through the hole, top=-1 bottom=-1` and `kind 2: the centre must be a hole`; 160 tests, 2 failed | `c0f43f5` (it also carries the MUTATIONS row: the revert's own commit failed on a corrupt local object, so the same commit holds both) |
| `a7a6703` | the preview stops drawing the mask | first run died before any test started (`Starting 0 tests`, no artifacts) — **no evidence**, re-run pending | pending |
