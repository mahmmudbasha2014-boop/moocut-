package com.mahmoud.videoeditor;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.text.TextUtils;
import androidx.media3.effect.BitmapOverlay;
import java.util.List;

/**
 * A heading that moves: the same text as {@link CaptionOverlay}, but its vertical place, its size and
 * its opacity are read from keyframes for every frame the exporter asks for, so the animation that
 * shows in the file is the animation the keys describe.
 *
 * <p>Values are read through {@link Keyframes}, the same arithmetic the test covers, rather than a
 * second copy of the interpolation living here.
 */
@androidx.media3.common.util.UnstableApi
public final class KeyTitleOverlay extends BitmapOverlay {
  private final String text;
  private final Typeface font;
  private final CaptionOverlay.Style style;
  private final long startMs, endMs;
  /** Vertical drift in anchor units: -0.76 bottom of the frame, 0 centre, 0.76 top. */
  private final List<Keyframes.Key> yKeys;
  private final List<Keyframes.Key> scaleKeys;
  /** 0..1 opacity. */
  private final List<Keyframes.Key> alphaKeys;

  private int width = 680, height = 260;
  private Bitmap bitmap;
  private int lastY = Integer.MIN_VALUE, lastS = Integer.MIN_VALUE, lastA = Integer.MIN_VALUE;
  private boolean lastIn = false;

  public KeyTitleOverlay(String text, Typeface font, CaptionOverlay.Style style, long startMs, long endMs,
                         List<Keyframes.Key> yKeys, List<Keyframes.Key> scaleKeys, List<Keyframes.Key> alphaKeys) {
    this.text = text;
    this.font = font;
    this.style = style;
    this.startMs = startMs;
    this.endMs = endMs;
    this.yKeys = yKeys;
    this.scaleKeys = scaleKeys;
    this.alphaKeys = alphaKeys;
  }

  @Override public void configure(androidx.media3.common.util.Size size) {
    width = Math.max(160, (int) (size.getWidth() * 0.92));
    height = Math.max(120, (int) (size.getHeight() * 0.45));
    lastY = lastS = lastA = Integer.MIN_VALUE;
    super.configure(size);
  }

  /** The heading is drawn inside the frame, so its anchor is the frame's own middle. */
  @Override public androidx.media3.effect.OverlaySettings getOverlaySettings(long timeUs) {
    return new androidx.media3.effect.OverlaySettings.Builder()
        .setBackgroundFrameAnchor(0, 0)
        .setOverlayFrameAnchor(0, 0)
        .build();
  }

  @Override public Bitmap getBitmap(long timeUs) {
    long ms = timeUs / 1000L;
    boolean in = ms >= startMs && ms < endMs;
    if (!in) {
      if (!lastIn) return bitmap != null ? bitmap : empty();
      lastIn = false;
      lastY = lastS = lastA = Integer.MIN_VALUE;
      return empty();
    }
    long local = ms - startMs;
    int y = Math.round(Keyframes.valueAt(yKeys, local, Keyframes.Ease.IN_OUT) * 1000f);
    int s = Math.round(Keyframes.valueAt(scaleKeys, local, Keyframes.Ease.IN_OUT) * 1000f);
    int a = Math.round(Keyframes.valueAt(alphaKeys, local, Keyframes.Ease.IN_OUT) * 255f);
    if (in == lastIn && y == lastY && s == lastS && a == lastA && bitmap != null) return bitmap;
    lastIn = true;
    lastY = y;
    lastS = s;
    lastA = a;
    bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(bitmap);
    if (a <= 0 || TextUtils.isEmpty(text)) return bitmap;
    float scale = Math.max(0.3f, Math.min(2.5f, s / 1000f));
    TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    paint.setTypeface(font);
    paint.setColor(style.color);
    paint.setAlpha(Math.max(0, Math.min(255, a)));
    paint.setTextSize(width / 20f * scale);
    paint.setShadowLayer(3, 1, 2, Color.BLACK);
    StaticLayout layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, width - 40)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
        .setIncludePad(true)
        .build();
    while (layout.getHeight() > height - 24 && paint.getTextSize() > 12) {
      paint.setTextSize(paint.getTextSize() - 2);
      layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, width - 40)
          .setAlignment(Layout.Alignment.ALIGN_CENTER)
          .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
          .build();
    }
    // y is an anchor in -1..1 of the frame: convert to where the text block's centre goes in this bitmap
    float anchor = Math.max(-1f, Math.min(1f, y / 1000f));
    float centre = height / 2f - anchor * (height / 2f);
    float top = Math.max(4f, Math.min(height - layout.getHeight() - 4f, centre - layout.getHeight() / 2f));
    Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    bg.setColor(0xb0000000);
    bg.setAlpha(Math.max(0, Math.min(255, a)));
    if (style.background) canvas.drawRoundRect(8, top - 10, width - 8, Math.min(height - 4, top + layout.getHeight() + 18), 14, 14, bg);
    canvas.translate(20, top);
    layout.draw(canvas);
    return bitmap;
  }

  private Bitmap empty() {
    if (bitmap == null) bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    return bitmap;
  }
}
