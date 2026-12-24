package com.mahmoud.videoeditor;

import java.util.ArrayList;
import java.util.List;

/**
 * A clip longer than the recogniser's comfortable window is transcribed in overlapping windows and put back
 * together, so a three- or five-minute video gets captions instead of a refusal.
 *
 * <p>The windows overlap so a word cut in half at a boundary is heard whole in one of them. The overlap
 * therefore produces the same words twice, and the merge drops the second copy by time, not by text: two
 * identical words can be two real words.
 *
 * <p>Pure Java with no Android calls, so it is tested on the host.
 */
final class AsrChunks {

  /** Long enough that the recogniser keeps context, short enough to stay inside its memory. */
  static final long WINDOW_MS = 30000;

  /** Overlap so a word on a boundary is not cut in half. */
  static final long OVERLAP_MS = 1500;

  private AsrChunks() {}

  /** The windows covering [0, totalMs), each with the overlap already added to its end. */
  static List<long[]> windows(long totalMs) {
    List<long[]> out = new ArrayList<>();
    if (totalMs <= 0) return out;
    long step = WINDOW_MS - OVERLAP_MS;
    for (long start = 0; start < totalMs; start += step) {
      long end = Math.min(totalMs, start + WINDOW_MS);
      out.add(new long[] {start, end});
      if (end >= totalMs) break;
    }
    return out;
  }

  /**
   * The windows' transcripts as one, with every time moved to the clip's own clock and the words the
   * overlap repeated kept once. Lines are the recogniser's own: "S" a segment, "T" a token.
   */
  static String merge(List<String> parts, List<long[]> windows) {
    StringBuilder out = new StringBuilder();
    long acceptedUpTo = Long.MIN_VALUE;
    for (int i = 0; i < parts.size(); i++) {
      long offset = windows.get(i)[0];
      String part = parts.get(i);
      if (part == null) continue;
      for (String line : part.split("\n")) {
        String[] p = line.split("\t", 4);
        if (p.length < 4) continue;
        long s, e;
        try {
          s = Long.parseLong(p[1].trim()) + offset;
          e = Long.parseLong(p[2].trim()) + offset;
        } catch (NumberFormatException bad) {
          continue;
        }
        // The same word heard again in the overlap is already in the output.
        if (s < acceptedUpTo) continue;
        if (e <= s) e = s + 1;
        acceptedUpTo = Math.max(acceptedUpTo, e);
        out.append(p[0]).append('\t').append(s).append('\t').append(e).append('\t').append(p[3]).append('\n');
      }
    }
    return out.toString();
  }
}
