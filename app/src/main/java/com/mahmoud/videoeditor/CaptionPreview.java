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
  private String key = "";
  public CaptionPreview(Context c) { super(c); setClickable(false); }
  public void set(String text, int word, int vw, int vh, CaptionStyles.Preset p, Typeface f) {
    this.text = text == null ? "" : text; this.word = word; this.vw = vw; this.vh = vh; preset = p; font = f;
    invalidate();
  }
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
    c.drawBitmap(bmp, l + (fw - bw) / 2f, top, null);
  }
}
