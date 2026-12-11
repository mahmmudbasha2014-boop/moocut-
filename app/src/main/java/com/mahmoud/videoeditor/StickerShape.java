package com.mahmoud.videoeditor;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * The stickers moocut draws itself: no downloaded art, no licence, sharp at any size.
 *
 * <p>Every shape is built around one centre point and one radius, so the same code draws a 40 px
 * sticker in the preview and a 400 px one in the exported file.
 */
public final class StickerShape {

  public static final String[] NAMES = {"نجمة", "قلب", "سهم", "صح", "برق", "بريق", "دايرة", "شمعة"};
  public static final int STAR = 0, HEART = 1, ARROW = 2, CHECK = 3, BOLT = 4, SPARKLE = 5, BADGE = 6, FLAME = 7;

  private StickerShape() {}

  /** The outline of a shape, in a box of side 2r around (cx, cy). */
  public static Path path(int shape, float cx, float cy, float r) {
    Path p = new Path();
    switch (shape) {
      case HEART: {
        p.moveTo(cx, cy + r * 0.85f);
        p.cubicTo(cx - r * 1.5f, cy - r * 0.15f, cx - r * 0.55f, cy - r * 1.15f, cx, cy - r * 0.35f);
        p.cubicTo(cx + r * 0.55f, cy - r * 1.15f, cx + r * 1.5f, cy - r * 0.15f, cx, cy + r * 0.85f);
        p.close();
        break;
      }
      case ARROW: {
        p.moveTo(cx - r, cy - r * 0.22f);
        p.lineTo(cx + r * 0.2f, cy - r * 0.22f);
        p.lineTo(cx + r * 0.2f, cy - r * 0.7f);
        p.lineTo(cx + r, cy);
        p.lineTo(cx + r * 0.2f, cy + r * 0.7f);
        p.lineTo(cx + r * 0.2f, cy + r * 0.22f);
        p.lineTo(cx - r, cy + r * 0.22f);
        p.close();
        break;
      }
      case CHECK: {
        p.moveTo(cx - r * 0.8f, cy);
        p.lineTo(cx - r * 0.2f, cy + r * 0.6f);
        p.lineTo(cx + r * 0.85f, cy - r * 0.65f);
        p.lineTo(cx + r * 0.45f, cy - r);
        p.lineTo(cx - r * 0.2f, cy + r * 0.05f);
        p.lineTo(cx - r * 0.45f, cy - r * 0.3f);
        p.close();
        break;
      }
      case BOLT: {
        p.moveTo(cx + r * 0.25f, cy - r);
        p.lineTo(cx - r * 0.55f, cy + r * 0.12f);
        p.lineTo(cx - r * 0.05f, cy + r * 0.12f);
        p.lineTo(cx - r * 0.25f, cy + r);
        p.lineTo(cx + r * 0.6f, cy - r * 0.15f);
        p.lineTo(cx + r * 0.08f, cy - r * 0.15f);
        p.close();
        break;
      }
      case SPARKLE: {
        float k = r * 0.22f;
        p.moveTo(cx, cy - r);
        p.quadTo(cx + k, cy - k, cx + r, cy);
        p.quadTo(cx + k, cy + k, cx, cy + r);
        p.quadTo(cx - k, cy + k, cx - r, cy);
        p.quadTo(cx - k, cy - k, cx, cy - r);
        p.close();
        break;
      }
      case BADGE: {
        p.addCircle(cx, cy, r, Path.Direction.CW);
        break;
      }
      case FLAME: {
        p.moveTo(cx, cy + r);
        p.cubicTo(cx - r * 1.1f, cy + r * 0.3f, cx - r * 0.25f, cy - r * 0.25f, cx - r * 0.1f, cy - r);
        p.cubicTo(cx + r * 0.15f, cy - r * 0.45f, cx + r * 0.35f, cy - r * 0.1f, cx + r * 0.35f, cy + r * 0.15f);
        p.cubicTo(cx + r * 0.9f, cy + r * 0.25f, cx + r * 0.8f, cy + r * 0.85f, cx, cy + r);
        p.close();
        break;
      }
      default: {
        for (int i = 0; i < 10; i++) {
          double a = Math.PI * 2 * i / 10 - Math.PI / 2;
          float rr = i % 2 == 0 ? r : r * 0.45f;
          float x = cx + (float) (Math.cos(a) * rr), y = cy + (float) (Math.sin(a) * rr);
          if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.close();
      }
    }
    return p;
  }

  /** Draw a filled shape with a soft outline so it reads on light and dark video. */
  public static void draw(Canvas c, int shape, float cx, float cy, float r, int color) {
    Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    fill.setColor(color);
    fill.setStyle(Paint.Style.FILL);
    Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    edge.setColor(0x66000000);
    edge.setStyle(Paint.Style.STROKE);
    edge.setStrokeWidth(Math.max(1f, r * 0.09f));
    Path p = path(shape, cx, cy, r);
    c.drawPath(p, fill);
    c.drawPath(p, edge);
  }

  /** Where a sticker sits vertically: 0 top, 1 middle, 2 bottom. */
  public static float anchorFor(int position) {
    if (position <= 0) return 0.62f;
    if (position == 1) return 0f;
    return -0.62f;
  }

  /** The frame a sticker of this size covers, used by the overlay to know its bitmap size. */
  public static RectF box(float cx, float cy, float r) {
    return new RectF(cx - r, cy - r, cx + r, cy + r);
  }
}
