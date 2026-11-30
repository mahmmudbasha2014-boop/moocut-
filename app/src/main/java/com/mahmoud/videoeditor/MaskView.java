package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Live preview of the export mask: draws black everywhere except inside the shape, over the fitted video rectangle. */
@androidx.media3.common.util.UnstableApi
public class MaskView extends View {
  private int kind;
  private int vw, vh;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  public MaskView(Context c) { super(c); setClickable(false); }
  public void set(int kind, int vw, int vh) { this.kind = kind; this.vw = vw; this.vh = vh; invalidate(); }
  @Override protected void onDraw(Canvas c) {
    if (kind <= 0 || vw <= 0 || vh <= 0) return;
    int W = getWidth(), H = getHeight();
    float s = Math.min((float) W / vw, (float) H / vh);
    float w = vw * s, h = vh * s, l = (W - w) / 2f, t = (H - h) / 2f;
    Path path = MaskOverlay.shape(kind, w, h);
    path.offset(l, t);
    path.setFillType(Path.FillType.INVERSE_EVEN_ODD);
    c.save();
    c.clipRect(l, t, l + w, t + h);
    p.setColor(Color.BLACK);
    c.drawPath(path, p);
    c.restore();
  }
}
