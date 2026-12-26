package com.mahmoud.videoeditor;

/**
 * Where each segment sits once a transition is put between them, and how long the whole thing is.
 *
 * <p>A transition overlaps the end of one segment with the start of the next, so the composition gets
 * shorter by the overlap at every join. That is the arithmetic behind a cross-fade, and getting it wrong is
 * how a five second project exports as four and a half: the file is measured against this number, so it is
 * defined once here and measured on the host.
 *
 * <p>Pure Java with no Android calls.
 */
final class Transitions {

  private Transitions() {}

  /** The overlap the transition can actually take at one join: never more than half of the shorter side, or
   *  a short clip would be swallowed whole by the transition on both ends. */
  static long overlapAt(long beforeMs, long afterMs, long wantedMs) {
    if (wantedMs <= 0 || beforeMs <= 0 || afterMs <= 0) return 0;
    return Math.min(wantedMs, Math.min(beforeMs, afterMs) / 2);
  }

  /** The overlap at every join, in order: length n-1 for n segments. */
  static long[] overlaps(long[] lengthsMs, long wantedMs) {
    if (lengthsMs == null || lengthsMs.length < 2) return new long[0];
    long[] out = new long[lengthsMs.length - 1];
    for (int i = 0; i < out.length; i++) out[i] = overlapAt(lengthsMs[i], lengthsMs[i + 1], wantedMs);
    return out;
  }

  /** Where each segment starts in the composition, after every overlap before it. */
  static long[] starts(long[] lengthsMs, long wantedMs) {
    if (lengthsMs == null || lengthsMs.length == 0) return new long[0];
    long[] ov = overlaps(lengthsMs, wantedMs);
    long[] out = new long[lengthsMs.length];
    long at = 0;
    for (int i = 0; i < lengthsMs.length; i++) {
      out[i] = at;
      at += Math.max(0, lengthsMs[i]);
      if (i < ov.length) at -= ov[i];
    }
    return out;
  }

  /** The composition's length: every segment, minus the overlap at every join. */
  static long totalMs(long[] lengthsMs, long wantedMs) {
    if (lengthsMs == null || lengthsMs.length == 0) return 0;
    long[] ov = overlaps(lengthsMs, wantedMs);
    long sum = 0;
    for (long l : lengthsMs) sum += Math.max(0, l);
    for (long o : ov) sum -= o;
    return Math.max(0, sum);
  }
}
