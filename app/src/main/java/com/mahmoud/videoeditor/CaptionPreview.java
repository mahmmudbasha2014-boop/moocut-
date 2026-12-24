package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Draws the current caption over the fitted video rectangle with the chosen style (same renderer as export). */
public class CaptionPreview extends View {
  private String text = "";
  private int word = -1, vw, vh;
  private CaptionStyles.Preset preset = CaptionStyles.ALL[0];
  private Typeface font = Typeface.DEFAULT;
  private Bitmap bmp;
  private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
  private String key = "";
  public CaptionPreview(Context c) { super(c); setClickable(false); }
  public void set(String text, int word, int vw, int vh, CaptionStyles.Preset p, Typeface f) {
    this.text = text == null ? "" : text; this.word = word; this.vw = vw; this.vh = vh; preset = p; font = f;
    this.shiftY = 0f; this.scaleMul = 1f; this.alpha = 1f;
    invalidate();
  }
  /** The same drawing with a place, a size and an opacity that come from somewhere else - a keyframe
   *  at the playhead, for instance - so the preview shows what the export will draw at that moment. */
  public void setTransformed(String text, int vw, int vh, CaptionStyles.Preset p, Typeface f, float shiftY, float scaleMul, float alpha) {
    this.text = text == null ? "" : text; this.word = -1; this.vw = vw; this.vh = vh; preset = p; font = f;
    this.shiftY = shiftY; this.scaleMul = scaleMul <= 0f ? 1f : scaleMul; this.alpha = alpha < 0f ? 0f : (alpha > 1f ? 1f : alpha);
    invalidate();
  }
  private float shiftY = 0f, scaleMul = 1f, alpha = 1f;
  /** What this view is currently drawing. Empty means it draws nothing, which is what a test needs to
   *  know when it asks whether the title is on screen at the playhead or not. */
  public String showing(){return text;}
  @Override protected void onDraw(Canvas c) {
    if (text.isEmpty() || vw <= 0 || vh <= 0) return;
    int W = getWidth(), H = getHeight();
    float s = Math.min((float) W / vw, (float) H / vh);
    float fw = vw * s, fh = vh * s, l = (W - fw) / 2f, t = (H - fh) / 2f;
    int bw = Math.max(160, (int) (fw * 0.92)), bh = Math.max(100, (int) (fh * 0.35));
    String k = text + "|" + word + "|" + bw + "x" + bh + "|" + System.identityHashCode(preset) + "|" + System.identityHashCode(font);
    if (!k.equals(key) || bmp == null) { bmp = CaptionStyles.render(text, word, bw, bh, preset, font); key = k; }
    float a = preset.anchor;
    float yFrac = (1f - a) / 2f; // fraction from top of the anchor point
    float top = a < 0 ? t + yFrac * fh - bh : a > 0 ? t + yFrac * fh : t + yFrac * fh - bh / 2f;
    top += shiftY * fh;
    if (scaleMul != 1f) {
      c.save();
      c.translate(l + fw / 2f, top + bh / 2f);
      c.scale(scaleMul, scaleMul);
      c.translate(-(l + fw / 2f), -(top + bh / 2f));
      paint.setAlpha((int) (alpha * 255));
      c.drawBitmap(bmp, l + (fw - bw) / 2f, top, paint);
      c.restore();
      return;
    }
    paint.setAlpha((int) (alpha * 255));
    c.drawBitmap(bmp, l + (fw - bw) / 2f, top, paint);
  }
}
