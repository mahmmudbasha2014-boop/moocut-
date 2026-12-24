# Lessons from 24 Dec 2026 — the day the measurements were wrong, not the code

Written after a day in which four checks said the wrong thing and every one of them was caught by
comparing the number against a second source, never by reading the code again.

## 1. The tool measures the moment or thing you name, or it measures nothing

- `MediaMetadataRetriever.OPTION_CLOSEST_SYNC` returns the nearest **keyframe**, not the frame at the time
  asked for. Two tests read a picture from about 1.5 s while claiming 2.8 s, and reported two working
  features as broken: the mask's soft edge (64 px of fade where the file has 18) and the colour removal's
  strength (0.12 of the picture surviving where the file has 0.000). `OPTION_CLOSEST` decodes the frame that
  was named.
- A fade width counted across the whole middle row of a content-rich clip counted the video's own
  mid-brightness pixels as fade. On a flat-colour clip, walking in from the mask's own edge, the same
  measurement reads 18 px and 230 px instead of 347 px twice.
- A gate that ran `setExportForTest(2, ...)` to make the export last long enough to photograph its progress
  bar never looked at the size of the file: 1080p could have been a 720p file with a different label and
  nobody would have known. It is 1920×1080, and now a test says so.

## 2. An automated edit without an assertion is a claim, not a change

A script replaced two blocks of a test, the text did not match, `str.replace` returned the string unchanged,
and the commit message said the change was made. It was caught only because the numbers came back
byte-identical to the run before. Every replacement in these scripts now asserts that the text was found
before it is replaced.

## 3. A green run that leaves no number behind is a claim without evidence

Four new checks printed their numbers only inside a failure message, so a passing run left nothing to read
and the next person could not tell what had been measured. Each check now logs the numbers it compared,
pass or fail.

## 4. One renderer or two, the test decides

The preview player is a `MediaPlayer` on a `TextureView` and cannot take a GL effect, so the colour removal
is drawn on the playhead by a CPU twin of the shader. That is two copies of one rule, and it is allowed
only because a device test compares the two on the same moment of the same clip in three cases (the real key
colour, a colour that is not in the picture, and a tolerance wide enough to take the object). Measured:
preview black 0.88 / file 0.88 (mean pixel difference 0.35 levels of 255), 0.0 / 0.0 (4.76), 1.0 / 1.0 (0.0).

## 5. What is proven today, with its numbers

| Claim | The number |
|---|---|
| Mask size keys reach the file | 198 px of picture at 0.2 s → 961 px at 3.2 s, corners black throughout |
| Mask feather keys reach the file | 18 px of fade at 0.7 s → 230 px at 2.5 s |
| Colour strength keys reach the file | 0.122 of the picture survives at 0.7 s, 0.000 at 2.8 s |
| Preview matches the file | three cases, worst mean difference 4.76 levels |
| 1080p is really 1080p | 480p → 854×480, 720p → 1280×720, 1080p → 1920×1080, all 4017 ms |
| 1080p costs | a 60 s clip exports in 66 s: 1.10× realtime on the emulator |
| Keys survive a project save | device test runs the app's own snap, save, disk read and restore |

## 6. A failure's name must say the cause, not the symptom

"No video track" described what a half-written file looks like, and cost a second look at a test that had
already found the right thing. When the cause is known, the message says it: "the reader opened the file
before the copy finished", "the clip had not loaded, so the trim was refused", "the frame read was the
nearest keyframe, not the time named". A failure that names its symptom gets diagnosed twice.

## 7. Red runs are a count to bring down, not to explain

24 Dec: 39 runs in 24 hours, 19 green, 19 red. Six of the red ones were three real causes: one compile
error counted twice (ci and emu-one on the same broken commit), and two tests that measured the wrong thing.
The fix is fewer runs, not quieter notifications: the compile and host-unit steps are the gate, and a single
test is dispatched to the emulator only when it is new.

## 8. A threshold measured on one frame proves nothing

`corner < 20` and `centre > 40` both passed on a frame that is black everywhere, which is exactly what a
broken export looks like: a test that says yes to black protects nothing. Every threshold now carries a
control measurement from the same frame - the centre against the corner, the bright count inside a caption's
time against the count outside it - so a frame that is dark or empty everywhere fails instead of passing.

The rule: a number has no meaning alone. "High" and "low" only exist beside another number.

## 9. Break the test on purpose, once

The mask test was given an impossible expectation (`corner > 200` where the frame has 0.0) and the run went
red with the measurement beside the failure: `corner=0.0 centre=194.865 ratio=194.9`. An assertion that
cannot fail is not a check, it is reassurance, and reassurance is worse than nothing because it stops
someone looking.

## 10. Waiting is an assumption; a state is a measurement

Twenty-three tests slept two or three seconds after the editor appeared and then drove it. They were
converted to wait for the length the app itself reads, and all twenty-three still passed: if they had been
measuring behaviour the conversion would have changed nothing, so the sleep was the assumption, not the
measurement. That is the reason they must not go back to timers.

## 11. Compare the signal with its background, not with zero

A caption changed 743 pixels in a frame that already had 120032 bright ones. A threshold of 40 passes on
that, and compression noise passes on it too: the test was measuring the encoder, not the caption. A number
means something only beside its background - the same statistic taken just outside the region the feature
occupies, on the same frame. The caption has to beat its own background or it is not a caption.

The same defect in a different shape: comparing 4.2 s of a moving video with 5.0 s of the same file and
calling the difference "the caption". Two different pictures differ for many reasons. Either compare the same
moment with and without the feature, or do not claim the difference.

## 12. Verify a claim about the code with the code, not with memory

A report listed six changed thresholds; four had been written. The gap was found by grepping for the text
that should have been there, not by re-reading the plan. Any table that says "done" gets checked against the
code before it is sent, one row at a time.
