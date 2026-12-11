package com.mahmoud.videoeditor;

/**
 * Brightness, contrast and saturation for one clip, as a single 4x4 RGBA matrix that media3's
 * {@link androidx.media3.effect.RgbMatrix} can hand to the GPU.
 *
 * <p>Neutral settings (0, 0, 100) give the identity matrix, so an untouched clip costs nothing.
 * The matrix is column-major, the order media3 multiplies with.
 *
 * <p>Pure Java with no Android calls, so it is unit tested on the host.
 */
final class ColorAdjust {

  /** Luminance weights used to keep saturation from shifting the overall brightness. */
  private static final float LR = 0.213f, LG = 0.715f, LB = 0.072f;

  private ColorAdjust() {}

  static boolean isNeutral(int brightness, int contrast, int saturation) {
    return brightness == 0 && contrast == 0 && saturation == 100;
  }

  /** brightness -100..100, contrast -100..100, saturation 0..200 (100 = unchanged). */
  static float[] matrix(int brightness, int contrast, int saturation) {
    float b = clamp(brightness, -100, 100) / 100f * 0.5f;
    float c = 1f + clamp(contrast, -100, 100) / 100f;
    float s = clamp(saturation, 0, 200) / 100f;

    // saturation: mix each channel with the luminance of the pixel
    float sr = (1 - s) * LR, sg = (1 - s) * LG, sb = (1 - s) * LB;
    float[][] m = {
      {sr + s, sg, sb, 0f},
      {sr, sg + s, sb, 0f},
      {sr, sg, sb + s, 0f},
    };
    // contrast around mid grey, then brightness as an offset
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) m[row][col] = m[row][col] * c;
      m[row][3] = 0.5f - 0.5f * c + b;
    }
    // column-major 4x4
    float[] out = new float[16];
    for (int row = 0; row < 4; row++) {
      for (int col = 0; col < 4; col++) {
        out[col * 4 + row] = row < 3 && col < 4 ? m[row][col] : (row == col ? 1f : 0f);
      }
    }
    return out;
  }

  private static int clamp(int v, int lo, int hi) {
    return v < lo ? lo : (v > hi ? hi : v);
  }
}
