package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Brightness, contrast and saturation must be exact, and neutral must cost nothing. */
public class ColorAdjustTest {

  private static float[] px(float[] m, float r, float g, float b) {
    float[] out = new float[3];
    for (int row = 0; row < 3; row++) {
      out[row] = m[0 * 4 + row] * r + m[1 * 4 + row] * g + m[2 * 4 + row] * b + m[3 * 4 + row];
    }
    return out;
  }

  @Test public void neutralIsTheIdentity() {
    float[] m = ColorAdjust.matrix(0, 0, 100);
    assertTrue(ColorAdjust.isNeutral(0, 0, 100));
    float[] p = px(m, 0.4f, 0.6f, 0.8f);
    assertEquals(0.4f, p[0], 0.001f);
    assertEquals(0.6f, p[1], 0.001f);
    assertEquals(0.8f, p[2], 0.001f);
    assertEquals(1f, m[15], 0.001f);
    assertEquals(1f, m[0], 0.001f);
  }

  @Test public void brightnessLiftsEveryChannel() {
    float[] p = px(ColorAdjust.matrix(50, 0, 100), 0.2f, 0.2f, 0.2f);
    assertEquals(0.45f, p[0], 0.01f);
    assertEquals(0.45f, p[1], 0.01f);
    assertEquals(0.45f, p[2], 0.01f);
  }

  @Test public void negativeBrightnessDarkens() {
    float[] p = px(ColorAdjust.matrix(-50, 0, 100), 0.8f, 0.8f, 0.8f);
    assertEquals(0.55f, p[0], 0.01f);
  }

  @Test public void contrastPushesAwayFromMidGrey() {
    float[] m = ColorAdjust.matrix(0, 60, 100);
    float[] dark = px(m, 0.2f, 0.2f, 0.2f);
    float[] light = px(m, 0.8f, 0.8f, 0.8f);
    assertTrue("dark must get darker", dark[0] < 0.2f);
    assertTrue("light must get lighter", light[0] > 0.8f);
    float[] mid = px(m, 0.5f, 0.5f, 0.5f);
    assertEquals("mid grey stays put", 0.5f, mid[0], 0.01f);
  }

  @Test public void zeroSaturationIsGrey() {
    float[] p = px(ColorAdjust.matrix(0, 0, 0), 0.9f, 0.3f, 0.1f);
    assertEquals(p[0], p[1], 0.001f);
    assertEquals(p[1], p[2], 0.001f);
    assertEquals("luminance of the pixel", 0.9f * 0.213f + 0.3f * 0.715f + 0.1f * 0.072f, p[0], 0.01f);
  }

  @Test public void fullSaturationKeepsThePixel() {
    float[] p = px(ColorAdjust.matrix(0, 0, 200), 0.5f, 0.5f, 0.5f);
    assertEquals(0.5f, p[0], 0.001f);
  }

  @Test public void alphaRowIsUntouched() {
    float[] m = ColorAdjust.matrix(40, -30, 150);
    assertEquals(0f, m[3], 0.0001f);
    assertEquals(1f, m[15], 0.0001f);
    assertFalse(ColorAdjust.isNeutral(40, -30, 150));
  }
}
