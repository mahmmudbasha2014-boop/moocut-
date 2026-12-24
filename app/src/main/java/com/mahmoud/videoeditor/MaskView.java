package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Live preview of the export mask: draws black everywhere except inside the shape, over the fitted video rectangle. */
@androidx.media3.common.util.UnstableApi
public class MaskView extends View {
  private int kind, featherPct;
  private float scale = 1f;
  private int vw, vh;
  private Bitmap cache; private int cKind=-1, cFeather=-1, cW=0, cH=0; private float cScale=-1f;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  public MaskView(Context c) { super(c); setClickable(false); }
  public void set(int kind, int vw, int vh) { set(kind, 0, vw, vh); }
  public void set(int kind, int featherPct, int vw, int vh) { set(kind, featherPct, 1f, vw, vh); }
  /** Same shape, same soft edge, another size: the preview draws it with the export's own renderer. */
  public void set(int kind, int featherPct, float scale, int vw, int vh) { this.kind = kind; this.featherPct = featherPct; this.scale = scale; this.vw = vw; this.vh = vh; invalidate(); }
  @Override protected void onDraw(Canvas c) {
    if (kind <= 0 || vw <= 0 || vh <= 0) return;
    int W = getWidth(), H = getHeight();
    float s = Math.min((float) W / vw, (float) H / vh);
    float w = vw * s, h = vh * s, l = (W - w) / 2f, t = (H - h) / 2f;
    int bw = Math.max(16, Math.round(w)), bh = Math.max(16, Math.round(h));
    if (cache == null || cKind != kind || cFeather != featherPct || cW != bw || cH != bh || Math.abs(cScale - scale) > 0.001f) {
      cache = MaskOverlay.render(kind, featherPct, scale, bw, bh);
      cKind = kind; cFeather = featherPct; cW = bw; cH = bh; cScale = scale;
    }
    c.drawBitmap(cache, null, new RectF(l, t, l + w, t + h), p);
  }
}
