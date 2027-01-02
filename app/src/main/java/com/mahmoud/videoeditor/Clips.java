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

  /**
   * Whether two pieces of one clip can be put back together: they touch in the source file and nothing was
   * deleted between them, so joining them takes nothing away and adds nothing. A piece that was moved away
   * from its neighbour, or a deleted part sitting between them, is a gap and is refused.
   */
  static boolean canJoinPieces(Clip c, int i) {
    if (c == null || i < 0) return false;
    List<long[]> p = c.segments();
    if (i + 1 >= p.size()) return false;
    return p.get(i)[1] == p.get(i + 1)[0];
  }

  /**
   * Joins piece i with the piece after it by removing the cut between them. One step, and the caller's undo
   * stack only has to remember that cut: putting the same split back is the exact inverse.
   */
  static boolean joinPieces(Clip c, int i) {
    if (!canJoinPieces(c, i)) return false;
    long cut = c.segments().get(i)[1];
    return c.splits.remove(Long.valueOf(cut));
  }

  /**
   * Whether two clips can become one: same file, the first ends exactly where the second starts (no gap, no
   * overlap), neither was reordered, and they carry the same volume. Anything else would lose frames or
   * quietly change a setting the person chose.
   */
  static boolean canJoin(Clip a, Clip b) {
    if (a == null || b == null) return false;
    if (!a.uri.equals(b.uri)) return false;
    if (a.outMs != b.inMs) return false;
    if (a.reordered() || b.reordered()) return false;
    if (!a.order.isEmpty() || !b.order.isEmpty()) return false;
    return a.vol == b.vol;
  }

  /**
   * The two clips as one: the first clip's in, the second clip's out, so every frame between them is still
   * there. Cuts and deleted parts from both are kept. Returns null when {@link #canJoin} says no.
   */
  static Clip join(Clip a, Clip b) {
    if (!canJoin(a, b)) return null;
    Clip m = new Clip(a.uri, Math.max(a.sourceDurationMs, b.sourceDurationMs), a.name);
    m.inMs = a.inMs;
    m.outMs = b.outMs;
    m.vol = a.vol;
    for (Long sp : a.splits) if (!m.splits.contains(sp)) m.splits.add(sp);
    for (Long sp : b.splits) if (!m.splits.contains(sp)) m.splits.add(sp);
    m.holes.addAll(a.holes);
    m.holes.addAll(b.holes);
    return m;
  }

  static long total(List<Clip> clips) { long t = 0; for (Clip c : clips) t += c.lengthMs(); return t; }

  private Clips() {}
}
