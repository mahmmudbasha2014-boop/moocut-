package com.mahmoud.videoeditor;

import androidx.media3.common.util.UnstableApi;
import androidx.media3.effect.RgbMatrix;

/** Applies {@link ColorAdjust} to the exported frames. */
@UnstableApi
public final class AdjustEffect implements RgbMatrix {

  private final int brightness, contrast, saturation;

  public AdjustEffect(int brightness, int contrast, int saturation) {
    this.brightness = brightness;
    this.contrast = contrast;
    this.saturation = saturation;
  }

  @Override
  public float[] getMatrix(long presentationTimeUs, boolean useHdr) {
    return ColorAdjust.matrix(brightness, contrast, saturation);
  }
}
