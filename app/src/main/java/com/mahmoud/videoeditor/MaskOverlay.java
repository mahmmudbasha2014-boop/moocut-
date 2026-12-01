package com.mahmoud.videoeditor;

import android.graphics.*;
import androidx.media3.common.util.Size;
import androidx.media3.effect.BitmapOverlay;

/** Shape mask for export: a frame-sized black layer with a transparent hole in the chosen shape, with soft edges. 1 circle, 2 rounded rectangle, 3 heart. */
@androidx.media3.common.util.UnstableApi
public final class MaskOverlay extends BitmapOverlay {
  private final int kind;
  private final int featherPct;
  private Bitmap bitmap;
  public MaskOverlay(int kind) { this(kind, 0); }
  public MaskOverlay(int kind, int featherPct) { this.kind = kind; this.featherPct = featherPct; }

  static Path shape(int kind, float w, float h) {
    float cx = w / 2f, cy = h / 2f, m = Math.min(w, h);
    Path p = new Path();
    if (kind == 1) {
      p.addCircle(cx, cy, m * 0.46f, Path.Direction.CW);
    } else if (kind == 2) {
      float inset = m * 0.06f;
      p.addRoundRect(new RectF(inset, inset + (h - m) / 2f, w - inset, h - inset - (h - m) / 2f), m * 0.14f, m * 0.14f, Path.Direction.CW);
    } else {
      float s = m * 0.46f / 17f;
      for (int i = 0; i <= 240; i++) {
        double t = Math.PI * 2 * i / 240.0;
        double x = 16 * Math.pow(Math.sin(t), 3);
        double y = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
        float px = cx + (float) x * s, py = cy - (float) (y - 2.5) * s;
        if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
      }
      p.close();
    }
    return p;
  }

  /** Black everywhere except the shape. featherPct 0 is a hard edge; higher values fade the edge out gradually. */
  static Bitmap render(int kind, int featherPct, int w, int h) {
    w = Math.max(16, w); h = Math.max(16, h);
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b);
    c.drawColor(Color.BLACK);
    Paint clear = new Paint(Paint.ANTI_ALIAS_FLAG);
    float f = Math.max(0, Math.min(100, featherPct)) / 100f;
    if (f > 0.001f) clear.setMaskFilter(new BlurMaskFilter(Math.max(1f, f * 0.25f * Math.min(w, h)), BlurMaskFilter.Blur.NORMAL));
    clear.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    c.drawPath(shape(kind, w, h), clear);
    return b;
  }

  @Override public void configure(Size size) {
    bitmap = render(kind, featherPct, size.getWidth(), size.getHeight());
    super.configure(size);
  }

  @Override public Bitmap getBitmap(long presentationTimeUs) {
    if (bitmap == null) { bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888); }
    return bitmap;
  }
}
