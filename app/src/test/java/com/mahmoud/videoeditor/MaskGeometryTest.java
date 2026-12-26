package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The mask shape as numbers: where the hole is, how big it gets, and how soft its edge is. */
public class MaskGeometryTest {

  private static final int W = 640, H = 360;

  @Test public void theMiddleOfTheShapeLetsThePictureThroughAndTheCornerDoesNot() {
    for (int kind = 1; kind <= 3; kind++) {
      assertTrue("kind " + kind + ": the centre must be a hole", MaskGeometry.inside(kind, W, H, 1f, W / 2f, H / 2f));
      assertFalse("kind " + kind + ": the corner must stay black", MaskGeometry.inside(kind, W, H, 1f, 2, 2));
      assertFalse("kind " + kind + ": the far corner must stay black", MaskGeometry.inside(kind, W, H, 1f, W - 2, H - 2));
    }
  }

  /** The size control has to move the edge: a bigger mask shows more picture. The width of the hole on the
   *  row through the centre is measured, not its area: a circle at 1.5x is 0.69 of the short side in radius,
   *  so its area is cut by the frame and could never reach the 2.25x a whole circle would (that claim failed
   *  in unit run 51912992213: it was arithmetic, not a measurement). The width on the centre row is not cut. */
  @Test public void aBiggerMaskShowsMoreOfThePicture() {
    int small = hole(MaskGeometry.alpha(1, 0, 0.5f, W, H));
    int normal = hole(MaskGeometry.alpha(1, 0, 1f, W, H));
    int big = hole(MaskGeometry.alpha(1, 0, 1.5f, W, H));
    assertTrue("the hole must grow with the size: " + small + " then " + normal + " then " + big,
        small < normal && normal < big);
    int wSmall = holeWidth(0.5f), wNormal = holeWidth(1f), wBig = holeWidth(1.5f);
    assertTrue("the width must grow with the size: " + wSmall + " then " + wNormal + " then " + wBig,
        wSmall < wNormal && wNormal < wBig);
    // 1.5x the radius is 1.5x the width of a circle, and the width on this row is not cut by the frame.
    double ratio = wBig / (double) wNormal;
    assertTrue("1.5x the size must be about 1.5x the width, got " + ratio + " (" + wNormal + " then " + wBig + ")",
        ratio > 1.4 && ratio < 1.6);
  }

  /** The rounded rectangle fills the frame at scale 1, centred. It did not: the top edge landed at 201.6
   *  instead of 21.6 on this frame, so only the bottom half of the shape was a hole. */
  @Test public void theRoundedRectangleIsCentredAndReachesTheTop() {
    int top = -1, bottom = -1;
    for (int y = 0; y < H; y++) {
      if (MaskGeometry.inside(2, W, H, 1f, W / 2f, y + 0.5f)) { if (top < 0) top = y; bottom = y; }
    }
    assertTrue("the centre column must pass through the hole, top=" + top + " bottom=" + bottom, top >= 0);
    assertTrue("the shape must be centred: top " + top + " and bottom " + bottom + " of " + H,
        Math.abs((H - 1 - bottom) - top) <= 2);
    assertTrue("it must reach the top of the frame: top " + top + " of " + H, top < H / 4);
    assertTrue("it must reach the bottom of the frame: bottom " + bottom + " of " + H, bottom > H * 3 / 4);
  }

  private static int holeWidth(float scale) {
    int n = 0;
    for (int x = 0; x < W; x++) if (MaskGeometry.inside(1, W, H, scale, x + 0.5f, H / 2f)) n++;
    return n;
  }

  /** A hard edge is all or nothing; a soft one leaves a band of part-way pixels between black and picture. */
  @Test public void theFeatherLeavesAPartWayBandAtTheEdge() {
    byte[] hard = MaskGeometry.alpha(1, 0, 1f, W, H);
    byte[] soft = MaskGeometry.alpha(1, 60, 1f, W, H);
    assertEquals("a hard edge must have no part-way pixels", 0, partWay(hard));
    assertTrue("a feathered edge must have a band of them, got " + partWay(soft), partWay(soft) > 200);
  }

  private static int hole(byte[] a) {
    int n = 0;
    for (byte v : a) if ((v & 255) == 0) n++;
    return n;
  }

  private static int partWay(byte[] a) {
    int n = 0;
    for (byte v : a) { int x = v & 255; if (x > 8 && x < 247) n++; }
    return n;
  }
}
