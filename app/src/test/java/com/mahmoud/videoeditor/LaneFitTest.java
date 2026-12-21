package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** A lane clip must cover the canvas, not sit in black bars. */
public class LaneFitTest {
  private static final float EPS = 0.001f;

  @Test public void a16x9ClipOnA9x16CanvasCoversAndCropsTheSides() {
    // 1080x1920 canvas, 1920x1080 clip: the clip must grow to 3413 wide and be cropped to 1080
    float s = LaneFit.coverScale(1080,1920,1920,1080);
    assertEquals(1920f/1080f, s, EPS);
    assertEquals(3413f, s*1920f, 1f);
    assertTrue("covering this pair has to crop", LaneFit.cropsOnCover(1080,1920,1920,1080));
  }

  @Test public void a1x1ClipOnA9x16CanvasCoversTheHeight() {
    float s = LaneFit.coverScale(1080,1920,1080,1080);
    assertEquals(1920f/1080f, s, EPS);
    assertTrue(LaneFit.cropsOnCover(1080,1920,1080,1080));
  }

  @Test public void aClipThatAlreadyMatchesTheCanvasNeedsNoCrop() {
    assertFalse(LaneFit.cropsOnCover(1920,1080,1920,1080));
    assertEquals(1f, LaneFit.coverScale(1920,1080,1920,1080), EPS);
  }

  @Test public void containIsTheSmallerScaleSoNothingIsCropped() {
    assertTrue(LaneFit.containScale(1080,1920,1920,1080) < LaneFit.coverScale(1080,1920,1920,1080));
    assertEquals(1080f/1920f, LaneFit.containScale(1080,1920,1920,1080), EPS);
  }

  @Test public void coverCropsAndContainFits() {
    assertEquals(androidx.media3.effect.Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP, LaneFit.layoutFor(LaneFit.COVER));
    assertEquals(androidx.media3.effect.Presentation.LAYOUT_SCALE_TO_FIT, LaneFit.layoutFor(LaneFit.CONTAIN));
  }
}
