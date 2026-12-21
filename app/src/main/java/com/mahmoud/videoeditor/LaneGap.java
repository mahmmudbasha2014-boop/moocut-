package com.mahmoud.videoeditor;

/**
 * Where the second video lane's clip sits on the timeline, and how much empty space sits before it.
 *
 * <p>The export builds each lane as its own sequence, and a sequence has no gap at the head, so a
 * clip that starts late needs a padding item in front of it. Keeping the arithmetic here means the
 * drawn block, the drag and the export all agree on the same numbers.
 */
public final class LaneGap {
  private LaneGap(){}

  /** A start clamped to the timeline: never before 0, never so late the clip falls off the end. */
  public static long clampStart(long startMs,long baseMs,long lenMs){
    long latest=Math.max(0,baseMs-Math.max(1,lenMs));
    return Math.max(0,Math.min(latest,startMs));
  }

  /** The lane clip's span on the timeline: {start, end}, always inside the base clip. */
  public static long[] span(long startMs,long lenMs,long baseMs){
    long s=clampStart(startMs,baseMs,lenMs);
    long e=Math.max(s,Math.min(Math.max(0,baseMs),s+Math.max(0,lenMs)));
    return new long[]{s,e};
  }

  /** Milliseconds of padding the lane needs in front of its clip so the clip starts at startMs. */
  public static long padMs(long startMs){return Math.max(0,startMs);}

  /**
   * Milliseconds of padding a lane needs after its clip so its sequence is exactly as long as the
   * whole composition. The composition's length has to be the same for every sequence: a lane that
   * stops early must not shorten the file.
   */
  public static long tailPadMs(long laneEndMs,long compositionMs){return Math.max(0,compositionMs-Math.max(0,laneEndMs));}
}
