package com.mahmoud.videoeditor;

/** One rule the export has to pass before it may be saved: it must be as long as the part that was selected. */
final class ExportGate {
  /** How far the finished file may drift from the selected length, in milliseconds (about three frames). */
  static final long TOLERANCE_MS = 120;

  private ExportGate() {}

  /**
   * How long the finished file should be: the whole timeline, not just the base clip. A lane that runs
   * past the end of the base clip makes the composition longer, the way a timeline is as long as its
   * longest track.
   */
  static long compositionMs(long baseMs, long[] laneEndsMs) {
    long out = baseMs;
    if (laneEndsMs != null) for (long e : laneEndsMs) if (e > out) out = e;
    return out;
  }

  static boolean lengthOk(long outMs, long expectedMs) {
    return lengthOk(outMs, expectedMs, TOLERANCE_MS);
  }

  /**
   * How far a file may drift when a cut lands between two frames. A cut at a time that is not on the
   * source's frame grid cannot be honoured exactly: the encoder can only start a segment on a frame, so
   * every cut boundary may cost up to one frame. On a 15 fps source that is 67 ms per boundary, and a
   * two-piece export came out 133 ms short (run 51063690865: 3867 ms against a requested 4000 ms) and was
   * refused as if the export were broken. The allowance is one frame per piece, never less than the flat
   * tolerance, so a real loss still fails.
   */
  static long toleranceMs(long frameMs, int pieces) {
    long t = TOLERANCE_MS;
    if (frameMs > 0 && pieces > 0) {
      long quantised = frameMs * pieces;
      if (quantised > t) t = quantised;
    }
    return t;
  }

  static boolean lengthOk(long outMs, long expectedMs, long toleranceMs) {
    if (outMs <= 0 || expectedMs <= 0) return false;
    return Math.abs(outMs - expectedMs) <= toleranceMs;
  }
}
