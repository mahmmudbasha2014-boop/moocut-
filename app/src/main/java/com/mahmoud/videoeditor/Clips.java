package com.mahmoud.videoeditor;

import android.net.Uri;
import java.util.ArrayList;
import java.util.List;

/** A project is a list of clips. Each clip is a range of one source file, with its own cuts inside that range. */
final class Clips {

  /** One piece of the finished video: a range of one source file, ready to be exported. */
  static final class Seg {
    final Uri uri; final long a, b;
    /** Volume index of the clip this piece came from: 0 mute, 1 half, 2 full, 3 louder. */
    final int vol;
    Seg(Uri uri, long a, long b) { this(uri, a, b, 2); }
    Seg(Uri uri, long a, long b, int vol) { this.uri = uri; this.a = a; this.b = b; this.vol = vol; }
    long lengthMs() { return b - a; }
  }

  /** One clip on the timeline: its own file, its own in/out, its own splits and deleted parts. */
  static final class Clip {
    final Uri uri;
    final long sourceDurationMs;
    final String name;
    long inMs, outMs;
    /** This clip's own volume: 0 mute, 1 half, 2 full, 3 louder. Default full. */
    int vol = 2;
    final ArrayList<Long> splits = new ArrayList<>();
    final ArrayList<long[]> holes = new ArrayList<>();
    final ArrayList<Long> order = new ArrayList<>();

    Clip(Uri uri, long sourceDurationMs, String name) {
      this.uri = uri;
      this.sourceDurationMs = Math.max(1, sourceDurationMs);
      this.name = name == null ? "" : name;
      this.outMs = this.sourceDurationMs;
    }

    List<long[]> segments() { return Clips.segments(inMs, outMs, splits, holes, order); }

    long lengthMs() { long t = 0; for (long[] s : segments()) t += s[1] - s[0]; return t; }

    boolean reordered() {
      List<long[]> l = segments();
      for (int i = 1; i < l.size(); i++) if (l.get(i)[0] < l.get(i - 1)[0]) return true;
      return false;
    }
  }

  /**
   * The pieces of [startMs,endMs] that survive: deleted parts removed, then cut at the splits,
   * then reordered per the user's order list. Pure, so it is unit tested on the host.
   */
  static List<long[]> segments(long startMs, long endMs, List<Long> splits, List<long[]> holes, List<Long> order) {
    ArrayList<long[]> base = new ArrayList<>();
    for (long[] sg : Segments.keep(startMs, endMs, holes)) {
      long a = sg[0];
      for (long sp : splits) if (sp > a + 99 && sp < sg[1] - 99) { base.add(new long[] {a, sp}); a = sp; }
      base.add(new long[] {a, sg[1]});
    }
    ArrayList<long[]> out = new ArrayList<>();
    if (order != null) for (Long o : order) for (long[] c : base) if (c[0] == o && !out.contains(c)) { out.add(c); break; }
    for (long[] c : base) if (!out.contains(c)) out.add(c);
    return out;
  }

  /**
   * Places one clip's captions on the exported timeline. A cue is timed relative to captionStart in
   * that clip's own source time; the export lays every clip's pieces one after another, so a cue that
   * falls inside a piece moves by everything exported before that piece. Returns {startMs,endMs,cueIndex}
   * triples in export time, in order; cues outside the clip's kept pieces are dropped.
   */
  /**
   * Places one clip's captions on the exported timeline. A cue is timed relative to captionStart in
   * that clip's own source time; the export lays every clip's pieces one after another, so a cue that
   * falls inside a piece moves by everything exported before that piece. Returns {startMs,endMs,cueIndex}
   * triples, in order; cues outside the clip's kept pieces are dropped. Times are source times: the
   * speed change is applied to the finished frames afterwards, so it needs no adjustment here.
   */
  static List<long[]> exportCueWindows(List<Clip> clips, int clipIndex, long captionStart, List<long[]> cues) {
    ArrayList<long[]> out = new ArrayList<>();
    if (captionStart < 0 || clipIndex < 0 || clipIndex >= clips.size()) return out;
    long off = 0;
    for (int ci = 0; ci < clips.size(); ci++) {
      for (long[] sg : clips.get(ci).segments()) {
        if (ci == clipIndex) {
          for (int i = 0; i < cues.size(); i++) {
            long a = captionStart + cues.get(i)[0], b = captionStart + cues.get(i)[1];
            long s = Math.max(a, sg[0]), e = Math.min(b, sg[1]);
            if (e > s) out.add(new long[] {off + (s - sg[0]), off + (e - sg[0]), i});
          }
        }
        off += sg[1] - sg[0];
      }
    }
    out.sort((x, y) -> Long.compare(x[0], y[0]));
    return out;
  }

  static long total(List<Clip> clips) { long t = 0; for (Clip c : clips) t += c.lengthMs(); return t; }

  private Clips() {}
}
