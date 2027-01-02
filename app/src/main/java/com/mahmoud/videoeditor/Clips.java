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
    /** True when this piece plays backwards: the export builds it from frames, last frame first. */
    final boolean reversed;
    Seg(Uri uri, long a, long b) { this(uri, a, b, 2, false); }
    Seg(Uri uri, long a, long b, int vol) { this(uri, a, b, vol, false); }
    Seg(Uri uri, long a, long b, int vol, boolean reversed) { this.uri = uri; this.a = a; this.b = b; this.vol = vol; this.reversed = reversed; }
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
    /** Frames held still inside this clip, in source time. */
    final ArrayList<Freeze> freezes = new ArrayList<>();
    /** This clip plays backwards. The picture is rebuilt from frames; its sound is not reversed. */
    boolean reversed = false;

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

  /** One frozen frame inside a clip: the source moment it holds and how long it holds. */
  static final class Freeze {
    /** Shorter than this and the hold is a stutter, not a freeze; longer and the timeline gets away from you. */
    static final long MIN_HOLD_MS = 200, MAX_HOLD_MS = 30000;
    final long atMs, holdMs;
    /** The JPEG of the held frame, written when the person froze it. The export draws this file. */
    final String stillPath;
    Freeze(long atMs, long holdMs) { this(atMs, holdMs, null); }
    Freeze(long atMs, long holdMs, String stillPath) { this.atMs = atMs; this.holdMs = holdMs; this.stillPath = stillPath; }
  }

  /**
   * Whether a frame can be held at this moment: inside the clip's kept pieces (a freeze inside a deleted
   * part would bring back the part that was removed), a sane hold length, and not on top of another freeze.
   */
  static boolean canFreeze(Clip c, long atMs, long holdMs) {
    if (c == null) return false;
    if (holdMs < Freeze.MIN_HOLD_MS || holdMs > Freeze.MAX_HOLD_MS) return false;
    boolean kept = false;
    for (long[] sg : c.segments()) if (atMs >= sg[0] && atMs <= sg[1]) { kept = true; break; }
    if (!kept) return false;
    for (Freeze f : c.freezes) if (Math.abs(f.atMs - atMs) < 200) return false;
    return true;
  }

  /** Holds the frame at atMs for holdMs. Returns false and changes nothing when {@link #canFreeze} says no. */
  static boolean freezeAt(Clip c, long atMs, long holdMs) { return freezeAt(c, atMs, holdMs, null); }

  /** Holds the frame at atMs for holdMs, drawing stillPath in the export when it is known. */
  static boolean freezeAt(Clip c, long atMs, long holdMs, String stillPath) {
    if (!canFreeze(c, atMs, holdMs)) return false;
    c.freezes.add(new Freeze(atMs, holdMs, stillPath));
    return true;
  }

  /** Every hold in the project in export time, as {exportMs, holdMs, stillPath} — what the export inserts. */
  static List<Object[]> freezesInExportOrder(List<Clip> clips) {
    ArrayList<Object[]> out = new ArrayList<>();
    long cum = 0;
    for (Clip c : clips) {
      for (Freeze f : c.freezes) out.add(new Object[] {cum + freezeExportMs(c, f), f.holdMs, f.stillPath});
      cum += lengthWithFreezes(c);
    }
    return out;
  }

  /** How much longer the finished file is than the timeline, because of the held frames. */
  static long totalHoldMs(List<Clip> clips) {
    long t = 0;
    for (Clip c : clips) for (Freeze f : c.freezes) t += f.holdMs;
    return t;
  }

  /** Removes the freeze at that moment, which is exactly what undoing one has to do. */
  static boolean unfreeze(Clip c, long atMs) {
    if (c == null) return false;
    for (int i = 0; i < c.freezes.size(); i++) {
      if (Math.abs(c.freezes.get(i).atMs - atMs) < 200) { c.freezes.remove(i); return true; }
    }
    return false;
  }

  /** How long the whole project plays, holds included — what a sound effect has to fit inside. */
  static long totalWithFreezes(List<Clip> clips) {
    long t = 0;
    for (Clip c : clips) t += lengthWithFreezes(c);
    return t;
  }

  /** How long the clip plays including the frames it holds still. */
  static long lengthWithFreezes(Clip c) {
    long t = c.lengthMs();
    for (Freeze f : c.freezes) t += f.holdMs;
    return t;
  }

  /** Where a moment of the source file lands in the exported file, ignoring the holds. */
  static long exportOffsetOf(Clip c, long sourceMs) {
    long off = 0;
    for (long[] sg : c.segments()) {
      if (sourceMs <= sg[0]) return off;
      if (sourceMs < sg[1]) return off + (sourceMs - sg[0]);
      off += sg[1] - sg[0];
    }
    return off;
  }

  /** Where a freeze starts in the exported file: the moment it holds, moved by the cuts and by every hold before it. */
  static long freezeExportMs(Clip c, Freeze f) {
    long off = exportOffsetOf(c, f.atMs);
    for (Freeze g : c.freezes) if (g.atMs < f.atMs) off += g.holdMs;
    return off;
  }

  /**
   * Whether this clip can be reversed: the picture is rebuilt frame by frame, so a clip that was cut up or
   * moved around has no single backwards order, and a long one takes too long to grab.
   */
  static String reverseRefusal(Clip c, float fps) {
    if (c == null) return "مفيش مقطع مفتوح.";
    if (!c.splits.isEmpty() || !c.holes.isEmpty() || !c.order.isEmpty())
      return "العكس بيمشي على مقطع كامل من غير تقسيم أو حذف. رجّع التقسيمات الأول.";
    return Reverse.refusal(c.lengthMs(), fps);
  }

  static long total(List<Clip> clips) { long t = 0; for (Clip c : clips) t += c.lengthMs(); return t; }

  private Clips() {}
}
