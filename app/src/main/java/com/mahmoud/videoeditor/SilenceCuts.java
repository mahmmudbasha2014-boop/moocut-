package com.mahmoud.videoeditor;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds the stretches of a clip that are only silence, so «حذف السكتات» can remove them.
 *
 * <p>The audio is cut into short windows and each window is measured in dBFS. A run of quiet windows
 * becomes a cut only when it is long enough to be a pause between words, and the ends of the run are
 * pulled in by a small pad so the first and last syllable are never clipped. Leading and trailing
 * silence is left alone: that is what the trim handles are for.
 *
 * <p>Pure Java with no Android calls, so it is unit tested on the host.
 */
final class SilenceCuts {

  /** Length of one measured window. */
  static final int WINDOW_MS = 20;

  /** Quietest to loudest threshold, in dBFS, for the three sensitivity steps. */
  static final float[] THRESHOLDS_DB = {-50f, -42f, -34f};

  /** A pause shorter than this is a breath between words, not a gap to remove. */
  static final long MIN_SILENCE_MS = 400;

  /** Kept at each end of a cut so a word is never clipped. */
  static final long PAD_MS = 120;

  /** A cut left shorter than this after the pad is not worth making. */
  static final long MIN_CUT_MS = 150;

  private SilenceCuts() {}

  /** RMS level of every window of these samples, in dBFS (0 = full scale, -60 = very quiet). */
  static float[] levels(float[] pcm, int sampleRate) {
    int per = Math.max(1, sampleRate * WINDOW_MS / 1000);
    int count = pcm == null ? 0 : pcm.length / per;
    float[] out = new float[count];
    for (int w = 0; w < count; w++) {
      double sum = 0;
      for (int i = 0; i < per; i++) {
        float v = pcm[w * per + i];
        sum += v * v;
      }
      double rms = Math.sqrt(sum / per);
      out[w] = rms <= 1e-7 ? -100f : (float) (20 * Math.log10(rms));
    }
    return out;
  }

  /** The cuts for these window levels, in milliseconds from the start of the clip. */
  static List<long[]> cuts(float[] levelsDb, long startMs, int sensitivity) {
    List<long[]> out = new ArrayList<>();
    if (levelsDb == null || levelsDb.length == 0) return out;
    float threshold = THRESHOLDS_DB[Math.max(0, Math.min(THRESHOLDS_DB.length - 1, sensitivity))];
    int runStart = -1;
    for (int i = 0; i <= levelsDb.length; i++) {
      boolean quiet = i < levelsDb.length && levelsDb[i] <= threshold;
      if (quiet && runStart < 0) runStart = i;
      if (!quiet && runStart >= 0) {
        add(out, runStart, i, levelsDb.length, startMs);
        runStart = -1;
      }
    }
    return out;
  }

  private static void add(List<long[]> out, int fromWindow, int toWindow, int windows, long startMs) {
    // Leading or trailing silence stays: removing it would move the clip's own start and end.
    if (fromWindow == 0 || toWindow >= windows) return;
    long a = startMs + (long) fromWindow * WINDOW_MS + PAD_MS;
    long b = startMs + (long) toWindow * WINDOW_MS - PAD_MS;
    if (b - a < MIN_CUT_MS) return;
    if ((long) (toWindow - fromWindow) * WINDOW_MS < MIN_SILENCE_MS) return;
    out.add(new long[] {a, b});
  }
}
