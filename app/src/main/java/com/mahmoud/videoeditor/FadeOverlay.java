package com.mahmoud.videoeditor;

import android.graphics.*;
import androidx.media3.common.util.Size;
import androidx.media3.effect.BitmapOverlay;
import androidx.media3.effect.OverlaySettings;

/** Dip-to-black transition: a black frame-sized layer whose opacity peaks at each boundary (microseconds on the output timeline). */
@androidx.media3.common.util.UnstableApi
public final class FadeOverlay extends BitmapOverlay {
  private final long[] boundariesUs;
  private final long halfUs;
  private Bitmap bitmap;

  public FadeOverlay(long[] boundariesUs, long halfUs) { this.boundariesUs = boundariesUs; this.halfUs = Math.max(1, halfUs); }

  /** Opacity 0..1 at timeUs: 1 at a boundary, falling linearly to 0 at halfUs away. */
  public static float alpha(long timeUs, long[] boundariesUs, long halfUs) {
    float a = 0;
    for (long b : boundariesUs) {
      float v = 1f - Math.abs(timeUs - b) / (float) halfUs;
      if (v > a) a = v;
    }
    return Math.max(0f, Math.min(1f, a));
  }

  @Override public void configure(Size size) {
    bitmap = Bitmap.createBitmap(Math.max(16, size.getWidth()), Math.max(16, size.getHeight()), Bitmap.Config.ARGB_8888);
    bitmap.eraseColor(Color.BLACK);
    super.configure(size);
  }

  @Override public Bitmap getBitmap(long presentationTimeUs) {
    if (bitmap == null) { bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888); bitmap.eraseColor(Color.BLACK); }
    return bitmap;
  }

  @Override public OverlaySettings getOverlaySettings(long timeUs) {
    return new OverlaySettings.Builder().setAlphaScale(alpha(timeUs, boundariesUs, halfUs)).build();
  }
}
