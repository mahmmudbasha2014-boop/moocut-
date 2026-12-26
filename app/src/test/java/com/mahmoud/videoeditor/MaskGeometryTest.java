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

  /** The size control has to move the edge: a bigger mask shows more picture, and it is measured by counting
   *  how many pixels of the frame are a hole. */
  @Test public void aBiggerMaskShowsMoreOfThePicture() {
    int small = hole(MaskGeometry.alpha(1, 0, 0.5f, W, H));
    int normal = hole(MaskGeometry.alpha(1, 0, 1f, W, H));
    int big = hole(MaskGeometry.alpha(1, 0, 1.5f, W, H));
    assertTrue("the hole must grow with the size: " + small + " then " + normal + " then " + big,
        small < normal && normal < big);
    // The area of a circle goes with the square of its radius: 1.5x the radius is 2.25x the pixels.
    double ratio = big / (double) normal;
    assertTrue("1.5x the size must be about 2.25x the pixels, got " + ratio, ratio > 2.0 && ratio < 2.5);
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
