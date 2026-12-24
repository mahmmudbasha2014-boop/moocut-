package com.mahmoud.videoeditor;

import android.graphics.Bitmap;

/**
 * The colour removal on a still bitmap: the same rule as {@link ChromaKeyEffect}'s shader - a pixel whose
 * distance from the key colour is under the tolerance turns black, every other pixel is untouched - so the
 * picture on the playhead shows what the export will write.
 *
 * <p>The export runs the GPU copy inside the composition; the preview player is a MediaPlayer on a
 * TextureView and cannot take that effect, so the still frame is drawn here. The device test compares the
 * two on the same moment of the same clip: a preview that only looks right is not a preview.
 */
final class ChromaKeyCpu {
  private ChromaKeyCpu() {}

  static Bitmap apply(Bitmap src, float[] key, float tolerance) {
    if (src == null || key == null) return src;
    int w = src.getWidth(), h = src.getHeight();
    if (w <= 0 || h <= 0) return src;
    int[] px = new int[w * h];
    src.getPixels(px, 0, w, 0, 0, w, h);
    float tol = Math.max(0.02f, Math.min(1f, tolerance));
    float tol2 = tol * tol;
    for (int i = 0; i < px.length; i++) {
      int p = px[i];
      float dr = ((p >> 16) & 255) / 255f - key[0];
      float dg = ((p >> 8) & 255) / 255f - key[1];
      float db = (p & 255) / 255f - key[2];
      // The shader multiplies the colour by step(tolerance, distance): under the tolerance the pixel is black.
      if (dr * dr + dg * dg + db * db < tol2) px[i] = 0xff000000;
    }
    Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    out.setPixels(px, 0, w, 0, 0, w, h);
    return out;
  }
}
