package com.mahmoud.videoeditor;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The timeline once transitions overlap the joins: where each segment starts, and how long the export is. */
public class TransitionsTest {

  @Test public void noTransitionLeavesTheTimelineAsItWas() {
    long[] lengths = {4000, 4000, 4000};
    assertEquals("three four second segments", 12000, Transitions.totalMs(lengths, 0));
    assertArrayEquals(new long[] {0, 4000, 8000}, Transitions.starts(lengths, 0));
    // two joins still exist, they just take nothing: the array is {0, 0}, not empty (this assertion said
    // "length 0" and failed in unit run 51924750197 — my expectation was wrong, not the code).
    assertArrayEquals("two joins, each taking nothing", new long[] {0, 0}, Transitions.overlaps(lengths, 0));
  }

  @Test public void aHalfSecondTransitionShortensTheWholeByEveryJoin() {
    long[] lengths = {4000, 4000, 4000};
    long[] ov = Transitions.overlaps(lengths, 500);
    System.out.println("MOOCUTTR ov=" + java.util.Arrays.toString(ov) + " total=" + Transitions.totalMs(lengths, 500)
        + " starts=" + java.util.Arrays.toString(Transitions.starts(lengths, 500)));
    assertArrayEquals("both joins take the full half second", new long[] {500, 500}, ov);
    assertEquals("three segments, two joins: 12000 - 1000", 11000, Transitions.totalMs(lengths, 500));
    assertArrayEquals(new long[] {0, 3500, 7000}, Transitions.starts(lengths, 500));
  }

  /** A short clip cannot give up more than half of itself, or the transition on its two ends would overlap
   *  each other and the clip would never show. The clamp is measured, not assumed. */
  @Test public void aShortClipGivesUpOnlyHalfOfItself() {
    long[] lengths = {4000, 600, 4000};
    long[] ov = Transitions.overlaps(lengths, 1000);
    System.out.println("MOOCUTTR clamped ov=" + java.util.Arrays.toString(ov) + " total=" + Transitions.totalMs(lengths, 1000));
    assertArrayEquals("a 600 ms clip gives 300 ms at each end", new long[] {300, 300}, ov);
    assertEquals("8600 - 600", 8000, Transitions.totalMs(lengths, 1000));
    assertTrue("the two overlaps must not meet inside the clip",
        ov[0] + ov[1] <= 600);
  }

  @Test public void oneSegmentHasNoJoin() {
    long[] lengths = {4000};
    assertEquals("a single segment is untouched", 4000, Transitions.totalMs(lengths, 1000));
    assertArrayEquals(new long[] {0}, Transitions.starts(lengths, 1000));
    assertEquals(0, Transitions.overlaps(lengths, 1000).length);
    assertEquals("no segments is nothing", 0, Transitions.totalMs(new long[0], 1000));
  }
}
