package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** Every sticker must draw real pixels inside its own box, and nothing outside it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class StickerShapeTest {

  private static Bitmap render(int shape) {
    int side = 200;
    Bitmap b = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b);
    c.drawColor(Color.BLACK);
    StickerShape.draw(c, shape, side / 2f, side / 2f, side / 2f - 12, Color.WHITE);
    return b;
  }

  @Test public void everyShapeDrawsVisiblePixels() {
    for (int shape = 0; shape < StickerShape.NAMES.length; shape++) {
      Bitmap b = render(shape);
      int painted = 0;
      for (int y = 0; y < b.getHeight(); y += 4) {
        for (int x = 0; x < b.getWidth(); x += 4) {
          if (b.getPixel(x, y) != Color.BLACK) painted++;
        }
      }
      assertTrue("shape " + StickerShape.NAMES[shape] + " drew nothing", painted > 200);
    }
  }

  @Test public void theCornersStayEmptySoTheStickerHasNoBox() {
    Bitmap b = render(StickerShape.STAR);
    assertEquals(Color.BLACK, b.getPixel(2, 2));
    assertEquals(Color.BLACK, b.getPixel(b.getWidth() - 3, b.getHeight() - 3));
  }

  @Test public void theMiddleOfAFilledShapeIsPainted() {
    Bitmap b = render(StickerShape.BADGE);
    assertFalse("the badge should be filled", b.getPixel(b.getWidth() / 2, b.getHeight() / 2) == Color.BLACK);
  }

  @Test public void positionsMapToTopMiddleBottom() {
    assertTrue(StickerShape.anchorFor(0) > 0);
    assertEquals(0f, StickerShape.anchorFor(1), 0.001f);
    assertTrue(StickerShape.anchorFor(2) < 0);
  }

  @Test public void theBoxFollowsTheRadius() {
    RectF r = StickerShape.box(100, 100, 40);
    assertEquals(60f, r.left, 0.001f);
    assertEquals(140f, r.right, 0.001f);
  }
}
