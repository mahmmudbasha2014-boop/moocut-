package com.mahmoud.videoeditor;

/**
 * Where the picture lands on the exported canvas: the rotation, the aspect the person picked and the output
 * height, as arithmetic.
 *
 * <p>The export does this with media3's effects ({@code ScaleAndRotateTransformation}, then
 * {@code Presentation.createForAspectRatio}, then {@code Presentation.createForHeight}). The still frame the
 * person sees has to be the same picture, so the preview reads this instead of drawing the frame as it came
 * out of the decoder. Pure Java with no Android calls, so the placement is measured on the host.
 *
 * <p>The order the export applies them is the order here: rotate the frame, choose the canvas from the aspect
 * and the output height, then place the rotated frame on it (cropped to cover, or fitted inside with the
 * canvas showing through around it).
 */
final class FrameFit {

  private FrameFit() {}

  /** The frame after rotation: a quarter turn swaps its sides, a half turn does not. */
  static int[] rotated(int w, int h, int degrees) {
    int d = ((degrees % 360) + 360) % 360;
    if (d == 90 || d == 270) return new int[] {h, w};
    return new int[] {w, h};
  }

  /**
   * The canvas the export writes: the aspect picked at the output height, or the frame's own aspect when the
   * person left it alone (aspect 0). Both sides are rounded to even numbers, which every encoder wants.
   */
  static int[] canvas(int rw, int rh, float aspect, int outHeight) {
    if (rw <= 0 || rh <= 0 || outHeight <= 0) return new int[] {0, 0};
    int ch = even(outHeight);
    int cw = aspect > 0 ? even(Math.round(outHeight * aspect)) : even(Math.round((float) outHeight * rw / rh));
    return new int[] {cw, ch};
  }

  /**
   * The canvas for a frame at the export's settings, at a size that keeps the frame's own pixels: the box the
   * still frame and the player both draw in. The base is the frame's own height, or its width over the aspect
   * when the aspect asks for a taller canvas, so neither side is upscaled.
   */
  static int[] canvasForFrame(int vw, int vh, int degrees, float aspect) {
    int[] r = rotated(vw, vh, degrees);
    if (r[0] <= 0 || r[1] <= 0) return new int[] {0, 0};
    int base = aspect > 0 ? Math.round(Math.min(r[1], r[0] / aspect)) : r[1];
    return canvas(r[0], r[1], aspect, Math.max(2, base));
  }

  /**
   * The part of the rotated frame that ends up on the canvas, and where it is drawn.
   *
   * <p>Returns {srcX, srcY, srcW, srcH, dstX, dstY, dstW, dstH} in pixels. Cropping keeps the whole canvas and
   * cuts the frame down to what covers it; fitting keeps the whole frame and leaves the canvas showing around
   * it, which is the black bar the file has.
   */
  static float[] placement(int rw, int rh, int cw, int ch, boolean crop) {
    if (rw <= 0 || rh <= 0 || cw <= 0 || ch <= 0) return new float[] {0, 0, 0, 0, 0, 0, 0, 0};
    float scale = crop ? Math.max((float) cw / rw, (float) ch / rh) : Math.min((float) cw / rw, (float) ch / rh);
    if (crop) {
      float sw = Math.min(rw, cw / scale), sh = Math.min(rh, ch / scale);
      return new float[] {(rw - sw) / 2f, (rh - sh) / 2f, sw, sh, 0, 0, cw, ch};
    }
    float dw = Math.min(cw, rw * scale), dh = Math.min(ch, rh * scale);
    return new float[] {0, 0, rw, rh, (cw - dw) / 2f, (ch - dh) / 2f, dw, dh};
  }

  /** The share of the canvas the frame does not cover, which is black in the file. */
  static float uncovered(float[] place, int cw, int ch) {
    if (cw <= 0 || ch <= 0) return 0f;
    float drawn = place[6] * place[7];
    return Math.max(0f, 1f - drawn / ((float) cw * ch));
  }

  private static int even(long v) {
    long e = Math.max(2, v);
    return (int) (e % 2 == 0 ? e : e + 1);
  }
}
