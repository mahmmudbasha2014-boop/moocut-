package com.mahmoud.videoeditor;

import android.graphics.*;
import android.text.*;
import android.text.style.ForegroundColorSpan;

/** Caption style presets (أنماط) and one shared renderer used by both the on-screen preview and the export overlay. */
public final class CaptionStyles {
  private CaptionStyles() {}

  public static final class Preset {
    public final String name, font;
    public final int color, stroke, bg, hi, anim; // anim: 0 none, 1 fade, 2 pop
    public final float strokeW, scale, anchor;
    Preset(String n, String f, int c, int s, float sw, int b, int h, float sc, float a, int an) {
      name = n; font = f; color = c; stroke = s; strokeW = sw; bg = b; hi = h; scale = sc; anchor = a; anim = an;
    }
  }

  public static final String[] FONT_FILES = {"cairo.ttf", "tajawal.ttf", "changa.ttf", "mada.ttf", "lalezar.ttf", "reemkufi.ttf", "lemonada.ttf", "amiri.ttf", "scheherazadenew.ttf", "lateef.ttf", "arefruqaa.ttf"};
  public static final String[] FONT_NAMES = {"القاهرة", "تجوّل", "شانجا", "مدى", "لالezar".replace("ezar", "يزار"), "ريم كوفي", "ليمونادا", "أميري", "شهرزاد", "لطيف", "عارف رقعة"};

  public static final Preset[] ALL = {
    new Preset("كلاسيك", "cairo.ttf", 0xffffffff, 0xff000000, 4, 0, 0, 1f, -0.76f, 0),
    new Preset("صندوق أسود", "tajawal.ttf", 0xffffffff, 0, 0, 0xb3000000, 0, 1f, -0.76f, 0),
    new Preset("أصفر سينمائي", "changa.ttf", 0xffffeb3b, 0xff000000, 4, 0, 0, 1.05f, -0.76f, 0),
    new Preset("كلمة بكلمة", "cairo.ttf", 0xffffffff, 0xff000000, 5, 0, 0xfffacc15, 1.1f, -0.5f, 2),
    new Preset("تيك توك", "lalezar.ttf", 0xffffffff, 0xff000000, 7, 0, 0xff22d3ee, 1.25f, 0f, 2),
    new Preset("نيون", "reemkufi.ttf", 0xff67e8f9, 0xff0e7490, 5, 0, 0xffffffff, 1.1f, -0.76f, 1),
    new Preset("ستوري بنفسجي", "lemonada.ttf", 0xffffffff, 0, 0, 0xd07c3aed, 0, 0.9f, -0.76f, 1),
    new Preset("هادئ أخضر", "amiri.ttf", 0xffffffff, 0, 0, 0xb3064e3b, 0, 1.1f, -0.76f, 1),
    new Preset("أحمر قوي", "mada.ttf", 0xffffffff, 0, 0, 0xe0dc2626, 0, 1f, -0.76f, 2),
    new Preset("ذهبي", "scheherazadenew.ttf", 0xfffbbf24, 0xff000000, 4, 0, 0, 1.2f, -0.76f, 0),
    new Preset("خط يد", "arefruqaa.ttf", 0xfffff7e6, 0xff3b2a14, 5, 0, 0, 1.15f, -0.76f, 1),
    new Preset("أبيض نظيف", "lateef.ttf", 0xffffffff, 0xcc000000, 3, 0, 0, 1.3f, -0.76f, 0),
  };

  public static int wordCount(String text) {
    String t = text.trim();
    return t.isEmpty() ? 0 : t.split("\\s+").length;
  }

  /** Estimated current word (line timing only; the model gives no word times). */
  public static int activeWord(String text, long posMs, long startMs, long endMs) {
    int n = wordCount(text);
    if (n == 0 || endMs <= startMs) return -1;
    long q = Math.max(0, Math.min(endMs - startMs - 1, posMs - startMs));
    return (int) Math.min(n - 1, q * n / (endMs - startMs));
  }

  /** Renders the caption into a w x h bitmap, text anchored to the bottom for anchor<0, top for >0, middle for 0. */
  public static Bitmap render(String text, int wordIdx, int w, int h, Preset p, Typeface font) {
    Bitmap bmp = Bitmap.createBitmap(Math.max(16, w), Math.max(16, h), Bitmap.Config.ARGB_8888);
    if (text == null || text.trim().isEmpty()) return bmp;
    Canvas canvas = new Canvas(bmp);
    TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    paint.setTypeface(font);
    paint.setTextSize(w / 20f * p.scale);
    int boxW = w - 40;
    StaticLayout fill, line = null;
    float size = paint.getTextSize();
    while (true) {
      paint.setTextSize(size);
      SpannableString sp = new SpannableString(text);
      if (p.hi != 0 && wordIdx >= 0) {
        int idx = 0, i = 0, L = text.length();
        while (i < L) {
          while (i < L && Character.isWhitespace(text.charAt(i))) i++;
          int s = i;
          while (i < L && !Character.isWhitespace(text.charAt(i))) i++;
          if (i > s) { if (idx == wordIdx) sp.setSpan(new ForegroundColorSpan(p.hi), s, i, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); idx++; }
        }
      }
      paint.setColor(p.color);
      fill = StaticLayout.Builder.obtain(sp, 0, sp.length(), paint, boxW).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL).setIncludePad(true).build();
      if (fill.getHeight() <= h - 28 || size <= 12) break;
      size -= 2;
    }
    if (p.stroke != 0 && p.strokeW > 0) {
      TextPaint sp2 = new TextPaint(paint);
      sp2.setStyle(Paint.Style.STROKE);
      sp2.setStrokeJoin(Paint.Join.ROUND);
      sp2.setStrokeWidth(p.strokeW * w / 720f);
      sp2.setColor(p.stroke);
      line = StaticLayout.Builder.obtain(text, 0, text.length(), sp2, boxW).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL).setIncludePad(true).build();
    } else {
      paint.setShadowLayer(3, 1, 2, Color.BLACK);
    }
    float top = p.anchor > 0 ? 4 : (p.anchor == 0 ? Math.max(4, (h - fill.getHeight() - 24) / 2f) : Math.max(4, h - fill.getHeight() - 28));
    if (p.bg != 0) {
      Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
      bg.setColor(p.bg);
      canvas.drawRoundRect(8, top, w - 8, Math.min(h - 4, top + fill.getHeight() + 24), 14, 14, bg);
    }
    canvas.translate(20, top + 12);
    if (line != null) line.draw(canvas);
    fill.draw(canvas);
    return bmp;
  }
}
