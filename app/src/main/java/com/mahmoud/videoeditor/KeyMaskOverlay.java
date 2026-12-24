package com.mahmoud.videoeditor;

import android.graphics.Bitmap;
import androidx.media3.common.util.Size;
import androidx.media3.effect.BitmapOverlay;
import java.util.List;

/**
 * The shape mask, moving: the soft edge and the size are read from keyframes for every frame the
 * exporter asks for, and the black-and-hole picture is drawn by {@link MaskOverlay#render} - the same
 * function the preview draws with - so the mask on the playhead and the mask in the file cannot
 * disagree about the value at a given moment.
 *
 * <p>Feather keys hold the percent the panel's slider shows (0..100); size keys hold the multiplier,
 * where 1 is the size the mask has always had.
 */
@androidx.media3.common.util.UnstableApi
public final class KeyMaskOverlay extends BitmapOverlay {
  private final int kind;
  private final List<Keyframes.Key> featherKeys;
  private final List<Keyframes.Key> scaleKeys;

  private int width = 16, height = 16;
  private Bitmap bitmap;
  private int lastF = Integer.MIN_VALUE, lastS = Integer.MIN_VALUE;

  public KeyMaskOverlay(int kind, List<Keyframes.Key> featherKeys, List<Keyframes.Key> scaleKeys) {
    this.kind = kind;
    this.featherKeys = featherKeys;
    this.scaleKeys = scaleKeys;
  }

  @Override public void configure(Size size) {
    width = Math.max(16, size.getWidth());
    height = Math.max(16, size.getHeight());
    lastF = lastS = Integer.MIN_VALUE;
    bitmap = null;
    super.configure(size);
  }

  @Override public Bitmap getBitmap(long presentationTimeUs) {
    long ms = presentationTimeUs / 1000L;
    int f = Math.round(Keyframes.valueAt(featherKeys, ms, Keyframes.Ease.IN_OUT) * 1000f);
    int s = Math.round(Keyframes.valueAt(scaleKeys, ms, Keyframes.Ease.IN_OUT) * 1000f);
    if (bitmap == null) bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    if (f == lastF && s == lastS && lastF != Integer.MIN_VALUE) return bitmap;
    lastF = f;
    lastS = s;
    MaskOverlay.renderInto(kind, Math.round(f / 1000f), Math.max(0.1f, s / 1000f), bitmap);
    return bitmap;
  }
}
