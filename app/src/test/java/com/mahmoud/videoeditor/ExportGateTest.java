package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ExportGateTest {
  @Test public void exactLengthPasses() {
    assertTrue(ExportGate.lengthOk(4200, 4200));
  }

  @Test public void oneFrameShortStillPasses() {
    assertTrue(ExportGate.lengthOk(4200 - 33, 4200));
  }

  @Test public void theZeroPointSevenFiveEightBugIsRejected() {
    // 5.758549s clip exported from 5.0s to the end: 758ms against a 4200ms selection.
    assertFalse(ExportGate.lengthOk(758, 4200));
  }

  @Test public void anOverlongFileIsRejected() {
    assertFalse(ExportGate.lengthOk(5758, 4200));
  }

  @Test public void nonsenseLengthsAreRejected() {
    assertFalse(ExportGate.lengthOk(0, 4200));
    assertFalse(ExportGate.lengthOk(4200, 0));
  }

  @Test public void theReferenceLengthIsTheWholeTimelineNotTheBaseClip() {
    // base 5759 ms and one lane ending at 7261 ms: the file is expected to be 7261, the number the app
    // measured on the real export, not the 5759 it used to demand.
    assertEquals(7261, ExportGate.compositionMs(5759, new long[]{7261}));
    assertTrue(ExportGate.lengthOk(7261, ExportGate.compositionMs(5759, new long[]{7261})));
    // a lane that ends before the base does not shorten the file
    assertEquals(5759, ExportGate.compositionMs(5759, new long[]{1500, 4000}));
    // no lanes at all: the base clip is the timeline
    assertEquals(5759, ExportGate.compositionMs(5759, null));
  }

  @Test public void theGateStillRefusesAFileShorterThanTheTimeline() {
    // a gate that only accepts the right number proves nothing: the wrong file must be refused too
    long expect = ExportGate.compositionMs(5759, new long[]{7261});
    assertFalse(ExportGate.lengthOk(5759, expect));
    assertFalse(ExportGate.lengthOk(5759, 5759 + 200));
    assertTrue(ExportGate.lengthOk(7261, expect));
  }
}
