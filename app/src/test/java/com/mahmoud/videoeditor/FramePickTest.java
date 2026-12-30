package com.mahmoud.videoeditor;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/** اللافتة لازم تقول الطلب اللي اتبعت، والفرع اللي اشتغل.
 *  العيب اللي التست ده بيقفله: `OPTION_CLOSEST_SYNC` كان بيتكتب `CLOSEST`، فاللوج كان بيبقى رواية. */
public class FramePickTest {

  @Test public void everyBranchHasItsOwnLabel() {
    assertEquals("SCALED_CLOSEST", FramePick.label(1, true, false));
    assertEquals("CLOSEST", FramePick.label(2, true, false));
    assertEquals("SYNC", FramePick.label(2, false, false));
    assertEquals("SYNC(fallback)", FramePick.label(3, true, false));
    assertNotEquals(FramePick.label(2, true, false), FramePick.label(2, false, false));
    assertNotEquals(FramePick.label(2, true, false), FramePick.label(3, true, false));
    assertNotEquals(FramePick.label(1, true, false), FramePick.label(2, true, false));
  }

  @Test public void theForcedRunNeverClaimsAnExactLabel() {
    assertEquals("none", FramePick.label(1, true, true));
    assertEquals("SYNC", FramePick.label(2, true, true));
    assertEquals("SYNC(fallback)", FramePick.label(3, true, true));
  }
}
