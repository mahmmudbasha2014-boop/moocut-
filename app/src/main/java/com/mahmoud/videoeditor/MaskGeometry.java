package com.mahmoud.videoeditor;

/**
 * The shape of the mask, as arithmetic: given the frame's size, the shape, its size and its feather, which
 * pixels are black and which let the picture through.
 *
 * <p>Pure Java with no Android calls, so the shape is measured on the host in every run instead of only on an
 * emulator. The export and the preview both draw from this one definition: two implementations of the same
 * shape is how a preview starts disagreeing with the file.
 */
final class MaskGeometry {

  private MaskGeometry() {}

  /** The frame is black everywhere except this hole. Kind: 1 circle, 2 rounded rectangle, 3 heart. */
  static boolean inside(int kind, int w, int h, float scale, float x, float y) {
    if (w <= 0 || h <= 0) return false;
    float cx = w / 2f, cy = h / 2f, m = Math.min(w, h);
    float s = Math.max(0.1f, scale);
    if (kind == 1) {
      float r = m * 0.46f * s;
      float dx = x - cx, dy = y - cy;
      return dx * dx + dy * dy <= r * r;
    }
    if (kind == 2) {
      /* Each edge is scaled about the frame's middle: middle + (edge - middle) * scale. The middle was
         added twice here, so at scale 1 the top edge sat at 201.6 on a 640x360 frame instead of 21.6 and
         the rounded rectangle showed only its bottom half (unit run 51912992213, 153 tests 2 failed). */
      float inset = m * 0.06f;
      float left = cx + (inset - cx) * s + cx, right = cx + (w - inset - cx) * s + cx;
      float top = cy + (inset + (h - m) / 2f - cy) * s + cy, bottom = cy + (h - inset - (h - m) / 2f - cy) * s + cy;
      float r = m * 0.14f * s;
      if (x < left || x > right || y < top || y > bottom) return false;
      float qx = Math.max(left + r - x, Math.max(0, x - (right - r)));
      float qy = Math.max(top + r - y, Math.max(0, y - (bottom - r)));
      return qx * qx + qy * qy <= r * r;
    }
    return insideHeart(w, h, s, x, y);
  }

  /** The heart is the same curve the renderer has always used, sampled and closed. */
  private static boolean insideHeart(int w, int h, float s, float x, float y) {
    float cx = w / 2f, cy = h / 2f, m = Math.min(w, h);
    float unit = m * 0.46f / 17f * s;
    int n = 120;
    boolean in = false;
    float px = 0, py = 0, firstX = 0, firstY = 0;
    for (int i = 0; i <= n; i++) {
      double t = Math.PI * 2 * i / n;
      double hx = 16 * Math.pow(Math.sin(t), 3);
      double hy = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
      float ax = cx + (float) hx * unit, ay = cy - (float) (hy - 2.5) * unit;
      if (i == 0) { firstX = ax; firstY = ay; }
      else {
        if ((ay > y) != (py > y) && x < (px - ax) * (y - ay) / (py - ay) + ax) in = !in;
      }
      px = ax; py = ay;
    }
    if ((firstY > y) != (py > y) && x < (px - firstX) * (y - firstY) / (py - firstY) + firstX) in = !in;
    return in;
  }

  /** The feather band in pixels at this size: zero is a hard edge. */
  static float featherPx(int featherPct, int w, int h) {
    float f = Math.max(0, Math.min(100, featherPct)) / 100f;
    return f <= 0.001f ? 0f : Math.max(1f, f * 0.25f * Math.min(w, h));
  }

  /**
   * The mask as one byte per pixel: 255 is solid black, 0 lets the picture through. The edge is softened by
   * averaging over the feather band, which is what the blur used to do.
   */
  static byte[] alpha(int kind, int featherPct, float scale, int w, int h) {
    w = Math.max(16, w); h = Math.max(16, h);
    byte[] a = new byte[w * h];
    for (int y = 0; y < h; y++) {
      for (int x = 0; x < w; x++) {
        a[y * w + x] = (byte) (inside(kind, w, h, scale, x + 0.5f, y + 0.5f) ? 0 : 255);
      }
    }
    int band = Math.round(featherPx(featherPct, w, h));
    if (band > 0) a = boxBlur(a, w, h, band);
    return a;
  }

  /** One separable pass each way: cheap, and it softens both sides of the edge the way a blur does. */
  private static byte[] boxBlur(byte[] src, int w, int h, int r) {
    byte[] tmp = new byte[src.length], out = new byte[src.length];
    for (int y = 0; y < h; y++) {
      int sum = 0, n = 0;
      for (int x = -r; x < w + r; x++) {
        if (x + r < w) { sum += src[y * w + x + r] & 255; n++; }
        if (x - r - 1 >= 0) { sum -= src[y * w + x - r - 1] & 255; n--; }
        if (x >= 0 && x < w) tmp[y * w + x] = (byte) (n == 0 ? 0 : sum / n);
      }
    }
    for (int x = 0; x < w; x++) {
      int sum = 0, n = 0;
      for (int y = -r; y < h + r; y++) {
        if (y + r < h) { sum += tmp[(y + r) * w + x] & 255; n++; }
        if (y - r - 1 >= 0) { sum -= tmp[(y - r - 1) * w + x] & 255; n--; }
        if (y >= 0 && y < h) out[y * w + x] = (byte) (n == 0 ? 0 : sum / n);
      }
    }
    return out;
  }
}
