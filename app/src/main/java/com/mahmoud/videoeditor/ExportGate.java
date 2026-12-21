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
    if (outMs <= 0 || expectedMs <= 0) return false;
    return Math.abs(outMs - expectedMs) <= TOLERANCE_MS;
  }
}
