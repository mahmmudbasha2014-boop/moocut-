package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

/**
 * The clock line shows two numbers for the same instant: the clock, and how much is selected. While a handle is
 * held they must read the same second. They did not on the device (run 52364381761): the handle sat at 17960 ms,
 * the clock floored it to 00:17 and the selection rounded it to 18.0, so the line read "00:17 / 00:30 (مختار ١٨٫٠ ث)"
 * and the device test failed with "the clock says 17 s while the handle sits at 18 s".
 *
 * This pins the two formatters to the same value, so the defect falls here instead of only on a device.
 */
public class ClockRoundingTest {
  @Test public void theHandleSecondAndTheSelectedSecondAgree() {
    long[] positions = {17960, 17999, 18000, 18049, 499, 999, 1000, 1049, 23669, 23869, 23640, 23499, 99949};
    for (long ms : positions) {
      String sel = MainActivity.selText(ms);              // e.g. "18.0"
      String clock = MainActivity.clockSel(ms);            // e.g. "00:18"
      long selSec = Long.parseLong(sel.split("\\.")[0]);
      long clockSec = Long.parseLong(clock.substring(3)) + 60L * Long.parseLong(clock.substring(0, 2));
      assertEquals("at " + ms + " ms the clock " + clock + " disagrees with the selection " + sel, selSec, clockSec);
    }
  }

  /** The floor is still what the playhead uses: a running player must not show the next second early. */
  @Test public void thePlayheadClockStillFloors() {
    assertEquals("00:17", MainActivity.clock(17960));
    assertEquals("00:18", MainActivity.clockSel(17960));
    assertEquals("00:00", MainActivity.clock(999));
  }
}
