package com.mahmoud.videoeditor;

import java.util.ArrayList;
import java.util.List;

/**
 * Captions for a clip the person has already cut: the recogniser hears only the parts that survived, and each
 * part's words are moved back onto the clip's own clock.
 *
 * <p>Before this, the caption button refused as soon as a middle part had been deleted, which is the first
 * thing a person does with a long recording. The words of a kept part are still in the clip's time, so the
 * export can place them where the picture is.
 *
 * <p>Pure Java with no Android calls, so it is tested on the host.
 */
final class AsrRanges {

  private AsrRanges() {}

  /** The cues of the kept parts, each part's words moved to the clip's clock by that part's start. */
  static List<CaptionOverlay.Cue> cues(List<long[]> kept, List<String> transcripts) {
    List<CaptionOverlay.Cue> out = new ArrayList<>();
    if (kept == null) return out;
    for (int i = 0; i < kept.size(); i++) {
      long offset = kept.get(i)[0];
      String raw = transcripts != null && i < transcripts.size() ? transcripts.get(i) : null;
      if (raw == null || raw.isEmpty()) continue;
      List<CaptionOverlay.Cue> part = CaptionWords.hasTokens(raw)
          ? CaptionWords.cues(CaptionWords.words(raw))
          : CaptionCues.tidy(CaptionOverlay.parse(raw));
      for (CaptionOverlay.Cue c : part) {
        long s = offset + c.startMs;
        long e = offset + c.endMs;
        // A part is only as long as the piece that was heard: a word cannot outlive it.
        long partEnd = kept.get(i)[1];
        if (s >= partEnd) continue;
        if (e > partEnd) e = partEnd;
        if (e > s) out.add(new CaptionOverlay.Cue(s, e, c.text));
      }
    }
    return stretch(out);
  }

  /** The shortest a caption may stay on screen. The recogniser sometimes gives a word a start and an end one
   *  millisecond apart (measured: 6000-6001 on a six second clip), and a caption that lives for a millisecond
   *  is not a caption - the file exports and the words are effectively missing. */
  static final long MIN_MS = 300;

  /** Gives every cue at least {@link #MIN_MS} on screen, without running into the cue after it. */
  static List<CaptionOverlay.Cue> stretch(List<CaptionOverlay.Cue> in) {
    List<CaptionOverlay.Cue> out = new ArrayList<>();
    for (int i = 0; i < in.size(); i++) {
      CaptionOverlay.Cue c = in.get(i);
      long s = c.startMs, e = c.endMs;
      long limit = i + 1 < in.size() ? in.get(i + 1).startMs : Long.MAX_VALUE;
      if (e - s < MIN_MS) e = Math.min(s + MIN_MS, Math.max(e, limit));
      out.add(new CaptionOverlay.Cue(s, e, c.text));
    }
    return out;
  }
}
