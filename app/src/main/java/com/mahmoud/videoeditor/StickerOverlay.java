package com.mahmoud.videoeditor;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.effect.BitmapOverlay;

/** One sticker on the video: a drawn shape, at a position, for a time range. */
@UnstableApi
public final class StickerOverlay extends BitmapOverlay {

  private final int shape, color, position;
  private final long startMs, endMs;
  private final float sizeFraction;
  private int width = 240, height = 240;
  private Bitmap bitmap;

  public StickerOverlay(int shape, int color, int position, float sizeFraction, long startMs, long endMs) {
    this.shape = shape;
    this.color = color;
    this.position = position;
    this.sizeFraction = sizeFraction <= 0 ? 0.18f : sizeFraction;
    this.startMs = startMs;
    this.endMs = endMs;
  }

  public int shape() { return shape; }
  public int color() { return color; }
  public int position() { return position; }
  public long startMs() { return startMs; }
  public long endMs() { return endMs; }
  public float sizeFraction() { return sizeFraction; }

  @Override
  public void configure(androidx.media3.common.util.Size size) {
    int side = Math.max(48, (int) (Math.min(size.getWidth(), size.getHeight()) * sizeFraction));
    width = side;
    height = side;
    bitmap = null;
    super.configure(size);
  }

  @Override
  public androidx.media3.effect.OverlaySettings getOverlaySettings(long timeUs) {
    return new androidx.media3.effect.OverlaySettings.Builder()
        .setBackgroundFrameAnchor(0, StickerShape.anchorFor(position))
        .setOverlayFrameAnchor(0, position <= 0 ? 1 : (position == 1 ? 0 : -1))
        .build();
  }

  @Override
  public Bitmap getBitmap(long timeUs) {
    long ms = timeUs / 1000;
    if (ms < startMs || ms >= endMs) return empty();
    if (bitmap != null) return bitmap;
    bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(bitmap);
    StickerShape.draw(c, shape, width / 2f, height / 2f, width / 2f - width * 0.06f, color);
    return bitmap;
  }

  private Bitmap empty() {
    if (bitmap == null) bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    else bitmap.eraseColor(0);
    return bitmap;
  }
}
