package com.mahmoud.videoeditor;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The still preview has to be the picture the file gets: the same rotation, the same aspect and the same
 * bars. These measure the placement on the host, so the arithmetic is checked in every run instead of only
 * by looking at an emulator.
 */
public class FrameFitTest {

  private static final int SRC_W = 1920, SRC_H = 1080; // 16:9, the shape a phone camera gives
  private static final float PORTRAIT = 9f / 16f, SQUARE = 1f, LANDSCAPE = 16f / 9f;

  @Test public void aQuarterTurnSwapsTheSides() {
    assertArrayEquals("90", new int[] {1080, 1920}, FrameFit.rotated(SRC_W, SRC_H, 90));
    assertArrayEquals("270", new int[] {1080, 1920}, FrameFit.rotated(SRC_W, SRC_H, 270));
    assertArrayEquals("180", new int[] {SRC_W, SRC_H}, FrameFit.rotated(SRC_W, SRC_H, 180));
    assertArrayEquals("0", new int[] {SRC_W, SRC_H}, FrameFit.rotated(SRC_W, SRC_H, 0));
  }

  /** The canvas is the aspect the person picked at the output height, and the frame's own aspect when they
   *  left it alone. The width may be one pixel off because both sides are rounded to even numbers. */
  @Test public void theCanvasIsTheAspectAtTheOutputHeight() {
    int[] portrait = FrameFit.canvas(SRC_W, SRC_H, PORTRAIT, 720);
    assertEquals("height is the quality the person picked", 720, portrait[1]);
    assertTrue("9:16 at 720 high, got " + portrait[0] + "x" + portrait[1],
        Math.abs(portrait[0] - 720 * PORTRAIT) <= 1.0);
    int[] own = FrameFit.canvas(SRC_W, SRC_H, 0f, 720);
    assertEquals("the frame's own aspect keeps the frame's shape", 1280, own[0]);
    assertEquals(720, own[1]);
    int[] square = FrameFit.canvas(SRC_W, SRC_H, SQUARE, 480);
    assertEquals("a square canvas is as wide as it is high", square[0], square[1]);
  }

  /** The box a preview draws in: the aspect at the frame's own pixel size, so nothing is upscaled. A 1280x720
   *  frame on a 9:16 canvas keeps its 720 lines and becomes 405 wide (rounded to even); a quarter turn makes it
   *  720x1280 with the aspect left alone. */
  @Test public void theCanvasForAFrameKeepsTheFramesOwnPixels() {
    int[] portrait = FrameFit.canvasForFrame(1280, 720, 0, PORTRAIT);
    System.out.println("MOOCUTFIT box 1280x720 on 9:16 = " + portrait[0] + "x" + portrait[1]);
    assertEquals("the frame's own height is kept", 720, portrait[1]);
    assertTrue("the box is narrower than the frame: " + portrait[0] + " of 1280", portrait[0] < 1280);
    int[] turned = FrameFit.canvasForFrame(1280, 720, 90, 0f);
    assertEquals("a quarter turn makes the box portrait", 720, turned[0]);
    assertEquals("and keeps the frame's long side", 1280, turned[1]);
    int[] own = FrameFit.canvasForFrame(1280, 720, 0, 0f);
    assertEquals("the aspect left alone is the frame's own", 1280, own[0]);
    assertEquals(720, own[1]);
  }

  /** Cropping keeps the whole canvas and cuts the frame down to what covers it: no bars, and the share of
   *  the frame that stays is the canvas aspect over the frame aspect. */
  @Test public void croppingKeepsTheCanvasAndCutsTheFrame() {
    int[] r = FrameFit.rotated(SRC_W, SRC_H, 0);
    int[] c = FrameFit.canvas(r[0], r[1], PORTRAIT, 720);
    float[] p = FrameFit.placement(r[0], r[1], c[0], c[1], true);
    System.out.println("MOOCUTFIT crop canvas=" + c[0] + "x" + c[1] + " visible=" + p[2] + "x" + p[3]
        + " srcX=" + p[0] + " dst=" + p[6] + "x" + p[7]);
    assertEquals("the picture fills the canvas from the left edge", 0f, p[4], 0.001f);
    assertEquals("the picture fills the canvas from the top edge", 0f, p[5], 0.001f);
    assertEquals("the picture covers the whole canvas width", c[0], p[6], 0.5f);
    assertEquals("the picture covers the whole canvas height", c[1], p[7], 0.5f);
    assertTrue("the frame must be cut: " + p[2] + " of " + r[0] + " wide", p[2] < r[0]);
    double share = p[2] / (double) r[0];
    double asked = (double) PORTRAIT / ((double) SRC_W / SRC_H);
    assertEquals("the crop keeps the share of the frame the canvas asks for, got " + share, asked, share, 0.01);
    assertEquals("the cut is even on both sides", p[0], (r[0] - p[2]) / 2f, 0.5f);
    assertEquals("a cropped picture leaves no bars", 0f, FrameFit.uncovered(p, c[0], c[1]), 0.001f);
  }

  /** Fitting keeps the whole frame and leaves the canvas showing above and below, which is the black bar
   *  the file has. The two bars are the same height, or the picture is not centred. */
  @Test public void fittingLeavesTwoEqualBars() {
    int[] r = FrameFit.rotated(SRC_W, SRC_H, 0);
    int[] c = FrameFit.canvas(r[0], r[1], PORTRAIT, 720);
    float[] p = FrameFit.placement(r[0], r[1], c[0], c[1], false);
    System.out.println("MOOCUTFIT fit canvas=" + c[0] + "x" + c[1] + " drawn=" + p[6] + "x" + p[7]
        + " dstY=" + p[5] + " uncovered=" + FrameFit.uncovered(p, c[0], c[1]));
    assertEquals("the whole frame is kept", r[0], p[2], 0.5f);
    assertEquals("the picture is as wide as the canvas", c[0], p[6], 0.5f);
    assertTrue("the picture must be shorter than the canvas: " + p[7] + " of " + c[1], p[7] < c[1]);
    assertEquals("the bars are the same height", p[5], c[1] - (p[5] + p[7]), 0.5f);
    assertTrue("the bars are most of the canvas here, got " + FrameFit.uncovered(p, c[0], c[1]),
        FrameFit.uncovered(p, c[0], c[1]) > 0.5f);
  }

  /** When the frame already has the aspect the person picked, nothing is cut and there is no bar: the two
   *  modes have to agree, or the preview would show a crop the file does not have. */
  @Test public void aFrameThatAlreadyHasTheAspectIsNeitherCutNorPadded() {
    int[] r = FrameFit.rotated(SRC_W, SRC_H, 0);
    int[] c = FrameFit.canvas(r[0], r[1], LANDSCAPE, 720);
    float[] crop = FrameFit.placement(r[0], r[1], c[0], c[1], true);
    float[] fit = FrameFit.placement(r[0], r[1], c[0], c[1], false);
    System.out.println("MOOCUTFIT same canvas=" + c[0] + "x" + c[1] + " cropVisible=" + crop[2] + "x" + crop[3]
        + " fitDrawn=" + fit[6] + "x" + fit[7]);
    assertEquals("nothing is cut", r[0], crop[2], 0.5f);
    assertEquals("nothing is padded", c[0], fit[6], 0.5f);
    assertEquals("no bars", 0f, FrameFit.uncovered(fit, c[0], c[1]), 0.001f);
  }

  /** A rotated portrait frame on a portrait canvas: the quarter turn must not leave the picture sideways in
   *  the numbers, which is what a preview that ignores the rotation shows. */
  @Test public void aQuarterTurnPortraitFrameFillsAPortraitCanvas() {
    int[] r = FrameFit.rotated(1280, 720, 90); // a phone clip turned on its side
    int[] c = FrameFit.canvas(r[0], r[1], PORTRAIT, 1080);
    float[] p = FrameFit.placement(r[0], r[1], c[0], c[1], true);
    System.out.println("MOOCUTFIT turned canvas=" + c[0] + "x" + c[1] + " visible=" + p[2] + "x" + p[3]);
    assertEquals("the turned frame is portrait", 720, r[0]);
    assertEquals("a portrait frame on a portrait canvas keeps its height", r[1], p[3], 2.0f);
  }
}
