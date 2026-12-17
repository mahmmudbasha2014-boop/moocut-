package com.mahmoud.videoeditor;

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
}
